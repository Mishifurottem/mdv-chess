package mdv.chess.app.data.characters

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatIntroDirectorTest {

    private fun snapshot(puzzleSolved: Int, games: Int = 10, wins: Int = 5) = PlayerSnapshot(
        games = games,
        wins = wins,
        puzzlesAttempted = 10,
        puzzlesSolved = puzzleSolved,
    )

    @Test
    fun `la introduccion es gradual y llega a todo el roster`() {
        val roster = CatRoster.all
        assertEquals(1, CatIntroDirector.metCount(0, roster.size))
        assertEquals(2, CatIntroDirector.metCount(CatIntroDirector.GAMES_PER_INTRODUCTION, roster.size))
        assertEquals(roster.size, CatIntroDirector.metCount(10_000, roster.size))
    }

    @Test
    fun `el siguiente gato se ofrece como teaser hasta conocerlos a todos`() {
        val roster = CatRoster.all
        assertEquals(roster[1], CatIntroDirector.nextTeaser(0, roster))
        assertNull(CatIntroDirector.nextTeaser(10_000, roster))
    }

    @Test
    fun `el destacado siempre pertenece a los ya conocidos`() {
        val roster = CatRoster.all
        for (games in 0..40) {
            val met = CatIntroDirector.metCats(games, roster).map { it.id }.toSet()
            val featured = CatIntroDirector.featured(games, snapshot(5), roster)
            assertTrue(featured.id in met)
        }
    }

    @Test
    fun `el destacado rota periodicamente`() {
        val roster = CatRoster.all
        val games = CatIntroDirector.ROTATION_GAMES * 3
        val now = CatIntroDirector.featured(games, snapshot(5), roster)
        val next = CatIntroDirector.featured(games + CatIntroDirector.ROTATION_GAMES, snapshot(5), roster)
        assertTrue(now.id != next.id)
    }

    @Test
    fun `con poca precision el reto tira de tecnica y con dominio de caos`() {
        val noctis = CatRoster.NOCTIS
        val rulo = CatRoster.RULO
        val flojo = snapshot(puzzleSolved = 1, wins = 1)
        val fuerte = snapshot(puzzleSolved = 10, wins = 9)

        assertTrue(
            CatIntroDirector.challengeScore(noctis, flojo) >
                CatIntroDirector.challengeScore(rulo, flojo),
        )
        assertTrue(
            CatIntroDirector.challengeScore(rulo, fuerte) >
                CatIntroDirector.challengeScore(noctis, fuerte),
        )
    }

    @Test
    fun `misma entrada misma salida`() {
        val roster = CatRoster.all
        val a = CatIntroDirector.featured(7, snapshot(4), roster)
        val b = CatIntroDirector.featured(7, snapshot(4), roster)
        assertEquals(a.id, b.id)
    }
}
