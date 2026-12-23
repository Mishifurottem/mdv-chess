package mdv.chess.app.ui.components

import mdv.chess.core.Position
import kotlin.math.abs

/**
 * Reparto de piezas entre las dos capas del tablero.
 *
 * Contrato: mientras la animación corre, la capa estática oculta exactamente las
 * casillas de destino que dibuja la capa animada. Al asentarse (`animationDone`),
 * la animada suelta la propiedad y la estática vuelve a dibujarlo todo: nunca
 * queda una casilla oculta sin que nadie la pinte.
 *
 * Las funciones son puras para poder probar el contrato en JVM sin cargar
 * gráficos.
 */

/** Casillas que la capa estática oculta porque las dibuja la capa animada. */
internal fun hiddenSquares(
    lastMove: Pair<Int, Int>?,
    position: Position,
    animationDone: Boolean,
): Set<Int> {
    if (animationDone) return emptySet()
    val hidden = mutableSetOf<Int>()
    lastMove?.let { mv ->
        hidden += mv.second
        val movedPiece = position.pieceAt(mv.second)
        if ((movedPiece == 'K' || movedPiece == 'k') && abs(mv.first % 8 - mv.second % 8) == 2) {
            // Enroque: la torre también viaja.
            hidden += if (mv.second % 8 == 6) mv.second - 1 else mv.second + 1
        }
    }
    return hidden
}

/** Piezas que dibuja la capa animada: la movida y, en enroque, la torre. */
internal fun movingPieces(
    lastMove: Pair<Int, Int>?,
    position: Position,
    animationDone: Boolean,
): List<Pair<Int, Int>> {
    if (animationDone) return emptyList()
    val pieces = mutableListOf<Pair<Int, Int>>()
    lastMove?.let { mv ->
        pieces += mv
        val movedPiece = position.pieceAt(mv.second)
        if ((movedPiece == 'K' || movedPiece == 'k') && abs(mv.first % 8 - mv.second % 8) == 2) {
            val rookFrom = if (mv.second % 8 == 6) mv.second + 1 else mv.second - 2
            val rookTo = if (mv.second % 8 == 6) mv.second - 1 else mv.second + 1
            pieces += rookFrom to rookTo
        }
    }
    return pieces
}
