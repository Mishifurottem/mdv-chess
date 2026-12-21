package mdv.chess.app.data.characters

import mdv.chess.app.engine.hybrid.EcosystemDefaults

/**
 * Los 6 estados emocionales de un gato.
 *
 * `wire` es el valor estable que se persiste en `cat_preferences`; el resto es
 * presentación (la UI no se toca en este sprint).
 */
enum class CatEmotion(val wire: String, val label: String) {
    CALM("calm", "Tranquilo"),
    HAPPY("happy", "Feliz"),
    EXCITED("excited", "Emocionado"),
    FRUSTRATED("frustrated", "Frustrado"),
    SLEEPY("sleepy", "Dormido"),
    FOCUSED("focused", "Concentrado"),
    ;

    companion object {
        fun fromWire(value: String): CatEmotion? = entries.firstOrNull { it.wire == value }
    }
}

/** Eventos que pueden alterar el ánimo de un gato. */
sealed interface CatEvent {
    data class GameWon(val brilliant: Boolean = false) : CatEvent
    data class GameLost(val blunder: Boolean = false) : CatEvent
    data class PuzzleSolved(val streak: Int = 0) : CatEvent
    data class PuzzleFailed(val streak: Int = 0) : CatEvent
    data object ProbeTriggered : CatEvent
    data class Idle(val minutes: Long) : CatEvent
    data class LongSession(val minutes: Long) : CatEvent
}

/**
 * Máquina de estados pura del ánimo: mismo estado + mismo evento = mismo
 * resultado, sin reloj propio ni aleatoriedad.
 */
object EmotionEngine {

    fun next(current: CatEmotion, event: CatEvent): CatEmotion = when (event) {
        is CatEvent.GameWon ->
            if (event.brilliant) CatEmotion.EXCITED else CatEmotion.HAPPY
        is CatEvent.GameLost ->
            if (event.blunder) CatEmotion.FRUSTRATED else CatEmotion.CALM
        is CatEvent.PuzzleSolved ->
            if (event.streak >= EXCITED_STREAK) CatEmotion.EXCITED else CatEmotion.HAPPY
        is CatEvent.PuzzleFailed ->
            if (event.streak >= FRUSTRATED_STREAK) CatEmotion.FRUSTRATED else CatEmotion.CALM
        CatEvent.ProbeTriggered -> CatEmotion.FOCUSED
        is CatEvent.Idle -> when {
            event.minutes >= SLEEPY_IDLE_MINUTES -> CatEmotion.SLEEPY
            event.minutes >= DECAY_MINUTES -> CatEmotion.CALM
            else -> current
        }
        is CatEvent.LongSession ->
            if (event.minutes >= LONG_SESSION_MINUTES) CatEmotion.SLEEPY else current
    }

    /** Rachas a partir de las cuales una emoción es intensa (DEFAULT_TUNABLE). */
    val EXCITED_STREAK: Int = EcosystemDefaults.CAT_EMOTION_EXCITED_STREAK
    val FRUSTRATED_STREAK: Int = EcosystemDefaults.CAT_EMOTION_FRUSTRATED_STREAK
    val DECAY_MINUTES: Long = EcosystemDefaults.CAT_EMOTION_DECAY_MINUTES
    val SLEEPY_IDLE_MINUTES: Long = EcosystemDefaults.CAT_SLEEPY_IDLE_MINUTES
    val LONG_SESSION_MINUTES: Long = EcosystemDefaults.CAT_LONG_SESSION_MINUTES
}
