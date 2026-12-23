package mdv.chess.app.ui.components

import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Contrato entre las dos capas del tablero: la estática oculta exactamente las
 * casillas de destino que dibuja la animada, también al terminar la animación.
 * Con la regresión de U4 (dejar de dibujar al llegar a 1) estos tests fallan.
 */
class ChessBoardLayersTest {

    private fun layersAfter(fen: String, uci: String): Triple<Pair<Int, Int>, Set<Int>, List<Pair<Int, Int>>> {
        val before = Position.INSTANCE.parse(fen)
        val move = MoveGeneratorKt.legalMoves(before).first { it.uci == uci }
        val lastMove = move.from to move.to
        val after = MoveGeneratorKt.makeMove(before, move)
        return Triple(lastMove, hiddenSquares(lastMove, after), movingPieces(lastMove, after))
    }

    private fun assertLayerContract(fen: String, uci: String) {
        val (lastMove, hidden, moving) = layersAfter(fen, uci)
        assertEquals("ocultas = dibujadas por la animada", hidden, moving.map { it.second }.toSet())
        assertEquals(
            "durante la animación",
            hidden,
            overlayPieces(moving, animationDone = false).map { it.second }.toSet(),
        )
        assertEquals(
            "al terminar la animación",
            hidden,
            overlayPieces(moving, animationDone = true).map { it.second }.toSet(),
        )
    }

    @Test
    fun `una jugada normal mantiene el destino en ambas capas`() {
        assertLayerContract(Position.START_FEN, "e2e4")
    }

    @Test
    fun `el enroque mantiene rey y torre en ambas capas`() {
        assertLayerContract("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1", "e1g1")
    }

    @Test
    fun `la posicion tras mover el rey negro tiene la pieza en el destino`() {
        // El rey negro que "desaparecía" en el puzzle sí está en la posición:
        // el fallo era del reparto entre capas, no del núcleo.
        val before = Position.INSTANCE.parse("k7/8/8/1Q6/3K4/8/8/8 w - - 0 1")
        val white = MoveGeneratorKt.legalMoves(before).first { it.uci == "d4d5" }
        val afterWhite = MoveGeneratorKt.makeMove(before, white)
        val black = MoveGeneratorKt.legalMoves(afterWhite).first { it.uci == "a8a7" }
        val afterBlack = MoveGeneratorKt.makeMove(afterWhite, black)
        assertEquals('k', afterBlack.pieceAt(black.to))
        assertEquals('.', afterBlack.pieceAt(black.from))
    }
}
