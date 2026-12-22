package mdv.chess.app.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mdv.chess.app.data.AppPrefs
import mdv.chess.app.data.GameLibrary
import mdv.chess.app.data.LibraryItem
import mdv.chess.app.data.LibraryType
import mdv.chess.app.data.StatsStore
import mdv.chess.app.ui.UiFeatures
import mdv.chess.app.ui.chess.BoardPalettes
import mdv.chess.app.ui.chess.PieceSets
import mdv.chess.app.ui.chess.PositionEditor
import mdv.chess.app.ui.chess.pieceGlyph
import mdv.chess.app.ui.components.ChessBoard
import mdv.chess.app.ui.components.EmptyState
import mdv.chess.app.ui.components.Mono
import mdv.chess.app.ui.components.Panel
import mdv.chess.app.ui.components.PillSelector
import mdv.chess.app.ui.components.SectionHeader
import mdv.chess.app.ui.components.TagChip
import mdv.chess.app.ui.components.MdvButtonVariant
import mdv.chess.app.ui.components.MdvIcon
import mdv.chess.app.ui.components.MdvIconButton
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.MoveKt
import mdv.chess.core.Position
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LibrarySection(
    prefs: AppPrefs,
    library: GameLibrary,
    stats: StatsStore,
    onOpenInAnalyze: (AnalysisSeed) -> Unit,
    onPlayFen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var tab by remember { mutableIntStateOf(0) }
    var items by remember { mutableStateOf(emptyList<LibraryItem>()) }
    var loaded by remember { mutableStateOf(false) }
    var exportItem by remember { mutableStateOf<LibraryItem?>(null) }
    var showPasteDialog by remember { mutableStateOf(false) }
    var pasteDraft by remember { mutableStateOf("") }
    var pasteType by remember { mutableIntStateOf(0) }

    LaunchedEffect(library) {
        items = library.listAsync()
        loaded = true
    }

    fun refresh() {
        scope.launch { items = library.listAsync() }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                }
                if (text.isNotBlank()) {
                    val type = if (text.contains("[Event") || text.contains("1.")) LibraryType.PGN else LibraryType.FEN
                    library.importTextAsync(type, text, "Importado ${if (type == LibraryType.PGN) "PGN" else "FEN"}")
                    refresh()
                }
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        val item = exportItem
        exportItem = null
        if (uri != null && item != null) {
            scope.launch {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(item.content) }
                }
            }
        }
    }

    LazyColumn(
        modifier.fillMaxSize().padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SectionHeader(
                kicker = "Biblioteca",
                title = "Biblioteca",
                subtitle = if (UiFeatures.LABORATORY_ENABLED) {
                    "Partidas, posiciones, gatos y laboratorio · todo local"
                } else {
                    "Partidas, posiciones y gatos · todo local"
                },
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        item {
            PillSelector(
                options = UiFeatures.libraryTabs(),
                selectedIndex = tab,
                onSelect = { tab = it },
                compact = true,
            )
        }

        when (UiFeatures.libraryTabs().getOrElse(tab) { "" }) {
            "Partidas", "Posiciones" -> {
                val pgnTab = tab == 0
                val type = if (pgnTab) LibraryType.PGN else LibraryType.FEN
                val filtered = items.filter { it.type == type }
                item {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(onClick = { importLauncher.launch(arrayOf("*/*")) }, modifier = Modifier.weight(1f)) {
                            Text("Importar archivo")
                        }
                        OutlinedButton(onClick = {
                            pasteType = tab
                            pasteDraft = ""
                            showPasteDialog = true
                        }, modifier = Modifier.weight(1f)) {
                            Text("Pegar texto")
                        }
                    }
                }
                if (loaded && filtered.isEmpty()) {
                    item {
                        EmptyState(
                            "Sin elementos",
                            "Importá un ${if (type == LibraryType.PGN) "PGN" else "FEN"} o guardá desde Análisis/Jugar.",
                        )
                    }
                }
                // Solo las tarjetas visibles se componen y se miden.
                items(filtered, key = { it.id }) { item ->
                    LibraryCard(
                        item = item,
                        onOpen = { onOpenInAnalyze(AnalysisSeed(item.type, item.content)) },
                        onFavorite = {
                            scope.launch {
                                library.toggleFavoriteAsync(item)
                                items = library.listAsync()
                            }
                        },
                        onShare = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                this.type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, item.content)
                            }
                            context.startActivity(Intent.createChooser(intent, "Compartir"))
                        },
                        onExport = {
                            exportItem = item
                            val ext = if (item.type == LibraryType.PGN) "pgn" else "fen"
                            exportLauncher.launch("${item.title.take(40).replace(' ', '-')}.$ext")
                        },
                        onDelete = {
                            scope.launch {
                                library.deleteAsync(item.id)
                                items = library.listAsync()
                            }
                        },
                    )
                }
            }
            "Gatos" -> item {
                CatsSection(prefs = prefs, stats = stats, scrollable = false)
            }
            else -> item {
                if (UiFeatures.LABORATORY_ENABLED) {
                    PositionLab(
                        prefs = prefs,
                        onAnalyze = onOpenInAnalyze,
                        onPlay = onPlayFen,
                        onSave = { fen ->
                            scope.launch {
                                library.importTextAsync(LibraryType.FEN, fen, "Estudio de posición")
                                items = library.listAsync()
                            }
                        },
                    )
                }
            }
        }
    }

    if (showPasteDialog) {
        AlertDialog(
            onDismissRequest = { showPasteDialog = false },
            title = { Text(if (pasteType == 0) "Pegar PGN" else "Pegar FEN") },
            text = {
                OutlinedTextField(
                    value = pasteDraft,
                    onValueChange = { pasteDraft = it },
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    placeholder = { Text(if (pasteType == 0) "[Event …] 1. e4 e5 …" else "rnbqkbnr/…") },
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val draft = pasteDraft
                    val type = if (pasteType == 0) LibraryType.PGN else LibraryType.FEN
                    showPasteDialog = false
                    if (draft.isNotBlank()) {
                        scope.launch {
                            library.importTextAsync(type, draft, "Pegado manual")
                            items = library.listAsync()
                        }
                    }
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { showPasteDialog = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun LibraryCard(
    item: LibraryItem,
    onOpen: () -> Unit,
    onFavorite: () -> Unit,
    onShare: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val date = remember(item.createdAt) {
        SimpleDateFormat("dd MMM yyyy · HH:mm", Locale.getDefault()).format(Date(item.createdAt))
    }
    Panel(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(item.title, style = MaterialTheme.typography.titleSmall)
                Mono(date, size = 10.sp, color = cs.onSurfaceVariant)
            }
            MdvIconButton(
                icon = if (item.favorite) MdvIcon.StarFilled else MdvIcon.Star,
                contentDescription = if (item.favorite) "Quitar de favoritos" else "Marcar como favorito",
                onClick = onFavorite,
                variant = MdvButtonVariant.Ghost,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TagChip(item.type.name, accent = true)
            item.tags.take(3).forEach { TagChip(it) }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = onOpen, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) { Text("Abrir") }
            TextButton(onClick = onShare, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) { Text("Compartir") }
            TextButton(onClick = onExport, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) { Text("Exportar") }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onDelete, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                Text("Borrar", color = cs.error)
            }
        }
    }
}

private val editorPieces = "PNBRQKpnbrqk"

@Composable
private fun PositionLab(
    prefs: AppPrefs,
    onAnalyze: (AnalysisSeed) -> Unit,
    onPlay: (String) -> Unit,
    onSave: (String) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val clipboard = LocalClipboardManager.current
    val start = remember { Position.INSTANCE.start() }
    var board by remember { mutableStateOf(start.board.copyOf()) }
    var whiteToMove by remember { mutableStateOf(true) }
    var castling by remember { mutableIntStateOf(15) }
    var epText by remember { mutableStateOf("-") }
    var halfmove by remember { mutableIntStateOf(0) }
    var tool by remember { mutableStateOf('P') }
    var message by remember { mutableStateOf<String?>(null) }
    var messageIsError by remember { mutableStateOf(false) }

    val validation = PositionEditor.validate(board, whiteToMove, castling, epText, halfmove)
    // Nunca construir con entradas ilegales sin red: el editor debe poder mostrar cualquier tablero.
    val position = remember(board, whiteToMove, castling, epText, halfmove) {
        runCatching { PositionEditor.position(board, whiteToMove, castling, epText, halfmove) }
            .getOrElse { Position.INSTANCE.start() }
    }
    val fen = remember(position) { runCatching { position.fen() }.getOrDefault("-") }

    Panel(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        title = "Laboratorio de posiciones",
        subtitle = "Colocá, borrá y validá piezas · luego analizá o jugá",
        contentPadding = PaddingValues(14.dp),
    ) {
        ChessBoard(
            position = position,
            palette = BoardPalettes[prefs.boardPalette.coerceIn(BoardPalettes.indices)],
            flipped = false,
            showCoordinates = prefs.showCoordinates,
            pieceSet = PieceSets[prefs.pieceSet.coerceIn(PieceSets.indices)],
            onSquare = { sq ->
                board = board.copyOf().also { it[sq] = tool }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(editorPieces.toList() + '.') { piece ->
                val selected = tool == piece
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) cs.primary.copy(alpha = 0.25f) else cs.surfaceVariant)
                        .border(1.dp, if (selected) cs.primary else cs.outline.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .clickable { tool = piece },
                    contentAlignment = Alignment.Center,
                ) {
                    if (piece == '.') {
                        Text("⌫", color = cs.onSurfaceVariant)
                    } else {
                        Text(
                            pieceGlyph(piece, PieceSets[0]),
                            fontSize = 22.sp,
                            color = if (piece.isUpperCase()) Color(0xFFF8FBF9) else Color(0xFF0E1316),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        PillSelector(
            options = listOf("Blancas mueven", "Negras mueven"),
            selectedIndex = if (whiteToMove) 0 else 1,
            onSelect = { whiteToMove = it == 0 },
            compact = true,
            contentPadding = PaddingValues(0.dp),
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("K" to 1, "Q" to 2, "k" to 4, "q" to 8).forEach { (label, bit) ->
                FilterChip(
                    selected = (castling and bit) != 0,
                    onClick = { castling = castling xor bit },
                    label = { Text("Enroque $label", fontSize = 11.sp) },
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = epText,
                onValueChange = { epText = it },
                label = { Text("Al paso") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = halfmove.toString(),
                onValueChange = { halfmove = it.toIntOrNull() ?: 0 },
                label = { Text("50 mov.") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(4.dp))
        Mono(fen, size = 10.sp, color = cs.onSurfaceVariant)
        if (validation != null) {
            Text(validation, style = MaterialTheme.typography.bodySmall, color = cs.error)
        } else {
            Text("Posición válida.", style = MaterialTheme.typography.bodySmall, color = cs.primary)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { clipboard.setText(AnnotatedString(fen)) }) { Text("Copiar FEN") }
            OutlinedButton(onClick = {
                board = CharArray(64) { '.' }
                whiteToMove = true
                castling = 0
            }) { Text("Limpiar") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
                onClick = {
                    if (validation != null) {
                        message = validation
                        messageIsError = true
                    } else {
                        onAnalyze(AnalysisSeed(LibraryType.FEN, fen))
                    }
                },
                modifier = Modifier.weight(1f),
            ) { Text("Analizar") }
            OutlinedButton(
                onClick = {
                    if (validation != null) {
                        message = validation
                        messageIsError = true
                    } else {
                        onPlay(fen)
                    }
                },
                modifier = Modifier.weight(1f),
            ) { Text("Jugar") }
            OutlinedButton(onClick = {
                if (validation == null) {
                    onSave(fen)
                    message = "Posición guardada"
                    messageIsError = false
                } else {
                    message = validation
                    messageIsError = true
                }
            }) { Text("Guardar") }
        }
        if (message != null) {
            Text(
                message.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = if (messageIsError) cs.error else cs.primary,
            )
        }
    }
}
