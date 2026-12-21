package mdv.chess.app.data.db

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import mdv.chess.app.data.db.characters.CatMemoryEntity
import mdv.chess.app.data.db.characters.CharacterEntity
import mdv.chess.app.data.db.core.CoreReadOnlyPort
import mdv.chess.app.data.db.core.GameEntity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** DB-01/DB-02: CORE solo se lee; CHARACTERS no puede arrastrar datos de CORE. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DatabaseIsolationTest {

    private lateinit var db: MdvDatabase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            MdvDatabase::class.java,
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `el puerto CORE no expone ninguna escritura`() {
        val expected = setOf(
            "games", "game", "recentGame", "position", "positionStats",
            "probeStats", "statistics", "statistic", "openings",
        )
        val actual = CoreReadOnlyPort::class.java.methods.map { it.name }.toSet()
        assertEquals(expected, actual)
    }

    @Test
    fun `borrar un personaje elimina sus satelites pero no toca CORE`() {
        val dao = db.backupRestoreDao()
        dao.insertCharacters(listOf(CharacterEntity("c1", "Rulo", 1L)))
        dao.insertCatMemory(listOf(CatMemoryEntity(1, "c1", "clave", "valor", 2L)))
        dao.insertGames(
            listOf(GameEntity("g1", "mdvlib:g1", "Partida", "PGN", "1. e4 *", "", false, 3L, "c1")),
        )

        dao.clearCharacters()

        val game = db.coreReadDao().game("g1")
        assertEquals("Partida", game!!.title)
        assertNull(game.characterId) // ON DELETE SET NULL, nunca CASCADE sobre CORE
        assertTrue(db.characterDao().allMemory().isEmpty()) // CASCADE en satélites
    }
}
