package mdv.chess.app.ui.motion

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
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

    /**
     * Decisión pura de movimiento: se anima solo si la pantalla lo permite, no
     * estamos en preview, la escala del sistema no es cero y no hay congelado
     * de QA. Separada de Compose para poder testearla en JVM.
     */
    fun motionEnabled(
        enabled: Boolean,
        systemScale: Float,
        frozen: Boolean = false,
        inspection: Boolean = false,
    ): Boolean = enabled && !inspection && !frozen && systemScale > 0f

    /**
     * Cuantiza una fase 0..1 de un ciclo al paso stop-motion de 1/12 s:
     * `steps = ciclo en segundos × 12`. Determinista y sin estado.
     */
    fun stopMotionPhase(phase: Float, cycleMs: Int = AMBIENT_CYCLE_MS): Float {
        if (cycleMs <= 0) return 0f
        val steps = cycleMs / 1000f * 12f
        return floor(phase * steps) / steps
    }
}

/** Extra de intent para congelar el movimiento (QA, capturas, uiautomator). */
const val EXTRA_FREEZE_MOTION = "mdv.freeze_motion"

/**
 * Fase 0..1 de un ciclo ambiental (viento, respiración), expuesta como `State`
 * para leerla en fase de dibujo sin recomponer. Con movimiento reducido o
 * congelado no se compone la transición infinita y la fase queda fija.
 */
@Composable
fun rememberAmbientPhase(cycleMs: Int = MdvMotion.AMBIENT_CYCLE_MS): State<Float> {
    val motion = rememberMdvMotionEnabled()
    if (!motion) return remember { mutableStateOf(0f) }
    val transition = rememberInfiniteTransition(label = "mdv-ambient")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "mdv-ambient-phase",
    )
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
    val activity = remember(context) { context.findActivity() }
    val frozen = remember(activity) {
        activity?.intent?.getBooleanExtra(EXTRA_FREEZE_MOTION, false) == true
    }
    return MdvMotion.motionEnabled(enabled, scale, frozen, inspection)
}

/** Sube por los `ContextWrapper` hasta la Activity real (el contexto puede envolverla). */
private fun Context.findActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
