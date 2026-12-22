package mdv.chess.app.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class IdleNeighborPrefetchStrategyTest {

    @Test
    fun `con radio 1 una pagina visible pide sus dos vecinas`() {
        assertEquals(setOf(24999, 25001), neighborIndexes(25000, 25000, radius = 1))
    }

    @Test
    fun `con radio 2 se precompone el anillo completo`() {
        assertEquals(setOf(24998, 24999, 25001, 25002), neighborIndexes(25000, 25000, radius = 2))
    }

    @Test
    fun `varias paginas visibles piden todo el margen del radio`() {
        assertEquals(
            setOf(24998, 24999, 25002, 25003),
            neighborIndexes(25000, 25001, radius = 2),
        )
    }

    @Test
    fun `no se piden indices negativos`() {
        assertEquals(setOf(1, 2), neighborIndexes(0, 0, radius = 2))
    }

    @Test
    fun `radio cero no pide nada`() {
        assertEquals(emptySet<Int>(), neighborIndexes(10, 10, radius = 0))
    }

    @Test
    fun `durante el scroll se pide la pagina entrante segun la direccion`() {
        // Hacia delante: la siguiente a la última visible.
        assertEquals(6, scrollPrefetchIndex(firstVisible = 4, lastVisible = 5, total = 10, forward = true))
        // Hacia atrás: la anterior a la primera visible.
        assertEquals(3, scrollPrefetchIndex(firstVisible = 4, lastVisible = 5, total = 10, forward = false))
    }

    @Test
    fun `no se pide fuera de los limites de la lista`() {
        assertEquals(null, scrollPrefetchIndex(firstVisible = 9, lastVisible = 9, total = 10, forward = true))
        assertEquals(null, scrollPrefetchIndex(firstVisible = 0, lastVisible = 0, total = 10, forward = false))
    }
}
