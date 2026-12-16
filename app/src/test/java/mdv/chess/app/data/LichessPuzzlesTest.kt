package mdv.chess.app.data

import mdv.chess.core.Move
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/**
 * Valida los puzzles importados de Lichess (CC0) desde
 * `src/main/assets/puzzles/lichess_puzzles.csv`: setup y línea completa
 * legales, mate final en los puzzles de mate y sin FEN duplicados.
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

    /** Posición inicial del puzzle (tras el setup) o null si el setup es ilegal. */
    private fun startPosition(parts: List<String>): Position? {
        val start = runCatching { Position.INSTANCE.parse(parts[1]) }.getOrNull() ?: return null
        val setup = MoveGeneratorKt.legalMoves(start).firstOrNull { it.uci.substring(0, 4) == parts[3] }
            ?: return null
        return MoveGeneratorKt.makeMove(start, setup)
    }

    /** Juega la línea completa; lanza AssertionError detallado si algo no casa. */
    private fun playLine(id: String, position: Position, line: List<String>): Position {
        var pos = position
        line.forEachIndexed { i, uci ->
            val moves: List<Move> = MoveGeneratorKt.legalMoves(pos)
            val move = moves.firstOrNull { it.uci == uci }
                ?: moves.firstOrNull { it.uci.substring(0, 4) == uci.substring(0, 4) }
            assertNotNull("Jugada $i '$uci' ilegal en $id (${pos.fen()})", move)
            pos = MoveGeneratorKt.makeMove(pos, move!!)
        }
        return pos
    }

    @Test
    fun puzzlesAreNotEmpty() {
        assertTrue("El asset no contiene puzzles", entries.isNotEmpty())
    }

    @Test
    fun fensAreValidAndUnique() {
        val seen = mutableSetOf<String>()
        entries.forEach { parts ->
            val position = startPosition(parts) ?: throw AssertionError("Setup ilegal en ${parts[0]}")
            assertTrue("FEN duplicado tras setup: ${position.fen()}", seen.add(position.fen()))
        }
    }

    @Test
    fun linesAreLegalAndEndInMate() {
        entries.forEach { parts ->
            val id = parts[0]
            val mateIn = parts[5].toIntOrNull() ?: 0
            val line = parts[4].split(' ').filter { it.isNotBlank() }
            assertTrue("Línea vacía en $id", line.isNotEmpty())
            val start = startPosition(parts) ?: throw AssertionError("Setup ilegal en $id")
            val end = playLine(id, start, line)
            if (mateIn > 0) {
                assertEquals("La línea de $id no termina en mate", true, MoveGeneratorKt.isCheckmate(end))
            }
        }
    }
}
