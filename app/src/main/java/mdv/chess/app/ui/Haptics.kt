package mdv.chess.app.ui

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

/**
 * Háptica de la app: tipos concretos y bien soportados, con respeto al ajuste
 * del usuario. Requiere el permiso VIBRATE en el manifiesto.
 */
class MdvHaptics(private val view: View, private val enabled: Boolean) {

    fun move() = perform(HapticFeedbackConstants.CLOCK_TICK)

    fun select() = perform(HapticFeedbackConstants.KEYBOARD_TAP)

    fun success() = perform(
        if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.LONG_PRESS,
    )

    fun error() = perform(
        if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS,
    )

    private fun perform(type: Int) {
        if (enabled) view.performHapticFeedback(type)
    }
}

@Composable
fun rememberHaptics(enabled: Boolean): MdvHaptics {
    val view = LocalView.current
    return remember(view, enabled) { MdvHaptics(view, enabled) }
}
