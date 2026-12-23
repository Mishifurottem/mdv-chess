package mdv.chess.app.ui.components

import mdv.chess.core.Position
import kotlin.math.abs

/**
 * Reparto de piezas entre las dos capas del tablero.
 *
 * Contrato: la capa estática no dibuja ninguna casilla que la capa animada
 * esté mostrando. Si se rompe, la pieza desaparece: la oculta una capa y no la
 * pinta la otra. Las funciones son puras para poder probar el contrato en JVM
 * sin cargar gráficos.
 */

/** Casillas que la capa estática oculta porque las dibuja la capa animada. */
internal fun hiddenSquares(lastMove: Pair<Int, Int>?, position: Position): Set<Int> {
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
internal fun movingPieces(lastMove: Pair<Int, Int>?, position: Position): List<Pair<Int, Int>> {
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

/**
 * Piezas que pinta la capa animada para un estado de animación dado.
 *
 * La animación no cambia la propiedad de la casilla: al terminar, la capa
 * estática sigue ocultándola, así que la animada debe seguir dibujándola. Si
 * se soltara al llegar a 1, la pieza desaparecería hasta el próximo movimiento.
 * El parámetro se conserva para que el contrato se pruebe en ambos estados.
 */
internal fun overlayPieces(
    moving: List<Pair<Int, Int>>,
    animationDone: Boolean,
): List<Pair<Int, Int>> = moving
