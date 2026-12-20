package mdv.chess.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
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

/**
 * BD local única con separación lógica CORE/CHARACTERS (ver docs/ARCHITECTURE.md).
 *
 * Versión 1: esquema inicial. Los esquemas exportados se versionan en
 * `app/schemas/` y cualquier cambio futuro exige una migración explícita
 * (nunca `fallbackToDestructiveMigration`).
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
    version = 1,
    exportSchema = true,
)
abstract class MdvDatabase : RoomDatabase() {

    abstract fun coreReadDao(): CoreReadDao

    abstract fun coreImportDao(): CoreImportDao

    abstract fun characterDao(): CharacterDao

    companion object {
        const val NAME = "mdv_chess.db"
    }
}
