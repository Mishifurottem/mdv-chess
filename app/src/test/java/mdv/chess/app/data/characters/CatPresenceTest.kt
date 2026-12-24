package mdv.chess.app.data.characters

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Mapeo puro emoción → reacción y evento → texto, con frecuencia acotada. */
class CatPresenceTest {

    @Test
    fun `cada emocion tiene reaccion con cuatro canales`() {
        val pairs = mutableSetOf<Pair<CatPose, CatAura>>()
        CatEmotion.entries.forEach { emotion ->
            val reaction = reactionFor(emotion)
            assertTrue("${emotion.wire}: línea vacía", reaction.line.isNotBlank())
            assertTrue("${emotion.wire}: texto largo", reaction.line.length <= 64)
            assertTrue("${emotion.wire}: sin sonido", reaction.sound.name.isNotBlank())
            assertTrue("${emotion.wire}: pose/aura repetida", pairs.add(reaction.pose to reaction.aura))
        }
        assertEquals(CatEmotion.entries.size, pairs.size)
    }

    @Test
    fun `el mapeo es determinista`() {
        CatEmotion.entries.forEach { emotion ->
            assertEquals(reactionFor(emotion), reactionFor(emotion))
        }
    }

    @Test
    fun `cada evento tiene frase propia y corta`() {
        // Algunos eventos comparten trigger (MATE/CHECK, PROMOTION/STRONG_MOVE, BOT_MISTAKE/MISTAKE).
        val uniqueTriggers = CatMatchEvent.entries.map { it.trigger }.distinct()
        val lines = uniqueTriggers.map { trigger ->
            CatDialogueCatalog.get("rulo", trigger).firstOrNull() ?: ""
        }
        assertEquals("frases repetidas", lines.size, lines.toSet().size)
        lines.forEach {
            assertTrue(it.isNotBlank())
            assertTrue("frase larga: $it", it.length <= 120)
        }
        assertNotEquals(lineFor("rulo", CatMatchEvent.MATE), lineFor("rulo", CatMatchEvent.CAPTURE))
    }

    @Test
    fun `el director acota la frecuencia y se puede reiniciar`() {
        val director = MatchReactionDirector(cooldownMs = 4_000)
        assertNotNull(director.reaction(CatMatchEvent.CAPTURE, CatEmotion.HAPPY, "rulo", nowMs = 0))
        assertNull(director.reaction(CatMatchEvent.CHECK, CatEmotion.FOCUSED, "rulo", nowMs = 3_999))
        assertNotNull(director.reaction(CatMatchEvent.CHECK, CatEmotion.FOCUSED, "rulo", nowMs = 4_000))
        assertNull(director.reaction(CatMatchEvent.MATE, CatEmotion.EXCITED, "rulo", nowMs = 7_999))
        director.reset()
        assertNotNull(director.reaction(CatMatchEvent.MATE, CatEmotion.EXCITED, "rulo", nowMs = 8_000))
    }

    @Test
    fun `la reaccion de partida conserva la emocion y usa la frase del evento`() {
        val reaction = MatchReactionDirector(cooldownMs = 0)
            .reaction(CatMatchEvent.PROMOTION, CatEmotion.EXCITED, "rulo", nowMs = 1)
        assertNotNull(reaction)
        assertEquals(reactionFor(CatEmotion.EXCITED).pose, reaction!!.pose)
        assertTrue(reaction.line in CatDialogueCatalog.get("rulo", CatMatchEvent.PROMOTION.trigger))
    }
}
