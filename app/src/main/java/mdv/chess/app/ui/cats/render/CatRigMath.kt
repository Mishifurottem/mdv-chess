package mdv.chess.app.ui.cats.render

import mdv.chess.app.ui.cats.character.PersonalityArchetype

/**
 * Matemática pura del rig: convierte valores de drivers/eventos en ángulos y
 * desplazamientos acotados por parte.
 *
 * No crea objetos de pose por frame: cada función devuelve un escalar. El
 * dibujo las aplica con `rotate`/`scale`/`translate` sobre paths memorizados.
 */
object CatRigMath {

    const val MAX_HEAD_TILT_DEG = 4f
    const val MAX_HEAD_SHIFT = 1.2f
    const val MAX_EAR_DEG = 12f
    const val MAX_PUPIL = 1.2f
    const val MAX_TAIL_SEGMENT_DEG = 18f
    const val MAX_BODY_SCALE = 0.018f
    const val MAX_WHISKER_LAG = 1.5f

    fun headTiltDeg(
        breath: Float,
        saccadeX: Float,
        event: Float,
        archetype: PersonalityArchetype,
    ): Float {
        val pose = when (archetype) {
            PersonalityArchetype.ENERGETIC -> 0.5f
            PersonalityArchetype.CURIOUS -> 1.5f
            PersonalityArchetype.CALM -> -0.3f
            PersonalityArchetype.SLEEPY -> -0.8f
        }
        return (breath * 0.6f + saccadeX * 1.4f + event.coerceIn(0f, 1f) * 2.4f + pose)
            .coerceIn(-MAX_HEAD_TILT_DEG, MAX_HEAD_TILT_DEG)
    }

    fun headShiftX(saccadeX: Float): Float =
        (saccadeX * 0.6f).coerceIn(-MAX_HEAD_SHIFT, MAX_HEAD_SHIFT)

    fun headShiftY(breath: Float): Float =
        (-breath * 0.8f).coerceIn(-MAX_HEAD_SHIFT, MAX_HEAD_SHIFT)

    fun earAngleDeg(ear: Int, idle: Float, event: Float): Float {
        val side = if (ear == 0) -0.5f else 0.5f
        return (idle + event.coerceIn(0f, 1f) * 8f + side)
            .coerceIn(-MAX_EAR_DEG, MAX_EAR_DEG)
    }

    fun pupilOffsetX(saccadeX: Float): Float =
        (saccadeX * MAX_PUPIL).coerceIn(-MAX_PUPIL, MAX_PUPIL)

    fun pupilOffsetY(saccadeY: Float): Float =
        (saccadeY * MAX_PUPIL * 0.6f).coerceIn(-MAX_PUPIL, MAX_PUPIL)

    /** La pupila dilata al revelarse y se cierra un poco al parpadear. */
    fun pupilScale(blinkClosure: Float, reveal: Float): Float =
        (1.15f - 0.3f * blinkClosure.coerceIn(0f, 1f) - 0.15f * (1f - reveal.coerceIn(0f, 1f)))
            .coerceIn(0.8f, 1.15f)

    fun tailSegmentDeg(idle: Float, event: Float, segment: Int): Float {
        val index = segment.coerceIn(0, 3)
        val idlePart = idle * (0.6f + 0.1f * index)
        val eventPart = event.coerceIn(0f, 1f) * 10f * (1f - index * 0.15f)
        return (idlePart + eventPart)
            .coerceIn(-MAX_TAIL_SEGMENT_DEG, MAX_TAIL_SEGMENT_DEG)
    }

    fun bodyScaleX(breath: Float): Float =
        1f - MAX_BODY_SCALE * 0.45f * breath.coerceIn(-1f, 1f)

    fun bodyScaleY(breath: Float, event: Float): Float =
        1f + MAX_BODY_SCALE * breath.coerceIn(-1f, 1f) +
            MAX_BODY_SCALE * 0.6f * event.coerceIn(0f, 1f)

    /** Los bigotes llegan tarde al giro de la cabeza. */
    fun whiskerLag(headTiltDeg: Float): Float =
        (-headTiltDeg * 0.35f).coerceIn(-MAX_WHISKER_LAG, MAX_WHISKER_LAG)
}
