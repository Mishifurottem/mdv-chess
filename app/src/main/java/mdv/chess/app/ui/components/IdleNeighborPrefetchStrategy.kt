package mdv.chess.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyListLayoutInfo
import androidx.compose.foundation.lazy.LazyListPrefetchScope
import androidx.compose.foundation.lazy.LazyListPrefetchStrategy
import androidx.compose.foundation.lazy.layout.LazyLayoutPrefetchState
import androidx.compose.foundation.lazy.layout.NestedPrefetchScope

/**
 * Prefetch de la cinta panorámica, en dos momentos:
 *
 * - **Durante el gesto**: la página que entra en la dirección del scroll se
 *   compone antes de que el fling termine (equivalente al prefetch de la
 *   estrategia por defecto de Compose, que esta clase sustituye).
 * - **En reposo**: se precomponen los vecinos del anillo visible para que el
 *   primer frame tras una pausa no pague la composición.
 *
 * El anillo se pide una página por vez, repartiendo el trabajo entre frames
 * ociosos en lugar de bloquear el hilo de UI de golpe.
 */
@ExperimentalFoundationApi
class IdleNeighborPrefetchStrategy(
    private val keepRadius: Int = 2,
) : LazyListPrefetchStrategy {

    private var scope: LazyListPrefetchScope? = null
    private var info: LazyListLayoutInfo? = null
    private var lastScrollDelta = 0f
    private val handles = mutableMapOf<Int, LazyLayoutPrefetchState.PrefetchHandle>()

    // Prefetch de la página entrante durante el gesto.
    private var scrollHandle: LazyLayoutPrefetchState.PrefetchHandle? = null
    private var scrollIndex = -1
    private var scrollingForward = false

    override fun LazyListPrefetchScope.onScroll(scrollDelta: Float, layoutInfo: LazyListLayoutInfo) {
        this@IdleNeighborPrefetchStrategy.scope = this
        this@IdleNeighborPrefetchStrategy.info = layoutInfo
        if (scrollDelta == 0f) return
        lastScrollDelta = scrollDelta
        val visible = layoutInfo.visibleItemsInfo
        if (visible.isEmpty()) return

        val forward = scrollDelta < 0f
        val next = scrollPrefetchIndex(
            firstVisible = visible.first().index,
            lastVisible = visible.last().index,
            total = layoutInfo.totalItemsCount,
            forward = forward,
        ) ?: return

        if (next != scrollIndex) {
            if (forward != scrollingForward) scrollHandle?.cancel()
            scrollingForward = forward
            scrollIndex = next
            // Si el anillo en reposo ya lo tenía pedido, se evita duplicarlo.
            handles.remove(next)?.cancel()
            scrollHandle = schedulePrefetch(next)
        }

        // Urgente cuando la página entrante está a punto de asomarse.
        val distance = if (forward) {
            val last = visible.last()
            (last.offset + last.size + layoutInfo.mainAxisItemSpacing - layoutInfo.viewportEndOffset).toFloat()
        } else {
            (layoutInfo.viewportStartOffset - visible.first().offset).toFloat()
        }
        val threshold = if (forward) -scrollDelta else scrollDelta
        if (distance < threshold) scrollHandle?.markAsUrgent()
    }

    override fun LazyListPrefetchScope.onVisibleItemsUpdated(layoutInfo: LazyListLayoutInfo) {
        this@IdleNeighborPrefetchStrategy.scope = this
        this@IdleNeighborPrefetchStrategy.info = layoutInfo
        val visible = layoutInfo.visibleItemsInfo
        if (visible.isEmpty()) return
        val visibleRange = visible.first().index..visible.last().index

        // Lo que ya entró en pantalla se compone de verdad: el prefetch sobra.
        handles.keys.filter { it in visibleRange }.forEach { index ->
            handles.remove(index)?.cancel()
        }
        if (scrollIndex != -1) {
            val expected = if (scrollingForward) visible.last().index + 1 else visible.first().index - 1
            if (scrollIndex != expected) {
                scrollIndex = -1
                scrollHandle?.cancel()
                scrollHandle = null
            }
        }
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
        val fresh = ordered
            .filter { it !in handles && !(it == scrollIndex && scrollHandle != null) }
            .take(maxNew)
        fresh.forEach { index -> handles[index] = scope.schedulePrefetch(index) }
        return fresh.isNotEmpty()
    }

    fun cancelAll() {
        handles.values.forEach { it.cancel() }
        handles.clear()
        scrollHandle?.cancel()
        scrollHandle = null
        scrollIndex = -1
    }
}

/** Páginas contiguas a la ventana visible que conviene tener compuestas. */
internal fun neighborIndexes(firstVisible: Int, lastVisible: Int, radius: Int): Set<Int> {
    if (radius <= 0) return emptySet()
    return (firstVisible - radius..lastVisible + radius)
        .filter { it >= 0 && it !in firstVisible..lastVisible }
        .toSet()
}

/**
 * Índice a precomponer durante el scroll, en la dirección del gesto, o null si
 * ya no queda página en esa dirección.
 */
internal fun scrollPrefetchIndex(
    firstVisible: Int,
    lastVisible: Int,
    total: Int,
    forward: Boolean,
): Int? {
    val index = if (forward) lastVisible + 1 else firstVisible - 1
    return index.takeIf { it in 0 until total }
}
