package mdv.chess.app.ui.chess

import mdv.chess.core.Game
import mdv.chess.core.GameKt
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position

/** Estado de partida legible para la UI, o null si la partida continúa. */
object ChessGameStatus {
    fun statusOf(position: Position, history: List<Position>): String? {
        if (MoveGeneratorKt.isCheckmate(position)) {
            return if (position.isWhiteTurn()) "Jaque mate · ganan negras" else "Jaque mate · ganan blancas"
        }
        if (MoveGeneratorKt.isStalemate(position)) return "Ahogado · tablas"
        val game = Game(position)
        if (game.isFiftyMoveDraw()) return "Regla de 50 movimientos · tablas"
        if (game.isInsufficientMaterial()) return "Material insuficiente · tablas"
        val key = GameKt.repetitionKey(position)
        if (history.count { GameKt.repetitionKey(it) == key } >= 3) return "Repetición triple · tablas"
        return null
    }

    fun isGameOver(position: Position, history: List<Position>): Boolean =
        statusOf(position, history) != null
}
