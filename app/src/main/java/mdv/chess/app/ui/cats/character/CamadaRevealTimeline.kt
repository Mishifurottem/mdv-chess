package mdv.chess.app.ui.cats.character

/**
 * Timeline canónico del reveal.
 *
 * Sustituye `DESIGN.md` §4. Un solo reloj lineal de [TOTAL_MS]; cada beat es una
 * ventana con solapes declarados. El pop aporta el overshoot (no hay un spring
 * por parte) y el movimiento reducido devuelve estados finales sin oscilación.
 */
enum class RevealBeat { PRESENCE, INK, BLOOM, ANTICIPATION, CHROME, POP, LIFE }

data class BeatWindow(val beat: RevealBeat, val startMs: Int, val endMs: Int) {
    init {
        require(startMs >= 0) { "startMs negativo" }
        require(endMs > startMs) { "Ventana vacía: $startMs..$endMs" }
    }
}

object CamadaRevealTimeline {

    const val TOTAL_MS = 1_200
    const val REDUCED_FADE_MS = 180

    /** Ventanas ordenadas por inicio; los solapes son intencionales. */
    val windows: List<BeatWindow> = listOf(
        BeatWindow(RevealBeat.PRESENCE, 0, 150),
        BeatWindow(RevealBeat.INK, 100, 450),
        BeatWindow(RevealBeat.BLOOM, 250, 800),
        BeatWindow(RevealBeat.ANTICIPATION, 590, 700),
        BeatWindow(RevealBeat.CHROME, 600, 900),
        BeatWindow(RevealBeat.POP, 700, 820),
        BeatWindow(RevealBeat.LIFE, 820, 1_200),
    ).sortedBy { it.startMs }

    private val byBeat: Map<RevealBeat, BeatWindow> = windows.associateBy { it.beat }

    fun window(beat: RevealBeat): BeatWindow =
        byBeat[beat] ?: error("Beat sin ventana: $beat")

    /**
     * 0..1 con ease-in-out, 0 antes de la ventana y 1 después.
     * Con [reducedMotion] solo devuelve 0 o 1: sin oscilación.
     */
    fun value(beat: RevealBeat, timeMs: Long, reducedMotion: Boolean = false): Float {
        if (reducedMotion) return if (timeMs <= 0L) 0f else 1f
        val window = window(beat)
        if (timeMs <= window.startMs) return 0f
        if (timeMs >= window.endMs) return 1f
        val p = (timeMs - window.startMs).toFloat() / (window.endMs - window.startMs)
        return easeInOut(p)
    }

    /** Escala del pop: squash 0,94 → stretch 1,06 → asentar en 1. */
    fun popScale(timeMs: Long, reducedMotion: Boolean = false): Float {
        if (reducedMotion) return 1f
        val p = value(RevealBeat.POP, timeMs)
        return when {
            p <= 0f -> 1f
            p < 0.3f -> lerp(1f, 0.94f, p / 0.3f)
            p < 0.65f -> lerp(0.94f, 1.06f, (p - 0.3f) / 0.35f)
            else -> lerp(1.06f, 1f, (p - 0.65f) / 0.35f)
        }
    }

    /** El ojo se colorea al final del bloom (650..750 ms). */
    fun eyeColor(timeMs: Long, reducedMotion: Boolean = false): Float {
        if (reducedMotion) return if (timeMs <= 0L) 0f else 1f
        return ((timeMs - 650f) / 100f).coerceIn(0f, 1f)
    }

    fun isComplete(timeMs: Long): Boolean = timeMs >= TOTAL_MS

    private fun easeInOut(p: Float): Float {
        val x = p.coerceIn(0f, 1f)
        return if (x < 0.5f) 2f * x * x else 1f - 2f * (1f - x) * (1f - x)
    }

    private fun lerp(from: Float, to: Float, t: Float): Float =
        from + (to - from) * t.coerceIn(0f, 1f)
}
