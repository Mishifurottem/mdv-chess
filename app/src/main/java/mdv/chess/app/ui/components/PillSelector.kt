package mdv.chess.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mdv.chess.app.ui.motion.MdvMotion

/**
 * Fila de pastillas horizontales estilo WhatsApp: la activa se rellena con el acento
 * y el resto queda sobre la superficie con borde fino. Se auto-desplaza a la elegida.
 */
@Composable
fun PillSelector(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 2.dp),
    onItemBounds: ((Int, Rect) -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    val listState = rememberLazyListState()
    LaunchedEffect(selectedIndex) {
        val visible = listState.layoutInfo.visibleItemsInfo
        if (visible.none { it.index == selectedIndex }) {
            val target = (selectedIndex - 1).coerceAtLeast(0)
            listState.animateScrollToItem(target.coerceAtMost((options.size - 1).coerceAtLeast(0)))
        }
    }
    LazyRow(
        modifier = modifier,
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = contentPadding,
    ) {
        itemsIndexed(options) { index, label ->
            val selected = index == selectedIndex
            val bg by animateColorAsState(
                targetValue = if (selected) cs.primary else cs.surface,
                animationSpec = tween(MdvMotion.FAST),
                label = "pill-bg",
            )
            val fg by animateColorAsState(
                targetValue = if (selected) cs.onPrimary else cs.onSurfaceVariant,
                animationSpec = tween(MdvMotion.FAST),
                label = "pill-fg",
            )
            val scale by animateFloatAsState(
                if (selected) 1f else 0.97f,
                animationSpec = tween(MdvMotion.FAST),
                label = "pill-scale",
            )
            Box(
                Modifier
                    .onGloballyPositioned { coords ->
                        onItemBounds?.invoke(index, coords.boundsInRoot())
                    }
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(RoundedCornerShape(9.dp))
                    .background(bg)
                    .border(
                        1.dp,
                        if (selected) Color.Transparent else cs.outline.copy(alpha = 0.7f),
                        RoundedCornerShape(9.dp),
                    )
                    .clickable { onSelect(index) }
                    .padding(
                        horizontal = if (compact) 12.dp else 15.dp,
                        vertical = if (compact) 6.dp else 8.dp,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    color = fg,
                    fontSize = if (compact) 12.sp else 13.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                )
            }
        }
    }
}
