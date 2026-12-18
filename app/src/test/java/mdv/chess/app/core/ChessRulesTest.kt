package mdv.chess.app.core

import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.PerftKt
import mdv.chess.core.Position
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Casos borde del motor de reglas y perft de la suite estándar.
 *
 * Los conteos de perft son valores publicados e independientes del núcleo
 * (ver p. ej. https://www.chessprogramming.org/Perft_Results).
 */
class ChessRulesTest {

    private fun legalUcis(fen: String): List<String> =
        MoveGeneratorKt.legalMoves(Position.INSTANCE.parse(fen)).map { it.uci }

    // ── Perft ────────────────────────────────────────────────────────────────

    @Test
    fun `perft posicion inicial`() {
        val start = Position.INSTANCE.start()
        assertEquals(20L, PerftKt.perft(start, 1))
        assertEquals(400L, PerftKt.perft(start, 2))
        assertEquals(8902L, PerftKt.perft(start, 3))
        assertEquals(197281L, PerftKt.perft(start, 4))
    }

    @Test
    fun `perft kiwipete`() {
        val pos = Position.INSTANCE.parse("r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1")
        assertEquals(48L, PerftKt.perft(pos, 1))
        assertEquals(2039L, PerftKt.perft(pos, 2))
        assertEquals(97862L, PerftKt.perft(pos, 3))
    }

    @Test
    fun `perft posicion con capturas al paso y jaques`() {
        val pos = Position.INSTANCE.parse("8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1")
        assertEquals(14L, PerftKt.perft(pos, 1))
        assertEquals(191L, PerftKt.perft(pos, 2))
        assertEquals(2812L, PerftKt.perft(pos, 3))
        assertEquals(43238L, PerftKt.perft(pos, 4))
    }

    @Test
    fun `perft posicion con promociones`() {
        val pos = Position.INSTANCE.parse("r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 w kq - 0 1")
        assertEquals(6L, PerftKt.perft(pos, 1))
        assertEquals(264L, PerftKt.perft(pos, 2))
        assertEquals(9467L, PerftKt.perft(pos, 3))
    }

    @Test
    fun `perft posicion cerrada`() {
        val pos = Position.INSTANCE.parse("rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ - 1 8")
        assertEquals(44L, PerftKt.perft(pos, 1))
        assertEquals(1486L, PerftKt.perft(pos, 2))
        assertEquals(62379L, PerftKt.perft(pos, 3))
    }

    // ── Enroque ──────────────────────────────────────────────────────────────

    @Test
    fun `no se enroca a traves de casilla atacada`() {
        // Torre negra en f8 controla f1: el rey no puede pasar por f1.
        val ucis = legalUcis("4kr2/8/8/8/8/8/8/4K2R w K - 0 1")
        assertFalse("e1g1" in ucis)
    }

    @Test
    fun `enroque permitido si la torre destino no esta atacada`() {
        // b1 atacada no impide el enroque largo (el rey no pasa por b1).
        val ucis = legalUcis("1r2k3/8/8/8/8/8/8/R3K3 w Q - 0 1")
        assertTrue("e1c1" in ucis)
    }

    @Test
    fun `los derechos de enroque se pierden al mover el rey`() {
        val start = Position.INSTANCE.parse("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        val e1e2 = MoveGeneratorKt.legalMoves(start).first { it.uci == "e1e2" }
        val after = MoveGeneratorKt.makeMove(start, e1e2)
        assertEquals("kq", after.fen().split(" ")[2])
    }

    @Test
    fun `los derechos de enroque se pierden al mover la torre`() {
        val start = Position.INSTANCE.parse("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        val h1h2 = MoveGeneratorKt.legalMoves(start).first { it.uci == "h1h2" }
        val after = MoveGeneratorKt.makeMove(start, h1h2)
        assertEquals("Qkq", after.fen().split(" ")[2])
    }

    // ── Captura al paso ──────────────────────────────────────────────────────

    @Test
    fun `captura al paso marcada y ejecutada`() {
        val pos = Position.INSTANCE.parse("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 2")
        val exd6 = MoveGeneratorKt.legalMoves(pos).first { it.uci == "e5d6" }
        assertTrue(exd6.enPassant)
        val after = MoveGeneratorKt.makeMove(pos, exd6)
        assertEquals('P', after.pieceAt(43)) // peón blanco en d6
        assertEquals('.', after.pieceAt(35)) // peón negro de d5 eliminado
    }

    @Test
    fun `captura al paso ilegal si descubre jaque propio`() {
        // Si el peón e4 captura d3 al paso, la torre blanca h4 da jaque al rey b4.
        val ucis = legalUcis("8/8/8/8/1k1Pp2R/8/8/4K3 b - d3 0 1")
        assertFalse("e4d3" in ucis)
    }

    @Test
    fun `captura al paso permitida sin jaque descubierto`() {
        val ucis = legalUcis("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 2")
        assertTrue("e5d6" in ucis)
    }

    // ── Promoción ────────────────────────────────────────────────────────────

    @Test
    fun `promocion genera las cuatro piezas`() {
        val ucis = legalUcis("8/P6k/8/8/8/8/8/K7 w - - 0 1").filter { it.startsWith("a7a8") }
        assertEquals(setOf("a7a8q", "a7a8r", "a7a8b", "a7a8n"), ucis.toSet())
    }

    @Test
    fun `subpromocion a caballo puede dar jaque`() {
        val pos = Position.INSTANCE.parse("8/P1k5/8/8/8/8/8/K7 w - - 0 1")
        val a8n = MoveGeneratorKt.legalMoves(pos).first { it.uci == "a7a8n" }
        val after = MoveGeneratorKt.makeMove(pos, a8n)
        assertEquals('N', after.pieceAt(56))
        assertTrue(MoveGeneratorKt.isInCheck(after))
    }

    // ── Jaque descubierto y clavadas ─────────────────────────────────────────

    @Test
    fun `jaque descubierto al mover el caballo`() {
        val pos = Position.INSTANCE.parse("4k3/8/8/8/8/4N3/8/4R2K w - - 0 1")
        val nc4 = MoveGeneratorKt.legalMoves(pos).first { it.uci == "e3c4" }
        val after = MoveGeneratorKt.makeMove(pos, nc4)
        assertTrue(MoveGeneratorKt.isInCheck(after))
    }

    @Test
    fun `pieza clavada no puede abandonar la linea`() {
        // Caballo blanco en e2 clavado por la torre negra de e8 contra el rey e1.
        val ucis = legalUcis("4r3/8/8/8/8/8/4N3/4K3 w - - 0 1")
        assertTrue(ucis.none { it.startsWith("e2") })
        assertTrue("e1d1" in ucis)
    }

    @Test
    fun `en jaque doble solo puede moverse el rey`() {
        // Caballo en c2 y torre en e8 dan jaque doble al rey e1.
        val ucis = legalUcis("4r3/8/8/8/8/8/2n5/4K3 w - - 0 1")
        assertTrue(ucis.isNotEmpty())
        assertTrue(ucis.all { it.startsWith("e1") })
    }

    // ── Mate y ahogado ──────────────────────────────────────────────────────

    @Test
    fun `mate del loco`() {
        val pos = Position.INSTANCE.parse("rnbqkbnr/pppp1ppp/8/4p3/6P1/5P2/PPPPP2P/RNBQKBNR b KQkq - 0 2")
        val qh4 = MoveGeneratorKt.legalMoves(pos).first { it.uci == "d8h4" }
        assertTrue(MoveGeneratorKt.isCheckmate(MoveGeneratorKt.makeMove(pos, qh4)))
    }

    @Test
    fun `ahogado no es mate`() {
        val pos = Position.INSTANCE.parse("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1")
        assertTrue(MoveGeneratorKt.isStalemate(pos))
        assertFalse(MoveGeneratorKt.isCheckmate(pos))
    }
}
