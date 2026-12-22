package mdv.chess.app.ui.cats.character

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CamadaRevealTimelineTest {

    @Test
    fun `las ventanas estan ordenadas y cubren todos los beats`() {
        val windows = CamadaRevealTimeline.windows
        assertEquals(windows.sortedBy { it.startMs }, windows)
        assertEquals(RevealBeat.entries.toSet(), windows.map { it.beat }.toSet())
        assertEquals(0, windows.first().startMs)
        assertEquals(CamadaRevealTimeline.TOTAL_MS, windows.maxOf { it.endMs })
    }

    @Test
    fun `los valores van de cero a uno`() {
        RevealBeat.entries.forEach { beat ->
            val window = CamadaRevealTimeline.window(beat)
            assertEquals(0f, CamadaRevealTimeline.value(beat, window.startMs.toLong()), 0f)
            assertEquals(1f, CamadaRevealTimeline.value(beat, window.endMs.toLong()), 0f)
            assertTrue(CamadaRevealTimeline.value(beat, (window.startMs + window.endMs) / 2L) in 0f..1f)
        }
    }

    @Test
    fun `la anticipacion termina justo antes del pop`() {
        assertEquals(
            CamadaRevealTimeline.window(RevealBeat.POP).startMs,
            CamadaRevealTimeline.window(RevealBeat.ANTICIPATION).endMs,
        )
        assertEquals(1f, CamadaRevealTimeline.value(RevealBeat.ANTICIPATION, 700), 0f)
    }

    @Test
    fun `el pop hace squash y stretch antes de asentarse`() {
        assertEquals(1f, CamadaRevealTimeline.popScale(0), 0f)
        assertEquals(1f, CamadaRevealTimeline.popScale(1_200), 0f)
        val samples = (700..820).map { CamadaRevealTimeline.popScale(it.toLong()) }
        assertTrue("min ${samples.min()}", samples.min() < 1f)
        assertTrue("max ${samples.max()}", samples.max() > 1f)
        samples.forEach { assertTrue(it.isFinite()) }
        assertEquals(1f, CamadaRevealTimeline.popScale(760, reducedMotion = true), 0f)
    }

    @Test
    fun `el ojo se colorea al final del bloom`() {
        assertEquals(0f, CamadaRevealTimeline.eyeColor(650), 0f)
        assertEquals(1f, CamadaRevealTimeline.eyeColor(750), 0f)
        assertTrue(CamadaRevealTimeline.eyeColor(700) in 0f..1f)
    }

    @Test
    fun `movimiento reducido no oscila`() {
        for (t in 0..1_300 step 50) {
            RevealBeat.entries.forEach { beat ->
                val value = CamadaRevealTimeline.value(beat, t.toLong(), reducedMotion = true)
                assertTrue("t=$t beat=$beat value=$value", value == 0f || value == 1f)
            }
        }
    }

    @Test
    fun `el reveal se completa a los 1200 ms`() {
        assertTrue(!CamadaRevealTimeline.isComplete(1_199))
        assertTrue(CamadaRevealTimeline.isComplete(1_200))
    }

    @Test
    fun `una ventana vacia es invalida`() {
        assertThrows(IllegalArgumentException::class.java) {
            BeatWindow(RevealBeat.POP, 100, 100)
        }
    }
}
