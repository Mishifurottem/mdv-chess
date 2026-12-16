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
    // Combinaciones HEX sin derechos de autor (sin atribución requerida).
    BoardPalette("Azul", Color(0xFFDEE3E6), Color(0xFF8CA2AD)),
    BoardPalette("Pizarra", Color(0xFF4B4E53), Color(0xFF2C2E31)),
    BoardPalette("Oliva", Color(0xFFE6EAD7), Color(0xFF88A070)),
    BoardPalette("Nogal", Color(0xFFD2B48C), Color(0xFF6F4E37)),
    BoardPalette("Gris", Color(0xFFE0E0E0), Color(0xFF757575)),
    BoardPalette("Amatista", Color(0xFFE5E0EC), Color(0xFF7B6196)),
    BoardPalette("Terracota", Color(0xFFF3E5D8), Color(0xFFB86B4B)),
    BoardPalette("Mar Profundo", Color(0xFF607D8B), Color(0xFF263238)),
    BoardPalette("Gótico", Color(0xFFD8D0C0), Color(0xFF4A3F52)),
    BoardPalette("Kute", Color(0xFFFBE7F1), Color(0xFFD88FB0)),
    BoardPalette("Jumpstyle", Color(0xFFD7FF6A), Color(0xFF1A1A1A)),
    BoardPalette("JDK", Color(0xFFE8DCC8), Color(0xFF5A6B7A)),
    BoardPalette("Neón Gamer", Color(0xFFB8F7E6), Color(0xFF3A2D5C)),
    BoardPalette("Clásico Real", Color(0xFFF0D9B5), Color(0xFF8B5A2B)),
)

/** Conjuntos de piezas disponibles. */
data class PieceSet(
    val name: String,
    val whiteStyle: Style = Style.OUTLINE,
    val blackStyle: Style = Style.FILLED,
    val fontKey: String = "default",
    val glow: Boolean = false,
    /** Si no es null, carga PNGs desde assets/pieces/<assetFolder>/{wk,wq,...,bp}.png */
    val assetFolder: String? = null,
) {
    enum class Style { OUTLINE, FILLED }
    val outlineForWhite: Boolean get() = whiteStyle == Style.OUTLINE
}

val PieceSets = listOf(
    PieceSet("Clásicas", whiteStyle = PieceSet.Style.OUTLINE, blackStyle = PieceSet.Style.FILLED, fontKey = "serif"),
    PieceSet("Sólidas", whiteStyle = PieceSet.Style.FILLED, blackStyle = PieceSet.Style.FILLED, fontKey = "default"),
    PieceSet("Contorno", whiteStyle = PieceSet.Style.OUTLINE, blackStyle = PieceSet.Style.OUTLINE, fontKey = "default"),
    PieceSet("Invertidas", whiteStyle = PieceSet.Style.FILLED, blackStyle = PieceSet.Style.OUTLINE, fontKey = "default"),
    PieceSet("Neón", whiteStyle = PieceSet.Style.OUTLINE, blackStyle = PieceSet.Style.FILLED, fontKey = "default", glow = true),
    PieceSet("Retro", whiteStyle = PieceSet.Style.FILLED, blackStyle = PieceSet.Style.FILLED, fontKey = "mono"),
    PieceSet("Gótico", whiteStyle = PieceSet.Style.OUTLINE, blackStyle = PieceSet.Style.FILLED, fontKey = "serif"),
    PieceSet("Sci-Fi", whiteStyle = PieceSet.Style.OUTLINE, blackStyle = PieceSet.Style.OUTLINE, fontKey = "mono"),
    // Sets SVG/PNG (CC0 / dominio público) empaquetados localmente.
    PieceSet("Sashité", assetFolder = "sashite"),
    PieceSet("Livius", assetFolder = "livius"),
    PieceSet("Meridian", assetFolder = "meridian"),
    PieceSet("Meridian Sombreado", assetFolder = "meridian_shaded"),
)

private const val FILLED = "KQRBNP"

/** Glifo Unicode de la pieza (relleno o contorno según el conjunto). */
fun pieceGlyph(piece: Char, set: PieceSet = PieceSets[0]): String {
    val white = piece.isUpperCase()
    val letter = piece.uppercaseChar()
    val useOutline = if (white) set.whiteStyle == PieceSet.Style.OUTLINE else set.blackStyle == PieceSet.Style.OUTLINE
    return when (letter) {
        'K' -> if (useOutline) "\u2654" else "\u265A"
        'Q' -> if (useOutline) "\u2655" else "\u265B"
        'R' -> if (useOutline) "\u2656" else "\u265C"
        'B' -> if (useOutline) "\u2657" else "\u265D"
        'N' -> if (useOutline) "\u2658" else "\u265E"
        'P' -> if (useOutline) "\u2659" else "\u265F"
        else -> ""
    }
}

fun isWhitePiece(piece: Char): Boolean = piece.isUpperCase() && piece != '.' && FILLED.indexOf(piece) >= 0

fun squareName(square: Int): String = MoveKt.squareName(square)
