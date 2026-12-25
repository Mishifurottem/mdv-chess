package mdv.chess.app.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlin.random.Random
import mdv.chess.app.data.characters.CatEmotion

/**
 * Efectos de sonido locales (offline) empaquetados en `app/src/main/assets/sfx/`
 * como WAV (se usa .ogg si existe). Si falta un archivo, simplemente no suena.
 */
enum class Sfx(val file: String, val volume: Float) {
    PICKUP("sfx/piece_pickup.ogg", 0.55f),
    MOVE("sfx/move.ogg", 0.75f),
    CAPTURE("sfx/capture.ogg", 0.85f),
    CASTLE("sfx/castle.ogg", 0.75f),
    PROMOTE("sfx/promote.ogg", 0.70f),
    CHECK("sfx/check.ogg", 0.65f),
    ILLEGAL("sfx/illegal.ogg", 0.60f),
    WIN("sfx/win.ogg", 0.80f),
    DRAW_LOSS("sfx/draw_loss.ogg", 0.70f),
    CLOCK_PRESS("sfx/clock_press.ogg", 0.60f),
    LOW_TIME("sfx/low_time.ogg", 0.45f),
    FLAG_FALL("sfx/flag_fall.ogg", 0.75f),
    UI_TAP("sfx/ui_tap.ogg", 0.35f),
    UI_TICK("sfx/ui_tick.ogg", 0.30f),
    PALETTE("sfx/palette_swap.ogg", 0.40f),
    PUZZLE_STEP("sfx/puzzle_step.ogg", 0.65f),
    PUZZLE_SOLVED("sfx/puzzle_solved.ogg", 0.75f),
    PGN_LOAD("sfx/pgn_load.ogg", 0.45f),
    HISTORY("sfx/history_step.ogg", 0.30f),
    CAT_BLIP_RULO("sfx/cat_blip_rulo.wav", 0.45f),
    CAT_BLIP_CHISMOSO("sfx/cat_blip_chismoso.wav", 0.40f),
    CAT_BLIP_NOCTIS("sfx/cat_blip_noctis.wav", 0.38f),
    CAT_BLIP_CHETO("sfx/cat_blip_cheto.wav", 0.40f),
    CAT_BLIP_TAMAL("sfx/cat_blip_tamal.wav", 0.38f),
    CAT_BLIP_RUBICO("sfx/cat_blip_rubico.wav", 0.40f),
    CAT_BLIP_TOSTADA("sfx/cat_blip_tostada.wav", 0.45f),
    CAT_BLIP_COPITO("sfx/cat_blip_copito.wav", 0.38f),
    CAT_BLIP_TURBO("sfx/cat_blip_turbo.wav", 0.40f),
    CAT_BLIP_SARDINA("sfx/cat_blip_sardina.wav", 0.40f),
    CAT_BLIP_MOPA("sfx/cat_blip_mopa.wav", 0.40f),
    CAT_HAPPY("sfx/cat_happy.wav", 0.45f),
    CAT_SAD("sfx/cat_sad.wav", 0.40f),
    CAT_THINKING("sfx/cat_thinking.wav", 0.38f),
    CAT_EXCITED("sfx/cat_excited.wav", 0.45f),
}

class MdvSounds(context: Context, private val enabled: () -> Boolean) {
    @Volatile private var foreground = true
    private val appContext = context.applicationContext
    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        ).build()

    private val ids: Map<Sfx, Int> = Sfx.entries.mapNotNull { sfx ->
        loadSfx(sfx)?.let { sfx to it }
    }.toMap()

    private fun loadSfx(sfx: Sfx): Int? {
        // Preferir .ogg; fallback a .wav. Evitar doble extensión.
        val base = sfx.file.removeSuffix(".ogg").removeSuffix(".wav")
        val candidates = listOf("$base.ogg", "$base.wav")
        for (name in candidates) {
            val id = runCatching {
                appContext.assets.openFd(name).use { afd -> pool.load(afd, 1) }
            }.getOrNull()
            if (id != null && id != 0) return id
        }
        return null
    }

    fun play(sfx: Sfx, rate: Float = 1f, volumeMul: Float = 1f) {
        if (!enabled() || !foreground) return
        val id = ids[sfx] ?: return
        val v = (sfx.volume * volumeMul).coerceIn(0f, 1f)
        pool.play(id, v, v, 1, 0, rate.coerceIn(0.5f, 2f))
    }

    fun move() = play(Sfx.MOVE, rate = Random.nextDouble(0.94, 1.06).toFloat())
    fun capture() = play(Sfx.CAPTURE, rate = Random.nextDouble(0.96, 1.04).toFloat())
    fun pickup() = play(Sfx.PICKUP, rate = Random.nextDouble(0.97, 1.03).toFloat())
    fun castle() = play(Sfx.CASTLE, rate = Random.nextDouble(0.97, 1.03).toFloat())
    fun promote() = play(Sfx.PROMOTE)
    fun check() = play(Sfx.CHECK)
    fun illegal() = play(Sfx.ILLEGAL)
    fun win() = play(Sfx.WIN)
    fun drawLoss() = play(Sfx.DRAW_LOSS)
    fun clockPress() = play(Sfx.CLOCK_PRESS)
    fun lowTime() = play(Sfx.LOW_TIME)
    fun flagFall() = play(Sfx.FLAG_FALL)
    fun uiTap() = play(Sfx.UI_TAP)
    fun uiTick() = play(Sfx.UI_TICK)
    fun palette() = play(Sfx.PALETTE)
    fun puzzleStep() = play(Sfx.PUZZLE_STEP, rate = 1.0f)
    fun puzzleSolved() = play(Sfx.PUZZLE_SOLVED, rate = 1.08f)
    fun pgnLoad() = play(Sfx.PGN_LOAD)
    fun history(forward: Boolean) = play(Sfx.HISTORY, rate = if (forward) 1.05f else 0.95f)

    /** Blip de voz del gato (estilo Undertale) para el diálogo que se está mostrando.
     *  El pitch varía según la emoción del gato para hacerlo dinámico. */
    fun catBlip(catId: String, emotion: CatEmotion? = null) {
        val sfx = when (catId) {
            "rulo" -> Sfx.CAT_BLIP_RULO
            "chismoso" -> Sfx.CAT_BLIP_CHISMOSO
            "noctis" -> Sfx.CAT_BLIP_NOCTIS
            "cheto" -> Sfx.CAT_BLIP_CHETO
            "tamal" -> Sfx.CAT_BLIP_TAMAL
            "rubico" -> Sfx.CAT_BLIP_RUBICO
            "tostada" -> Sfx.CAT_BLIP_TOSTADA
            "copito" -> Sfx.CAT_BLIP_COPITO
            "turbo" -> Sfx.CAT_BLIP_TURBO
            "sardina" -> Sfx.CAT_BLIP_SARDINA
            "mopa" -> Sfx.CAT_BLIP_MOPA
            else -> Sfx.CAT_BLIP_RULO
        }
        // Pitch dinámico según emoción
        val baseRate = when (emotion) {
            CatEmotion.EXCITED -> Random.nextDouble(1.15, 1.25)
            CatEmotion.HAPPY -> Random.nextDouble(1.05, 1.15)
            CatEmotion.FOCUSED -> Random.nextDouble(1.0, 1.1)
            CatEmotion.CALM -> Random.nextDouble(0.95, 1.05)
            CatEmotion.SLEEPY -> Random.nextDouble(0.75, 0.85)
            CatEmotion.FRUSTRATED -> Random.nextDouble(0.85, 0.95)
            null -> Random.nextDouble(0.95, 1.05)
        }
        play(sfx, rate = baseRate.toFloat(), volumeMul = 0.7f)
    }

    /** Blip de emoción positiva (captura buena, jaque, etc.). */
    fun catHappy() = play(Sfx.CAT_HAPPY, rate = Random.nextDouble(0.95, 1.05).toFloat())
    /** Blip de emoción negativa (error, derrota). */
    fun catSad() = play(Sfx.CAT_SAD, rate = Random.nextDouble(0.95, 1.05).toFloat())
    /** Blip de pensamiento (idle, long_think). */
    fun catThinking() = play(Sfx.CAT_THINKING, rate = Random.nextDouble(0.97, 1.03).toFloat())
    /** Blip de emoción de emoción (victoria, comeback). */
    fun catExcited() = play(Sfx.CAT_EXCITED, rate = Random.nextDouble(0.95, 1.05).toFloat())

    fun setForeground(value: Boolean) {
        foreground = value
        if (!value) {
            // Pausar todos los streams activos.
            runCatching { pool.autoPause() }
        } else {
            runCatching { pool.autoResume() }
        }
    }

    fun release() {
        runCatching { pool.release() }
    }
}

@Composable
@Suppress("DEPRECATION")
fun rememberMdvSounds(enabled: Boolean): MdvSounds {
    val context = LocalContext.current
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    val enabledRef = remember { java.util.concurrent.atomic.AtomicBoolean(enabled) }
    enabledRef.set(enabled)
    val sounds = remember(context.applicationContext) {
        MdvSounds(context.applicationContext) { enabledRef.get() }
    }
    // Pausar sonidos cuando la app va a segundo plano.
    DisposableEffect(lifecycleOwner, sounds) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> sounds.setForeground(false)
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> sounds.setForeground(true)
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sounds.release()
        }
    }
    return sounds
}
