package mdv.chess.app.engine.hybrid

import kotlinx.coroutines.runBlocking
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Integración con los motores reales del repo (sin mocks). */
class HybridEngineIntegrationTest {

    private val startFen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

    @Test
    fun `busqueda real devuelve jugada legal de algun motor`() = runBlocking {
        val coordinator = HybridEngineCoordinator()
        try {
            val result = coordinator.search(startFen, HybridLimits(timeMs = 800))
            val best = result.best
            assertNotNull("sin candidato: degraded=${result.degraded}", best)
            val legal = MoveGeneratorKt.legalMoves(Position.INSTANCE.parse(startFen)).map { it.uci.take(4) }
            assertTrue("${best!!.uci} no es legal", best.uci.take(4) in legal)
        } finally {
            coordinator.close()
        }
    }

    @Test
    fun `siempre publica algo si un motor responde`() = runBlocking {
        val coordinator = HybridEngineCoordinator()
        try {
            val result = coordinator.search(startFen, HybridLimits(timeMs = 400, depth = 2))
            assertTrue(result.candidates.isNotEmpty() || result.degraded.size == 2)
        } finally {
            coordinator.close()
        }
    }

    @Test
    fun `stress cinco busquedas cortas reales terminan en plazo`() = runBlocking {
        val coordinator = HybridEngineCoordinator()
        try {
            repeat(5) {
                val t0 = System.currentTimeMillis()
                val r = coordinator.search(startFen, HybridLimits(timeMs = 300, depth = 2, multiPv = 2))
                val elapsed = System.currentTimeMillis() - t0
                assertTrue("tardó ${elapsed}ms", elapsed < 3000)
                assertTrue(r.candidates.isNotEmpty() || r.degraded.size == 2)
            }
        } finally {
            coordinator.close()
        }
    }

    @Test
    fun `benchmark reproducible por presupuesto`() = runBlocking {
        val coordinator = HybridEngineCoordinator()
        try {
            for (budget in listOf(200L, 800L)) {
                val t0 = System.currentTimeMillis()
                val r = coordinator.search(startFen, HybridLimits(timeMs = budget, multiPv = 3))
                val elapsed = System.currentTimeMillis() - t0
                println("BENCH budget=${budget}ms elapsed=${elapsed}ms best=${r.best?.uci} degraded=${r.degraded}")
                assertTrue(r.best != null || r.degraded.size == 2)
            }
        } finally {
            coordinator.close()
        }
    }
}
