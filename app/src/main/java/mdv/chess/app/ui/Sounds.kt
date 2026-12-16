package mdv.chess.app.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlin.random.Random

/**
 * Efectos de sonido locales (offline). Los archivos NO se incluyen en el repo:
 * coloca solo audio con licencia compatible en `app/src/main/assets/sfx/`.
 * Si falta un archivo, simplemente no suena.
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
}

class MdvSounds(context: Context, private val enabled: () -> Boolean) {
    private val appContext = context.applicationContext
    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        ).build()

    private val ids: Map<Sfx, Int> = Sfx.entries.mapNotNull { sfx ->
        loadSfx(sfx)?.let { sfx to it }
    }.toMap()

    private fun loadSfx(sfx: Sfx): Int? {
        // Preferir .ogg; fallback a .wav.
        val candidates = listOf(sfx.file, sfx.file.removeSuffix(".ogg") + ".wav")
        for (name in candidates) {
            val id = runCatching {
                appContext.assets.openFd(name).use { afd -> pool.load(afd, 1) }
            }.getOrNull()
            if (id != null && id != 0) return id
        }
        return null
    }

    fun play(sfx: Sfx, rate: Float = 1f, volumeMul: Float = 1f) {
        if (!enabled()) return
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

    fun release() {
        runCatching { pool.release() }
    }
}

@Composable
fun rememberMdvSounds(enabled: Boolean): MdvSounds {
    val context = LocalContext.current
    val enabledRef = remember { java.util.concurrent.atomic.AtomicBoolean(enabled) }
    enabledRef.set(enabled)
    val sounds = remember(context.applicationContext) {
        MdvSounds(context.applicationContext) { enabledRef.get() }
    }
    DisposableEffect(sounds) { onDispose { sounds.release() } }
    return sounds
}
