package mdv.chess.app.ui.chess

import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position

/**
 * Verifica si el atacante fuerza mate en un número de plies dado.
 * Se usa para validar puzzles de mate en 2/3 sin depender de la solución exacta:
 * cualquier jugada que fuerce mate en N se acepta.
 */
object MateSolver {

    fun hasForcedMate(position: Position, attackerWhite: Boolean, plies: Int): Boolean =
        solve(position, attackerWhite, plies, HashMap())

    private fun solve(pos: Position, attackerWhite: Boolean, plies: Int, memo: HashMap<String, Boolean>): Boolean {
        val key = "${pos.fen()}|$plies|$attackerWhite"
        memo[key]?.let { return it }
        if (MoveGeneratorKt.isCheckmate(pos)) {
            val attackerWon = pos.isWhiteTurn() != attackerWhite
            memo[key] = attackerWon
            return attackerWon
        }
        if (plies <= 0) {
            memo[key] = false
            return false
        }
        val legal = MoveGeneratorKt.legalMoves(pos)
        if (legal.isEmpty()) {
            memo[key] = false
            return false
        }
        val attackerToMove = pos.isWhiteTurn() == attackerWhite
        val result = if (attackerToMove) {
            legal.any { solve(MoveGeneratorKt.makeMove(pos, it), attackerWhite, plies - 1, memo) }
        } else {
            legal.all { solve(MoveGeneratorKt.makeMove(pos, it), attackerWhite, plies - 1, memo) }
        }
        memo[key] = result
        return result
    }
}
