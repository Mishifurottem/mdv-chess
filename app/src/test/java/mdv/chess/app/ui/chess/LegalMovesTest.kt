package mdv.chess.app.ui.chess

import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * La lista legal recordada por la UI debe resolverse contra la posición viva:
 * una clausura puede ejecutarse después de que el tablero cambie.
 */
class LegalMovesTest {

    private fun after(vararg ucis: String): Position {
        var p = Position.INSTANCE.start()
        for (uci in ucis) {
            val move = MoveGeneratorKt.legalMoves(p).first { it.uci == uci }
            p = MoveGeneratorKt.makeMove(p, move)
        }
        return p
    }

    @Test
    fun `tras un movimiento el siguiente tap usa movimientos nuevos`() {
        val start = Position.INSTANCE.start()
        val snapshot = snapshotLegalMoves(start)
        val next = after("e2e4")

        // La instantánea es de la posición inicial (blancas mueven)...
        assertTrue(snapshot.moves.any { it.uci == "g1f3" })
        // ...y no debe usarse tal cual cuando ya juegan negras.
        val resolved = snapshot.resolve(next)
        assertTrue(resolved.none { it.uci == "g1f3" })
        assertEquals(MoveGeneratorKt.legalMoves(next), resolved)
    }

    @Test
    fun `la reina de d1 no se queda con la foto de dos plies antes`() {
        // Secuencia reportada: 1.e4 Nc6 2.Nf3 e5 3.d4 Nf6 4.c3 d6 5.dxe5 dxe5
        val d1 = 3
        val stale = snapshotLegalMoves(
            after("e2e4", "b8c6", "g1f3", "e7e5", "d2d4", "g8f6", "c2c3", "d7d6"),
        )
        val current = after("e2e4", "b8c6", "g1f3", "e7e5", "d2d4", "g8f6", "c2c3", "d7d6", "d4e5", "d6e5")

        val staleQueen = stale.moves.filter { it.from == d1 }.map { it.to }.toSet()
        // La foto vieja no ve la columna más allá de d3: el peón de d4 bloqueaba.
        assertTrue(staleQueen.none { it in setOf(27, 35, 43, 51, 59) })

        val resolvedQueen = stale.resolve(current).filter { it.from == d1 }.map { it.to }.toSet()
        assertTrue(
            "faltan destinos de la columna: $resolvedQueen",
            resolvedQueen.containsAll(setOf(11, 19, 27, 35, 43, 51, 59)), // d2..d8
        )
        assertEquals(
            MoveGeneratorKt.legalMoves(current).filter { it.from == d1 }.map { it.to }.toSet(),
            resolvedQueen,
        )
    }

    @Test
    fun `una lista resuelta nunca tiene como destino una pieza propia`() {
        val current = after("e2e4", "b8c6", "g1f3", "e7e5", "d2d4", "g8f6", "c2c3", "d7d6", "d4e5", "d6e5")
        val stale = snapshotLegalMoves(
            after("e2e4", "b8c6", "g1f3", "e7e5", "d2d4", "g8f6", "c2c3", "d7d6"),
        )
        val whiteToMove = current.isWhiteTurn()
        val own = stale.resolve(current).filter { move ->
            val target = current.pieceAt(move.to)
            target != '.' && isWhitePiece(target) == whiteToMove
        }
        assertTrue("captura piezas propias: $own", own.isEmpty())
    }
}
