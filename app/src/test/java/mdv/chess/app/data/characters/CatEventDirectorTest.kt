package mdv.chess.app.data.characters

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatEventDirectorTest {

    private val t0 = 1_000_000L

    private fun ctx(now: Long = t0, games: Int) = DirectorContext(now, games)

    private fun planned(decision: DirectorDecision): DirectorDecision.Planned {
        assertTrue("Esperaba Planned, fue $decision", decision is DirectorDecision.Planned)
        return decision as DirectorDecision.Planned
    }

    private fun rejected(decision: DirectorDecision): DirectorDecision.Rejected {
        assertTrue("Esperaba Rejected, fue $decision", decision is DirectorDecision.Rejected)
        return decision as DirectorDecision.Rejected
    }

    @Test
    fun `sin partidas válidas no hay llegada`() {
        val d = rejected(CatEventDirector.plan(EventDirectorState(), ctx(games = 0)))
        assertEquals(DirectorGate.PROGRESS, d.gate)
    }

    @Test
    fun `la primera llegada elige el primer gato del roster`() {
        val d = planned(CatEventDirector.plan(EventDirectorState(), ctx(games = 1)))
        assertEquals("rulo", d.catId)
        assertEquals(listOf("rulo"), d.state.queue)
    }

    @Test
    fun `la cola admite como máximo dos llegadas`() {
        val state = EventDirectorState(queue = listOf("rulo", "chismoso"))
        val d = rejected(CatEventDirector.plan(state, ctx(games = 50)))
        assertEquals(DirectorGate.COOLDOWN, d.gate)
    }

    @Test
    fun `máximo dos llegadas por ventana de siete días`() {
        val arrivals = listOf(
            CatArrival("rulo", t0, 1),
            CatArrival("chismoso", t0 + 1_000, 2),
        )
        val state = EventDirectorState(arrivals = arrivals)
        assertEquals(DirectorGate.COOLDOWN, rejected(CatEventDirector.plan(state, ctx(t0 + 2_000, 20))).gate)

        // Pasada la ventana, vuelve a permitirse.
        val later = planned(
            CatEventDirector.plan(state, ctx(t0 + CatEventDirector.WINDOW_MS + 1, 20)),
        )
        assertTrue(later.catId !in setOf("rulo", "chismoso"))
    }

    @Test
    fun `exige progreso nuevo desde la última llegada`() {
        val state = EventDirectorState(arrivals = listOf(CatArrival("rulo", t0, 10)))
        assertEquals(DirectorGate.PROGRESS, rejected(CatEventDirector.plan(state, ctx(games = 11))).gate)
        planned(CatEventDirector.plan(state, ctx(games = 10 + CatEventDirector.MIN_NEW_GAMES)))
    }

    @Test
    fun `nunca repite al último gato y rota por los no vistos`() {
        val state = EventDirectorState(arrivals = listOf(CatArrival("rulo", t0, 10)))
        val d = planned(CatEventDirector.plan(state, ctx(games = 13)))
        assertEquals("chismoso", d.catId)
    }

    @Test
    fun `con todos vistos elige al más antiguo`() {
        val roster = CatRoster.all
        val arrivals = roster.mapIndexed { i, cat ->
            CatArrival(cat.id, t0 + i * 10L, i)
        }
        val candidate = CatEventDirector.pickCandidate(EventDirectorState(arrivals = arrivals))!!
        // El último llegó al final, así que se excluye; el siguiente más antiguo es el primero.
        assertEquals("rulo", candidate.id)
    }

    @Test
    fun `entregar mueve la cola al historial`() {
        val state = EventDirectorState(queue = listOf("rulo", "chismoso"))
        val next = CatEventDirector.deliver(state, t0, validGames = 5)!!
        assertEquals(listOf("rulo"), next.arrivals.map { it.catId })
        assertEquals(listOf("chismoso"), next.queue)
        assertTrue("rulo" in next.seen)
        assertNull(CatEventDirector.deliver(EventDirectorState(), t0, 5))
    }

    @Test
    fun `las compuertas no miran dinero ni compras`() {
        val fields = DirectorContext::class.java.declaredFields
            .filterNot { it.isSynthetic || it.name.startsWith("$") }
            .map { it.name }
            .toSet()
        assertEquals(setOf("now", "validGames"), fields)
        assertEquals(3, DirectorGate.entries.size)
    }
}
