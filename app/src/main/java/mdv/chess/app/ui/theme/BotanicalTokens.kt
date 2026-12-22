package mdv.chess.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Paleta semántica del sistema botánico.
 *
 * Los componentes no usan hexadecimales: leen estos roles (o `MaterialTheme`,
 * que se deriva de ellos). Dark y White comparten nombres y estructura; solo
 * cambian los valores.
 */
data class BotanicalPalette(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val glass: Color,
    val glassBorder: Color,
    val outline: Color,
    val text: Color,
    val textMuted: Color,
    val textFaint: Color,
    val leaf: Color,
    val moss: Color,
    val sage: Color,
    val crystal: Color,
    val amber: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val onLeaf: Color,
)

/** Invernadero nocturno: negro verdoso, grafito y cristal. */
val DarkBotanicalPalette = BotanicalPalette(
    background = Color(0xFF070B08),
    surface = Color(0xFF0E1510),
    surfaceElevated = Color(0xFF162019),
    glass = Color(0xFF121C15).copy(alpha = 0.70f),
    glassBorder = Color(0xFFA9C3A2).copy(alpha = 0.12f),
    outline = Color(0xFF27352B),
    text = Color(0xFFE9EFE5),
    textMuted = Color(0xFF9AAE96),
    textFaint = Color(0xFF6C7A69),
    leaf = Color(0xFF8FC47A),
    moss = Color(0xFF5F7F52),
    sage = Color(0xFFA9C3A2),
    crystal = Color(0xFF9FD8C4),
    amber = Color(0xFFD8A751),
    success = Color(0xFF7FA85E),
    warning = Color(0xFFD8A751),
    error = Color(0xFFD96A76),
    onLeaf = Color(0xFF0B1508),
)

/** Herbario de día: marfil cálido, salvia y musgo. */
val WhiteBotanicalPalette = BotanicalPalette(
    background = Color(0xFFF4F1E8),
    surface = Color(0xFFFBF9F2),
    surfaceElevated = Color(0xFFECE7DA),
    glass = Color(0xFFFFFFFF).copy(alpha = 0.55f),
    glassBorder = Color(0xFF3F6B46).copy(alpha = 0.14f),
    outline = Color(0xFFC7CBB4),
    text = Color(0xFF23291F),
    textMuted = Color(0xFF5E6656),
    textFaint = Color(0xFF7A8172),
    leaf = Color(0xFF3F6B46),
    moss = Color(0xFF5E7F4F),
    sage = Color(0xFF8FA982),
    crystal = Color(0xFF3F6B60),
    amber = Color(0xFF8A6414),
    success = Color(0xFF4E7A45),
    warning = Color(0xFF8A6414),
    error = Color(0xFFB3263B),
    onLeaf = Color(0xFFFFFFFF),
)

fun botanicalPalette(dark: Boolean): BotanicalPalette =
    if (dark) DarkBotanicalPalette else WhiteBotanicalPalette

/** Paleta activa para componentes que necesitan roles extra (cristal, salvia). */
val LocalBotanicalPalette = staticCompositionLocalOf { WhiteBotanicalPalette }

/** Modo oscuro efectivo del sistema botánico. */
val LocalBotanicalDark = staticCompositionLocalOf { false }

/**
 * Proyecta la paleta semántica sobre los roles de Material 3 para que los
 * componentes existentes (`Button`, `Text`, `Switch`…) sigan funcionando.
 */
fun BotanicalPalette.toColorScheme(dark: Boolean): ColorScheme {
    val onSecondary = if (dark) Color(0xFF06130F) else Color.White
    val onTertiary = if (dark) Color(0xFF1A1204) else Color.White
    val onError = if (dark) Color(0xFF1A0508) else Color.White
    return if (dark) {
        darkColorScheme(
            primary = leaf,
            onPrimary = onLeaf,
            primaryContainer = surfaceElevated,
            onPrimaryContainer = text,
            secondary = crystal,
            onSecondary = onSecondary,
            secondaryContainer = surfaceElevated,
            onSecondaryContainer = text,
            tertiary = amber,
            onTertiary = onTertiary,
            background = background,
            onBackground = text,
            surface = surface,
            onSurface = text,
            surfaceVariant = surfaceElevated,
            onSurfaceVariant = textMuted,
            surfaceTint = leaf,
            outline = outline,
            outlineVariant = outline.copy(alpha = 0.5f),
            error = error,
            onError = onError,
        )
    } else {
        lightColorScheme(
            primary = leaf,
            onPrimary = onLeaf,
            primaryContainer = surfaceElevated,
            onPrimaryContainer = text,
            secondary = crystal,
            onSecondary = onSecondary,
            secondaryContainer = surfaceElevated,
            onSecondaryContainer = text,
            tertiary = amber,
            onTertiary = onTertiary,
            background = background,
            onBackground = text,
            surface = surface,
            onSurface = text,
            surfaceVariant = surfaceElevated,
            onSurfaceVariant = textMuted,
            surfaceTint = leaf,
            outline = outline,
            outlineVariant = outline.copy(alpha = 0.5f),
            error = error,
            onError = onError,
        )
    }
}

/** Formas: sobrias para datos, orgánicas solo en héroes (ver DESIGN_SYSTEM). */
val BotanicalShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

/**
 * Tipografía: Cinzel para titulares (lectura de herbario), Inter para
 * interfaz y JetBrains Mono para datos. Sin fuentes nuevas.
 */
val BotanicalTypography = MdvTypography.copy(
    displayLarge = MdvTypography.displayLarge.copy(fontFamily = CinzelFamily, letterSpacing = 0.sp),
    displayMedium = MdvTypography.displayMedium.copy(fontFamily = CinzelFamily, letterSpacing = 0.sp),
    headlineLarge = MdvTypography.headlineLarge.copy(fontFamily = CinzelFamily, letterSpacing = 0.sp),
    headlineMedium = MdvTypography.headlineMedium.copy(fontFamily = CinzelFamily, letterSpacing = 0.sp),
    headlineSmall = MdvTypography.headlineSmall.copy(fontFamily = CinzelFamily, letterSpacing = 0.2.sp),
)
