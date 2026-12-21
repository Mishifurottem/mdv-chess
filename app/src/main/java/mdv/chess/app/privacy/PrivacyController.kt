package mdv.chess.app.privacy

/**
 * Estado de privacidad del APK: **única fuente de verdad**.
 *
 * Los valores por defecto son los invariantes del proyecto (D-011): sin red,
 * sin telemetría, sin analítica, sin publicidad y sin respaldo del sistema.
 * Un cambio que active cualquiera de ellos debe rechazarse en revisión.
 */
data class PrivacyState(
    val networkAllowed: Boolean = false,
    val telemetryEnabled: Boolean = false,
    val analyticsEnabled: Boolean = false,
    val systemBackupEnabled: Boolean = false,
    val advertisingIdUsed: Boolean = false,
    val permissions: Set<String> = setOf(VIBRATE),
) {
    companion object {
        const val VIBRATE = "android.permission.VIBRATE"
    }
}

/** Consultas de privacidad que usa el resto de la app. */
interface PrivacyController {
    val state: PrivacyState

    fun canUseNetwork(): Boolean = state.networkAllowed
    fun canCollectTelemetry(): Boolean = state.telemetryEnabled
    fun canShowAds(): Boolean = false
}

/** Implementación local: todo apagado; no consulta servicios ni red. */
object LocalPrivacyController : PrivacyController {
    override val state: PrivacyState = PrivacyState()
}
