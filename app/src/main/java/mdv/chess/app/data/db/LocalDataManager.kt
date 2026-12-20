package mdv.chess.app.data.db

import mdv.chess.app.data.db.characters.CharacterDao
import mdv.chess.app.data.db.core.CoreReadOnlyPort
import mdv.chess.app.data.db.core.RoomCoreReadOnlyPort
import mdv.chess.app.data.db.legacy.LegacyDataImporter
import mdv.chess.app.data.db.legacy.LegacyImportResult
import mdv.chess.app.data.db.legacy.LegacySnapshot

/**
 * Fachada de datos locales sobre Room.
 *
 * - CORE solo se expone en lectura ([core]); la escritura está encapsulada en
 *   la importación transaccional ([importLegacy]).
 * - La biblioteca de archivos y los `SharedPreferences` siguen siendo la
 *   fuente de la UI hasta que la migración se complete; esta clase no los toca
 *   ni los borra.
 */
class LocalDataManager(private val database: MdvDatabase) {

    val core: CoreReadOnlyPort = RoomCoreReadOnlyPort(database.coreReadDao())

    val characters: CharacterDao = database.characterDao()

    /**
     * Importa la instantánea heredada en una única transacción.
     * Es idempotente: repetirla no duplica filas ni pisa datos existentes.
     */
    fun importLegacy(
        snapshot: LegacySnapshot,
        now: Long = System.currentTimeMillis(),
    ): LegacyImportResult {
        lateinit var result: LegacyImportResult
        database.runInTransaction {
            result = LegacyDataImporter(database.coreImportDao()).import(snapshot, now)
        }
        return result
    }
}
