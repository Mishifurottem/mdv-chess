package mdv.chess.app.ui.cats.character

import mdv.chess.app.data.characters.CatRoster

/**
 * Perfil de personalidad de un gato.
 *
 * Es un dato acotado: pesos de comportamiento (0,2..2,0) y multiplicadores de
 * tempo. No hay lógica por gato; los 11 ids se asignan a 4 arquetipos.
 */
data class CatPersonality(
    val archetype: PersonalityArchetype,
    val weights: Map<BehaviorKind, Float>,
    val breathScale: Float,
    val tailSpeed: Float,
    val blinkScale: Float,
    val energy: Float,
) {
    init {
        require(weights.keys == BehaviorKind.V1.toSet()) { "Faltan pesos de comportamiento v1" }
        weights.values.forEach { require(it in 0.2f..2.0f) { "Peso fuera de 0,2..2,0: $it" } }
        require(breathScale in 0.8f..1.3f) { "breathScale fuera de rango: $breathScale" }
        require(tailSpeed in 0.7f..1.4f) { "tailSpeed fuera de rango: $tailSpeed" }
        require(blinkScale in 0.8f..1.3f) { "blinkScale fuera de rango: $blinkScale" }
        require(energy in 0f..1f) { "energy fuera de rango: $energy" }
    }

    fun weight(kind: BehaviorKind): Float = weights[kind] ?: 0f
}

/**
 * Los 4 perfiles y la asignación de los 11 gatos.
 *
 * La asignación es provisional y se puede ajustar sin tocar la lógica: solo
 * cambia el mapa.
 */
object CatPersonalities {

    val ByArchetype: Map<PersonalityArchetype, CatPersonality> = mapOf(
        PersonalityArchetype.ENERGETIC to CatPersonality(
            archetype = PersonalityArchetype.ENERGETIC,
            weights = mapOf(
                BehaviorKind.EAR_TWITCH to 1.6f,
                BehaviorKind.HEAD_TILT to 0.8f,
                BehaviorKind.SLOW_BLINK to 0.6f,
                BehaviorKind.TAIL_FLICK to 1.8f,
            ),
            breathScale = 1.15f,
            tailSpeed = 1.4f,
            blinkScale = 1.2f,
            energy = 0.9f,
        ),
        PersonalityArchetype.CURIOUS to CatPersonality(
            archetype = PersonalityArchetype.CURIOUS,
            weights = mapOf(
                BehaviorKind.EAR_TWITCH to 1.2f,
                BehaviorKind.HEAD_TILT to 1.8f,
                BehaviorKind.SLOW_BLINK to 1.0f,
                BehaviorKind.TAIL_FLICK to 0.7f,
            ),
            breathScale = 1.0f,
            tailSpeed = 1.05f,
            blinkScale = 1.0f,
            energy = 0.7f,
        ),
        PersonalityArchetype.CALM to CatPersonality(
            archetype = PersonalityArchetype.CALM,
            weights = mapOf(
                BehaviorKind.EAR_TWITCH to 0.7f,
                BehaviorKind.HEAD_TILT to 0.9f,
                BehaviorKind.SLOW_BLINK to 1.6f,
                BehaviorKind.TAIL_FLICK to 0.8f,
            ),
            breathScale = 0.85f,
            tailSpeed = 0.8f,
            blinkScale = 0.85f,
            energy = 0.4f,
        ),
        PersonalityArchetype.SLEEPY to CatPersonality(
            archetype = PersonalityArchetype.SLEEPY,
            weights = mapOf(
                BehaviorKind.EAR_TWITCH to 0.5f,
                BehaviorKind.HEAD_TILT to 0.7f,
                BehaviorKind.SLOW_BLINK to 1.8f,
                BehaviorKind.TAIL_FLICK to 0.4f,
            ),
            breathScale = 0.8f,
            tailSpeed = 0.7f,
            blinkScale = 0.8f,
            energy = 0.2f,
        ),
    )

    /** 11 gatos → 4 arquetipos (provisional, ajustable como dato). */
    val Assignment: Map<String, PersonalityArchetype> = mapOf(
        "rulo" to PersonalityArchetype.ENERGETIC,
        "turbo" to PersonalityArchetype.ENERGETIC,
        "mopa" to PersonalityArchetype.ENERGETIC,
        "chismoso" to PersonalityArchetype.CURIOUS,
        "cheto" to PersonalityArchetype.CURIOUS,
        "sardina" to PersonalityArchetype.CURIOUS,
        "rubico" to PersonalityArchetype.CURIOUS,
        "noctis" to PersonalityArchetype.CALM,
        "tostada" to PersonalityArchetype.CALM,
        "copito" to PersonalityArchetype.CALM,
        "tamal" to PersonalityArchetype.SLEEPY,
    )

    init {
        val rosterIds = CatRoster.all.map { it.id }.toSet()
        require(Assignment.keys == rosterIds) {
            "La asignación debe cubrir el roster exacto; sobran ${Assignment.keys - rosterIds}, faltan ${rosterIds - Assignment.keys}"
        }
    }

    fun archetypeOf(catId: String): PersonalityArchetype =
        Assignment[catId] ?: error("Gato sin arquetipo: $catId")

    fun of(catId: String): CatPersonality = ByArchetype.getValue(archetypeOf(catId))
}
