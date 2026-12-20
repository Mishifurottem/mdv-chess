package mdv.chess.app.data.db.legacy

import mdv.chess.app.data.db.core.GameEntity
import mdv.chess.app.data.db.core.OpeningEntity
import mdv.chess.app.data.db.core.PositionEntity
import mdv.chess.app.data.db.core.PositionStatEntity
import mdv.chess.app.data.db.core.RecentGameEntity
import mdv.chess.app.data.db.core.StatisticEntity

/**
 * Instantánea de solo lectura de los datos que existían antes de Room:
 * `library/` (archivos con extensión `.mdvlib`) y los `SharedPreferences` `mdv_chess_prefs` /
 * `mdv_stats`. Es un valor inmutable: quien la lee no puede modificar el origen.
 */
data class LegacySnapshot(
    val library: List<LegacyLibraryItem> = emptyList(),
    val recentGame: LegacyRecentGame? = null,
    val statistics: Map<String, Long> = emptyMap(),
)

/** Un `.mdvlib` ya decodificado por `GameLibrary`. */
data class LegacyLibraryItem(
    val id: String,
    /** `PGN` o `FEN`. */
    val type: String,
    val title: String,
    val content: String,
    val tags: List<String>,
    val favorite: Boolean,
    val createdAt: Long,
)

/** Última partida guardada en `mdv_chess_prefs`. */
data class LegacyRecentGame(
    val fen: String,
    val moves: List<String>,
    val mode: String,
    val result: String?,
    val savedAt: Long,
    val whiteMs: Long = 0L,
    val blackMs: Long = 0L,
    val incrementMs: Long = 0L,
)

/** Filas que se insertarán en la BD; vacío = nada que importar. */
data class LegacyImportPlan(
    val games: List<GameEntity> = emptyList(),
    val recentGame: RecentGameEntity? = null,
    val positions: List<PositionEntity> = emptyList(),
    val positionStats: List<PositionStatEntity> = emptyList(),
    val statistics: List<StatisticEntity> = emptyList(),
    val openings: List<OpeningEntity> = emptyList(),
)

/** Resultado de una importación: filas nuevas realmente insertadas. */
data class LegacyImportResult(
    val games: Int = 0,
    val recentGame: Int = 0,
    val positions: Int = 0,
    val positionStats: Int = 0,
    val statistics: Int = 0,
    val openings: Int = 0,
)
