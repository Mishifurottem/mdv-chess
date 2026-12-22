package mdv.chess.app.ui.cats.character

import mdv.chess.app.data.characters.CatEmotion
import kotlin.math.PI
import kotlin.math.sin

/**
 * Drivers de movimiento: relojes puros y deterministas.
 *
 * Cada función deriva de `timeMs` y de una semilla por parte. No hay reloj de
 * pared ni estado mutable, así que el mismo tiempo produce el mismo frame en
 * dispositivo, preview y test. Con `reducedMotion = true` todas devuelven 0
 * (postura neutra, ojo abierto para [blinkClosure]).
 */
object CamadaDrivers {

    const val BREATH_INHALE_FRACTION = 0.4f
    private const val TAIL_SEGMENT_LAG_RAD = 0.55f

    /** FNV seguido de un avalanche: estable entre plataformas. */
    fun hash(seed: Int, a: Int, b: Int = 0): Int {
        var h = seed xor (a * 0x9E3779B1.toInt()) xor (b * 0x85EBCA77.toInt())
        h = h xor (h ushr 16)
        h *= 0x7FEB352D
        h = h xor (h ushr 15)
        h *= 0x846CA68B.toInt()
        h = h xor (h ushr 16)
        return h and 0x7FFF_FFFF
    }

    fun breathPeriodMs(seed: Int, personality: CatPersonality): Float =
        (2_800f + seed % 800) * personality.breathScale

    /**
     * Respiración asimétrica en −1..1: inhala el 40 % del periodo y exhala el
     * 60 %. El periodo se jitterea por ciclo para que no sea metronómica.
     */
    fun breath(
        timeMs: Long,
        seed: Int,
        personality: CatPersonality,
        reducedMotion: Boolean = false,
    ): Float {
        if (reducedMotion) return 0f
        val period = breathPeriodMs(seed, personality).toLong().coerceAtLeast(1L)
        val t = timeMs.coerceAtLeast(0L)
        val cycle = t / period
        val jitter = (hash(seed, cycle.toInt(), 1) % 301 - 150).toLong()
        val localMs = Math.floorMod(t - cycle * period + jitter, period).toFloat()
        val phase = localMs / period
        return if (phase < BREATH_INHALE_FRACTION) {
            -1f + 2f * (phase / BREATH_INHALE_FRACTION)
        } else {
            1f - 2f * ((phase - BREATH_INHALE_FRACTION) / (1f - BREATH_INHALE_FRACTION))
        }
    }

    /** 0 = ojo abierto, 1 = cerrado. Incluye doble parpadeo ocasional. */
    fun blinkClosure(
        timeMs: Long,
        seed: Int,
        personality: CatPersonality,
        reducedMotion: Boolean = false,
    ): Float {
        if (reducedMotion) return 0f
        val window = (4_600f * personality.blinkScale).toLong().coerceAtLeast(1_500L)
        val t = timeMs.coerceAtLeast(0L)
        val cycle = t / window
        val offset = (hash(seed, cycle.toInt(), 2) % 2_200).toLong()
        val local = t - cycle * window - offset
        var closure = blinkEnvelope(local)
        if (hash(seed, cycle.toInt(), 3) % 100 < 15) {
            closure = maxOf(closure, blinkEnvelope(local - 320L))
        }
        return closure.coerceIn(0f, 1f)
    }

    private fun blinkEnvelope(localMs: Long): Float = when {
        localMs < 0L -> 0f
        localMs < 70L -> localMs / 70f
        localMs < 90L -> 1f
        localMs < 200L -> 1f - (localMs - 90L) / 110f
        else -> 0f
    }

    /** Mirada en −1..1 por eje (0 = X, 1 = Y). Cambia cada ~3,2 s. */
    fun saccade(
        timeMs: Long,
        seed: Int,
        axis: Int,
        reducedMotion: Boolean = false,
    ): Float {
        if (reducedMotion) return 0f
        val window = 3_200L
        val t = timeMs.coerceAtLeast(0L)
        val cycle = t / window
        val local = (t - cycle * window) / 140f
        val p = local.coerceIn(0f, 1f)
        val from = saccadeTarget(seed, cycle - 1, axis)
        val to = saccadeTarget(seed, cycle, axis)
        return from + (to - from) * p
    }

    private fun saccadeTarget(seed: Int, cycle: Long, axis: Int): Float =
        (hash(seed, cycle.toInt(), 10 + axis) % 2_001 - 1_000) / 1_000f

    /** Onda que viaja por 4 segmentos de cola. Grados, acotada a ±18. */
    fun tailAngleDeg(
        timeMs: Long,
        seed: Int,
        personality: CatPersonality,
        segment: Int,
        reducedMotion: Boolean = false,
    ): Float {
        if (reducedMotion) return 0f
        val period = (3_200f / personality.tailSpeed).coerceAtLeast(800f)
        val phase = (timeMs.coerceAtLeast(0L) / period) * 2f * PI.toFloat() -
            segment * TAIL_SEGMENT_LAG_RAD
        val amplitude = 6f + personality.energy * 6f
        return (sin(phase) * amplitude).coerceIn(-18f, 18f)
    }

    /** Ángulo idle de una oreja (0 = izquierda, 1 = derecha). */
    fun earAngleDeg(
        timeMs: Long,
        seed: Int,
        personality: CatPersonality,
        ear: Int,
        reducedMotion: Boolean = false,
    ): Float {
        if (reducedMotion) return 0f
        val period = 5_200f + ear * 700f
        val phase = (timeMs.coerceAtLeast(0L) / period) * 2f * PI.toFloat() +
            (hash(seed, ear, 20) % 628) / 100f
        return (sin(phase) * (2.5f + personality.energy)).coerceIn(-12f, 12f)
    }

    /** Sesgo lento del ánimo, solo lectura. No es movimiento: no se anula. */
    fun moodBias(emotion: CatEmotion): Float = when (emotion) {
        CatEmotion.SLEEPY -> -1f
        CatEmotion.CALM -> -0.3f
        CatEmotion.FOCUSED -> 0.2f
        CatEmotion.HAPPY -> 0.5f
        CatEmotion.EXCITED -> 1f
        CatEmotion.FRUSTRATED -> -0.6f
    }
}
