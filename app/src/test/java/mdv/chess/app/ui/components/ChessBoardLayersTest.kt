package mdv.chess.app.ui.components

import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Contrato entre las dos capas del tablero:
 *
 * - durante la animación, la estática oculta exactamente los destinos que
 *   dibuja la animada y ninguna casilla oculta está vacía;
 * - al asentarse, no queda nada oculto ni animado: la estática dibuja todo.
 *
 * Con la regresión de U4 (dejar de dibujar al llegar a 1 sin soltar la
 * ocultación) estos tests fallan.
 */
class ChessBoardLayersTest {

    private data class Case(val fen: String, val uci: String, val label: String)

    /** Comprueba el contrato y devuelve la pieza movida (char antes del movimiento). */
    private fun assertLayerContract(case: Case): Char {
        val before = Position.INSTANCE.parse(case.fen)
        val move = MoveGeneratorKt.legalMoves(before).firstOrNull { it.uci == case.uci }
            ?: error("${case.label}: ${case.uci} no es legal en ${case.fen}")
        val moved = before.pieceAt(move.from)
        val lastMove = move.from to move.to
        val after = MoveGeneratorKt.makeMove(before, move)
        val occupied = (0..63).filter { after.pieceAt(it) != '.' }.toSet()

        val hiddenAnimating = hiddenSquares(lastMove, after, animationDone = false)
        val movingAnimating = movingPieces(lastMove, after, animationDone = false)
        assertEquals(
            "${case.label}: ocultas = destinos dibujados",
            hiddenAnimating,
            movingAnimating.map { it.second }.toSet(),
        )
        assertTrue(
            "${case.label}: oculta una casilla sin pieza",
            hiddenAnimating.all { it in occupied },
        )
        assertEquals(
            "${case.label}: toda pieza se dibuja durante la animación",
            occupied,
            (occupied - hiddenAnimating) + movingAnimating.map { it.second },
        )

        val hiddenSettled = hiddenSquares(lastMove, after, animationDone = true)
        val movingSettled = movingPieces(lastMove, after, animationDone = true)
        assertEquals("${case.label}: no queda nada oculto al asentar", emptySet<Int>(), hiddenSettled)
        assertEquals("${case.label}: no queda nada animado al asentar", emptyList<Pair<Int, Int>>(), movingSettled)
        assertEquals(
            "${case.label}: toda pieza se dibuja al asentar",
            occupied,
            (occupied - hiddenSettled) + movingSettled.map { it.second },
        )
        return moved
    }

    @Test
    fun `el recorrido cubre las seis piezas y ambos colores`() {
        val cases = mutableListOf<Case>()
        for (piece in "PNBRQ") {
            for (white in listOf(true, false)) {
                cases += pieceCase(piece, white)
            }
        }
        cases += Case("4k3/8/8/8/8/8/8/4K3 w - - 0 1", "e1e2", "rey blanco")
        cases += Case("4k3/8/8/8/8/8/8/4K3 b - - 0 1", "e8e7", "rey negro")

        val moved = cases.map { assertLayerContract(it) }.toSet()
        assertEquals("piezas movidas en el recorrido", "PNBRQKpnbrqk".toSet(), moved)
    }

    /** Reyes en e1/e8 y la pieza en d4 (blancas) o d5 (negras). */
    private fun pieceCase(piece: Char, white: Boolean): Case {
        val fen = if (white) {
            "4k3/8/8/8/3${piece.uppercaseChar()}4/8/8/4K3 w - - 0 1"
        } else {
            "4k3/8/8/3${piece.lowercaseChar()}4/8/8/8/4K3 b - - 0 1"
        }
        val uci = when (piece) {
            'P' -> if (white) "d4d5" else "d5d4"
            'N' -> if (white) "d4e6" else "d5e3"
            'B' -> if (white) "d4e5" else "d5e4"
            'R' -> if (white) "d4a4" else "d5a5"
            'Q' -> if (white) "d4d8" else "d5d1"
            else -> error("el rey se cubre aparte")
        }
        return Case(fen, uci, "$piece ${if (white) "blancas" else "negras"}")
    }

    @Test
    fun `casos especiales captura enroque al paso y coronación`() {
        val cases = listOf(
            Case("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1", "a1a8", "captura"),
            Case("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1", "e1g1", "enroque corto blanco"),
            Case("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1", "e1c1", "enroque largo blanco"),
            Case("r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 0 1", "e8g8", "enroque corto negro"),
            Case("r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 0 1", "e8c8", "enroque largo negro"),
            Case("rnbqkbnr/1ppppppp/p7/3pP3/8/8/PPPP1PPP/RNBQKBNR w KQkq d6 0 3", "e5d6", "al paso"),
            Case("8/P7/8/8/8/8/8/k6K w - - 0 1", "a7a8q", "coronación blanca"),
            Case("k6K/8/8/8/8/8/p7/8 b - - 0 1", "a2a1q", "coronación negra"),
        )
        cases.forEach { assertLayerContract(it) }
    }

    @Test
    fun `la posición tras mover el rey negro tiene la pieza en el destino`() {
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
