package mdv.chess.app.data.characters

import org.junit.Assert.assertEquals
import org.junit.Test

class EmotionEngineTest {

    @Test
    fun `victoria y derrota cambian el animo`() {
        assertEquals(CatEmotion.HAPPY, EmotionEngine.next(CatEmotion.CALM, CatEvent.GameWon()))
        assertEquals(
            CatEmotion.EXCITED,
            EmotionEngine.next(CatEmotion.CALM, CatEvent.GameWon(brilliant = true)),
        )
        assertEquals(
            CatEmotion.FRUSTRATED,
            EmotionEngine.next(CatEmotion.HAPPY, CatEvent.GameLost(blunder = true)),
        )
        assertEquals(CatEmotion.CALM, EmotionEngine.next(CatEmotion.EXCITED, CatEvent.GameLost()))
    }

    @Test
    fun `las rachas intensifican la emocion de puzzles`() {
        assertEquals(CatEmotion.HAPPY, EmotionEngine.next(CatEmotion.CALM, CatEvent.PuzzleSolved(1)))
        assertEquals(
            CatEmotion.EXCITED,
            EmotionEngine.next(CatEmotion.CALM, CatEvent.PuzzleSolved(EmotionEngine.EXCITED_STREAK)),
        )
        assertEquals(CatEmotion.CALM, EmotionEngine.next(CatEmotion.HAPPY, CatEvent.PuzzleFailed(1)))
        assertEquals(
            CatEmotion.FRUSTRATED,
            EmotionEngine.next(CatEmotion.CALM, CatEvent.PuzzleFailed(EmotionEngine.FRUSTRATED_STREAK)),
        )
    }

    @Test
    fun `una sonda concentra al gato`() {
        assertEquals(CatEmotion.FOCUSED, EmotionEngine.next(CatEmotion.SLEEPY, CatEvent.ProbeTriggered))
    }

    @Test
    fun `el tiempo sin actividad decae y luego duerme`() {
        val happy = CatEmotion.HAPPY
        assertEquals(happy, EmotionEngine.next(happy, CatEvent.Idle(1)))
        assertEquals(CatEmotion.CALM, EmotionEngine.next(happy, CatEvent.Idle(EmotionEngine.DECAY_MINUTES)))
        assertEquals(CatEmotion.SLEEPY, EmotionEngine.next(happy, CatEvent.Idle(EmotionEngine.SLEEPY_IDLE_MINUTES)))
    }

    @Test
    fun `una sesion larga cansa`() {
        assertEquals(
            CatEmotion.SLEEPY,
            EmotionEngine.next(CatEmotion.FOCUSED, CatEvent.LongSession(EmotionEngine.LONG_SESSION_MINUTES)),
        )
        assertEquals(
            CatEmotion.FOCUSED,
            EmotionEngine.next(CatEmotion.FOCUSED, CatEvent.LongSession(1)),
        )
    }

    @Test
    fun `es determinista para todas las combinaciones`() {
        val events = listOf(
            CatEvent.GameWon(), CatEvent.GameWon(true), CatEvent.GameLost(), CatEvent.GameLost(true),
            CatEvent.PuzzleSolved(0), CatEvent.PuzzleSolved(9), CatEvent.PuzzleFailed(0),
            CatEvent.PuzzleFailed(9), CatEvent.ProbeTriggered, CatEvent.Idle(0), CatEvent.Idle(999),
            CatEvent.LongSession(0), CatEvent.LongSession(999),
        )
        CatEmotion.entries.forEach { state ->
            events.forEach { event ->
                val first = EmotionEngine.next(state, event)
                assertEquals(first, EmotionEngine.next(state, event))
            }
        }
    }
}
