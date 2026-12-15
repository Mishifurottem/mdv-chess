package mdv.chess.app.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

/** Estadísticas locales de juego y entrenamiento (sin cuentas ni red). */
class StatsStore private constructor(context: Context) {

    private val prefs = context.getSharedPreferences("mdv_stats", Context.MODE_PRIVATE)

    var gamesPlayed by mutableIntStateOf(prefs.getInt("games", 0))
        private set
    var wins by mutableIntStateOf(prefs.getInt("wins", 0))
        private set
    var losses by mutableIntStateOf(prefs.getInt("losses", 0))
        private set
    var draws by mutableIntStateOf(prefs.getInt("draws", 0))
        private set
    var puzzlesAttempted by mutableIntStateOf(prefs.getInt("puzzles", 0))
        private set
    var puzzlesSolved by mutableIntStateOf(prefs.getInt("solved", 0))
        private set
    var bestStreak by mutableIntStateOf(prefs.getInt("streak", 0))
        private set

    fun recordGame(outcome: GameOutcome) {
        gamesPlayed++
        when (outcome) {
            GameOutcome.WIN -> wins++
            GameOutcome.LOSS -> losses++
            GameOutcome.DRAW -> draws++
        }
        prefs.edit()
            .putInt("games", gamesPlayed)
            .putInt("wins", wins)
            .putInt("losses", losses)
            .putInt("draws", draws)
            .apply()
    }

    fun recordPuzzle(success: Boolean, currentStreak: Int) {
        puzzlesAttempted++
        if (success) {
            puzzlesSolved++
            if (currentStreak > bestStreak) bestStreak = currentStreak
        }
        prefs.edit()
            .putInt("puzzles", puzzlesAttempted)
            .putInt("solved", puzzlesSolved)
            .putInt("streak", bestStreak)
            .apply()
    }

    fun reset() {
        prefs.edit().clear().apply()
        gamesPlayed = 0
        wins = 0
        losses = 0
        draws = 0
        puzzlesAttempted = 0
        puzzlesSolved = 0
        bestStreak = 0
    }

    val puzzleAccuracy: Int
        get() = if (puzzlesAttempted == 0) 0 else (puzzlesSolved * 100) / puzzlesAttempted

    companion object {
        @Volatile
        private var instance: StatsStore? = null

        fun of(context: Context): StatsStore =
            instance ?: synchronized(this) {
                instance ?: StatsStore(context.applicationContext).also { instance = it }
            }
    }
}

enum class GameOutcome { WIN, LOSS, DRAW }
