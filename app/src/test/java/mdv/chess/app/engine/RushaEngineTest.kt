package mdv.chess.app.engine

import mdv.chess.app.ui.chess.BotEngine
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** Rusha (motor ligero) debe devolver jugadas legales y encontrar mates simples. */
class RushaEngineTest {

    @Test
    fun returnsALegalMoveFromStart() {
        val start = Position.INSTANCE.start()
        val move = BotEngine.bestMove(start, maxDepth = 2, timeBudgetMs = 500)
        assertNotNull("Rusha no devolvió jugada", move)
        val legal = MoveGeneratorKt.legalMoves(start).map { it.uci }
        assertEquals(true, move!!.uci in legal)
    }

    @Test
    fun findsBackRankMateInOne() {
        // Ra8# es mate: el rey negro queda encerrado por sus propios peones.
        val position = Position.INSTANCE.parse("6k1/5ppp/8/8/8/8/8/R5K1 w - - 0 1")
        val move = BotEngine.bestMove(position, maxDepth = 3, timeBudgetMs = 2_000)
        assertNotNull(move)
        val next = MoveGeneratorKt.makeMove(position, move!!)
        assertEquals("Rusha no encontró el mate en 1 (${move.uci})", true, MoveGeneratorKt.isCheckmate(next))
    }

    @Test
    fun prefersWinningCapture() {
        // La dama blanca puede capturar el caballo negro gratis.
        val position = Position.INSTANCE.parse("4k3/8/8/8/8/5n2/8/4KQ2 w - - 0 1")
        val move = BotEngine.bestMove(position, maxDepth = 2, timeBudgetMs = 1_000)
        assertNotNull(move)
        assertEquals("f1f3", move!!.uci.substring(0, 4))
    }

    @Test
    fun returnsNullWhenMated() {
        val position = Position.INSTANCE.parse("R5k1/5ppp/8/8/8/8/8/6K1 b - - 1 1")
        assertNull(BotEngine.bestMove(position, maxDepth = 2, timeBudgetMs = 300))
    }
}
