package mdv.chess.app.ui.cats.character

import mdv.chess.app.data.characters.CatEmotion
import mdv.chess.app.ui.cats.model.CamadaPerformanceTier
import kotlin.random.Random

/** Un evento corto con envolvente; nunca un loop infinito. */
data class BehaviorEvent(
    val kind: BehaviorKind,
    val startMs: Long,
    val durationMs: Int,
    val intensity: Float,
) {
    init {
        require(startMs >= 0) { "startMs negativo: $startMs" }
        require(durationMs > 0) { "durationMs debe ser > 0" }
        require(intensity in 0f..1f) { "intensity fuera de 0..1: $intensity" }
    }

    val endMs: Long get() = startMs + durationMs
    val parts: Set<RigPart> get() = PartsByKind.getValue(kind)
}

/** Eventos ordenados y sin solape (puede haber gap). */
data class CamadaBehaviorPlan(val events: List<BehaviorEvent> = emptyList()) {
    init {
        require(events.zipWithNext().all { (a, b) -> a.endMs <= b.startMs }) {
            "Los eventos del plan no pueden solaparse"
        }
    }
}

private val PartsByKind: Map<BehaviorKind, Set<RigPart>> = mapOf(
    BehaviorKind.EAR_TWITCH to setOf(RigPart.EAR_LEFT),
    BehaviorKind.HEAD_TILT to setOf(RigPart.HEAD, RigPart.WHISKERS),
    BehaviorKind.SLOW_BLINK to setOf(RigPart.EYE_LEFT, RigPart.EYE_RIGHT),
    BehaviorKind.TAIL_FLICK to setOf(RigPart.TAIL),
)

/**
 * Scheduler determinista de micro-eventos.
 *
 * Reglas de composición:
 * - máximo un micro-evento a la vez;
 * - prioridad `reveal > reacción > micro-evento > idle`;
 * - la semilla de cada decisión es `hash(catId, evento)`;
 * - la envolvente es attack/hold/release y el idle se mezcla por peso.
 */
object CamadaBehavior {

    const val HORIZON_MS = 120_000L

    /** Tope de seguridad: un horizonte enorme no debe generar millones de eventos. */
    const val MAX_HORIZON_MS = 600_000L
    private const val INITIAL_MIN_MS = 1_200L
    private const val INITIAL_MAX_MS = 2_400L
    private const val GAP_MIN_MS = 400L
    private const val GAP_SPAN_MS = 800L

    fun allowedFor(tier: CamadaPerformanceTier): List<BehaviorKind> = when (tier) {
        CamadaPerformanceTier.LOW -> emptyList()
        CamadaPerformanceTier.MID, CamadaPerformanceTier.HIGH -> BehaviorKind.V1
    }

    fun plan(
        seed: Int,
        personality: CatPersonality,
        mood: CatEmotion,
        tier: CamadaPerformanceTier,
        horizonMs: Long = HORIZON_MS,
    ): CamadaBehaviorPlan {
        if (horizonMs <= 0L) return CamadaBehaviorPlan()
        val horizon = horizonMs.coerceAtMost(MAX_HORIZON_MS)
        val allowed = allowedFor(tier)
        if (allowed.isEmpty()) return CamadaBehaviorPlan()

        val events = ArrayList<BehaviorEvent>()
        var index = 0
        var cursor = INITIAL_MIN_MS +
            (CamadaDrivers.hash(seed, 0, 40) % (INITIAL_MAX_MS - INITIAL_MIN_MS + 1).toInt()).toLong()
        var last: BehaviorKind? = null
        while (cursor < horizon) {
            val kind = pick(seed, index, allowed, personality, mood, last)
            val duration = durationFor(kind, seed, index)
            val intensity = (0.45f + (CamadaDrivers.hash(seed, index, 7) % 56) / 100f).coerceIn(0f, 1f)
            val event = BehaviorEvent(kind, cursor, duration, intensity)
            events += event
            last = kind
            cursor = event.endMs + GAP_MIN_MS +
                (CamadaDrivers.hash(seed, index, 50) % GAP_SPAN_MS.toInt()).toLong()
            index++
        }
        return CamadaBehaviorPlan(events)
    }

    /** Peso final de una clase: personalidad × ánimo × anti-repetición. */
    fun weightOf(
        kind: BehaviorKind,
        personality: CatPersonality,
        mood: CatEmotion,
        last: BehaviorKind? = null,
    ): Float {
        var weight = personality.weight(kind) * moodWeight(kind, mood)
        if (kind == last) weight *= 0.2f
        return weight
    }

    /** Envolvente attack/hold/release, escalada por intensidad. */
    fun envelope(event: BehaviorEvent, timeMs: Long): Float {
        if (timeMs < event.startMs || timeMs > event.endMs) return 0f
        val local = (timeMs - event.startMs).toFloat()
        val duration = event.durationMs.toFloat()
        val attack = minOf(140f, duration * 0.25f)
        val release = minOf(220f, duration * 0.35f)
        val holdEnd = duration - release
        val raw = when {
            local < attack -> local / attack
            local < holdEnd -> 1f
            else -> 1f - (local - holdEnd) / release
        }
        return (raw * event.intensity).coerceIn(0f, 1f)
    }

    /**
     * Escribe en [out] (índice = ordinal de [BehaviorKind]) la envolvente activa.
     * No asigna memoria: recorre el plan con índice y corta al pasar el tiempo.
     */
    fun evaluate(
        plan: CamadaBehaviorPlan,
        timeMs: Long,
        out: FloatArray,
        suppressed: Boolean = false,
    ) {
        require(out.size >= BehaviorKind.entries.size) { "out necesita ${BehaviorKind.entries.size} slots" }
        out.fill(0f)
        if (suppressed) return
        var index = 0
        while (index < plan.events.size) {
            val event = plan.events[index]
            if (event.startMs > timeMs) break
            if (timeMs <= event.endMs) {
                val value = envelope(event, timeMs)
                val slot = event.kind.ordinal
                if (value > out[slot]) out[slot] = value
            }
            index++
        }
    }

    /** El idle cede el peso de la parte tomada por un evento. */
    fun idleWeight(eventValue: Float): Float = 1f - eventValue.coerceIn(0f, 1f)

    /**
     * Mezcla explícita por peso: `idle·(1−w) + pose·w`.
     * Evita la suma ciega de idle + evento en la misma parte.
     */
    fun blend(idle: Float, pose: Float, weight: Float): Float {
        val w = weight.coerceIn(0f, 1f)
        return idle * (1f - w) + pose * w
    }

    /** Prioridad de capas: la primera que gana. */
    fun winner(reveal: Boolean, reaction: Boolean, event: Boolean): BehaviorLayer = when {
        reveal -> BehaviorLayer.REVEAL
        reaction -> BehaviorLayer.REACTION
        event -> BehaviorLayer.MICRO_EVENT
        else -> BehaviorLayer.IDLE
    }

    private fun pick(
        seed: Int,
        index: Int,
        allowed: List<BehaviorKind>,
        personality: CatPersonality,
        mood: CatEmotion,
        last: BehaviorKind?,
    ): BehaviorKind {
        var total = 0f
        var cursor = 0
        while (cursor < allowed.size) {
            total += weightOf(allowed[cursor], personality, mood, last)
            cursor++
        }
        if (total <= 0f) return allowed[Math.floorMod(seed + index, allowed.size)]
        val roll = Random(CamadaDrivers.hash(seed, index, 30)).nextFloat() * total
        var accumulated = 0f
        cursor = 0
        while (cursor < allowed.size) {
            accumulated += weightOf(allowed[cursor], personality, mood, last)
            if (roll < accumulated) return allowed[cursor]
            cursor++
        }
        return allowed.last()
    }

    private fun durationFor(kind: BehaviorKind, seed: Int, index: Int): Int {
        val (min, max) = when (kind) {
            BehaviorKind.EAR_TWITCH -> 120 to 220
            BehaviorKind.HEAD_TILT -> 400 to 700
            BehaviorKind.SLOW_BLINK -> 500 to 800
            BehaviorKind.TAIL_FLICK -> 350 to 600
        }
        return min + CamadaDrivers.hash(seed, index, 60) % (max - min + 1)
    }

    private fun moodWeight(kind: BehaviorKind, mood: CatEmotion): Float = when (mood) {
        CatEmotion.EXCITED -> when (kind) {
            BehaviorKind.TAIL_FLICK -> 2f
            BehaviorKind.EAR_TWITCH -> 1.5f
            BehaviorKind.HEAD_TILT -> 1.1f
            BehaviorKind.SLOW_BLINK -> 0.5f
        }
        CatEmotion.SLEEPY -> when (kind) {
            BehaviorKind.SLOW_BLINK -> 2f
            BehaviorKind.HEAD_TILT -> 0.8f
            BehaviorKind.EAR_TWITCH -> 0.5f
            BehaviorKind.TAIL_FLICK -> 0.4f
        }
        CatEmotion.FOCUSED -> when (kind) {
            BehaviorKind.HEAD_TILT -> 1.4f
            BehaviorKind.EAR_TWITCH -> 1.1f
            BehaviorKind.SLOW_BLINK -> 0.6f
            BehaviorKind.TAIL_FLICK -> 0.9f
        }
        CatEmotion.FRUSTRATED -> when (kind) {
            BehaviorKind.TAIL_FLICK -> 1.8f
            BehaviorKind.EAR_TWITCH -> 1.4f
            BehaviorKind.HEAD_TILT -> 0.7f
            BehaviorKind.SLOW_BLINK -> 0.8f
        }
        CatEmotion.HAPPY -> when (kind) {
            BehaviorKind.HEAD_TILT -> 1.2f
            BehaviorKind.SLOW_BLINK -> 1.3f
            BehaviorKind.EAR_TWITCH -> 1.1f
            BehaviorKind.TAIL_FLICK -> 1.2f
        }
        CatEmotion.CALM -> 1f
    }
}
