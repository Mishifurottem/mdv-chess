package mdv.chess.app.data.db.legacy

import mdv.chess.app.data.db.core.GameEntity
import mdv.chess.app.data.db.core.OpeningEntity
import mdv.chess.app.data.db.core.PositionEntity
import mdv.chess.app.data.db.core.PositionStatEntity
import mdv.chess.app.data.db.core.RecentGameEntity
import mdv.chess.app.data.db.core.StatisticEntity
import mdv.chess.app.data.learning.CanonicalPosition

/**
 * Traduce la instantánea heredada a filas de la BD. Es una función pura:
 * no toca disco, ni `SharedPreferences`, ni Room; por eso se puede probar en
 * JVM y garantiza por construcción que el origen no se modifica.
 *
 * Identidad e idempotencia:
 * - juegos: `source_key = mdvlib:<uuid>` (índice único)
 * - última partida: `source_key = prefs:last_game`
 * - posiciones: EPD canónico de 4 campos
 * - estadísticas: `id = <namespace>:<clave>`
 */
object LegacyImportPlanner {

    const val NAMESPACE_GAME = "game"
    const val NAMESPACE_PUZZLE = "puzzle"
    const val NAMESPACE_CATEGORY = "category"
    const val NAMESPACE_LEGACY = "legacy"

    private const val RECENT_GAME_SOURCE = "prefs:last_game"

    fun plan(snapshot: LegacySnapshot, now: Long): LegacyImportPlan {
        val games = snapshot.library.map { item ->
            GameEntity(
                id = "mdvlib:${item.id}",
                sourceKey = "mdvlib:${item.id}",
                title = item.title,
                kind = item.type,
                content = item.content,
                tags = item.tags.joinToString("|"),
                favorite = item.favorite,
                createdAt = item.createdAt,
            )
        }

        val recentGame = snapshot.recentGame
            ?.takeIf { it.fen.isNotBlank() }
            ?.let {
                RecentGameEntity(
                    id = RECENT_GAME_SOURCE,
                    sourceKey = RECENT_GAME_SOURCE,
                    fen = it.fen,
                    moves = it.moves.joinToString(" "),
                    mode = it.mode,
                    result = it.result,
                    savedAt = it.savedAt,
                    whiteMs = it.whiteMs,
                    blackMs = it.blackMs,
                    incrementMs = it.incrementMs,
                )
            }

        // Posiciones conocidas: FEN de biblioteca y posición de "Continuar".
        val knownFens = buildList {
            snapshot.library.filter { it.type == "FEN" }.forEach { add(it.content) }
            snapshot.recentGame?.fen?.let { add(it) }
        }
        val positions = knownFens
            .mapNotNull { fen -> runCatching { CanonicalPosition.epd(fen) }.getOrNull() }
            .distinct()
            .map { epd ->
                PositionEntity(
                    canonicalEpd = epd,
                    fen = epd,
                    // Sin hash de motor real: null y el índice no se usa.
                    zobristHash = null,
                    zobristVersion = null,
                    createdAt = now,
                )
            }

        // No hay estadísticas por posición en los datos heredados: se conserva
        // la lista vacía para que el plan sea explícito (y el esquema, probado).
        val positionStats = emptyList<PositionStatEntity>()

        val statistics = snapshot.statistics.entries
            .sortedBy { it.key }
            .map { (legacyKey, value) ->
                val (namespace, statKey) = classify(legacyKey)
                StatisticEntity(
                    id = "$namespace:$statKey",
                    namespace = namespace,
                    statKey = statKey,
                    value = value,
                    updatedAt = now,
                )
            }
            .distinctBy { it.id }

        // Todavía no hay datos de aperturas en la instalación heredada.
        val openings = emptyList<OpeningEntity>()

        return LegacyImportPlan(
            games = games,
            recentGame = recentGame,
            positions = positions,
            positionStats = positionStats,
            statistics = statistics,
            openings = openings,
        )
    }

    /** Mapea las claves de `mdv_stats` a `(namespace, clave)` sin perder ninguna. */
    fun classify(legacyKey: String): Pair<String, String> = when {
        legacyKey == "games" -> NAMESPACE_GAME to "games"
        legacyKey == "wins" -> NAMESPACE_GAME to "wins"
        legacyKey == "losses" -> NAMESPACE_GAME to "losses"
        legacyKey == "draws" -> NAMESPACE_GAME to "draws"
        legacyKey == "puzzles" -> NAMESPACE_PUZZLE to "attempts"
        legacyKey == "solved" -> NAMESPACE_PUZZLE to "solved"
        legacyKey == "streak" -> NAMESPACE_PUZZLE to "best_streak"
        legacyKey.startsWith("cat_") && legacyKey.endsWith("_att") ->
            NAMESPACE_CATEGORY to "${legacyKey.removePrefix("cat_").removeSuffix("_att")}:att"
        legacyKey.startsWith("cat_") && legacyKey.endsWith("_sol") ->
            NAMESPACE_CATEGORY to "${legacyKey.removePrefix("cat_").removeSuffix("_sol")}:sol"
        else -> NAMESPACE_LEGACY to legacyKey
    }
}
