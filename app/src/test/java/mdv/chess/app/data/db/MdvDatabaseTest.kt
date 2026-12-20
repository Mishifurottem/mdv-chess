package mdv.chess.app.data.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import mdv.chess.app.data.db.core.GameEntity
import mdv.chess.app.data.db.core.PositionEntity
import mdv.chess.app.data.db.core.PositionStatEntity
import mdv.chess.app.data.db.legacy.LegacyImportResult
import mdv.chess.app.data.db.legacy.LegacyLibraryItem
import mdv.chess.app.data.db.legacy.LegacyRecentGame
import mdv.chess.app.data.db.legacy.LegacySnapshot
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Prueba real de la BD (SQLite de verdad vía Robolectric, sin emulador).
 * Verifica el esquema que Room genera, la idempotencia de la importación y la
 * exclusión de sondas de las estadísticas base.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MdvDatabaseTest {

    private lateinit var db: MdvDatabase
    private lateinit var manager: LocalDataManager

    private val fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, MdvDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        manager = LocalDataManager(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun snapshot() = LegacySnapshot(
        library = listOf(
            LegacyLibraryItem("g1", "PGN", "Partida", "1. e4 *", listOf("x"), false, 10L),
            LegacyLibraryItem("p1", "FEN", "Posición", fen, emptyList(), true, 20L),
        ),
        recentGame = LegacyRecentGame(fen, listOf("e2e4"), "bot", "1-0", 30L),
        statistics = mapOf("games" to 3L, "wins" to 2L, "cat_MATE_1_att" to 5L),
    )

    @Test
    fun `importacion real idempotente y legible por el puerto`() {
        val first = manager.importLegacy(snapshot(), now = 100L)
        assertEquals(LegacyImportResult(games = 2, recentGame = 1, positions = 1, statistics = 3), first)

        val second = manager.importLegacy(snapshot(), now = 200L)
        assertEquals(LegacyImportResult(), second)

        assertEquals(2, manager.core.games().size)
        assertNotNull(manager.core.game("mdvlib:g1"))
        assertNotNull(manager.core.recentGame())
        assertNotNull(manager.core.position("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -"))
        assertEquals(3L, manager.core.statistic("game:games"))
        assertEquals(2L, manager.core.statistic("game:wins"))
        assertEquals(5L, manager.core.statistic("category:MATE_1:att"))
    }

    @Test
    fun `las sondas nunca contaminan el perfil base`() {
        val epd = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -"
        db.coreImportDao().insertPositions(
            listOf(PositionEntity(canonicalEpd = epd, fen = epd, createdAt = 0L)),
        )
        db.coreImportDao().insertPositionStats(
            listOf(
                PositionStatEntity(
                    canonicalEpd = epd,
                    moveSan = "e2e4",
                    samples = 10,
                    successes = 8,
                    isProbe = false,
                    updatedAt = 0L,
                ),
                PositionStatEntity(
                    canonicalEpd = epd,
                    moveSan = "e2e4",
                    samples = 1,
                    successes = 0,
                    isProbe = true,
                    updatedAt = 0L,
                ),
            ),
        )

        val base = manager.core.positionStats(epd)
        val probes = manager.core.probeStats(epd)
        assertEquals(1, base.size)
        assertEquals(10, base.single().samples)
        assertEquals(1, probes.size)
        assertTrue(probes.single().isProbe)
    }

    @Test
    fun `source_key unico evita duplicados a nivel de esquema`() {
        val game = GameEntity(
            id = "mdvlib:x",
            sourceKey = "mdvlib:x",
            title = "t",
            kind = "PGN",
            content = "",
            tags = "",
            favorite = false,
            createdAt = 1L,
        )
        db.coreImportDao().insertGames(listOf(game))
        db.coreImportDao().insertGames(listOf(game.copy(id = "otro-id")))
        assertEquals(1, manager.core.games().size)
    }

    @Test
    fun `una partida sin personaje conserva character_id nulo`() {
        manager.importLegacy(snapshot(), now = 0L)
        assertNull(manager.core.game("mdvlib:g1")!!.characterId)
    }
}
