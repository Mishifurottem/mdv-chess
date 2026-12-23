package mdv.chess.app.data.characters

/**
 * Presencia visible del gato en producción: la emoción persistida se traduce en
 * canales que se ven y se oyen, nunca solo en color.
 *
 * Módulo puro (sin Compose ni Android) para poder testearlo en JVM. La capa de
 * UI decide cómo dibujar la pose/aura y qué SFX existente suena por [CatSound].
 */

/** Postura/expresión del retrato. */
enum class CatPose { RELAXED, PLAYFUL, ALERT, PRICKLY, DROWSY, FOCUSED }

/** Aura concéntrica alrededor del retrato (forma, no solo color). */
enum class CatAura { SOFT, WARM, SPARK, TENSE, DIM, COOL }

/** Sonido semántico; la UI lo resuelve a un SFX existente. */
enum class CatSound { PURR, CHIRP, HISS, SIGH, HUM, TICK }

/** Reacción completa de una emoción: cuatro canales perceptibles. */
data class CatReaction(
    val pose: CatPose,
    val aura: CatAura,
    val line: String,
    val sound: CatSound,
)

/** Emoción persistida → reacción visible. Determinista. */
fun reactionFor(emotion: CatEmotion): CatReaction = when (emotion) {
    CatEmotion.CALM -> CatReaction(CatPose.RELAXED, CatAura.SOFT, "Respira hondo. Aquí no corre prisa.", CatSound.PURR)
    CatEmotion.HAPPY -> CatReaction(CatPose.PLAYFUL, CatAura.WARM, "Buen ritmo. Sigue así.", CatSound.CHIRP)
    CatEmotion.EXCITED -> CatReaction(CatPose.PLAYFUL, CatAura.SPARK, "¡Eso! Otra vez.", CatSound.CHIRP)
    CatEmotion.FRUSTRATED -> CatReaction(CatPose.PRICKLY, CatAura.TENSE, "Ese no era el plan.", CatSound.HISS)
    CatEmotion.SLEEPY -> CatReaction(CatPose.DROWSY, CatAura.DIM, "Despierta si hay mate.", CatSound.SIGH)
    CatEmotion.FOCUSED -> CatReaction(CatPose.FOCUSED, CatAura.COOL, "Silencio: piensa.", CatSound.HUM)
}

/** Eventos de partida que merecen una frase del rival. */
enum class CatMatchEvent { CAPTURE, CHECK, MATE, DRAW, WIN, LOSS, PROMOTION, BOT_MISTAKE }

/** Frase corta por situación; reemplazable sin tocar el resto del sistema. */
fun lineFor(event: CatMatchEvent): String = when (event) {
    CatMatchEvent.CAPTURE -> "Te comiste una pieza. Bien visto."
    CatMatchEvent.CHECK -> "Jaque. No te duermas."
    CatMatchEvent.MATE -> "Mate. La camada lo vio venir."
    CatMatchEvent.DRAW -> "Tablas. A medias, pero justo."
    CatMatchEvent.WIN -> "Victoria. Los bigotes lo sabían."
    CatMatchEvent.LOSS -> "Derrota. Mañana se vuelve a ronronear."
    CatMatchEvent.PROMOTION -> "Coronaste. Eso cambia la partida."
    CatMatchEvent.BOT_MISTAKE -> "El bot resbaló. Aprovecha."
}

/**
 * Acota las reacciones para no molestar: como mucho una cada [cooldownMs].
 * Mutable y determinista (sin reloj propio): el tiempo se pasa desde fuera.
 */
class MatchReactionDirector(private val cooldownMs: Long = 4_000) {
    private var lastAt: Long = Long.MIN_VALUE / 2

    /** Devuelve la reacción o `null` si aún no toca. */
    fun reaction(event: CatMatchEvent, emotion: CatEmotion, nowMs: Long): CatReaction? {
        if (nowMs - lastAt < cooldownMs) return null
        lastAt = nowMs
        return reactionFor(emotion).copy(line = lineFor(event))
    }

    fun reset() {
        lastAt = Long.MIN_VALUE / 2
    }
}
