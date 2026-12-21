package mdv.chess.app.data.characters

import mdv.chess.app.data.learning.ErrorMotif
import mdv.chess.app.data.learning.PlayerPatterns
import mdv.chess.app.data.learning.ThreatResponse
import mdv.chess.app.engine.EngineLine
import mdv.chess.app.engine.SearchLimits

/**
 * Datos del jugador que ya existen en la app, en forma pura y testeable.
 * (Se construye desde `StatsStore` en la capa de UI.)
 */
data class PlayerSnapshot(
    val games: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val puzzlesAttempted: Int = 0,
    val puzzlesSolved: Int = 0,
    /** Precisión 0..100 por categoría con al menos un intento. */
    val categoryAccuracy: Map<String, Int> = emptyMap(),
)

/**
 * El gato rival de una partida: quién juega contra el humano y cómo modula al
 * motor. Determinista a partir de las partidas jugadas (rotación del roster).
 */
object CatRival {

    fun pick(gamesPlayed: Int, roster: List<CatProfile> = CatRoster.all): CatProfile =
        roster[Math.floorMod(gamesPlayed, roster.size)]

    /**
     * Traduce lo que hoy existe a [PlayerPatterns] sin inventar datos:
     * las categorías flojas son los errores recurrentes y la precisión de
     * puzzles aproxima la respuesta a amenazas.
     */    fun patterns(snapshot: PlayerSnapshot): PlayerPatterns {
        val weak = snapshot.categoryAccuracy.filterValues { it < 50 }
        return PlayerPatterns(
            recurringErrors = weak.map { (category, accuracy) ->
                // Más muestras cuanto peor es la precisión: la confianza no sube sola.
                ErrorMotif(motif = category, count = (100 - accuracy) / 10, confidence = mdv.chess.app.data.learning.PatternAnalyzer.confidence((100 - accuracy) / 10))
            }.sortedByDescending { it.count },
            threatResponse = ThreatResponse(snapshot.puzzlesAttempted, snapshot.puzzlesSolved),
        )
    }

    /** Instantánea del jugador con lo que ya existe en la app, sin inventar datos. */
    fun snapshot(stats: mdv.chess.app.data.StatsStore): PlayerSnapshot = PlayerSnapshot(
        games = stats.gamesPlayed,
        wins = stats.wins,
        losses = stats.losses,
        draws = stats.draws,
        puzzlesAttempted = stats.puzzlesAttempted,
        puzzlesSolved = stats.puzzlesSolved,
        categoryAccuracy = stats.trainingProfile().categoryAccuracy.mapKeys { it.key.name },
    )

    /** Modula los límites base (nivel de dificultad) con el estilo y los patrones. */
    fun limits(base: SearchLimits, cat: CatProfile, patterns: PlayerPatterns): SearchLimits {
        val style = cat.playStyle()
        val adjustment = CatPatternAdapter.adjust(cat, patterns)
        val depth = ((base.depth ?: 2) + style.depthBias + adjustment.depthBias).coerceIn(1, 12)
        val time = ((base.timeMs ?: 800L) * style.timeBudgetFactor).toLong().coerceIn(100L, 10_000L)
        return base.copy(depth = depth, timeMs = time)
    }
}

/**
 * Elección de jugada del gato: con probabilidad [blunderRisk] elige una línea
 * no óptima entre las que ofrece el motor (MultiPV), determinada por [roll].
 * El resultado siempre es una jugada propuesta por el motor.
 */
object CatMoveChooser {

    fun choose(lines: List<EngineLine>, blunderRisk: Float, roll: Float): String? {
        val candidates = lines.filter { it.pv.isNotEmpty() }
        if (candidates.isEmpty()) return null
        val risk = blunderRisk.coerceIn(0f, 1f)
        if (candidates.size == 1 || roll >= risk) return candidates.first().pv.first()
        val alternatives = candidates.drop(1)
        if (alternatives.isEmpty()) return candidates.first().pv.first()
        val slot = ((roll / risk.coerceAtLeast(0.0001f)) * alternatives.size)
            .toInt()
            .coerceIn(0, alternatives.lastIndex)
        return alternatives[slot].pv.first()
    }
}
