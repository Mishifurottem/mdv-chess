package mdv.chess.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

enum class GlobalThemeId(val key: String, val title: String, val subtitle: String) {
    MDV_TERMINAL("mdv_terminal", "MDVchess Terminal", "Cian táctico"),
    TACTICAL_AMBER("tactical_amber", "Tactical Amber", "Ámbar fósforo"),
    PHOSPHOR_GREEN("phosphor_green", "Phosphor Green", "Verde matriz"),
    PURE_PAPER("pure_paper", "Pure Paper", "Tinta sobre papel"),
    OBSIDIAN_CRIMSON("obsidian_crimson", "Obsidian Crimson", "Rojo alerta"),
    COBALT_BLUEPRINT("cobalt_blueprint", "Cobalt Blueprint", "Plano técnico"),
    GRAPHITE_MONO("graphite_mono", "Graphite Mono", "Gris industrial"),
    SOLAR_SAND("solar_sand", "Solar Sand", "Arena cálida"),
    GOTHIC_MATE("gothic_mate", "Gótico", "Catedral oscura"),
    KUTE_PASTEL("kute_pastel", "Kute", "Pastel suave"),
    JUMPSTYLE_NEON("jumpstyle_neon", "Jumpstyle", "Neón de alto voltaje"),
    JDK_DEV("jdk_dev", "JDK", "Código y café"),
    EDEX_UI("edex_ui", "eDEX-UI", "Terminal sci-fi"),
    CLASSIC_CHESS("classic_chess", "Clásico Ajedrez", "Madera tradicional"),
    GAMER_RGB("gamer_rgb", "Gamer", "RGB oscuro"),
    MONO_BLACK("mono_black", "Negro", "Monocromo oscuro"),
    MONO_WHITE("mono_white", "Blanco", "Monocromo claro"),
    MONO_GRAY("mono_gray", "Gris", "Monocromo medio"),
    MONO_CONTRAST("mono_contrast", "Alto Contraste", "Blanco y negro"),
    LIGHT_CLASSIC("light_classic", "Claro", "Luz limpia"),
    BOTANICAL("botanical", "Botánico", "Claro u oscuro · hojas y stop-motion"),
    DARK_CLASSIC("dark_classic", "Oscuro", "Oscuro clásico"),
    GOTHIC_CLASSIC("gothic_classic", "Gótico clásico", "Gótico tradicional"),
    CUSTOM_HUD("custom_hud", "Personalizado", "Tu combinación");

    companion object {
        val presets = entries.filter { it != CUSTOM_HUD }
        fun fromKey(key: String): GlobalThemeId = entries.firstOrNull { it.key == key } ?: BOTANICAL
    }
}

enum class ThemeFont { TACTICAL, TERMINAL, SERIF_CLASSIC, CLEAN, RETRO, PLAYFUL }

/** Tema global activo, disponible para componentes que adaptan su decoración. */
val LocalGlobalThemeId = androidx.compose.runtime.staticCompositionLocalOf { GlobalThemeId.MDV_TERMINAL }

data class GlobalThemeSpec(
    val id: GlobalThemeId,
    val scheme: ColorScheme,
    val isDark: Boolean,
    val boardPaletteIndex: Int,
    val pieceSetIndex: Int,
    val shapes: Shapes,
    val font: ThemeFont = ThemeFont.TACTICAL,
)

private val TacticalShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(10.dp),
)

private val SoftShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

private fun dark(
    bg: Long, surface: Long, elevated: Long, primary: Long, secondary: Long,
    text: Long, text2: Long, outline: Long, error: Long = 0xFFFF657A,
    onPrimary: Long = 0xFF051014,
): ColorScheme = darkColorScheme(
    primary = Color(primary),
    onPrimary = Color(onPrimary),
    primaryContainer = Color(elevated),
    onPrimaryContainer = Color(primary),
    secondary = Color(secondary),
    onSecondary = Color(0xFF051014),
    tertiary = Color(0xFFF5C66B),
    onTertiary = Color(0xFF1A1204),
    background = Color(bg),
    onBackground = Color(text),
    surface = Color(surface),
    onSurface = Color(text),
    surfaceVariant = Color(elevated),
    onSurfaceVariant = Color(text2),
    outline = Color(outline),
    error = Color(error),
    onError = Color(0xFF1A0508),
)

private fun light(
    bg: Long, surface: Long, elevated: Long, primary: Long, secondary: Long,
    text: Long, text2: Long, outline: Long,
): ColorScheme = lightColorScheme(
    primary = Color(primary),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(elevated),
    onPrimaryContainer = Color(primary),
    secondary = Color(secondary),
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFF8A6414),
    background = Color(bg),
    onBackground = Color(text),
    surface = Color(surface),
    onSurface = Color(text),
    surfaceVariant = Color(elevated),
    onSurfaceVariant = Color(text2),
    outline = Color(outline),
    error = Color(0xFFB3263B),
    onError = Color(0xFFFFFFFF),
)

fun globalThemeSpec(id: GlobalThemeId): GlobalThemeSpec = when (id) {
    GlobalThemeId.MDV_TERMINAL -> GlobalThemeSpec(id, dark(0xFF05080A,0xFF0B1218,0xFF111D26,0xFF00E5FF,0xFF56F0A5,0xFFE6EDF3,0xFF7F96A3,0xFF1D3340), true, 5, 0, TacticalShapes, ThemeFont.TERMINAL)
    GlobalThemeId.TACTICAL_AMBER -> GlobalThemeSpec(id, dark(0xFF0A0804,0xFF15110A,0xFF201A10,0xFFFFB000,0xFFFFD27A,0xFFF2E8D5,0xFFA89A7C,0xFF3A2E18, onPrimary = 0xFF1A1200), true, 9, 0, TacticalShapes, ThemeFont.TACTICAL)
    GlobalThemeId.PHOSPHOR_GREEN -> GlobalThemeSpec(id, dark(0xFF030A05,0xFF08130C,0xFF0F1E14,0xFF00FF66,0xFF7CFFB0,0xFFDFFFEA,0xFF7FA88D,0xFF1A3A26, onPrimary = 0xFF001A09), true, 8, 0, TacticalShapes, ThemeFont.RETRO)
    GlobalThemeId.PURE_PAPER -> GlobalThemeSpec(id, light(0xFFF4F4F0,0xFFFCFCF9,0xFFEAEAE4,0xFF111111,0xFF4A4A4A,0xFF111111,0xFF5A5A56,0xFFCFCFC8), false, 3, 0, SoftShapes, ThemeFont.CLEAN)
    GlobalThemeId.OBSIDIAN_CRIMSON -> GlobalThemeSpec(id, dark(0xFF090607,0xFF140E10,0xFF1F1619,0xFFFF2A55,0xFFFF7A93,0xFFF5EDEF,0xFFA88A90,0xFF3A2228, onPrimary = 0xFF1A0006), true, 7, 0, TacticalShapes, ThemeFont.TACTICAL)
    GlobalThemeId.COBALT_BLUEPRINT -> GlobalThemeSpec(id, dark(0xFF0A192F,0xFF10233F,0xFF17304F,0xFF7FDBFF,0xFFD6F1FF,0xFFEAF6FF,0xFF9BB6CC,0xFF2A4A6A, onPrimary = 0xFF04121D), true, 6, 2, TacticalShapes, ThemeFont.TERMINAL)
    GlobalThemeId.GRAPHITE_MONO -> GlobalThemeSpec(id, dark(0xFF0B0B0B,0xFF151515,0xFF1F1F1F,0xFFD0D0D0,0xFF9A9A9A,0xFFF0F0F0,0xFFA0A0A0,0xFF3A3A3A, onPrimary = 0xFF0A0A0A), true, 4, 2, TacticalShapes, ThemeFont.CLEAN)
    GlobalThemeId.SOLAR_SAND -> GlobalThemeSpec(id, dark(0xFF120F0B,0xFF1D1812,0xFF2A221A,0xFFE0A96D,0xFFD97C5A,0xFFF5EBDD,0xFFB9A88E,0xFF3F3326, onPrimary = 0xFF1A1208), true, 12, 0, SoftShapes, ThemeFont.SERIF_CLASSIC)
    GlobalThemeId.GOTHIC_MATE -> GlobalThemeSpec(id, dark(0xFF0A090B,0xFF141216,0xFF1E1A22,0xFFC2A878,0xFF8E6AAE,0xFFE8E0D4,0xFFA79B93,0xFF3A3042, onPrimary = 0xFF1A140A), true, 14, 0, TacticalShapes, ThemeFont.SERIF_CLASSIC)
    GlobalThemeId.KUTE_PASTEL -> GlobalThemeSpec(id, light(0xFFFFF5F9,0xFFFFFFFF,0xFFFBE7F1,0xFFD45C98,0xFF8C6BC7,0xFF3A2A33,0xFF7A6670,0xFFEFC9DA), false, 15, 0, SoftShapes, ThemeFont.PLAYFUL)
    GlobalThemeId.JUMPSTYLE_NEON -> GlobalThemeSpec(id, dark(0xFF080A06,0xFF11140E,0xFF1A1F15,0xFFB8FF2A,0xFFFF3DF2,0xFFF2FFE0,0xFFA0B08A,0xFF364022, onPrimary = 0xFF101A00), true, 16, 2, TacticalShapes, ThemeFont.TERMINAL)
    GlobalThemeId.JDK_DEV -> GlobalThemeSpec(id, dark(0xFF0D1117,0xFF161B22,0xFF1F2937,0xFFF89820,0xFF5382A1,0xFFE6EDF3,0xFF9AA7B5,0xFF334155, onPrimary = 0xFF1A1000), true, 17, 0, SoftShapes, ThemeFont.TACTICAL)
    GlobalThemeId.EDEX_UI -> GlobalThemeSpec(id, dark(0xFF02070A,0xFF071218,0xFF0D1D27,0xFF00FFD1,0xFFFFB300,0xFFD8F7FF,0xFF7FB2C2,0xFF154050, onPrimary = 0xFF001412), true, 5, 2, TacticalShapes, ThemeFont.TERMINAL)
    GlobalThemeId.CLASSIC_CHESS -> GlobalThemeSpec(id, dark(0xFF17120D,0xFF231C15,0xFF2F261D,0xFFE2C28A,0xFF8FB36A,0xFFF6ECD8,0xFFBBAF98,0xFF4A3C2C, onPrimary = 0xFF1A1408), true, 19, 0, SoftShapes, ThemeFont.SERIF_CLASSIC)
    GlobalThemeId.GAMER_RGB -> GlobalThemeSpec(id, dark(0xFF070812,0xFF101225,0xFF181B33,0xFF7CFF6B,0xFFB06CFF,0xFFEEF0FF,0xFF9AA0C8,0xFF2F3566, onPrimary = 0xFF071207), true, 18, 2, TacticalShapes, ThemeFont.TERMINAL)
    GlobalThemeId.MONO_BLACK -> GlobalThemeSpec(id, dark(0xFF050505,0xFF101010,0xFF181818,0xFFF2F2F2,0xFFBDBDBD,0xFFF2F2F2,0xFFA0A0A0,0xFF2E2E2E, onPrimary = 0xFF0A0A0A), true, 4, 2, TacticalShapes, ThemeFont.CLEAN)
    GlobalThemeId.MONO_WHITE -> GlobalThemeSpec(id, light(0xFFF7F7F7,0xFFFFFFFF,0xFFEDEDED,0xFF111111,0xFF5A5A5A,0xFF111111,0xFF5E5E5E,0xFFD0D0D0), false, 3, 0, SoftShapes, ThemeFont.CLEAN)
    GlobalThemeId.MONO_GRAY -> GlobalThemeSpec(id, dark(0xFF1A1A1A,0xFF242424,0xFF2E2E2E,0xFFE0E0E0,0xFFB0B0B0,0xFFF0F0F0,0xFFB8B8B8,0xFF444444, onPrimary = 0xFF111111), true, 10, 2, TacticalShapes, ThemeFont.CLEAN)
    GlobalThemeId.MONO_CONTRAST -> GlobalThemeSpec(id, dark(0xFF000000,0xFF0A0A0A,0xFF141414,0xFFFFFFFF,0xFFD0D0D0,0xFFFFFFFF,0xFFC0C0C0,0xFF4A4A4A, onPrimary = 0xFF000000), true, 4, 2, TacticalShapes, ThemeFont.TERMINAL)
    GlobalThemeId.LIGHT_CLASSIC -> GlobalThemeSpec(id, light(0xFFF4F6F8,0xFFFFFFFF,0xFFE8EEF2,0xFF1F6F78,0xFF2D8C7F,0xFF162126,0xFF5E707A,0xFFD0D9DF), false, 1, 0, SoftShapes, ThemeFont.CLEAN)
    GlobalThemeId.BOTANICAL -> GlobalThemeSpec(id, light(0xFFF5F3EA,0xFFFCFAF3,0xFFEAE7D8,0xFF3F6B46,0xFF7D9B5C,0xFF2A2E27,0xFF6B7264,0xFFC9CCB6), false, 1, 0, SoftShapes, ThemeFont.CLEAN)
    GlobalThemeId.DARK_CLASSIC -> GlobalThemeSpec(id, dark(0xFF0F1418,0xFF151C22,0xFF1D262E,0xFF38C6D9,0xFF7FE3A0,0xFFEAF2F6,0xFF93A6B2,0xFF2A3A45), true, 0, 0, TacticalShapes, ThemeFont.CLEAN)
    GlobalThemeId.GOTHIC_CLASSIC -> GlobalThemeSpec(id, dark(0xFF0A090B,0xFF141216,0xFF1E1A22,0xFFC2A878,0xFF8E6AAE,0xFFE8E0D4,0xFFA79B93,0xFF3A3042, onPrimary = 0xFF1A140A), true, 14, 0, TacticalShapes, ThemeFont.SERIF_CLASSIC)
    GlobalThemeId.CUSTOM_HUD -> GlobalThemeSpec(id, dark(0xFF05080A,0xFF0B1218,0xFF111D26,0xFF00E5FF,0xFF56F0A5,0xFFE6EDF3,0xFF7F96A3,0xFF1D3340), true, 0, 0, TacticalShapes, ThemeFont.TACTICAL)
}
