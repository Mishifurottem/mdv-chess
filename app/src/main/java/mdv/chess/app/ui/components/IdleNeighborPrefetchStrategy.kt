package mdv.chess.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyListLayoutInfo
import androidx.compose.foundation.lazy.LazyListPrefetchScope
import androidx.compose.foundation.lazy.LazyListPrefetchStrategy
import androidx.compose.foundation.lazy.layout.LazyLayoutPrefetchState
import androidx.compose.foundation.lazy.layout.NestedPrefetchScope

/**
 * Prefetch de los vecinos de la cinta panorámica.
 *
 * LazyRow ya precompone durante el gesto, pero eso no evita el tirón del primer
 * frame: la sección se compone justo cuando entra en pantalla. Esta estrategia
 * guarda el ámbito de medida para que, al quedar la cinta en reposo, se pueda
 * pedir la precomposición de la página anterior y la siguiente. Cuando el gesto
 * empieza, la sección ya está compuesta y se reutiliza.
 */
@ExperimentalFoundationApi
class IdleNeighborPrefetchStrategy(
    private val keepRadius: Int = 2,
) : LazyListPrefetchStrategy {

    private var scope: LazyListPrefetchScope? = null
    private var info: LazyListLayoutInfo? = null
    private var lastScrollDelta = 0f
    private val handles = mutableMapOf<Int, LazyLayoutPrefetchState.PrefetchHandle>()

    override fun LazyListPrefetchScope.onScroll(scrollDelta: Float, layoutInfo: LazyListLayoutInfo) {
        this@IdleNeighborPrefetchStrategy.scope = this
        this@IdleNeighborPrefetchStrategy.info = layoutInfo
        if (scrollDelta != 0f) lastScrollDelta = scrollDelta
    }

    override fun LazyListPrefetchScope.onVisibleItemsUpdated(layoutInfo: LazyListLayoutInfo) {
        this@IdleNeighborPrefetchStrategy.scope = this
        this@IdleNeighborPrefetchStrategy.info = layoutInfo
    }

    override fun NestedPrefetchScope.onNestedPrefetch(index: Int) = Unit

    /**
     * Mantiene precompuestas las páginas contiguas a la ventana visible.
     * Compone como mucho [maxNew] páginas por llamada, empezando por la banda
     * hacia la que se movió la cinta, para repartir el trabajo entre frames
     * ociosos en vez de bloquear el hilo de UI de golpe.
     *
     * @return true si programó alguna precomposición nueva.
     */
    fun prefetchNeighbors(maxNew: Int = 1): Boolean {
        val scope = scope ?: return false
        val info = info ?: return false
        val first = info.visibleItemsInfo.firstOrNull()?.index ?: return false
        val last = info.visibleItemsInfo.lastOrNull()?.index ?: return false
        val visible = first..last
        val wanted = neighborIndexes(first, last, keepRadius)

        handles.keys.filter { it in visible || it !in wanted }.forEach { index ->
            handles.remove(index)?.cancel()
        }
        val ordered = if (lastScrollDelta >= 0f) wanted.sorted() else wanted.sortedDescending()
        val fresh = ordered.filter { it !in handles }.take(maxNew)
        fresh.forEach { index -> handles[index] = scope.schedulePrefetch(index) }
        return fresh.isNotEmpty()
    }

    fun cancelAll() {
        handles.values.forEach { it.cancel() }
        handles.clear()
    }
}

/** Páginas contiguas a la ventana visible que conviene tener compuestas. */
internal fun neighborIndexes(firstVisible: Int, lastVisible: Int, radius: Int): Set<Int> {
    if (radius <= 0) return emptySet()
    return (firstVisible - radius..lastVisible + radius)
        .filter { it >= 0 && it !in firstVisible..lastVisible }
        .toSet()
}
