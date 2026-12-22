package mdv.chess.app.ui.cats.render

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import mdv.chess.app.data.characters.CatEmotion
import mdv.chess.app.ui.cats.character.BehaviorKind
import mdv.chess.app.ui.cats.character.CamadaBehavior
import mdv.chess.app.ui.cats.character.CamadaBehaviorPlan
import mdv.chess.app.ui.cats.character.CamadaDrivers
import mdv.chess.app.ui.cats.character.CatPersonalities
import mdv.chess.app.ui.cats.logic.CamadaMotion
import mdv.chess.app.ui.cats.model.CamadaBudget
import mdv.chess.app.ui.cats.model.CamadaLayer
import mdv.chess.app.ui.cats.model.CatMarking
import mdv.chess.app.ui.cats.model.ParticleSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * Paleta de un gato. Desaturada a propósito para convivir con el tema botánico.
 */
/**
 * Paths normalizados en un espacio de 100×100. Se construyen una sola vez por
 * tarjeta y se reutilizan en cada frame; el dibujo solo aplica transformaciones.
 *
 * Presupuesto fijo: 11 paths (head, chest, 2 ears, 2 inner ears, nose, 2 cheeks,
 * ruff y el círculo de bloom reutilizado).
 */
class CatPortraitPaths {

    val head: Path = Path().apply {
        moveTo(20f, 46f)
        cubicTo(15f, 39f, 15f, 28f, 20f, 22f)
        cubicTo(28f, 15f, 38f, 12f, 50f, 12f)
        cubicTo(62f, 12f, 72f, 15f, 80f, 22f)
        cubicTo(85f, 28f, 85f, 39f, 80f, 46f)
        cubicTo(77f, 57f, 65f, 64f, 50f, 64f)
        cubicTo(35f, 64f, 23f, 57f, 20f, 46f)
        close()
    }

    val earLeft: Path = Path().apply {
        moveTo(20f, 26f)
        cubicTo(19f, 18f, 21f, 10f, 23f, 6f)
        cubicTo(29f, 10f, 34f, 14f, 38f, 18f)
        close()
    }

    val earRight: Path = Path().apply {
        moveTo(80f, 26f)
        cubicTo(81f, 18f, 79f, 10f, 77f, 6f)
        cubicTo(71f, 10f, 66f, 14f, 62f, 18f)
        close()
    }

    val innerEarLeft: Path = Path().apply {
        moveTo(24f, 20f)
        lineTo(26f, 11f)
        lineTo(34f, 18f)
        close()
    }

    val innerEarRight: Path = Path().apply {
        moveTo(76f, 20f)
        lineTo(74f, 11f)
        lineTo(66f, 18f)
        close()
    }

    val chest: Path = Path().apply {
        moveTo(26f, 60f)
        cubicTo(18f, 70f, 12f, 84f, 10f, 100f)
        lineTo(90f, 100f)
        cubicTo(88f, 84f, 82f, 70f, 74f, 60f)
        cubicTo(64f, 68f, 36f, 68f, 26f, 60f)
        close()
    }

    val nose: Path = Path().apply {
        moveTo(46.5f, 49f)
        lineTo(53.5f, 49f)
        lineTo(50f, 53f)
        close()
    }

    val cheekLeft: Path = Path().apply {
        moveTo(21f, 42f)
        lineTo(14f, 45f)
        lineTo(19f, 48f)
        lineTo(13f, 52f)
        lineTo(19f, 55f)
        cubicTo(22f, 52f, 23f, 47f, 22f, 43f)
        close()
    }

    val cheekRight: Path = Path().apply {
        moveTo(79f, 42f)
        lineTo(86f, 45f)
        lineTo(81f, 48f)
        lineTo(87f, 52f)
        lineTo(81f, 55f)
        cubicTo(78f, 52f, 77f, 47f, 78f, 43f)
        close()
    }

    val ruff: Path = Path().apply {
        moveTo(30f, 63f)
        cubicTo(35f, 71f, 41f, 73f, 45f, 67f)
        cubicTo(47f, 75f, 53f, 75f, 55f, 67f)
        cubicTo(59f, 73f, 65f, 71f, 70f, 63f)
        cubicTo(64f, 69f, 36f, 69f, 30f, 63f)
        close()
    }

    /** Reutilizado en cada frame para el recorte radial del color. */
    val bloom: Path = Path()
}

private val Ink = Color(0xFF2A2E27)
private val RimStroke = Stroke(width = 1.1f)

/** Grano de papel determinista: se calcula una vez, se dibuja por índice. */
private val GrainOffsets: List<Offset> = run {
    val random = kotlin.random.Random(0x5EED)
    List(24) { Offset(4f + random.nextFloat() * 92f, 4f + random.nextFloat() * 92f) }
}

/** Offsets fijos: no se asigna nada por frame. */
private val SpotOffsets = listOf(
    Offset(30f, 28f), Offset(58f, 24f), Offset(70f, 38f),
    Offset(24f, 40f), Offset(45f, 20f), Offset(62f, 55f),
)

/** Parche de oreja para la variante calicó, construido una sola vez. */
private val PatchEarPath = Path().apply {
    moveTo(67f, 9f)
    lineTo(78f, 8f)
    lineTo(81f, 22f)
    lineTo(73f, 20f)
    close()
}

private const val CircleK = 0.5522848f

/** Círculo con 4 cúbicas: evita asignar un `Rect` en cada frame. */
private fun Path.setCircle(cx: Float, cy: Float, radius: Float) {
    val r = radius.coerceAtLeast(0f)
    val k = r * CircleK
    reset()
    moveTo(cx + r, cy)
    cubicTo(cx + r, cy + k, cx + k, cy + r, cx, cy + r)
    cubicTo(cx - k, cy + r, cx - r, cy + k, cx - r, cy)
    cubicTo(cx - r, cy - k, cx - k, cy - r, cx, cy - r)
    cubicTo(cx + k, cy - r, cx + r, cy - k, cx + r, cy)
    close()
}

/**
 * Retrato por capas con rig articulado. Todo el estado caro (paths, paleta,
 * specs) vive fuera del dibujo; este solo lee valores y pinta.
 */
fun DrawScope.drawCatPortrait(
    paths: CatPortraitPaths,
    palette: CatPalette,
    layers: Set<CamadaLayer>,
    bloomProgress: Float,
    eyeOpen: Float,
    ambientPhase: Float,
    burstProgress: Float,
    ambientSpecs: List<ParticleSpec>,
    burstSpecs: List<ParticleSpec>,
    particleColors: List<Color>,
    budget: CamadaBudget,
    silhouetteInk: Float = 1f,
    headTiltDeg: Float = 0f,
    headShiftX: Float = 0f,
    headShiftY: Float = 0f,
    earLeftDeg: Float = 0f,
    earRightDeg: Float = 0f,
    pupilX: Float = 0f,
    pupilY: Float = 0f,
    pupilScale: Float = 1f,
    tailIdle: Float = 0f,
    tailEvent: Float = 0f,
    bodyBreath: Float = 0f,
    eventWeight: Float = 0f,
    colorLeak: Float = 0f,
    spec: CatPortraitSpec? = null,
    portraitV2Enabled: Boolean = true,
    inkProgress: Float = 1f,
    eyeColorProgress: Float = 1f,
) {
    val bloom = bloomProgress.coerceIn(0f, 1f)
    val open = eyeOpen.coerceIn(0f, 1f)
    val detail = portraitDetailFor(size.minDimension / density)
    val s = portraitScale(size.width, size.height)
    translate(
        left = portraitOffsetX(size.width, size.height),
        top = portraitOffsetY(size.width, size.height),
    ) {
        scale(scaleX = s, scaleY = s, pivot = Offset.Zero) {
            scale(
                scaleX = CatRigMath.bodyScaleX(bodyBreath),
                scaleY = CamadaBehavior.blend(
                    CatRigMath.bodyScaleY(bodyBreath, 0f),
                    CatRigMath.bodyScaleY(0f, eventWeight),
                    eventWeight,
                ),
                pivot = Offset(50f, 85f),
            ) {
                if (CamadaLayer.BACKDROP in layers) drawBackdrop(palette, headTiltDeg, budget.tier)
                if (CamadaLayer.SILHOUETTE in layers) {
                    drawSilhouette(
                        paths,
                        palette,
                        silhouetteInk * inkProgress.coerceIn(0f, 1f),
                        tailIdle,
                        tailEvent,
                        colorLeak,
                    )
                }
                if (CamadaLayer.BLOOM in layers) {
                    drawBloom(
                        paths = paths,
                        palette = palette,
                        progress = bloom,
                        headTilt = headTiltDeg,
                        headShiftX = headShiftX,
                        headShiftY = headShiftY,
                        earLeft = earLeftDeg,
                        earRight = earRightDeg,
                        tailIdle = tailIdle,
                        tailEvent = tailEvent,
                        spec = spec,
                        detail = detail,
                        v2 = portraitV2Enabled,
                    )
                }
                if (CamadaLayer.FACE in layers) {
                    drawFace(
                        paths = paths,
                        palette = palette,
                        appear = bloom,
                        eyeOpen = open,
                        pupilX = pupilX,
                        pupilY = pupilY,
                        pupilScale = pupilScale,
                        headTilt = headTiltDeg,
                        headShiftX = headShiftX,
                        headShiftY = headShiftY,
                        detail = detail,
                        eyeColorProgress = eyeColorProgress,
                    )
                }
                if (CamadaLayer.AMBIENT in layers && budget.ambientParticles > 0) {
                    drawAmbientParticles(ambientSpecs, ambientPhase, particleColors)
                }
                if (CamadaLayer.BURST in layers && burstProgress > 0f) {
                    drawBurstParticles(burstSpecs, burstProgress.coerceIn(0f, 1f), particleColors)
                }
            }
        }
    }
}

private inline fun DrawScope.withHead(
    tiltDeg: Float,
    shiftX: Float,
    shiftY: Float,
    block: DrawScope.() -> Unit,
) {
    rotate(degrees = tiltDeg, pivot = Offset(50f, 48f)) {
        translate(left = shiftX, top = shiftY) {
            block()
        }
    }
}

private fun DrawScope.drawBackdrop(
    palette: CatPalette,
    headTilt: Float,
    tier: mdv.chess.app.ui.cats.model.CamadaPerformanceTier,
) {
    drawCircle(palette.accent.copy(alpha = 0.05f), radius = 46f, center = Offset(50f, 56f))
    drawCircle(palette.accent.copy(alpha = 0.04f), radius = 34f, center = Offset(50f, 56f))
    rotate(degrees = -24f + headTilt * 0.4f, pivot = Offset(14f, 92f)) {
        drawOval(palette.accent.copy(alpha = 0.10f), topLeft = Offset(2f, 87f), size = Size(24f, 8f))
    }
    rotate(degrees = 18f + headTilt * 0.3f, pivot = Offset(86f, 94f)) {
        drawOval(palette.accent.copy(alpha = 0.08f), topLeft = Offset(74f, 90f), size = Size(24f, 8f))
    }
    // Sombra en oposición al movimiento de la cabeza.
    drawOval(
        Ink.copy(alpha = 0.07f),
        topLeft = Offset(28f - headTilt * 0.6f, 95f),
        size = Size(44f, 6f),
    )
    if (tier != mdv.chess.app.ui.cats.model.CamadaPerformanceTier.LOW) {
        var grain = 0
        while (grain < GrainOffsets.size) {
            drawCircle(Ink.copy(alpha = 0.035f), radius = 0.55f, center = GrainOffsets[grain])
            grain++
        }
    }
    if (tier == mdv.chess.app.ui.cats.model.CamadaPerformanceTier.HIGH) {
        // Hojas de primer plano con parallax mínimo.
        translate(left = headTilt * 0.5f, top = 0f) {
            rotate(degrees = -30f, pivot = Offset(8f, 100f)) {
                drawOval(palette.accent.copy(alpha = 0.07f), topLeft = Offset(-6f, 92f), size = Size(30f, 10f))
            }
            rotate(degrees = 24f, pivot = Offset(92f, 100f)) {
                drawOval(palette.accent.copy(alpha = 0.06f), topLeft = Offset(76f, 94f), size = Size(30f, 10f))
            }
        }
    }
}

private fun DrawScope.drawTail(color: Color, tailIdle: Float, tailEvent: Float, alpha: Float = 1f) {
    var x = 82f
    var y = 98f
    var angle = -80f
    var segment = 0
    while (segment < 4) {
        val idleSegment = CatRigMath.tailSegmentDeg(tailIdle, 0f, segment)
        val eventSegment = CatRigMath.tailSegmentDeg(0f, tailEvent, segment)
        angle += CamadaBehavior.blend(idleSegment, eventSegment, tailEvent)
        val rad = angle * PI.toFloat() / 180f
        val nextX = x + cos(rad) * 7f
        val nextY = y + sin(rad) * 7f
        drawLine(
            color = color.copy(alpha = alpha),
            start = Offset(x, y),
            end = Offset(nextX, nextY),
            strokeWidth = 7f - segment * 1.2f,
            cap = StrokeCap.Round,
        )
        x = nextX
        y = nextY
        segment++
    }
}

private fun DrawScope.drawSilhouette(
    paths: CatPortraitPaths,
    palette: CatPalette,
    ink: Float,
    tailIdle: Float,
    tailEvent: Float,
    colorLeak: Float,
) {
    val strength = ink.coerceIn(0f, 1f)
    val leak = colorLeak.coerceIn(0f, 1f)
    drawTail(Ink, tailIdle, tailEvent, alpha = 0.9f * strength)
    drawPath(paths.earLeft, Ink.copy(alpha = 0.92f * strength))
    drawPath(paths.earRight, Ink.copy(alpha = 0.92f * strength))
    drawPath(paths.chest, Ink.copy(alpha = 0.86f * strength))
    drawPath(paths.head, Ink.copy(alpha = 0.92f * strength))
    drawPath(
        paths.head,
        palette.accent.copy(alpha = (0.55f * strength + 0.35f * leak).coerceIn(0f, 1f)),
        style = RimStroke,
    )
}

private fun DrawScope.drawBloom(
    paths: CatPortraitPaths,
    palette: CatPalette,
    progress: Float,
    headTilt: Float,
    headShiftX: Float,
    headShiftY: Float,
    earLeft: Float,
    earRight: Float,
    tailIdle: Float,
    tailEvent: Float,
    spec: CatPortraitSpec?,
    detail: PortraitDetail,
    v2: Boolean,
) {
    if (progress <= 0f) return
    paths.bloom.setCircle(50f, 52f, 92f * progress)
    clipPath(paths.bloom) {
        drawTail(palette.fur, tailIdle, tailEvent)
        drawTail(palette.furShade, tailIdle, tailEvent, alpha = 0.25f)
        withHead(headTilt, headShiftX, headShiftY) {
            rotate(degrees = earLeft, pivot = Offset(24f, 24f)) {
                drawPath(paths.earLeft, palette.fur)
                drawPath(paths.innerEarLeft, palette.innerEar)
            }
            rotate(degrees = earRight, pivot = Offset(76f, 24f)) {
                drawPath(paths.earRight, palette.fur)
                drawPath(paths.innerEarRight, palette.innerEar)
            }
        }
        drawPath(paths.chest, palette.fur)
        clipPath(paths.chest) {
            drawOval(palette.furLight.copy(alpha = 0.25f), topLeft = Offset(30f, 64f), size = Size(40f, 30f))
            drawOval(palette.furShade.copy(alpha = 0.16f), topLeft = Offset(16f, 88f), size = Size(68f, 18f))
        }
        withHead(headTilt, headShiftX, headShiftY) {
            drawPath(paths.head, palette.fur)
            clipPath(paths.head) {
                // Tres valores: luz arriba-izquierda, sombra abajo.
                drawOval(palette.furLight.copy(alpha = 0.30f), topLeft = Offset(18f, 10f), size = Size(48f, 24f))
                drawOval(palette.furShade.copy(alpha = 0.20f), topLeft = Offset(8f, 42f), size = Size(84f, 26f))
                if (v2 && spec != null) drawMarkings(spec) else drawMarkings(paths, palette)
            }
            if (detail.showFurTufts) {
                drawPath(paths.cheekLeft, palette.furLight.copy(alpha = 0.9f))
                drawPath(paths.cheekRight, palette.furLight.copy(alpha = 0.9f))
                drawPath(paths.ruff, palette.furLight.copy(alpha = 0.6f))
            }
        }
    }
}

private fun DrawScope.drawMarkings(paths: CatPortraitPaths, palette: CatPalette) {
    val shade = palette.furShade.copy(alpha = 0.55f)
    val light = palette.furLight.copy(alpha = 0.75f)
    when (palette.marking) {
        CatMarking.PLAIN -> Unit
        CatMarking.TABBY -> {
            drawRoundRect(shade, topLeft = Offset(48f, 16f), size = Size(4f, 13f))
            drawRoundRect(shade, topLeft = Offset(41f, 19f), size = Size(3.5f, 10f))
            drawRoundRect(shade, topLeft = Offset(55.5f, 19f), size = Size(3.5f, 10f))
            drawRoundRect(shade.copy(alpha = 0.4f), topLeft = Offset(18f, 44f), size = Size(8f, 3f))
            drawRoundRect(shade.copy(alpha = 0.4f), topLeft = Offset(74f, 44f), size = Size(8f, 3f))
        }
        CatMarking.MASK -> drawOval(shade, topLeft = Offset(26f, 32f), size = Size(48f, 19f))
        CatMarking.PATCH -> {
            drawOval(shade, topLeft = Offset(55f, 28f), size = Size(22f, 19f))
            drawPath(PatchEarPath, shade)
        }
        CatMarking.TUXEDO -> {
            drawOval(light, topLeft = Offset(32f, 58f), size = Size(36f, 34f))
            drawOval(light, topLeft = Offset(38f, 48f), size = Size(24f, 15f))
        }
        CatMarking.SIAMESE -> {
            drawCircle(shade, radius = 12f, center = Offset(50f, 55f))
            drawPath(paths.innerEarLeft, shade)
            drawPath(paths.innerEarRight, shade)
        }
        CatMarking.SPOTTED -> {
            var spot = 0
            while (spot < SpotOffsets.size) {
                drawCircle(shade, radius = 3.2f, center = SpotOffsets[spot])
                spot++
            }
        }
        CatMarking.CALICO -> {
            drawOval(palette.accent.copy(alpha = 0.5f), topLeft = Offset(22f, 26f), size = Size(24f, 22f))
            drawOval(shade, topLeft = Offset(55f, 30f), size = Size(22f, 20f))
            drawOval(light, topLeft = Offset(34f, 58f), size = Size(32f, 28f))
        }
    }
}

private fun DrawScope.drawMarkings(spec: CatPortraitSpec) {
    val palette = spec.palette
    var index = 0
    while (index < spec.markings.size) {
        val mark = spec.markings[index]
        val shade = if (mark.tone == 0) {
            palette.furShade.copy(alpha = 0.55f)
        } else {
            palette.furLight.copy(alpha = 0.7f)
        }
        val x = mark.x
        val y = mark.y
        val s = mark.scale
        when (mark.primitive) {
            CatMarking.PLAIN -> if (mark.tone == 1) {
                drawOval(shade, topLeft = Offset(x - 16f * s, y + 8f * s), size = Size(32f * s, 28f * s))
            }
            CatMarking.TABBY -> {
                drawRoundRect(shade, topLeft = Offset(x - 2f * s, y - 4f * s), size = Size(4f * s, 13f * s))
                drawRoundRect(shade, topLeft = Offset(x - 9f * s, y - 1f * s), size = Size(3.5f * s, 10f * s))
                drawRoundRect(shade, topLeft = Offset(x + 5.5f * s, y - 1f * s), size = Size(3.5f * s, 10f * s))
            }
            CatMarking.MASK -> drawOval(
                shade,
                topLeft = Offset(x - 24f * s, y - 9.5f * s),
                size = Size(48f * s, 19f * s),
            )
            CatMarking.PATCH -> drawOval(
                shade,
                topLeft = Offset(x - 11f * s, y - 9.5f * s),
                size = Size(22f * s, 19f * s),
            )
            CatMarking.TUXEDO -> drawOval(
                shade,
                topLeft = Offset(x - 18f * s, y),
                size = Size(36f * s, 30f * s),
            )
            CatMarking.SIAMESE -> drawCircle(shade, radius = 12f * s, center = Offset(x, y))
            CatMarking.SPOTTED -> {
                var spot = 0
                while (spot < SpotOffsets.size) {
                    val offset = SpotOffsets[spot]
                    drawCircle(
                        shade,
                        radius = 3.2f * s,
                        center = Offset(x + (offset.x - 50f) * s, y + (offset.y - 38f) * s),
                    )
                    spot++
                }
            }
            CatMarking.CALICO -> {
                drawOval(
                    palette.accent.copy(alpha = 0.5f),
                    topLeft = Offset(x - 28f * s, y - 16f * s),
                    size = Size(24f * s, 22f * s),
                )
                drawOval(
                    shade,
                    topLeft = Offset(x + 5f * s, y - 12f * s),
                    size = Size(22f * s, 20f * s),
                )
                drawOval(
                    palette.furLight.copy(alpha = 0.75f),
                    topLeft = Offset(x - 16f * s, y + 16f * s),
                    size = Size(32f * s, 28f * s),
                )
            }
        }
        index++
    }
}

private fun DrawScope.drawFace(
    paths: CatPortraitPaths,
    palette: CatPalette,
    appear: Float,
    eyeOpen: Float,
    pupilX: Float,
    pupilY: Float,
    pupilScale: Float,
    headTilt: Float,
    headShiftX: Float,
    headShiftY: Float,
    detail: PortraitDetail,
    eyeColorProgress: Float,
) {
    if (appear <= 0f) return
    val alpha = appear.coerceIn(0f, 1f)
    withHead(headTilt, headShiftX, headShiftY) {
        drawCircle(palette.furLight.copy(alpha = 0.9f * alpha), radius = 6.2f, center = Offset(44f, 55f))
        drawCircle(palette.furLight.copy(alpha = 0.9f * alpha), radius = 6.2f, center = Offset(56f, 55f))

        drawEye(Offset(37f, 42f), eyeOpen, pupilX, pupilY, pupilScale, palette, alpha, detail.showSecondIrisTone, eyeColorProgress)
        drawEye(Offset(63f, 42f), eyeOpen, pupilX, pupilY, pupilScale, palette, alpha, detail.showSecondIrisTone, eyeColorProgress)

        drawPath(paths.nose, palette.nose.copy(alpha = alpha))
        drawLine(palette.furShade.copy(alpha = alpha), Offset(50f, 53f), Offset(50f, 55f), strokeWidth = 0.9f, cap = StrokeCap.Round)
        drawLine(palette.furShade.copy(alpha = alpha), Offset(50f, 55f), Offset(46f, 57f), strokeWidth = 0.9f, cap = StrokeCap.Round)
        drawLine(palette.furShade.copy(alpha = alpha), Offset(50f, 55f), Offset(54f, 57f), strokeWidth = 0.9f, cap = StrokeCap.Round)

        val lag = CatRigMath.whiskerLag(headTilt)
        if (detail.showWhiskers) translate(left = lag) {
            val whisker = palette.furShade.copy(alpha = 0.55f * alpha)
            drawLine(whisker, Offset(41f, 54f), Offset(22f, 51f), strokeWidth = 0.7f, cap = StrokeCap.Round)
            drawLine(whisker, Offset(41f, 57f), Offset(21f, 58f), strokeWidth = 0.7f, cap = StrokeCap.Round)
            drawLine(whisker, Offset(41f, 60f), Offset(23f, 65f), strokeWidth = 0.7f, cap = StrokeCap.Round)
            drawLine(whisker, Offset(59f, 54f), Offset(78f, 51f), strokeWidth = 0.7f, cap = StrokeCap.Round)
            drawLine(whisker, Offset(59f, 57f), Offset(79f, 58f), strokeWidth = 0.7f, cap = StrokeCap.Round)
            drawLine(whisker, Offset(59f, 60f), Offset(77f, 65f), strokeWidth = 0.7f, cap = StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawEye(
    center: Offset,
    open: Float,
    pupilX: Float,
    pupilY: Float,
    pupilScale: Float,
    palette: CatPalette,
    alpha: Float,
    showSecondTone: Boolean,
    eyeColorProgress: Float,
) {
    val rx = 7f
    val ry = 6.2f
    val opening = open.coerceIn(0f, 1f)
    if (opening <= 0.12f) {
        drawLine(
            palette.furShade.copy(alpha = alpha),
            Offset(center.x - rx, center.y),
            Offset(center.x + rx, center.y),
            strokeWidth = 1.3f,
            cap = StrokeCap.Round,
        )
        return
    }
    val iris = lerp(Color(0xFFB9B2A4), palette.eye, eyeColorProgress.coerceIn(0f, 1f))
    drawOval(
        iris.copy(alpha = alpha),
        topLeft = Offset(center.x - rx, center.y - ry),
        size = Size(rx * 2f, ry * 2f),
    )
    if (showSecondTone) {
        drawOval(
            lerp(iris, Color.White, 0.35f).copy(alpha = alpha * 0.8f),
            topLeft = Offset(center.x - rx * 0.55f, center.y - ry * 0.55f),
            size = Size(rx * 1.1f, ry * 1.1f),
        )
    }
    val pupilW = 4f * pupilScale
    val pupilH = 9.2f * pupilScale
    drawOval(
        Ink.copy(alpha = alpha),
        topLeft = Offset(center.x - pupilW / 2f + pupilX, center.y - pupilH / 2f + pupilY),
        size = Size(pupilW, pupilH),
    )
    drawCircle(
        Color.White.copy(alpha = 0.85f * alpha),
        radius = 1.5f,
        center = Offset(center.x - 2.1f, center.y - 2.2f),
    )
    // Párpado con peso: cae desde arriba y tapa el iris sin deformarlo.
    val lid = 2f * ry * (1f - opening)
    if (lid > 0.2f) {
        drawRect(
            palette.fur.copy(alpha = alpha),
            topLeft = Offset(center.x - rx - 0.5f, center.y - ry),
            size = Size(rx * 2f + 1f, lid),
        )
        drawLine(
            palette.furShade.copy(alpha = alpha),
            Offset(center.x - rx, center.y - ry + lid),
            Offset(center.x + rx, center.y - ry + lid),
            strokeWidth = 0.9f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawAmbientParticles(
    specs: List<ParticleSpec>,
    phase: Float,
    colors: List<Color>,
) {
    if (colors.isEmpty()) return
    var index = 0
    while (index < specs.size) {
        val spec = specs[index]
        val t = (phase + spec.phase) % 1f
        val angle = spec.angleDeg * PI.toFloat() / 180f
        val color = colors[spec.colorIndex % colors.size]
        val depth = 0.6f + 0.8f * spec.depth
        when (spec.kind) {
            mdv.chess.app.ui.cats.model.ParticleKind.DUST -> {
                val x = 50f + cos(angle) * (spec.speed * 26f) + sin(t * 2f * PI.toFloat()) * 4f
                val y = 62f + sin(angle) * (spec.speed * 18f) - t * 22f
                drawCircle(color.copy(alpha = spec.alpha * (1f - t)), radius = spec.radius * depth, center = Offset(x, y))
            }
            mdv.chess.app.ui.cats.model.ParticleKind.FIREFLY -> {
                val baseX = 50f + cos(angle) * 30f
                val baseY = 72f + sin(angle) * 18f
                val x = baseX + (50f - baseX) * t * 0.5f
                val y = baseY + (52f - baseY) * t * 0.5f
                val pulse = 0.55f + 0.45f * sin(t * 4f * PI.toFloat())
                drawCircle(color.copy(alpha = spec.alpha * 1.8f * pulse), radius = spec.radius * depth, center = Offset(x, y))
            }
            mdv.chess.app.ui.cats.model.ParticleKind.PETAL -> {
                val x = 50f + cos(angle) * 26f + sin(t * 2f * PI.toFloat()) * 6f
                val y = 36f + t * 48f
                drawOval(
                    color.copy(alpha = spec.alpha * (1f - t * 0.7f)),
                    topLeft = Offset(x, y),
                    size = Size(spec.radius * 2.2f * depth, spec.radius * depth),
                )
            }
            mdv.chess.app.ui.cats.model.ParticleKind.SPARK -> {
                drawCircle(color.copy(alpha = spec.alpha * (1f - t)), radius = spec.radius * depth, center = Offset(50f, 52f))
            }
        }
        index++
    }
}

private fun DrawScope.drawBurstParticles(
    specs: List<ParticleSpec>,
    progress: Float,
    colors: List<Color>,
) {
    if (colors.isEmpty()) return
    val eased = 1f - (1f - progress).pow(3)
    var index = 0
    while (index < specs.size) {
        val spec = specs[index]
        val angle = spec.angleDeg * PI.toFloat() / 180f
        val distance = 8f + 34f * spec.speed * eased
        val x = 50f + cos(angle) * distance
        val y = 52f + sin(angle) * distance + 9f * eased * eased
        val alpha = ((1f - progress) * spec.alpha).coerceIn(0f, 1f)
        val color = colors[spec.colorIndex % colors.size].copy(alpha = alpha)
        val radius = (spec.radius * (1f - 0.35f * progress)).coerceAtLeast(0.4f)
        if (spec.kind == mdv.chess.app.ui.cats.model.ParticleKind.SPARK) {
            val angleBack = angle + PI.toFloat()
            drawLine(
                color.copy(alpha = alpha * 0.5f),
                Offset(x + cos(angleBack) * radius * 2.4f, y + sin(angleBack) * radius * 2.4f),
                Offset(x, y),
                strokeWidth = 1f,
                cap = StrokeCap.Round,
            )
        }
        drawCircle(color, radius = radius, center = Offset(x, y))
        index++
    }
}

/**
 * Retrato listo para usar en una tarjeta o en un preview de capas.
 *
 * `timeMs` y `bloomProgress` son lambdas a propósito: se leen dentro del bloque
 * de dibujo y no provocan recomposición de la tarjeta en cada frame.
 */
@Composable
fun CatPortraitCanvas(
    catId: String,
    budget: CamadaBudget,
    modifier: Modifier = Modifier,
    layers: Set<CamadaLayer> = CamadaLayer.All,
    bloomProgress: () -> Float = { 1f },
    burstProgress: () -> Float = { 0f },
    silhouetteInk: Float = 1f,
    timeMs: () -> Long = { 0L },
    behaviorPlan: CamadaBehaviorPlan = CamadaBehaviorPlan(),
    mood: CatEmotion = CatEmotion.CALM,
    reducedMotion: Boolean = false,
    colorLeak: Float = 0f,
    portraitV2Enabled: Boolean = true,
    inkProgress: () -> Float = { 1f },
    lifeProgress: () -> Float = { 1f },
    eyeColorProgress: () -> Float = { 1f },
) {
    val paths = remember { CatPortraitPaths() }
    val palette = remember(catId) { CatPalettes.of(catId) }
    val spec = remember(catId) { CatPortraitSpecs.of(catId) }
    val seed = remember(catId) { CamadaMotion.seed(catId) }
    val personality = remember(catId) { CatPersonalities.of(catId) }
    val behaviorOut = remember { FloatArray(BehaviorKind.entries.size) }
    val ambientSpecs = remember(seed, budget.ambientParticles, budget.tier) {
        CamadaMotion.ambientSpecs(seed, budget.ambientParticles, budget.tier)
    }
    val burstSpecs = remember(seed, budget.burstParticles) {
        CamadaMotion.burstSpecs(seed, budget.burstParticles)
    }
    val particleColors = remember(palette) { listOf(palette.accent, palette.furLight, palette.eye) }

    Canvas(modifier) {
        val time = timeMs().coerceAtLeast(0L)
        val bloom = bloomProgress().coerceIn(0f, 1f)
        CamadaBehavior.evaluate(
            behaviorPlan,
            time % CamadaBehavior.HORIZON_MS,
            behaviorOut,
            suppressed = bloom < 1f || reducedMotion,
        )

        val breath = CamadaDrivers.breath(time, seed, personality, reducedMotion)
        val blink = CamadaDrivers.blinkClosure(time, seed, personality, reducedMotion)
        val saccadeX = CamadaDrivers.saccade(time, seed, axis = 0, reducedMotion = reducedMotion)
        val saccadeY = CamadaDrivers.saccade(time, seed, axis = 1, reducedMotion = reducedMotion)
        val earIdleLeft = CamadaDrivers.earAngleDeg(time, seed, personality, ear = 0, reducedMotion = reducedMotion)
        val earIdleRight = CamadaDrivers.earAngleDeg(time, seed, personality, ear = 1, reducedMotion = reducedMotion)
        val tailIdle = CamadaDrivers.tailAngleDeg(time, seed, personality, segment = 0, reducedMotion = reducedMotion)

        val headEvent = behaviorOut[BehaviorKind.HEAD_TILT.ordinal]
        val earEvent = behaviorOut[BehaviorKind.EAR_TWITCH.ordinal]
        val blinkEvent = behaviorOut[BehaviorKind.SLOW_BLINK.ordinal]
        val tailEvent = behaviorOut[BehaviorKind.TAIL_FLICK.ordinal]

        val pose = spec.pose
        val headIdle = CatRigMath.headTiltDeg(breath, saccadeX, 0f, personality.archetype)
        val headPose = CatRigMath.headTiltDeg(0f, 0f, headEvent, personality.archetype)
        val headTilt = (
            CamadaBehavior.blend(headIdle, headPose, headEvent) +
                CamadaDrivers.moodBias(mood) * 0.4f + pose.headTiltBase
            ).coerceIn(-CatRigMath.MAX_HEAD_TILT_DEG, CatRigMath.MAX_HEAD_TILT_DEG)
        val eyeOpen = ((1f - maxOf(blink, blinkEvent)) * (1f + pose.eyeOpenBias))
            .coerceIn(0f, 1f)
        val lifeSweep = sin(lifeProgress() * PI.toFloat()) * 0.6f
        val tailWeight = maxOf(tailEvent, lifeSweep)

        drawCatPortrait(
            paths = paths,
            palette = palette,
            layers = layers,
            bloomProgress = bloom,
            eyeOpen = eyeOpen,
            ambientPhase = (time % 12_000L) / 12_000f,
            burstProgress = burstProgress(),
            ambientSpecs = ambientSpecs,
            burstSpecs = burstSpecs,
            particleColors = particleColors,
            budget = budget,
            silhouetteInk = silhouetteInk,
            spec = spec,
            portraitV2Enabled = portraitV2Enabled,
            headTiltDeg = headTilt,
            headShiftX = CatRigMath.headShiftX(saccadeX),
            headShiftY = CatRigMath.headShiftY(breath),
            earLeftDeg = CamadaBehavior.blend(
                CatRigMath.earAngleDeg(0, earIdleLeft + pose.earBase, 0f),
                CatRigMath.earAngleDeg(0, 0f, earEvent),
                earEvent,
            ),
            earRightDeg = CamadaBehavior.blend(
                CatRigMath.earAngleDeg(1, earIdleRight + pose.earBase, 0f),
                CatRigMath.earAngleDeg(1, 0f, earEvent),
                earEvent,
            ),
            pupilX = CatRigMath.pupilOffsetX(saccadeX),
            pupilY = CatRigMath.pupilOffsetY(saccadeY),
            pupilScale = CatRigMath.pupilScale(blink, bloom),
            tailIdle = tailIdle + pose.tailCurve * 2f,
            tailEvent = tailWeight,
            bodyBreath = breath + pose.bodySquash * 8f,
            eventWeight = maxOf(headEvent, tailWeight),
            colorLeak = colorLeak,
            inkProgress = inkProgress(),
            eyeColorProgress = eyeColorProgress(),
        )
    }
}
