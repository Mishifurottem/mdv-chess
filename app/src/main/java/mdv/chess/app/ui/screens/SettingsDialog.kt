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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import mdv.chess.app.ui.components.MdvButton
import mdv.chess.app.ui.components.MdvButtonSize
import mdv.chess.app.ui.components.MdvButtonVariant
import mdv.chess.app.ui.components.MdvDialog
import mdv.chess.app.ui.components.MdvListRow
import mdv.chess.app.ui.components.MdvToggleRow
import mdv.chess.app.ui.components.Memorial
import mdv.chess.app.ui.components.Mono
import mdv.chess.app.ui.components.PillSelector
import mdv.chess.app.ui.components.PrimaryThemeSelector
import mdv.chess.app.ui.motion.mdvPressable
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
    // Los temas heredados no se muestran en la vista normal: se desbloquean
    // con 7 toques en la versión (gesto clásico de desarrollador).
    var developerUnlocked by remember { mutableStateOf(false) }
    var versionTaps by remember { mutableIntStateOf(0) }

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
        Column(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(18.dp))
                .background(cs.background)
                .border(1.dp, cs.outline.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ajustes", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                MdvButton(
                    "Cerrar",
                    onClick = onDismiss,
                    variant = MdvButtonVariant.Ghost,
                    size = MdvButtonSize.Sm,
                )
            }

                SettingGroup("Identidad visual") {
                    PrimaryThemeSelector(prefs = prefs)
                    Spacer(Modifier.height(4.dp))
                    if (developerUnlocked) {
                    Collapsible("Avanzado · temas heredados", initiallyOpen = false) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            legacyThemes.forEach { id ->
                                val selected = selectedGlobal == id
                                MdvListRow(
                                    title = id.title,
                                    subtitle = id.subtitle,
                                    selected = selected,
                                    onClick = { applyGlobalTheme(id) },
                                )
                            }
                        }
                    }
                    } else {
                        Text(
                            "Los temas heredados están ocultos. Toca 7 veces la versión en “Acerca de” para mostrarlos.",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                        )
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
                                MdvListRow(
                                    title = ps.name,
                                    selected = selected,
                                    compact = true,
                                    onClick = { prefs.updatePieceSet(i) },
                                    trailing = {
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
                                    },
                                )
                            }
                        }
                        }

                        Collapsible("Tablero", initiallyOpen = false) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            BoardPalettes.forEachIndexed { i, pal ->
                                val selected = prefs.boardPalette == i
                                MdvListRow(
                                    title = pal.name,
                                    selected = selected,
                                    compact = true,
                                    onClick = { prefs.updateBoardPalette(i) },
                                    trailing = {
                                        Row {
                                            listOf(pal.light, pal.dark, pal.light, pal.dark).forEach { c ->
                                                Box(Modifier.size(16.dp).background(c))
                                            }
                                        }
                                    },
                                )
                            }
                        }
                        }
                    }
                }

                SettingGroup("Interfaz") {
                    MdvToggleRow("Coordenadas", "Letras y números en el tablero", prefs.showCoordinates, prefs::updateShowCoordinates)
                    MdvToggleRow("Flecha del último movimiento", "Se dibuja sobre el tablero", prefs.showArrow, prefs::updateShowArrow)
                    MdvToggleRow("Vibración", "Respuesta táctil al mover", prefs.haptics, prefs::updateHaptics)
                    MdvToggleRow("Sonidos", "Audio al mover y navegar", prefs.sounds, prefs::updateSounds)
                    MdvToggleRow("Modo +18", "Diálogos más confianzudos de los gatos (requiere confirmación)", prefs.adultMode, prefs::updateAdultMode)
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
                    MdvToggleRow("Bienvenida activada", "Mostrar asistente en la primera ejecución", prefs.welcomeEnabled, onCheckedChange = { prefs.updateWelcomeEnabled(it) })
                    MdvToggleRow("Animaciones de bienvenida", "Transiciones dentro del asistente", prefs.welcomeAnimations, onCheckedChange = { prefs.updateWelcomeAnimations(it) })
                    MdvToggleRow("Animaciones de arranque", "Animación de progreso en el inicio", prefs.bootAnimations, onCheckedChange = { prefs.updateBootAnimations(it) })
                    Text("Variante visual (monocroma)", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                    PillSelector(
                        options = listOf("Negro", "Gris", "Contraste"),
                        selectedIndex = prefs.welcomeVariant.coerceIn(0, 2),
                        onSelect = { prefs.updateWelcomeVariant(it) },
                        compact = true,
                        contentPadding = PaddingValues(0.dp),
                    )
                    MdvButton(
                        "Repetir asistente de bienvenida",
                        onClick = onRepeatTour,
                        variant = MdvButtonVariant.Ghost,
                        size = MdvButtonSize.Sm,
                    )
                }

                SettingGroup("Datos") {
                    Mono(
                        "${stats.gamesPlayed} partidas · ${stats.wins}V ${stats.losses}D ${stats.draws}T · ${stats.puzzlesSolved} puzzles",
                        size = 11.sp,
                        color = cs.onSurfaceVariant,
                    )
                    MdvButton(
                        "Reiniciar estadísticas",
                        onClick = { confirmReset = true },
                        variant = MdvButtonVariant.Danger,
                        size = MdvButtonSize.Sm,
                    )
                    MdvButton(
                        "Borrar partida reciente",
                        onClick = { prefs.clearLastGame() },
                        variant = MdvButtonVariant.Ghost,
                        size = MdvButtonSize.Sm,
                    )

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
                        MdvButton(
                            "Exportar",
                            onClick = {
                                exportLauncher.launch(
                                    if (exportMode == 0) "mdv-chess-respaldo.zip" else "mdv-chess-personajes.zip",
                                )
                            },
                            variant = MdvButtonVariant.Outline,
                            size = MdvButtonSize.Sm,
                        )
                        MdvButton(
                            "Importar",
                            onClick = { confirmRestore = true },
                            variant = MdvButtonVariant.Danger,
                            size = MdvButtonSize.Sm,
                        )
                    }
                    backupMessage?.let {
                        Mono(it, size = 10.sp, color = cs.onSurfaceVariant)
                    }
                }

                SettingGroup("Acerca de") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.ic_launcher_photo),
                            contentDescription = "MDVchess",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                        Column(Modifier.padding(start = 10.dp)) {
                            Text(
                                "MDVchess ${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.mdvPressable(
                                    role = null,
                                    onClick = {
                                        versionTaps += 1
                                        if (versionTaps >= 7) developerUnlocked = true
                                    },
                                ),
                            )
                            Text("Osis", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                        }
                    }
                    Text(
                        "MDVchess: Apache-2.0 · Fuentes (SIL OFL): Inter, JetBrains Mono, Orbitron, VT323, Cinzel, Fredoka.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }

                SettingGroup("Créditos y memoria") {
                    CreditLine("Desarrollo", "mishifu")
                    CreditLine("Estudio", "Osis")
                    CreditLine("Motores", "MDV Engine y Rusha")
                    CreditLine("Arte felino", "Retratos vectoriales propios de «La camada»")
                    CreditLine("Fuentes y piezas", "Licencias declaradas en el repositorio")
                    if (Memorial.entries.isNotEmpty()) {
                        Text(
                            "En memoria",
                            style = MaterialTheme.typography.labelMedium,
                            color = cs.onSurfaceVariant,
                        )
                        Memorial.entries.forEach { entry ->
                            Column(Modifier.padding(vertical = 2.dp)) {
                                Text(
                                    entry.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurface,
                                )
                                Text(
                                    entry.dedication,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
        }
    }

    if (confirmRestore) {
        MdvDialog(
            title = "Restaurar respaldo",
            onDismiss = { confirmRestore = false },
            confirmLabel = "Elegir archivo",
            onConfirm = {
                confirmRestore = false
                importLauncher.launch(arrayOf("*/*"))
            },
            danger = true,
        ) {
            Text(
                "Se reemplazan los datos de la base local por los del archivo elegido. " +
                    "Si algo falla, no se cambia nada. La biblioteca de archivos y los ajustes no se tocan.",
            )
        }
    }

    if (confirmReset) {
        MdvDialog(
            title = "Reiniciar estadísticas",
            onDismiss = { confirmReset = false },
            confirmLabel = "Reiniciar",
            onConfirm = {
                stats.reset()
                confirmReset = false
            },
            danger = true,
        ) {
            Text("Se borran partidas, victorias y puzzles. La biblioteca no se toca.")
        }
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
private fun CreditLine(label: String, value: String) {
    val cs = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurfaceVariant,
            modifier = Modifier.weight(0.38f),
        )
        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurface,
            textAlign = androidx.compose.ui.text.style.TextAlign.End,
            modifier = Modifier.weight(0.62f),
        )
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

