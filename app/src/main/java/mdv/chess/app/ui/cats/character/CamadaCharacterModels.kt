package mdv.chess.app.ui.cats.character

/**
 * Modelos compartidos de la capa de personaje.
 *
 * Son tipos puros (sin Android ni Compose): el motor de comportamientos, los
 * drivers y el rig se comunican con ellos.
 */

/** Cuatro arquetipos paramétricos; los 11 gatos reutilizan estos perfiles. */
enum class PersonalityArchetype {
    ENERGETIC,
    CURIOUS,
    CALM,
    SLEEPY,
}

/**
 * Eventos de comportamiento.
 *
 * v1 solo incluye los que el rig real puede representar. Bostezo, lamido,
 * estiramiento y amasado necesitan boca y patas: quedan para P1.
 */
enum class BehaviorKind {
    EAR_TWITCH,
    HEAD_TILT,
    SLOW_BLINK,
    TAIL_FLICK,
    ;

    val isV1: Boolean get() = this in V1

    companion object {
        val V1: List<BehaviorKind> = listOf(EAR_TWITCH, HEAD_TILT, SLOW_BLINK, TAIL_FLICK)
    }
}

/** Partes del rig. Cada evento declara las que toca. */
enum class RigPart {
    BODY,
    HEAD,
    EAR_LEFT,
    EAR_RIGHT,
    EYE_LEFT,
    EYE_RIGHT,
    WHISKERS,
    TAIL,
}

/** Prioridad de composición: de mayor a menor. */
enum class BehaviorLayer {
    IDLE,
    MICRO_EVENT,
    REACTION,
    REVEAL,
}

/** Estados del ojo que el retrato debe poder dibujar. */
enum class CatEyeState { OPEN, HALF, CLOSED }
