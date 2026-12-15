package mdv.chess.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * MDV TACTICAL INTERFACE · paleta de la directiva 0.3.0.
 * Oscuro es el modo principal; el claro se deriva manteniendo el mismo verde de acento.
 */
object MdvColors {
    // Modo oscuro
    val bg = Color(0xFF080D12)
    val surface = Color(0xFF101820)
    val elevated = Color(0xFF17232C)
    val primary = Color(0xFF56F0A5)
    val cyan = Color(0xFF45C8E8)
    val text = Color(0xFFE6EDF3)
    val textSecondary = Color(0xFF82919E)
    val error = Color(0xFFFF657A)
    val warning = Color(0xFFF5C66B)
    val outline = Color(0xFF22303B)

    // Modo claro
    val lightBg = Color(0xFFF2F5F3)
    val lightSurface = Color(0xFFFFFFFF)
    val lightElevated = Color(0xFFE6EEE9)
    val lightPrimary = Color(0xFF147A4B)
    val lightText = Color(0xFF0E1712)
    val lightSecondary = Color(0xFF5E6E66)

    // Tema gótico mate
    val gothicBg = Color(0xFF070706)
    val gothicSurface = Color(0xFF0E0D0C)
    val gothicElevated = Color(0xFF161413)
    val gothicPrimary = Color(0xFFC2A878)
    val gothicSecondary = Color(0xFF8E3B46)
    val gothicText = Color(0xFFDCD6C8)
    val gothicTextSecondary = Color(0xFF8A8478)
    val gothicOutline = Color(0xFF2A2622)

    // Tablero por defecto (tema táctico)
    val boardLight = Color(0xFFAEBEC7)
    val boardDark = Color(0xFF566C78)
}
