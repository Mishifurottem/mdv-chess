package mdv.chess.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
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
enum class PlantKind { MONSTERA, FERN, VINE, SUCCULENT, BONSAI }

/** Asignación estable módulo → planta (sin azar: nunca "se regenera"). */
fun plantForSection(section: Int): PlantKind =
    PlantKind.entries[Math.floorMod(section, PlantKind.entries.size)]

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

    Canvas(modifier.fillMaxSize()) {
        // Lectura en fase de dibujo: el crecimiento sigue al scroll sin recomponer.
        val growth = if (reduceMotion) 1f else steppedGrowth.value
        drawPlant(
            section = section,
            growth = growth,
            green = cs.primary,
            lime = cs.secondary,
            ink = cs.onBackground,
        )
    }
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
) {
    if (growth <= 0.02f) return
    val w = size.width
    val h = size.height
    val g = growth
    // "Boil": imperfección estática y determinista del stop-motion.
    val boil = sin(section * 12.9898f) * 1.4f
    val kind = plantForSection(section)
    val corners = listOf(0.04f to 0.97f, 0.96f to 0.06f, 0.96f to 0.97f, 0.04f to 0.06f)
    val (mx, my) = corners[Math.floorMod(section, corners.size)]
    val (sx, sy) = corners[Math.floorMod(section + 2, corners.size)]

    val main = Offset(w * mx, h * my)
    val second = Offset(w * sx, h * sy)
    val fade = 0.35f + 0.65f * g
    val leafColor = green.copy(alpha = 0.24f * fade)
    val sprigColor = lime.copy(alpha = 0.18f * fade)

    rotate(boil, pivot = main) {
        when (kind) {
            PlantKind.MONSTERA -> drawMonstera(main, w * 0.20f, g, leafColor)
            PlantKind.FERN -> drawFern(main, w * 0.22f, g, leafColor)
            PlantKind.VINE -> drawVine(main, w * 0.30f, h * 0.30f, g, leafColor)
            PlantKind.SUCCULENT -> drawSucculent(main, w * 0.10f, g, leafColor)
            PlantKind.BONSAI -> drawBonsai(main, w * 0.16f, g, leafColor)
        }
    }
    // La rama secundaria brota después de la principal.
    if (g > 0.35f) {
        drawSprig(second, w * 0.14f, (g - 0.35f) / 0.65f, if (my > 0.5f) -25f else 205f, sprigColor)
    }
    // El gato acompaña la planta ya crecida, siempre menor que ella.
    if (g > 0.72f) {
        val catP = (g - 0.72f) / 0.28f
        drawCat(
            center = Offset(main.x + w * 0.10f * catP, main.y - h * 0.02f * catP),
            radius = w * 0.026f * catP,
            color = ink.copy(alpha = 0.30f * catP),
        )
    }
}

/** Hoja de monstera que se despliega: primero estrecha, luego abre su anchura. */
private fun DrawScope.drawMonstera(center: Offset, radius: Float, growth: Float, color: Color) {
    if (radius < 1f || growth <= 0f) return
    val r = radius
    val open = 0.12f + 0.88f * growth
    val leaf = Path().apply {
        moveTo(center.x, center.y - r * 1.15f)
        cubicTo(
            center.x + r * 1.45f * open, center.y - r * 0.75f,
            center.x + r * 1.30f * open, center.y + r * 0.65f,
            center.x, center.y + r,
        )
        cubicTo(
            center.x - r * 1.30f * open, center.y + r * 0.65f,
            center.x - r * 1.45f * open, center.y - r * 0.75f,
            center.x, center.y - r * 1.15f,
        )
        close()
    }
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

private fun cubicPoint(p0: Offset, p1: Offset, p2: Offset, p3: Offset, t: Float): Offset {
    val u = 1f - t
    return Offset(
        u * u * u * p0.x + 3f * u * u * t * p1.x + 3f * u * t * t * p2.x + t * t * t * p3.x,
        u * u * u * p0.y + 3f * u * u * t * p1.y + 3f * u * t * t * p2.y + t * t * t * p3.y,
    )
}

/** Suculenta que abre sus anillos de hojas por etapas. */
private fun DrawScope.drawSucculent(center: Offset, radius: Float, growth: Float, color: Color) {
    if (radius < 1f || growth <= 0f) return
    val rings = (growth * 3f).toInt().coerceIn(1, 3)
    for (ring in 0 until rings) {
        val r = radius * (1f - ring * 0.25f)
        val petals = 6 + ring * 2
        val ringGrowth = ((growth * 3f) - ring).coerceIn(0f, 1f)
        for (i in 0 until petals) {
            val angle = i * (360f / petals) + ring * 15f
            rotate(angle, pivot = center) {
                drawOval(
                    color.copy(alpha = color.alpha * (0.75f + ring * 0.1f)),
                    topLeft = Offset(center.x - r * 0.18f, center.y - r * ringGrowth),
                    size = Size(r * 0.36f, r * ringGrowth),
                )
            }
        }
    }
}

/** Bonsái que crece: tronco y copa se desarrollan con el progreso. */
private fun DrawScope.drawBonsai(base: Offset, len: Float, growth: Float, color: Color) {
    if (len < 1f || growth <= 0f) return
    val trunkHeight = len * 0.95f * growth
    val trunk = Path().apply {
        moveTo(base.x, base.y)
        cubicTo(
            base.x - len * 0.10f, base.y - trunkHeight * 0.47f,
            base.x + len * 0.25f, base.y - trunkHeight * 0.58f,
            base.x + len * 0.18f, base.y - trunkHeight,
        )
    }
    drawPath(trunk, color, style = Stroke(width = (len * 0.06f).coerceAtLeast(1f), cap = StrokeCap.Round))
    if (growth < 0.5f) return
    val canopy = (growth - 0.5f) / 0.5f
    drawOval(
        color.copy(alpha = color.alpha * 0.85f),
        topLeft = Offset(base.x - len * 0.22f, base.y - trunkHeight - len * 0.12f * canopy),
        size = Size(len * 0.52f * canopy, len * 0.24f * canopy),
    )
    drawOval(
        color.copy(alpha = color.alpha * 0.7f),
        topLeft = Offset(base.x + len * 0.02f, base.y - len * 0.82f * growth - len * 0.09f * canopy),
        size = Size(len * 0.38f * canopy, len * 0.18f * canopy),
    )
}

/** Rama de hojas alternas; se revela hoja a hoja con [growth]. */
private fun DrawScope.drawSprig(base: Offset, len: Float, growth: Float, angleDeg: Float, color: Color) {
    if (len < 1f || growth <= 0f) return
    rotate(angleDeg, pivot = base) {
        drawLine(color, base, Offset(base.x, base.y - len * growth), strokeWidth = (len * 0.02f).coerceAtLeast(1f), cap = StrokeCap.Round)
        val leaves = 5
        for (i in 1..leaves) {
            val t = i / (leaves + 1f)
            if (t > growth) break
            val y = base.y - len * t
            val leaf = len * 0.28f * (1f - t * 0.4f)
            drawOval(color, topLeft = Offset(base.x - leaf, y - leaf * 0.28f), size = Size(leaf, leaf * 0.5f))
            drawOval(color, topLeft = Offset(base.x, y - leaf * 0.2f), size = Size(leaf * 0.9f, leaf * 0.42f))
        }
    }
}

/** Gato estilizado: cabeza, orejas y cuerpo. Siempre menor que la planta. */
private fun DrawScope.drawCat(center: Offset, radius: Float, color: Color) {
    if (radius < 1f) return
    val r = radius
    drawOval(color, topLeft = Offset(center.x - r, center.y + r * 0.2f), size = Size(r * 2f, r * 1.15f))
    drawCircle(color, r * 0.72f, center)
    val ears = Path().apply {
        moveTo(center.x - r * 0.60f, center.y - r * 0.30f)
        lineTo(center.x - r * 0.42f, center.y - r * 1.20f)
        lineTo(center.x - r * 0.02f, center.y - r * 0.58f)
        close()
        moveTo(center.x + r * 0.60f, center.y - r * 0.30f)
        lineTo(center.x + r * 0.42f, center.y - r * 1.20f)
        lineTo(center.x + r * 0.02f, center.y - r * 0.58f)
        close()
    }
    drawPath(ears, color)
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
