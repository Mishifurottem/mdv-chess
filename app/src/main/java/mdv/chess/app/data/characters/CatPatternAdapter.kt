package mdv.chess.app.data.characters

import mdv.chess.app.data.learning.ConfidenceLevel
import mdv.chess.app.data.learning.PlayerPatterns

/**
 * Ajuste de juego de un gato a partir del retrato del jugador.
 * Todos los campos están acotados; el `tacticalFloor` del gato siempre gana
 * en [CatProfile.playStyle].
 */
data class CatAdjustment(
    val depthBias: Int,
    val tacticalWeight: Int,
    val positionalWeight: Int,
) {
    init {
        require(depthBias in -1..1) { "depthBias fuera de rango: $depthBias" }
        require(tacticalWeight in 0..100) { "tacticalWeight fuera de rango" }
        require(positionalWeight in 0..100) { "positionalWeight fuera de rango" }
    }
}

/**
 * Adapta un gato a los patrones del jugador **sin escribir nada**: recibe la
 * instantánea inmutable [PlayerPatterns] y el perfil del gato, y devuelve
 * parámetros. La capa de personajes sigue leyendo CORE solo a través de
 * `CoreReadOnlyPort`.
 */
object CatPatternAdapter {

    fun adjust(cat: CatProfile, patterns: PlayerPatterns): CatAdjustment {
        var depth = 0
        var tactical = cat.tacticalFloor
        var positional = cat.knobs.patience

        // Apertura dominante y confirmada: el gato prepara más lo posicional.
        val opening = patterns.strongestOpening()
        if (opening != null && opening.confidence == ConfidenceLevel.CONFIRMED) {
            positional = (positional + 10).coerceAtMost(100)
            depth = 1
        }

        // Error recurrente ya no desconocido: sube el peso táctico.
        val error = patterns.worstError()
        if (error != null && error.confidence != ConfidenceLevel.UNKNOWN) {
            tactical = (tactical + 10).coerceAtMost(100)
        }

        // Mala respuesta a amenazas con muestra suficiente: insiste en tácticas.
        val threats = patterns.threatResponse
        if (threats.opportunities >= MIN_THREAT_SAMPLES && threats.ratePercent < 50) {
            tactical = (tactical + 5).coerceAtMost(100)
        }

        return CatAdjustment(
            depthBias = depth,
            tacticalWeight = tactical,
            positionalWeight = positional,
        )
    }

    const val MIN_THREAT_SAMPLES = 5
}
