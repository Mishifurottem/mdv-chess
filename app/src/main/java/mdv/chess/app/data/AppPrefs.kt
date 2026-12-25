package mdv.chess.app.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Última partida jugada, para "Continuar" en Inicio. */
data class RecentGame(
    val fen: String,
    val moves: List<String>,
    val mode: String,
    val result: String?,
    val savedAt: Long,
    val whiteMs: Long = 0L,
    val blackMs: Long = 0L,
    val incrementMs: Long = 0L,
)

/** Preferencias locales de la app (sin red, sin cuentas). */
class AppPrefs private constructor(context: Context) {

    private val prefs = context.getSharedPreferences("mdv_chess_prefs", Context.MODE_PRIVATE)

    /**
     * Migración única de tema al arrancar: White Botanical es el default y una
     * preferencia heredada se conserva. Ver `ThemePolicy` y THEME_MIGRATION.md.
     */
    private val initialTheme: ThemeResolution = run {
        val storedKey = prefs.getString("global_theme", null)
        val storedMode = if (prefs.contains("theme_mode")) {
            prefs.getInt("theme_mode", ThemePolicy.DEFAULT_MODE)
        } else {
            null
        }
        if (prefs.getBoolean(ThemePolicy.MIGRATION_FLAG, false)) {
            ThemeResolution(
                key = storedKey ?: ThemePolicy.BOTANICAL_KEY,
                mode = storedMode ?: ThemePolicy.DEFAULT_MODE,
            )
        } else {
            ThemePolicy.resolveInitial(storedKey, storedMode).also { resolved ->
                prefs.edit()
                    .putString("global_theme", resolved.key)
                    .putInt("theme_mode", resolved.mode)
                    .putBoolean(ThemePolicy.MIGRATION_FLAG, true)
                    .apply()
            }
        }
    }

    /** 0 = sistema, 1 = claro, 2 = oscuro, 3 = gótico. */
    var themeMode by mutableIntStateOf(initialTheme.mode)
        private set

    var boardPalette by mutableIntStateOf(prefs.getInt("board_palette", 0))
        private set

    var pieceSet by mutableIntStateOf(prefs.getInt("piece_set", 0))
        private set

    var showCoordinates by mutableStateOf(prefs.getBoolean("coords", true))
        private set

    var showArrow by mutableStateOf(prefs.getBoolean("arrow", true))
        private set

    var haptics by mutableStateOf(prefs.getBoolean("haptics", true))
        private set

    var sounds by mutableStateOf(prefs.getBoolean("sounds", true))
        private set

    /** Tema global unificado. Botánico por defecto (White Botanical). */
    var globalThemeKey by mutableStateOf(initialTheme.key)
        private set

    /** Onboarding completado (no volver a mostrar). Default false: siempre se muestra al menos una vez. */
    var onboardingCompleted by mutableStateOf(prefs.getBoolean("onboarding_done", false))
        private set

    // Sistema de bienvenida (independiente del tema principal)
    var welcomeEnabled by mutableStateOf(prefs.getBoolean("welcome_enabled", true))
        private set
    var welcomeAnimations by mutableStateOf(prefs.getBoolean("welcome_animations", true))
        private set
    var welcomeVariant by mutableStateOf(prefs.getInt("welcome_variant", 0).coerceIn(0, 2))
        private set
    var bootAnimations by mutableStateOf(prefs.getBoolean("boot_animations", true))
        private set

    /** Dos jugadores: el tablero se orienta hacia el jugador que mueve. */
    var autoFlip by mutableStateOf(prefs.getBoolean("auto_flip", false))
        private set

    /** Dibuja las piezas del bando superior giradas 180 (como un tablero físico). */
    var rotatePieces by mutableStateOf(prefs.getBoolean("rotate_pieces", false))
        private set

    /** Háptica inmersiva experimental (celebraciones). */
    var immersiveHaptics by mutableStateOf(prefs.getBoolean("haptics_immersive", false))
        private set
    var hapticMate by mutableStateOf(prefs.getBoolean("haptic_mate", true))
        private set
    var hapticPromotion by mutableStateOf(prefs.getBoolean("haptic_promotion", true))
        private set
    var hapticBrilliant by mutableStateOf(prefs.getBoolean("haptic_brilliant", true))
        private set

    /** Nivel del bot: 1 (más fácil) a 13 (más difícil). */
    var botLevel by mutableIntStateOf(
        prefs.getInt("bot_level", 6).let { stored ->
            // Migración de la escala antigua (0 fácil, 1 medio, 2 difícil).
            if (stored in 0..2) listOf(3, 6, 10)[stored] else stored.coerceIn(1, 13)
        },
    )
        private set

    /** Motor preferido: mdv | legacy. */
    var engineKey by mutableStateOf(prefs.getString("engine_key", "mdv") ?: "mdv")
        private set

    /** Modo +18: diálogos más confianzudos (requiere confirmación del usuario). */
    var adultMode by mutableStateOf(prefs.getBoolean("adult_mode", false))
        private set

    /** Gato rival seleccionado en Jugar (id del roster); null = automático. */
    var selectedRivalId by mutableStateOf(prefs.getString("selected_rival_id", null))
        private set

    var lastGameFen by mutableStateOf(prefs.getString("last_fen", "") ?: "")
        private set
    var lastGameMoves by mutableStateOf(prefs.getString("last_moves", "") ?: "")
        private set
    var lastGameMode by mutableStateOf(prefs.getString("last_mode", "") ?: "")
        private set
    var lastGameResult by mutableStateOf(prefs.getString("last_result", "") ?: "")
        private set
    var lastGameAt by mutableLongStateOf(prefs.getLong("last_at", 0L))
        private set
    var lastGameWhiteMs by mutableLongStateOf(prefs.getLong("last_wms", 0L))
        private set
    var lastGameBlackMs by mutableLongStateOf(prefs.getLong("last_bms", 0L))
        private set
    var lastGameIncrementMs by mutableLongStateOf(prefs.getLong("last_inc", 0L))
        private set

    fun updateThemeMode(value: Int) {
        themeMode = value
        prefs.edit().putInt("theme_mode", value).apply()
    }

    fun updateBoardPalette(value: Int) {
        boardPalette = value
        prefs.edit().putInt("board_palette", value).apply()
    }

    fun updatePieceSet(value: Int) {
        pieceSet = value
        prefs.edit().putInt("piece_set", value).apply()
    }

    fun updateShowCoordinates(value: Boolean) {
        showCoordinates = value
        prefs.edit().putBoolean("coords", value).apply()
    }

    fun updateShowArrow(value: Boolean) {
        showArrow = value
        prefs.edit().putBoolean("arrow", value).apply()
    }

    fun updateHaptics(value: Boolean) {
        haptics = value
        prefs.edit().putBoolean("haptics", value).apply()
    }

    fun updateSounds(value: Boolean) {
        sounds = value
        prefs.edit().putBoolean("sounds", value).apply()
    }

    fun updateGlobalThemeKey(value: String) {
        globalThemeKey = value
        prefs.edit().putString("global_theme", value).apply()
    }

    /** Aplica una de las tres opciones principales (Sistema/White/Dark). */
    fun updatePrimaryTheme(choice: PrimaryThemeChoice) {
        val target = ThemePolicy.applyPrimary(choice)
        globalThemeKey = target.key
        themeMode = target.mode
        prefs.edit()
            .putString("global_theme", target.key)
            .putInt("theme_mode", target.mode)
            .apply()
    }

    fun updateOnboardingCompleted(value: Boolean) {
        onboardingCompleted = value
        prefs.edit().putBoolean("onboarding_done", value).apply()
    }

    /**
     * Gatos ya presentados con el flujo de ingreso. La colección muestra solo
     * hasta este número: el resto se presenta de uno en uno.
     */
    var catsIntroduced by mutableIntStateOf(prefs.getInt("cats_introduced", 0))
        private set

    fun updateCatsIntroduced(value: Int) {
        catsIntroduced = value.coerceAtLeast(0)
        prefs.edit().putInt("cats_introduced", catsIntroduced).apply()
    }

    fun updateWelcomeEnabled(value: Boolean) {
        prefs.edit().putBoolean("welcome_enabled", value).apply()
        welcomeEnabled = value
    }

    fun updateWelcomeAnimations(value: Boolean) {
        prefs.edit().putBoolean("welcome_animations", value).apply()
        welcomeAnimations = value
    }

    fun updateWelcomeVariant(value: Int) {
        val v = value.coerceIn(0, 2)
        prefs.edit().putInt("welcome_variant", v).apply()
        welcomeVariant = v
    }

    fun updateBootAnimations(value: Boolean) {
        prefs.edit().putBoolean("boot_animations", value).apply()
        bootAnimations = value
    }

    fun updateAutoFlip(value: Boolean) {
        autoFlip = value
        prefs.edit().putBoolean("auto_flip", value).apply()
    }

    fun updateRotatePieces(value: Boolean) {
        rotatePieces = value
        prefs.edit().putBoolean("rotate_pieces", value).apply()
    }

    fun updateImmersiveHaptics(value: Boolean) {
        immersiveHaptics = value
        prefs.edit().putBoolean("haptics_immersive", value).apply()
    }

    fun updateHapticMate(value: Boolean) {
        hapticMate = value
        prefs.edit().putBoolean("haptic_mate", value).apply()
    }

    fun updateHapticPromotion(value: Boolean) {
        hapticPromotion = value
        prefs.edit().putBoolean("haptic_promotion", value).apply()
    }

    fun updateHapticBrilliant(value: Boolean) {
        hapticBrilliant = value
        prefs.edit().putBoolean("haptic_brilliant", value).apply()
    }

    fun updateBotLevel(value: Int) {
        botLevel = value
        prefs.edit().putInt("bot_level", value).apply()
    }

    fun updateEngineKey(value: String) {
        engineKey = value
        prefs.edit().putString("engine_key", value).apply()
    }

    fun updateAdultMode(value: Boolean) {
        adultMode = value
        prefs.edit().putBoolean("adult_mode", value).apply()
    }

    fun updateSelectedRivalId(value: String?) {
        selectedRivalId = value
        if (value == null) prefs.edit().remove("selected_rival_id").apply()
        else prefs.edit().putString("selected_rival_id", value).apply()
    }

    fun saveLastGame(
        fen: String,
        moves: List<String>,
        mode: String,
        result: String?,
        whiteMs: Long = 0L,
        blackMs: Long = 0L,
        incrementMs: Long = 0L,
    ) {
        lastGameFen = fen
        lastGameMoves = moves.joinToString(" ")
        lastGameMode = mode
        lastGameResult = result ?: ""
        lastGameAt = System.currentTimeMillis()
        lastGameWhiteMs = whiteMs
        lastGameBlackMs = blackMs
        lastGameIncrementMs = incrementMs
        prefs.edit()
            .putString("last_fen", fen)
            .putString("last_moves", lastGameMoves)
            .putString("last_mode", mode)
            .putString("last_result", result ?: "")
            .putLong("last_at", lastGameAt)
            .putLong("last_wms", whiteMs)
            .putLong("last_bms", blackMs)
            .putLong("last_inc", incrementMs)
            .apply()
    }

    fun clearLastGame() {
        lastGameFen = ""
        lastGameMoves = ""
        lastGameMode = ""
        lastGameResult = ""
        lastGameAt = 0L
        lastGameWhiteMs = 0L
        lastGameBlackMs = 0L
        lastGameIncrementMs = 0L
        prefs.edit()
            .remove("last_fen")
            .remove("last_moves")
            .remove("last_mode")
            .remove("last_result")
            .remove("last_at")
            .remove("last_wms")
            .remove("last_bms")
            .remove("last_inc")
            .apply()
    }

    fun recentGame(): RecentGame? {
        if (lastGameFen.isBlank()) return null
        return RecentGame(
            fen = lastGameFen,
            moves = lastGameMoves.split(' ').filter { it.isNotBlank() },
            mode = lastGameMode,
            result = lastGameResult.ifBlank { null },
            savedAt = lastGameAt,
            whiteMs = lastGameWhiteMs,
            blackMs = lastGameBlackMs,
            incrementMs = lastGameIncrementMs,
        )
    }

    companion object {
        @Volatile
        private var instance: AppPrefs? = null

        fun of(context: Context): AppPrefs = instance ?: synchronized(this) {
            instance ?: AppPrefs(context.applicationContext).also { instance = it }
        }

        /** Solo tests: relee SharedPreferences como si fuera un proceso nuevo. */
        internal fun resetForTests() {
            instance = null
        }
    }
}
