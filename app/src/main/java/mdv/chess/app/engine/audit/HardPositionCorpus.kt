package mdv.chess.app.engine.audit

/**
 * Posición difícil: donde un motor fuerte se equivoca o donde MDV discrepa de
 * él. Es la unidad del "zoológico de errores" que alimenta el reaprendizaje.
 *
 * Formato de texto TSV: `fen<TAB>bestMove<TAB>origen`.
 */
data class HardPosition(val fen: String, val bestMove: String, val origin: String)

/**
 * Corpus persistible de posiciones difíciles. Se auto-enriquece con cada
 * corrida del banco (nunca se duplica) y está acotado para no crecer sin fin.
 */
object HardPositionCorpus {

    const val MAX_POSITIONS = 500

    fun parse(tsv: String): List<HardPosition> = tsv.lineSequence()
        .map { it.trimEnd('\r') }
        .filter { it.isNotBlank() && !it.startsWith("#") }
        .mapNotNull { line ->
            val parts = line.split('\t')
            if (parts.size < 2) return@mapNotNull null
            val fen = parts[0].trim()
            val best = parts[1].trim().take(4)
            if (fen.isBlank() || best.length < 4) return@mapNotNull null
            HardPosition(fen, best, parts.getOrElse(2) { "desconocido" }.trim())
        }
        .toList()

    fun serialize(positions: List<HardPosition>): String = buildString {
        appendLine("# fen<TAB>bestmove<TAB>origen")
        positions.forEach { appendLine("${it.fen}\t${it.bestMove}\t${it.origin}") }
    }

    /** Une lo conocido con lo descubierto: sin duplicados y con tope. */
    fun merge(existing: List<HardPosition>, discovered: List<HardPosition>): List<HardPosition> =
        (existing + discovered)
            .filter { it.fen.isNotBlank() && it.bestMove.length >= 4 }
            .distinctBy { it.fen + "|" + it.bestMove.take(4) }
            .take(MAX_POSITIONS)
}
