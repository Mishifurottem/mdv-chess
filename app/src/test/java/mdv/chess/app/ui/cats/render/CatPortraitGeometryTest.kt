package mdv.chess.app.ui.cats.render

import org.junit.Assert.assertEquals
import org.junit.Test

class CatPortraitGeometryTest {

    @Test
    fun `la escala es uniforme y usa el lado menor`() {
        assertEquals(1f, portraitScale(200f, 100f), 0.0001f)
        assertEquals(1f, portraitScale(100f, 200f), 0.0001f)
        assertEquals(0.5f, portraitScale(50f, 50f), 0.0001f)
    }

    @Test
    fun `el retrato se centra con letterbox`() {
        assertEquals(50f, portraitOffsetX(200f, 100f), 0.0001f)
        assertEquals(0f, portraitOffsetY(200f, 100f), 0.0001f)
        assertEquals(0f, portraitOffsetX(100f, 200f), 0.0001f)
        assertEquals(50f, portraitOffsetY(100f, 200f), 0.0001f)
    }

    @Test
    fun `tamano cero no produce NaN`() {
        assertEquals(0f, portraitScale(0f, 0f), 0.0001f)
        assertEquals(0f, portraitOffsetX(0f, 0f), 0.0001f)
        assertEquals(0f, portraitOffsetY(0f, 0f), 0.0001f)
    }
}
