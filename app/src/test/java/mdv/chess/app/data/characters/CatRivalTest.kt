package mdv.chess.app.data.characters

import mdv.chess.app.data.learning.PlayerPatterns
import mdv.chess.app.engine.EngineLine
import mdv.chess.app.engine.SearchLimits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatRivalTest {

    @Test
    fun `el rival rota el roster de forma determinista`() {
        assertEquals("rulo", CatRival.pick(0).id)
        assertEquals("chismoso", CatRival.pick(1).id)
        assertEquals("rulo", CatRival.pick(11).id)
        assertEquals("mopa", CatRival.pick(-1).id)
    }

    @Test
    fun `los patrones salen solo de datos existentes`() {
        val snapshot = PlayerSnapshot(
            categoryAccuracy = mapOf("MATE_1" to 30, "FORK" to 80),
            puzzlesAttempted = 10,
            puzzlesSolved = 6,
        )
        val patterns = CatRival.patterns(snapshot)
        assertEquals(listOf("MATE_1"), patterns.recurringErrors.map { it.motif })
        assertEquals(60, patterns.threatResponse.ratePercent)
        assertTrue(patterns.frequentOpenings.isEmpty())
    }

    @Test
    fun `los limites se acotan para todo el roster`() {
        val base = SearchLimits(depth = 6, timeMs = 1_000)
        CatRoster.all.forEach { cat ->
            val limits = CatRival.limits(base, cat, PlayerPatterns())
            assertTrue(limits.depth!! in 1..12)
            assertTrue(limits.timeMs!! in 100..10_000)
        }
        // Noctis (precisión 85 → +1 profundidad) sobre la base.
        assertEquals(7, CatRival.limits(base, CatRoster.NOCTIS, PlayerPatterns()).depth)
        // Un gato lento gana tiempo; uno impaciente lo recorta.
        val fast = CatRival.limits(base, CatRoster.TURBO, PlayerPatterns()).timeMs!!
        val slow = CatRival.limits(base, CatRoster.TAMAL, PlayerPatterns()).timeMs!!
        assertTrue(fast < slow)
    }
}

class CatMoveChooserTest {

    private val best = EngineLine(multipv = 1, scoreCp = 100, pv = listOf("e2e4"))
    private val second = EngineLine(multipv = 2, scoreCp = 20, pv = listOf("d2d4"))
    private val third = EngineLine(multipv = 3, scoreCp = -50, pv = listOf("a2a3"))

    @Test
    fun `sin lineas no hay jugada`() {
        assertNull(CatMoveChooser.choose(emptyList(), 0.5f, 0.1f))
        assertNull(CatMoveChooser.choose(listOf(EngineLine(pv = emptyList())), 0.5f, 0.1f))
    }

    @Test
    fun `una sola linea siempre se elige`() {
        assertEquals("e2e4", CatMoveChooser.choose(listOf(best), 1f, 0f))
    }

    @Test
    fun `riesgo cero elige la mejor`() {
        assertEquals("e2e4", CatMoveChooser.choose(listOf(best, second), 0f, 0f))
    }

    @Test
    fun `con roll alto elige la mejor`() {
        assertEquals("e2e4", CatMoveChooser.choose(listOf(best, second), 0.5f, 0.9f))
    }

    @Test
    fun `con roll bajo arriesga una alternativa`() {
        val move = CatMoveChooser.choose(listOf(best, second, third), 0.5f, 0.1f)
        assertNotEquals("e2e4", move)
        assertTrue(move in setOf("d2d4", "a2a3"))
    }

    @Test
    fun `es determinista`() {
        assertEquals(
            CatMoveChooser.choose(listOf(best, second, third), 0.5f, 0.2f),
            CatMoveChooser.choose(listOf(best, second, third), 0.5f, 0.2f),
        )
    }
}
