package mdv.chess.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mdv.chess.app.data.AppPrefs
import mdv.chess.app.data.PrimaryThemeChoice
import mdv.chess.app.data.ThemeFamily
import mdv.chess.app.data.ThemePolicy
import mdv.chess.app.ui.theme.BotanicalPalette
import mdv.chess.app.ui.theme.DarkBotanicalPalette
import mdv.chess.app.ui.theme.GlobalThemeId
import mdv.chess.app.ui.theme.WhiteBotanicalPalette

/**
 * Selector principal de identidad: Sistema · White Botanical · Dark Botanical.
 *
 * Es la única entrada visible para el tema botánico. Los 23 temas heredados y
 * el personalizado viven en la sección avanzada de cada pantalla anfitriona.
 * Si hay un tema heredado activo se muestra un aviso y la vuelta a botánico sin
 * tocar la preferencia guardada.
 */
@Composable
fun PrimaryThemeSelector(
    prefs: AppPrefs,
    modifier: Modifier = Modifier,
    labelColor: Color = MaterialTheme.colorScheme.onSurface,
    mutedColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    surfaceColor: Color = MaterialTheme.colorScheme.surface,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    val family = ThemePolicy.familyOf(prefs.globalThemeKey)
    val choice = ThemePolicy.primaryChoice(prefs.globalThemeKey, prefs.themeMode)

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Identidad botánica", style = MaterialTheme.typography.titleSmall, color = labelColor)
        Text(
            "Elige la luz. La estructura, las plantas y los gatos son los mismos.",
            style = MaterialTheme.typography.bodySmall,
            color = mutedColor,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PrimaryThemeTile(
                label = "Sistema",
                primary = WhiteBotanicalPalette,
                secondary = DarkBotanicalPalette,
                selected = choice == PrimaryThemeChoice.SYSTEM,
                onClick = { prefs.updatePrimaryTheme(PrimaryThemeChoice.SYSTEM) },
                modifier = Modifier.weight(1f),
                borderColor = borderColor,
                surfaceColor = surfaceColor,
                labelColor = labelColor,
                accentColor = accentColor,
            )
            PrimaryThemeTile(
                label = "White Botanical",
                primary = WhiteBotanicalPalette,
                secondary = null,
                selected = choice == PrimaryThemeChoice.WHITE,
                onClick = { prefs.updatePrimaryTheme(PrimaryThemeChoice.WHITE) },
                modifier = Modifier.weight(1f),
                borderColor = borderColor,
                surfaceColor = surfaceColor,
                labelColor = labelColor,
                accentColor = accentColor,
            )
            PrimaryThemeTile(
                label = "Dark Botanical",
                primary = DarkBotanicalPalette,
                secondary = null,
                selected = choice == PrimaryThemeChoice.DARK,
                onClick = { prefs.updatePrimaryTheme(PrimaryThemeChoice.DARK) },
                modifier = Modifier.weight(1f),
                borderColor = borderColor,
                surfaceColor = surfaceColor,
                labelColor = labelColor,
                accentColor = accentColor,
            )
        }
        if (family == ThemeFamily.LEGACY || family == ThemeFamily.CUSTOM) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.08f))
                    .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Tema heredado activo: ${GlobalThemeId.fromKey(prefs.globalThemeKey).title}",
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { prefs.updateGlobalThemeKey(ThemePolicy.BOTANICAL_KEY) }) {
                    Text("Volver a botánico", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun PrimaryThemeTile(
    label: String,
    primary: BotanicalPalette,
    secondary: BotanicalPalette?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
    borderColor: Color,
    surfaceColor: Color,
    labelColor: Color,
    accentColor: Color,
) {
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier
            .clip(shape)
            .border(if (selected) 2.dp else 1.dp, if (selected) accentColor else borderColor.copy(alpha = 0.7f), shape)
            .background(surfaceColor)
            .clickable(onClick = onClick)
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth().height(42.dp).clip(RoundedCornerShape(6.dp))) {
            TileSwatch(primary, Modifier.weight(1f))
            if (secondary != null) TileSwatch(secondary, Modifier.weight(1f))
        }
        Spacer(Modifier.height(5.dp))
        Text(
            label,
            fontSize = 9.sp,
            lineHeight = 11.sp,
            color = labelColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun RowScope.TileSwatch(palette: BotanicalPalette, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxHeight().background(palette.background), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(palette.leaf))
            Box(Modifier.width(22.dp).height(2.dp).background(palette.text.copy(alpha = 0.55f)))
        }
    }
}
