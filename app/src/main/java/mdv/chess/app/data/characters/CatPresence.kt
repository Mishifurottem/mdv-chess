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
/** Fase de la partida según el número de jugadas. */
enum class GamePhase { OPENING, MIDDLEGAME, ENDGAME }

/** Calidad de una jugada según el cambio de evaluación (en centipawns). */
enum class MoveQuality { BRILLIANT, GOOD, INACCURACY, MISTAKE, BLUNDER }

fun gamePhase(moveCount: Int): GamePhase = when {
    moveCount < 10 -> GamePhase.OPENING
    moveCount < 30 -> GamePhase.MIDDLEGAME
    else -> GamePhase.ENDGAME
}

fun moveQuality(evalDeltaCp: Int): MoveQuality = when {
    evalDeltaCp >= 100 -> MoveQuality.BRILLIANT
    evalDeltaCp >= -50 -> MoveQuality.GOOD
    evalDeltaCp >= -100 -> MoveQuality.INACCURACY
    evalDeltaCp >= -200 -> MoveQuality.MISTAKE
    else -> MoveQuality.BLUNDER
}

/** Triggers permitidos por fase de partida. */
fun allowedTriggers(phase: GamePhase): Set<String> = when (phase) {
    GamePhase.OPENING -> setOf("start", "idle", "mistake", "capture", "strong_move")
    GamePhase.MIDDLEGAME -> setOf("start", "idle", "long_think", "mistake", "capture", "check",
        "strong_move", "comeback", "victory", "defeat", "draw", "promotion")
    GamePhase.ENDGAME -> setOf("idle", "long_think", "mistake", "capture", "check",
        "strong_move", "comeback", "victory", "defeat", "draw")
}

enum class CatMatchEvent(val trigger: String) {
    CAPTURE("capture"),
    CHECK("check"),
    MATE("check"),
    DRAW("draw"),
    WIN("defeat"),
    LOSS("victory"),
    PROMOTION("strong_move"),
    BOT_MISTAKE("mistake"),
    START("start"),
    IDLE("idle"),
    LONG_THINK("long_think"),
    STRONG_MOVE("strong_move"),
    MISTAKE("mistake"),
    COMEBACK("comeback"),
}

/**
 * Devuelve un diálogo del catálogo para el gato y trigger dados.
 * Si no hay diálogos o el gato no existe, devuelve una cadena vacía.
 * El selector aplica no-repetición reciente a través de [recentlyUsed].
 */
fun lineFor(catId: String, event: CatMatchEvent, recentlyUsed: MutableSet<String> = mutableSetOf()): String {
    val options = CatDialogueCatalog.get(catId, event.trigger)
    if (options.isEmpty()) return ""
    val fresh = options.filter { it !in recentlyUsed }
    val pool = if (fresh.isNotEmpty()) fresh else options
    val chosen = pool.random()
    recentlyUsed.add(chosen)
    // Limitar el conjunto de recientes: eliminar la mitad más antigua en vez de borrar todo.
    if (recentlyUsed.size > 20) {
        val toRemove = recentlyUsed.take(recentlyUsed.size / 2)
        recentlyUsed.removeAll(toRemove.toSet())
    }
    return chosen
}

/**
 * Acota las reacciones para no molestar: como mucho una cada [cooldownMs].
 * Mutable y determinista (sin reloj propio): el tiempo se pasa desde fuera.
 */
class MatchReactionDirector(private val cooldownMs: Long = 6_000) {
    private val lock = Any()
    private var lastAt: Long = Long.MIN_VALUE / 2

    private val recentlyUsed = mutableSetOf<String>()

    /** Devuelve la reacción o `null` si aún no toca. */
    fun reaction(event: CatMatchEvent, emotion: CatEmotion, catId: String, nowMs: Long): CatReaction? = synchronized(lock) {
        if (nowMs - lastAt < cooldownMs) return null
        lastAt = nowMs
        reactionFor(emotion).copy(line = lineFor(catId, event, recentlyUsed))
    }

    fun reset() = synchronized(lock) {
        lastAt = Long.MIN_VALUE / 2
        recentlyUsed.clear()
    }
}
