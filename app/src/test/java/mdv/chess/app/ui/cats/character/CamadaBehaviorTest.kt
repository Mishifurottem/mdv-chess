package mdv.chess.app.ui.cats.character

import mdv.chess.app.data.characters.CatEmotion
import mdv.chess.app.ui.cats.model.CamadaPerformanceTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CamadaBehaviorTest {

    private val seed = CamadaDrivers.hash(3, 9)
    private val personality = CatPersonalities.of("rulo")

    private fun plan(
        mood: CatEmotion = CatEmotion.HAPPY,
        tier: CamadaPerformanceTier = CamadaPerformanceTier.HIGH,
        horizon: Long = CamadaBehavior.HORIZON_MS,
        profile: CatPersonality = personality,
        s: Int = seed,
    ) = CamadaBehavior.plan(s, profile, mood, tier, horizon)

    @Test
    fun `tier LOW no programa eventos`() {
        assertTrue(plan(tier = CamadaPerformanceTier.LOW).events.isEmpty())
    }

    @Test
    fun `MID y HIGH usan el pool v1`() {
        listOf(CamadaPerformanceTier.MID, CamadaPerformanceTier.HIGH).forEach { tier ->
            val events = plan(tier = tier).events
            assertTrue(events.isNotEmpty())
            assertTrue(events.all { it.kind in BehaviorKind.V1 })
        }
    }

    @Test
    fun `el plan es determinista y esta ordenado`() {
        assertEquals(plan(), plan())
        val events = plan().events
        assertTrue(events.zipWithNext().all { (a, b) -> a.endMs <= b.startMs })
        assertTrue(events.zipWithNext().all { (_, b) -> b.startMs >= 0 })
    }

    @Test
    fun `hay un gap entre eventos`() {
        plan().events.zipWithNext().forEach { (a, b) ->
            assertTrue("gap ${b.startMs - a.endMs}", b.startMs - a.endMs >= 400L)
        }
    }

    @Test
    fun `duraciones e intensidades estan acotadas`() {
        plan().events.forEach { event ->
            val (min, max) = when (event.kind) {
                BehaviorKind.EAR_TWITCH -> 120 to 220
                BehaviorKind.HEAD_TILT -> 400 to 700
                BehaviorKind.SLOW_BLINK -> 500 to 800
                BehaviorKind.TAIL_FLICK -> 350 to 600
            }
            assertTrue(event.durationMs in min..max)
            assertTrue(event.intensity in 0f..1f)
        }
    }

    @Test
    fun `el horizonte corta el plan`() {
        assertTrue(plan(horizon = 0).events.isEmpty())
        assertTrue(plan(horizon = 5_000).events.all { it.startMs < 5_000 })
    }

    @Test
    fun `un horizonte gigante se acota`() {
        val events = plan(horizon = Long.MAX_VALUE).events
        assertTrue(events.isNotEmpty())
        assertTrue(events.all { it.startMs < CamadaBehavior.MAX_HORIZON_MS })
    }

    @Test
    fun `evaluate con tiempo extremo no rompe`() {
        val out = FloatArray(BehaviorKind.entries.size)
        CamadaBehavior.evaluate(plan(), Long.MAX_VALUE, out)
        assertTrue(out.all { it == 0f })
    }

    @Test
    fun `la mezcla explicita respeta el peso`() {
        assertEquals(2f, CamadaBehavior.blend(2f, 8f, 0f), 0f)
        assertEquals(8f, CamadaBehavior.blend(2f, 8f, 1f), 0f)
        assertEquals(5f, CamadaBehavior.blend(2f, 8f, 0.5f), 0f)
        assertEquals(2f, CamadaBehavior.blend(2f, 8f, -1f), 0f)
        assertEquals(8f, CamadaBehavior.blend(2f, 8f, 2f), 0f)
    }

    @Test
    fun `la anti repeticion baja el peso`() {
        val kind = BehaviorKind.TAIL_FLICK
        val base = CamadaBehavior.weightOf(kind, personality, CatEmotion.HAPPY)
        val repeated = CamadaBehavior.weightOf(kind, personality, CatEmotion.HAPPY, last = kind)
        assertEquals(base * 0.2f, repeated, 0.0001f)
    }

    @Test
    fun `el animo cambia la distribucion`() {
        fun tailFlicks(mood: CatEmotion): Int = (0 until 20).sumOf { s ->
            CamadaBehavior.plan(CamadaDrivers.hash(s, 1), personality, mood, CamadaPerformanceTier.HIGH)
                .events.count { it.kind == BehaviorKind.TAIL_FLICK }
        }
        assertTrue(tailFlicks(CatEmotion.EXCITED) > tailFlicks(CatEmotion.SLEEPY))
    }

    @Test
    fun `cada arquetipo produce al menos tres clases`() {
        CatPersonalities.ByArchetype.values.forEach { profile ->
            val kinds = (0 until 20).flatMap { s ->
                CamadaBehavior.plan(CamadaDrivers.hash(s, 2), profile, CatEmotion.HAPPY, CamadaPerformanceTier.HIGH)
                    .events.map { it.kind }
            }.toSet()
            assertTrue("${profile.archetype}: $kinds", kinds.size >= 3)
        }
    }

    @Test
    fun `la envolvente empieza y termina en cero`() {
        val event = BehaviorEvent(BehaviorKind.HEAD_TILT, 1_000, 500, 0.8f)
        assertEquals(0f, CamadaBehavior.envelope(event, 999), 0f)
        assertEquals(0f, CamadaBehavior.envelope(event, 1_000), 0f)
        assertTrue(CamadaBehavior.envelope(event, 1_250) > 0f)
        assertTrue(CamadaBehavior.envelope(event, 1_250) <= 1f)
        assertEquals(0f, CamadaBehavior.envelope(event, 1_500), 0f)
        assertEquals(0f, CamadaBehavior.envelope(event, 1_501), 0f)
    }

    @Test
    fun `evaluate escribe la envolvente activa y respeta la supresion`() {
        val plan = plan()
        val event = plan.events.first()
        val mid = (event.startMs + event.endMs) / 2
        val out = FloatArray(BehaviorKind.entries.size)
        CamadaBehavior.evaluate(plan, mid, out)
        assertTrue(out.any { it > 0f })
        CamadaBehavior.evaluate(plan, mid, out, suppressed = true)
        assertTrue(out.all { it == 0f })
    }

    @Test
    fun `la prioridad de capas es reveal mayor que reaccion mayor que evento`() {
        assertEquals(BehaviorLayer.REVEAL, CamadaBehavior.winner(true, true, true))
        assertEquals(BehaviorLayer.REACTION, CamadaBehavior.winner(false, true, true))
        assertEquals(BehaviorLayer.MICRO_EVENT, CamadaBehavior.winner(false, false, true))
        assertEquals(BehaviorLayer.IDLE, CamadaBehavior.winner(false, false, false))
    }

    @Test
    fun `el idle cede el peso de la parte tomada`() {
        assertEquals(1f, CamadaBehavior.idleWeight(0f), 0f)
        assertEquals(0.4f, CamadaBehavior.idleWeight(0.6f), 0.0001f)
        assertEquals(0f, CamadaBehavior.idleWeight(2f), 0f)
    }

    @Test
    fun `eventos y planes invalidos fallan`() {
        assertThrows(IllegalArgumentException::class.java) {
            BehaviorEvent(BehaviorKind.EAR_TWITCH, -1, 100, 0.5f)
        }
        assertThrows(IllegalArgumentException::class.java) {
            BehaviorEvent(BehaviorKind.EAR_TWITCH, 0, 0, 0.5f)
        }
        assertThrows(IllegalArgumentException::class.java) {
            BehaviorEvent(BehaviorKind.EAR_TWITCH, 0, 100, 2f)
        }
        val first = BehaviorEvent(BehaviorKind.EAR_TWITCH, 0, 500, 0.5f)
        val overlapping = BehaviorEvent(BehaviorKind.TAIL_FLICK, 400, 500, 0.5f)
        assertThrows(IllegalArgumentException::class.java) {
            CamadaBehaviorPlan(listOf(first, overlapping))
        }
    }
}
