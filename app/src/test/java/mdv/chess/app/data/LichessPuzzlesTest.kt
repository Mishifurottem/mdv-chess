package mdv.chess.app.data

import mdv.chess.app.ui.chess.MateSolver
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/**
 * Valida los puzzles importados de Lichess (CC0) desde
 * `src/main/assets/puzzles/lichess_puzzles.csv`: setup y solución legales,
 * mate forzado real y sin FEN duplicados.
 */
class LichessPuzzlesTest {

    private val entries: List<List<String>> by lazy {
        val file = File("src/main/assets/puzzles/lichess_puzzles.csv")
        assumeTrue("Asset de puzzles de Lichess aún no generado", file.isFile)
        file.readLines()
            .filter { it.isNotBlank() && !it.startsWith("#") }
            .map { it.split('|') }
            .onEach { assertTrue("Línea inválida: $it", it.size >= 7) }
    }

    /** Posición del puzzle (tras el setup) o null si algo es ilegal. */
    private fun puzzlePosition(parts: List<String>): Pair<Position, String>? {
        val start = runCatching { Position.INSTANCE.parse(parts[1]) }.getOrNull() ?: return null
        val setup = MoveGeneratorKt.legalMoves(start).firstOrNull { it.uci.substring(0, 4) == parts[3] }
            ?: return null
        return MoveGeneratorKt.makeMove(start, setup) to parts[4]
    }

    @Test
    fun puzzlesAreNotEmpty() {
        assertTrue("El asset no contiene puzzles", entries.isNotEmpty())
    }

    @Test
    fun fensAreValidAndUnique() {
        val seen = mutableSetOf<String>()
        entries.forEach { parts ->
            val (position, _) = puzzlePosition(parts) ?: throw AssertionError("Entrada inválida: ${parts[0]}")
            val fen = position.fen()
            assertTrue("FEN duplicado tras setup: $fen", seen.add(fen))
        }
    }

    @Test
    fun solutionsAreLegalAndMatesAreForced() {
        entries.forEach { parts ->
            val id = parts[0]
            val mateIn = parts[5].toIntOrNull() ?: 0
            val (start, solution) = puzzlePosition(parts)
                ?: throw AssertionError("Setup ilegal en $id")
            val attackerWhite = start.isWhiteTurn()
            val move = MoveGeneratorKt.legalMoves(start).firstOrNull { it.uci.substring(0, 4) == solution }
            assertNotNull("Solución ilegal '$solution' en $id", move)
            if (mateIn > 0) {
                val next = MoveGeneratorKt.makeMove(start, move!!)
                assertTrue(
                    "Mate no forzado en $id con $solution",
                    MateSolver.hasForcedMate(next, attackerWhite, 2 * mateIn - 2),
                )
            }
        }
    }
}
