package mdv.chess.app.data.learning

import mdv.chess.app.engine.hybrid.EcosystemDefaults

/** Clave posicional canónica: EPD de 4 campos (sin reloj ni contador de jugada). */
object CanonicalPosition {
    const val ZOBRIST_VERSION = 1

    fun epd(fen: String): String {
        val parts = fen.trim().split(Regex("\\s+"))
        require(parts.size >= 4) { "FEN inválida: $fen" }
        // Un EPD canónico exige un tablero con 8 filas y un turno válido:
        // cuatro tokens cualesquiera no son una posición.
        require(parts[0].split('/').size == 8) { "FEN inválida: $fen" }
        require(parts[1] == "w" || parts[1] == "b") { "FEN inválida: $fen" }
        return parts.take(4).joinToString(" ")
    }
}

enum class ConfidenceLevel { UNKNOWN, PROVISIONAL, CONFIRMED }

/** Niveles de confianza y ventana pre/post sonda (DB-02). */
object PatternAnalyzer {

    fun confidence(samples: Int, recent: Boolean = true, qualityOk: Boolean = true): ConfidenceLevel = when {
        samples < EcosystemDefaults.CONFIDENCE_PROVISIONAL_MIN_SAMPLES -> ConfidenceLevel.UNKNOWN
        samples < EcosystemDefaults.CONFIDENCE_CONFIRMED_MIN_SAMPLES || !recent || !qualityOk -> ConfidenceLevel.PROVISIONAL
        else -> ConfidenceLevel.CONFIRMED
    }
}

/** Reglas de sondas (`is_probe`) sin contaminar el perfil base. */
object ProbePolicy {

    data class GameFlags(val hasProbe: Boolean, val probeTriggeredAtPly: Int? = null)

    fun canTriggerProbe(
        probesThisGame: Int,
        gamesSinceLastProbe: Int,
        enabled: Boolean = true,
    ): Boolean = enabled &&
        probesThisGame < EcosystemDefaults.PROBE_MAX_PER_GAME &&
        gamesSinceLastProbe >= EcosystemDefaults.PROBE_MIN_GAME_COOLDOWN

    /** Estadística por posición/jugada: siempre excluye la sonda. */
    fun countsForPositionStats(isProbe: Boolean): Boolean = !isProbe

    /**
     * Métrica de hábitos por partida: una reacción alterada por la sonda no debe
     * contar como perfil base, salvo en jugadas anteriores al disparo.
     */
    fun countsForHabitStats(flags: GameFlags, ply: Int): Boolean =
        !flags.hasProbe || flags.probeTriggeredAtPly == null || ply < flags.probeTriggeredAtPly
}
