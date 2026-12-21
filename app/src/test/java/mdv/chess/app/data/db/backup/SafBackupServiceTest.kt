package mdv.chess.app.data.db.backup

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import mdv.chess.app.data.db.LocalDataManager
import mdv.chess.app.data.db.MdvDatabase
import mdv.chess.app.data.db.characters.CatAssetEntity
import mdv.chess.app.data.db.characters.CatMemoryEntity
import mdv.chess.app.data.db.characters.CatPreferenceEntity
import mdv.chess.app.data.db.characters.CharacterEntity
import mdv.chess.app.data.db.core.GameEntity
import mdv.chess.app.data.db.core.OpeningEntity
import mdv.chess.app.data.db.core.PositionEntity
import mdv.chess.app.data.db.core.PositionStatEntity
import mdv.chess.app.data.db.core.RecentGameEntity
import mdv.chess.app.data.db.core.StatisticEntity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

/**
 * Restauración SAF real contra SQLite: ida y vuelta, rollback total,
 * restauración selectiva, rechazo de versiones futuras y migración en
 * temporal de un respaldo del esquema v1.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SafBackupServiceTest {

    private lateinit var db: MdvDatabase
    private lateinit var service: SafBackupService

    private val epd = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -"

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            MdvDatabase::class.java,
        ).allowMainThreadQueries().build()
        service = SafBackupService(
            context = ApplicationProvider.getApplicationContext(),
            database = db,
            appVersion = "v-test",
            now = { 1000L },
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun seed() {
        val dao = db.backupRestoreDao()
        dao.insertCharacters(listOf(CharacterEntity("c1", "Rulo", 1L)))
        dao.insertCatMemory(listOf(CatMemoryEntity(1, "c1", "clave", "valor", 2L)))
        dao.insertCatPreferences(listOf(CatPreferenceEntity(1, "c1", "clave", "valor", 3L)))
        dao.insertCatAssets(listOf(CatAssetEntity(1, "c1", "image", "cats/rulo.png", "CC0", 4L)))
        dao.insertPositions(listOf(PositionEntity(epd, epd, null, null, 5L)))
        dao.insertPositionStats(listOf(PositionStatEntity(1, epd, "e2e4", 5, 3, false, 6L)))
        dao.insertGames(
            listOf(GameEntity("g1", "mdvlib:g1", "Partida", "PGN", "1. e4 *", "a", true, 7L, "c1")),
        )
        dao.insertRecentGames(listOf(RecentGameEntity("r1", "prefs:last_game", epd, "e2e4", "bot", null, 8L)))
        dao.insertStatistics(listOf(StatisticEntity("game:games", "game", "games", 1L, 9L)))
        dao.insertOpenings(listOf(OpeningEntity(1, "C20", "King's Pawn", "e4 e5")))
    }

    private fun wipeAll() {
        val dao = db.backupRestoreDao()
        db.runInTransaction {
            dao.clearPositionStats()
            dao.clearPositions()
            dao.clearGames()
            dao.clearRecentGames()
            dao.clearStatistics()
            dao.clearOpenings()
            dao.clearCatMemory()
            dao.clearCatPreferences()
            dao.clearCatAssets()
            dao.clearCharacters()
        }
    }

    private fun export(mode: BackupMode = BackupMode.FULL): ByteArray =
        ByteArrayOutputStream().also { service.export(mode, it) }.toByteArray()

    private fun import(bytes: ByteArray, compressedSize: Long? = bytes.size.toLong()) =
        service.import(ByteArrayInputStream(bytes), compressedSize)

    private fun entriesOf(bytes: ByteArray): Map<String, ByteArray> =
        BackupArchive.read(ByteArrayInputStream(bytes), bytes.size.toLong())

    private fun archiveOf(entries: Map<String, ByteArray>): ByteArray =
        ByteArrayOutputStream()
            .also { BackupArchive.write(entries - BackupFiles.CHECKSUMS, it) }
            .toByteArray()

    @Test
    fun `exportar e importar restaura todas las tablas`() {
        seed()
        val backup = export()
        wipeAll()

        val report = import(backup)

        assertEquals(BackupMode.FULL, report.mode)
        assertNull(report.migratedFrom)
        val core = LocalDataManager(db).core
        assertEquals(1, core.games().size)
        assertEquals("c1", core.game("g1")!!.characterId)
        assertEquals(epd, core.position(epd)!!.canonicalEpd)
        assertEquals(5, core.positionStats(epd).single().samples)
        assertEquals(1L, core.statistic("game:games"))
        assertEquals("Rulo", db.characterDao().character("c1")!!.name)
        assertEquals(1, db.characterDao().memory("c1").size)
        assertEquals(1, db.characterDao().preferences("c1").size)
        assertEquals(1, db.characterDao().assets("c1").size)
    }

    @Test
    fun `si la restauracion falla no se pierde nada`() {
        seed()
        // Dos filas con el mismo id de PK: el códec no lo detecta (clave compuesta
        // distinta), pero Room lo rechaza dentro de la transacción.
        val duplicatePk = BackupContents(
            positions = listOf(PositionEntity(epd, epd, null, null, 0L)),
            positionStats = listOf(
                PositionStatEntity(7, epd, "e2e4", 1, 1, false, 0L),
                PositionStatEntity(7, epd, "d2d4", 1, 1, false, 0L),
            ),
        )
        val manifest = BackupManifest(
            roomSchemaVersion = MdvDatabase.SCHEMA_VERSION,
            createdAt = 0L,
            mode = BackupMode.FULL,
            appVersion = "v-test",
            counts = duplicatePk.countsFor(BackupMode.FULL),
        )
        val entries = mapOf(BackupFiles.MANIFEST to BackupCodec.encodeManifest(manifest)) +
            BackupCodec.encodeTables(duplicatePk, BackupMode.FULL)
        val broken = archiveOf(entries)

        try {
            import(broken)
            fail("Debe fallar por PK duplicada")
        } catch (expected: Exception) {
            // Rollback esperado.
        }
        // Los datos originales siguen ahí (la transacción revirtió los borrados).
        assertEquals(1, LocalDataManager(db).core.games().size)
        assertEquals(1, db.characterDao().characters().size)
        assertEquals(1, db.characterDao().memory("c1").size)
        assertEquals(1, LocalDataManager(db).core.positionStats(epd).size)
    }

    @Test
    fun `la restauracion selectiva no toca CORE`() {
        seed()
        val backup = export(BackupMode.CHARACTERS)
        val dao = db.backupRestoreDao()
        dao.updateCharacter("c1", "Otro nombre", 99L)
        dao.insertGames(
            listOf(GameEntity("g2", "mdvlib:g2", "Otra", "PGN", "1. d4 *", "", false, 11L, "c1")),
        )

        val report = import(backup)

        assertEquals(BackupMode.CHARACTERS, report.mode)
        // CORE intacto, incluida la FK del personaje.
        assertEquals(2, LocalDataManager(db).core.games().size)
        assertEquals("c1", LocalDataManager(db).core.game("g2")!!.characterId)
        assertEquals("Rulo", db.characterDao().character("c1")!!.name)
        assertEquals(1L, db.characterDao().character("c1")!!.createdAt)
    }

    @Test
    fun `un respaldo de esquema futuro se rechaza sin tocar datos`() {
        seed()
        val entries = entriesOf(export()).toMutableMap()
        val manifest = BackupCodec.decodeManifest(entries.getValue(BackupFiles.MANIFEST))
        entries[BackupFiles.MANIFEST] = BackupCodec.encodeManifest(
            manifest.copy(roomSchemaVersion = MdvDatabase.SCHEMA_VERSION + 1),
        )
        val future = archiveOf(entries)

        try {
            import(future)
            fail("Debe rechazar un esquema futuro")
        } catch (e: BackupException) {
            assertTrue(e.message!!.contains("más nuevo"))
        }
        assertEquals(1, LocalDataManager(db).core.games().size)
        assertEquals(1, db.characterDao().characters().size)
    }

    @Test
    fun `un respaldo v1 se migra en temporal e importa`() = runBlocking(Dispatchers.IO) {
        val contents = BackupContents(
            games = listOf(
                GameEntity("g1", "mdvlib:g1", "Partida v1", "PGN", "1. e4 *", "", false, 7L),
            ),
            positions = listOf(PositionEntity(epd, epd, null, null, 5L)),
            positionStats = listOf(PositionStatEntity(1, epd, "e2e4", 2, 1, false, 6L)),
            statistics = listOf(StatisticEntity("game:games", "game", "games", 1L, 9L)),
            characters = listOf(CharacterEntity("c1", "Rulo", 1L)),
            catMemory = listOf(CatMemoryEntity(1, "c1", "clave", "valor", 2L)),
        )
        val v1Manifest = BackupManifest(
            roomSchemaVersion = 1,
            createdAt = 0L,
            mode = BackupMode.FULL,
            appVersion = "v1",
            counts = contents.countsFor(BackupMode.FULL),
        )
        val entries = mapOf(BackupFiles.MANIFEST to BackupCodec.encodeManifest(v1Manifest)) +
            BackupCodec.encodeTables(contents, BackupMode.FULL)

        val report = service.import(ByteArrayInputStream(archiveOf(entries)), null)

        assertEquals(1, report.migratedFrom)
        assertEquals(1, LocalDataManager(db).core.games().size)
        assertEquals("Rulo", db.characterDao().character("c1")!!.name)
        assertEquals(2, LocalDataManager(db).core.positionStats(epd).single().samples)
        // La BD temporal se limpia siempre.
        val dbDir = ApplicationProvider.getApplicationContext<android.content.Context>()
            .getDatabasePath("x").parentFile!!
        assertTrue(dbDir.listFiles().orEmpty().none { it.name.startsWith("mdv-restore-temp-") })
    }

    @Test
    fun `un JSON corrupto no cambia la base`() {
        seed()
        val entries = entriesOf(export()).toMutableMap()
        entries[BackupFiles.GAMES] = "[{ roto".toByteArray()
        val broken = archiveOf(entries)

        try {
            import(broken)
            fail("Debe rechazar el JSON corrupto")
        } catch (e: BackupException) {
            assertTrue(e.message!!.contains("JSON"))
        }
        assertEquals(1, LocalDataManager(db).core.games().size)
        assertEquals(1, db.characterDao().characters().size)
    }
}
