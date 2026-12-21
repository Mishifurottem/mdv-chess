package mdv.chess.app.privacy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrivacyControllerTest {

    @Test
    fun `el estado por defecto no permite nada`() {
        val state = PrivacyState()
        assertFalse(state.networkAllowed)
        assertFalse(state.telemetryEnabled)
        assertFalse(state.analyticsEnabled)
        assertFalse(state.systemBackupEnabled)
        assertFalse(state.advertisingIdUsed)
        assertEquals(setOf(PrivacyState.VIBRATE), state.permissions)
    }

    @Test
    fun `el controlador local nunca habilita red, telemetria ni anuncios`() {
        val controller = LocalPrivacyController
        assertFalse(controller.canUseNetwork())
        assertFalse(controller.canCollectTelemetry())
        assertFalse(controller.canShowAds())
    }

    @Test
    fun `el dispatcher por defecto degrada a silencio sin pedir permisos`() {
        val notification = AppNotification("id", "título", "cuerpo", AppNotification.Channel.CAT_EVENTS)
        assertFalse(SilentNotificationDispatcher.dispatch(notification))
    }

    @Test
    fun `un estado alterado se refleja en las consultas`() {
        val controller = object : PrivacyController {
            override val state = PrivacyState(networkAllowed = true, telemetryEnabled = true)
        }
        assertTrue(controller.canUseNetwork())
        assertTrue(controller.canCollectTelemetry())
        // La publicidad no depende del estado: siempre false.
        assertFalse(controller.canShowAds())
    }
}
