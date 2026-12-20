package mdv.chess.app.engine.hybrid

import kotlinx.coroutines.ExecutorCoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeoutOrNull
import mdv.chess.app.engine.MdvSearch
import mdv.chess.app.engine.SearchLimits
import mdv.chess.app.ui.chess.BotEngine
import mdv.chess.core.Position
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/**
 * Trabajador de un motor para el híbrido. Recibe un presupuesto ya repartido y
 * un predicado de cancelación cooperativa.
 */
interface HybridWorker {
    val source: EngineSource
    fun search(
        fen: String,
        limits: HybridLimits,
        budgetMs: Long,
        cancelled: () -> Boolean,
    ): List<HybridCandidate>
}

/** MDV Engine real: MultiPV acotado, score/mate y cancelación cooperativa. */
class MdvHybridWorker : HybridWorker {
    override val source = EngineSource.MDV

    override fun search(
        fen: String,
        limits: HybridLimits,
        budgetMs: Long,
        cancelled: () -> Boolean,
    ): List<HybridCandidate> {
        val best = LinkedHashMap<String, HybridCandidate>()
        MdvSearch.search(
            fen,
            emptyList(),
            SearchLimits(depth = limits.depth, timeMs = budgetMs, multiPv = limits.multiPv),
            { info ->
                info.lines.forEach { line ->
                    val uci = line.pv.firstOrNull() ?: return@forEach
                    val candidate = HybridCandidate(
                        uci = uci,
                        source = source,
                        wdl = EvaluationNormalizer.wdl(line.scoreCp, line.mateIn, source),
                        mateIn = line.mateIn,
                        depth = line.depth,
                        rawCp = line.scoreCp,
                    )
                    val key = uci.take(4)
                    val prev = best[key]
                    if (prev == null || candidate.wdl > prev.wdl ||
                        (candidate.wdl == prev.wdl && candidate.depth > prev.depth)
                    ) {
                        best[key] = candidate
                    }
                }
            },
            cancelled,
        )
        return best.values.toList()
    }
}

/** Rusha real: sin MultiPV ni score; aporta una jugada con confianza neutra. */
class RushaHybridWorker : HybridWorker {
    override val source = EngineSource.RUSHA

    override fun search(
        fen: String,
        limits: HybridLimits,
        budgetMs: Long,
        cancelled: () -> Boolean,
    ): List<HybridCandidate> {
        if (cancelled()) return emptyList()
        val position = runCatching { Position.INSTANCE.parse(fen) }.getOrNull() ?: return emptyList()
        val depth = limits.depth ?: 2
        val move = BotEngine.bestMove(position, depth, budgetMs) ?: return emptyList()
        if (cancelled()) return emptyList()
        return listOf(HybridCandidate(uci = move.uci, source = source, wdl = 0.5, depth = depth))
    }
}

/**
 * Fachada única hacia la UI: ejecuta ambos motores en paralelo, cada uno en su
 * hilo dedicado, comparte un único presupuesto y arbitra el resultado.
 * Nunca bloquea `Dispatchers.Main/Default/IO`.
 */
class HybridEngineCoordinator(
    private val mdvWorker: HybridWorker = MdvHybridWorker(),
    private val rushaWorker: HybridWorker = RushaHybridWorker(),
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val mdvDispatcher: ExecutorCoroutineDispatcher = newDedicatedDispatcher("mdv-hybrid")
    private val rushaDispatcher: ExecutorCoroutineDispatcher = newDedicatedDispatcher("rusha-hybrid")
    private val generation = AtomicLong(0)
    private val cancelRequested = AtomicBoolean(false)

    suspend fun search(fen: String, limits: HybridLimits = HybridLimits()): HybridSearchResult = coroutineScope {
        val token = generation.incrementAndGet()
        cancelRequested.set(false)
        val budget = SearchBudgetManager(limits.timeMs, clock = clock)
        val cancelled: () -> Boolean = { cancelRequested.get() || generation.get() != token }

        val mdv = async(mdvDispatcher) {
            runCatching { mdvWorker.search(fen, limits, budget.mdvBudgetMs(), cancelled) }.getOrNull()
        }
        val rusha = async(rushaDispatcher) {
            runCatching { rushaWorker.search(fen, limits, budget.rushaBudgetMs(), cancelled) }.getOrNull()
        }

        val hardDeadline = limits.timeMs + EcosystemDefaults.ENGINE_STOP_GRACE_MS
        val mdvResult = withTimeoutOrNull(hardDeadline) { mdv.await() }
        val rushaResult = withTimeoutOrNull((hardDeadline - budget.elapsedMs()).coerceAtLeast(1)) { rusha.await() }

        if (mdvResult == null || rushaResult == null) {
            // Pide parada cooperativa y abandona lo que exceda el deadline + gracia.
            cancelRequested.set(true)
            mdv.cancel()
            rusha.cancel()
        }
        val degraded = buildSet {
            if (mdvResult == null) add(EngineSource.MDV)
            if (rushaResult == null) add(EngineSource.RUSHA)
        }
        var mdvFinal = mdvResult.orEmpty()
        val rushaFinal = rushaResult.orEmpty()
        // Una sola extensión táctica acotada si hay desacuerdo relevante y queda presupuesto.
        if (mdvResult != null && shouldExtend(mdvFinal, rushaFinal) && budget.remainingMs() > 0) {
            val extensionBudget = minOf(budget.extensionMs(), budget.remainingMs())
            val extended = withTimeoutOrNull(extensionBudget + EcosystemDefaults.ENGINE_STOP_GRACE_MS) {
                async(mdvDispatcher) {
                    runCatching {
                        mdvWorker.search(fen, limits.copy(timeMs = extensionBudget), extensionBudget, cancelled)
                    }.getOrNull()
                }.await()
            }
            if (extended != null) mdvFinal = mdvFinal + extended
        }
        val merged = CandidateMerger.merge(mdvFinal, rushaFinal)
        val ranked = TacticalArbiter.rank(fen, merged)
        HybridSearchResult(
            best = ranked.firstOrNull(),
            candidates = ranked,
            degraded = degraded,
            elapsedMs = budget.elapsedMs(),
        )
    }

    /** Desacuerdo que justifica la única extensión: mate reportado por uno y no por el otro,
     *  o brecha de WDL cuando ambos motores aportan score. Rusha nunca aporta score. */
    private fun shouldExtend(mdv: List<HybridCandidate>, rusha: List<HybridCandidate>): Boolean {
        val mdvBest = mdv.maxByOrNull { it.wdl } ?: return false
        val rushaBest = rusha.maxByOrNull { it.wdl } ?: return false
        val mateDisagreement = (mdvBest.mateIn != null) != (rushaBest.mateIn != null)
        val bothScored = mdvBest.rawCp != null && rushaBest.rawCp != null
        return mateDisagreement ||
            (bothScored && kotlin.math.abs(mdvBest.wdl - rushaBest.wdl) >= EcosystemDefaults.ARBITER_EXTENSION_WDL_GAP)
    }

    /** Libera los hilos dedicados al cerrar la escena o la partida. */
    fun close() {
        mdvDispatcher.close()
        rushaDispatcher.close()
    }

    private fun newDedicatedDispatcher(name: String): ExecutorCoroutineDispatcher =
        Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, name).apply { isDaemon = true }
        }.asCoroutineDispatcher()
}
