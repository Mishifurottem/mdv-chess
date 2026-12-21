package mdv.chess.app.data.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import mdv.chess.app.data.db.characters.CatMemoryEntity
import mdv.chess.app.data.db.characters.CharacterEntity
import mdv.chess.app.data.db.core.GameEntity
import mdv.chess.app.data.db.core.PositionEntity
import mdv.chess.app.data.db.core.PositionStatEntity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Esquema Room real sobre SQLite del dispositivo (no Robolectric). */
@RunWith(AndroidJUnit4::class)
class MdvDatabaseDeviceTest {

    private lateinit var db: MdvDatabase

    private val epd = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -"

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(),
            MdvDatabase::class.java,
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun lasSondasNoContaminanElPerfilBase() {
        val dao = db.coreImportDao()
        dao.insertPositions(listOf(PositionEntity(epd, epd, null, null, 0L)))
        dao.insertPositionStats(
            listOf(
                PositionStatEntity(canonicalEpd = epd, moveSan = "e2e4", samples = 9, successes = 7, isProbe = false, updatedAt = 0L),
                PositionStatEntity(canonicalEpd = epd, moveSan = "e2e4", samples = 1, successes = 0, isProbe = true, updatedAt = 0L),
            ),
        )
        val port = mdv.chess.app.data.db.core.RoomCoreReadOnlyPort(db.coreReadDao())
        assertEquals(9, port.positionStats(epd).single().samples)
        assertEquals(1, port.probeStats(epd).single().samples)
    }

    @Test
    fun sourceKeyUnicoSeRespeta() {
        val game = GameEntity("g1", "mdvlib:g1", "t", "PGN", "", "", false, 1L)
        db.coreImportDao().insertGames(listOf(game))
        db.coreImportDao().insertGames(listOf(game.copy(id = "otro")))
        assertEquals(1, db.coreReadDao().games().size)
    }

    @Test
    fun borrarPersonajeNoBorraCore() {
        val dao = db.backupRestoreDao()
        dao.insertCharacters(listOf(CharacterEntity("c1", "Rulo", 1L)))
        dao.insertCatMemory(listOf(CatMemoryEntity(1, "c1", "k", "v", 2L)))
        dao.insertGames(listOf(GameEntity("g1", "mdvlib:g1", "Partida", "PGN", "", "", false, 3L, "c1")))
        dao.clearCharacters()
        val game = db.coreReadDao().game("g1")!!
        assertEquals("Partida", game.title)
        assertNull(game.characterId)
        assertTrue(db.characterDao().allMemory().isEmpty())
    }
}
