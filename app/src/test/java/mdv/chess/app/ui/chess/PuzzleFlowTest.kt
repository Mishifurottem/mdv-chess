package mdv.chess.app.ui.chess

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleFlowTest {

    @Test
    fun `sameMove tolera cadenas cortas y promociones`() {
        assertTrue(PuzzleFlow.sameMove("e2e4", "e2e4q"))
        assertTrue(PuzzleFlow.sameMove("e7e8q", "e7e8"))
        assertFalse(PuzzleFlow.sameMove("e2e4", "e2e5"))
        assertFalse(PuzzleFlow.sameMove("", "e2e4"))
        assertTrue(PuzzleFlow.sameMove("", ""))
    }

    @Test
    fun `nextUnseen con pool vacio devuelve null`() {
        assertNull(PuzzleFlow.nextUnseen(emptyList(), 0, emptySet()))
    }

    @Test
    fun `nextUnseen con un solo elemento`() {
        val titles = listOf("A")
        assertNull(PuzzleFlow.nextUnseen(titles, 0, setOf("A")))
        assertEquals(0, PuzzleFlow.nextUnseen(titles, 0, emptySet()))
    }

    @Test
    fun `nextUnseen da la vuelta`() {
        val titles = listOf("A", "B", "C")
        assertEquals(0, PuzzleFlow.nextUnseen(titles, 2, emptySet()))
        assertEquals(2, PuzzleFlow.nextUnseen(titles, 0, setOf("A", "B")))
    }

    @Test
    fun `nextUnseen con todos vistos devuelve null`() {
        assertNull(PuzzleFlow.nextUnseen(listOf("A", "B"), 0, setOf("A", "B")))
    }

    @Test
    fun `nextUnseen tolera indices fuera de rango`() {
        val titles = listOf("A", "B")
        assertEquals(0, PuzzleFlow.nextUnseen(titles, 99, emptySet())) // 99 -> 1 (B), siguiente A
        assertEquals(1, PuzzleFlow.nextUnseen(titles, -5, emptySet())) // -5 -> 0 (A), siguiente B
    }
}
