package mdv.chess.app.engine.audit

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BlindSpotRegistryTest {

    @Before
    @After
    fun clear() {
        BlindSpotRegistry.clear()
    }

    private fun spot(features: Set<String>, epd: String) = HorizonAnomaly(
        depth = 5,
        previousCp = 0,
        currentCp = 0,
        deltaCp = 0,
        kind = AnomalyKind.SCORE_JUMP,
        features = features,
    ).toBlindSpot(epd)

    @Test
    fun `registra sin duplicados y agrupa en familias`() {
        val first = spot(setOf("a", "b"), "epd1")
        assertTrue(BlindSpotRegistry.record(first))
        assertFalse(BlindSpotRegistry.record(first))
        assertTrue(BlindSpotRegistry.record(spot(setOf("a", "b"), "epd2")))

        assertEquals(2, BlindSpotRegistry.all().size)
        assertEquals(1, BlindSpotRegistry.families().size)
        assertEquals(2, BlindSpotRegistry.families().single().members.size)
    }

    @Test
    fun `se acota a cien puntos ciegos`() {
        repeat(120) { i ->
            BlindSpotRegistry.record(spot(setOf("rasgo-$i"), "epd$i"))
        }
        assertEquals(100, BlindSpotRegistry.all().size)
        assertEquals(100, BlindSpotRegistry.families().size)
        // Los más antiguos se descartan.
        assertEquals("epd20", BlindSpotRegistry.all().first().epd)
    }

    @Test
    fun `clear vacia el registro`() {
        BlindSpotRegistry.record(spot(setOf("a"), "epd"))
        BlindSpotRegistry.clear()
        assertTrue(BlindSpotRegistry.all().isEmpty())
        assertTrue(BlindSpotRegistry.families().isEmpty())
    }
}
