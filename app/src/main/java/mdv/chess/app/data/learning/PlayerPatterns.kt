package mdv.chess.app.data.learning

/** Apertura que el jugador repite, con su nivel de confianza. */
data class OpeningFrequency(
    val line: String,
    val games: Int,
    val confidence: ConfidenceLevel,
)

/** Motivo táctico que se repite en los errores del jugador. */
data class ErrorMotif(
    val motif: String,
    val count: Int,
    val confidence: ConfidenceLevel,
)

/** Respuesta del jugador ante amenazas del rival. */
data class ThreatResponse(val opportunities: Int, val answered: Int) {
    val ratePercent: Int
        get() = if (opportunities == 0) 0 else answered * 100 / opportunities
}

/**
 * Retrato de patrones del jugador, calculado en el dispositivo y pensado para
 * ser consumido en **solo lectura** por la capa de personajes.
 */
data class PlayerPatterns(
    val frequentOpenings: List<OpeningFrequency> = emptyList(),
    val recurringErrors: List<ErrorMotif> = emptyList(),
    val threatResponse: ThreatResponse = ThreatResponse(0, 0),
) {
    fun strongestOpening(): OpeningFrequency? = frequentOpenings.maxByOrNull { it.games }

    fun worstError(): ErrorMotif? = recurringErrors.maxByOrNull { it.count }
}

/**
 * Detecta patrones a partir de muestras explícitas: secuencias de jugadas por
 * partida, motivos de error y respuestas a amenazas. No lee ni escribe BD; la
 * integración con Room se hace a través de `CoreReadOnlyPort`.
 */
object PlayerPatternAnalyzer {

    /** Apertura = primeros [maxPlies] de cada partida; solo las repetidas. */
    fun openings(
        games: List<List<String>>,
        maxPlies: Int = 8,
        minGames: Int = 2,
    ): List<OpeningFrequency> = games
        .map { it.take(maxPlies).joinToString(" ") }
        .filter { it.isNotBlank() }
        .groupingBy { it }
        .eachCount()
        .map { (line, count) ->
            OpeningFrequency(line, count, PatternAnalyzer.confidence(count))
        }
        .filter { it.games >= minGames }
        .sortedWith(compareByDescending<OpeningFrequency> { it.games }.thenBy { it.line })

    fun errors(motifs: List<String>): List<ErrorMotif> = motifs
        .filter { it.isNotBlank() }
        .groupingBy { it }
        .eachCount()
        .map { (motif, count) -> ErrorMotif(motif, count, PatternAnalyzer.confidence(count)) }
        .sortedWith(compareByDescending<ErrorMotif> { it.count }.thenBy { it.motif })

    fun threatResponse(answered: List<Boolean>): ThreatResponse =
        ThreatResponse(opportunities = answered.size, answered = answered.count { it })

    fun analyze(
        gameMoves: List<List<String>>,
        errorMotifs: List<String>,
        threatSamples: List<Boolean>,
    ): PlayerPatterns = PlayerPatterns(
        frequentOpenings = openings(gameMoves),
        recurringErrors = errors(errorMotifs),
        threatResponse = threatResponse(threatSamples),
    )
}
