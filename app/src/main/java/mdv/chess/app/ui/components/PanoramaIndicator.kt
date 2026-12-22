package mdv.chess.app.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import mdv.chess.app.ui.motion.MdvMotion

/**
 * Indicador compacto de la cinta panorámica: un punto por apartado, el activo
 * más grande, y la etiqueta del actual. Tocar un punto salta a ese apartado
 * (atajo directo sin menús ni pestañas).
 */
@Composable
fun PanoramaIndicator(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onItemBounds: ((Int, Rect) -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            // Solo se anima dibujo: escala del punto interior; el layout queda fijo.
            val dotScale by animateFloatAsState(
                targetValue = if (selected) 1f else 0.67f,
                animationSpec = tween(MdvMotion.BASE),
                label = "panorama-dot-scale",
            )
            val dotColor by animateColorAsState(
                targetValue = if (selected) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.35f),
                animationSpec = tween(MdvMotion.FAST),
                label = "panorama-dot-color",
            )
            Box(
                Modifier
                    .size(24.dp)
                    .clickable { onSelect(index) }
                    .semantics { contentDescription = "Ir a $label" }
                    .onGloballyPositioned { coordinates ->
                        onItemBounds?.invoke(index, coordinates.boundsInRoot())
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(9.dp)
                        .graphicsLayer {
                            scaleX = dotScale
                            scaleY = dotScale
                        }
                        .clip(CircleShape)
                        .background(dotColor),
                )
            }
            Spacer(Modifier.width(2.dp))
        }
        Spacer(Modifier.width(12.dp))
        Crossfade(
            targetState = labels.getOrElse(selectedIndex) { "" },
            animationSpec = tween(MdvMotion.FAST),
            label = "panorama-label",
        ) { label ->
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant,
            )
        }
    }
}
