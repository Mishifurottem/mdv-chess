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
)

/** Preferencias locales de la app (sin red, sin cuentas). */
class AppPrefs private constructor(context: Context) {

    private val prefs = context.getSharedPreferences("mdv_chess_prefs", Context.MODE_PRIVATE)

    /** 0 = sistema, 1 = claro, 2 = oscuro. */
    var themeMode by mutableIntStateOf(prefs.getInt("theme_mode", 0))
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

    fun updateBotLevel(value: Int) {
        botLevel = value
        prefs.edit().putInt("bot_level", value).apply()
    }

    fun updateEngineKey(value: String) {
        engineKey = value
        prefs.edit().putString("engine_key", value).apply()
    }

    fun saveLastGame(fen: String, moves: List<String>, mode: String, result: String?) {
        lastGameFen = fen
        lastGameMoves = moves.joinToString(" ")
        lastGameMode = mode
        lastGameResult = result ?: ""
        lastGameAt = System.currentTimeMillis()
        prefs.edit()
            .putString("last_fen", fen)
            .putString("last_moves", lastGameMoves)
            .putString("last_mode", mode)
            .putString("last_result", result ?: "")
            .putLong("last_at", lastGameAt)
            .apply()
    }

    fun clearLastGame() {
        lastGameFen = ""
        lastGameMoves = ""
        lastGameMode = ""
        lastGameResult = ""
        lastGameAt = 0L
        prefs.edit()
            .remove("last_fen")
            .remove("last_moves")
            .remove("last_mode")
            .remove("last_result")
            .remove("last_at")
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
        )
    }

    companion object {
        @Volatile
        private var instance: AppPrefs? = null

        fun of(context: Context): AppPrefs = instance ?: synchronized(this) {
            instance ?: AppPrefs(context.applicationContext).also { instance = it }
        }
    }
}
