package mdv.chess.app.ui.screens

import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mdv.chess.app.BuildConfig
import mdv.chess.app.R
import mdv.chess.app.data.AppPrefs
import mdv.chess.app.data.StatsStore
import mdv.chess.app.data.db.LocalData
import mdv.chess.app.data.db.backup.BackupMode
import mdv.chess.app.data.db.backup.SafBackupService
import mdv.chess.app.engine.EngineManager
import mdv.chess.app.ui.chess.BoardPalettes
import mdv.chess.app.ui.chess.PieceSets
import mdv.chess.app.ui.chess.pieceGlyph
import mdv.chess.app.ui.components.Mono
import mdv.chess.app.ui.components.PillSelector
import mdv.chess.app.ui.components.PrimaryThemeSelector
import mdv.chess.app.ui.theme.GlobalThemeId
import mdv.chess.app.ui.theme.globalThemeSpec

@Composable
fun SettingsDialog(
    prefs: AppPrefs,
    stats: StatsStore,
    engineManager: EngineManager,
    onDismiss: () -> Unit,
    onRepeatTour: () -> Unit = {},
) {
    val cs = MaterialTheme.colorScheme
    var confirmReset by remember { mutableStateOf(false) }
    val engineIds = remember { engineManager.engineIds() }
    val selectedEngineIndex = engineIds.indexOfFirst { it.key == engineManager.selectedEngineId().key }.coerceAtLeast(0)
    val selectedGlobal = GlobalThemeId.fromKey(prefs.globalThemeKey)
    // La pareja botánica se presenta arriba; aquí quedan los 23 heredados + personalizado.
    val legacyThemes = remember {
        GlobalThemeId.presets.filterNot { it == GlobalThemeId.BOTANICAL } + GlobalThemeId.CUSTOM_HUD
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var exportMode by remember { mutableIntStateOf(0) }
    var backupMessage by remember { mutableStateOf<String?>(null) }
    var confirmRestore by remember { mutableStateOf(false) }

    fun backupService() = SafBackupService(context, LocalData.database(context), BuildConfig.VERSION_NAME)

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                // NonCancellable: cerrar el diálogo no corta a medias la escritura del ZIP.
                backupMessage = withContext(Dispatchers.IO + NonCancellable) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { output ->
                            backupService().export(
                                if (exportMode == 0) BackupMode.FULL else BackupMode.CHARACTERS,
                                output,
                            )
                        } ?: error("No se pudo abrir el destino")
                        "Respaldo exportado"
                    }.getOrElse { "Error al exportar: ${it.message}" }
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                // NonCancellable: una restauración no se puede interrumpir a medias.
                backupMessage = withContext(Dispatchers.IO + NonCancellable) {
                    runCatching {
                        val size = context.contentResolver
                            .query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)
                            ?.use { cursor ->
                                if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getLong(0) else null
                            }
                        val report = context.contentResolver.openInputStream(uri)?.use { input ->
                            backupService().import(input, size)
                        } ?: error("No se pudo abrir el archivo")
                        "Restaurado (${report.mode.wire}): ${report.counts.values.sum()} filas" +
                            (report.migratedFrom?.let { " · migrado desde v$it" } ?: "")
                    }.getOrElse { "Error al importar: ${it.message}" }
                }
            }
        }
    }

    fun applyGlobalTheme(id: GlobalThemeId) {
        prefs.updateGlobalThemeKey(id.key)
        val spec = globalThemeSpec(id)
        if (id != GlobalThemeId.CUSTOM_HUD) {
            prefs.updateBoardPalette(spec.boardPaletteIndex)
            prefs.updatePieceSet(spec.pieceSetIndex)
        }
    }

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

                SettingGroup("Identidad visual") {
                    PrimaryThemeSelector(prefs = prefs)
                    Spacer(Modifier.height(4.dp))
                    Collapsible("Avanzado · temas heredados", initiallyOpen = false) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            legacyThemes.forEach { id ->
                                val selected = selectedGlobal == id
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.dp, if (selected) cs.primary else cs.outline.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                        .background(if (selected) cs.primary.copy(alpha = 0.08f) else Color.Transparent)
                                        .clickable { applyGlobalTheme(id) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(id.title, style = MaterialTheme.typography.bodyMedium, color = if (selected) cs.primary else cs.onSurface)
                                        Text(id.subtitle, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                                    }
                                    if (selected) Text("●", color = cs.primary)
                                }
                            }
                        }
                    }

                    if (selectedGlobal == GlobalThemeId.CUSTOM_HUD) {
                        Spacer(Modifier.height(4.dp))
                        Collapsible("Base visual (Sistema / Claro / Oscuro / Gótico)", initiallyOpen = true) {
                            PillSelector(
                                options = listOf("Sistema", "Claro", "Oscuro", "Gótico"),
                                selectedIndex = prefs.themeMode.coerceIn(0, 3),
                                onSelect = { prefs.updateThemeMode(it) },
                                compact = true,
                                contentPadding = PaddingValues(0.dp),
                            )
                        }

                        Collapsible("Piezas", initiallyOpen = false) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            PieceSets.forEachIndexed { i, ps ->
                                val selected = prefs.pieceSet == i
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(1.dp, if (selected) cs.primary else cs.outline.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                        .background(if (selected) cs.primary.copy(alpha = 0.08f) else Color.Transparent)
                                        .clickable { prefs.updatePieceSet(i) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(ps.name, style = MaterialTheme.typography.bodySmall, color = if (selected) cs.primary else cs.onSurface, modifier = Modifier.weight(1f))
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (ps.assetFolder != null) {
                                            val ctx = androidx.compose.ui.platform.LocalContext.current
                                            val preview = remember(ps.assetFolder) {
                                                listOf("wk","wq","bk","bq").mapNotNull { name ->
                                                    runCatching {
                                                        ctx.assets.open("pieces/${ps.assetFolder}/$name.png").use {
                                                            android.graphics.BitmapFactory.decodeStream(it)?.asImageBitmap()
                                                        }
                                                    }.getOrNull()
                                                }
                                            }
                                            preview.forEach { bmp ->
                                                Image(bitmap = bmp, contentDescription = null, modifier = Modifier.size(18.dp))
                                            }
                                        } else {
                                            listOf('K','Q','R','N').forEach { pch ->
                                                Text(pieceGlyph(pch, ps), color = cs.onSurface, fontSize = 16.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        }

                        Collapsible("Tablero", initiallyOpen = false) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            BoardPalettes.forEachIndexed { i, pal ->
                                val selected = prefs.boardPalette == i
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(1.dp, if (selected) cs.primary else cs.outline.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                        .background(if (selected) cs.primary.copy(alpha = 0.08f) else Color.Transparent)
                                        .clickable { prefs.updateBoardPalette(i) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(pal.name, style = MaterialTheme.typography.bodySmall, color = if (selected) cs.primary else cs.onSurface, modifier = Modifier.weight(1f))
                                    Row {
                                        listOf(pal.light, pal.dark, pal.light, pal.dark).forEach { c ->
                                            Box(Modifier.size(16.dp).background(c))
                                        }
                                    }
                                }
                            }
                        }
                        }
                    }
                }

                SettingGroup("Interfaz") {
                    ToggleRow("Coordenadas", "Letras y números en el tablero", prefs.showCoordinates, prefs::updateShowCoordinates)
                    ToggleRow("Flecha del último movimiento", "Se dibuja sobre el tablero", prefs.showArrow, prefs::updateShowArrow)
                    ToggleRow("Vibración", "Respuesta táctil al mover", prefs.haptics, prefs::updateHaptics)
                    ToggleRow("Sonidos", "Audio al mover y navegar", prefs.sounds, prefs::updateSounds)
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
                }

                SettingGroup("Sistema de bienvenida") {
                    Text(
                        "La bienvenida se muestra solo en la primera ejecución. La pantalla de arranque aparece en cada inicio en frío.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                    ToggleRow("Bienvenida activada", "Mostrar asistente en la primera ejecución", prefs.welcomeEnabled) { prefs.updateWelcomeEnabled(it) }
                    ToggleRow("Animaciones de bienvenida", "Transiciones dentro del asistente", prefs.welcomeAnimations) { prefs.updateWelcomeAnimations(it) }
                    ToggleRow("Animaciones de arranque", "Animación de progreso en el inicio", prefs.bootAnimations) { prefs.updateBootAnimations(it) }
                    Text("Variante visual (monocroma)", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                    PillSelector(
                        options = listOf("Negro", "Gris", "Contraste"),
                        selectedIndex = prefs.welcomeVariant.coerceIn(0, 2),
                        onSelect = { prefs.updateWelcomeVariant(it) },
                        compact = true,
                        contentPadding = PaddingValues(0.dp),
                    )
                    TextButton(onClick = onRepeatTour) { Text("Repetir asistente de bienvenida") }
                }

                SettingGroup("Datos") {
                    Mono(
                        "${stats.gamesPlayed} partidas · ${stats.wins}V ${stats.losses}D ${stats.draws}T · ${stats.puzzlesSolved} puzzles",
                        size = 11.sp,
                        color = cs.onSurfaceVariant,
                    )
                    TextButton(onClick = { confirmReset = true }) { Text("Reiniciar estadísticas", color = cs.error) }
                    TextButton(onClick = { prefs.clearLastGame() }) { Text("Borrar partida reciente") }

                    Text(
                        "Respaldo de la base local (ZIP)",
                        style = MaterialTheme.typography.labelMedium,
                        color = cs.onSurfaceVariant,
                    )
                    PillSelector(
                        options = listOf("Completo", "Personajes"),
                        selectedIndex = exportMode,
                        onSelect = { exportMode = it },
                        compact = true,
                        contentPadding = PaddingValues(0.dp),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = {
                            exportLauncher.launch(
                                if (exportMode == 0) "mdv-chess-respaldo.zip" else "mdv-chess-personajes.zip",
                            )
                        }) { Text("Exportar") }
                        TextButton(onClick = { confirmRestore = true }) {
                            Text("Importar", color = cs.error)
                        }
                    }
                    backupMessage?.let {
                        Mono(it, size = 10.sp, color = cs.onSurfaceVariant)
                    }
                }

                SettingGroup("Acerca de") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.ic_launcher_photo),
                            contentDescription = "ZYVRAX",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                        Column(Modifier.padding(start = 10.dp)) {
                            Text("ZYVRAX ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleSmall)
                            Text("Osis", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                        }
                    }
                    Text(
                        "ZYVRAX: Apache-2.0 · Fuentes (SIL OFL): Inter, JetBrains Mono, Orbitron, VT323, Cinzel, Fredoka.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (confirmRestore) {
        AlertDialog(
            onDismissRequest = { confirmRestore = false },
            containerColor = cs.surface,
            title = { Text("Restaurar respaldo") },
            text = {
                Text(
                    "Se reemplazan los datos de la base local por los del archivo elegido. " +
                        "Si algo falla, no se cambia nada. La biblioteca de archivos y los ajustes no se tocan.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmRestore = false
                    importLauncher.launch(arrayOf("*/*"))
                }) { Text("Elegir archivo", color = cs.error) }
            },
            dismissButton = { TextButton(onClick = { confirmRestore = false }) { Text("Cancelar") } },
        )
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = cs.surface,
            title = { Text("Reiniciar estadísticas") },
            text = { Text("Se borran partidas, victorias y puzzles. La biblioteca no se toca.") },
            confirmButton = {
                TextButton(onClick = { stats.reset(); confirmReset = false }) { Text("Reiniciar", color = cs.error) }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun Collapsible(title: String, initiallyOpen: Boolean = false, content: @Composable () -> Unit) {
    val cs = MaterialTheme.colorScheme
    var open by remember { mutableStateOf(initiallyOpen) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { open = !open }
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Text(if (open) "▾" else "▸", color = cs.onSurfaceVariant)
        }
        AnimatedVisibility(visible = open) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
        }
    }
}

@Composable
private fun SettingGroup(title: String, content: @Composable () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = cs.primary)
        content()
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, value: Boolean, onChange: (Boolean) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
        Switch(checked = value, onCheckedChange = onChange)
    }
}
