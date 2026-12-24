package mdv.chess.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import mdv.chess.app.data.characters.CatReaction
import mdv.chess.app.ui.MdvSounds

/**
 * Burbuja de diálogo del gato rival (estilo Undertale) para el panel superior
 * del tablero. Muestra el retrato del gato + texto con efecto typewriter y blip.
 *
 * @param reaction Reacción actual (null = no mostrar).
 * @param catId ID del gato rival.
 * @param sounds Sonidos de la app.
 * @param catName Nombre visible del gato.
 * @param catSpecialty Especialidad del gato.
 */
@Composable
fun CatSpeechBubble(
    reaction: CatReaction?,
    catId: String,
    sounds: MdvSounds,
    catName: String,
    catSpecialty: String,
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(reaction) {
        if (reaction != null) {
            visible = true
        } else {
            // Ocultar después de un tiempo si no hay nueva reacción
            delay(5000)
            visible = false
        }
    }

    AnimatedVisibility(
        visible = visible && reaction != null,
        enter = fadeIn() + scaleIn(initialScale = 0.8f),
        exit = fadeOut() + scaleOut(targetScale = 0.8f),
        modifier = modifier,
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        reaction?.let { r ->
            Row(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF4CAF50).copy(alpha = 0.85f))
                    .border(1.dp, Color(0xFF2E7D32).copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Retrato del gato (inicial centrada)
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF2E7D32)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        catName.take(1).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                    )
                }
                TypewriterText(
                    text = r.line,
                    catId = catId,
                    sounds = sounds,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White,
                    charDelayMs = 30,
                )
            }
        }
        }  // close Box
    }  // close AnimatedVisibility
}  // close function
