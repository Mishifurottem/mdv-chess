package mdv.chess.app.ui.cats.logic

import mdv.chess.app.data.characters.CatProfile
import mdv.chess.app.data.learning.ConfidenceLevel
import mdv.chess.app.data.learning.PatternAnalyzer
import mdv.chess.app.data.learning.PlayerPatterns

/**
 * Lectura visual de un gato según el retrato del jugador.
 *
 * Es un dato derivado y acotado: [affinity] y [teaserRelief] siempre están en
 * 0..1. La camada nunca escribe en el perfil ni en la base de datos.
 */
data class CamadaSpotlight(
    val catId: String,
    val affinity: Float,
    val teaserRelief: Float,
    val reason: String,
) {
    init {
        require(affinity in 0f..1f) { "affinity fuera de 0..1: $affinity" }
        require(teaserRelief in 0f..1f) { "teaserRelief fuera de 0..1: $teaserRelief" }
        require(reason.isNotBlank()) { "reason no puede estar vacío" }
    }
}

/**
 * Puente entre [PlayerPatterns] y la presentación de la camada.
 *
 * Usa la confianza de [PatternAnalyzer] a través de los niveles ya calculados
 * en los patrones. Sin muestras el resultado es neutro (0,5), nunca “malo”:
 * `ThreatResponse.ratePercent` devuelve 0 sin oportunidades y eso no debe
 * penalizar a nadie.
 */
object CamadaPatternLink {

    const val NEUTRAL_AFFINITY = 0.5f

    /** Cuánto del blur del teaser puede aliviar un gato afín (máximo 40 %). */
    const val MAX_TEASER_RELIEF = 0.4f

    fun spotlight(patterns: PlayerPatterns, cat: CatProfile): CamadaSpotlight {
        val evidence = mutableListOf<Evidence>()

        val opening = patterns.strongestOpening()
        if (opening != null) {
            val weight = weightOf(opening.confidence)
            if (weight > 0f) {
                evidence += Evidence(
                    value = cat.knobs.patience / 100f,
                    weight = weight,
                    reason = "aprende tu apertura",
                )
            }
        }

        val error = patterns.worstError()
        if (error != null) {
            val weight = weightOf(error.confidence)
            if (weight > 0f) {
                val tactical = (cat.tacticalFloor * 0.6f + cat.effectivePrecision * 0.4f) / 100f
                evidence += Evidence(tactical, weight, "refuerza tu táctica")
            }
        }

        val threats = patterns.threatResponse
        if (threats.opportunities > 0) {
            val weight = weightOf(PatternAnalyzer.confidence(threats.opportunities))
            if (weight > 0f) {
                // Sin oportunidades el promedio es neutro; con muestras, la
                // debilidad real modula cuánto importa la empatía del gato.
                val rate = if (threats.opportunities == 0) 0.5f else {
                    threats.answered.toFloat() / threats.opportunities
                }
                val weakness = (1f - rate).coerceIn(0f, 1f)
                val care = 0.5f + 0.5f * (cat.knobs.empathy / 100f)
                evidence += Evidence(
                    value = (care * (0.5f + 0.5f * weakness)).coerceIn(0f, 1f),
                    weight = weight,
                    reason = "te cubre las amenazas",
                )
            }
        }

        if (evidence.isEmpty()) {
            return CamadaSpotlight(cat.id, NEUTRAL_AFFINITY, 0f, "te observa en silencio")
        }

        var weighted = 0f
        var total = 0f
        evidence.forEach {
            weighted += it.value * it.weight
            total += it.weight
        }
        val affinity = if (total <= 0f) NEUTRAL_AFFINITY else (weighted / total).coerceIn(0f, 1f)
        val strongest = evidence.maxByOrNull { it.weight * 0.75f + it.value * 0.25f }
        return CamadaSpotlight(
            catId = cat.id,
            affinity = affinity,
            teaserRelief = (affinity * MAX_TEASER_RELIEF).coerceIn(0f, 1f),
            reason = strongest?.reason ?: "te observa en silencio",
        )
    }

    /** Orden estable: más afín primero, luego por id. */
    fun rank(patterns: PlayerPatterns, cats: List<CatProfile>): List<CamadaSpotlight> =
        cats.map { spotlight(patterns, it) }
            .sortedWith(compareByDescending<CamadaSpotlight> { it.affinity }.thenBy { it.catId })

    private data class Evidence(val value: Float, val weight: Float, val reason: String)

    private fun weightOf(level: ConfidenceLevel): Float = when (level) {
        ConfidenceLevel.UNKNOWN -> 0f
        ConfidenceLevel.PROVISIONAL -> 0.5f
        ConfidenceLevel.CONFIRMED -> 1f
    }
}
