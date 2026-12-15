package mdv.chess.app.ui.chess

import mdv.chess.core.Position
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PgnToolsTest {

    @Test
    fun `ida y vuelta de PGN`() {
        val sans = listOf("e4", "e5", "Nf3", "Nc6")
        val pgn = buildPgn(Position.START_FEN, sans, "1-0")
        val parsed = parsePgnGame(pgn)
        assertNotNull(parsed)
        assertEquals(sans, parsed!!.sans)
        assertEquals("1-0", parsed.result)
        assertEquals(5, parsed.positions.size)
    }

    @Test
    fun `PGN desde FEN con negras y variante`() {
        val fen = "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1"
        val sans = listOf("e5", "Nf3")
        val pgn = buildPgn(fen, sans)
        assertTrue(pgn.contains("[FEN "))
        val parsed = parsePgnGame(pgn)
        assertEquals(sans, parsed!!.sans)
        assertEquals(fen, parsed.startFen)
    }

    @Test
    fun `variante UCI a SAN`() {
        val start = Position.INSTANCE.start()
        val text = pvToSanText(start, listOf("e2e4", "e7e5", "g1f3"))
        assertEquals("1. e4 e5 2. Nf3", text)
    }
}
