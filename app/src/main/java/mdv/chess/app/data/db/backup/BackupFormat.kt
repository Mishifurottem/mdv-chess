package mdv.chess.app.data.db.backup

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

/** Identificadores del contenedor de respaldo (ZIP + JSON). */
const val BACKUP_FORMAT = "mdv-chess-backup"
const val BACKUP_FORMAT_VERSION = 1

/** `FULL` = CORE + CHARACTERS; `CHARACTERS` = solo personajes y memorias. */
enum class BackupMode(val wire: String) {
    FULL("full"),
    CHARACTERS("characters"),
    ;

    companion object {
        fun fromWire(value: String): BackupMode? = entries.firstOrNull { it.wire == value }
    }
}

/** Nombres de las entradas del ZIP (rutas internas fijas y auditables). */
object BackupFiles {
    const val MANIFEST = "manifest.json"
    const val CHECKSUMS = "checksums.sha256"

    const val GAMES = "database/games.json"
    const val RECENT_GAMES = "database/recent_games.json"
    const val POSITIONS = "database/positions.json"
    const val POSITION_STATS = "database/position_stats.json"
    const val STATISTICS = "database/statistics.json"
    const val OPENINGS = "database/openings.json"

    const val CHARACTERS = "characters/characters.json"
    const val CAT_MEMORY = "characters/cat_memory.json"
    const val CAT_PREFERENCES = "characters/cat_preferences.json"
    const val CAT_ASSETS = "characters/cat_assets.json"

    val CORE: List<String> = listOf(GAMES, RECENT_GAMES, POSITIONS, POSITION_STATS, STATISTICS, OPENINGS)
    val CHARACTERS_TABLES: List<String> = listOf(CHARACTERS, CAT_MEMORY, CAT_PREFERENCES, CAT_ASSETS)
    val ALL: List<String> = CORE + CHARACTERS_TABLES

    private val allowed = Regex(
        "^(manifest\\.json|checksums\\.sha256|database/[a-z_]+\\.json|characters/[a-z_]+\\.json)$",
    )

    /**
     * Defensa anti zip-slip: solo se aceptan nombres fijos. Nada de rutas
     * absolutas, `..`, separadores de Windows ni entradas arbitrarias; además
     * el importador nunca escribe entradas en disco por su nombre.
     */
    fun isAllowed(name: String): Boolean = allowed.matches(name)
}

data class BackupManifest(
    val format: String = BACKUP_FORMAT,
    val version: Int = BACKUP_FORMAT_VERSION,
    val roomSchemaVersion: Int,
    val createdAt: Long,
    val mode: BackupMode,
    val appVersion: String,
    /** Filas por archivo, para detectar respaldos truncados o manipulados. */
    val counts: Map<String, Int>,
)

/** Contenido completo (o selectivo) de un respaldo ya validado. */
data class BackupContents(
    val games: List<GameEntity> = emptyList(),
    val recentGames: List<RecentGameEntity> = emptyList(),
    val positions: List<PositionEntity> = emptyList(),
    val positionStats: List<PositionStatEntity> = emptyList(),
    val statistics: List<StatisticEntity> = emptyList(),
    val openings: List<OpeningEntity> = emptyList(),
    val characters: List<CharacterEntity> = emptyList(),
    val catMemory: List<CatMemoryEntity> = emptyList(),
    val catPreferences: List<CatPreferenceEntity> = emptyList(),
    val catAssets: List<CatAssetEntity> = emptyList(),
) {
    fun counts(): Map<String, Int> = mapOf(
        BackupFiles.GAMES to games.size,
        BackupFiles.RECENT_GAMES to recentGames.size,
        BackupFiles.POSITIONS to positions.size,
        BackupFiles.POSITION_STATS to positionStats.size,
        BackupFiles.STATISTICS to statistics.size,
        BackupFiles.OPENINGS to openings.size,
        BackupFiles.CHARACTERS to characters.size,
        BackupFiles.CAT_MEMORY to catMemory.size,
        BackupFiles.CAT_PREFERENCES to catPreferences.size,
        BackupFiles.CAT_ASSETS to catAssets.size,
    )

    fun countsFor(mode: BackupMode): Map<String, Int> = counts().filterKeys { it in mode.files() }
}

class BackupException(message: String, cause: Throwable? = null) : Exception(message, cause)

/** Decisión sobre la versión de esquema Room del respaldo frente a la actual. */
sealed interface SchemaDecision {
    data object ImportDirectly : SchemaDecision
    data class MigrateInTemporary(val fromVersion: Int) : SchemaDecision
    data class Reject(val reason: String) : SchemaDecision

    companion object {
        fun decide(backupVersion: Int, currentVersion: Int): SchemaDecision = when {
            backupVersion == currentVersion -> ImportDirectly
            backupVersion > currentVersion -> Reject(
                "El respaldo es de un esquema más nuevo ($backupVersion > $currentVersion)",
            )
            else -> MigrateInTemporary(backupVersion)
        }
    }
}
