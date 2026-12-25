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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import mdv.chess.app.data.characters.CatEmotion
import mdv.chess.app.data.characters.CatReaction
import mdv.chess.app.ui.MdvSounds
import mdv.chess.app.ui.cats.render.CamadaPortrait

/**
 * Burbuja de diálogo del gato rival, estilo Mittens.
 * El gato (retrato vectorial grande) está FUERA de la burbuja, a la izquierda.
 * La burbuja es verde botánico y persiste mientras haya una reacción activa.
 */
@Composable
fun CatSpeechBubble(
    reaction: CatReaction?,
    catId: String,
    sounds: MdvSounds,
    catName: String,
    emotion: CatEmotion = CatEmotion.CALM,
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(reaction) {
        if (reaction != null) {
            visible = true
            // Persiste: no se oculta automáticamente.
        } else {
            // Ocultar tras un tiempo si no hay nueva reacción
            delay(8000)
            visible = false
        }
    }

    AnimatedVisibility(
        visible = visible && reaction != null,
        enter = fadeIn() + slideInHorizontally(initialOffsetX = { -it / 3 }) + scaleIn(initialScale = 0.8f),
        exit = fadeOut() + slideOutHorizontally(targetOffsetX = { -it / 3 }) + scaleOut(targetScale = 0.8f),
        modifier = modifier,
    ) {
        reaction?.let { r ->
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                // Gato GRANDE fuera de la burbuja, a la izquierda
                Box(Modifier.size(64.dp, 56.dp)) {
                    CamadaPortrait(
                        catId = catId,
                        mood = emotion,
                        animate = true,
                        modifier = Modifier.size(64.dp, 56.dp),
                    )
                }
                // Burbuja verde botánico (más pequeña, a la derecha del gato)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF3F6B46).copy(alpha = 0.92f))
                        .border(1.dp, Color(0xFF2A4A30).copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    TypewriterText(
                        text = r.line,
                        catId = catId,
                        sounds = sounds,
                        emotion = emotion,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF5F3EA),
                        charDelayMs = 60,
                    )
                }
            }
        }
    }
}
