package mdv.chess.app.data.learning

import mdv.chess.app.engine.hybrid.EcosystemDefaults
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningCoreTest {

    @Test
    fun `EPD canonico descarta reloj y contador`() {
        val a = CanonicalPosition.epd("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1")
        val b = CanonicalPosition.epd("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 9 42")
        assertEquals(a, b)
        assertEquals("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -", a)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `EPD rechaza FEN incompleta`() {
        CanonicalPosition.epd("8/8/8/8/8/8/8/8 w")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `EPD rechaza cuatro tokens que no son una posicion`() {
        CanonicalPosition.epd("no es un fen")
    }

    @Test
    fun `EPD distingue turno y enroques`() {
        val base = "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1"
        assertTrue(CanonicalPosition.epd(base) != CanonicalPosition.epd(base.replace(" w ", " b ")))
        assertTrue(CanonicalPosition.epd(base) != CanonicalPosition.epd(base.replace("KQkq", "Kkq")))
    }

    @Test
    fun `niveles de confianza por muestras`() {
        assertEquals(ConfidenceLevel.UNKNOWN, PatternAnalyzer.confidence(0))
        assertEquals(ConfidenceLevel.UNKNOWN, PatternAnalyzer.confidence(EcosystemDefaults.CONFIDENCE_PROVISIONAL_MIN_SAMPLES - 1))
        assertEquals(ConfidenceLevel.PROVISIONAL, PatternAnalyzer.confidence(EcosystemDefaults.CONFIDENCE_PROVISIONAL_MIN_SAMPLES))
        assertEquals(ConfidenceLevel.CONFIRMED, PatternAnalyzer.confidence(EcosystemDefaults.CONFIDENCE_CONFIRMED_MIN_SAMPLES))
    }

    @Test
    fun `datos viejos o de baja calidad no confirman`() {
        val n = EcosystemDefaults.CONFIDENCE_CONFIRMED_MIN_SAMPLES
        assertEquals(ConfidenceLevel.PROVISIONAL, PatternAnalyzer.confidence(n, recent = false))
        assertEquals(ConfidenceLevel.PROVISIONAL, PatternAnalyzer.confidence(n, qualityOk = false))
    }

    @Test
    fun `limites de sonda por partida y cooldown`() {
        assertTrue(ProbePolicy.canTriggerProbe(probesThisGame = 0, gamesSinceLastProbe = EcosystemDefaults.PROBE_MIN_GAME_COOLDOWN))
        assertFalse(ProbePolicy.canTriggerProbe(probesThisGame = 0, gamesSinceLastProbe = 0))
        assertFalse(
            ProbePolicy.canTriggerProbe(
                probesThisGame = EcosystemDefaults.PROBE_MAX_PER_GAME,
                gamesSinceLastProbe = 99,
            ),
        )
        assertFalse(ProbePolicy.canTriggerProbe(0, 99, enabled = false))
    }

    @Test
    fun `sonda excluida de estadisticas de posicion`() {
        assertFalse(ProbePolicy.countsForPositionStats(isProbe = true))
        assertTrue(ProbePolicy.countsForPositionStats(isProbe = false))
    }

    @Test
    fun `habitos posteriores a la sonda no contaminan el perfil`() {
        val afterProbe = ProbePolicy.GameFlags(hasProbe = true, probeTriggeredAtPly = 10)
        assertTrue(ProbePolicy.countsForHabitStats(afterProbe, ply = 9))
        assertFalse(ProbePolicy.countsForHabitStats(afterProbe, ply = 10))
        assertFalse(ProbePolicy.countsForHabitStats(afterProbe, ply = 25))
        val clean = ProbePolicy.GameFlags(hasProbe = false)
        assertTrue(ProbePolicy.countsForHabitStats(clean, ply = 100))
        val probeWithoutPly = ProbePolicy.GameFlags(hasProbe = true, probeTriggeredAtPly = null)
        assertTrue(ProbePolicy.countsForHabitStats(probeWithoutPly, ply = 100))
    }
}
