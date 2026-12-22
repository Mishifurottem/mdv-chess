package mdv.chess.app.ui.cats.render

import mdv.chess.app.data.characters.CatRoster
import mdv.chess.app.ui.cats.character.CatEyeState
import mdv.chess.app.ui.cats.character.PersonalityArchetype
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatPortraitSpecTest {

    @Test
    fun `los 11 gatos tienen especificacion`() {
        assertEquals(CatRoster.all.map { it.id }.toSet(), CatPortraitSpecs.byId.keys)
    }

    @Test
    fun `el presupuesto de paths se respeta`() {
        assertEquals(12, CatPortraitSpec.FixedPathCount)
        assertEquals(CatPortraitSpec.FixedPathCount, CatPortraitSpec.FixedPathNames.toSet().size)
        CatPortraitSpecs.byId.values.forEach { spec ->
            assertTrue("${spec.catId}: ${spec.pathCount}", spec.pathCount in 1..CatPortraitSpec.MAX_PATH_COUNT)
        }
    }

    @Test
    fun `cada gato tiene una firma de marcas unica`() {
        val signatures = CatPortraitSpecs.byId.values.map { spec ->
            spec.markings.joinToString("|") { it.signature }
        }
        assertEquals(11, signatures.toSet().size)
    }

    @Test
    fun `la postura depende del arquetipo`() {
        assertNotEquals(
            CatPortraitSpecs.poseFor(PersonalityArchetype.ENERGETIC),
            CatPortraitSpecs.poseFor(PersonalityArchetype.SLEEPY),
        )
        assertEquals(
            CatPortraitSpecs.poseFor(PersonalityArchetype.CURIOUS),
            CatPortraitSpecs.poseFor(PersonalityArchetype.CURIOUS),
        )
    }

    @Test
    fun `el detalle se deriva del tamano y no del tier`() {
        assertEquals(PortraitDetail.COMPACT, portraitDetailFor(64f))
        assertEquals(PortraitDetail.STANDARD, portraitDetailFor(112f))
        assertEquals(PortraitDetail.FULLSCREEN, portraitDetailFor(390f))
        assertFalse(PortraitDetail.COMPACT.showWhiskers)
        assertFalse(PortraitDetail.COMPACT.showSecondIrisTone)
        assertTrue(PortraitDetail.STANDARD.showWhiskers)
        assertTrue(PortraitDetail.FULLSCREEN.showFurTufts)
    }

    @Test
    fun `las cuatro posturas son distintas`() {
        assertEquals(
            4,
            PersonalityArchetype.entries.map { CatPortraitSpecs.poseFor(it) }.toSet().size,
        )
    }

    @Test
    fun `las fronteras de detalle son 80 y 200 dp`() {
        assertEquals(PortraitDetail.COMPACT, portraitDetailFor(79.9f))
        assertEquals(PortraitDetail.STANDARD, portraitDetailFor(80f))
        assertEquals(PortraitDetail.STANDARD, portraitDetailFor(199.9f))
        assertEquals(PortraitDetail.FULLSCREEN, portraitDetailFor(200f))
    }

    @Test
    fun `el estado del ojo tiene tres niveles`() {
        assertEquals(CatEyeState.OPEN, eyeStateFor(1f))
        assertEquals(CatEyeState.HALF, eyeStateFor(0.5f))
        assertEquals(CatEyeState.CLOSED, eyeStateFor(0.1f))
    }

    @Test
    fun `ningun parametro produce NaN`() {
        CatPortraitSpecs.byId.values.forEach { spec ->
            spec.markings.forEach {
                assertTrue(it.x.isFinite() && it.y.isFinite() && it.scale.isFinite())
            }
            assertTrue(spec.pose.headTiltBase.isFinite())
            assertTrue(spec.pose.tailCurve.isFinite())
        }
    }
}
