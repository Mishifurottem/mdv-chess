package mdv.chess.app.ui.cats.render

import mdv.chess.app.ui.cats.character.PersonalityArchetype
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatRigMathTest {

    @Test
    fun `la cabeza esta acotada en todos los arquetipos`() {
        for (archetype in PersonalityArchetype.entries) {
            for (breath in listOf(-1f, 0f, 1f)) {
                for (saccade in listOf(-1f, 0f, 1f)) {
                    for (event in listOf(0f, 0.5f, 1f)) {
                        val tilt = CatRigMath.headTiltDeg(breath, saccade, event, archetype)
                        assertTrue("$archetype $tilt", tilt in -CatRigMath.MAX_HEAD_TILT_DEG..CatRigMath.MAX_HEAD_TILT_DEG)
                        assertTrue(tilt.isFinite())
                    }
                }
            }
        }
    }

    @Test
    fun `un evento inclina mas que el reposo`() {
        val calm = CatRigMath.headTiltDeg(0f, 0f, 0f, PersonalityArchetype.CALM)
        val event = CatRigMath.headTiltDeg(0f, 0f, 1f, PersonalityArchetype.CALM)
        assertTrue(event > calm)
    }

    @Test
    fun `las orejas se acotan`() {
        for (ear in 0..1) {
            val angle = CatRigMath.earAngleDeg(ear, idle = 50f, event = 1f)
            assertTrue(angle in -CatRigMath.MAX_EAR_DEG..CatRigMath.MAX_EAR_DEG)
        }
    }

    @Test
    fun `pupila y bigotes se acotan`() {
        assertEquals(CatRigMath.MAX_PUPIL, CatRigMath.pupilOffsetX(9f), 0.0001f)
        assertEquals(-CatRigMath.MAX_PUPIL, CatRigMath.pupilOffsetX(-9f), 0.0001f)
        assertTrue(CatRigMath.pupilScale(0f, 1f) in 0.8f..1.15f)
        assertTrue(CatRigMath.pupilScale(1f, 0f) in 0.8f..1.15f)
        assertEquals(CatRigMath.MAX_WHISKER_LAG, CatRigMath.whiskerLag(-99f), 0.0001f)
    }

    @Test
    fun `la cola propaga y se acota`() {
        for (segment in 0..3) {
            val angle = CatRigMath.tailSegmentDeg(idle = 40f, event = 1f, segment = segment)
            assertTrue(angle in -CatRigMath.MAX_TAIL_SEGMENT_DEG..CatRigMath.MAX_TAIL_SEGMENT_DEG)
        }
    }

    @Test
    fun `el cuerpo respira alrededor de uno`() {
        assertEquals(1f, CatRigMath.bodyScaleX(0f), 0.0001f)
        assertEquals(1f, CatRigMath.bodyScaleY(0f, 0f), 0.0001f)
        assertTrue(CatRigMath.bodyScaleY(1f, 1f) > 1f)
        assertTrue(CatRigMath.bodyScaleY(-1f, 0f) < 1f)
    }
}
