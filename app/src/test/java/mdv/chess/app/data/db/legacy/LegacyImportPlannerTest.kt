package mdv.chess.app.data.db.legacy

import mdv.chess.app.data.learning.CanonicalPosition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LegacyImportPlannerTest {

    private val startFen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

    private fun item(
        id: String = "a1",
        type: String = "PGN",
        content: String = "[Event \"x\"]\n1. e4 e5 *\n",
    ) = LegacyLibraryItem(
        id = id,
        type = type,
        title = "Título $id",
        content = content,
        tags = listOf("tag1", "tag2"),
        favorite = true,
        createdAt = 123L,
    )

    @Test
    fun `los mdvlib se convierten en juegos con identidad estable`() {
        val plan = LegacyImportPlanner.plan(
            LegacySnapshot(library = listOf(item(id = "abc"))),
            now = 999L,
        )
        val game = plan.games.single()
        assertEquals("mdvlib:abc", game.id)
        assertEquals("mdvlib:abc", game.sourceKey)
        assertEquals("PGN", game.kind)
        assertEquals("Título abc", game.title)
        assertEquals("tag1|tag2", game.tags)
        assertTrue(game.favorite)
        assertEquals(123L, game.createdAt)
        // Los datos heredados no tienen sondas.
        assertFalse(game.hasProbe)
        assertNull(game.probeTriggeredAtPly)
    }

    @Test
    fun `un FEN de biblioteca crea una posición canonica`() {
        val plan = LegacyImportPlanner.plan(
            LegacySnapshot(library = listOf(item(id = "p1", type = "FEN", content = startFen))),
            now = 7L,
        )
        val position = plan.positions.single()
        assertEquals(CanonicalPosition.epd(startFen), position.canonicalEpd)
        assertEquals(7L, position.createdAt)
        // Nunca se inventa un hash Zobrist.
        assertNull(position.zobristHash)
        assertNull(position.zobristVersion)
    }

    @Test
    fun `un FEN invalido no rompe la importacion`() {
        val plan = LegacyImportPlanner.plan(
            LegacySnapshot(
                library = listOf(
                    item(id = "ok", type = "FEN", content = startFen),
                    item(id = "malo", type = "FEN", content = "no es un fen"),
                ),
            ),
            now = 0L,
        )
        assertEquals(1, plan.positions.size)
        assertEquals(2, plan.games.size) // el juego se conserva aunque el FEN no se entienda
    }

    @Test
    fun `posiciones duplicadas se colapsan por EPD canonico`() {
        val fenConReloj = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 9 40"
        val plan = LegacyImportPlanner.plan(
            LegacySnapshot(
                library = listOf(
                    item(id = "a", type = "FEN", content = startFen),
                    item(id = "b", type = "FEN", content = fenConReloj),
                ),
            ),
            now = 0L,
        )
        assertEquals(1, plan.positions.size)
    }

    @Test
    fun `la ultima partida se importa con sus relojes`() {
        val plan = LegacyImportPlanner.plan(
            LegacySnapshot(
                recentGame = LegacyRecentGame(
                    fen = startFen,
                    moves = listOf("e2e4", "e7e5"),
                    mode = "bot",
                    result = "1-0",
                    savedAt = 55L,
                    whiteMs = 1000L,
                    blackMs = 2000L,
                    incrementMs = 300L,
                ),
            ),
            now = 0L,
        )
        val recent = plan.recentGame!!
        assertEquals("prefs:last_game", recent.id)
        assertEquals("e2e4 e7e5", recent.moves)
        assertEquals("1-0", recent.result)
        assertEquals(1000L, recent.whiteMs)
        assertEquals(2000L, recent.blackMs)
        assertEquals(300L, recent.incrementMs)
        // Su FEN también queda disponible como posición.
        assertEquals(1, plan.positions.size)
    }

    @Test
    fun `una ultima partida sin FEN no se importa`() {
        val plan = LegacyImportPlanner.plan(
            LegacySnapshot(recentGame = LegacyRecentGame("", emptyList(), "", null, 0L)),
            now = 0L,
        )
        assertNull(plan.recentGame)
        assertTrue(plan.positions.isEmpty())
    }

    @Test
    fun `las estadisticas conocidas se mapean por namespace`() {
        val plan = LegacyImportPlanner.plan(
            LegacySnapshot(
                statistics = mapOf(
                    "games" to 10L,
                    "wins" to 4L,
                    "puzzles" to 7L,
                    "solved" to 5L,
                    "streak" to 3L,
                    "cat_MATE_1_att" to 6L,
                    "cat_MATE_1_sol" to 2L,
                ),
            ),
            now = 1L,
        )
        val byId = plan.statistics.associateBy { it.id }
        assertEquals(10L, byId["game:games"]!!.value)
        assertEquals(4L, byId["game:wins"]!!.value)
        assertEquals(7L, byId["puzzle:attempts"]!!.value)
        assertEquals(5L, byId["puzzle:solved"]!!.value)
        assertEquals(3L, byId["puzzle:best_streak"]!!.value)
        assertEquals(6L, byId["category:MATE_1:att"]!!.value)
        assertEquals(2L, byId["category:MATE_1:sol"]!!.value)
        assertEquals("category", byId["category:MATE_1:att"]!!.namespace)
    }

    @Test
    fun `claves desconocidas se conservan sin perderse`() {
        val plan = LegacyImportPlanner.plan(
            LegacySnapshot(statistics = mapOf("futura_metrica" to 9L)),
            now = 1L,
        )
        val stat = plan.statistics.single()
        assertEquals("legacy:futura_metrica", stat.id)
        assertEquals("futura_metrica", stat.statKey)
        assertEquals(9L, stat.value)
    }

    @Test
    fun `el plan es determinista e idempotente`() {
        val snapshot = LegacySnapshot(
            library = listOf(item(id = "x"), item(id = "y", type = "FEN", content = startFen)),
            recentGame = LegacyRecentGame(startFen, listOf("e2e4"), "bot", null, 4L),
            statistics = mapOf("games" to 1L, "wins" to 0L),
        )
        val first = LegacyImportPlanner.plan(snapshot, now = 42L)
        val second = LegacyImportPlanner.plan(snapshot, now = 42L)
        assertEquals(first, second)
    }

    @Test
    fun `no hay datos de sonda ni aperturas en el origen heredado`() {
        val plan = LegacyImportPlanner.plan(
            LegacySnapshot(
                library = listOf(item(type = "FEN", content = startFen)),
                recentGame = LegacyRecentGame(startFen, emptyList(), "bot", null, 1L),
                statistics = mapOf("solved" to 1L),
            ),
            now = 0L,
        )
        assertTrue(plan.positionStats.isEmpty())
        assertTrue(plan.openings.isEmpty())
        assertTrue(plan.games.none { it.hasProbe || it.probeTriggeredAtPly != null })
    }
}
