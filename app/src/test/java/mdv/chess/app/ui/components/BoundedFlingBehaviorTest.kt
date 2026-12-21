package mdv.chess.app.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.abs

class BoundedFlingBehaviorTest {

    @Test
    fun `un fling corto conserva su velocidad`() {
        assertEquals(1200f, cappedFlingVelocity(1200f, 300f, 900f))
    }

    @Test
    fun `un fling rapido se recorta a la distancia maxima`() {
        val capped = cappedFlingVelocity(9000f, 4500f, 900f)
        assertEquals(1800f, capped, 0.01f)
        assertEquals(900f, 4500f * (capped / 9000f), 0.01f)
    }

    @Test
    fun `el recorte conserva el sentido negativo`() {
        val capped = cappedFlingVelocity(-9000f, -4500f, 900f)
        assertEquals(-1800f, capped, 0.01f)
        assertEquals(900f, abs(-4500f) * (abs(capped) / 9000f), 0.01f)
    }

    @Test
    fun `sin distancia o sin tope no se recorta`() {
        assertEquals(500f, cappedFlingVelocity(500f, 0f, 900f))
        assertEquals(500f, cappedFlingVelocity(500f, 200f, 0f))
    }
}
