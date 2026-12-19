package mdv.chess.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Gráfico de evaluación: eje X = jugadas, eje Y = evaluación (±800 centipeones ≈ ±8 peones).
 * Marcadores de mate (ámbar) y de errores (rojo). Tocar navega a esa jugada.
 */
@Composable
fun EvalGraph(
    evals: List<Int?>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    mateMarkers: Set<Int> = emptySet(),
    errorMarkers: Set<Int> = emptySet(),
) {
    val cs = MaterialTheme.colorScheme
    Canvas(
        modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(cs.surface)
            .pointerInput(evals) {
                detectTapGestures { offset ->
                    if (evals.size > 1 && size.width > 0) {
                        val ply = ((offset.x / size.width) * (evals.size - 1)).roundToInt()
                        onSelect(ply.coerceIn(0, evals.size - 1))
                    }
                }
            },
    ) {
        val mid = size.height / 2f
        val grid = cs.onSurface.copy(alpha = 0.08f)
        drawLine(grid, Offset(0f, mid), Offset(size.width, mid), strokeWidth = 1f)
        drawLine(grid, Offset(0f, size.height * 0.25f), Offset(size.width, size.height * 0.25f), strokeWidth = 1f)
        drawLine(grid, Offset(0f, size.height * 0.75f), Offset(size.width, size.height * 0.75f), strokeWidth = 1f)
        if (evals.isEmpty()) return@Canvas
        val step = if (evals.size > 1) size.width / (evals.size - 1) else size.width
        fun x(i: Int) = if (evals.size > 1) step * i else size.width / 2f
        fun y(cp: Int): Float {
            val norm = (cp.coerceIn(-800, 800) / 800f)
            return mid - norm * (mid - 5f)
        }
        var previous: Offset? = null
        evals.forEachIndexed { i, cp ->
            if (cp == null) {
                previous = null
                return@forEachIndexed
            }
            val point = Offset(x(i), y(cp))
            previous?.let {
                drawLine(
                    cs.primary.copy(alpha = 0.75f),
                    it,
                    point,
                    strokeWidth = 2f,
                )
            }
            previous = point
        }
        errorMarkers.forEach { i ->
            val cp = evals.getOrNull(i) ?: return@forEach
            drawCircle(cs.error, radius = 4f, center = Offset(x(i), y(cp)))
        }
        mateMarkers.forEach { i ->
            drawCircle(cs.tertiary, radius = 4f, center = Offset(x(i), mid))
        }
        if (selected in evals.indices) {
            drawLine(
                cs.secondary.copy(alpha = 0.8f),
                Offset(x(selected), 0f),
                Offset(x(selected), size.height),
                strokeWidth = 2f,
            )
        }
    }
}
