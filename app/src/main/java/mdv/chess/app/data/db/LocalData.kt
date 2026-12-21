package mdv.chess.app.data.db

import android.content.Context
import androidx.room.Room
import mdv.chess.app.data.db.legacy.LegacyImportResult
import mdv.chess.app.data.db.legacy.LegacySnapshotReader

/**
 * Punto de entrada Android de la BD Room.
 *
 * No se conecta todavía a la UI: la biblioteca de archivos y
 * `SharedPreferences` siguen funcionando en paralelo (integración no
 * destructiva, ver docs/ARCHITECTURE.md).
 */
object LocalData {

    @Volatile
    private var database: MdvDatabase? = null

    fun database(context: Context): MdvDatabase = database ?: synchronized(this) {
        database ?: Room.databaseBuilder(
            context.applicationContext,
            MdvDatabase::class.java,
            MdvDatabase.NAME,
        )
            .addMigrations(*MdvDatabase.ALL_MIGRATIONS)
            .build()
            .also { database = it }
    }

    fun manager(context: Context): LocalDataManager = LocalDataManager(database(context))

    /**
     * Importa los datos heredados sin borrar `SharedPreferences` ni
     * `SharedPreferences` ni los `.mdvlib` de `filesDir/library/`. Seguro de repetir.
     */
    fun importLegacyData(
        context: Context,
        now: Long = System.currentTimeMillis(),
    ): LegacyImportResult {
        val snapshot = LegacySnapshotReader(context).read()
        return manager(context).importLegacy(snapshot, now)
    }
}
