package mdv.chess.app.engine

import mdv.chess.core.Position
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class MdvSearchTest {

    @Test
    fun `evaluacion inicial equilibrada`() {
        assertEquals(0, MdvSearch.evaluate(Position.INSTANCE.start()))
    }

    @Test
    fun `encuentra mate en uno`() {
        val fen = "rnbqkbnr/pppp1ppp/8/4p3/6P1/5P2/PPPPP2P/RNBQKBNR b KQkq - 0 2"
        val result = MdvSearch.search(fen, emptyList(), SearchLimits(depth = 2, timeMs = 2000), {}, { false })
        assertEquals("d8h4", result.bestMove)
    }

    @Test
    fun `encuentra mate forzado en dos`() {
        val fen = "8/2K2Q2/8/k7/8/8/8/8 w - - 0 1"
        val result = MdvSearch.search(fen, emptyList(), SearchLimits(depth = 3, timeMs = 3000), {}, { false })
        assertNotNull(result.bestMove)
        assertTrue(result.primary?.mateIn != null && result.primary!!.mateIn!! > 0)
    }

    @Test
    fun `respeta cancelacion`() {
        var calls = 0
        val result = MdvSearch.search(
            Position.START_FEN,
            emptyList(),
            SearchLimits(depth = 10),
            {},
            { calls++; calls > 2 },
        )
        assertNotNull(result.bestMove)
    }

    @Test
    fun `profundidad dos devuelve jugada legal`() {
        val result = MdvSearch.search(Position.START_FEN, emptyList(), SearchLimits(depth = 2, timeMs = 3000), {}, { false })
        val legal = mdv.chess.core.MoveGeneratorKt.legalMoves(Position.INSTANCE.start()).map { it.uci }
        assertTrue(result.bestMove in legal)
    }

    @Test
    fun `multipv devuelve lineas con puntajes acotados`() {
        val result = MdvSearch.search(
            Position.START_FEN,
            emptyList(),
            SearchLimits(depth = 2, timeMs = 3000, multiPv = 3),
            {},
            { false },
        )
        assertTrue(result.lines.isNotEmpty())
        result.lines.forEach { line ->
            line.scoreCp?.let { assertTrue("cp fuera de rango: $it", abs(it) < 2000) }
            line.mateIn?.let { assertTrue("mate fuera de rango: $it", abs(it) <= 10) }
        }
    }
}
