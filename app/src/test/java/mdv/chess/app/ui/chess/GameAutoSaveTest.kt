package mdv.chess.app.ui.chess

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameAutoSaveTest {

    @Test
    fun `solo guarda partidas empezadas, con jugadas y sin terminar`() {
        assertTrue(GameAutoSave.shouldSave(started = true, moves = 3, finished = false, alreadySaved = false))
        assertFalse(GameAutoSave.shouldSave(started = false, moves = 3, finished = false, alreadySaved = false))
        assertFalse(GameAutoSave.shouldSave(started = true, moves = 0, finished = false, alreadySaved = false))
        // Una partida ya terminada se guardó al finalizar.
        assertFalse(GameAutoSave.shouldSave(started = true, moves = 3, finished = true, alreadySaved = false))
        // Nunca dos veces la misma partida.
        assertFalse(GameAutoSave.shouldSave(started = true, moves = 3, finished = false, alreadySaved = true))
    }

    @Test
    fun `el titulo identifica una partida abandonada`() {
        assertEquals("Partida abandonada · 12 jugadas", GameAutoSave.title(12))
    }
}
