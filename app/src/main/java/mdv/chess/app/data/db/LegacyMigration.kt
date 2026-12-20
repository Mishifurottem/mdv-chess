package mdv.chess.app.data.db

import android.content.Context
import android.content.SharedPreferences
import mdv.chess.app.data.db.legacy.LegacyImportResult
import mdv.chess.app.data.db.legacy.LegacySnapshot
import mdv.chess.app.data.db.legacy.LegacySnapshotReader
import java.io.File

/** Resultado de intentar la migración única al arrancar. */
data class LegacyMigrationResult(
    val executed: Boolean,
    val backupDir: File? = null,
    val imported: LegacyImportResult = LegacyImportResult(),
)

/**
 * Migración única de los datos heredados (`SharedPreferences` + `.mdvlib`) a
 * Room, con respaldo previo.
 *
 * Garantías:
 * - No bloquea el arranque: el llamador la ejecuta en segundo plano.
 * - No borra ni modifica los datos originales.
 * - La marca de completada se escribe solo tras una importación correcta; si
 *   algo falla, se reintenta en el siguiente arranque (la importación es
 *   idempotente).
 */
class LegacyMigration(
    private val prefs: SharedPreferences,
    private val backup: () -> File,
    private val snapshot: () -> LegacySnapshot,
    private val import: (LegacySnapshot, Long) -> LegacyImportResult,
) {

    fun runIfPending(now: Long = System.currentTimeMillis()): LegacyMigrationResult {
        if (prefs.getBoolean(FLAG_DONE, false)) return LegacyMigrationResult(executed = false)
        val backupDir = backup()
        val imported = import(snapshot(), now)
        prefs.edit().putBoolean(FLAG_DONE, true).commit()
        return LegacyMigrationResult(executed = true, backupDir = backupDir, imported = imported)
    }

    companion object {
        const val PREFS = "mdv_chess_prefs"
        const val FLAG_DONE = "room_import_v1_done"

        fun forContext(context: Context): LegacyMigration {
            val app = context.applicationContext
            return LegacyMigration(
                prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE),
                backup = { LocalBackup.capture(app) },
                snapshot = { LegacySnapshotReader(app).read() },
                import = { snapshot, now -> LocalData.manager(app).importLegacy(snapshot, now) },
            )
        }
    }
}
