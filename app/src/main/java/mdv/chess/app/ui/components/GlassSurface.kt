package mdv.chess.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mdv.chess.app.ui.theme.GlobalThemeId
import mdv.chess.app.ui.theme.LocalGlobalThemeId
import mdv.chess.app.ui.theme.MonoFamily

/**
 * Panel táctico: superficie plana, borde fino y acento opcional.
 * Sin sombras grandes ni degradados decorativos.
 */
@Composable
fun Panel(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    accent: Color? = null,
    shape: Shape = RoundedCornerShape(14.dp),
    hero: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val botanical = LocalGlobalThemeId.current == GlobalThemeId.BOTANICAL
    // Forma de hoja solo en el héroe botánico; el resto conserva su radio.
    val effectiveShape = if (hero && botanical) {
        RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomEnd = 4.dp, bottomStart = 18.dp)
    } else {
        shape
    }
    CompositionLocalProvider(LocalContentColor provides cs.onSurface) {
        Column(
            modifier
                .clip(effectiveShape)
                .background(cs.surface)
                .border(1.dp, accent?.copy(alpha = 0.45f) ?: cs.outline.copy(alpha = 0.55f), effectiveShape)
                .padding(contentPadding),
        ) {
        if (title != null) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(12.dp))
        }
            content()
        }
    }
}

/** Texto monoespaciado para datos del motor, relojes y cifras. */
@Composable
fun Mono(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    size: TextUnit = 13.sp,
    weight: FontWeight = FontWeight.Normal,
    style: TextStyle? = null,
) {
    // El estilo por defecto se recordaba mal: antes se asignaba un TextStyle
    // nuevo en cada llamada a Mono.
    val resolved = style ?: remember(size, weight) {
        TextStyle(fontFamily = MonoFamily, fontSize = size, fontWeight = weight, letterSpacing = 0.3.sp)
    }
    Text(text, modifier = modifier, color = color, style = resolved)
}

/** Fondo táctico: base oscura, retícula sutil y un resplandor contenido. */
@Composable
fun TacticalBackdrop(modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val dark = cs.background.luminance() < 0.4f
    Canvas(modifier.fillMaxSize().graphicsLayer { }) {
        drawRect(cs.background)
        val w = size.width
        val h = size.height
        // Resplandor superior izquierdo (verde) y derecho (cian), muy suaves.
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    cs.primary.copy(alpha = if (dark) 0.10f else 0.08f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.1f, 0f),
                radius = w * 0.9f,
            ),
            radius = w * 0.9f,
            center = Offset(w * 0.1f, 0f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    cs.secondary.copy(alpha = if (dark) 0.07f else 0.06f),
                    Color.Transparent,
                ),
                center = Offset(w, h * 0.25f),
                radius = w * 0.8f,
            ),
            radius = w * 0.8f,
            center = Offset(w, h * 0.25f),
        )
        // Viñeta: acabado mate, sin brillo en los bordes.
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Transparent,
                    cs.background.copy(alpha = if (dark) 0.9f else 0.45f),
                ),
                center = Offset(w / 2f, h / 2f),
                radius = maxOf(w, h) * 0.75f,
            ),
        )
        // Retícula
        val step = 28.dp.toPx()
        val gridColor = cs.onSurface.copy(alpha = if (dark) 0.025f else 0.035f)
        var x = 0f
        while (x < w) {
            drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
            x += step
        }
        var y = 0f
        while (y < h) {
            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
            y += step
        }
    }
}

/** Compatibilidad con pantallas antiguas: mismo panel táctico. */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp),
    tint: Color = Color.White,
    tintAlpha: Float = 0.30f,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier
            .clip(shape)
            .background(cs.surface)
            .border(1.dp, cs.outline.copy(alpha = 0.55f), shape)
            .padding(contentPadding),
        content = content,
    )
}

/** Compatibilidad: fondo táctico. */
@Composable
fun LiquidBackdrop(modifier: Modifier = Modifier) = TacticalBackdrop(modifier)
