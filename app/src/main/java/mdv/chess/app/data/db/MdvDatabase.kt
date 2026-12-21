package mdv.chess.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import mdv.chess.app.data.db.characters.CatAssetEntity
import mdv.chess.app.data.db.characters.CatMemoryEntity
import mdv.chess.app.data.db.characters.CatPreferenceEntity
import mdv.chess.app.data.db.characters.CharacterDao
import mdv.chess.app.data.db.characters.CharacterEntity
import mdv.chess.app.data.db.core.CoreImportDao
import mdv.chess.app.data.db.core.CoreReadDao
import mdv.chess.app.data.db.core.GameEntity
import mdv.chess.app.data.db.core.OpeningEntity
import mdv.chess.app.data.db.core.PositionEntity
import mdv.chess.app.data.db.core.PositionStatEntity
import mdv.chess.app.data.db.core.RecentGameEntity
import mdv.chess.app.data.db.core.StatisticEntity

/** Versión actual del esquema; `@Database` y el respaldo usan este mismo valor. */
const val MDV_DATABASE_VERSION = 2

/**
 * BD local única con separación lógica CORE/CHARACTERS (ver docs/ARCHITECTURE.md).
 *
 * Versión 2: índices compuestos del ecosistema (v1 fue el esquema inicial).
 * Los esquemas exportados se versionan en `app/schemas/` y cualquier cambio
 * futuro exige una migración explícita (nunca `fallbackToDestructiveMigration`).
 */
@Database(
    entities = [
        // CORE
        GameEntity::class,
        RecentGameEntity::class,
        PositionEntity::class,
        PositionStatEntity::class,
        StatisticEntity::class,
        OpeningEntity::class,
        // CHARACTERS
        CharacterEntity::class,
        CatMemoryEntity::class,
        CatPreferenceEntity::class,
        CatAssetEntity::class,
    ],
    version = MDV_DATABASE_VERSION,
    exportSchema = true,
)
abstract class MdvDatabase : RoomDatabase() {

    abstract fun coreReadDao(): CoreReadDao

    abstract fun coreImportDao(): CoreImportDao

    abstract fun characterDao(): CharacterDao

    abstract fun backupRestoreDao(): mdv.chess.app.data.db.backup.BackupRestoreDao

    companion object {
        const val NAME = "mdv_chess.db"
        const val SCHEMA_VERSION = MDV_DATABASE_VERSION

        /** v1 → v2: sustituye índices simples por los compuestos del ecosistema. */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP INDEX IF EXISTS index_games_character_id")
                db.execSQL("DROP INDEX IF EXISTS index_games_created_at")
                db.execSQL("DROP INDEX IF EXISTS index_positions_zobrist_hash")
                db.execSQL("DROP INDEX IF EXISTS index_position_stats_canonical_epd")

                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_games_character_id_created_at " +
                        "ON games(character_id, created_at)",
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_games_has_probe_created_at " +
                        "ON games(has_probe, created_at)",
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_positions_zobrist_hash_zobrist_version " +
                        "ON positions(zobrist_hash, zobrist_version)",
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_position_stats_canonical_epd_is_probe " +
                        "ON position_stats(canonical_epd, is_probe)",
                )
            }
        }

        val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_1_2)
    }
}
