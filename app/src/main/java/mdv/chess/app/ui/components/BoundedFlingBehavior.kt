package mdv.chess.app.ui.components

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.calculateTargetValue
import androidx.compose.animation.splineBasedDecay
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.abs

/**
 * Fling acotado para la cinta panorámica.
 *
 * La deceleración es la nativa de la plataforma, pero la velocidad inicial se
 * recorta para que un gesto rápido no cruce más de [maxPages] módulos. Así la
 * composición perezosa de las secciones pesadas llega a tiempo y el gesto sigue
 * sintiéndose como un fling normal (solo que se detiene antes).
 */
@Composable
fun rememberBoundedFlingBehavior(
    state: LazyListState,
    maxPages: Float = 1f,
): FlingBehavior {
    val density = LocalDensity.current
    val decay = remember(density) { splineBasedDecay<Float>(density) }
    return remember(state, decay, maxPages) {
        BoundedFlingBehavior(state, decay, maxPages)
    }
}

private class BoundedFlingBehavior(
    private val state: LazyListState,
    private val decay: DecayAnimationSpec<Float>,
    private val maxPages: Float,
) : FlingBehavior {

    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
        val pageWidth = state.layoutInfo.visibleItemsInfo.firstOrNull()?.size?.toFloat() ?: 0f
        if (pageWidth <= 0f || abs(initialVelocity) < 1f) return initialVelocity

        val maxDistance = pageWidth * maxPages
        val naturalDistance = decay.calculateTargetValue(0f, initialVelocity)
        val velocity = cappedFlingVelocity(initialVelocity, naturalDistance, maxDistance)

        var lastValue = 0f
        AnimationState(initialValue = 0f, initialVelocity = velocity)
            .animateDecay(decay) {
                val delta = value - lastValue
                lastValue = value
                scrollBy(delta)
            }
        return 0f
    }
}

/**
 * Recorta la velocidad de un fling para que su distancia no supere
 * [maxDistance]. La distancia de la deceleración escala de forma lineal con la
 * velocidad inicial, así que el recorte es proporcional.
 */
internal fun cappedFlingVelocity(
    initialVelocity: Float,
    naturalDistance: Float,
    maxDistance: Float,
): Float {
    if (naturalDistance == 0f || maxDistance <= 0f) return initialVelocity
    if (abs(naturalDistance) <= maxDistance) return initialVelocity
    return initialVelocity * (maxDistance / abs(naturalDistance))
}
