package mdv.chess.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import mdv.chess.app.ui.theme.GlobalThemeId
import mdv.chess.app.ui.theme.LocalGlobalThemeId
import kotlin.math.floor
import kotlin.math.sin

/**
 * Brote botánico de navegación: al cambiar el módulo enfocado, una hoja de
 * monstera se despliega en pasos (stop-motion) y el gato asoma detrás, siempre
 * más pequeño que la hoja. Solo se dibuja con el tema Botánico y respeta la
 * escala de animación del sistema (0 = sin animación).
 */
@Composable
fun LeafFlourish(page: State<Int>, modifier: Modifier = Modifier) {
    if (LocalGlobalThemeId.current != GlobalThemeId.BOTANICAL) return
    val context = LocalContext.current
    val animatorScale = remember(context) {
        android.provider.Settings.Global.getFloat(
            context.contentResolver,
            android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
    }
    val cs = MaterialTheme.colorScheme
    val progress = remember { Animatable(1f) }
    val current = page.value
    var previous by remember { mutableIntStateOf(current) }

    LaunchedEffect(current) {
        if (previous == current) return@LaunchedEffect
        previous = current
        if (animatorScale <= 0f) {
            progress.snapTo(1f)
        } else {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 560, easing = SteppedEasing(steps = 9)),
            )
        }
    }

    Canvas(modifier.size(104.dp)) {
        drawFlourish(progress.value, cs.primary, cs.onBackground)
    }
}

/** Cuantiza el tiempo: saltos discretos de stop-motion en vez de interpolación. */
private class SteppedEasing(private val steps: Int) : Easing {
    override fun transform(fraction: Float): Float {
        val clamped = fraction.coerceIn(0f, 1f)
        return floor(clamped * steps) / steps
    }
}

private fun DrawScope.drawFlourish(progress: Float, green: Color, ink: Color) {
    if (progress <= 0.01f) return
    val w = size.width
    val h = size.height
    // "Boil" por paso: imperfección deliberada del stop-motion.
    val step = floor(progress * 9f)
    val boil = sin(step * 12.9898f) * 1.6f

    val leafRadius = w * 0.30f * progress
    rotate(degrees = -16f + boil, pivot = Offset(w * 0.18f, h * 0.98f)) {
        if (leafRadius > 1f) {
            drawMonstera(
                center = Offset(w * 0.34f, h * 0.70f),
                radius = leafRadius,
                color = green.copy(alpha = 0.45f),
            )
        }
    }

    val catProgress = ((progress - 0.5f) / 0.5f).coerceIn(0f, 1f)
    if (catProgress > 0f) {
        drawCat(
            center = Offset(w * 0.72f, h * (0.98f - 0.10f * catProgress)),
            radius = w * 0.075f * (0.5f + 0.5f * catProgress),
            color = ink.copy(alpha = 0.45f),
        )
    }
}

/** Hoja de monstera estilizada: silueta acorazonada, nervadura central y laterales. */
private fun DrawScope.drawMonstera(center: Offset, radius: Float, color: Color) {
    val r = radius
    val leaf = Path().apply {
        moveTo(center.x, center.y - r * 1.15f)
        cubicTo(
            center.x + r * 1.45f, center.y - r * 0.75f,
            center.x + r * 1.30f, center.y + r * 0.65f,
            center.x, center.y + r,
        )
        cubicTo(
            center.x - r * 1.30f, center.y + r * 0.65f,
            center.x - r * 1.45f, center.y - r * 0.75f,
            center.x, center.y - r * 1.15f,
        )
        close()
    }
    drawPath(leaf, color)
    drawLine(
        color = color.copy(alpha = color.alpha * 0.85f),
        start = Offset(center.x, center.y + r * 0.95f),
        end = Offset(center.x, center.y - r * 1.1f),
        strokeWidth = (r * 0.035f).coerceAtLeast(1f),
    )
    for (i in 0..2) {
        val y = center.y - r * 0.55f + i * r * 0.45f
        val reach = r * (0.85f - i * 0.12f)
        drawLine(
            color = color.copy(alpha = color.alpha * 0.55f),
            start = Offset(center.x, y),
            end = Offset(center.x - reach, y + r * 0.18f),
            strokeWidth = (r * 0.025f).coerceAtLeast(1f),
        )
        drawLine(
            color = color.copy(alpha = color.alpha * 0.55f),
            start = Offset(center.x, y),
            end = Offset(center.x + reach, y + r * 0.18f),
            strokeWidth = (r * 0.025f).coerceAtLeast(1f),
        )
    }
}

/** Gato asomando: cabeza, orejas y cuerpo, deliberadamente menor que la hoja. */
private fun DrawScope.drawCat(center: Offset, radius: Float, color: Color) {
    val r = radius
    drawOval(
        color,
        topLeft = Offset(center.x - r, center.y + r * 0.2f),
        size = Size(r * 2f, r * 1.15f),
    )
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
