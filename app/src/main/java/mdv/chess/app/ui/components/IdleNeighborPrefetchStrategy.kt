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
    private val handles = mutableMapOf<Int, LazyLayoutPrefetchState.PrefetchHandle>()

    override fun LazyListPrefetchScope.onScroll(scrollDelta: Float, layoutInfo: LazyListLayoutInfo) {
        this@IdleNeighborPrefetchStrategy.scope = this
        this@IdleNeighborPrefetchStrategy.info = layoutInfo
    }

    override fun LazyListPrefetchScope.onVisibleItemsUpdated(layoutInfo: LazyListLayoutInfo) {
        this@IdleNeighborPrefetchStrategy.scope = this
        this@IdleNeighborPrefetchStrategy.info = layoutInfo
    }

    override fun NestedPrefetchScope.onNestedPrefetch(index: Int) = Unit

    /**
     * Mantiene precompuestas las páginas contiguas a la ventana visible.
     * Cancelar los handles sobrantes evita acumular trabajo si la cinta se
     * mueve antes de consumirlos.
     */
    fun prefetchNeighbors() {
        val scope = scope ?: return
        val info = info ?: return
        val first = info.visibleItemsInfo.firstOrNull()?.index ?: return
        val last = info.visibleItemsInfo.lastOrNull()?.index ?: return
        val visible = first..last
        val wanted = neighborIndexes(first, last, keepRadius)

        handles.keys.filter { it in visible || it !in wanted }.forEach { index ->
            handles.remove(index)?.cancel()
        }
        wanted.forEach { index ->
            if (index !in handles) handles[index] = scope.schedulePrefetch(index)
        }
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
