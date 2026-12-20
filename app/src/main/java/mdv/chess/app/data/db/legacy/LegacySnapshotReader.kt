package mdv.chess.app.data.db.legacy

import android.content.Context
import mdv.chess.app.data.GameLibrary

/**
 * Lee los datos heredados sin modificarlos.
 *
 * Solo usa APIs de lectura: `GameLibrary.list()` (no escribe) y
 * `SharedPreferences.all` / `get*` (nunca `edit()`).
 * Los originales siguen donde estaban después de importar.
 */
class LegacySnapshotReader(
    private val context: Context,
    private val library: GameLibrary = GameLibrary(context),
) {

    fun read(): LegacySnapshot {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stats = context.getSharedPreferences(STATS, Context.MODE_PRIVATE)

        val lastFen = prefs.getString(KEY_LAST_FEN, "").orEmpty()
        val recentGame = if (lastFen.isBlank()) {
            null
        } else {
            LegacyRecentGame(
                fen = lastFen,
                moves = prefs.getString(KEY_LAST_MOVES, "").orEmpty()
                    .split(' ')
                    .filter { it.isNotBlank() },
                mode = prefs.getString(KEY_LAST_MODE, "").orEmpty(),
                result = prefs.getString(KEY_LAST_RESULT, "").orEmpty().ifBlank { null },
                savedAt = prefs.getLong(KEY_LAST_AT, 0L),
                whiteMs = prefs.getLong(KEY_LAST_WMS, 0L),
                blackMs = prefs.getLong(KEY_LAST_BMS, 0L),
                incrementMs = prefs.getLong(KEY_LAST_INC, 0L),
            )
        }

        val statistics = stats.all.mapNotNull { (key, value) ->
            (value as? Number)?.toLong()?.let { key to it }
        }.toMap()

        return LegacySnapshot(
            library = library.list().map { item ->
                LegacyLibraryItem(
                    id = item.id,
                    type = item.type.name,
                    title = item.title,
                    content = item.content,
                    tags = item.tags,
                    favorite = item.favorite,
                    createdAt = item.createdAt,
                )
            },
            recentGame = recentGame,
            statistics = statistics,
        )
    }

    companion object {
        const val PREFS = "mdv_chess_prefs"
        const val STATS = "mdv_stats"

        private const val KEY_LAST_FEN = "last_fen"
        private const val KEY_LAST_MOVES = "last_moves"
        private const val KEY_LAST_MODE = "last_mode"
        private const val KEY_LAST_RESULT = "last_result"
        private const val KEY_LAST_AT = "last_at"
        private const val KEY_LAST_WMS = "last_wms"
        private const val KEY_LAST_BMS = "last_bms"
        private const val KEY_LAST_INC = "last_inc"
    }
}
