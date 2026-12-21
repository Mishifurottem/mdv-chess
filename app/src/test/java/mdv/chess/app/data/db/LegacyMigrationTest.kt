package mdv.chess.app.data.db

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import mdv.chess.app.data.GameLibrary
import mdv.chess.app.data.LibraryItem
import mdv.chess.app.data.LibraryType
import mdv.chess.app.data.db.legacy.LegacySnapshotReader
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Migración única al arranque: respaldo previo, importación a Room, marca de
 * completada y conservación de los datos originales.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LegacyMigrationTest {

    private lateinit var context: Context
    private lateinit var db: MdvDatabase
    private lateinit var prefs: SharedPreferences
    private lateinit var library: GameLibrary

    private val fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        File(context.filesDir, "backups").deleteRecursively()
        db = Room.inMemoryDatabaseBuilder(context, MdvDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        prefs = context.getSharedPreferences(LegacyMigration.PREFS, Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        library = GameLibrary(context)
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun migration() = LegacyMigration(
        prefs = prefs,
        backup = { LocalBackup.capture(context) },
        snapshot = { LegacySnapshotReader(context).read() },
        import = { snapshot, now -> LocalDataManager(db).importLegacy(snapshot, now) },
    )

    @Test
    fun `migra una vez con respaldo y conserva los originales`() {
        val saved = library.save(
            LibraryItem(type = LibraryType.PGN, title = "Partida", content = "1. e4 e5 *"),
        )
        prefs.edit()
            .putString("last_fen", fen)
            .putInt("theme_mode", 2)
            .putLong("last_at", 77L)
            .commit()
        context.getSharedPreferences("mdv_stats", Context.MODE_PRIVATE)
            .edit().putInt("games", 3).putInt("wins", 2).commit()

        val result = migration().runIfPending(now = 100L)

        assertTrue(result.executed)
        val backup = result.backupDir!!
        assertTrue(File(backup, "library/${saved.id}.mdvlib").isFile)
        assertTrue(File(backup, "shared_prefs/${LegacyMigration.PREFS}.xml").isFile)
        assertTrue(File(backup, "MANIFEST.txt").readText().contains("library/${saved.id}.mdvlib"))

        // Room recibe los datos...
        val core = LocalDataManager(db).core
        assertEquals(1, core.games().size)
        assertEquals("1. e4 e5 *", core.game("mdvlib:${saved.id}")!!.content)
        assertNotNull(core.recentGame())
        assertEquals(3L, core.statistic("game:games"))
        assertEquals(2L, core.statistic("game:wins"))

        // ...y los originales siguen intactos.
        assertTrue(File(context.filesDir, "library/${saved.id}.mdvlib").isFile)
        assertEquals(fen, prefs.getString("last_fen", null))
        assertEquals(2, prefs.getInt("theme_mode", 0))
        assertTrue(prefs.getBoolean(LegacyMigration.FLAG_DONE, false))
    }

    @Test
    fun `la segunda ejecucion no repite nada`() {
        library.save(LibraryItem(type = LibraryType.PGN, title = "Una", content = "1. d4 *"))

        assertTrue(migration().runIfPending(now = 1L).executed)
        val second = migration().runIfPending(now = 2L)

        assertFalse(second.executed)
        assertEquals(1, LocalDataManager(db).core.games().size)
        // Un único directorio de respaldo, no uno por arranque.
        val backups = File(context.filesDir, "backups/room-import-v1/pre-import")
        assertTrue(backups.isDirectory)
    }

    @Test
    fun `si la importacion falla no se marca completada`() {
        library.save(LibraryItem(type = LibraryType.PGN, title = "Una", content = "1. d4 *"))
        val failing = LegacyMigration(
            prefs = prefs,
            backup = { LocalBackup.capture(context) },
            snapshot = { LegacySnapshotReader(context).read() },
            import = { _, _ -> throw IllegalStateException("fallo simulado") },
        )

        try {
            failing.runIfPending(now = 1L)
            fail("Debe propagar el fallo para no marcar la migración")
        } catch (expected: IllegalStateException) {
            assertEquals("fallo simulado", expected.message)
        }
        assertFalse(prefs.getBoolean(LegacyMigration.FLAG_DONE, false))

        // El siguiente intento sí migra.
        assertTrue(migration().runIfPending(now = 2L).executed)
        assertEquals(1, LocalDataManager(db).core.games().size)
    }

    @Test
    fun `el respaldo no sobrescribe uno existente`() {
        val first = LocalBackup.capture(context)
        val marker = File(first, "MANIFEST.txt")
        marker.writeText("modificado")
        val second = LocalBackup.capture(context)
        assertEquals(first, second)
        assertEquals("modificado", marker.readText())
    }

    @Test
    fun `un respaldo incompleto se rehace en vez de darse por bueno`() {
        val target = File(context.filesDir, LocalBackup.DIR)
        target.mkdirs()
        File(target, "resto-a-medias.txt").writeText("basura")

        val captured = LocalBackup.capture(context)

        assertTrue(File(captured, LocalBackup.MARKER).isFile)
        assertFalse(File(captured, "resto-a-medias.txt").exists())
        assertTrue(File(captured, "MANIFEST.txt").isFile)
    }
}
