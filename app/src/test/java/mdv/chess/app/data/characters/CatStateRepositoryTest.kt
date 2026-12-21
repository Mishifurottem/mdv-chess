package mdv.chess.app.data.characters

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import mdv.chess.app.data.db.MdvDatabase
import mdv.chess.app.data.db.characters.CharacterEntity
import mdv.chess.app.data.db.core.GameEntity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Persistencia del estado felino en CHARACTERS sin tocar CORE. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CatStateRepositoryTest {

    private lateinit var db: MdvDatabase
    private lateinit var repo: CatStateRepository
    private var clock = 100L

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            MdvDatabase::class.java,
        ).allowMainThreadQueries().build()
        repo = CatStateRepository(db.characterDao(), now = { clock })
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `siembra el roster de forma idempotente`() {
        assertEquals(11, repo.ensureRoster())
        assertEquals(0, repo.ensureRoster())
        assertEquals(11, db.characterDao().characters().size)
        assertEquals(CatEmotion.HAPPY, repo.emotion("rulo"))
        assertEquals(CatRoster.RULO.knobs, repo.knobs("rulo"))
        assertEquals(CatRoster.NOCTIS.knobs, repo.knobs("noctis"))
    }

    @Test
    fun `las perillas se persisten y se validan`() {
        repo.ensureRoster()
        clock = 200L
        repo.setKnob("rulo", "aggression", 15)
        assertEquals(15, repo.knobs("rulo").aggression)
        assertEquals(CatRoster.RULO.knobs.precision, repo.knobs("rulo").precision)
        // Cada gato tiene sus propias perillas.
        assertEquals(CatRoster.CHISMOSO.knobs.aggression, repo.knobs("chismoso").aggression)
        try {
            repo.setKnob("rulo", "aggression", 101)
            fail("Debe rechazar >100")
        } catch (_: IllegalArgumentException) {
        }
        try {
            repo.setKnob("rulo", "inexistente", 1)
            fail("Debe rechazar perillas desconocidas")
        } catch (_: IllegalArgumentException) {
        }
    }

    @Test
    fun `los eventos persisten el animo`() {
        repo.ensureRoster()
        assertEquals(CatEmotion.EXCITED, repo.applyEvent("rulo", CatEvent.GameWon(brilliant = true)))
        assertEquals(CatEmotion.EXCITED, repo.emotion("rulo"))
        assertEquals(CatEmotion.FRUSTRATED, repo.applyEvent("rulo", CatEvent.GameLost(blunder = true)))
        assertEquals(CatEmotion.FRUSTRATED, repo.emotion("rulo"))
    }

    @Test
    fun `la memoria se guarda por clave y se sobrescribe`() {
        repo.ensureRoster()
        repo.remember("rulo", "ultima_llegada", "1")
        repo.remember("rulo", "ultima_llegada", "2")
        assertEquals("2", repo.recall("rulo", "ultima_llegada"))
        assertNull(repo.recall("rulo", "otra"))
        assertNull(repo.recall("chismoso", "ultima_llegada"))
    }

    @Test
    fun `el estado felino no toca CORE`() {
        db.backupRestoreDao().insertGames(
            listOf(GameEntity("g1", "mdvlib:g1", "Partida", "PGN", "1. e4 *", "", false, 1L)),
        )
        repo.ensureRoster()
        repo.applyEvent("rulo", CatEvent.GameLost(blunder = true))
        repo.remember("rulo", "clave", "valor")

        assertEquals(1, db.coreReadDao().games().size)
        assertEquals("Partida", db.coreReadDao().game("g1")!!.title)
    }

    @Test
    fun `escribir para un gato inexistente no rompe la FK`() {
        repo.setKnob("no-existe", "aggression", 10)
        repo.setEmotion("no-existe", CatEmotion.EXCITED)
        repo.remember("no-existe", "clave", "valor")

        assertEquals(0, db.characterDao().characters().size)
        assertNull(db.characterDao().preference("no-existe", "knob:aggression"))
        assertNull(db.characterDao().memoryItem("no-existe", "clave"))
    }

    @Test
    fun `un choque de nombre no siembra satelites huerfanos`() {
        db.backupRestoreDao().insertCharacters(listOf(CharacterEntity("otro-id", CatRoster.RULO.name, 1L)))

        val created = repo.ensureRoster()

        assertEquals(10, created)
        assertEquals(11, db.characterDao().characters().size) // 10 nuevos + el existente
        // "rulo" no existe: no se crean sus perillas ni su emoción.
        assertNull(db.characterDao().preference("rulo", "knob:aggression"))
        assertNull(db.characterDao().preference("rulo", CatStateRepository.KEY_EMOTION))
        // Los demás sí se sembraron.
        assertEquals(CatRoster.CHISMOSO.knobs, repo.knobs("chismoso"))
    }
}
