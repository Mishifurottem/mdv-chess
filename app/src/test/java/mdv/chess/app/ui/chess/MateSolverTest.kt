package mdv.chess.app.ui.chess

import mdv.chess.core.Position
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MateSolverTest {

    @Test
    fun `mate en dos forzado`() {
        val position = Position.INSTANCE.parse("8/2K2Q2/8/k7/8/8/8/8 w - - 0 1")
        assertTrue(MateSolver.hasForcedMate(position, true, 3))
    }

    @Test
    fun `mate en uno forzado`() {
        val position = Position.INSTANCE.parse("rnbqkbnr/pppp1ppp/8/4p3/6P1/5P2/PPPPP2P/RNBQKBNR b KQkq - 0 2")
        assertTrue(MateSolver.hasForcedMate(position, false, 1))
    }

    @Test
    fun `posicion inicial no tiene mate`() {
        assertFalse(MateSolver.hasForcedMate(Position.INSTANCE.start(), true, 3))
    }
}
