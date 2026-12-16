package mdv.chess.app.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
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

    // Celebraciones experimentales con patrón de vibración.
    fun celebrateMate() = vibrate(longArrayOf(0, 60, 40, 60, 40, 140))

    fun celebratePromotion() = vibrate(longArrayOf(0, 40, 30, 90))

    fun celebrateBrilliant() = vibrate(longArrayOf(0, 30, 20, 30, 20, 30, 20, 130))

    private fun vibrate(pattern: LongArray) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val vibrator = view.context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
            if (!vibrator.hasVibrator()) return
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        }
    }

    private fun perform(type: Int) {
        if (enabled) view.performHapticFeedback(type)
    }
}

@Composable
fun rememberHaptics(enabled: Boolean): MdvHaptics {
    val view = LocalView.current
    return remember(view, enabled) { MdvHaptics(view, enabled) }
}
