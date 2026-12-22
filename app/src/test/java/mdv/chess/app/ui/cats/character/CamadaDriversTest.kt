package mdv.chess.app.ui.cats.character

import mdv.chess.app.data.characters.CatEmotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class CamadaDriversTest {

    private val personality = CatPersonalities.of("rulo")
    private val seed = CamadaDrivers.hash(7, 1)

    @Test
    fun `el hash es estable, no negativo y distinto por parte`() {
        assertEquals(CamadaDrivers.hash(7, 1), CamadaDrivers.hash(7, 1))
        assertTrue(CamadaDrivers.hash(7, 1) >= 0)
        assertNotEquals(CamadaDrivers.hash(7, 1), CamadaDrivers.hash(7, 2))
    }

    @Test
    fun `la respiracion esta acotada y es determinista`() {
        assertEquals(
            CamadaDrivers.breath(1_000, seed, personality),
            CamadaDrivers.breath(1_000, seed, personality),
        )
        for (t in 0..12_000 step 250) {
            assertTrue(abs(CamadaDrivers.breath(t.toLong(), seed, personality)) <= 1f)
        }
    }

    @Test
    fun `la respiracion inhala 40 por ciento y exhala 60`() {
        val period = CamadaDrivers.breathPeriodMs(seed, personality).toLong()
        var maxAt = 0L
        var minAt = 0L
        var maxValue = -2f
        var minValue = 2f
        for (t in 0 until period) {
            val value = CamadaDrivers.breath(t, seed, personality)
            if (value > maxValue) {
                maxValue = value
                maxAt = t
            }
            if (value < minValue) {
                minValue = value
                minAt = t
            }
        }
        val rise = Math.floorMod(maxAt - minAt, period).toFloat()
        val fall = Math.floorMod(minAt - maxAt, period).toFloat()
        assertEquals(period * 0.4f, rise, period * 0.03f)
        assertEquals(period * 0.6f, fall, period * 0.03f)
    }

    @Test
    fun `el periodo de respiracion tiene jitter entre ciclos`() {
        val period = CamadaDrivers.breathPeriodMs(seed, personality).toLong()
        val a = CamadaDrivers.breath((period * 0.2f).toLong(), seed, personality)
        val b = CamadaDrivers.breath((period * 1.2f).toLong(), seed, personality)
        assertNotEquals(a, b, 0.001f)
    }

    @Test
    fun `dos gatos no respiran en fase`() {
        val other = CamadaDrivers.hash(9, 1)
        assertNotEquals(
            CamadaDrivers.breath(1_234, seed, personality),
            CamadaDrivers.breath(1_234, other, personality),
            0.001f,
        )
    }

    @Test
    fun `el parpadeo esta acotado y llega a cerrar`() {
        var maxClosure = 0f
        for (t in 0..20_000 step 10) {
            val value = CamadaDrivers.blinkClosure(t.toLong(), seed, personality)
            assertTrue(value in 0f..1f)
            if (value > maxClosure) maxClosure = value
        }
        assertTrue("cierre máximo: $maxClosure", maxClosure > 0.9f)
    }

    @Test
    fun `la mirada cambia y esta acotada`() {
        val samples = (0..8).map {
            CamadaDrivers.saccade(it * 1_000L, seed, axis = 0)
        }
        samples.forEach { assertTrue(it in -1f..1f) }
        assertTrue(samples.toSet().size > 1)
    }

    @Test
    fun `la cola propaga la onda por segmentos`() {
        val segment0 = CamadaDrivers.tailAngleDeg(1_000, seed, personality, 0)
        val segment3 = CamadaDrivers.tailAngleDeg(1_000, seed, personality, 3)
        assertNotEquals(segment0, segment3, 0.001f)
        for (segment in 0..3) {
            assertTrue(abs(CamadaDrivers.tailAngleDeg(2_000, seed, personality, segment)) <= 18f)
        }
    }

    @Test
    fun `las orejas no estan en fase`() {
        assertNotEquals(
            CamadaDrivers.earAngleDeg(1_000, seed, personality, 0),
            CamadaDrivers.earAngleDeg(1_000, seed, personality, 1),
            0.001f,
        )
    }

    @Test
    fun `el animo se mapea en orden`() {
        assertTrue(
            CamadaDrivers.moodBias(CatEmotion.EXCITED) >
                CamadaDrivers.moodBias(CatEmotion.CALM),
        )
        assertTrue(
            CamadaDrivers.moodBias(CatEmotion.CALM) >
                CamadaDrivers.moodBias(CatEmotion.SLEEPY),
        )
    }

    @Test
    fun `tiempos extremos y semillas raras no rompen`() {
        for (time in listOf(Long.MIN_VALUE, -1L, Long.MAX_VALUE)) {
            for (seed in listOf(0, -1, Int.MIN_VALUE)) {
                assertTrue(CamadaDrivers.breath(time, seed, personality).isFinite())
                assertTrue(CamadaDrivers.blinkClosure(time, seed, personality).isFinite())
                assertTrue(CamadaDrivers.saccade(time, seed, 0).isFinite())
                assertTrue(CamadaDrivers.tailAngleDeg(time, seed, personality, 2).isFinite())
                assertTrue(CamadaDrivers.earAngleDeg(time, seed, personality, 1).isFinite())
            }
        }
    }

    @Test
    fun `movimiento reducido deja todos los drivers en cero`() {
        for (t in 0..6_000 step 500) {
            assertEquals(0f, CamadaDrivers.breath(t.toLong(), seed, personality, true), 0f)
            assertEquals(0f, CamadaDrivers.blinkClosure(t.toLong(), seed, personality, true), 0f)
            assertEquals(0f, CamadaDrivers.saccade(t.toLong(), seed, 0, true), 0f)
            assertEquals(0f, CamadaDrivers.tailAngleDeg(t.toLong(), seed, personality, 2, true), 0f)
            assertEquals(0f, CamadaDrivers.earAngleDeg(t.toLong(), seed, personality, 1, true), 0f)
        }
    }
}
