package mdv.chess.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

/**
 * Contraste WCAG de los tokens botánicos. Falla si un rol de texto baja de AA.
 * Los bordes (`outline`) son formas, no texto: no se exigen aquí.
 */
class BotanicalTokensTest {

    private fun contrast(a: Color, b: Color): Float {
        val la = a.luminance()
        val lb = b.luminance()
        return (max(la, lb) + 0.05f) / (min(la, lb) + 0.05f)
    }

    private fun assertContrast(name: String, fg: Color, bg: Color, min: Float) {
        val ratio = contrast(fg, bg)
        assertTrue("$name: $ratio < $min", ratio >= min)
    }

    @Test
    fun `Dark Botanical cumple AA en todos los roles de texto`() {
        val p = DarkBotanicalPalette
        assertContrast("text/bg", p.text, p.background, 7f)
        assertContrast("text/surface", p.text, p.surface, 7f)
        assertContrast("muted/bg", p.textMuted, p.background, 4.5f)
        assertContrast("leaf/bg", p.leaf, p.background, 4.5f)
        assertContrast("crystal/bg", p.crystal, p.background, 4.5f)
        assertContrast("error/bg", p.error, p.background, 4.5f)
        assertContrast("onLeaf/leaf", p.onLeaf, p.leaf, 4.5f)
    }

    @Test
    fun `White Botanical cumple AA en todos los roles de texto`() {
        val p = WhiteBotanicalPalette
        assertContrast("text/bg", p.text, p.background, 7f)
        assertContrast("text/surface", p.text, p.surface, 7f)
        assertContrast("muted/bg", p.textMuted, p.background, 4.5f)
        assertContrast("leaf/bg", p.leaf, p.background, 4.5f)
        assertContrast("crystal/bg", p.crystal, p.background, 4.5f)
        assertContrast("error/bg", p.error, p.background, 4.5f)
        assertContrast("onLeaf/leaf", p.onLeaf, p.leaf, 4.5f)
    }

    @Test
    fun `el esquema Material usa los roles botanicos`() {
        val dark = DarkBotanicalPalette.toColorScheme(dark = true)
        assertEquals(DarkBotanicalPalette.background, dark.background)
        assertEquals(DarkBotanicalPalette.leaf, dark.primary)
        assertEquals(DarkBotanicalPalette.text, dark.onBackground)

        val white = WhiteBotanicalPalette.toColorScheme(dark = false)
        assertEquals(WhiteBotanicalPalette.background, white.background)
        assertEquals(WhiteBotanicalPalette.leaf, white.primary)
        assertEquals(WhiteBotanicalPalette.text, white.onBackground)
    }
}
