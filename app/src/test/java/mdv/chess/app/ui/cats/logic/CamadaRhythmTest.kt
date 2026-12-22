package mdv.chess.app.ui.cats.logic

import mdv.chess.app.data.characters.CatIntroDirector
import mdv.chess.app.data.characters.CatRoster
import mdv.chess.app.ui.cats.model.CamadaConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CamadaRhythmTest {

    @Test
    fun `arranca con un gato y suma dos por cada bloque de tres partidas`() {
        val expected = mapOf(
            0 to 1, 1 to 1, 2 to 1,
            3 to 3, 4 to 3, 5 to 3,
            6 to 5, 8 to 5,
            9 to 7, 12 to 9, 14 to 9,
            15 to 11, 99 to 11,
        )
        expected.forEach { (games, cats) ->
            assertEquals("partidas $games", cats, CamadaRhythm.earnedCount(games, 11))
        }
    }

    @Test
    fun `partidas negativas cuentan como cero`() {
        assertEquals(1, CamadaRhythm.earnedCount(-5, 11))
        assertEquals(0, CamadaRhythm.gamesIntoCycle(-5))
        assertEquals(0, CamadaRhythm.progress(-5, introduced = -2).introduced)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `el progreso con roster vacio falla`() {
        CamadaRhythm.progress(0, 0, rosterSize = 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `el rival con roster vacio falla`() {
        CamadaRhythm.featured(0, roster = emptyList())
    }

    @Test
    fun `un roster de un gato no rompe la formula`() {
        assertEquals(1, CamadaRhythm.earnedCount(99, 1))
        assertEquals(CatRoster.RULO, CamadaRhythm.featured(99, listOf(CatRoster.RULO)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `roster vacio es invalido`() {
        CamadaRhythm.earnedCount(0, 0)
    }

    @Test
    fun `la formula no desborda con partidas enormes`() {
        assertEquals(11, CamadaRhythm.earnedCount(Int.MAX_VALUE, 11))
    }

    @Test
    fun `la configuracion se puede recalibrar sin tocar la logica`() {
        val slow = CamadaConfig(catsPerCycle = 2, gamesPerCycle = 5)
        assertEquals(1, CamadaRhythm.earnedCount(0, 11, slow))
        assertEquals(1, CamadaRhythm.earnedCount(4, 11, slow))
        assertEquals(3, CamadaRhythm.earnedCount(5, 11, slow))
        assertEquals(5, CamadaRhythm.earnedCount(10, 11, slow))
    }

    @Test
    fun `una configuracion invalida falla al construirla`() {
        assertThrows(IllegalArgumentException::class.java) { CamadaConfig(gamesPerCycle = 0) }
        assertThrows(IllegalArgumentException::class.java) { CamadaConfig(catsPerCycle = 0) }
        assertThrows(IllegalArgumentException::class.java) { CamadaConfig(starterCats = 0) }
        assertThrows(IllegalArgumentException::class.java) { CamadaConfig(rivalRotationGames = 0) }
    }

    @Test
    fun `con un gato por ciclo coincide exactamente con CatIntroDirector`() {
        val onePerCycle = CamadaConfig(catsPerCycle = 1)
        for (games in 0..40) {
            assertEquals(
                "partidas $games",
                CatIntroDirector.metCount(games),
                CamadaRhythm.earnedCount(games, CatRoster.all.size, onePerCycle),
            )
        }
    }

    @Test
    fun `el progreso separa ganado de presentado`() {
        val progress = CamadaRhythm.progress(gamesPlayed = 3, introduced = 1)
        assertEquals(3, progress.earned)
        assertEquals(1, progress.introduced)
        assertEquals(2, progress.pending)
        assertFalse(progress.complete)
        assertEquals(0, progress.gamesIntoCycle)
        assertEquals(3, progress.gamesToNextUnlock)
    }

    @Test
    fun `introducido se acota a lo ganado`() {
        val progress = CamadaRhythm.progress(gamesPlayed = 0, introduced = 9)
        assertEquals(1, progress.introduced)
        assertEquals(0, progress.pending)
    }

    @Test
    fun `completo no significa presentado`() {
        val earnedOnly = CamadaRhythm.progress(gamesPlayed = 15, introduced = 1)
        assertTrue(earnedOnly.complete)
        assertEquals(10, earnedOnly.pending)
        assertFalse(earnedOnly.allIntroduced)
        assertNull(earnedOnly.gamesToNextUnlock)

        val reallyDone = CamadaRhythm.progress(gamesPlayed = 15, introduced = 11)
        assertTrue(reallyDone.allIntroduced)
    }

    @Test
    fun `el limite exacto del ciclo esta bien definido`() {
        assertEquals(1, CamadaRhythm.progress(2, 1).gamesToNextUnlock)
        assertEquals(0, CamadaRhythm.progress(3, 1).gamesIntoCycle)
        assertEquals(3, CamadaRhythm.progress(3, 1).gamesToNextUnlock)
    }

    @Test
    fun `el rival rota cada cuatro partidas y siempre esta ganado`() {
        assertEquals(CatRoster.RULO, CamadaRhythm.featured(0))
        assertEquals(CamadaRhythm.featured(0), CamadaRhythm.featured(3))
        assertEquals(CatRoster.CHISMOSO, CamadaRhythm.featured(4))
        assertEquals(CatRoster.NOCTIS, CamadaRhythm.featured(8))
        assertNotEquals(CamadaRhythm.featured(3), CamadaRhythm.featured(4))
    }

    @Test
    fun `el rival es estable dentro del mismo slot`() {
        assertEquals(CamadaRhythm.featured(4), CamadaRhythm.featured(7))
        assertEquals(CamadaRhythm.featured(8), CamadaRhythm.featured(11))
    }

    @Test
    fun `el rival nunca sale de los gatos ganados`() {
        for (games in 0..60) {
            val visible = CamadaRhythm.earnedCount(games, CatRoster.all.size)
            val index = CatRoster.all.indexOf(CamadaRhythm.featured(games))
            assertTrue("partidas $games: índice $index, visibles $visible", index in 0 until visible)
        }
    }
}
