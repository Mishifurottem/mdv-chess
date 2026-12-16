package mdv.chess.app.data

import android.content.Context
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position

/**
 * Puzzles de Lichess Open Database (CC0 1.0, sin atribución requerida),
 * empaquetados en `assets/puzzles/lichess_puzzles.csv` por
 * `tools/import-lichess-puzzles.py` y validados en `LichessPuzzlesTest`.
 *
 * Formato: id|fen|themes|setup|line|mateIn|rating
 * La FEN es la posición antes de `setup`; `line` es la solución completa desde
 * la posición del puzzle (jugada del usuario, respuesta del rival, ...).
 */
fun loadLichessPuzzles(context: Context): List<ChessPuzzle> = runCatching {
    context.assets.open("puzzles/lichess_puzzles.csv").bufferedReader().useLines { lines ->
        lines.mapNotNull { line ->
            if (line.isBlank() || line.startsWith("#")) return@mapNotNull null
            val parts = line.split('|')
            if (parts.size < 7) return@mapNotNull null
            val id = parts[0]
            val fen = parts[1]
            val themes = parts[2]
            val setup = parts[3]
            val solutionLine = parts[4].split(' ').filter { it.isNotBlank() }
            val mateIn = parts[5].toIntOrNull() ?: 0
            val rating = parts[6]
            if (solutionLine.isEmpty()) return@mapNotNull null
            val start = runCatching { Position.INSTANCE.parse(fen) }.getOrNull() ?: return@mapNotNull null
            val setupMove = MoveGeneratorKt.legalMoves(start)
                .firstOrNull { it.uci.substring(0, 4) == setup } ?: return@mapNotNull null
            val position = MoveGeneratorKt.makeMove(start, setupMove)
            val category = when {
                mateIn == 1 -> PuzzleCategory.MATE_1
                mateIn == 2 -> PuzzleCategory.MATE_2
                mateIn == 3 -> PuzzleCategory.MATE_3
                themes.contains("endgame") -> PuzzleCategory.ENDGAMES
                else -> PuzzleCategory.TACTICS
            }
            ChessPuzzle(
                category = category,
                title = "Lichess #${id.take(6)} · $rating",
                fen = position.fen(),
                solution = solutionLine.first(),
                mateIn = mateIn,
                line = solutionLine,
            )
        }.toList()
    }
}.getOrDefault(emptyList())
