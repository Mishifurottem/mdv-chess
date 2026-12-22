package mdv.chess.app.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import mdv.chess.app.R

/** Inter (OFL) para textos; JetBrains Mono (OFL) para datos del motor y cifras. */
val InterFamily = FontFamily(
    Font(R.font.inter, FontWeight.Light),
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold),
)

val MonoFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.Bold),
)

val OrbitronFamily = FontFamily(
    Font(R.font.orbitron_medium, FontWeight.Medium),
    Font(R.font.orbitron_medium, FontWeight.SemiBold),
    Font(R.font.orbitron_bold, FontWeight.Bold),
)

val Vt323Family = FontFamily(
    Font(R.font.vt323_regular, FontWeight.Normal),
    Font(R.font.vt323_regular, FontWeight.Medium),
)

val CinzelFamily = FontFamily(
    Font(R.font.cinzel_semibold, FontWeight.SemiBold),
    Font(R.font.cinzel_bold, FontWeight.Bold),
    Font(R.font.cinzel_semibold, FontWeight.Medium),
)

val FredokaFamily = FontFamily(
    Font(R.font.fredoka_medium, FontWeight.Medium),
    Font(R.font.fredoka_medium, FontWeight.Normal),
    Font(R.font.fredoka_bold, FontWeight.Bold),
    Font(R.font.fredoka_bold, FontWeight.SemiBold),
)

/** Estilo monoespaciado de datos (evaluación, reloj, profundidad, nodos). */
val MonoTextStyle = TextStyle(
    fontFamily = MonoFamily,
    fontSize = 13.sp,
    fontWeight = FontWeight.Normal,
    letterSpacing = 0.3.sp,
)

val MdvTypography = Typography(
    displayLarge = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.SemiBold, fontSize = 42.sp, letterSpacing = (-1.2).sp),
    displayMedium = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.SemiBold, fontSize = 34.sp, letterSpacing = (-0.8).sp),
    headlineLarge = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, letterSpacing = (-0.4).sp),
    headlineSmall = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
    titleLarge = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
    titleMedium = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Medium, fontSize = 16.sp),
    titleSmall = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp),
    bodyLarge = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, letterSpacing = 0.4.sp),
    labelSmall = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Medium, fontSize = 10.sp, letterSpacing = 0.6.sp),
)

private val DarkColors = darkColorScheme(
    primary = MdvColors.primary,
    onPrimary = Color(0xFF03150C),
    primaryContainer = Color(0xFF123021),
    onPrimaryContainer = MdvColors.primary,
    secondary = MdvColors.cyan,
    onSecondary = Color(0xFF02141A),
    tertiary = MdvColors.warning,
    onTertiary = Color(0xFF1A1204),
    background = MdvColors.bg,
    onBackground = MdvColors.text,
    surface = MdvColors.surface,
    onSurface = MdvColors.text,
    surfaceVariant = MdvColors.elevated,
    onSurfaceVariant = MdvColors.textSecondary,
    outline = MdvColors.outline,
    error = MdvColors.error,
    onError = Color(0xFF1A0508),
)

private val GothicColors = darkColorScheme(
    primary = MdvColors.gothicPrimary,
    onPrimary = Color(0xFF1A1305),
    primaryContainer = Color(0xFF2B2314),
    onPrimaryContainer = MdvColors.gothicPrimary,
    secondary = MdvColors.gothicSecondary,
    onSecondary = Color(0xFFF4EDE4),
    tertiary = Color(0xFF8C9A7A),
    onTertiary = Color(0xFF10140C),
    background = MdvColors.gothicBg,
    onBackground = MdvColors.gothicText,
    surface = MdvColors.gothicSurface,
    onSurface = MdvColors.gothicText,
    surfaceVariant = MdvColors.gothicElevated,
    onSurfaceVariant = MdvColors.gothicTextSecondary,
    outline = MdvColors.gothicOutline,
    error = Color(0xFFC75B67),
    onError = Color(0xFF1A0508),
)

private val LightColors = lightColorScheme(
    primary = MdvColors.lightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCDEBDD),
    onPrimaryContainer = Color(0xFF06301C),
    secondary = Color(0xFF187A93),
    onSecondary = Color.White,
    tertiary = Color(0xFF8A6414),
    background = MdvColors.lightBg,
    onBackground = MdvColors.lightText,
    surface = MdvColors.lightSurface,
    onSurface = MdvColors.lightText,
    surfaceVariant = MdvColors.lightElevated,
    onSurfaceVariant = MdvColors.lightSecondary,
    outline = Color(0xFFC4D0C9),
    error = Color(0xFFB3263B),
    onError = Color.White,
)

/** Títulos en serif del sistema; cuerpo en Inter y datos en monoespaciada. */
private val SerifFamily = FontFamily.Serif

val GothicTypography = MdvTypography.copy(
    displayLarge = MdvTypography.displayLarge.copy(fontFamily = SerifFamily, letterSpacing = 0.sp),
    displayMedium = MdvTypography.displayMedium.copy(fontFamily = SerifFamily, letterSpacing = 0.sp),
    headlineLarge = MdvTypography.headlineLarge.copy(fontFamily = SerifFamily, letterSpacing = 0.sp),
    headlineMedium = MdvTypography.headlineMedium.copy(fontFamily = SerifFamily, letterSpacing = 0.sp),
    headlineSmall = MdvTypography.headlineSmall.copy(fontFamily = SerifFamily),
    titleLarge = MdvTypography.titleLarge.copy(fontFamily = SerifFamily, letterSpacing = 0.4.sp),
    titleMedium = MdvTypography.titleMedium.copy(fontFamily = SerifFamily, letterSpacing = 0.3.sp),
    labelMedium = MdvTypography.labelMedium.copy(letterSpacing = 0.8.sp),
    labelSmall = MdvTypography.labelSmall.copy(letterSpacing = 1.sp),
)

val TerminalTypography = MdvTypography.copy(
    displayLarge = MdvTypography.displayLarge.copy(fontFamily = OrbitronFamily, letterSpacing = 0.sp),
    displayMedium = MdvTypography.displayMedium.copy(fontFamily = OrbitronFamily, letterSpacing = 0.sp),
    headlineLarge = MdvTypography.headlineLarge.copy(fontFamily = OrbitronFamily, letterSpacing = 0.2.sp),
    headlineMedium = MdvTypography.headlineMedium.copy(fontFamily = OrbitronFamily, letterSpacing = 0.2.sp),
    headlineSmall = MdvTypography.headlineSmall.copy(fontFamily = OrbitronFamily),
    titleLarge = MdvTypography.titleLarge.copy(fontFamily = OrbitronFamily),
    titleMedium = MdvTypography.titleMedium.copy(fontFamily = MonoFamily),
    bodyLarge = MdvTypography.bodyLarge.copy(fontFamily = InterFamily),
    bodyMedium = MdvTypography.bodyMedium.copy(fontFamily = InterFamily),
    labelMedium = MdvTypography.labelMedium.copy(fontFamily = MonoFamily, letterSpacing = 0.8.sp),
    labelSmall = MdvTypography.labelSmall.copy(fontFamily = MonoFamily, letterSpacing = 1.sp),
)

val CleanTypography = MdvTypography

val PlayfulTypography = MdvTypography.copy(
    displayLarge = MdvTypography.displayLarge.copy(fontFamily = FredokaFamily, letterSpacing = 0.sp),
    displayMedium = MdvTypography.displayMedium.copy(fontFamily = FredokaFamily, letterSpacing = 0.sp),
    headlineLarge = MdvTypography.headlineLarge.copy(fontFamily = FredokaFamily, fontWeight = FontWeight.Bold),
    headlineMedium = MdvTypography.headlineMedium.copy(fontFamily = FredokaFamily, fontWeight = FontWeight.Bold),
    headlineSmall = MdvTypography.headlineSmall.copy(fontFamily = FredokaFamily),
    titleLarge = MdvTypography.titleLarge.copy(fontFamily = FredokaFamily, fontWeight = FontWeight.SemiBold),
    titleMedium = MdvTypography.titleMedium.copy(fontFamily = FredokaFamily),
    bodyLarge = MdvTypography.bodyLarge.copy(fontFamily = FredokaFamily),
    bodyMedium = MdvTypography.bodyMedium.copy(fontFamily = FredokaFamily),
    labelLarge = MdvTypography.labelLarge.copy(fontFamily = FredokaFamily),
)

val RetroTypography = MdvTypography.copy(
    displayLarge = MdvTypography.displayLarge.copy(fontFamily = Vt323Family, fontSize = 52.sp, letterSpacing = 0.sp),
    displayMedium = MdvTypography.displayMedium.copy(fontFamily = Vt323Family, fontSize = 42.sp),
    headlineLarge = MdvTypography.headlineLarge.copy(fontFamily = Vt323Family, fontSize = 36.sp),
    headlineMedium = MdvTypography.headlineMedium.copy(fontFamily = Vt323Family, fontSize = 30.sp),
    headlineSmall = MdvTypography.headlineSmall.copy(fontFamily = Vt323Family, fontSize = 26.sp),
    titleLarge = MdvTypography.titleLarge.copy(fontFamily = Vt323Family, fontSize = 24.sp),
    titleMedium = MdvTypography.titleMedium.copy(fontFamily = Vt323Family, fontSize = 20.sp),
    bodyLarge = MdvTypography.bodyLarge.copy(fontFamily = Vt323Family, fontSize = 20.sp),
    bodyMedium = MdvTypography.bodyMedium.copy(fontFamily = Vt323Family, fontSize = 18.sp),
    bodySmall = MdvTypography.bodySmall.copy(fontFamily = Vt323Family, fontSize = 16.sp),
    labelLarge = MdvTypography.labelLarge.copy(fontFamily = Vt323Family, fontSize = 18.sp),
    labelMedium = MdvTypography.labelMedium.copy(fontFamily = Vt323Family, fontSize = 16.sp),
    labelSmall = MdvTypography.labelSmall.copy(fontFamily = Vt323Family, fontSize = 14.sp),
)

val ClassicSerifTypography = MdvTypography.copy(
    displayLarge = MdvTypography.displayLarge.copy(fontFamily = CinzelFamily, letterSpacing = 0.sp),
    displayMedium = MdvTypography.displayMedium.copy(fontFamily = CinzelFamily, letterSpacing = 0.sp),
    headlineLarge = MdvTypography.headlineLarge.copy(fontFamily = CinzelFamily),
    headlineMedium = MdvTypography.headlineMedium.copy(fontFamily = CinzelFamily),
    headlineSmall = MdvTypography.headlineSmall.copy(fontFamily = CinzelFamily),
    titleLarge = MdvTypography.titleLarge.copy(fontFamily = CinzelFamily),
    titleMedium = MdvTypography.titleMedium.copy(fontFamily = CinzelFamily),
)

private val GothicShapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(3.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(5.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(7.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(9.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
)

private val AppShapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
)

@Composable
fun MdvTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    gothic: Boolean = false,
    content: @Composable () -> Unit,
) {
    MdvTheme(
        globalThemeId = GlobalThemeId.CUSTOM_HUD,
        customDark = darkTheme,
        customGothic = gothic,
        content = content,
    )
}

@Composable
fun MdvTheme(
    globalThemeId: GlobalThemeId,
    customDark: Boolean = isSystemInDarkTheme(),
    customGothic: Boolean = false,
    content: @Composable () -> Unit,
) {
    val spec = globalThemeSpec(globalThemeId)
    val botanical = globalThemeId == GlobalThemeId.BOTANICAL
    val palette = botanicalPalette(customDark)
    val scheme = when {
        botanical -> palette.toColorScheme(customDark)
        globalThemeId == GlobalThemeId.CUSTOM_HUD -> when {
            customGothic -> GothicColors
            customDark -> DarkColors
            else -> LightColors
        }
        else -> spec.scheme
    }
    val shapes = when {
        botanical -> BotanicalShapes
        globalThemeId == GlobalThemeId.CUSTOM_HUD && customGothic -> GothicShapes
        globalThemeId == GlobalThemeId.CUSTOM_HUD -> AppShapes
        else -> spec.shapes
    }
    val typo = when {
        botanical -> BotanicalTypography
        globalThemeId == GlobalThemeId.CUSTOM_HUD && customGothic -> GothicTypography
        globalThemeId == GlobalThemeId.CUSTOM_HUD -> MdvTypography
        else -> when (spec.font) {
            ThemeFont.TERMINAL -> TerminalTypography
            ThemeFont.SERIF_CLASSIC -> GothicTypography
            ThemeFont.CLEAN -> CleanTypography
            ThemeFont.RETRO -> RetroTypography
            ThemeFont.PLAYFUL -> PlayfulTypography
            ThemeFont.TACTICAL -> MdvTypography
        }
    }
    // Los iconos de la barra de estado siguen la luz del tema activo.
    SystemBarAppearance(dark = scheme.background.luminance() < 0.4f)
    CompositionLocalProvider(
        // Sin Surface que fije el color, el contenido hereda negro por defecto:
        // en tema oscuro eso oculta el texto. El tema define el rol correcto.
        LocalContentColor provides scheme.onBackground,
        LocalGlobalThemeId provides globalThemeId,
        LocalBotanicalPalette provides if (botanical) palette else WhiteBotanicalPalette,
        LocalBotanicalDark provides (botanical && customDark),
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = typo,
            shapes = shapes,
            content = content,
        )
    }
}


/** Ajusta el contraste del cromo del sistema (hora, batería, gestos) al tema. */
@Composable
private fun SystemBarAppearance(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    var context: Context = view.context
    while (context is ContextWrapper && context !is Activity) context = context.baseContext
    val activity = context as? Activity ?: return
    SideEffect {
        WindowCompat.getInsetsController(activity.window, view).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
}
