package mdv.chess.app.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import kotlinx.coroutines.delay
import mdv.chess.app.ui.MdvSounds
import mdv.chess.app.data.characters.CatEmotion

/**
 * Texto que se revela carácter por carácter (estilo Undertale), con un blip
 * de voz por carácter. El sonido se elige según el gato (personalidad).
 *
 * @param text Texto completo a revelar.
 * @param catId ID del gato (para el blip de voz).
 * @param sounds Sonidos de la app.
 * @param charDelayMs Milisegundos entre caracteres.
 * @param onFinished Callback cuando termina la revelación.
 */
@Composable
fun TypewriterText(
    text: String,
    catId: String,
    sounds: MdvSounds,
    emotion: CatEmotion? = null,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodySmall,
    color: Color = Color.Unspecified,
    charDelayMs: Long = 60,
    onFinished: () -> Unit = {},
) {
    var displayed by remember(text) { mutableStateOf("") }

    LaunchedEffect(text, catId) {
        displayed = ""
        if (text.isBlank()) {
            onFinished()
            return@LaunchedEffect
        }
        for (i in text.indices) {
            displayed = text.substring(0, i + 1)
            // Blip cada ciertos caracteres (no en espacios ni puntuación)
            val ch = text[i]
            if (ch.isLetterOrDigit()) {
                sounds.catBlip(catId, emotion)
            }
            delay(charDelayMs)
        }
        onFinished()
    }

    Text(
        text = displayed,
        modifier = modifier,
        style = style,
        color = color,
    )
}
