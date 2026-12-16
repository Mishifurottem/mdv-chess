package mdv.chess.app.data

import mdv.chess.app.ui.chess.MateSolver
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifica la colección de puzzles: FEN legal, solución legal y, en los de mate,
 * que la solución fuerza mate en N de verdad.
 */
class PuzzleLibraryTest {

    @Test
    fun everyPuzzleHasValidFen() {
        PuzzleLibrary.forEach { puzzle ->
            val position = runCatching { Position.INSTANCE.parse(puzzle.fen) }.getOrNull()
            assertNotNull("FEN inválido en '${puzzle.title}': ${puzzle.fen}", position)
        }
    }

    @Test
    fun everySolutionIsLegalFromStart() {
        PuzzleLibrary.forEach { puzzle ->
            val position = Position.INSTANCE.parse(puzzle.fen)
            val legal = MoveGeneratorKt.legalMoves(position)
            assertTrue(
                "Sin jugadas legales en '${puzzle.title}'",
                legal.isNotEmpty(),
            )
            val from = puzzle.solution.substring(0, 2)
            val to = puzzle.solution.substring(2, 4)
            val match = legal.firstOrNull {
                it.uci.substring(0, 4) == "$from$to"
            }
            assertNotNull(
                "Solución ilegal '${puzzle.solution}' en '${puzzle.title}' (${puzzle.fen})",
                match,
            )
        }
    }

    @Test
    fun matePuzzlesForceMate() {
        PuzzleLibrary.filter { it.mateIn > 0 }.forEach { puzzle ->
            val start = Position.INSTANCE.parse(puzzle.fen)
            val attackerWhite = start.isWhiteTurn()
            val legal = MoveGeneratorKt.legalMoves(start)
            val move = legal.first { it.uci.substring(0, 4) == puzzle.solution.substring(0, 4) }
            val next = MoveGeneratorKt.makeMove(start, move)
            assertTrue(
                "'${puzzle.title}' no fuerza mate en ${puzzle.mateIn} con ${puzzle.solution}",
                MateSolver.hasForcedMate(next, attackerWhite, 2 * puzzle.mateIn - 2),
            )
        }
    }

    @Test
    fun titlesAreUnique() {
        val titles = PuzzleLibrary.map { it.title }
        assertEquals("Títulos duplicados", titles.size, titles.toSet().size)
    }
}
