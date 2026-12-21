package mdv.chess.app.engine.hybrid

/**
 * Parámetros ajustables del ecosistema. Todos son `DEFAULT_TUNABLE`:
 * ningún test debe depender de números repetidos fuera de aquí.
 */
object EcosystemDefaults {
    const val ARBITER_TOP_K_PER_ENGINE = 3
    const val ARBITER_MAX_CANDIDATES = 6
    const val ARBITER_MAX_EXTENSION_RATIO = 0.35
    const val ARBITER_EXTENSION_WDL_GAP = 0.25
    const val ENGINE_STOP_GRACE_MS = 250L

    const val CONFIDENCE_PROVISIONAL_MIN_SAMPLES = 5
    const val CONFIDENCE_CONFIRMED_MIN_SAMPLES = 20

    const val PROBE_MAX_PER_GAME = 1
    const val PROBE_MIN_GAME_COOLDOWN = 3

    // Ecosistema felino (Sprint 3)
    const val CAT_ARRIVAL_MAX_PER_WEEK = 2
    const val CAT_ARRIVAL_MAX_QUEUE = 2
    const val CAT_ARRIVAL_MIN_NEW_GAMES = 3
    const val CAT_EMOTION_EXCITED_STREAK = 3
    const val CAT_EMOTION_FRUSTRATED_STREAK = 5
    const val CAT_EMOTION_DECAY_MINUTES = 10L
    const val CAT_SLEEPY_IDLE_MINUTES = 30L
    const val CAT_LONG_SESSION_MINUTES = 90L

    const val SECRET_BOSS_MIN_VALID_GAMES = 25
    const val SECRET_BOSS_MIN_STREAK = 5
    const val SECRET_BOSS_MAX_ACPL = 45
    const val SECRET_BOSS_MIN_SESSIONS = 2

    const val SAF_MAX_ENTRIES = 500
    const val SAF_MAX_UNCOMPRESSED_MB = 64
    const val SAF_MAX_COMPRESSION_RATIO = 20

    // Auto-auditoría del motor (Sprint 3+)
    const val AUDIT_MIN_DELTA_CP = 250
    const val BLIND_SPOT_SIMILARITY_THRESHOLD = 0.55

    /** Reparto del presupuesto global entre los dos motores (suma 1.0). */
    const val MDV_BUDGET_SHARE = 0.6
}
