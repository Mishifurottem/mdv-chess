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
}
