package mdv.chess.app.data.db.legacy

import mdv.chess.app.data.db.core.CoreImportDao
import mdv.chess.app.data.db.core.GameEntity
import mdv.chess.app.data.db.core.OpeningEntity
import mdv.chess.app.data.db.core.PositionEntity
import mdv.chess.app.data.db.core.PositionStatEntity
import mdv.chess.app.data.db.core.RecentGameEntity
import mdv.chess.app.data.db.core.StatisticEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LegacyDataImporterTest {

    /** Reproduce el `OnConflictStrategy.IGNORE` de Room sin necesitar Android. */
    private class FakeCoreImportDao : CoreImportDao {
        val games = linkedMapOf<String, GameEntity>()
        val recentGames = linkedMapOf<String, RecentGameEntity>()
        val positions = linkedMapOf<String, PositionEntity>()
        val positionStats = linkedMapOf<String, PositionStatEntity>()
        val statistics = linkedMapOf<String, StatisticEntity>()
        val openings = linkedMapOf<String, OpeningEntity>()

        override fun insertGames(games: List<GameEntity>): List<Long> =
            games.map { insert(this.games, it.id, it) }

        override fun insertRecentGame(game: RecentGameEntity): Long =
            insert(recentGames, game.id, game)

        override fun insertPositions(positions: List<PositionEntity>): List<Long> =
            positions.map { insert(this.positions, it.canonicalEpd, it) }

        override fun insertPositionStats(stats: List<PositionStatEntity>): List<Long> =
            stats.map { insert(positionStats, "${it.canonicalEpd}|${it.moveSan}|${it.isProbe}", it) }

        override fun insertStatistics(stats: List<StatisticEntity>): List<Long> =
            stats.map { insert(statistics, it.id, it) }

        override fun insertOpenings(openings: List<OpeningEntity>): List<Long> =
            openings.map { insert(this.openings, "${it.eco}|${it.name}", it) }

        private fun <T> insert(map: MutableMap<String, T>, key: String, value: T): Long =
            if (map.putIfAbsent(key, value) == null) 1L else -1L
    }

    private val fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

    private fun snapshot() = LegacySnapshot(
        library = listOf(
            LegacyLibraryItem("g1", "PGN", "Partida", "1. e4 *", emptyList(), false, 10L),
            LegacyLibraryItem("p1", "FEN", "Posición", fen, emptyList(), true, 20L),
        ),
        recentGame = LegacyRecentGame(fen, listOf("e2e4"), "bot", "1-0", 30L),
        statistics = mapOf("games" to 3L, "wins" to 2L, "desconocida" to 1L),
    )

    @Test
    fun `la primera importacion inserta todo`() {
        val dao = FakeCoreImportDao()
        val result = LegacyDataImporter(dao).import(snapshot(), now = 100L)

        assertEquals(2, result.games)
        assertEquals(1, result.recentGame)
        assertEquals(1, result.positions) // el mismo EPD para biblioteca y última partida
        assertEquals(3, result.statistics)
        assertEquals(0, result.positionStats)
        assertEquals(0, result.openings)
        assertEquals(2, dao.games.size)
        assertEquals(3, dao.statistics.size)
    }

    @Test
    fun `reimportar no duplica ni pisa nada`() {
        val dao = FakeCoreImportDao()
        val importer = LegacyDataImporter(dao)

        importer.import(snapshot(), now = 100L)
        val second = importer.import(snapshot(), now = 200L)

        assertEquals(0, second.games)
        assertEquals(0, second.recentGame)
        assertEquals(0, second.positions)
        assertEquals(0, second.statistics)
        assertEquals(2, dao.games.size)

        // El original (createdAt/updatedAt de la primera vez) no se sobrescribe.
        assertEquals(10L, dao.games["mdvlib:g1"]!!.createdAt)
        assertEquals(100L, dao.statistics["game:games"]!!.updatedAt)
    }

    @Test
    fun `la instantanea original queda intacta tras importar`() {
        val original = snapshot()
        val copy = original.copy()
        LegacyDataImporter(FakeCoreImportDao()).import(original, now = 1L)
        assertEquals(copy, original)
    }

    @Test
    fun `una instantanea vacia no inserta nada`() {
        val dao = FakeCoreImportDao()
        val result = LegacyDataImporter(dao).import(LegacySnapshot(), now = 0L)
        assertEquals(LegacyImportResult(), result)
        assertTrue(dao.games.isEmpty())
        assertTrue(dao.statistics.isEmpty())
    }
}
