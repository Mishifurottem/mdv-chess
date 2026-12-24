package mdv.chess.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mdv.chess.app.data.AppPrefs
import mdv.chess.app.data.GameLibrary
import mdv.chess.app.data.LibraryItem
import mdv.chess.app.data.LibraryType
import mdv.chess.app.engine.EngineManager
import mdv.chess.app.engine.EngineLine
import mdv.chess.app.engine.MdvSearch
import mdv.chess.app.engine.SearchInfo
import mdv.chess.app.engine.SearchLimits
import mdv.chess.app.ui.chess.BoardPalettes
import mdv.chess.app.ui.chess.PieceSets
import mdv.chess.app.ui.chess.buildPgn
import mdv.chess.app.ui.chess.parsePgnGame
import mdv.chess.app.ui.chess.pvToSanText
import mdv.chess.app.ui.components.ChessBoard
import mdv.chess.app.ui.components.blockHorizontalDrags
import mdv.chess.app.ui.components.EvalGraph
import mdv.chess.app.ui.components.Mono
import mdv.chess.app.ui.components.Panel
import mdv.chess.app.ui.components.PillSelector
import mdv.chess.app.ui.components.SectionHeader
import mdv.chess.app.ui.components.MdvIcon
import mdv.chess.app.ui.components.MdvIconButton
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.MoveKt
import mdv.chess.core.Position

/** Contenido que otra pantalla quiere abrir en el analizador. */
data class AnalysisSeed(val type: LibraryType, val content: String)

enum class MoveClass(val label: String) {
    EXCELLENT("Excelente"),
    GOOD("Buena"),
    INACCURACY("Imprecisión"),
    MISTAKE("Error"),
    BLUNDER("Error grave"),
}

/**
 * Umbrales de pérdida (centipeones) documentados. No son verdad absoluta:
 * la clasificación usa evaluación estática de la posición, no la respuesta óptima del rival.
 */
object ClassificationThresholds {
    const val EXCELLENT = 10
    const val GOOD = 50
    const val INACCURACY = 100
    const val MISTAKE = 250
    // > MISTAKE => BLUNDER

    fun classify(lossCp: Int): MoveClass = when {
        lossCp <= EXCELLENT -> MoveClass.EXCELLENT
        lossCp <= GOOD -> MoveClass.GOOD
        lossCp <= INACCURACY -> MoveClass.INACCURACY
        lossCp <= MISTAKE -> MoveClass.MISTAKE
        else -> MoveClass.BLUNDER
    }
}

private const val MATE_CP = 1200

@Composable
fun AnalyzeSection(
    prefs: AppPrefs,
    library: GameLibrary,
    engineManager: EngineManager,
    seed: AnalysisSeed?,
    onSeedConsumed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var startFen by remember { mutableStateOf(Position.START_FEN) }
    var positions by remember { mutableStateOf(listOf(Position.INSTANCE.start())) }
    var sans by remember { mutableStateOf(emptyList<String>()) }
    var ucis by remember { mutableStateOf(emptyList<String>()) }
    var currentPly by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var originalPgn by remember { mutableStateOf<String?>(null) }

    var showPgnDialog by remember { mutableStateOf(false) }
    var showFenDialog by remember { mutableStateOf(false) }
    var pgnDraft by remember { mutableStateOf("") }
    var fenDraft by remember { mutableStateOf("") }

    var evals by remember { mutableStateOf(listOf<Int?>(0)) }
    var classification by remember { mutableStateOf(listOf<MoveClass?>(null)) }
    var sensitivity by remember { mutableIntStateOf(1) }

    var engineInfo by remember { mutableStateOf<SearchInfo?>(null) }
    var analyzing by remember { mutableStateOf(false) }
    var analysisJob by remember { mutableStateOf<Job?>(null) }
    // Un solo job para datos derivados (carga y re-puntuación): gana el último.
    var dataJob by remember { mutableStateOf<Job?>(null) }

    fun recompute(positionsToScore: List<Position>) {
        val sens = sensitivity
        dataJob?.cancel()
        dataJob = scope.launch {
            val (scoreList, classes) = withContext(Dispatchers.Default) {
                scorePositions(positionsToScore, sens)
            }
            evals = scoreList
            classification = classes
        }
    }

    fun loadPgn(text: String) {
        val sens = sensitivity
        dataJob?.cancel()
        dataJob = scope.launch {
            // Parsear y evaluar una partida entera es trabajo de fondo.
            val parsed = withContext(Dispatchers.Default) { parsePgnGame(text) }
            if (parsed == null) {
                errorText = "No se pudo leer el PGN."
                return@launch
            }
            val derivedUcis = withContext(Dispatchers.Default) { deriveUcis(parsed.positions) }
            val (scoreList, classes) = withContext(Dispatchers.Default) {
                scorePositions(parsed.positions, sens)
            }
            startFen = parsed.startFen
            positions = parsed.positions
            sans = parsed.sans
            ucis = derivedUcis
            currentPly = 0
            originalPgn = text
            errorText = null
            statusText = "PGN importado · ${parsed.sans.size} jugadas"
            engineInfo = null
            evals = scoreList
            classification = classes
        }
    }

    fun loadFen(text: String) {
        val sens = sensitivity
        dataJob?.cancel()
        dataJob = scope.launch {
            val trimmed = text.trim()
            val parsed = withContext(Dispatchers.Default) {
                runCatching { Position.INSTANCE.parse(trimmed) }.getOrNull()
            }
            if (parsed == null) {
                errorText = "FEN inválido."
                return@launch
            }
            val (scoreList, classes) = withContext(Dispatchers.Default) {
                scorePositions(listOf(parsed), sens)
            }
            startFen = trimmed
            positions = listOf(parsed)
            sans = emptyList()
            ucis = emptyList()
            currentPly = 0
            originalPgn = null
            errorText = null
            statusText = "Posición cargada"
            engineInfo = null
            evals = scoreList
            classification = classes
        }
    }

    LaunchedEffect(seed) {
        if (seed != null) {
            when (seed.type) {
                LibraryType.PGN -> loadPgn(seed.content)
                LibraryType.FEN -> loadFen(seed.content)
            }
            onSeedConsumed()
        }
    }

    fun analyzeCurrent() {
        analysisJob?.cancel()
        analyzing = true
        engineInfo = null
        errorText = null
        val target = positions[currentPly]
        analysisJob = scope.launch {
            try {
                engineManager.search(
                    target.fen(),
                    emptyList(),
                    SearchLimits(depth = 6, timeMs = 2200, multiPv = 3),
                ).collect { info ->
                    // UCI entrega cada multipv en una línea distinta: acumularlas.
                    // La línea final `bestmove` llega sin métricas: conservar las previas.
                    val previous = engineInfo
                    val merged = LinkedHashMap<Int, EngineLine>()
                    previous?.lines?.forEach { merged[it.multipv] = it }
                    info.lines.forEach { merged[it.multipv] = it }
                    engineInfo = info.copy(
                        depth = maxOf(info.depth, previous?.depth ?: 0),
                        seldepth = maxOf(info.seldepth, previous?.seldepth ?: 0),
                        nodes = maxOf(info.nodes, previous?.nodes ?: 0),
                        nps = maxOf(info.nps, previous?.nps ?: 0),
                        timeMs = maxOf(info.timeMs, previous?.timeMs ?: 0),
                        lines = merged.values.sortedBy { it.multipv },
                    )
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                errorText = "Motor: ${e.message ?: "error"}"
            } finally {
                analyzing = false
            }
        }
    }

    LaunchedEffect(currentPly) {
        analysisJob?.cancel()
        analysisJob = null
        analyzing = false
        engineInfo = null
    }

    val position = positions[currentPly.coerceIn(positions.indices)]
    val lastMove: Pair<Int, Int>? = ucis.getOrNull(currentPly - 1)?.let { uci ->
        if (uci.length >= 4) {
            Pair(MoveKt.squareIndex(uci.substring(0, 2)), MoveKt.squareIndex(uci.substring(2, 4)))
        } else {
            null
        }
    }
    // Marcadores costosos (generan movimientos): solo cambian con la partida.
    val mateMarkers = remember(positions) {
        positions.indices.filter { MoveGeneratorKt.isCheckmate(positions[it]) }.toSet()
    }
    val errorMarkers = remember(classification) {
        classification.indices.filter {
            classification.getOrNull(it) == MoveClass.MISTAKE || classification.getOrNull(it) == MoveClass.BLUNDER
        }.toSet()
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionHeader(
            kicker = "Análisis",
            title = "Centro de análisis",
            subtitle = "Importá PGN/FEN, navegá y consultá el motor local",
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(onClick = { showPgnDialog = true }, modifier = Modifier.weight(1f)) { Text("PGN") }
            OutlinedButton(onClick = { showFenDialog = true }, modifier = Modifier.weight(1f)) { Text("FEN") }
            MdvIconButton(MdvIcon.Flip, "Girar tablero", onClick = { flipped = (flipped == false) })
        }

        if (errorText != null) {
            Text(
                errorText.orEmpty(),
                color = cs.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        } else if (statusText != null) {
            Text(
                statusText.orEmpty(),
                color = cs.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        ChessBoard(
            position = position,
            palette = BoardPalettes[prefs.boardPalette.coerceIn(BoardPalettes.indices)],
            lastMove = lastMove,
            flipped = flipped,
            showCoordinates = prefs.showCoordinates,
            pieceSet = PieceSets[prefs.pieceSet.coerceIn(PieceSets.indices)],
            showArrow = prefs.showArrow,
            onSquare = {},
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).blockHorizontalDrags(),
        )

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = { currentPly = 0 }, enabled = currentPly > 0, contentPadding = PaddingValues(8.dp)) { Text("|<") }
            OutlinedButton(onClick = { if (currentPly > 0) currentPly-- }, enabled = currentPly > 0, contentPadding = PaddingValues(8.dp)) { Text("<") }
            OutlinedButton(
                onClick = { if (currentPly < positions.size - 1) currentPly++ },
                enabled = currentPly < positions.size - 1,
                contentPadding = PaddingValues(8.dp),
            ) { Text(">") }
            OutlinedButton(
                onClick = { currentPly = positions.size - 1 },
                enabled = currentPly < positions.size - 1,
                contentPadding = PaddingValues(8.dp),
            ) { Text(">|") }
            Spacer(Modifier.weight(1f))
            Mono("${currentPly}/${positions.size - 1}", color = cs.onSurfaceVariant)
        }

        Panel(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            title = "Motor",
            subtitle = engineManager.selectedEngineId().name,
            contentPadding = PaddingValues(14.dp),
        ) {
            val info = engineInfo
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Mono(
                    info?.primary?.scoreLabel() ?: "–",
                    size = 22.sp,
                    color = cs.primary,
                    weight = FontWeight.Bold,
                )
                Spacer(Modifier.weight(1f))
                if (analyzing) {
                    CircularProgressIndicator(Modifier.height(16.dp), strokeWidth = 2.dp, color = cs.primary)
                } else {
                    Button(onClick = ::analyzeCurrent, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                        Text("Analizar")
                    }
                }
            }
            if (info != null) {
                Spacer(Modifier.height(6.dp))
                Mono(
                    "prof ${info.depth}/${info.seldepth} · ${info.nodes} nodos · ${info.nps / 1_000} kN/s · ${info.timeMs} ms",
                    size = 10.sp,
                    color = cs.onSurfaceVariant,
                )
                // El motor emite `info` en ráfaga: el SAN se calcula cuando la
                // línea se asienta y fuera del hilo principal, no en cada emisión.
                val lines = info.lines
                @Suppress("ProduceStateDoesNotAssignValue")
                val renderedLines by produceState(
                    initialValue = emptyList<Pair<EngineLine, String>>(),
                    lines,
                    position,
                ) {
                    if (lines.isEmpty()) {
                        value = emptyList()
                    } else {
                        delay(250)
                        value = withContext(Dispatchers.Default) {
                            lines.map { line -> line to pvToSanText(position, line.pv, 6) }
                        }
                    }
                }
                renderedLines.forEach { (line, sanText) ->
                    Text(
                        "${line.multipv}. ${line.scoreLabel()}  $sanText",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (line.multipv == 1) cs.onSurface else cs.onSurfaceVariant,
                    )
                }
            } else {
                Text(
                    "La evaluación se muestra desde la perspectiva del lado que mueve.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
            }
        }

        Panel(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            title = "Evaluación",
            subtitle = "Blancas arriba · tocá el gráfico para navegar",
            contentPadding = PaddingValues(12.dp),
        ) {
            EvalGraph(
                evals = evals,
                selected = currentPly,
                onSelect = { currentPly = it.coerceIn(positions.indices) },
                mateMarkers = mateMarkers,
                errorMarkers = errorMarkers,
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Sensibilidad", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                Spacer(Modifier.weight(1f))
                PillSelector(
                    options = listOf("Estricta", "Normal", "Suave"),
                    selectedIndex = sensitivity,
                    onSelect = {
                        sensitivity = it
                        recompute(positions)
                    },
                    compact = true,
                    contentPadding = PaddingValues(0.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MoveClass.entries.forEach { cls ->
                    Text(
                        cls.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = classColor(cls),
                    )
                }
            }
        }

        if (sans.isNotEmpty()) {
            Panel(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                title = "Jugadas",
                contentPadding = PaddingValues(12.dp),
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    itemsIndexed(sans) { i, san ->
                        val ply = i + 1
                        val cls = classification.getOrNull(ply)
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (ply == currentPly) cs.primary.copy(alpha = 0.18f) else Color.Transparent)
                                .clickable { currentPly = ply }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                        ) {
                            Text(
                                "${i / 2 + 1}${if (i % 2 == 0) "." else "…"} $san",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (cls != null && cls != MoveClass.EXCELLENT && cls != MoveClass.GOOD) classColor(cls) else cs.onSurface,
                            )
                        }
                    }
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { clipboard.setText(AnnotatedString(position.fen())) },
                modifier = Modifier.weight(1f),
            ) { Text("Copiar FEN") }
            Button(
                onClick = {
                    runCatching {
                        val item = if (positions.size > 1) {
                            LibraryItem(
                                type = LibraryType.PGN,
                                title = "Análisis · ${sans.size} jugadas",
                                content = originalPgn ?: buildPgn(startFen, sans),
                            )
                        } else {
                            LibraryItem(
                                type = LibraryType.FEN,
                                title = "Posición analizada",
                                content = position.fen() + "\n",
                            )
                        }
                        // La escritura va en IO; el estado se actualiza al volver.
                        scope.launch {
                            runCatching { library.saveAsync(item) }
                                .onSuccess { statusText = "Guardado en biblioteca" }
                                .onFailure { errorText = "No se pudo guardar: ${it.message}" }
                        }
                    }.onFailure { errorText = "No se pudo guardar: ${it.message}" }
                },
                modifier = Modifier.weight(1f),
            ) { Text("Guardar") }
        }
    }

    if (showPgnDialog) {
        AlertDialog(
            onDismissRequest = { showPgnDialog = false },
            title = { Text("Importar PGN") },
            text = {
                OutlinedTextField(
                    value = pgnDraft,
                    onValueChange = { pgnDraft = it },
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    placeholder = { Text("Pegá el PGN aquí…") },
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    loadPgn(pgnDraft)
                    showPgnDialog = false
                }) { Text("Importar") }
            },
            dismissButton = { TextButton(onClick = { showPgnDialog = false }) { Text("Cancelar") } },
        )
    }

    if (showFenDialog) {
        AlertDialog(
            onDismissRequest = { showFenDialog = false },
            title = { Text("Importar FEN") },
            text = {
                OutlinedTextField(
                    value = fenDraft,
                    onValueChange = { fenDraft = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("rnbqkbnr/pppppppp/8/…") },
                    singleLine = false,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    loadFen(fenDraft)
                    showFenDialog = false
                }) { Text("Cargar") }
            },
            dismissButton = { TextButton(onClick = { showFenDialog = false }) { Text("Cancelar") } },
        )
    }
}

/**
 * Evalúa y clasifica una línea completa de posiciones.
 * Función pura: se puede ejecutar fuera del hilo principal.
 */
internal fun scorePositions(
    positionsToScore: List<Position>,
    sensitivity: Int,
): Pair<List<Int?>, List<MoveClass?>> {
    val scoreList = positionsToScore.map { p ->
        if (MoveGeneratorKt.isCheckmate(p)) {
            if (p.isWhiteTurn()) -MATE_CP else MATE_CP
        } else {
            val e = MdvSearch.evaluate(p)
            if (p.isWhiteTurn()) e else -e
        }
    }
    val scale = when (sensitivity) {
        0 -> 0.7f
        2 -> 1.4f
        else -> 1.0f
    }
    val classes = mutableListOf<MoveClass?>(null)
    for (i in 0 until scoreList.size - 1) {
        val beforeWhite = scoreList[i]
        val afterWhite = scoreList[i + 1]
        val whiteMoves = positionsToScore[i].isWhiteTurn()
        val before = if (whiteMoves) beforeWhite else -beforeWhite
        val after = if (whiteMoves) afterWhite else -afterWhite
        val loss = ((before - after) / scale).toInt().coerceAtLeast(0)
        classes += ClassificationThresholds.classify(loss)
    }
    return scoreList to classes
}

@Composable
fun classColor(cls: MoveClass): Color {
    val cs = MaterialTheme.colorScheme
    return when (cls) {
        MoveClass.EXCELLENT -> cs.primary
        MoveClass.GOOD -> cs.secondary
        MoveClass.INACCURACY -> cs.tertiary
        MoveClass.MISTAKE -> Color(0xFFF09A5B)
        MoveClass.BLUNDER -> cs.error
    }
}

/** UCI de cada transición posición[i] → posición[i+1]. */
fun deriveUcis(positions: List<Position>): List<String> =
    (1 until positions.size).mapNotNull { i ->
        val previous = positions[i - 1]
        val target = positions[i].fen()
        MoveGeneratorKt.legalMoves(previous)
            .firstOrNull { MoveGeneratorKt.makeMove(previous, it).fen() == target }
            ?.uci
    }
