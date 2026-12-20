package mdv.chess.app.engine.hybrid

import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position
import kotlin.math.pow

enum class EngineSource { MDV, RUSHA }

/** Límites de una búsqueda híbrida. */
data class HybridLimits(
    val timeMs: Long = 1500L,
    val depth: Int? = null,
    val multiPv: Int = EcosystemDefaults.ARBITER_TOP_K_PER_ENGINE,
)

/**
 * Candidato ya normalizado. `wdl` = probabilidad de victoria (0..1) para el
 * bando que mueve; `mateIn` > 0 = mate a favor, < 0 = mate en contra.
 */
data class HybridCandidate(
    val uci: String,
    val source: EngineSource,
    val wdl: Double,
    val mateIn: Int? = null,
    val depth: Int = 0,
    val rawCp: Int? = null,
)

data class HybridSearchResult(
    val best: HybridCandidate?,
    val candidates: List<HybridCandidate>,
    val degraded: Set<EngineSource>,
    val elapsedMs: Long,
)

/**
 * Normaliza evaluaciones a probabilidad de victoria (WDL) por motor.
 * Contrato: `scoreCp`/`mateIn` llegan en perspectiva del bando que mueve
 * (convención UCI) y aquí nunca se mezclan blancas con turno.
 */
object EvaluationNormalizer {

    /** Escala logística tipo Elo: 400 cp ≈ 64 % de victoria. */
    private const val CP_SCALE = 400.0

    /** Parámetros `DEFAULT_TUNABLE` por motor hasta recalibrar con benchmarks. */
    private val engineScale = mapOf(
        EngineSource.MDV to CP_SCALE,
        EngineSource.RUSHA to CP_SCALE,
    )

    fun cpToWdl(cp: Int, source: EngineSource = EngineSource.MDV): Double {
        val scale = engineScale[source] ?: CP_SCALE
        return 1.0 / (1.0 + 10.0.pow(-cp / scale))
    }

    /** El dominio de mate siempre domina sobre el continuo. */
    fun mateToWdl(mateIn: Int): Double = if (mateIn > 0) 1.0 else 0.0

    fun wdl(scoreCp: Int?, mateIn: Int?, source: EngineSource): Double = when {
        mateIn != null -> mateToWdl(mateIn)
        scoreCp != null -> cpToWdl(scoreCp, source)
        else -> 0.5
    }
}

/** Deduplica y acota candidatos de ambos motores. */
object CandidateMerger {
    fun merge(
        mdv: List<HybridCandidate>,
        rusha: List<HybridCandidate>,
        maxPerEngine: Int = EcosystemDefaults.ARBITER_TOP_K_PER_ENGINE,
        maxTotal: Int = EcosystemDefaults.ARBITER_MAX_CANDIDATES,
    ): List<HybridCandidate> {
        val perEngine = mdv.sortedByDescending { it.wdl }.take(maxPerEngine) +
            rusha.sortedByDescending { it.wdl }.take(maxPerEngine)
        return perEngine
            .sortedWith(compareByDescending<HybridCandidate> { it.wdl }.thenByDescending { it.depth })
            .distinctBy { it.uci.take(4) }
            .take(maxTotal)
    }
}

/** Presupuesto global único: se reparte, nunca se duplica. */
class SearchBudgetManager(
    val totalMs: Long,
    private val mdvShare: Double = EcosystemDefaults.MDV_BUDGET_SHARE,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val start = clock()

    val deadline: Long get() = start + totalMs

    fun elapsedMs(): Long = (clock() - start).coerceAtLeast(0)

    fun remainingMs(): Long = (deadline - clock()).coerceAtLeast(0)

    fun mdvBudgetMs(): Long = (totalMs * mdvShare).toLong().coerceAtLeast(1)

    fun rushaBudgetMs(): Long = (totalMs - mdvBudgetMs()).coerceAtLeast(1)

    /** Extensión táctica acotada (una sola vez). */
    fun extensionMs(): Long = (totalMs * EcosystemDefaults.ARBITER_MAX_EXTENSION_RATIO).toLong()
}

/**
 * Árbitro táctico determinista (sin ciclos).
 * Prioridad: legalidad → no permitir mate en 1 en contra → mate a favor →
 * WDL → profundidad.
 */
object TacticalArbiter {

    private data class Ranked(val candidate: HybridCandidate, val allowsMateInOne: Boolean, val legal: Boolean)

    fun legalCandidates(fen: String, candidates: List<HybridCandidate>): List<HybridCandidate> {
        val position = runCatching { Position.INSTANCE.parse(fen) }.getOrNull() ?: return emptyList()
        val legal = MoveGeneratorKt.legalMoves(position).map { it.uci.take(4) }.toSet()
        return candidates.filter { it.uci.take(4) in legal }
    }

    fun rank(fen: String, candidates: List<HybridCandidate>): List<HybridCandidate> {
        val position = runCatching { Position.INSTANCE.parse(fen) }.getOrNull() ?: return emptyList()
        val legal = legalCandidates(fen, candidates)
        val ranked = legal.map { c ->
            Ranked(
                candidate = c,
                allowsMateInOne = allowsMateInOne(position, c.uci),
                legal = true,
            )
        }
        return ranked.sortedWith(
            compareBy<Ranked> { it.allowsMateInOne }
                .thenByDescending { it.candidate.mateIn != null && it.candidate.mateIn!! > 0 }
                .thenByDescending { it.candidate.wdl }
                .thenByDescending { it.candidate.depth },
        ).map { it.candidate }
    }

    fun choose(fen: String, candidates: List<HybridCandidate>): HybridCandidate? =
        rank(fen, candidates).firstOrNull()

    /** Validación táctica ligera y acotada: ¿la jugada permite mate en 1? */
    private fun allowsMateInOne(position: Position, uci: String): Boolean {
        val move = MoveGeneratorKt.legalMoves(position).firstOrNull { it.uci.take(4) == uci.take(4) } ?: return true
        val after = MoveGeneratorKt.makeMove(position, move)
        return MoveGeneratorKt.legalMoves(after).any {
            MoveGeneratorKt.isCheckmate(MoveGeneratorKt.makeMove(after, it))
        }
    }
}
