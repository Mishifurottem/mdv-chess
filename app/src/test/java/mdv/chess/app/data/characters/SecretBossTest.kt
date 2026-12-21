package mdv.chess.app.data.characters

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SecretBossTest {

    private val perfect = SecretBoss.Stats(
        validGames = SecretBoss.MIN_VALID_GAMES,
        bestStreak = SecretBoss.MIN_STREAK,
        averageCentipawnLoss = SecretBoss.MAX_ACPL,
        sessionsPlayed = SecretBoss.MIN_SESSIONS,
    )

    @Test
    fun `nunca aparece en la primera sesion`() {
        val first = perfect.copy(sessionsPlayed = 1)
        assertFalse(SecretBoss.canAppear(first))
        assertEquals("Nunca en la primera sesión", SecretBoss.blockingReason(first))
    }

    @Test
    fun `cumpliendo todos los umbrales aparece`() {
        assertTrue(SecretBoss.canAppear(perfect))
        assertNull(SecretBoss.blockingReason(perfect))
    }

    @Test
    fun `cada umbral bloquea por separado`() {
        assertFalse(SecretBoss.canAppear(perfect.copy(validGames = SecretBoss.MIN_VALID_GAMES - 1)))
        assertFalse(SecretBoss.canAppear(perfect.copy(bestStreak = SecretBoss.MIN_STREAK - 1)))
        assertFalse(SecretBoss.canAppear(perfect.copy(averageCentipawnLoss = SecretBoss.MAX_ACPL + 1)))
    }

    @Test
    fun `un jefe ya derrotado no vuelve a aparecer`() {
        assertFalse(SecretBoss.canAppear(perfect.copy(defeated = true)))
    }

    @Test
    fun `el jefe no esta en el roster normal`() {
        assertNull(CatRoster.byId(SecretBoss.ID))
        assertTrue(CatRoster.all.none { it.name == SecretBoss.NAME })
    }
}
