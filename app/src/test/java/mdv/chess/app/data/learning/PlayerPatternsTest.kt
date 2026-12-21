package mdv.chess.app.data.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerPatternsTest {

    @Test
    fun `agrupa aperturas repetidas y descarta las unicas`() {
        val games = listOf(
            listOf("e2e4", "e7e5", "g1f3"),
            listOf("e2e4", "e7e5", "f1c4"),
            listOf("d2d4", "d7d5"),
            listOf("d2d4", "d7d5"),
            listOf("c2c4"),
        )
        val result = PlayerPatternAnalyzer.openings(games, maxPlies = 2)
        assertEquals(listOf("d2d4 d7d5", "e2e4 e7e5"), result.map { it.line })
        assertEquals(2, result.first().games)
        assertEquals(ConfidenceLevel.UNKNOWN, result.first().confidence)
    }

    @Test
    fun `la confianza de patrones sigue los umbrales existentes`() {
        assertEquals(
            ConfidenceLevel.PROVISIONAL,
            PlayerPatternAnalyzer.openings(List(5) { listOf("e2e4") }).single().confidence,
        )
        assertEquals(
            ConfidenceLevel.CONFIRMED,
            PlayerPatternAnalyzer.openings(List(20) { listOf("e2e4") }).single().confidence,
        )
    }

    @Test
    fun `los motivos de error se agrupan y ordenan por frecuencia`() {
        val result = PlayerPatternAnalyzer.errors(listOf("pin", "fork", "pin", "back-rank", "pin", " "))
        assertEquals(listOf("pin", "back-rank", "fork"), result.map { it.motif })
        assertEquals(3, result.first().count)
        assertEquals(ConfidenceLevel.UNKNOWN, result.first().confidence)
    }

    @Test
    fun `la respuesta a amenazas calcula su tasa`() {
        val response = PlayerPatternAnalyzer.threatResponse(listOf(true, false, true, true))
        assertEquals(4, response.opportunities)
        assertEquals(3, response.answered)
        assertEquals(75, response.ratePercent)
        assertEquals(0, PlayerPatternAnalyzer.threatResponse(emptyList()).ratePercent)
    }

    @Test
    fun `analyze combina las tres senales`() {
        val patterns = PlayerPatternAnalyzer.analyze(
            gameMoves = List(3) { listOf("e2e4", "e7e5") },
            errorMotifs = listOf("pin", "pin"),
            threatSamples = listOf(true, false),
        )
        assertEquals("e2e4 e7e5", patterns.strongestOpening()!!.line)
        assertEquals("pin", patterns.worstError()!!.motif)
        assertEquals(50, patterns.threatResponse.ratePercent)
        assertTrue(patterns.frequentOpenings.isNotEmpty())
    }
}
