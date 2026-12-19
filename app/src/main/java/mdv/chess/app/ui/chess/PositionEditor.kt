package mdv.chess.app.ui.chess

import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.MoveKt
import mdv.chess.core.Position

/**
 * Lógica pura del editor de posiciones del Laboratorio (sin Compose, testeable en JVM).
 * Cualquier tablero/casilla introducida por el usuario debe poder validarse sin lanzar.
 */
object PositionEditor {

    /** Índice de casilla de la casilla al paso, o -1 si el texto no es válido. */
    fun epSquare(epText: String): Int =
        if (epText.length == 2) {
            runCatching { MoveKt.squareIndex(epText.lowercase()) }.getOrDefault(-1)
        } else {
            -1
        }

    fun position(
        board: CharArray,
        whiteToMove: Boolean,
        castling: Int,
        epText: String,
        halfmove: Int,
    ): Position = Position(board.copyOf(), whiteToMove, castling, epSquare(epText), halfmove, 1)

    /** Devuelve el motivo por el que la posición no es válida, o null si lo es. Nunca lanza. */
    fun validate(
        board: CharArray,
        whiteToMove: Boolean,
        castling: Int,
        epText: String,
        halfmove: Int,
    ): String? {
        if (board.size != 64) return "Tablero inválido."
        val kingsW = board.count { it == 'K' }
        val kingsB = board.count { it == 'k' }
        if (kingsW != 1 || kingsB != 1) return "Debe haber exactamente un rey por bando."
        for (sq in 0..63) {
            val p = board[sq]
            if ((p == 'P' && sq / 8 == 7) || (p == 'p' && sq / 8 == 0)) {
                return "Los peones no pueden estar en la primera u octava fila."
            }
        }
        if (epText != "-") {
            val ep = epSquare(epText)
            if (epText.length != 2 || ep < 0) return "Casilla al paso inválida (ej. e3)."
            val rank = ep / 8
            if (rank != 2 && rank != 5) return "La casilla al paso debe estar en la fila 3 o 6."
            if ((whiteToMove && rank != 5) || (!whiteToMove && rank != 2)) {
                return "La casilla al paso no corresponde al turno."
            }
        }
        return runCatching {
            val position = position(board, whiteToMove, castling, epText, halfmove)
            if (MoveGeneratorKt.isInCheck(position)) return "El rey del lado que mueve está en jaque."
            val other = Position(board.copyOf(), !whiteToMove, castling, epSquare(epText), halfmove, 1)
            if (MoveGeneratorKt.isInCheck(other)) return "El rey del lado que NO mueve está en jaque: posición ilegal."
            null
        }.getOrElse { "Posición ilegal: ${it.message ?: it::class.simpleName}" }
    }
}
