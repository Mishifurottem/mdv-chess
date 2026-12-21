package mdv.chess.app.experiments

import mdv.chess.app.engine.MdvSearch
import mdv.chess.app.engine.SearchLimits
import mdv.chess.core.Position
import org.junit.Test

/**
 * Benchmark de nodos a profundidad fija (sin límite de tiempo).
 * No asserta cifras absolutas: imprime para comparar cambios del motor.
 */
class SearchNodesBenchmarkTest {

    private val positions = mapOf(
        "inicio" to Position.START_FEN,
        "kiwipete" to "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1",
        "medio" to "r2q1rk1/ppp2ppp/2npbn2/2b1p3/2B1P3/2NP1N2/PPP2PPP/R1BQR1K1 w - - 0 12",
    )

    @Test
    fun `nodos a profundidad fija`() {
        positions.forEach { (name, fen) ->
            val result = MdvSearch.search(fen, emptyList(), SearchLimits(depth = 5), {}, { false })
            println("BENCH $name depth=5 nodes=${result.nodes} ms=${result.timeMs}")
        }
    }
}
