package mdv.chess.app.ui.motion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/** Tokens de movimiento: cuantización stop-motion y oscilación determinista. */
class MdvMotionTest {

    @Test
    fun `cuantiza a doce pasos por segundo`() {
        assertEquals(0f, MdvMotion.quantize(0f), 0.0001f)
        assertEquals(0f, MdvMotion.quantize(0.07f), 0.0001f)
        assertEquals(1f / 12f, MdvMotion.quantize(0.09f), 0.0001f)
        assertEquals(11f / 12f, MdvMotion.quantize(0.99f), 0.0001f)
    }

    @Test
    fun `oscilacion acotada y determinista`() {
        val quarter = MdvMotion.sway(0.25f, amplitude = 2f)
        assertEquals(2f, quarter, 0.0001f)
        assertEquals(0f, MdvMotion.sway(0f, amplitude = 2f), 0.0001f)
        assertEquals(quarter, MdvMotion.sway(0.25f, amplitude = 2f), 0f)
        assertTrue(abs(MdvMotion.sway(0.37f, amplitude = 3f)) <= 3f)
    }

    @Test
    fun `el movimiento se apaga por sistema, congelado o preview`() {
        assertTrue(MdvMotion.motionEnabled(enabled = true, systemScale = 1f))
        assertFalse(MdvMotion.motionEnabled(enabled = true, systemScale = 0f))
        assertFalse(MdvMotion.motionEnabled(enabled = true, systemScale = 1f, frozen = true))
        assertFalse(MdvMotion.motionEnabled(enabled = false, systemScale = 1f))
        assertFalse(MdvMotion.motionEnabled(enabled = true, systemScale = 1f, inspection = true))
    }
}
