package mdv.chess.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import kotlinx.coroutines.delay
import mdv.chess.app.data.characters.CatReaction
import mdv.chess.app.ui.MdvSounds

/**
 * Mini burbuja verde de diálogo del gato rival. Aparece a un lado del gato
 * (no superpuesta al tablero) y se oculta automáticamente tras unos segundos.
 *
 * Estilo 8-bit: fondo verde, texto blanco, blip por carácter.
 */
@Composable
fun CatSpeechBubble(
    reaction: CatReaction?,
    catId: String,
    sounds: MdvSounds,
    catName: String,
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(reaction) {
        if (reaction != null) {
            visible = true
            delay(4000)
            visible = false
        } else {
            visible = false
        }
    }

    AnimatedVisibility(
        visible = visible && reaction != null,
        enter = fadeIn() + slideInHorizontally(initialOffsetX = { it / 2 }) + scaleIn(initialScale = 0.7f),
        exit = fadeOut() + slideOutHorizontally(targetOffsetX = { it / 2 }) + scaleOut(targetScale = 0.7f),
        modifier = modifier,
    ) {
        reaction?.let { r ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF4CAF50).copy(alpha = 0.9f))
                    .border(1.dp, Color(0xFF2E7D32).copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    // Mini retrato del gato
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF2E7D32)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            catName.take(1).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                        )
                    }
                    TypewriterText(
                        text = r.line,
                        catId = catId,
                        sounds = sounds,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        charDelayMs = 30,
                    )
                }
            }
        }
    }
}
