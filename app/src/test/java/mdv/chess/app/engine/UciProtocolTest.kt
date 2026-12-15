package mdv.chess.app.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UciProtocolTest {

    @Test
    fun `parsea info con score cp`() {
        val info = UciProtocol.parseInfo(
            "info depth 12 seldepth 18 multipv 1 score cp 34 nodes 12345 nps 100000 time 123 pv e2e4 e7e5 g1f3",
        )
        assertEquals(12, info?.depth)
        assertEquals(18, info?.seldepth)
        assertEquals(12345L, info?.nodes)
        assertEquals(34, info?.lines?.first()?.scoreCp)
        assertEquals(listOf("e2e4", "e7e5", "g1f3"), info?.lines?.first()?.pv)
    }

    @Test
    fun `parsea info con score mate`() {
        val info = UciProtocol.parseInfo("info depth 8 score mate -3 pv h4g2")
        assertEquals(-3, info?.lines?.first()?.mateIn)
        assertNull(info?.lines?.first()?.scoreCp)
    }

    @Test
    fun `ignora info string`() {
        assertNull(UciProtocol.parseInfo("info string NNUE evaluation using nnue.nnue"))
    }

    @Test
    fun `parsea bestmove con ponder`() {
        assertEquals("e2e4", UciProtocol.parseBestMove("bestmove e2e4 ponder e7e5"))
    }

    @Test
    fun `bestmove none devuelve null`() {
        assertNull(UciProtocol.parseBestMove("bestmove (none)"))
    }

    @Test
    fun `formatea go con limites`() {
        assertEquals(
            "go depth 4 movetime 1000",
            UciProtocol.formatGo(SearchLimits(depth = 4, timeMs = 1000)),
        )
        assertEquals("go infinite", UciProtocol.formatGo(SearchLimits()))
    }
}
