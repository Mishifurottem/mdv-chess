package mdv.chess.app.ui.chess

import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.MoveKt
import mdv.chess.core.Position
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regresión: la captura al paso debe funcionar en el flujo real de la UI. */
class EnPassantFlowTest {

    private val moves = listOf("e2e4", "a7a6", "e4e5", "d7d5")

    @Test
    fun `el peon captura al paso tras un doble avance rival`() {
        val positions = positionsAfter(Position.START_FEN, moves)
        assertNotNull(positions)
        assertEquals(moves.size + 1, positions!!.size)
        val before = positions.last()

        val enPassant = MoveGeneratorKt.legalMoves(before).single { it.uci == "e5d6" }
        assertTrue(enPassant.enPassant)

        val after = MoveGeneratorKt.makeMove(before, enPassant)
        assertEquals('P', after.pieceAt(MoveKt.squareIndex("d6")))
        // El peón capturado desaparece de d5 (no se mueve a d5 desde e5).
        assertEquals('.', after.pieceAt(MoveKt.squareIndex("d5")))
    }

    @Test
    fun `la captura al paso se registra en SAN y se puede reanudar`() {
        val all = moves + "e5d6"
        val sans = sansForMoves(Position.START_FEN, all)
        assertEquals(all.size, sans.size)
        assertEquals("exd6", sans.last())

        // Reanudar desde la lista de jugadas reproduce la misma posición final.
        val replayed = positionsAfter(Position.START_FEN, all)!!.last()
        assertEquals('P', replayed.pieceAt(MoveKt.squareIndex("d6")))
        assertEquals('.', replayed.pieceAt(MoveKt.squareIndex("d5")))
    }
}
