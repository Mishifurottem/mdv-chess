package mdv.chess.app.engine.hybrid

import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class HybridEngineTest {

    // ── EvaluationNormalizer ────────────────────────────────────────────────

    @Test
    fun `normalizacion WDL basica`() {
        assertEquals(0.5, EvaluationNormalizer.cpToWdl(0), 1e-9)
        assertTrue(EvaluationNormalizer.cpToWdl(400) > 0.6)
        assertTrue(EvaluationNormalizer.cpToWdl(-400) < 0.4)
        assertEquals(1.0, EvaluationNormalizer.mateToWdl(2), 0.0)
        assertEquals(0.0, EvaluationNormalizer.mateToWdl(-2), 0.0)
        assertEquals(0.5, EvaluationNormalizer.wdl(null, null, EngineSource.MDV), 0.0)
    }

    @Test
    fun `el mate domina sobre el score continuo`() {
        val mate = HybridCandidate("e2e4", EngineSource.MDV, EvaluationNormalizer.wdl(0, 3, EngineSource.MDV), mateIn = 3)
        val cp = HybridCandidate("d2d4", EngineSource.MDV, EvaluationNormalizer.wdl(900, null, EngineSource.MDV), rawCp = 900)
        assertEquals(mate, TacticalArbiter.rank("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1", listOf(cp, mate)).first())
    }

    // ── CandidateMerger ─────────────────────────────────────────────────────

    @Test
    fun `mezcla acota por motor y deduplica`() {
        val mdv = (1..5).map { HybridCandidate("a1a${it}1", EngineSource.MDV, 0.5 + it / 100.0, depth = it) }
        val rusha = listOf(
            HybridCandidate("a1a11", EngineSource.RUSHA, 0.9),
            HybridCandidate("h2h4", EngineSource.RUSHA, 0.4),
        )
        val merged = CandidateMerger.merge(mdv, rusha)
        assertTrue(merged.size <= EcosystemDefaults.ARBITER_MAX_CANDIDATES)
        assertEquals(merged.size, merged.distinctBy { it.uci.take(4) }.size)
        assertEquals(1, merged.count { it.uci.take(4) == "a1a1" })
        assertTrue(merged.count { it.source == EngineSource.MDV } <= EcosystemDefaults.ARBITER_TOP_K_PER_ENGINE)
    }

    // ── SearchBudgetManager ────────────────────────────────────────────────

    @Test
    fun `el presupuesto se reparte y no se duplica`() {
        val budget = SearchBudgetManager(1000)
        assertEquals(1000, budget.mdvBudgetMs() + budget.rushaBudgetMs())
        assertEquals(600, budget.mdvBudgetMs())
        assertEquals(400, budget.rushaBudgetMs())
        assertEquals(350, budget.extensionMs())
    }

    @Test
    fun `el deadline avanza con el reloj`() {
        var now = 0L
        val budget = SearchBudgetManager(500, clock = { now })
        assertEquals(500, budget.remainingMs())
        now = 300
        assertEquals(200, budget.remainingMs())
        now = 900
        assertEquals(0, budget.remainingMs())
    }

    // ── TacticalArbiter ────────────────────────────────────────────────────

    @Test
    fun `descarta candidatos ilegales`() {
        val fen = Position_START
        val legal = HybridCandidate("e2e4", EngineSource.MDV, 0.6)
        val illegal = HybridCandidate("e2e5", EngineSource.MDV, 0.99)
        val ranked = TacticalArbiter.rank(fen, listOf(illegal, legal))
        assertEquals(listOf(legal), ranked)
    }

    @Test
    fun `evita permitir mate en uno`() {
        // Verificado con python-chess: tras Kh1 hay mate en 1; tras f3 no.
        val fen = "3qk3/8/8/8/8/8/5PPP/6K1 w - - 0 1"
        val losing = HybridCandidate("g1h1", EngineSource.MDV, 0.95)
        val safe = HybridCandidate("f2f3", EngineSource.MDV, 0.40)
        val ranked = TacticalArbiter.rank(fen, listOf(losing, safe))
        assertTrue(ranked.indexOfFirst { it.uci == "f2f3" } < ranked.indexOfFirst { it.uci == "g1h1" })
    }

    // ── HybridEngineCoordinator ────────────────────────────────────────────

    private class FakeWorker(
        override val source: EngineSource,
        private val loopUntilCancelled: Boolean = false,
        private val throwError: Boolean = false,
        private val candidate: String = if (source == EngineSource.MDV) "e2e4" else "d2d4",
        private val startLatch: CountDownLatch? = null,
        private val otherLatch: CountDownLatch? = null,
    ) : HybridWorker {
        val calls = AtomicInteger(0)
        override fun search(
            fen: String,
            limits: HybridLimits,
            budgetMs: Long,
            cancelled: () -> Boolean,
        ): List<HybridCandidate> {
            calls.incrementAndGet()
            startLatch?.countDown()
            otherLatch?.await(2, TimeUnit.SECONDS)
            if (throwError) throw IllegalStateException("motor caído")
            if (loopUntilCancelled) {
                while (!cancelled()) Thread.sleep(5)
                return emptyList()
            }
            return listOf(HybridCandidate(candidate, source, 0.7, depth = 2))
        }
    }

    @Test
    fun `ejecuta ambos motores en paralelo`() = runBlocking {
        val mdvStarted = CountDownLatch(1)
        val rushaStarted = CountDownLatch(1)
        val coordinator = HybridEngineCoordinator(
            mdvWorker = FakeWorker(EngineSource.MDV, startLatch = mdvStarted, otherLatch = rushaStarted),
            rushaWorker = FakeWorker(EngineSource.RUSHA, startLatch = rushaStarted, otherLatch = mdvStarted),
        )
        try {
            val result = coordinator.search(Position_START, HybridLimits(timeMs = 2000))
            assertEquals(emptySet<EngineSource>(), result.degraded)
            assertNotNull(result.best)
        } finally {
            coordinator.close()
        }
    }

    @Test
    fun `degrada limpiamente si un motor falla`() = runBlocking {
        val coordinator = HybridEngineCoordinator(
            mdvWorker = FakeWorker(EngineSource.MDV),
            rushaWorker = FakeWorker(EngineSource.RUSHA, throwError = true),
        )
        try {
            val result = coordinator.search(Position_START, HybridLimits(timeMs = 1000))
            assertTrue(EngineSource.RUSHA in result.degraded)
            assertTrue(EngineSource.MDV !in result.degraded)
            assertEquals("e2e4", result.best?.uci)
        } finally {
            coordinator.close()
        }
    }

    @Test
    fun `cancela por deadline y marca degradado`() = runBlocking {
        val coordinator = HybridEngineCoordinator(
            mdvWorker = FakeWorker(EngineSource.MDV, loopUntilCancelled = true),
            rushaWorker = FakeWorker(EngineSource.RUSHA, loopUntilCancelled = true),
        )
        try {
            val start = System.currentTimeMillis()
            val result = coordinator.search(Position_START, HybridLimits(timeMs = 100))
            val elapsed = System.currentTimeMillis() - start
            assertEquals(setOf(EngineSource.MDV, EngineSource.RUSHA), result.degraded)
            assertNull(result.best)
            // El límite solo detecta cuelgues: con deadline 100 ms + gracia 250 ms
            // el margen de 5 s absorbe la carga de la máquina (JIT/GC) sin ser laxo.
            assertTrue("tardó ${elapsed}ms", elapsed < 5_000)
        } finally {
            coordinator.close()
        }
    }

    @Test
    fun `una busqueda nueva invalida la anterior`() = runBlocking {
        val coordinator = HybridEngineCoordinator(
            mdvWorker = FakeWorker(EngineSource.MDV, loopUntilCancelled = true),
            rushaWorker = FakeWorker(EngineSource.RUSHA),
        )
        try {
            val first = async { coordinator.search(Position_START, HybridLimits(timeMs = 3000)) }
            Thread.sleep(100)
            val second = coordinator.search(Position_START, HybridLimits(timeMs = 500))
            val firstResult = first.await()
            // La generación nueva hizo que el motor MDV anterior no publicara candidatos.
            assertTrue(firstResult.candidates.none { it.source == EngineSource.MDV })
            assertFalse(second.candidates.isEmpty() && second.degraded.isEmpty())
        } finally {
            coordinator.close()
        }
    }


    private class SequenceWorker(
        override val source: EngineSource,
        private val results: List<List<HybridCandidate>>,
    ) : HybridWorker {
        val calls = AtomicInteger(0)
        override fun search(fen: String, limits: HybridLimits, budgetMs: Long, cancelled: () -> Boolean): List<HybridCandidate> {
            val i = calls.getAndIncrement()
            return results.getOrElse(i) { results.lastOrNull().orEmpty() }
        }
    }

    @Test
    fun `hace como maximo una extension si MDV reporta mate`() = runBlocking {
        val mate = HybridCandidate("e2e4", EngineSource.MDV, 1.0, mateIn = 1, depth = 3)
        val better = HybridCandidate("d2d4", EngineSource.MDV, 0.9, depth = 5, rawCp = 50)
        val mdv = SequenceWorker(EngineSource.MDV, listOf(listOf(mate), listOf(better)))
        val coordinator = HybridEngineCoordinator(mdvWorker = mdv, rushaWorker = FakeWorker(EngineSource.RUSHA))
        try {
            coordinator.search(Position_START, HybridLimits(timeMs = 400))
            assertEquals(2, mdv.calls.get())
        } finally {
            coordinator.close()
        }
    }

    @Test
    fun `no extiende si no hay desacuerdo`() = runBlocking {
        val mdv = SequenceWorker(
            EngineSource.MDV,
            listOf(listOf(HybridCandidate("e2e4", EngineSource.MDV, 0.6, depth = 3, rawCp = 70))),
        )
        val coordinator = HybridEngineCoordinator(mdvWorker = mdv, rushaWorker = FakeWorker(EngineSource.RUSHA))
        try {
            coordinator.search(Position_START, HybridLimits(timeMs = 400))
            assertEquals(1, mdv.calls.get())
        } finally {
            coordinator.close()
        }
    }

    private companion object {
        const val Position_START = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
    }
}
