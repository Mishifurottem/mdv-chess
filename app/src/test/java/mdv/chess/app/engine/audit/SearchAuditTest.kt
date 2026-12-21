package mdv.chess.app.engine.audit

import mdv.chess.app.engine.EngineLine
import mdv.chess.app.engine.MdvSearch
import mdv.chess.app.engine.SearchInfo
import mdv.chess.app.engine.SearchLimits
import mdv.chess.core.Position
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchAuditTest {

    private fun iter(depth: Int, cp: Int? = 0, mate: Int? = null, move: String = "e2e4") =
        SearchIteration(depth = depth, scoreCp = cp, mateIn = mate, bestMove = move)

    @Test
    fun `una secuencia estable no produce anomalias`() {
        val session = SearchAuditSession()
        listOf(iter(1, 20), iter(2, 30), iter(3, 25), iter(4, 40)).forEach { session.onIteration(it) }
        assertTrue(session.anomalies().isEmpty())
    }

    @Test
    fun `un salto grande es anomalia con rasgos comparables`() {
        val session = SearchAuditSession(phase = GamePhase.MIDDLEGAME)
        session.onIteration(iter(4, 50, move = "e2e4"))
        val found = session.onIteration(iter(5, 400, move = "d2d4"))

        val anomaly = found.single()
        assertEquals(AnomalyKind.SCORE_JUMP, anomaly.kind)
        assertEquals(350, anomaly.deltaCp)
        assertEquals("up", anomaly.direction)
        assertEquals(setOf(
            "kind:score_jump",
            "direction:up",
            "depth:5-8",
            "delta:250-499",
            "bestmove:changed",
            "phase:middlegame",
        ), anomaly.features)
    }

    @Test
    fun `un salto pequeno no es anomalia`() {
        val session = SearchAuditSession()
        session.onIteration(iter(3, 10))
        assertTrue(session.onIteration(iter(4, 10 + AuditConfig().minDeltaCp - 1)).isEmpty())
    }

    @Test
    fun `el mate que cambia de signo siempre es anomalia`() {
        val session = SearchAuditSession()
        session.onIteration(iter(3, mate = 2))
        val anomaly = session.onIteration(iter(4, mate = -1)).single()
        assertEquals(AnomalyKind.MATE_FLIP, anomaly.kind)
        assertTrue("mate:flip" in anomaly.features)
    }

    @Test
    fun `profundidades repetidas o fuera de orden se ignoran`() {
        val session = SearchAuditSession()
        session.onIteration(iter(5, 0))
        assertTrue(session.onIteration(iter(5, 9_000)).isEmpty())
        assertTrue(session.onIteration(iter(4, -9_000)).isEmpty())
        assertEquals(1, session.iterations().size)
    }

    @Test
    fun `info sin linea o sin profundidad se ignora`() {
        val session = SearchAuditSession()
        assertTrue(session.onInfo(SearchInfo(depth = 0, lines = listOf(EngineLine(scoreCp = 10)))).isEmpty())
        assertTrue(session.onInfo(SearchInfo(depth = 3, lines = emptyList())).isEmpty())
        assertEquals(0, session.iterations().size)
    }

    @Test
    fun `lee las iteraciones reales del motor MDV`() {
        val infos = mutableListOf<SearchInfo>()
        MdvSearch.search(
            Position.START_FEN,
            emptyList(),
            SearchLimits(depth = 3),
            { infos += it },
            { false },
        )
        val session = SearchAuditSession(phase = PhaseDetector.fromFen(Position.START_FEN))
        infos.forEach { session.onInfo(it) }

        assertTrue("El motor debe emitir varias iteraciones", session.iterations().size >= 2)
        session.anomalies() // no debe lanzar
        assertEquals(session.iterations().distinctBy { it.depth }.size, session.iterations().size)
    }

    @Test
    fun `la fase se deduce del FEN`() {
        assertEquals(GamePhase.OPENING, PhaseDetector.fromFen(Position.START_FEN))
        assertEquals(
            GamePhase.ENDGAME,
            PhaseDetector.fromFen("8/8/8/4k3/8/8/4K3/4R3 w - - 0 40"),
        )
        assertEquals(
            GamePhase.MIDDLEGAME,
            PhaseDetector.fromFen("r2q1rk1/ppp2ppp/2npbn2/2b1p3/2B1P3/2NP1N2/PPP2PPP/R1BQR1K1 w - - 0 12"),
        )
    }
}
