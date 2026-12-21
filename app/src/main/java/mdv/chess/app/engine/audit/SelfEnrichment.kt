package mdv.chess.app.engine.audit

import mdv.chess.app.engine.MdvSearch
import mdv.chess.app.engine.SearchInfo
import mdv.chess.app.engine.SearchLimits

/** Resultado de una configuración sobre el corpus difícil. */
data class TuningOutcome(
    val config: String,
    val solved: Int,
    val total: Int,
    val nodes: Long,
) {
    /** La retroalimentación pedida: ¿funcionó para todas las posiciones? */
    val worked: Boolean get() = total > 0 && solved == total
    val successPercent: Int get() = if (total == 0) 0 else solved * 100 / total
}

/**
 * Reaprendizaje medido de MDV: se enfrenta a posiciones que fallan los motores
 * fuertes, se registra `¿funcionó?` por configuración y se elige la mejor.
 *
 * No entrena pesos (MDV es alfa-beta con reglas escritas a mano): lo que
 * reaprende son sus parámetros (`SearchTuning`), con evidencia reproducible.
 */
object SelfEnrichment {

    fun evaluate(
        positions: List<HardPosition>,
        configs: List<Pair<String, MdvSearch.SearchTuning>>,
        depth: Int = 5,
        run: (String, MdvSearch.SearchTuning) -> SearchInfo = { fen, tuning ->
            MdvSearch.search(fen, emptyList(), SearchLimits(depth = depth), {}, { false }, tuning = tuning)
        },
    ): List<TuningOutcome> = configs.map { (name, tuning) ->
        var solved = 0
        var nodes = 0L
        positions.forEach { position ->
            val result = run(position.fen, tuning)
            nodes += result.nodes
            if (result.bestMove?.take(4) == position.bestMove.take(4)) solved++
        }
        TuningOutcome(config = name, solved = solved, total = positions.size, nodes = nodes)
    }

    /** Mejor éxito y, a igualdad, menos nodos. Null si no hay datos. */
    fun recommend(outcomes: List<TuningOutcome>): TuningOutcome? =
        outcomes.filter { it.total > 0 }.maxWithOrNull(compareBy({ it.solved }, { -it.nodes }))
}
