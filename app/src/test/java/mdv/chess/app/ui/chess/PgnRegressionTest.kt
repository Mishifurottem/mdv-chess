package mdv.chess.app.ui.chess

import mdv.chess.core.MoveGeneratorKt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regresión de PGN con partidas reales.
 *
 * Los FEN finales esperados se calcularon con python-chess 2.0.0 como oráculo
 * independiente; todos terminan en mate.
 */
class PgnRegressionTest {

    private fun assertFinal(pgn: String, expectedFen: String, expectedPlies: Int) {
        val parsed = parsePgnGame(pgn)
        assertNotNull(parsed)
        assertEquals(expectedPlies, parsed!!.sans.size)
        assertEquals(expectedFen, parsed.positions.last().fen())
        assertTrue(MoveGeneratorKt.isCheckmate(parsed.positions.last()))
    }

    @Test
    fun `partida de la opera Morphy 1858`() {
        val pgn = """
            1. e4 e5 2. Nf3 d6 3. d4 Bg4 4. dxe5 Bxf3 5. Qxf3 dxe5 6. Bc4 Nf6
            7. Qb3 Qe7 8. Nc3 c6 9. Bg5 b5 10. Nxb5 cxb5 11. Bxb5+ Nbd7
            12. O-O-O Rd8 13. Rxd7 Rxd7 14. Rd1 Qe6 15. Bxd7+ Nxd7
            16. Qb8+ Nxb8 17. Rd8# 1-0
        """.trimIndent()
        assertFinal(pgn, "1n1Rkb1r/p4ppp/4q3/4p1B1/4P3/8/PPP2PPP/2K5 b k - 1 17", 33)
    }

    @Test
    fun `mate de Legal`() {
        val pgn = "1. e4 e5 2. Nf3 d6 3. Bc4 Bg4 4. Nc3 g6 5. Nxe5 Bxd1 6. Bxf7+ Ke7 7. Nd5# 1-0"
        assertFinal(pgn, "rn1q1bnr/ppp1kB1p/3p2p1/3NN3/4P3/8/PPPP1PPP/R1BbK2R b KQ - 2 7", 13)
    }

    @Test
    fun `mate del pastor`() {
        val pgn = "1. e4 e5 2. Bc4 Nc6 3. Qh5 Nf6 4. Qxf7# 1-0"
        assertFinal(pgn, "r1bqkb1r/pppp1Qpp/2n2n2/4p3/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 0 4", 7)
    }

    @Test
    fun `mate del loco con resultado 0-1`() {
        val pgn = "1. f3 e5 2. g4 Qh4# 0-1"
        assertFinal(pgn, "rnb1kbnr/pppp1ppp/8/4p3/6Pq/5P2/PPPPP2P/RNBQKBNR w KQkq - 1 3", 4)
    }

    @Test
    fun `tolera comentarios variantes y NAGs`() {
        val pgn = """
            [Event "Paris Opera Game"]
            [Site "Paris FRA"]
            [Date "1858.??.??"]
            [Result "1-0"]

            1. e4 e5 2. Nf3 d6 3. d4 Bg4 {clavada molesta} 4. dxe5 (4. Nc3?! Nxe5
            5. Nxe5 dxe5) Bxf3 5. Qxf3 dxe5 6. Bc4 Nf6 ${'$'}1 7. Qb3 Qe7 8. Nc3 c6
            9. Bg5 b5 10. Nxb5 cxb5 11. Bxb5+ Nbd7 12. O-O-O Rd8 13. Rxd7 Rxd7
            14. Rd1 Qe6 15. Bxd7+ Nxd7 16. Qb8+ Nxb8 17. Rd8# 1-0
        """.trimIndent()
        assertFinal(pgn, "1n1Rkb1r/p4ppp/4q3/4p1B1/4P3/8/PPP2PPP/2K5 b k - 1 17", 33)
    }
}
