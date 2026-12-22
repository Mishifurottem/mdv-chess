package mdv.chess.app.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import mdv.chess.app.ui.motion.MdvMotion
import mdv.chess.app.ui.motion.rememberAmbientPhase
import mdv.chess.app.ui.theme.GlobalThemeId
import mdv.chess.app.ui.theme.LocalGlobalThemeId
import kotlin.math.abs
import kotlin.math.sin

/**
 * Plantas de la interfaz, repartidas por módulo.
 *
 * Cada página lleva su propia decoración y se desplaza con la cinta: nunca se
 * dibuja anclada a la pantalla. En vez de encogerse como una imagen, la planta
 * **crece y se retira** con el desplazamiento (tallo, hojas y gato aparecen por
 * etapas y desaparecen al alejarse), de forma continua y reversible en ambos
 * sentidos. El diseño de cada planta vive en [drawPlant]: es el punto de
 * extensión para cambiar formas y composición.
 */
enum class PlantKind { MONSTERA, FERN, VINE, MOSS, SANSEVIERIA }

/**
 * Asignación estable módulo → planta protagonista (sin azar: nunca "se
 * regenera"). Las cuatro familias de decoración (hiedra, helecho, musgo y
 * sansevieria) acompañan el marco de todas las páginas.
 */
fun plantForSection(section: Int): PlantKind = when (Math.floorMod(section, 5)) {
    0 -> PlantKind.MONSTERA
    1 -> PlantKind.FERN
    2 -> PlantKind.VINE
    3 -> PlantKind.SANSEVIERIA
    else -> PlantKind.MOSS
}

/**
 * Carácter ambiental de cada módulo: cuánto sopla el viento, cuánto “hierve”
 * la imperfección del trazo y cuándo asoma el gato. Se devuelven constantes ya
 * construidas, así que leerlas en fase de dibujo no asigna nada.
 */
internal data class PlantSpec(
    val windAmplitude: Float,
    val windPhase: Float,
    val boilAmplitude: Float,
    val catThreshold: Float,
)

private val SpecHome = PlantSpec(windAmplitude = 1.8f, windPhase = 0.00f, boilAmplitude = 1.6f, catThreshold = 0.70f)
private val SpecPlay = PlantSpec(windAmplitude = 0.6f, windPhase = 0.18f, boilAmplitude = 0.8f, catThreshold = 0.80f)
private val SpecAnalyze = PlantSpec(windAmplitude = 1.0f, windPhase = 0.36f, boilAmplitude = 0.4f, catThreshold = 0.86f)
private val SpecTrain = PlantSpec(windAmplitude = 1.4f, windPhase = 0.54f, boilAmplitude = 1.2f, catThreshold = 0.74f)
private val SpecLibrary = PlantSpec(windAmplitude = 1.1f, windPhase = 0.72f, boilAmplitude = 1.0f, catThreshold = 0.64f)

/** Spec del módulo: Inicio invernadero, Jugar en calma, Analizar preciso… */
internal fun plantSpecFor(section: Int): PlantSpec = when (Math.floorMod(section, 5)) {
    0 -> SpecHome
    1 -> SpecPlay
    2 -> SpecAnalyze
    3 -> SpecTrain
    else -> SpecLibrary
}

/**
 * Decoración botánica de una página de la cinta. Se dibuja detrás del contenido
 * del módulo y su crecimiento sigue la posición de la página en el visor.
 */
@Composable
fun BotanicalPageDecor(
    page: Int,
    section: Int,
    stripState: LazyListState,
    modifier: Modifier = Modifier,
) {
    if (LocalGlobalThemeId.current != GlobalThemeId.BOTANICAL) return
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val animatorScale = remember(context) {
        android.provider.Settings.Global.getFloat(
            context.contentResolver,
            android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
    }
    val reduceMotion = animatorScale <= 0f
    // Pasos discretos (stop-motion): la decoración solo se redibuja cuando el
    // crecimiento cambia de paso, no en cada frame del desplazamiento.
    val steppedGrowth = remember(stripState, page) {
        derivedStateOf { ((plantGrowth(stripState, page) * 24f).toInt() / 24f) }
    }
    val windPhase = rememberAmbientPhase()

    Spacer(
        modifier.fillMaxSize().drawWithCache {
            // Un solo Path reutilizable para las hojas: no se crea por frame.
            val leafPath = Path()
            onDrawBehind {
                // Lectura en fase de dibujo: el crecimiento sigue al scroll sin recomponer.
                val growth = if (reduceMotion) 1f else steppedGrowth.value
                // Viento en pasos de 12 fps; con movimiento reducido queda en reposo.
                val spec = plantSpecFor(section)
                val wind = if (reduceMotion) 0f else MdvMotion.sway(
                    phase = MdvMotion.stopMotionPhase(windPhase.value),
                    offset = spec.windPhase,
                    amplitude = spec.windAmplitude,
                )
                drawPlant(
                    section = section,
                    growth = growth,
                    green = cs.primary,
                    lime = cs.secondary,
                    ink = cs.onBackground,
                    leafPath = leafPath,
                    wind = wind,
                )
            }
        },
    )
}

/**
 * Marco vegetal de la página: se dibuja delante del contenido pero recortado a
 * los márgenes, así se ve en todos los módulos sin tapar texto ni botones, y
 * viaja con la cinta.
 */
@Composable
fun BotanicalPageFrame(section: Int, modifier: Modifier = Modifier) {
    if (LocalGlobalThemeId.current != GlobalThemeId.BOTANICAL) return
    val cs = MaterialTheme.colorScheme
    Spacer(
        modifier.fillMaxSize().drawWithCache {
            // El recorte depende solo del tamaño: se reconstruye al medir, no por frame.
            val margin = 18.dp.toPx()
            val frameClip = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(0f, 0f, size.width, size.height))
                addRect(Rect(margin, margin, size.width - margin, size.height - margin))
            }
            val stemPath = Path()
            onDrawBehind {
                clipPath(frameClip) {
                    drawInterfaceFrame(section, cs.primary, cs.secondary, stemPath)
                }
            }
        },
    )
}

/** Vegetación del marco de la interfaz (márgenes), siempre presente. */
private fun DrawScope.drawInterfaceFrame(section: Int, green: Color, lime: Color, stemPath: Path) {
    val w = size.width
    val h = size.height
    val frameColor = green.copy(alpha = 0.15f)
    val mossColor = lime.copy(alpha = 0.12f)

    // Enredadera de borde a borde con anclajes fijos: continúa entre módulos.
    drawConnectorVine(1f, section, w, h, frameColor)
    drawIvyRun(Offset(w * 0.012f, h * (0.15f + 0.03f * (section % 3))), h * 0.26f, 1f, true, frameColor)
    drawIvyRun(Offset(w * 0.988f, h * (0.58f + 0.04f * (section % 2))), h * 0.21f, 1f, false, frameColor)
    drawMoss(Offset(w * 0.30f, h * 0.995f), w * 0.30f, 1f, mossColor)
    drawMoss(Offset(w * 0.74f, h * 0.995f), w * 0.26f, 1f, mossColor)
    drawLine(
        mossColor.copy(alpha = mossColor.alpha * 0.8f),
        Offset(w * 0.30f, h * 0.992f),
        Offset(w * 0.74f, h * 0.992f),
        strokeWidth = 1.5f,
    )
    drawHangingVine(Offset(w * 0.20f, 0f), h * 0.11f, frameColor, stemPath)
    drawHangingVine(Offset(w * 0.84f, 0f), h * 0.08f, frameColor, stemPath)
    drawClover(Offset(w * 0.08f, h * 0.92f), w * 0.022f, mossColor)
    drawClover(Offset(w * 0.93f, h * 0.10f), w * 0.018f, mossColor)
}

/**
 * Progreso de crecimiento de la página según su cercanía al centro del visor:
 * 0 cuando entra por el borde, 1 cuando está centrada. Curva suave y simétrica,
 * así que avanzar y retroceder producen el mismo efecto en espejo.
 */
private fun plantGrowth(stripState: LazyListState, page: Int): Float {
    val info = stripState.layoutInfo
    if (info.visibleItemsInfo.isEmpty()) return 1f
    val item = info.visibleItemsInfo.firstOrNull { it.index == page } ?: return 0f
    if (item.size <= 0) return 0f
    val center = (info.viewportStartOffset + info.viewportEndOffset) / 2f
    val distance = abs(item.offset + item.size / 2f - center) / item.size
    val proximity = (1f - distance).coerceIn(0f, 1f)
    // Suavizado: la planta se concentra cerca del centro y se retira del todo
    // antes de llegar al borde (nada de miniaturas encajadas).
    val eased = proximity * proximity * (3f - 2f * proximity)
    return ((eased - 0.10f) / 0.90f).coerceIn(0f, 1f)
}

private fun DrawScope.drawPlant(
    section: Int,
    growth: Float,
    green: Color,
    lime: Color,
    ink: Color,
    leafPath: Path,
    wind: Float,
) {
    val w = size.width
    val h = size.height
    val g = growth
    // "Boil": imperfección estática y determinista del stop-motion, con el
    // carácter de cada módulo (más viva en Inicio, casi quieta en Analizar).
    val spec = plantSpecFor(section)
    val boil = sin(section * 12.9898f) * spec.boilAmplitude
    val kind = plantForSection(section)
    // Anclaje fijo por módulo, sin listas ni Pair por frame.
    val corner = Math.floorMod(section, 4)
    val mx = if (corner == 1 || corner == 2) 0.96f else 0.04f
    val my = if (corner == 0 || corner == 2) 0.97f else 0.06f

    val main = Offset(w * mx, h * my)

    if (g <= 0.02f) return
    val fade = 0.35f + 0.65f * g
    val leafColor = green.copy(alpha = 0.24f * fade)

    // Rama que conecta la enredadera del marco con la planta protagonista.
    val start = Offset(0f, h * 0.62f)
    val end = Offset(w, h * 0.38f)
    val c1 = connectorC1(section, w, h)
    val c2 = connectorC2(section, w, h)
    val vineMid = cubicPoint(start, c1, c2, end, 0.5f)
    drawConnectingBranch(
        from = vineMid,
        to = main,
        growth = ((g - 0.40f) / 0.60f).coerceIn(0f, 1f),
        color = leafColor.copy(alpha = leafColor.alpha * 0.8f),
    )

    rotate(boil + wind, pivot = main) {
        when (kind) {
            PlantKind.MONSTERA -> drawMonstera(main, w * 0.20f, g, leafColor, leafPath)
            PlantKind.FERN -> drawFern(main, w * 0.22f, g, leafColor)
            PlantKind.VINE -> drawVine(main, w * 0.26f, h * 0.24f, g, leafColor)
            PlantKind.MOSS -> drawMoss(main, w * 0.22f, g, leafColor)
            PlantKind.SANSEVIERIA -> drawSansevieria(main, w * 0.15f, g, leafColor, leafPath)
        }
    }

    // El gato acompaña la planta ya crecida, siempre menor que ella.
    if (g > spec.catThreshold) {
        val catP = (g - spec.catThreshold) / (1f - spec.catThreshold)
        drawCat(
            center = Offset(main.x + w * 0.10f * catP, main.y - h * 0.02f * catP),
            radius = w * 0.026f * catP,
            color = ink.copy(alpha = 0.30f * catP),
            path = leafPath,
        )
    }
}

/** Hoja de monstera que se despliega: primero estrecha, luego abre su anchura. */
private fun DrawScope.drawMonstera(
    center: Offset,
    radius: Float,
    growth: Float,
    color: Color,
    leaf: Path,
) {
    if (radius < 1f || growth <= 0f) return
    val r = radius
    val open = 0.12f + 0.88f * growth
    leaf.rewind()
    leaf.moveTo(center.x, center.y - r * 1.15f)
    leaf.cubicTo(
        center.x + r * 1.45f * open, center.y - r * 0.75f,
        center.x + r * 1.30f * open, center.y + r * 0.65f,
        center.x, center.y + r,
    )
    leaf.cubicTo(
        center.x - r * 1.30f * open, center.y + r * 0.65f,
        center.x - r * 1.45f * open, center.y - r * 0.75f,
        center.x, center.y - r * 1.15f,
    )
    leaf.close()
    drawPath(leaf, color)
    if (growth < 0.45f) return
    drawLine(
        color.copy(alpha = color.alpha * 0.85f),
        Offset(center.x, center.y + r * 0.95f),
        Offset(center.x, center.y - r * 1.1f),
        strokeWidth = (r * 0.035f).coerceAtLeast(1f),
    )
    for (i in 0..2) {
        val y = center.y - r * 0.55f + i * r * 0.45f
        val reach = r * (0.85f - i * 0.12f)
        val vein = color.copy(alpha = color.alpha * 0.55f)
        drawLine(vein, Offset(center.x, y), Offset(center.x - reach, y + r * 0.18f), strokeWidth = (r * 0.025f).coerceAtLeast(1f))
        drawLine(vein, Offset(center.x, y), Offset(center.x + reach, y + r * 0.18f), strokeWidth = (r * 0.025f).coerceAtLeast(1f))
    }
}

/** Helecho que se despliega: el tallo crece y los foliolos salen por detrás de la punta. */
private fun DrawScope.drawFern(base: Offset, len: Float, growth: Float, color: Color) {
    val grown = len * growth
    if (grown < 1f) return
    drawLine(color, base, Offset(base.x, base.y - grown), strokeWidth = (len * 0.02f).coerceAtLeast(1f), cap = StrokeCap.Round)
    val pairs = 7
    for (i in 1..pairs) {
        val t = i / (pairs + 1f)
        if (t > growth) break
        val y = base.y - len * t
        val leaflet = len * 0.30f * (1f - t * 0.55f)
        rotate(-32f, pivot = Offset(base.x, y)) {
            drawOval(color, topLeft = Offset(base.x, y - leaflet * 0.16f), size = Size(leaflet, leaflet * 0.32f))
        }
        rotate(32f, pivot = Offset(base.x, y)) {
            drawOval(color, topLeft = Offset(base.x - leaflet, y - leaflet * 0.16f), size = Size(leaflet, leaflet * 0.32f))
        }
    }
}

/** Enredadera que se enrosca: el tallo se dibuja hasta donde ha crecido. */
private fun DrawScope.drawVine(base: Offset, len: Float, height: Float, growth: Float, color: Color) {
    if (growth <= 0f) return
    val p0 = base
    val p1 = Offset(base.x + len * 0.30f, base.y - height * 0.15f)
    val p2 = Offset(base.x - len * 0.10f, base.y - height * 0.55f)
    val p3 = Offset(base.x + len * 0.35f, base.y - height)
    val steps = 20
    var prev = p0
    for (i in 1..steps) {
        val t = i / steps.toFloat()
        if (t > growth) break
        val pt = cubicPoint(p0, p1, p2, p3, t)
        drawLine(color, prev, pt, strokeWidth = (len * 0.012f).coerceAtLeast(1f), cap = StrokeCap.Round)
        prev = pt
    }
    val leaves = 6
    for (i in 1..leaves) {
        val t = i / (leaves + 1f)
        if (t > growth) break
        val pt = cubicPoint(p0, p1, p2, p3, t)
        val leaf = len * 0.12f
        drawOval(
            color.copy(alpha = color.alpha * 0.9f),
            topLeft = Offset(pt.x - leaf * 0.5f, pt.y - leaf * 0.25f),
            size = Size(leaf, leaf * 0.5f),
        )
    }
}

/** Puntos de control de la enredadera transversal (compartidos con la rama). */
private fun connectorC1(section: Int, w: Float, h: Float): Offset =
    Offset(w * 0.30f, h * (0.52f + 0.05f * sin(section * 2.1f)))

private fun connectorC2(section: Int, w: Float, h: Float): Offset =
    Offset(w * 0.70f, h * (0.30f + 0.05f * sin(section * 1.7f)))

private fun cubicPoint(p0: Offset, p1: Offset, p2: Offset, p3: Offset, t: Float): Offset {
    val u = 1f - t
    return Offset(
        u * u * u * p0.x + 3f * u * u * t * p1.x + 3f * u * t * t * p2.x + t * t * t * p3.x,
        u * u * u * p0.y + 3f * u * u * t * p1.y + 3f * u * t * t * p2.y + t * t * t * p3.y,
    )
}

/**
 * Enredadera transversal con anclajes fijos en los bordes de la página: como
 * todos los módulos entran y salen a la misma altura, al deslizar la planta
 * continúa de una sección a la siguiente. Devuelve un punto medio para enlazar
 * la rama de la planta protagonista.
 */
private fun DrawScope.drawConnectorVine(
    growth: Float,
    section: Int,
    w: Float,
    h: Float,
    color: Color,
): Offset {
    if (growth <= 0f) return Offset.Unspecified
    val start = Offset(0f, h * 0.62f)
    val end = Offset(w, h * 0.38f)
    val c1 = connectorC1(section, w, h)
    val c2 = connectorC2(section, w, h)
    var prev = start
    var mid = Offset.Unspecified
    val steps = 28
    for (i in 1..steps) {
        val t = i / steps.toFloat()
        if (t > growth) break
        val pt = cubicPoint(start, c1, c2, end, t)
        drawLine(color, prev, pt, strokeWidth = (w * 0.004f).coerceAtLeast(1f), cap = StrokeCap.Round)
        prev = pt
        if (i == steps / 2) mid = pt
        if (i % 3 == 0) {
            val side = if (i % 6 == 0) 1f else -1f
            drawOval(
                color.copy(alpha = color.alpha * 0.9f),
                topLeft = Offset(pt.x - w * 0.009f, pt.y - w * 0.004f + side * w * 0.005f),
                size = Size(w * 0.018f, w * 0.009f),
            )
        }
    }
    return mid
}

/** Rama curva que enlaza la enredadera con la planta del módulo. */
private fun DrawScope.drawConnectingBranch(from: Offset, to: Offset, growth: Float, color: Color) {
    if (growth <= 0f) return
    val control = Offset((from.x + to.x) / 2f + 20f, (from.y + to.y) / 2f - 30f)
    var prev = from
    val steps = 14
    for (i in 1..steps) {
        val t = i / steps.toFloat()
        if (t > growth) break
        val u = 1f - t
        val pt = Offset(
            u * u * from.x + 2f * u * t * control.x + t * t * to.x,
            u * u * from.y + 2f * u * t * control.y + t * t * to.y,
        )
        drawLine(color, prev, pt, strokeWidth = 1.5f, cap = StrokeCap.Round)
        prev = pt
        if (i % 4 == 0) {
            drawOval(color, topLeft = Offset(pt.x - 5f, pt.y - 2f), size = Size(10f, 5f))
        }
    }
}

/** Suculenta que abre sus anillos de hojas por etapas. */
/**
 * Musgo/liquen como textura de base: matas irregulares con contorno marcado
 * (puntos más densos arriba) para que no se lea como una mancha.
 */
private fun DrawScope.drawMoss(base: Offset, width: Float, growth: Float, color: Color) {
    if (width < 1f || growth <= 0f) return
    val clumps = 10
    for (i in 0 until clumps) {
        val t = i / (clumps - 1f)
        if (t > growth) break
        val x = base.x - width / 2f + width * t
        val r = width * 0.035f * (0.6f + 0.5f * sin(i * 7.3f))
        drawOval(color, topLeft = Offset(x - r, base.y - r * 1.2f), size = Size(r * 2f, r * 1.2f))
        drawCircle(color.copy(alpha = color.alpha * 1.4f), r * 0.45f, Offset(x + r * 0.4f, base.y - r * 1.5f))
    }
}

/** Hiedra de hoja chica: tallo lateral con hojas alternas, tramo corto. */
private fun DrawScope.drawIvyRun(base: Offset, len: Float, growth: Float, downward: Boolean, color: Color) {
    if (len < 1f || growth <= 0f) return
    val dir = if (downward) 1f else -1f
    val grown = len * growth
    drawLine(color, base, Offset(base.x, base.y + dir * grown), strokeWidth = 1.5f)
    val leaves = 8
    for (i in 1..leaves) {
        val t = i / (leaves + 1f)
        if (t > growth) break
        val y = base.y + dir * len * t
        val side = if (i % 2 == 0) 1f else -1f
        val leaf = len * 0.10f * (1f - t * 0.35f)
        drawOval(
            color,
            topLeft = Offset(base.x + side * (leaf * 0.15f) - leaf * 0.5f, y - leaf * 0.30f),
            size = Size(leaf, leaf * 0.55f),
        )
    }
}

/** Liana corta colgando del borde superior. */
private fun DrawScope.drawHangingVine(base: Offset, len: Float, color: Color, stem: Path) {
    if (len < 1f) return
    val end = Offset(base.x + len * 0.18f, base.y + len)
    stem.rewind()
    stem.moveTo(base.x, base.y)
    stem.quadraticBezierTo(base.x - len * 0.22f, base.y + len * 0.55f, end.x, end.y)
    drawPath(stem, color, style = Stroke(width = 1.5f))
    for (i in 1..4) {
        val t = i / 5f
        val u = 1f - t
        val x = u * u * base.x + 2f * u * t * (base.x - len * 0.22f) + t * t * end.x
        val y = u * u * base.y + 2f * u * t * (base.y + len * 0.55f) + t * t * end.y
        val leaf = len * 0.16f
        drawOval(color, topLeft = Offset(x - leaf * 0.5f, y - leaf * 0.2f), size = Size(leaf, leaf * 0.42f))
    }
}

/** Trébol de tres hojas. */
private fun DrawScope.drawClover(center: Offset, r: Float, color: Color) {
    if (r < 1f) return
    drawLine(color, Offset(center.x, center.y + r * 0.2f), Offset(center.x, center.y + r * 1.1f), strokeWidth = 1f)
    for (i in 0..2) {
        rotate(i * 120f, pivot = center) {
            drawOval(color, topLeft = Offset(center.x - r * 0.45f, center.y - r), size = Size(r * 0.9f, r * 0.95f))
        }
    }
}

/** Sansevieria: pocas hojas verticales, geometría mínima y punta afilada. */
private fun DrawScope.drawSansevieria(
    base: Offset,
    len: Float,
    growth: Float,
    color: Color,
    blade: Path,
) {
    if (len < 1f || growth <= 0f) return
    for (i in 0 until 4) {
        // Factores fijos por índice: sin listas de Pair ni lambdas por frame.
        val factor = when (i) { 0 -> 0.95f; 1 -> 0.70f; 2 -> 0.82f; else -> 0.55f }
        val lean = when (i) { 0 -> -1.2f; 1 -> 0.8f; 2 -> -0.3f; else -> 1.4f }
        val bladeLen = len * factor * growth
        if (bladeLen < 2f) continue
        val halfWidth = len * 0.035f
        val rootX = base.x + (i - 1.5f) * halfWidth * 1.6f
        val tip = Offset(rootX + lean * bladeLen * 0.16f, base.y - bladeLen)
        blade.rewind()
        blade.moveTo(rootX - halfWidth, base.y)
        blade.cubicTo(
            rootX - halfWidth * 1.2f, base.y - bladeLen * 0.55f,
            tip.x - halfWidth * 0.5f, tip.y + bladeLen * 0.20f,
            tip.x, tip.y,
        )
        blade.cubicTo(
            tip.x + halfWidth * 0.5f, tip.y + bladeLen * 0.20f,
            rootX + halfWidth * 1.2f, base.y - bladeLen * 0.55f,
            rootX + halfWidth, base.y,
        )
        blade.close()
        drawPath(blade, color.copy(alpha = color.alpha * (0.75f + 0.1f * i)))
    }
}

/** Gato estilizado: cabeza, orejas y cuerpo. Siempre menor que la planta. */
private fun DrawScope.drawCat(center: Offset, radius: Float, color: Color, path: Path) {
    if (radius < 1f) return
    val r = radius
    drawOval(color, topLeft = Offset(center.x - r, center.y + r * 0.2f), size = Size(r * 2f, r * 1.15f))
    drawCircle(color, r * 0.72f, center)
    path.rewind()
    path.moveTo(center.x - r * 0.60f, center.y - r * 0.30f)
    path.lineTo(center.x - r * 0.42f, center.y - r * 1.20f)
    path.lineTo(center.x - r * 0.02f, center.y - r * 0.58f)
    path.close()
    path.moveTo(center.x + r * 0.60f, center.y - r * 0.30f)
    path.lineTo(center.x + r * 0.42f, center.y - r * 1.20f)
    path.lineTo(center.x + r * 0.02f, center.y - r * 0.58f)
    path.close()
    drawPath(path, color)
}

/** Enredadera sobre el tablero: decoración ligera en la esquina, no tapa piezas. */
internal fun DrawScope.drawBoardVine(color: Color) {
    val s = size.width
    val stem = Path().apply {
        moveTo(0f, 0f)
        cubicTo(s * 0.12f, s * 0.02f, s * 0.04f, s * 0.10f, s * 0.16f, s * 0.14f)
    }
    drawPath(stem, color.copy(alpha = 0.28f), style = Stroke(width = (s * 0.006f).coerceAtLeast(1f)))
    drawOval(color.copy(alpha = 0.22f), topLeft = Offset(s * 0.04f, s * 0.01f), size = Size(s * 0.055f, s * 0.028f))
    drawOval(color.copy(alpha = 0.20f), topLeft = Offset(s * 0.11f, s * 0.05f), size = Size(s * 0.045f, s * 0.022f))
    drawOval(color.copy(alpha = 0.18f), topLeft = Offset(s * 0.02f, s * 0.08f), size = Size(s * 0.04f, s * 0.02f))
}
