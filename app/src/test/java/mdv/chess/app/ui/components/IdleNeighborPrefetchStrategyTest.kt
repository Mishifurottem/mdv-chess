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
}
