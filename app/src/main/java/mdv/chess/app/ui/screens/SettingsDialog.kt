package mdv.chess.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import mdv.chess.app.R
import mdv.chess.app.data.AppPrefs
import mdv.chess.app.data.StatsStore
import mdv.chess.app.engine.EngineManager
import mdv.chess.app.ui.chess.BoardPalettes
import mdv.chess.app.ui.chess.PieceSets
import mdv.chess.app.ui.components.Mono
import mdv.chess.app.ui.components.PillSelector

@Composable
fun SettingsDialog(
    prefs: AppPrefs,
    stats: StatsStore,
    engineManager: EngineManager,
    onDismiss: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    var confirmReset by remember { mutableStateOf(false) }
    val engineIds = remember { engineManager.engineIds() }
    val selectedEngineIndex = engineIds.indexOfFirst { it.key == engineManager.selectedEngineId().key }.coerceAtLeast(0)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = cs.background,
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.92f),
        ) {
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Ajustes", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text("Cerrar") }
                }

                SettingGroup("Apariencia") {
                    Text("Tema", style = MaterialTheme.typography.titleSmall)
                    PillSelector(
                        options = listOf("Sistema", "Claro", "Oscuro", "Gótico"),
                        selectedIndex = prefs.themeMode,
                        onSelect = prefs::updateThemeMode,
                        compact = true,
                        contentPadding = PaddingValues(0.dp),
                    )
                    Text("Conjunto de piezas", style = MaterialTheme.typography.titleSmall)
                    PillSelector(
                        options = PieceSets.map { it.name },
                        selectedIndex = prefs.pieceSet.coerceIn(PieceSets.indices),
                        onSelect = prefs::updatePieceSet,
                        compact = true,
                        contentPadding = PaddingValues(0.dp),
                    )
                    Text("Tablero", style = MaterialTheme.typography.titleSmall)
                    PillSelector(
                        options = BoardPalettes.map { it.name },
                        selectedIndex = prefs.boardPalette.coerceIn(BoardPalettes.indices),
                        onSelect = prefs::updateBoardPalette,
                        compact = true,
                        contentPadding = PaddingValues(0.dp),
                    )
                }

                SettingGroup("Interfaz") {
                    ToggleRow("Coordenadas", "Letras y números en el tablero", prefs.showCoordinates, prefs::updateShowCoordinates)
                    ToggleRow("Flecha del último movimiento", "Se dibuja sobre el tablero", prefs.showArrow, prefs::updateShowArrow)
                    ToggleRow("Vibración", "Respuesta táctil al mover", prefs.haptics, prefs::updateHaptics)
                }

                SettingGroup("Motor") {
                    PillSelector(
                        options = engineIds.map { it.name },
                        selectedIndex = selectedEngineIndex,
                        onSelect = { prefs.updateEngineKey(engineIds[it].key) },
                        compact = true,
                        contentPadding = PaddingValues(0.dp),
                    )
                    Text(
                        engineIds.getOrNull(selectedEngineIndex)?.description.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Mono("Calvin: incluido (MIT)", size = 11.sp, color = cs.primary)
                    Text(
                        "Calvin 6.1.1 corre en ART vía app_process; su NNUE fue adaptado a Android sin la Vector API.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                    Text(
                        "MDV Chess se distribuye bajo Apache-2.0. El código fuente está en el proyecto.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }

                SettingGroup("Datos") {
                    Mono(
                        "${stats.gamesPlayed} partidas · ${stats.wins}V ${stats.losses}D ${stats.draws}T · ${stats.puzzlesSolved} puzzles",
                        size = 11.sp,
                        color = cs.onSurfaceVariant,
                    )
                    TextButton(onClick = { confirmReset = true }) { Text("Reiniciar estadísticas", color = cs.error) }
                    TextButton(onClick = { prefs.clearLastGame() }) { Text("Borrar partida reciente") }
                }

                SettingGroup("Acerca de") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.ic_launcher_photo),
                            contentDescription = "MDV Chess",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                        Column(Modifier.padding(start = 10.dp)) {
                            Text("MDV Chess 0.3.0-alpha", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Mishifu",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                            )
                        }
                    }
                    Text(
                        "MDV Chess: Apache-2.0 · Calvin: MIT · " +
                            "Inter y JetBrains Mono: SIL OFL.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("¿Reiniciar estadísticas?") },
            text = { Text("Se borran partidas, victorias y progreso de puzzles. La biblioteca no se toca.") },
            confirmButton = {
                TextButton(onClick = {
                    stats.reset()
                    confirmReset = false
                }) { Text("Reiniciar", color = cs.error) }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun SettingGroup(title: String, content: @Composable () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Mono(title.uppercase(), size = 10.sp, color = cs.primary)
        content()
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
