package mdv.chess.app.ui.chess

import androidx.compose.ui.graphics.Color
import mdv.chess.core.MoveKt

/** Paleta visual del tablero. */
data class BoardPalette(val name: String, val light: Color, val dark: Color)

val BoardPalettes = listOf(
    BoardPalette("Táctico", Color(0xFFAEBEC7), Color(0xFF566C78)),
    BoardPalette("Clásico", Color(0xFFEEEDD2), Color(0xFF769656)),
    BoardPalette("Madera", Color(0xFFF0D9B5), Color(0xFFB58863)),
    BoardPalette("Océano", Color(0xFFDCE9F5), Color(0xFF5A87B0)),
    BoardPalette("Grafito", Color(0xFFE8E8E8), Color(0xFF7A7A7A)),
    BoardPalette("Consola", Color(0xFF1B2A32), Color(0xFF0E161B)),
)

/** Conjuntos de piezas disponibles. */
data class PieceSet(val name: String, val outlineForWhite: Boolean)

val PieceSets = listOf(
    PieceSet("Sólidas", outlineForWhite = false),
    PieceSet("Contorno", outlineForWhite = true),
)

private const val FILLED = "KQRBNP"

/** Glifo Unicode de la pieza (relleno o contorno según el conjunto). */
fun pieceGlyph(piece: Char, set: PieceSet = PieceSets[0]): String {
    val white = piece.isUpperCase()
    val letter = piece.uppercaseChar()
    val outline = white && set.outlineForWhite
    return when (letter) {
        'K' -> if (outline) "\u2654" else "\u265A"
        'Q' -> if (outline) "\u2655" else "\u265B"
        'R' -> if (outline) "\u2656" else "\u265C"
        'B' -> if (outline) "\u2657" else "\u265D"
        'N' -> if (outline) "\u2658" else "\u265E"
        'P' -> if (outline) "\u2659" else "\u265F"
        else -> ""
    }
}

fun isWhitePiece(piece: Char): Boolean = piece.isUpperCase() && piece != '.' && FILLED.indexOf(piece) >= 0

fun squareName(square: Int): String = MoveKt.squareName(square)
