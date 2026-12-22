package mdv.chess.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Reglas de selección y migración de temas: default White Botanical, pareja
 * botánica principal y conservación de los temas heredados.
 */
class ThemePolicyTest {

    @Test
    fun `familia de cada clave`() {
        assertEquals(ThemeFamily.BOTANICAL, ThemePolicy.familyOf("botanical"))
        assertEquals(ThemeFamily.CUSTOM, ThemePolicy.familyOf("custom_hud"))
        assertEquals(ThemeFamily.LEGACY, ThemePolicy.familyOf("mdv_terminal"))
        assertEquals(ThemeFamily.LEGACY, ThemePolicy.familyOf("gothic_mate"))
    }

    @Test
    fun `eleccion principal solo para botanico`() {
        assertEquals(PrimaryThemeChoice.SYSTEM, ThemePolicy.primaryChoice("botanical", 0))
        assertEquals(PrimaryThemeChoice.WHITE, ThemePolicy.primaryChoice("botanical", 1))
        assertEquals(PrimaryThemeChoice.DARK, ThemePolicy.primaryChoice("botanical", 2))
        // Gótico no aplica a botánico: se presenta como oscuro.
        assertEquals(PrimaryThemeChoice.DARK, ThemePolicy.primaryChoice("botanical", 3))
        assertNull(ThemePolicy.primaryChoice("mdv_terminal", 2))
        assertNull(ThemePolicy.primaryChoice("custom_hud", 1))
    }

    @Test
    fun `modo oscuro efectivo`() {
        assertTrue(ThemePolicy.effectiveDark(themeMode = 0, systemDark = true))
        assertFalse(ThemePolicy.effectiveDark(themeMode = 0, systemDark = false))
        assertFalse(ThemePolicy.effectiveDark(themeMode = 1, systemDark = true))
        assertTrue(ThemePolicy.effectiveDark(themeMode = 2, systemDark = false))
        assertTrue(ThemePolicy.effectiveDark(themeMode = 3, systemDark = false))
    }

    @Test
    fun `instalacion nueva resuelve White Botanical`() {
        assertEquals(ThemeResolution("botanical", 1), ThemePolicy.resolveInitial(null, null))
    }

    @Test
    fun `un tema heredado guardado se conserva`() {
        assertEquals(ThemeResolution("mdv_terminal", 2), ThemePolicy.resolveInitial("mdv_terminal", 2))
        assertEquals(ThemeResolution("gothic_mate", 0), ThemePolicy.resolveInitial("gothic_mate", null))
    }

    @Test
    fun `botanico sin modo o con modo cero conserva la apariencia clara`() {
        assertEquals(ThemeResolution("botanical", 1), ThemePolicy.resolveInitial("botanical", null))
        assertEquals(ThemeResolution("botanical", 1), ThemePolicy.resolveInitial("botanical", 0))
    }

    @Test
    fun `botanico oscuro y gotico`() {
        assertEquals(ThemeResolution("botanical", 2), ThemePolicy.resolveInitial("botanical", 2))
        assertEquals(ThemeResolution("botanical", 2), ThemePolicy.resolveInitial("botanical", 3))
        assertEquals(ThemeResolution("botanical", 1), ThemePolicy.resolveInitial("botanical", 1))
    }

    @Test
    fun `aplicar una opcion principal siempre vuelve a botanico`() {
        assertEquals(ThemeResolution("botanical", 0), ThemePolicy.applyPrimary(PrimaryThemeChoice.SYSTEM))
        assertEquals(ThemeResolution("botanical", 1), ThemePolicy.applyPrimary(PrimaryThemeChoice.WHITE))
        assertEquals(ThemeResolution("botanical", 2), ThemePolicy.applyPrimary(PrimaryThemeChoice.DARK))
    }
}
