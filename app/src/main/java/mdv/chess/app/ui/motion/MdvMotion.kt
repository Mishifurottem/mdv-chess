package mdv.chess.app.ui.motion

import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

/**
 * Tokens de movimiento de MDV (ver `docs/rework/MOTION.md`).
 *
 * Reglas: el feedback interactivo dura menos de 100 ms–220 ms; el ambiente vive
 * en ciclos de 8–20 s y se cuantiza a 12 fps para el efecto stop-motion.
 */
object MdvMotion {

    const val INSTANT = 80
    const val FAST = 140
    const val BASE = 220
    const val SLOW = 380
    const val REVEAL = 520
    const val AMBIENT_CYCLE_MS = 10_000
    const val QUANTUM = 1f / 12f

    val Standard: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val Emphasized: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

    /** Cuantiza el tiempo al paso de stop-motion (12 fps). */
    fun quantize(t: Float): Float = floor(t / QUANTUM) * QUANTUM

    /** Oscilación determinista y acotada: fase 0..1, amplitud en el eje pedido. */
    fun sway(phase: Float, offset: Float = 0f, amplitude: Float = 1f): Float =
        sin((phase + offset) * 2f * PI.toFloat()) * amplitude
}

/**
 * ¿Se permite animar? Combina la preferencia de la pantalla, la escala de
 * animación del sistema (0 = movimiento reducido / modo congelado de QA) y la
 * inspección de previews.
 */
@Composable
fun rememberMdvMotionEnabled(enabled: Boolean = true): Boolean {
    val context = LocalContext.current
    val inspection = LocalInspectionMode.current
    val scale = remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
    }
    return enabled && !inspection && scale > 0f
}
