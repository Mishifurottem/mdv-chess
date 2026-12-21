package mdv.chess.app.data.db.backup

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import mdv.chess.app.data.db.LocalDataManager
import mdv.chess.app.data.db.MdvDatabase
import mdv.chess.app.data.db.characters.CatMemoryEntity
import mdv.chess.app.data.db.characters.CharacterEntity
import mdv.chess.app.data.db.core.GameEntity
import mdv.chess.app.data.db.core.PositionEntity
import mdv.chess.app.data.db.core.PositionStatEntity
import mdv.chess.app.data.db.core.StatisticEntity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

/** Respaldo SAF real sobre el dispositivo, incluida la migración v1 → v2. */
@RunWith(AndroidJUnit4::class)
class SafBackupDeviceTest {

    private lateinit var db: MdvDatabase
    private lateinit var service: SafBackupService
    private lateinit var context: Context

    private val epd = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -"

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, MdvDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        service = SafBackupService(context, db, appVersion = "device-test", now = { 1234L })
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun seed() {
        val dao = db.backupRestoreDao()
        dao.insertCharacters(listOf(CharacterEntity("c1", "Rulo", 1L)))
        dao.insertCatMemory(listOf(CatMemoryEntity(1, "c1", "clave", "valor", 2L)))
        dao.insertPositions(listOf(PositionEntity(epd, epd, null, null, 3L)))
        dao.insertPositionStats(listOf(PositionStatEntity(1, epd, "e2e4", 5, 3, false, 4L)))
        dao.insertGames(listOf(GameEntity("g1", "mdvlib:g1", "Partida", "PGN", "1. e4 *", "", false, 5L, "c1")))
        dao.insertStatistics(listOf(StatisticEntity("game:games", "game", "games", 1L, 6L)))
    }

    private fun export(mode: BackupMode = BackupMode.FULL): ByteArray =
        ByteArrayOutputStream().also { service.export(mode, it) }.toByteArray()

    private fun import(bytes: ByteArray) =
        service.import(ByteArrayInputStream(bytes), bytes.size.toLong())

    @Test
    fun idaYVueltaCompleta() {
        seed()
        val backup = export()

        db.backupRestoreDao().clearPositionStats()
        db.backupRestoreDao().clearPositions()
        db.backupRestoreDao().clearGames()
        db.backupRestoreDao().clearStatistics()
        db.backupRestoreDao().clearCatMemory()
        db.backupRestoreDao().clearCharacters()
        assertEquals(0, LocalDataManager(db).core.games().size)

        val report = import(backup)

        assertEquals(BackupMode.FULL, report.mode)
        assertEquals(null, report.migratedFrom)
        assertEquals(1, LocalDataManager(db).core.games().size)
        assertEquals("c1", LocalDataManager(db).core.game("g1")!!.characterId)
        assertEquals("Rulo", db.characterDao().character("c1")!!.name)
        assertEquals("valor", db.characterDao().memory("c1").single().value)
    }

    @Test
    fun unRespaldoV1SeMigraEnElDispositivo() {
        val contents = BackupContents(
            games = listOf(GameEntity("g1", "mdvlib:g1", "Partida v1", "PGN", "", "", false, 7L)),
            positions = listOf(PositionEntity(epd, epd, null, null, 5L)),
            characters = listOf(CharacterEntity("c1", "Rulo", 1L)),
        )
        val manifest = BackupManifest(
            roomSchemaVersion = 1,
            createdAt = 0L,
            mode = BackupMode.FULL,
            appVersion = "v1",
            counts = contents.countsFor(BackupMode.FULL),
        )
        val entries = mapOf(BackupFiles.MANIFEST to BackupCodec.encodeManifest(manifest)) +
            BackupCodec.encodeTables(contents, BackupMode.FULL)
        val bytes = ByteArrayOutputStream()
            .also { BackupArchive.write(entries, it) }
            .toByteArray()

        val report = import(bytes)

        assertEquals(1, report.migratedFrom)
        assertEquals("Partida v1", LocalDataManager(db).core.game("g1")!!.title)
        assertEquals("Rulo", db.characterDao().character("c1")!!.name)
    }

    @Test
    fun elRollbackConservaTodo() {
        seed()
        val manifest = BackupManifest(
            roomSchemaVersion = MdvDatabase.SCHEMA_VERSION,
            createdAt = 0L,
            mode = BackupMode.FULL,
            appVersion = "device-test",
            counts = emptyMap(),
        )
        val duplicatePk = BackupContents(
            positions = listOf(PositionEntity(epd, epd, null, null, 0L)),
            positionStats = listOf(
                PositionStatEntity(7, epd, "e2e4", 1, 1, false, 0L),
                PositionStatEntity(7, epd, "d2d4", 1, 1, false, 0L),
            ),
        )
        val brokenManifest = manifest.copy(counts = duplicatePk.countsFor(BackupMode.FULL))
        val entries = mapOf(BackupFiles.MANIFEST to BackupCodec.encodeManifest(brokenManifest)) +
            BackupCodec.encodeTables(duplicatePk, BackupMode.FULL)
        val bytes = ByteArrayOutputStream().also { BackupArchive.write(entries, it) }.toByteArray()

        try {
            import(bytes)
            fail("Debe fallar por PK duplicada")
        } catch (_: Exception) {
        }
        assertEquals(1, LocalDataManager(db).core.games().size)
        assertEquals(1, db.characterDao().characters().size)
    }

    @Test
    fun unEsquemaFuturoSeRechaza() {
        seed()
        val entries = BackupArchive.read(ByteArrayInputStream(export()), null).toMutableMap()
        val manifest = BackupCodec.decodeManifest(entries.getValue(BackupFiles.MANIFEST))
        entries[BackupFiles.MANIFEST] =
            BackupCodec.encodeManifest(manifest.copy(roomSchemaVersion = MdvDatabase.SCHEMA_VERSION + 1))
        val bytes = ByteArrayOutputStream().also { BackupArchive.write(entries - BackupFiles.CHECKSUMS, it) }.toByteArray()

        try {
            import(bytes)
            fail("Debe rechazar un esquema futuro")
        } catch (e: BackupException) {
            assertTrue(e.message!!.contains("más nuevo"))
        }
        assertEquals(1, LocalDataManager(db).core.games().size)
    }
}
