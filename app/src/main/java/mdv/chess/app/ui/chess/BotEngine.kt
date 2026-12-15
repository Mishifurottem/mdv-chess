package mdv.chess.app.ui.chess

import mdv.chess.core.Move
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position
import kotlin.math.abs

/**
 * Motor de bot sencillo sobre el núcleo de ajedrez: negamax con poda alfa-beta,
 * profundización iterativa y límite de tiempo para no congelar la UI.
 */
object BotEngine {

    private const val MATE = 100_000

    private val pieceValues = mapOf(
        'p' to 100, 'n' to 320, 'b' to 330, 'r' to 500, 'q' to 900, 'k' to 0,
    )

    fun bestMove(position: Position, maxDepth: Int, timeBudgetMs: Long = 1200L): Move? {
        val deadline = System.currentTimeMillis() + timeBudgetMs
        val moves = MoveGeneratorKt.legalMoves(position)
        if (moves.isEmpty()) return null
        var best: Move = moves.first()
        for (depth in 1..maxDepth) {
            var bestScore = Int.MIN_VALUE
            var bestThis = best
            var aborted = false
            val ordered = orderMoves(position, listOf(best) + moves.filter { it != best })
            for (move in ordered) {
                if (System.currentTimeMillis() > deadline) {
                    aborted = true
                    break
                }
                val next = MoveGeneratorKt.makeMove(position, move)
                val score = -negamax(next, depth - 1, -MATE * 2, MATE * 2, deadline)
                if (score > bestScore) {
                    bestScore = score
                    bestThis = move
                }
            }
            if (!aborted) best = bestThis
            if (System.currentTimeMillis() > deadline) break
        }
        return best
    }

    private fun orderMoves(position: Position, moves: List<Move>): List<Move> =
        moves.sortedByDescending { m ->
            val capture = if (position.pieceAt(m.to) != '.') 10 else 0
            val promotion = if (m.promotion != null) 5 else 0
            capture + promotion
        }

    private fun negamax(position: Position, depth: Int, alpha0: Int, beta0: Int, deadline: Long): Int {
        if (depth == 0) return evaluate(position)
        val moves = MoveGeneratorKt.legalMoves(position)
        if (moves.isEmpty()) {
            return if (MoveGeneratorKt.isInCheck(position)) -MATE - depth else 0
        }
        if (System.currentTimeMillis() > deadline) return evaluate(position)
        var alpha = alpha0
        var best = Int.MIN_VALUE
        for (move in orderMoves(position, moves)) {
            val score = -negamax(MoveGeneratorKt.makeMove(position, move), depth - 1, -beta0, -alpha, deadline)
            if (score > best) best = score
            if (best > alpha) alpha = best
            if (alpha >= beta0) break
        }
        return best
    }

    /** Evaluación desde el punto de vista del lado que mueve (material + centralización). */
    fun evaluate(position: Position): Int {
        var score = 0
        val board = position.board
        for (sq in 0..63) {
            val piece = board[sq]
            if (piece == '.') continue
            val value = pieceValues[piece.lowercaseChar()] ?: 0
            val file = sq % 8
            val rank = sq / 8
            val center = 6 - (abs(file - 3) + abs(rank - 4))
            val positional = when (piece.lowercaseChar()) {
                'n', 'b' -> center * 6
                'p' -> center * 2
                'r', 'q' -> center
                else -> 0
            }
            val signed = if (piece.isUpperCase()) value + positional else -(value + positional)
            score += signed
        }
        return if (position.isWhiteTurn()) score else -score
    }
}
