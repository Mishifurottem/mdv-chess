package mdv.chess.app.engine

/**
 * Utilidades puras del protocolo UCI: sin procesos ni Android, fáciles de probar.
 */
object UciProtocol {

    /** Convierte una línea `info ...` en [SearchInfo]; null si no es relevante. */
    fun parseInfo(line: String): SearchInfo? {
        if (!line.startsWith("info ")) return null
        val tokens = line.split(' ')
        var depth = 0
        var seldepth = 0
        var nodes = 0L
        var nps = 0L
        var timeMs = 0L
        var multipv = 1
        var scoreCp: Int? = null
        var mateIn: Int? = null
        val pv = ArrayList<String>()
        var i = 1
        while (i < tokens.size) {
            when (tokens[i]) {
                "depth" -> depth = tokens.getOrNull(i + 1)?.toIntOrNull() ?: depth
                "seldepth" -> seldepth = tokens.getOrNull(i + 1)?.toIntOrNull() ?: seldepth
                "nodes" -> nodes = tokens.getOrNull(i + 1)?.toLongOrNull() ?: nodes
                "nps" -> nps = tokens.getOrNull(i + 1)?.toLongOrNull() ?: nps
                "time" -> timeMs = tokens.getOrNull(i + 1)?.toLongOrNull() ?: timeMs
                "multipv" -> multipv = tokens.getOrNull(i + 1)?.toIntOrNull() ?: multipv
                "score" -> {
                    when (tokens.getOrNull(i + 1)) {
                        "cp" -> scoreCp = tokens.getOrNull(i + 2)?.toIntOrNull()
                        "mate" -> mateIn = tokens.getOrNull(i + 2)?.toIntOrNull()
                        else -> Unit
                    }
                    i += 2
                }
                "pv" -> {
                    for (j in i + 1 until tokens.size) pv += tokens[j]
                    i = tokens.size
                }
            }
            i++
        }
        if (scoreCp == null && mateIn == null && pv.isEmpty()) return null
        return SearchInfo(
            depth = depth,
            seldepth = seldepth,
            nodes = nodes,
            nps = nps,
            timeMs = timeMs,
            lines = listOf(
                EngineLine(
                    multipv = multipv,
                    scoreCp = scoreCp,
                    mateIn = mateIn,
                    depth = depth,
                    pv = pv,
                ),
            ),
        )
    }

    fun parseBestMove(line: String): String? {
        if (!line.startsWith("bestmove ")) return null
        return line.split(' ').getOrNull(1)?.takeIf { it != "(none)" }
    }

    /** Comando `go` a partir de límites. */
    fun formatGo(limits: SearchLimits): String {
        val parts = mutableListOf("go")
        limits.depth?.let { parts += listOf("depth", it.toString()) }
        limits.nodes?.let { parts += listOf("nodes", it.toString()) }
        limits.timeMs?.let { parts += listOf("movetime", it.toString()) }
        if (limits.depth == null && limits.nodes == null && limits.timeMs == null) parts += listOf("infinite")
        return parts.joinToString(" ")
    }
}
