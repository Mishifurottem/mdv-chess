package mdv.chess.app.data.characters

import mdv.chess.app.data.learning.ConfidenceLevel
import mdv.chess.app.data.learning.ErrorMotif
import mdv.chess.app.data.learning.OpeningFrequency
import mdv.chess.app.data.learning.PlayerPatterns
import mdv.chess.app.data.learning.ThreatResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatPatternAdapterTest {

    private val cat = CatRoster.NOCTIS // suelo táctico 80

    @Test
    fun `sin patrones el ajuste es neutro`() {
        val adjustment = CatPatternAdapter.adjust(cat, PlayerPatterns())
        assertEquals(0, adjustment.depthBias)
        assertEquals(cat.tacticalFloor, adjustment.tacticalWeight)
        assertEquals(cat.knobs.patience, adjustment.positionalWeight)
    }

    @Test
    fun `una apertura confirmada sube lo posicional y la profundidad`() {
        val patterns = PlayerPatterns(
            frequentOpenings = listOf(OpeningFrequency("e2e4 e7e5", 20, ConfidenceLevel.CONFIRMED)),
        )
        val adjustment = CatPatternAdapter.adjust(cat, patterns)
        assertEquals(1, adjustment.depthBias)
        assertEquals(cat.knobs.patience + 10, adjustment.positionalWeight)
    }

    @Test
    fun `una apertura no confirmada no ajusta`() {
        val patterns = PlayerPatterns(
            frequentOpenings = listOf(OpeningFrequency("e2e4", 4, ConfidenceLevel.UNKNOWN)),
        )
        assertEquals(0, CatPatternAdapter.adjust(cat, patterns).depthBias)
    }

    @Test
    fun `un error recurrente sube el peso tactico sin bajar del suelo`() {
        val patterns = PlayerPatterns(
            recurringErrors = listOf(ErrorMotif("pin", 6, ConfidenceLevel.PROVISIONAL)),
        )
        val adjustment = CatPatternAdapter.adjust(cat, patterns)
        assertEquals(cat.tacticalFloor + 10, adjustment.tacticalWeight)
        assertTrue(adjustment.tacticalWeight >= cat.tacticalFloor)
    }

    @Test
    fun `un error con confianza desconocida no ajusta`() {
        val patterns = PlayerPatterns(
            recurringErrors = listOf(ErrorMotif("pin", 1, ConfidenceLevel.UNKNOWN)),
        )
        assertEquals(cat.tacticalFloor, CatPatternAdapter.adjust(cat, patterns).tacticalWeight)
    }

    @Test
    fun `mala respuesta a amenazas con muestra suficiente refuerza tactica`() {
        val patterns = PlayerPatterns(threatResponse = ThreatResponse(10, 3))
        assertEquals(cat.tacticalFloor + 5, CatPatternAdapter.adjust(cat, patterns).tacticalWeight)
        // Muestra insuficiente: no se toca.
        val few = PlayerPatterns(threatResponse = ThreatResponse(4, 0))
        assertEquals(cat.tacticalFloor, CatPatternAdapter.adjust(cat, few).tacticalWeight)
    }

    @Test
    fun `el ajuste siempre queda acotado y respeta el suelo`() {
        val patterns = PlayerPatterns(
            frequentOpenings = listOf(OpeningFrequency("x", 30, ConfidenceLevel.CONFIRMED)),
            recurringErrors = listOf(ErrorMotif("pin", 30, ConfidenceLevel.CONFIRMED)),
            threatResponse = ThreatResponse(20, 0),
        )
        CatRoster.all.forEach { profile ->
            val adjustment = CatPatternAdapter.adjust(profile, patterns)
            assertTrue(adjustment.tacticalWeight in 0..100)
            assertTrue(adjustment.positionalWeight in 0..100)
            assertTrue(adjustment.depthBias in -1..1)
            assertTrue(adjustment.tacticalWeight >= profile.tacticalFloor)
        }
    }
}
