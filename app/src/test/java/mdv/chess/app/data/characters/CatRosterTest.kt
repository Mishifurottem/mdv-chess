package mdv.chess.app.data.characters

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatRosterTest {

    @Test
    fun `hay 11 gatos base con ids y nombres unicos`() {
        assertEquals(11, CatRoster.all.size)
        assertEquals(listOf(
            "rulo", "chismoso", "noctis", "cheto", "tamal",
            "rubico", "tostada", "copito", "turbo", "sardina", "mopa",
        ), CatRoster.all.map { it.id })
        assertEquals(11, CatRoster.all.map { it.name }.toSet().size)
    }

    @Test
    fun `cada perilla esta en rango y el suelo tactico es explicito`() {
        CatRoster.all.forEach { cat ->
            CatStateRepository.KNOBS.forEach { knob ->
                val value = when (knob) {
                    "aggression" -> cat.knobs.aggression
                    "precision" -> cat.knobs.precision
                    "patience" -> cat.knobs.patience
                    "playfulness" -> cat.knobs.playfulness
                    else -> cat.knobs.empathy
                }
                assertTrue("${cat.name}.$knob", value in 0..100)
            }
            assertTrue("${cat.name} floor", cat.tacticalFloor in 0..100)
            assertTrue("${cat.name} precision efectiva", cat.effectivePrecision >= cat.tacticalFloor)
        }
    }

    @Test
    fun `el estilo de juego queda acotado`() {
        CatRoster.all.forEach { cat ->
            val style = cat.playStyle()
            assertTrue(style.depthBias in -2..2)
            assertTrue(style.timeBudgetFactor in 0.5f..1.5f)
            assertTrue(style.blunderRisk in 0f..1f)
            assertTrue(style.aggressionBonusCp in -100..100)
        }
    }

    @Test
    fun `el suelo tactico no se puede perforar con perillas bajas`() {
        val floored = CatProfile(
            id = "prueba",
            name = "Prueba",
            knobs = CatKnobs(0, 0, 0, 0, 0),
            tacticalFloor = 80,
            baseEmotion = CatEmotion.CALM,
            specialty = "test",
            description = "test",
        )
        assertEquals(80, floored.effectivePrecision)
        // (100-80)/100 * (0.5 + 0/200) = 0.1 como máximo
        assertTrue(floored.playStyle().blunderRisk <= 0.1f)
    }

    @Test
    fun `byId encuentra y devuelve null para desconocidos`() {
        assertEquals("Noctis", CatRoster.byId("noctis")!!.name)
        assertEquals(null, CatRoster.byId("no-existe"))
    }
}
