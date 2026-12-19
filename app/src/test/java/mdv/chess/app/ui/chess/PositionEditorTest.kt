package mdv.chess.app.ui.chess

import mdv.chess.core.Position
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.random.Random

class PositionEditorTest {

    private fun board(fen: String): CharArray {
        val pos = Position.INSTANCE.parse(fen)
        return CharArray(64) { pos.pieceAt(it) }
    }

    @Test
    fun `posicion inicial es valida`() {
        assertNull(
            PositionEditor.validate(
                board(Position.START_FEN), whiteToMove = true, castling = 15, epText = "-", halfmove = 0,
            ),
        )
    }

    @Test
    fun `tablero vacio se rechaza sin lanzar`() {
        assertEquals(
            "Debe haber exactamente un rey por bando.",
            PositionEditor.validate(CharArray(64) { '.' }, true, 0, "-", 0),
        )
    }

    @Test
    fun `dos reyes del mismo bando se rechaza`() {
        val b = CharArray(64) { '.' }
        b[4] = 'K'; b[60] = 'K'; b[63] = 'k'
        assertNotNull(PositionEditor.validate(b, true, 0, "-", 0))
    }

    @Test
    fun `peon en primera fila se rechaza`() {
        val b = CharArray(64) { '.' }
        b[4] = 'K'; b[60] = 'k'; b[56] = 'P' // peón blanco en a8
        assertEquals(
            "Los peones no pueden estar en la primera u octava fila.",
            PositionEditor.validate(b, true, 0, "-", 0),
        )
    }

    @Test
    fun `casilla al paso invalida no lanza`() {
        val b = board(Position.START_FEN)
        assertNotNull(PositionEditor.validate(b, true, 15, "z9", 0))
        assertNotNull(PositionEditor.validate(b, true, 15, "a1", 0))
        assertNotNull(PositionEditor.validate(b, true, 15, "e3", 0)) // fila 3 con blancas moviendo
        assertNull(PositionEditor.validate(b, true, 15, "e6", 0))
    }

    @Test
    fun `fuzz de tableros aleatorios nunca lanza`() {
        val rnd = Random(1234)
        val pieces = "PNBRQKpnbrqk."
        repeat(2000) {
            val b = CharArray(64) { pieces[rnd.nextInt(pieces.length)] }
            val ep = listOf("-", "e3", "e6", "a1", "z9", "", "e9")[rnd.nextInt(7)]
            val result = PositionEditor.validate(b, rnd.nextBoolean(), rnd.nextInt(16), ep, rnd.nextInt(100))
            // Solo comprobamos que devuelve un resultado (String o null) sin excepción.
            if (result != null) org.junit.Assert.assertTrue(result.isNotEmpty())
        }
    }
}
