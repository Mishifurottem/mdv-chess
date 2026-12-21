package mdv.chess.app.privacy

/** Aviso local que la app podría mostrar; nunca sale del dispositivo. */
data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val channel: Channel = Channel.GENERAL,
) {
    enum class Channel { GENERAL, CAT_EVENTS }
}

/**
 * Entrega de avisos opcionales.
 *
 * La implementación por defecto es silenciosa: no pide `POST_NOTIFICATIONS`
 * (API 33+) ni toca APIs de Android, así el APK no gana permisos. Una
 * implementación con notificaciones del sistema sería otro módulo y el permiso
 * seguiría siendo opcional.
 */
interface NotificationDispatcher {
    /** `true` si el aviso se mostró; `false` = modo degradado silencioso. */
    fun dispatch(notification: AppNotification): Boolean
}

/** Sin canal de notificaciones: degrada a silencio sin pedir permisos. */
object SilentNotificationDispatcher : NotificationDispatcher {
    override fun dispatch(notification: AppNotification): Boolean = false
}
