package mdv.chess.app.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BotLevelsTest {

    @Test
    fun limitsGrowWithLevel() {
        val easy = BotLevels.limits(1)
        val hard = BotLevels.limits(13)
        assertTrue("La profundidad no crece", hard.depth!! > easy.depth!!)
        assertTrue("El tiempo no crece", hard.timeMs!! > easy.timeMs!!)
    }

    @Test
    fun limitsAreClamped() {
        assertEquals(BotLevels.limits(1), BotLevels.limits(-5))
        assertEquals(BotLevels.limits(13), BotLevels.limits(99))
    }

    @Test
    fun labelsCoverEveryLevel() {
        (BotLevels.MIN..BotLevels.MAX).forEach { level ->
            assertTrue("Etiqueta vacía en $level", BotLevels.label(level).isNotBlank())
        }
        assertEquals("Principiante", BotLevels.label(1))
        assertEquals("Experto", BotLevels.label(13))
    }
}
