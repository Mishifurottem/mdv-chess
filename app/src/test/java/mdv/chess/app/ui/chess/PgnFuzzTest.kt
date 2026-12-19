package mdv.chess.app.ui.chess

import mdv.chess.core.Position
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.random.Random

/** Entradas hostiles al parser PGN: nunca debe lanzar, solo devolver null o un resultado. */
class PgnFuzzTest {

    @Test
    fun `PGN gigante de basura no lanza`() {
        val giant = "1. ".repeat(200_000) + "[Event \"x\"]\n" + "(((( ".repeat(10_000)
        parsePgnGame(giant) // no debe lanzar
    }

    @Test
    fun `PGN truncado en cada posicion no lanza`() {
        val full = buildPgn(
            Position.START_FEN,
            listOf("e4", "e5", "Nf3", "Nc6", "Bb5", "a6"),
            "1-0",
        )
        for (cut in 0..full.length step 7) {
            parsePgnGame(full.substring(0, cut)) // no debe lanzar
        }
    }

    @Test
    fun `FEN ilegal en cabecera devuelve null`() {
        val pgn = "[FEN \"esto no es un fen\"]\n\n1. e4 e5 1-0"
        assertNull(parsePgnGame(pgn))
    }

    @Test
    fun `basura aleatoria no lanza`() {
        val rnd = Random(42)
        val alphabet = "[]{}()$!?0123456789abcdefghKQRBNkqrbn/ -.\n\t\u0000é"
        repeat(500) {
            val text = buildString {
                repeat(rnd.nextInt(0, 400)) { append(alphabet[rnd.nextInt(alphabet.length)]) }
            }
            parsePgnGame(text) // no debe lanzar
        }
    }

    @Test
    fun `variantes sin cerrar no lanzan`() {
        parsePgnGame("1. e4 ((e5 (Nf3 1-0")
        parsePgnGame(") ) ) 1. e4 e5 1-0")
    }

    @Test
    fun `PGN valido minimo sigue funcionando`() {
        assertNotNull(parsePgnGame("1. e4 e5 1-0"))
    }
}
