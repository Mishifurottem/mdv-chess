package mdv.chess.app.ui.cats.character

import mdv.chess.app.data.characters.CatRoster
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CatPersonalityTest {

    @Test
    fun `los 11 gatos tienen arquetipo`() {
        assertEquals(CatRoster.all.map { it.id }.toSet(), CatPersonalities.Assignment.keys)
        CatRoster.all.forEach { CatPersonalities.of(it.id) }
    }

    @Test
    fun `se usan los cuatro arquetipos`() {
        assertEquals(
            PersonalityArchetype.entries.toSet(),
            CatPersonalities.Assignment.values.toSet(),
        )
    }

    @Test
    fun `cada arquetipo tiene al menos tres comportamientos con peso`() {
        CatPersonalities.ByArchetype.values.forEach { profile ->
            val positive = BehaviorKind.V1.count { profile.weight(it) > 0f }
            assertTrue("${profile.archetype}: $positive", positive >= 3)
        }
    }

    @Test
    fun `los pesos y el tempo estan acotados`() {
        CatPersonalities.ByArchetype.values.forEach { profile ->
            assertTrue(profile.breathScale in 0.8f..1.3f)
            assertTrue(profile.tailSpeed in 0.7f..1.4f)
            assertTrue(profile.blinkScale in 0.8f..1.3f)
            assertTrue(profile.energy in 0f..1f)
            profile.weights.values.forEach {
                assertTrue(it in 0.2f..2.0f)
                assertTrue(it.isFinite())
            }
        }
    }

    @Test
    fun `el mismo gato devuelve siempre el mismo perfil`() {
        assertEquals(CatPersonalities.of("rulo"), CatPersonalities.of("rulo"))
        assertNotEquals(CatPersonalities.of("rulo"), CatPersonalities.of("noctis"))
    }

    @Test
    fun `un peso fuera de rango falla`() {
        assertThrows(IllegalArgumentException::class.java) {
            CatPersonality(
                archetype = PersonalityArchetype.CALM,
                weights = BehaviorKind.V1.associateWith { 3f },
                breathScale = 1f,
                tailSpeed = 1f,
                blinkScale = 1f,
                energy = 0.5f,
            )
        }
    }
}
