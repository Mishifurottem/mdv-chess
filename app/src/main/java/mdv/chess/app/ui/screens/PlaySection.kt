package mdv.chess.app.ui.screens

import android.widget.Toast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import mdv.chess.app.data.AppPrefs
import mdv.chess.app.data.GameLibrary
import mdv.chess.app.data.GameOutcome
import mdv.chess.app.data.LibraryItem
import mdv.chess.app.data.LibraryType
import mdv.chess.app.data.StatsStore
import mdv.chess.app.engine.BotLevels
import mdv.chess.app.engine.EngineManager
import mdv.chess.app.engine.SearchLimits
import mdv.chess.app.ui.chess.BoardPalettes
import mdv.chess.app.ui.chess.ChessGameStatus
import mdv.chess.app.ui.chess.PieceSets
import mdv.chess.app.ui.chess.buildPgn
import mdv.chess.app.ui.chess.isWhitePiece
import mdv.chess.app.ui.chess.positionsAfter
import mdv.chess.app.ui.chess.sansForMoves
import mdv.chess.app.ui.rememberHaptics
import mdv.chess.app.ui.components.ChessBoard
import mdv.chess.app.ui.components.Mono
import mdv.chess.app.ui.components.Panel
import mdv.chess.app.ui.components.PillSelector
import mdv.chess.app.ui.components.SectionHeader
import mdv.chess.core.Move
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.PgnKt
import mdv.chess.core.Position
import kotlin.math.roundToInt
import kotlin.random.Random

private fun formatClock(ms: Long): String {
    val safe = ms.coerceAtLeast(0)
    val total = safe / 1000
    return "%d:%02d".format(total / 60, total % 60)
}

@Composable
fun PlaySection(
    prefs: AppPrefs,
    stats: StatsStore,
    library: GameLibrary,
    engineManager: EngineManager,
    continueGame: Boolean,
    onContinueConsumed: () -> Unit,
    seedFen: String?,
    onSeedConsumed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val haptics = rememberHaptics(prefs.haptics)
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    // Configuración
    var mode by remember { mutableIntStateOf(0) } // 0 = contra bot, 1 = dos jugadores
    var colorChoice by remember { mutableIntStateOf(0) } // 0 blancas, 1 negras, 2 aleatorio
    var difficulty by remember { mutableIntStateOf(prefs.botLevel.coerceIn(BotLevels.MIN, BotLevels.MAX)) }
    var clockEnabled by remember { mutableStateOf(false) }
    var clockMinutes by remember { mutableIntStateOf(5) }
    var clockIncrementSeconds by remember { mutableIntStateOf(3) }

    // Partida
    var started by remember { mutableStateOf(false) }
    var twoPlayers by remember { mutableStateOf(false) }
    var playerWhite by remember { mutableStateOf(true) }
    var startFen by remember { mutableStateOf(Position.START_FEN) }
    var positions by remember { mutableStateOf(listOf(Position.INSTANCE.start())) }
    var sans by remember { mutableStateOf(emptyList<String>()) }
    var ucis by remember { mutableStateOf(emptyList<String>()) }
    var position by remember { mutableStateOf(Position.INSTANCE.start()) }
    var lastMove by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var targets by remember { mutableStateOf(emptySet<Int>()) }
    var flipped by remember { mutableStateOf(false) }
    var resultMessage by remember { mutableStateOf<String?>(null) }
    var thinking by remember { mutableStateOf(false) }
    var pendingPromotion by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    // Relojes
    var whiteMs by remember { mutableLongStateOf(0L) }
    var blackMs by remember { mutableLongStateOf(0L) }
    var incrementMs by remember { mutableLongStateOf(0L) }
    var clockRunning by remember { mutableStateOf(false) }

    fun modeTag(): String = when {
        twoPlayers -> "2p"
        playerWhite -> "bot|w"
        else -> "bot|b"
    }

    fun finish(reason: String, token: String) {
        if (resultMessage != null) return
        resultMessage = reason
        clockRunning = false
        if (!twoPlayers) {
            val outcome = when {
                token == "1/2-1/2" -> GameOutcome.DRAW
                token == "1-0" && playerWhite -> GameOutcome.WIN
                token == "0-1" && !playerWhite -> GameOutcome.WIN
                else -> GameOutcome.LOSS
            }
            stats.recordGame(outcome)
        }
        runCatching {
            library.save(
                LibraryItem(
                    type = LibraryType.PGN,
                    title = "Partida ${if (twoPlayers) "local" else "vs bot"} · ${sans.size} jugadas",
                    content = buildPgn(startFen, sans, token),
                ),
            )
        }
        prefs.clearLastGame()
    }

    fun applyMove(move: Move) {
        if (resultMessage != null) return
        val san = runCatching { PgnKt.san(position, move) }.getOrDefault(move.uci)
        val next = MoveGeneratorKt.makeMove(position, move)
        val moverWasWhite = position.isWhiteTurn()
        positions = positions + next
        sans = sans + san
        ucis = ucis + move.uci
        position = next
        lastMove = Pair(move.from, move.to)
        selected = null
        targets = emptySet()
        if (clockEnabled) {
            if (moverWasWhite) whiteMs += incrementMs else blackMs += incrementMs
        }
        val status = ChessGameStatus.statusOf(next, positions)
        if (status != null) {
            val token = when {
                MoveGeneratorKt.isCheckmate(next) -> if (next.isWhiteTurn()) "0-1" else "1-0"
                else -> "1/2-1/2"
            }
            finish(status, token)
        } else {
            prefs.saveLastGame(startFen, ucis, modeTag(), null)
        }
    }

    fun begin(fromFen: String? = null, fromUcis: List<String> = emptyList(), twoPlayerOverride: Boolean? = null, playerWhiteOverride: Boolean? = null) {
        val twoP = twoPlayerOverride ?: (mode == 1)
        val pw = playerWhiteOverride ?: when (colorChoice) {
            0 -> true
            1 -> false
            else -> Random.nextBoolean()
        }
        val baseFen = fromFen ?: Position.START_FEN
        val loaded = positionsAfter(baseFen, fromUcis) ?: listOf(Position.INSTANCE.parse(baseFen))
        twoPlayers = twoP
        playerWhite = pw
        startFen = baseFen
        positions = loaded
        position = loaded.last()
        ucis = fromUcis
        sans = sansForMoves(baseFen, fromUcis)
        lastMove = null
        selected = null
        targets = emptySet()
        resultMessage = null
        pendingPromotion = null
        thinking = false
        flipped = !pw
        val base = if (clockEnabled) clockMinutes * 60_000L else 0L
        incrementMs = if (clockEnabled) clockIncrementSeconds * 1_000L else 0L
        whiteMs = base
        blackMs = base
        clockRunning = base > 0
        started = true
    }

    LaunchedEffect(continueGame) {
        if (continueGame) {
            val recent = prefs.recentGame()
            if (recent != null) {
                val twoP = recent.mode == "2p"
                val pw = if (recent.mode == "bot|b") false else true
                begin(recent.fen, recent.moves, twoP, pw)
            }
            onContinueConsumed()
        }
    }

    LaunchedEffect(seedFen) {
        if (seedFen != null) {
            begin(fromFen = seedFen)
            onSeedConsumed()
        }
    }

    // Tic del reloj
    LaunchedEffect(clockRunning, position) {
        if (!clockRunning) return@LaunchedEffect
        while (clockRunning) {
            delay(200)
            if (position.isWhiteTurn()) {
                whiteMs -= 200
                if (whiteMs <= 0) {
                    whiteMs = 0
                    finish("Tiempo agotado · ganan negras", "0-1")
                }
            } else {
                blackMs -= 200
                if (blackMs <= 0) {
                    blackMs = 0
                    finish("Tiempo agotado · ganan blancas", "1-0")
                }
            }
        }
    }

    // Turno del bot
    LaunchedEffect(position, started, twoPlayers, resultMessage) {
        if (!started || twoPlayers || resultMessage != null) return@LaunchedEffect
        val botWhite = !playerWhite
        if (position.isWhiteTurn() != botWhite) return@LaunchedEffect
        thinking = true
        var best: String? = null
        try {
            val limits = BotLevels.limits(difficulty)
            engineManager.search(position.fen(), emptyList(), limits).collect { info ->
                info.bestMove?.let { best = it }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            // Motor no disponible: la partida sigue jugable por el humano.
        } finally {
            thinking = false
        }
        val uci = best
        if (uci != null && resultMessage == null) {
            val move = MoveGeneratorKt.legalMoves(position).firstOrNull { it.uci == uci }
            if (move != null) applyMove(move)
        }
    }

    fun undo() {
        if (resultMessage != null) {
            resultMessage = null
            clockRunning = clockEnabled
            return
        }
        val drop = if (!twoPlayers) 2 else 1
        if (positions.size <= 1 + drop - 1) return
        val newSize = (positions.size - drop).coerceAtLeast(1)
        positions = positions.take(newSize)
        ucis = ucis.take(newSize - 1)
        sans = sans.take(newSize - 1)
        position = positions.last()
        lastMove = null
        selected = null
        targets = emptySet()
    }

    fun onSquare(square: Int) {
        if (resultMessage != null || thinking) return
        val piece = position.pieceAt(square)
        val side = position.isWhiteTurn()
        val sel = selected
        if (sel == null) {
            if (piece != '.' && isWhitePiece(piece) == side) {
                selected = square
                targets = MoveGeneratorKt.legalMoves(position).filter { it.from == square }.map { it.to }.toSet()
            }
            return
        }
        if (square == sel) {
            selected = null
            targets = emptySet()
            return
        }
        val candidates = MoveGeneratorKt.legalMoves(position).filter { it.from == sel && it.to == square }
        if (candidates.isEmpty()) {
            if (piece != '.' && isWhitePiece(piece) == side) {
                selected = square
                targets = MoveGeneratorKt.legalMoves(position).filter { it.from == square }.map { it.to }.toSet()
            } else {
                selected = null
                targets = emptySet()
            }
            return
        }
        if (candidates.any { it.promotion != null }) {
            pendingPromotion = sel to square
            selected = null
            targets = emptySet()
        } else {
            applyMove(candidates.first())
            haptics.move()
        }
    }

    pendingPromotion?.let { (from, to) ->
        val options = listOf("Dama" to 'q', "Torre" to 'r', "Alfil" to 'b', "Caballo" to 'n')
        AlertDialog(
            onDismissRequest = { pendingPromotion = null },
            title = { Text("Promoción") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Elige la pieza:", style = MaterialTheme.typography.bodyMedium)
                    PillSelector(
                        options = options.map { it.first },
                        selectedIndex = -1,
                        onSelect = { choice ->
                            val code = options[choice].second
                            val candidates = MoveGeneratorKt.legalMoves(position)
                                .filter { it.from == from && it.to == to && it.promotion != null }
                            // El núcleo guarda la promoción como 'Q/R/B/N' (mayúscula).
                            val move = candidates.firstOrNull { it.promotion?.lowercaseChar() == code }
                                ?: candidates.firstOrNull()
                            pendingPromotion = null
                            if (move != null) applyMove(move)
                        },
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { pendingPromotion = null }) { Text("Cancelar") }
            },
        )
    }

    if (!started) {
        Column(
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionHeader(
                kicker = "Jugar",
                title = "Nueva partida",
                subtitle = "Contra el bot o dos jugadores · reloj opcional",
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Panel(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                contentPadding = PaddingValues(16.dp),
            ) {
                Text("Modo", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                PillSelector(
                    options = listOf("Contra bot", "Dos jugadores"),
                    selectedIndex = mode,
                    onSelect = { mode = it },
                    compact = true,
                    contentPadding = PaddingValues(0.dp),
                )
                if (mode == 0) {
                    Spacer(Modifier.height(14.dp))
                    Text("Tu color", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    PillSelector(
                        options = listOf("Blancas", "Negras", "Aleatorio"),
                        selectedIndex = colorChoice,
                        onSelect = { colorChoice = it },
                        compact = true,
                        contentPadding = PaddingValues(0.dp),
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "Dificultad · nivel $difficulty/13 · ${BotLevels.label(difficulty)}",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Slider(
                        value = difficulty.toFloat(),
                        onValueChange = {
                            difficulty = it.roundToInt().coerceIn(BotLevels.MIN, BotLevels.MAX)
                        },
                        onValueChangeFinished = { prefs.updateBotLevel(difficulty) },
                        valueRange = BotLevels.MIN.toFloat()..BotLevels.MAX.toFloat(),
                        steps = BotLevels.MAX - BotLevels.MIN - 1,
                    )
                    Text(
                        "13 niveles: más nivel, más profundidad y tiempo de búsqueda.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text("Reloj", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                PillSelector(
                    options = listOf("Sin reloj", "Personalizado"),
                    selectedIndex = if (clockEnabled) 1 else 0,
                    onSelect = { clockEnabled = it == 1 },
                    compact = true,
                    contentPadding = PaddingValues(0.dp),
                )
                if (clockEnabled) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Minutos: $clockMinutes",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                    Slider(
                        value = clockMinutes.toFloat(),
                        onValueChange = { clockMinutes = it.roundToInt().coerceIn(1, 60) },
                        valueRange = 1f..60f,
                        steps = 58,
                    )
                    Text(
                        "Incremento: ${clockIncrementSeconds}s",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                    Slider(
                        value = clockIncrementSeconds.toFloat(),
                        onValueChange = { clockIncrementSeconds = it.roundToInt().coerceIn(0, 30) },
                        valueRange = 0f..30f,
                        steps = 29,
                    )
                }
                Spacer(Modifier.height(16.dp))
                Button(onClick = { begin() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Empezar partida")
                }
            }
            Panel(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                contentPadding = PaddingValues(14.dp),
            ) {
                Text("Motor activo", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                Mono(engineManager.selectedEngineId().name, color = cs.primary)
                Text(
                    "Juego local, sin conexión.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
            }
        }
        return
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (twoPlayers) "Dos jugadores" else "Contra el bot",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    if (resultMessage != null) resultMessage.orEmpty()
                    else if (thinking) "El bot piensa…"
                    else if (position.isWhiteTurn()) "Turno: blancas" else "Turno: negras",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (resultMessage != null) cs.primary else cs.onSurfaceVariant,
                )
            }
            if (thinking) {
                CircularProgressIndicator(Modifier.height(18.dp), strokeWidth = 2.dp, color = cs.primary)
            }
            OutlinedButton(onClick = {
                started = false
                clockRunning = false
                resultMessage = null
            }) { Text("Nueva") }
        }

        if (clockEnabled) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ClockTile("Negras", { blackMs }, active = !position.isWhiteTurn(), modifier = Modifier.weight(1f))
                ClockTile("Blancas", { whiteMs }, active = position.isWhiteTurn(), modifier = Modifier.weight(1f))
            }
        }

        ChessBoard(
            position = position,
            palette = BoardPalettes[prefs.boardPalette.coerceIn(BoardPalettes.indices)],
            selected = selected,
            targets = targets,
            lastMove = lastMove,
            flipped = flipped,
            showCoordinates = prefs.showCoordinates,
            pieceSet = PieceSets[prefs.pieceSet.coerceIn(PieceSets.indices)],
            showArrow = prefs.showArrow,
            onSquare = ::onSquare,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        )

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(onClick = ::undo, modifier = Modifier.weight(1f)) { Text("Deshacer") }
            OutlinedButton(onClick = { flipped = (flipped == false) }) { Text("⇅") }
            OutlinedButton(
                onClick = {
                    val token = if (position.isWhiteTurn()) "0-1" else "1-0"
                    finish("Te rendiste", token)
                },
                modifier = Modifier.weight(1f),
            ) { Text("Rendirse") }
            OutlinedButton(
                onClick = {
                    if (twoPlayers) finish("Tablas acordadas", "1/2-1/2")
                    else finish("Tablas acordadas", "1/2-1/2")
                },
            ) { Text("½") }
        }

        Panel(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            contentPadding = PaddingValues(12.dp),
        ) {
            Text("Jugadas", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(buildPgn(startFen, sans, "*")))
                        Toast.makeText(context, "PGN copiado", Toast.LENGTH_SHORT).show()
                    },
                    enabled = sans.isNotEmpty(),
                    contentPadding = PaddingValues(horizontal = 6.dp),
                ) { Text("Copiar PGN") }
                TextButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(position.fen()))
                        Toast.makeText(context, "FEN copiado", Toast.LENGTH_SHORT).show()
                    },
                    contentPadding = PaddingValues(horizontal = 6.dp),
                ) { Text("Copiar FEN") }
            }
            if (sans.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                val pairs = sans.chunked(2)
                pairs.takeLast(10).forEachIndexed { i, pair ->
                    val number = pairs.size - minOf(10, pairs.size) + i + 1
                    Row {
                        Mono("$number.", color = cs.onSurfaceVariant, modifier = Modifier.padding(end = 6.dp))
                        Mono(pair.getOrNull(0) ?: "", weight = FontWeight.Medium)
                        if (pair.size > 1) {
                            Spacer(Modifier.padding(horizontal = 4.dp))
                            Mono(pair[1], weight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockTile(label: String, ms: () -> Long, active: Boolean, modifier: Modifier = Modifier) {
    // La lectura del estado ocurre aquí: el tick del reloj solo recompone esta pastilla.
    val value = ms()
    val cs = MaterialTheme.colorScheme
    Column(
        modifier
            .padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Mono(label.uppercase(), size = 9.sp, color = cs.onSurfaceVariant)
        Text(
            formatClock(value),
            fontSize = 24.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            color = if (active) cs.primary else cs.onSurface,
        )
    }
}
