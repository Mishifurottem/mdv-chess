package mdv.chess.app.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class PlantAssignmentTest {

    @Test
    fun `cada modulo tiene una planta distinta y estable`() {
        val firstCycle = (0 until 5).map { plantForSection(it) }
        assertEquals(PlantKind.entries.toSet(), firstCycle.toSet())
        assertEquals(firstCycle, (5 until 10).map { plantForSection(it) })
    }

    @Test
    fun `los indices negativos tambien mapean`() {
        assertEquals(plantForSection(4), plantForSection(-1))
    }
}
