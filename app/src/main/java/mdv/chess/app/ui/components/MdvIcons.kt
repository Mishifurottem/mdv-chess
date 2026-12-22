package mdv.chess.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Iconografía propia (DESIGN_SYSTEM §7): trazo de línea sobre una retícula de
 * 24×24, sin emojis ni imágenes. Todo se dibuja en Canvas con líneas, arcos y un
 * `Path` recordado; no se crean objetos por frame.
 */
enum class MdvIcon {
    Settings,
    Tools,
    Fullscreen,
    ExitFullscreen,
    Close,
    Flip,
    Flag,
    Draw,
    Star,
    StarFilled,
    ChevronDown,
    ChevronRight,
    Check,
}

@Composable
fun MdvIcon(
    icon: MdvIcon,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    size: Dp = 20.dp,
) {
    val strokePx = with(LocalDensity.current) { 1.7.dp.toPx() }
    val stroke = remember(strokePx) {
        Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
    }
    val starPath = remember { Path() }
    Canvas(modifier.size(size)) {
        drawMdvIcon(icon, tint, stroke, starPath)
    }
}

/** Botón cuadrado de icono con la misma piel que [MdvButton]. */
@Composable
fun MdvIconButton(
    icon: MdvIcon,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: MdvButtonVariant = MdvButtonVariant.Outline,
    size: MdvButtonSize = MdvButtonSize.Sm,
    enabled: Boolean = true,
) {
    val cs = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.small
    val background = when (variant) {
        MdvButtonVariant.Filled -> cs.primary
        MdvButtonVariant.Outline, MdvButtonVariant.Ghost -> Color.Transparent
        MdvButtonVariant.Danger -> cs.error.copy(alpha = 0.10f)
    }
    val foreground = when (variant) {
        MdvButtonVariant.Filled -> cs.onPrimary
        MdvButtonVariant.Outline -> cs.onSurface
        MdvButtonVariant.Ghost -> cs.onSurfaceVariant
        MdvButtonVariant.Danger -> cs.error
    }
    val border = when (variant) {
        MdvButtonVariant.Filled, MdvButtonVariant.Ghost -> Color.Transparent
        MdvButtonVariant.Outline -> cs.outline.copy(alpha = 0.7f)
        MdvButtonVariant.Danger -> cs.error.copy(alpha = 0.4f)
    }
    val side = if (size == MdvButtonSize.Md) 46.dp else 36.dp
    Box(
        modifier
            .size(side)
            .clip(shape)
            .background(background)
            .border(1.dp, border, shape)
            .clickable(enabled = enabled, role = Role.Button, onClickLabel = contentDescription, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        MdvIcon(icon, tint = foreground, size = if (size == MdvButtonSize.Md) 22.dp else 18.dp)
    }
}

private fun DrawScope.line24(
    color: Color,
    u: Float,
    stroke: Stroke,
    x1: Float,
    y1: Float,
    x2: Float,
    y2: Float,
) {
    drawLine(
        color = color,
        start = Offset(x1 * u, y1 * u),
        end = Offset(x2 * u, y2 * u),
        strokeWidth = stroke.width,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.arc24(
    color: Color,
    u: Float,
    stroke: Stroke,
    left: Float,
    top: Float,
    side: Float,
    start: Float,
    sweep: Float,
    fill: Boolean = false,
) {
    drawArc(
        color = color,
        startAngle = start,
        sweepAngle = sweep,
        useCenter = fill,
        topLeft = Offset(left * u, top * u),
        size = Size(side * u, side * u),
        style = if (fill) androidx.compose.ui.graphics.drawscope.Fill else stroke,
    )
}

private fun DrawScope.drawMdvIcon(icon: MdvIcon, color: Color, stroke: Stroke, starPath: Path) {
    val u = size.minDimension / 24f
    when (icon) {
        MdvIcon.Close -> {
            line24(color, u, stroke, 6f, 6f, 18f, 18f)
            line24(color, u, stroke, 18f, 6f, 6f, 18f)
        }
        MdvIcon.Fullscreen -> {
            line24(color, u, stroke, 4f, 9f, 4f, 4f); line24(color, u, stroke, 4f, 4f, 9f, 4f)
            line24(color, u, stroke, 15f, 4f, 20f, 4f); line24(color, u, stroke, 20f, 4f, 20f, 9f)
            line24(color, u, stroke, 4f, 15f, 4f, 20f); line24(color, u, stroke, 4f, 20f, 9f, 20f)
            line24(color, u, stroke, 15f, 20f, 20f, 20f); line24(color, u, stroke, 20f, 20f, 20f, 15f)
        }
        MdvIcon.ExitFullscreen -> {
            line24(color, u, stroke, 9f, 4f, 9f, 9f); line24(color, u, stroke, 9f, 9f, 4f, 9f)
            line24(color, u, stroke, 15f, 4f, 15f, 9f); line24(color, u, stroke, 15f, 9f, 20f, 9f)
            line24(color, u, stroke, 9f, 20f, 9f, 15f); line24(color, u, stroke, 9f, 15f, 4f, 15f)
            line24(color, u, stroke, 15f, 20f, 15f, 15f); line24(color, u, stroke, 15f, 15f, 20f, 15f)
        }
        MdvIcon.Settings -> {
            drawCircle(color, radius = 4.6f * u, center = Offset(12f * u, 12f * u), style = stroke)
            for (i in 0 until 8) {
                val angle = i * (PI / 4.0)
                val cx = cos(angle).toFloat()
                val cy = sin(angle).toFloat()
                line24(color, u, stroke, 12f + cx * 6.6f, 12f + cy * 6.6f, 12f + cx * 8.6f, 12f + cy * 8.6f)
            }
        }
        MdvIcon.Tools -> {
            line24(color, u, stroke, 5f, 19f, 13f, 11f)
            drawCircle(color, radius = 3.4f * u, center = Offset(16f * u, 8f * u), style = stroke)
        }
        MdvIcon.Flip -> {
            line24(color, u, stroke, 12f, 4f, 12f, 20f)
            line24(color, u, stroke, 8f, 8f, 12f, 4f); line24(color, u, stroke, 12f, 4f, 16f, 8f)
            line24(color, u, stroke, 8f, 16f, 12f, 20f); line24(color, u, stroke, 12f, 20f, 16f, 16f)
        }
        MdvIcon.Flag -> {
            line24(color, u, stroke, 6f, 4f, 6f, 20f)
            line24(color, u, stroke, 6f, 5f, 18f, 8f)
            line24(color, u, stroke, 18f, 8f, 6f, 11f)
        }
        MdvIcon.Draw -> {
            drawCircle(color, radius = 7f * u, center = Offset(12f * u, 12f * u), style = stroke)
            arc24(color, u, stroke, 5f, 5f, 14f, 90f, 180f, fill = true)
        }
        MdvIcon.Star, MdvIcon.StarFilled -> {
            starPath.rewind()
            for (i in 0 until 10) {
                val angle = -PI / 2 + i * PI / 5
                val radius = if (i % 2 == 0) 8.5f else 3.6f
                val x = (12f + cos(angle).toFloat() * radius) * u
                val y = (12f + sin(angle).toFloat() * radius) * u
                if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
            }
            starPath.close()
            if (icon == MdvIcon.StarFilled) {
                drawPath(starPath, color)
            } else {
                drawPath(starPath, color, style = stroke)
            }
        }
        MdvIcon.ChevronDown -> {
            line24(color, u, stroke, 6f, 9f, 12f, 15f)
            line24(color, u, stroke, 12f, 15f, 18f, 9f)
        }
        MdvIcon.ChevronRight -> {
            line24(color, u, stroke, 9f, 6f, 15f, 12f)
            line24(color, u, stroke, 15f, 12f, 9f, 18f)
        }
        MdvIcon.Check -> {
            line24(color, u, stroke, 5f, 13f, 10f, 18f)
            line24(color, u, stroke, 10f, 18f, 19f, 6f)
        }
    }
}
