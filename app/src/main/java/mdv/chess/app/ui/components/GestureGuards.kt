package mdv.chess.app.ui.components

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Consume el arrastre horizontal sobre esta zona: el tablero (y otras partes
 * interactivas) no mueven la cinta panorámica. Los toques siguen llegando a
 * los hijos; solo se bloquea el gesto de deslizamiento.
 */
fun Modifier.blockHorizontalDrags(): Modifier = pointerInput(Unit) {
    detectHorizontalDragGestures { change, _ -> change.consume() }
}
