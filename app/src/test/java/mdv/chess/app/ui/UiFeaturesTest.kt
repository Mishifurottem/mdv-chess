package mdv.chess.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UiFeaturesTest {

    @Test
    fun `el laboratorio esta oculto temporalmente`() {
        assertFalse(UiFeatures.LABORATORY_ENABLED)
        assertEquals(listOf("Partidas", "Posiciones", "Gatos"), UiFeatures.libraryTabs())
    }

    @Test
    fun `al reactivarlo vuelve la pestana`() {
        val tabs = UiFeatures.libraryTabs(laboratoryEnabled = true)
        assertEquals(listOf("Partidas", "Posiciones", "Gatos", "Laboratorio"), tabs)
        assertTrue("Laboratorio" in tabs)
    }
}
