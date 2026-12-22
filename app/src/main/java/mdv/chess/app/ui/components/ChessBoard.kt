package mdv.chess.app.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.res.ResourcesCompat
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import android.graphics.BitmapFactory
import mdv.chess.app.ui.chess.BoardPalette
import mdv.chess.app.ui.chess.PieceSet
import mdv.chess.app.ui.chess.PieceSets
import mdv.chess.app.ui.chess.isWhitePiece
import mdv.chess.app.ui.chess.pieceGlyph
import mdv.chess.app.R
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Tablero 8x8 dibujado en dos capas de Canvas:
 *
 * - **Estática**: casillas, piezas, coordenadas y resaltados que no animan. Solo
 *   se redibuja cuando cambia la posición o una opción.
 * - **Animada**: selección, destinos, jaque, pieza en movimiento y flecha. Se
 *   redibuja por frame, pero dibuja muy pocos elementos.
 *
 * Antes todo vivía en una sola capa que se redibujaba entera en cada frame de
 * animación (32 glifos con sombra incluidos). Tocar se resuelve con pointerInput,
 * y la pieza movida se anima [moveAnimationMs] entre casillas (respetando la
 * escala de animación del sistema).
 */
@Composable
fun ChessBoard(
    position: Position,
    palette: BoardPalette,
    modifier: Modifier = Modifier,
    selected: Int? = null,
    targets: Set<Int> = emptySet(),
    movablePieces: Set<Int> = emptySet(),
    lastMove: Pair<Int, Int>? = null,
    flipped: Boolean = false,
    showCoordinates: Boolean = true,
    pieceSet: PieceSet = PieceSets[0],
    showArrow: Boolean = false,
    rotatePieces: Boolean = false,
    moveAnimationMs: Int = 220,
    onSquare: (Int) -> Unit = {},
) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(10.dp)
    val context = LocalContext.current
    val botanical = mdv.chess.app.ui.theme.LocalGlobalThemeId.current == mdv.chess.app.ui.theme.GlobalThemeId.BOTANICAL
    // Respeta "Escala de animación" del sistema (0 = sin animaciones).
    val animatorScale = remember(context) {
        android.provider.Settings.Global.getFloat(
            context.contentResolver,
            android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
    }
    val moveDurationMs = (moveAnimationMs * animatorScale).toInt()
    val pieceTypeface = remember(pieceSet.fontKey) {
        when (pieceSet.fontKey) {
            "cinzel" -> ResourcesCompat.getFont(context, R.font.cinzel_semibold) ?: Typeface.SERIF
            "vt323" -> ResourcesCompat.getFont(context, R.font.vt323_regular) ?: Typeface.MONOSPACE
            "fredoka" -> ResourcesCompat.getFont(context, R.font.fredoka_medium) ?: Typeface.DEFAULT
            "orbitron" -> ResourcesCompat.getFont(context, R.font.orbitron_medium) ?: Typeface.SANS_SERIF
            "serif" -> Typeface.SERIF
            "mono" -> Typeface.MONOSPACE
            else -> Typeface.DEFAULT
        }
    }

    // El jaque exige generación de movimientos: se calcula una sola vez por posición.
    // Defensivo: el Laboratorio puede pasar posiciones incompletas (p. ej. sin reyes).
    val checkedKing = remember(position) {
        runCatching {
            if (MoveGeneratorKt.isInCheck(position)) position.kingSquare(position.isWhiteTurn()) else -1
        }.getOrDefault(-1)
    }
    val glyphs = remember(position, pieceSet) {
        List(64) { sq ->
            val piece = position.pieceAt(sq)
            if (piece == '.') "" else pieceGlyph(piece, pieceSet)
        }
    }

    // Bitmaps para sets basados en imágenes (assets/pieces/<folder>/wk.png etc).
    val pieceBitmaps: Map<Char, ImageBitmap>? = remember(pieceSet.assetFolder) {
        val folder = pieceSet.assetFolder ?: return@remember null
        val codes = listOf('K','Q','R','B','N','P','k','q','r','b','n','p')
        val map = codes.mapNotNull { code ->
            val name = (if (code.isUpperCase()) "w" else "b") + code.lowercaseChar() + ".png"
            val bmp = runCatching {
                val bytes = context.assets.open("pieces/$folder/$name").use { it.readBytes() }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }.getOrNull() ?: return@mapNotNull null
            code to bmp.asImageBitmap()
        }.toMap()
        map.ifEmpty { null }
    }

    val piecePaint = remember { Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER } }
    val coordPaint = remember { Paint(Paint.ANTI_ALIAS_FLAG) }
    val progress = remember { Animatable(1f) }
    val selectProgress = remember { Animatable(0f) }
    val targetsProgress = remember { Animatable(0f) }
    val checkProgress = remember { Animatable(0f) }
    val arrowPath = remember { Path() }

    // Deslizamiento de la pieza: 220 ms con easing suave (0 si el sistema desactiva animaciones).
    LaunchedEffect(lastMove, moveDurationMs) {
        if (lastMove != null) {
            progress.snapTo(0f)
            if (moveDurationMs <= 0) {
                progress.snapTo(1f)
            } else {
                progress.animateTo(1f, animationSpec = tween(moveDurationMs, easing = FastOutSlowInEasing))
            }
        }
    }

    // "Levantar" la pieza seleccionada.
    LaunchedEffect(selected) {
        selectProgress.animateTo(
            if (selected != null) 1f else 0f,
            animationSpec = tween(190, easing = FastOutSlowInEasing),
        )
    }

    // Aparición de destinos legales.
    LaunchedEffect(targets) {
        if (targets.isEmpty()) {
            targetsProgress.animateTo(0f, tween(120))
        } else {
            targetsProgress.snapTo(0f)
            targetsProgress.animateTo(1f, tween(210, easing = FastOutSlowInEasing))
        }
    }

    // Pulso del rey en jaque.
    LaunchedEffect(checkedKing) {
        if (checkedKing >= 0) {
            checkProgress.snapTo(0f)
            checkProgress.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        } else {
            checkProgress.snapTo(0f)
        }
    }

    // Casillas que la capa estática oculta porque las dibuja la capa animada.
    val hiddenDuringMove = remember(lastMove, position) {
        val hidden = mutableSetOf<Int>()
        lastMove?.let { mv ->
            hidden += mv.second
            val movedPiece = position.pieceAt(mv.second)
            if ((movedPiece == 'K' || movedPiece == 'k') && abs(mv.first % 8 - mv.second % 8) == 2) {
                hidden += if (mv.second % 8 == 6) mv.second - 1 else mv.second + 1
            }
        }
        hidden
    }
    // Piezas a animar (incluye la torre del enroque), estable por posición.
    val movingSquares = remember(lastMove, position) {
        val list = mutableListOf<Pair<Int, Int>>()
        lastMove?.let { mv ->
            list += mv
            val movedPiece = position.pieceAt(mv.second)
            if ((movedPiece == 'K' || movedPiece == 'k') && abs(mv.first % 8 - mv.second % 8) == 2) {
                val rookFrom = if (mv.second % 8 == 6) mv.second + 1 else mv.second - 2
                val rookTo = if (mv.second % 8 == 6) mv.second - 1 else mv.second + 1
                list += rookFrom to rookTo
            }
        }
        list
    }

    val currentOnSquare by rememberUpdatedState(onSquare)

    Box(
        modifier
            .aspectRatio(1f)
            .clip(shape)
            .border(1.dp, cs.outline.copy(alpha = 0.8f), shape)
            .pointerInput(flipped) {
                detectTapGestures { offset ->
                    val side = size.width / 8f
                    if (side <= 0f) return@detectTapGestures
                    val col = (offset.x / side).toInt().coerceIn(0, 7)
                    val row = (offset.y / side).toInt().coerceIn(0, 7)
                    val square = if (flipped) {
                        row * 8 + (7 - col)
                    } else {
                        (7 - row) * 8 + col
                    }
                    currentOnSquare(square)
                }
            },
    ) {
        // ── Capa estática ────────────────────────────────────────────────
        // No lee ningún estado animado: durante una animación no se redibuja.
        Canvas(Modifier.fillMaxSize()) {
            val side = size.width / 8f

            fun highlight(square: Int, color: Color) {
                val rank = square / 8
                val file = square % 8
                val row = if (flipped) rank else 7 - rank
                val col = if (flipped) 7 - file else file
                drawRect(color = color, topLeft = Offset(col * side, row * side), size = Size(side, side))
            }

            // 1) Casillas base
            for (displayRow in 0 until 8) {
                for (displayCol in 0 until 8) {
                    val isLight = (displayRow + displayCol) % 2 == 0
                    drawRect(
                        color = if (isLight) palette.light else palette.dark,
                        topLeft = Offset(displayCol * side, displayRow * side),
                        size = Size(side, side),
                    )
                }
            }

            // 2) Resaltados estáticos
            lastMove?.let {
                highlight(it.first, cs.secondary.copy(alpha = 0.22f))
                highlight(it.second, cs.secondary.copy(alpha = 0.22f))
            }
            // Punto bajo las piezas que pueden moverse (ayuda a saber qué mover).
            if (movablePieces.isNotEmpty()) {
                movablePieces.forEach { sq ->
                    if (sq == selected) return@forEach
                    val rank = sq / 8
                    val file = sq % 8
                    val row = if (flipped) rank else 7 - rank
                    val col = if (flipped) 7 - file else file
                    drawCircle(
                        color = cs.primary.copy(alpha = 0.55f),
                        radius = side * 0.055f,
                        center = Offset((col + 0.5f) * side, (row + 0.92f) * side),
                    )
                }
            }

            // 3) Piezas (texto nativo o bitmaps SVG/PNG locales)
            piecePaint.typeface = pieceTypeface
            for (sq in 0..63) {
                if (sq in hiddenDuringMove) continue
                val pieceChar = position.pieceAt(sq)
                if (pieceChar == '.') continue
                val rank = sq / 8
                val file = sq % 8
                val row = if (flipped) rank else 7 - rank
                val col = if (flipped) 7 - file else file
                val white = pieceChar.isUpperCase()
                val cx = (col + 0.5f) * side
                val centerY = (row + 0.5f) * side
                val bmp = pieceBitmaps?.get(pieceChar)
                if (bmp != null) {
                    val scale = (side * 0.86f) / bmp.width.toFloat()
                    val dw = (bmp.width * scale).toInt()
                    val dh = (bmp.height * scale).toInt()
                    val left = (cx - dw / 2f).toInt()
                    val top = (centerY - dh / 2f).toInt()
                    if (rotatePieces && white == flipped) {
                        val canvas = drawContext.canvas.nativeCanvas
                        canvas.save()
                        canvas.rotate(180f, cx, centerY)
                        drawImage(bmp, dstOffset = IntOffset(left, top), dstSize = IntSize(dw, dh))
                        canvas.restore()
                    } else {
                        drawImage(bmp, dstOffset = IntOffset(left, top), dstSize = IntSize(dw, dh))
                    }
                } else {
                    val glyph = glyphs[sq]
                    if (glyph.isEmpty()) continue
                    piecePaint.textSize = side * 0.72f
                    piecePaint.color = if (white) android.graphics.Color.rgb(248, 251, 249) else android.graphics.Color.rgb(14, 19, 22)
                    if (pieceSet.glow) {
                        piecePaint.setShadowLayer(
                            side * 0.08f,
                            0f,
                            0f,
                            if (white) android.graphics.Color.argb(220, 120, 255, 240) else android.graphics.Color.argb(220, 255, 120, 220),
                        )
                    } else {
                        piecePaint.setShadowLayer(
                            side * 0.03f,
                            0f,
                            side * 0.02f,
                            if (white) android.graphics.Color.argb(140, 0, 0, 0) else android.graphics.Color.argb(70, 255, 255, 255),
                        )
                    }
                    val cy = centerY - (piecePaint.ascent() + piecePaint.descent()) / 2f
                    val canvas = drawContext.canvas.nativeCanvas
                    if (rotatePieces && white == flipped) {
                        canvas.save()
                        canvas.rotate(180f, cx, centerY)
                        canvas.drawText(glyph, cx, cy, piecePaint)
                        canvas.restore()
                    } else {
                        canvas.drawText(glyph, cx, cy, piecePaint)
                    }
                }
            }

            // 4) Coordenadas
            if (showCoordinates) {
                coordPaint.textSize = side * 0.16f
                coordPaint.typeface = Typeface.MONOSPACE
                for (displayRow in 0 until 8) {
                    for (displayCol in 0 until 8) {
                        val isLight = (displayRow + displayCol) % 2 == 0
                        val coordColor = if (isLight) palette.dark else palette.light
                        coordPaint.color = android.graphics.Color.argb(
                            240,
                            (coordColor.red * 255).toInt(),
                            (coordColor.green * 255).toInt(),
                            (coordColor.blue * 255).toInt(),
                        )
                        val rank = if (flipped) displayRow else 7 - displayRow
                        val file = if (flipped) 7 - displayCol else displayCol
                        if (displayCol == 0) {
                            coordPaint.textAlign = Paint.Align.LEFT
                            drawContext.canvas.nativeCanvas.drawText(
                                "${rank + 1}",
                                displayCol * side + side * 0.05f,
                                displayRow * side + side * 0.18f,
                                coordPaint,
                            )
                        }
                        if (displayRow == 7) {
                            coordPaint.textAlign = Paint.Align.RIGHT
                            drawContext.canvas.nativeCanvas.drawText(
                                ('a' + file).toString(),
                                displayCol * side + side * 0.95f,
                                displayRow * side + side * 0.95f,
                                coordPaint,
                            )
                        }
                    }
                }
            }

            // 5) Enredadera del tema Botánico
            if (botanical) drawBoardVine(cs.primary)
        }

        // ── Capa animada ────────────────────────────────────────────────
        // Solo resaltados pulsantes, destinos, pieza en movimiento y flecha.
        Canvas(Modifier.fillMaxSize()) {
            val side = size.width / 8f

            fun centerOf(square: Int): Offset {
                val rank = square / 8
                val file = square % 8
                val row = if (flipped) rank else 7 - rank
                val col = if (flipped) 7 - file else file
                return Offset((col + 0.5f) * side, (row + 0.5f) * side)
            }

            fun highlight(square: Int, color: Color, radiusFraction: Float = 0f) {
                val rank = square / 8
                val file = square % 8
                val row = if (flipped) rank else 7 - rank
                val col = if (flipped) 7 - file else file
                val topLeft = Offset(col * side, row * side)
                if (radiusFraction > 0f) {
                    drawCircle(
                        color = color,
                        radius = side * radiusFraction,
                        center = Offset(topLeft.x + side / 2, topLeft.y + side / 2),
                    )
                } else {
                    drawRect(color = color, topLeft = topLeft, size = Size(side, side))
                }
            }

            // Selección
            selected?.let {
                highlight(it, cs.primary.copy(alpha = 0.40f))
                drawCircle(
                    color = cs.primary.copy(alpha = 0.45f + 0.35f * selectProgress.value),
                    radius = side * (0.36f + 0.05f * selectProgress.value),
                    center = centerOf(it),
                    style = Stroke(width = side * 0.035f),
                )
            }
            // Jaque
            if (checkedKing >= 0) {
                highlight(checkedKing, cs.error.copy(alpha = 0.25f + 0.30f * checkProgress.value))
            }
            // Destinos legales
            val targetAlpha = if (targets.isNotEmpty()) targetsProgress.value else 0f
            targets.forEach { target ->
                val occupied = position.pieceAt(target) != '.'
                if (occupied) {
                    val rank = target / 8
                    val file = target % 8
                    val row = if (flipped) rank else 7 - rank
                    val col = if (flipped) 7 - file else file
                    drawCircle(
                        color = Color(0xFF04120B).copy(alpha = 0.55f * targetAlpha),
                        radius = side * 0.46f,
                        center = Offset((col + 0.5f) * side, (row + 0.5f) * side),
                        style = Stroke(width = side * 0.08f),
                    )
                } else {
                    highlight(
                        target,
                        Color(0xFF04120B).copy(alpha = 0.45f * targetAlpha),
                        radiusFraction = 0.16f * targetAlpha,
                    )
                }
            }

            // Pieza(s) en movimiento (incluye torre del enroque). También se
            // dibuja con animation == 1: la capa estática oculta su destino, y
            // si aquí se dejara de pintar, la pieza desaparecería al asentarse.
            val animation = progress.value
            if (movingSquares.isNotEmpty()) {
                movingSquares.forEach { mv ->
                    val from = centerOf(mv.first)
                    val to = centerOf(mv.second)
                    val cx = from.x + (to.x - from.x) * animation
                    val centerY = from.y + (to.y - from.y) * animation
                    val pieceChar = position.pieceAt(mv.second)
                    val white = pieceChar.isUpperCase()
                    val bmp = pieceBitmaps?.get(pieceChar)
                    if (bmp != null) {
                        val scale = (side * 0.86f) / bmp.width.toFloat()
                        val dw = (bmp.width * scale).toInt()
                        val dh = (bmp.height * scale).toInt()
                        val left = (cx - dw / 2f).toInt()
                        val top = (centerY - dh / 2f).toInt()
                        if (rotatePieces && white == flipped) {
                            val canvas = drawContext.canvas.nativeCanvas
                            canvas.save()
                            canvas.rotate(180f, cx, centerY)
                            drawImage(bmp, dstOffset = IntOffset(left, top), dstSize = IntSize(dw, dh))
                            canvas.restore()
                        } else {
                            drawImage(bmp, dstOffset = IntOffset(left, top), dstSize = IntSize(dw, dh))
                        }
                    } else {
                        piecePaint.typeface = pieceTypeface
                        piecePaint.textSize = side * 0.72f
                        val cy = centerY - (piecePaint.ascent() + piecePaint.descent()) / 2f
                        val glyph = glyphs.getOrNull(mv.second).orEmpty()
                        piecePaint.color = if (white) android.graphics.Color.rgb(248, 251, 249) else android.graphics.Color.rgb(14, 19, 22)
                        piecePaint.setShadowLayer(
                            side * 0.03f,
                            0f,
                            side * 0.02f,
                            if (white) android.graphics.Color.argb(140, 0, 0, 0) else android.graphics.Color.argb(70, 255, 255, 255),
                        )
                        val canvas = drawContext.canvas.nativeCanvas
                        if (rotatePieces && white == flipped) {
                            canvas.save()
                            canvas.rotate(180f, cx, centerY)
                            canvas.drawText(glyph, cx, cy, piecePaint)
                            canvas.restore()
                        } else {
                            canvas.drawText(glyph, cx, cy, piecePaint)
                        }
                    }
                }
            }

            // Flecha del último movimiento, al terminar la animación.
            if (showArrow && lastMove != null && animation >= 1f) {
                val from = centerOf(lastMove.first)
                val to = centerOf(lastMove.second)
                val color = cs.primary.copy(alpha = 0.75f)
                val stroke = side * 0.10f
                val head = side * 0.28f
                val angle = atan2(to.y - from.y, to.x - from.x)
                val end = Offset(to.x - cos(angle) * head * 0.6f, to.y - sin(angle) * head * 0.6f)
                drawLine(color, from, end, strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                val left = Offset(to.x - cos(angle - 0.5f) * head, to.y - sin(angle - 0.5f) * head)
                val right = Offset(to.x - cos(angle + 0.5f) * head, to.y - sin(angle + 0.5f) * head)
                arrowPath.rewind()
                arrowPath.moveTo(to.x, to.y)
                arrowPath.lineTo(left.x, left.y)
                arrowPath.lineTo(right.x, right.y)
                arrowPath.close()
                drawPath(arrowPath, color)
            }
        }
    }
}
