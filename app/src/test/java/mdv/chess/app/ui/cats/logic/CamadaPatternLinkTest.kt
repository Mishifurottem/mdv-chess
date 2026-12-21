package mdv.chess.app.ui.cats.logic

import mdv.chess.app.data.characters.CatRoster
import mdv.chess.app.data.learning.ConfidenceLevel
import mdv.chess.app.data.learning.ErrorMotif
import mdv.chess.app.data.learning.OpeningFrequency
import mdv.chess.app.data.learning.PlayerPatterns
import mdv.chess.app.data.learning.ThreatResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CamadaPatternLinkTest {

    private val empty = PlayerPatterns()

    @Test
    fun `sin patrones el resultado es neutro y sin alivio`() {
        val spotlight = CamadaPatternLink.spotlight(empty, CatRoster.RULO)
        assertEquals(CamadaPatternLink.NEUTRAL_AFFINITY, spotlight.affinity, 0.0001f)
        assertEquals(0f, spotlight.teaserRelief, 0.0001f)
        assertTrue(spotlight.reason.isNotBlank())
    }

    @Test
    fun `una respuesta a amenazas sin muestras no penaliza`() {
        val patterns = PlayerPatterns(threatResponse = ThreatResponse(0, 0))
        val spotlight = CamadaPatternLink.spotlight(patterns, CatRoster.COPITO)
        assertEquals(0.5f, spotlight.affinity, 0.0001f)
        assertTrue(spotlight.affinity.isFinite())
    }

    @Test
    fun `un error confirmado favorece al gato mas tactico`() {
        val patterns = PlayerPatterns(
            recurringErrors = listOf(ErrorMotif("fork", 12, ConfidenceLevel.CONFIRMED)),
        )
        val tactical = CamadaPatternLink.spotlight(patterns, CatRoster.RUBICO)
        val sleepy = CamadaPatternLink.spotlight(patterns, CatRoster.TOSTADA)
        assertTrue(tactical.affinity > sleepy.affinity)
        assertEquals("refuerza tu táctica", tactical.reason)
    }

    @Test
    fun `una apertura confirmada favorece la paciencia`() {
        val patterns = PlayerPatterns(
            frequentOpenings = listOf(OpeningFrequency("1. e4 e5", 6, ConfidenceLevel.CONFIRMED)),
        )
        val patient = CamadaPatternLink.spotlight(patterns, CatRoster.TAMAL)
        val impulsive = CamadaPatternLink.spotlight(patterns, CatRoster.TURBO)
        assertTrue(patient.affinity > impulsive.affinity)
    }

    @Test
    fun `una mala respuesta a amenazas favorece la empatia`() {
        val patterns = PlayerPatterns(threatResponse = ThreatResponse(10, 2))
        val caring = CamadaPatternLink.spotlight(patterns, CatRoster.COPITO)
        val reckless = CamadaPatternLink.spotlight(patterns, CatRoster.TURBO)
        assertTrue(caring.affinity > reckless.affinity)
    }

    @Test
    fun `el ranking es estable y esta acotado`() {
        val patterns = PlayerPatterns(
            frequentOpenings = listOf(OpeningFrequency("1. d4 d5", 4, ConfidenceLevel.PROVISIONAL)),
            recurringErrors = listOf(ErrorMotif("pin", 5, ConfidenceLevel.PROVISIONAL)),
            threatResponse = ThreatResponse(12, 3),
        )
        val first = CamadaPatternLink.rank(patterns, CatRoster.all)
        val second = CamadaPatternLink.rank(patterns, CatRoster.all)
        assertEquals(first, second)
        assertEquals(CatRoster.all.size, first.size)
        assertEquals(CatRoster.all.map { it.id }.toSet(), first.map { it.catId }.toSet())
        first.forEach {
            assertTrue(it.affinity in 0f..1f)
            assertTrue(it.teaserRelief in 0f..1f)
        }
        assertEquals(first.map { it.affinity }.sortedDescending(), first.map { it.affinity })
    }

    @Test
    fun `leer patrones no los modifica`() {
        val patterns = PlayerPatterns(
            recurringErrors = listOf(ErrorMotif("skewer", 3, ConfidenceLevel.PROVISIONAL)),
            threatResponse = ThreatResponse(5, 1),
        )
        val before = patterns.copy()
        CamadaPatternLink.rank(patterns, CatRoster.all)
        assertEquals(before, patterns)
    }
}
