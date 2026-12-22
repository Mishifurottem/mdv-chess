package mdv.chess.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import mdv.chess.app.ui.motion.MdvMotion
import mdv.chess.app.ui.motion.mdvPressable
import mdv.chess.app.ui.motion.rememberMdvMotionEnabled

/**
 * Controles propios del sistema “jardín de cristal” (ver DESIGN_SYSTEM §8).
 *
 * Reglas comunes: color solo desde `MaterialTheme.colorScheme` (compatible con
 * los 23 temas heredados), objetivo táctil de 48 dp, semántica de rol y estados
 * default/pressed/disabled. Sin dependencias nuevas.
 */

enum class MdvButtonVariant { Filled, Outline, Ghost, Danger }

enum class MdvButtonSize { Md, Sm }

@Composable
fun MdvButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: MdvButtonVariant = MdvButtonVariant.Filled,
    size: MdvButtonSize = MdvButtonSize.Md,
    enabled: Boolean = true,
    loading: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.small
    val active = enabled && !loading
    val dim = if (active) 1f else 0.45f
    val background = when (variant) {
        MdvButtonVariant.Filled -> cs.primary.copy(alpha = dim)
        MdvButtonVariant.Outline -> Color.Transparent
        MdvButtonVariant.Ghost -> Color.Transparent
        MdvButtonVariant.Danger -> cs.error.copy(alpha = 0.10f * dim)
    }
    val foreground = when (variant) {
        MdvButtonVariant.Filled -> cs.onPrimary
        MdvButtonVariant.Outline -> cs.onSurface
        MdvButtonVariant.Ghost -> cs.onSurfaceVariant
        MdvButtonVariant.Danger -> cs.error
    }.copy(alpha = dim)
    val border = when (variant) {
        MdvButtonVariant.Filled -> Color.Transparent
        MdvButtonVariant.Outline -> cs.outline.copy(alpha = 0.7f * dim)
        MdvButtonVariant.Ghost -> Color.Transparent
        MdvButtonVariant.Danger -> cs.error.copy(alpha = 0.4f * dim)
    }
    val height = if (size == MdvButtonSize.Md) 46.dp else 36.dp
    val horizontal = if (size == MdvButtonSize.Md) 18.dp else 12.dp

    Row(
        modifier
            .then(if (size == MdvButtonSize.Sm) Modifier.minimumInteractiveComponentSize() else Modifier)
            .height(height)
            .clip(shape)
            .background(background)
            .border(1.dp, border, shape)
            .mdvPressable(onClick = onClick, enabled = active)
            .padding(horizontal = horizontal),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = if (loading) "· · ·" else text,
            style = MaterialTheme.typography.labelLarge,
            color = foreground,
        )
    }
}

enum class MdvBadgeTone { Neutral, Accent, Success, Warning, Error }

@Composable
fun MdvBadge(
    text: String,
    modifier: Modifier = Modifier,
    tone: MdvBadgeTone = MdvBadgeTone.Neutral,
) {
    val cs = MaterialTheme.colorScheme
    val (fg, bg) = when (tone) {
        MdvBadgeTone.Neutral -> cs.onSurfaceVariant to cs.surfaceVariant
        MdvBadgeTone.Accent -> cs.primary to cs.primary.copy(alpha = 0.14f)
        MdvBadgeTone.Success -> cs.primary to cs.primary.copy(alpha = 0.12f)
        MdvBadgeTone.Warning -> cs.tertiary to cs.tertiary.copy(alpha = 0.14f)
        MdvBadgeTone.Error -> cs.error to cs.error.copy(alpha = 0.12f)
    }
    Text(
        text,
        modifier = modifier
            .clip(MaterialTheme.shapes.extraSmall)
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        style = MaterialTheme.typography.labelSmall,
        color = fg,
    )
}

/** Barra de progreso determinada; el cambio de valor se anima sin tocar el layout. */
@Composable
fun MdvProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 4.dp,
) {
    val cs = MaterialTheme.colorScheme
    val fraction by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(MdvMotion.BASE),
        label = "mdv-progress",
    )
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(cs.outline.copy(alpha = 0.35f)),
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction)
                .height(height)
                .clip(CircleShape)
                .background(cs.primary),
        )
    }
}

/** Interruptor propio: pista y pulgar dibujados; solo se anima el dibujo. */
@Composable
fun MdvSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val cs = MaterialTheme.colorScheme
    val track by animateColorAsState(
        targetValue = if (checked) cs.primary else cs.outline.copy(alpha = 0.55f),
        animationSpec = tween(MdvMotion.FAST),
        label = "mdv-switch-track",
    )
    val thumb by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(MdvMotion.BASE),
        label = "mdv-switch-thumb",
    )
    Box(
        modifier
            .size(width = 42.dp, height = 24.dp)
            .clip(CircleShape)
            .background(track)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .size(18.dp)
                .graphicsLayer { translationX = thumb * 18.dp.toPx() }
                .clip(CircleShape)
                .background(if (checked) cs.onPrimary else cs.surface),
        )
    }
}

@Composable
fun MdvToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        // El switch visual no captura el toque: la fila entera ya lo hace.
        MdvSwitch(checked = checked, onCheckedChange = {}, enabled = enabled)
    }
}

/** Diálogo propio: superficie elevada, título, cuerpo y acciones. */
@Composable
fun MdvDialog(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    confirmLabel: String? = null,
    onConfirm: (() -> Unit)? = null,
    dismissLabel: String = "Cancelar",
    danger: Boolean = false,
    body: @Composable () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.large
    // Entrada con tokens (MOTION §3.2): 0.96 → 1 + fade en `base`; se apaga
    // con movimiento reducido o modo congelado.
    val motion = rememberMdvMotionEnabled()
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val entry by animateFloatAsState(
        targetValue = if (appeared || !motion) 1f else 0f,
        animationSpec = tween(MdvMotion.BASE, easing = MdvMotion.Emphasized),
        label = "mdv-dialog-entry",
    )
    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalContentColor provides cs.onSurface) {
        Column(
            modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = entry
                    val scale = 0.96f + 0.04f * entry
                    scaleX = scale
                    scaleY = scale
                }
                .clip(shape)
                .background(cs.surface)
                .border(1.dp, cs.outline.copy(alpha = 0.5f), shape)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = cs.onSurface)
            body()
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MdvButton(dismissLabel, onClick = onDismiss, variant = MdvButtonVariant.Ghost, size = MdvButtonSize.Sm)
                if (confirmLabel != null && onConfirm != null) {
                    MdvButton(
                        confirmLabel,
                        onClick = onConfirm,
                        variant = if (danger) MdvButtonVariant.Danger else MdvButtonVariant.Filled,
                        size = MdvButtonSize.Sm,
                    )
                }
            }
        }
        }
    }
}

/**
 * Fila de lista con estado seleccionado. `compact` para listas dentro de un
 * panel (temas, piezas, paletas); `full` para elementos con metadatos.
 */
@Composable
fun MdvListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    selected: Boolean = false,
    compact: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.small
    val border = if (selected) cs.primary else cs.outline.copy(alpha = 0.45f)
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, border, shape)
            .background(if (selected) cs.primary.copy(alpha = 0.08f) else Color.Transparent)
            .then(
                if (onClick != null) {
                    Modifier.mdvPressable(onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(
                horizontal = if (compact) 10.dp else 12.dp,
                vertical = if (compact) 8.dp else 10.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                color = if (selected) cs.primary else cs.onSurface,
            )
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            }
        }
        if (trailing != null) trailing()
    }
}
