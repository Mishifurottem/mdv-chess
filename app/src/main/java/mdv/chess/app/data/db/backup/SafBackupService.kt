package mdv.chess.app.data.db.backup

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import mdv.chess.app.data.db.MdvDatabase
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.io.OutputStream

/** Resultado de una restauración SAF. */
data class BackupImportReport(
    val mode: BackupMode,
    val roomSchemaVersion: Int,
    /** Versión antigua migrada en temporal, o null si era el esquema actual. */
    val migratedFrom: Int? = null,
    val counts: Map<String, Int>,
)

/**
 * Exportación e importación de respaldos por el selector del sistema (SAF).
 *
 * - El ZIP se genera/lee en memoria con los límites de [ArchiveLimits].
 * - La restauración se aplica en una única transacción con `ABORT`: si algo
 *   falla, la BD queda exactamente como estaba.
 * - Un respaldo de esquema más nuevo se rechaza; uno más antiguo se migra
 *   primero en una BD temporal (nunca en la real).
 */
class SafBackupService(
    private val context: Context,
    private val database: MdvDatabase,
    private val appVersion: String = "",
    private val now: () -> Long = System::currentTimeMillis,
) {

    // ── Exportación ─────────────────────────────────────────────────────────

    fun export(mode: BackupMode, output: OutputStream): BackupManifest {
        // Una única transacción de lectura = instantánea coherente aunque una
        // restauración esté en curso.
        lateinit var contents: BackupContents
        database.runInTransaction {
            contents = when (mode) {
                BackupMode.FULL -> readAll(database)
                BackupMode.CHARACTERS -> BackupContents(
                    characters = database.characterDao().characters(),
                    catMemory = database.characterDao().allMemory(),
                    catPreferences = database.characterDao().allPreferences(),
                    catAssets = database.characterDao().allAssets(),
                )
            }
        }
        val manifest = BackupManifest(
            roomSchemaVersion = MdvDatabase.SCHEMA_VERSION,
            createdAt = now(),
            mode = mode,
            appVersion = appVersion,
            counts = contents.countsFor(mode),
        )
        val entries = buildMap {
            put(BackupFiles.MANIFEST, BackupCodec.encodeManifest(manifest))
            putAll(BackupCodec.encodeTables(contents, mode))
        }
        BackupArchive.write(entries, output)
        return manifest
    }

    // ── Importación ─────────────────────────────────────────────────────────

    fun import(input: InputStream, compressedSize: Long?): BackupImportReport =
        // Dos restauraciones a la vez se pisarían: se serializan.
        synchronized(restoreLock) {
            importLocked(input, compressedSize)
        }

    private fun importLocked(input: InputStream, compressedSize: Long?): BackupImportReport {
        val entries = BackupArchive.read(input, compressedSize)
        val manifest = BackupCodec.decodeManifest(entries.getValue(BackupFiles.MANIFEST))

        val contents: BackupContents
        var migratedFrom: Int? = null
        when (val decision = SchemaDecision.decide(manifest.roomSchemaVersion, MdvDatabase.SCHEMA_VERSION)) {
            is SchemaDecision.Reject -> throw BackupException(decision.reason)
            SchemaDecision.ImportDirectly -> contents = BackupCodec.decodeTables(entries, manifest)
            is SchemaDecision.MigrateInTemporary -> {
                contents = migrateInTemporary(entries, manifest)
                migratedFrom = decision.fromVersion
            }
        }
        apply(contents, manifest.mode)
        return BackupImportReport(
            mode = manifest.mode,
            roomSchemaVersion = manifest.roomSchemaVersion,
            migratedFrom = migratedFrom,
            counts = contents.countsFor(manifest.mode),
        )
    }

    /**
     * Restaura en la BD real dentro de una transacción. Cualquier excepción
     * (FK, unicidad, E/S) revierte todo.
     */
    private fun apply(contents: BackupContents, mode: BackupMode) {
        val dao = database.backupRestoreDao()
        database.runInTransaction {
            when (mode) {
                BackupMode.FULL -> {
                    // CORE primero; luego CHARACTERS.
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

                    // Inserción en orden de claves foráneas.
                    dao.insertCharacters(contents.characters)
                    dao.insertCatMemory(contents.catMemory)
                    dao.insertCatPreferences(contents.catPreferences)
                    dao.insertCatAssets(contents.catAssets)
                    dao.insertPositions(contents.positions)
                    dao.insertPositionStats(contents.positionStats)
                    dao.insertGames(contents.games)
                    dao.insertRecentGames(contents.recentGames)
                    dao.insertStatistics(contents.statistics)
                    dao.insertOpenings(contents.openings)
                }
                BackupMode.CHARACTERS -> {
                    // Sin borrar personajes: un DELETE dispararía SET NULL en CORE.
                    contents.characters.forEach { character ->
                        val updated = dao.updateCharacter(character.id, character.name, character.createdAt)
                        if (updated == 0) dao.insertCharacters(listOf(character))
                    }
                    val ids = contents.characters.map { it.id }
                    if (ids.isNotEmpty()) {
                        dao.clearCatMemoryOf(ids)
                        dao.clearCatPreferencesOf(ids)
                        dao.clearCatAssetsOf(ids)
                    }
                    dao.insertCatMemory(contents.catMemory)
                    dao.insertCatPreferences(contents.catPreferences)
                    dao.insertCatAssets(contents.catAssets)
                }
            }
        }
    }

    /**
     * Migra un respaldo de esquema antiguo en una BD temporal:
     * 1. crea el esquema antiguo desde `app/schemas/`,
     * 2. inserta las filas del respaldo,
     * 3. abre con Room (versión actual + migraciones) y lo lee ya migrado.
     * Si algo falla, la BD real no se ha tocado.
     */
    private fun migrateInTemporary(
        entries: Map<String, ByteArray>,
        manifest: BackupManifest,
    ): BackupContents {
        // Nombre único: dos importaciones no pueden compartir la BD temporal.
        val tempName = "mdv-restore-temp-${System.nanoTime()}.db"
        val tempFile = context.getDatabasePath(tempName)
        try {
            SchemaDatabaseCreator.create(context, tempFile, manifest.roomSchemaVersion)
            insertBackupRows(tempFile, entries, manifest)
            val temp = Room.databaseBuilder(context, MdvDatabase::class.java, tempName)
                .addMigrations(*MdvDatabase.ALL_MIGRATIONS)
                .build()
            val contents = try {
                readAll(temp)
            } finally {
                temp.close()
            }
            BackupCodec.validate(contents, manifest.mode)
            return contents
        } finally {
            listOf(tempFile, File("${tempFile.path}-wal"), File("${tempFile.path}-shm"))
                .forEach { it.delete() }
        }
    }

    /** Inserta las filas JSON en el esquema antiguo de la BD temporal. */
    private fun insertBackupRows(
        file: File,
        entries: Map<String, ByteArray>,
        manifest: BackupManifest,
    ) {
        val db = SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE)
        try {
            db.beginTransaction()
            try {
                restoreOrder.filter { it in manifest.mode.files() }.forEach { dataFile ->
                    val table = tableOf(dataFile)
                    val columns = SchemaDatabaseCreator
                        .columns(context, manifest.roomSchemaVersion, table)
                        .toSet()
                    val rows = JSONArray(String(entries.getValue(dataFile), Charsets.UTF_8))
                    for (i in 0 until rows.length()) {
                        insertRow(db, table, rows.getJSONObject(i), columns)
                    }
                }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        } finally {
            db.close()
        }
    }

    private fun insertRow(
        db: SQLiteDatabase,
        table: String,
        row: JSONObject,
        columns: Set<String>,
    ) {
        val present = columns.filter { row.has(it) }
        if (present.isEmpty()) return
        val sql = "INSERT OR REPLACE INTO `$table` (" +
            present.joinToString { "`$it`" } + ") VALUES (" +
            present.joinToString { "?" } + ")"
        val statement = db.compileStatement(sql)
        try {
            present.forEachIndexed { index, column ->
                val value = row.get(column)
                val slot = index + 1
                when {
                    value == JSONObject.NULL -> statement.bindNull(slot)
                    value is Boolean -> statement.bindLong(slot, if (value) 1L else 0L)
                    value is Int -> statement.bindLong(slot, value.toLong())
                    value is Long -> statement.bindLong(slot, value)
                    value is Double -> statement.bindDouble(slot, value)
                    else -> statement.bindString(slot, value.toString())
                }
            }
            statement.executeInsert()
        } finally {
            statement.close()
        }
    }

    // ── Lectura ─────────────────────────────────────────────────────────────

    private fun readAll(source: MdvDatabase): BackupContents {
        val core = source.coreReadDao()
        val characters = source.characterDao()
        return BackupContents(
            games = core.games(),
            recentGames = core.recentGames(),
            positions = core.allPositions(),
            positionStats = core.allPositionStats(),
            statistics = core.statistics(),
            openings = core.openings(),
            characters = characters.characters(),
            catMemory = characters.allMemory(),
            catPreferences = characters.allPreferences(),
            catAssets = characters.allAssets(),
        )
    }

    private fun tableOf(dataFile: String): String =
        dataFile.substringAfterLast('/').removeSuffix(".json")

    private companion object {
        /** Serializa restauraciones dentro del proceso. */
        val restoreLock = Any()

        /** Orden de inserción seguro para claves foráneas. */
        val restoreOrder = listOf(
            BackupFiles.CHARACTERS,
            BackupFiles.CAT_MEMORY,
            BackupFiles.CAT_PREFERENCES,
            BackupFiles.CAT_ASSETS,
            BackupFiles.POSITIONS,
            BackupFiles.POSITION_STATS,
            BackupFiles.GAMES,
            BackupFiles.RECENT_GAMES,
            BackupFiles.STATISTICS,
            BackupFiles.OPENINGS,
        )
    }
}
