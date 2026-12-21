package mdv.chess.app.data.characters

import mdv.chess.app.engine.hybrid.EcosystemDefaults

/**
 * Jefe secreto: **Bola de Pelos del Apocalipsis**.
 *
 * No se anuncia en el roster ni puede aparecer en la primera sesión. Solo se
 * desbloquea con evidencia sostenida de juego real (partidas válidas, racha y
 * precisión), nunca con compras ni monedas.
 */
object SecretBoss {

    const val ID = "bola-de-pelos"
    const val NAME = "Bola de Pelos del Apocalipsis"

    /** Umbrales, todos `DEFAULT_TUNABLE` en `EcosystemDefaults`. */
    val MIN_VALID_GAMES: Int = EcosystemDefaults.SECRET_BOSS_MIN_VALID_GAMES
    val MIN_STREAK: Int = EcosystemDefaults.SECRET_BOSS_MIN_STREAK
    val MAX_ACPL: Int = EcosystemDefaults.SECRET_BOSS_MAX_ACPL
    val MIN_SESSIONS: Int = EcosystemDefaults.SECRET_BOSS_MIN_SESSIONS

    data class Stats(
        val validGames: Int,
        val bestStreak: Int,
        /** Centipeones perdidos de media por jugada. */
        val averageCentipawnLoss: Int,
        val sessionsPlayed: Int,
        val defeated: Boolean = false,
    )

    fun canAppear(stats: Stats): Boolean = blockingReason(stats) == null

    /** Motivo del bloqueo, o null si puede aparecer (útil para diagnóstico). */
    fun blockingReason(stats: Stats): String? = when {
        stats.sessionsPlayed < MIN_SESSIONS -> "Nunca en la primera sesión"
        stats.defeated -> "Ya derrotado"
        stats.validGames < MIN_VALID_GAMES -> "Faltan partidas válidas (${stats.validGames}/$MIN_VALID_GAMES)"
        stats.bestStreak < MIN_STREAK -> "Falta racha (${stats.bestStreak}/$MIN_STREAK)"
        stats.averageCentipawnLoss > MAX_ACPL -> "ACPL demasiado alto (${stats.averageCentipawnLoss}/$MAX_ACPL)"
        else -> null
    }
}
