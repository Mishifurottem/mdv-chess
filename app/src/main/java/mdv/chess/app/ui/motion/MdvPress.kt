package mdv.chess.app.ui.motion

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role

/**
 * Feedback físico de pulsación (MOTION §3.1): escala 1 → 0.98 en `fast` y
 * spring de vuelta. Solo anima `graphicsLayer`, nunca el layout, y se apaga con
 * movimiento reducido, modo congelado o escala de animación del sistema en 0.
 *
 * Incluye el `clickable` para compartir el mismo `MutableInteractionSource` que
 * observa la pulsación; los llamantes no añaden otro.
 */
@Composable
fun Modifier.mdvPressable(
    onClick: () -> Unit,
    enabled: Boolean = true,
    role: Role? = Role.Button,
    onClickLabel: String? = null,
): Modifier {
    val motion = rememberMdvMotionEnabled()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && motion) 0.98f else 1f,
        animationSpec = tween(durationMillis = MdvMotion.FAST),
        label = "mdv-press-scale",
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interaction,
            indication = LocalIndication.current,
            enabled = enabled,
            role = role,
            onClickLabel = onClickLabel,
            onClick = onClick,
        )
}
