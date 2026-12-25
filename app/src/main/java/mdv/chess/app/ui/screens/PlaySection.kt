package mdv.chess.app.ui.screens

import android.widget.Toast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mdv.chess.app.data.AppPrefs
import mdv.chess.app.data.GameLibrary
import mdv.chess.app.data.GameOutcome
import mdv.chess.app.data.LibraryItem
import mdv.chess.app.data.LibraryType
import mdv.chess.app.data.StatsStore
import mdv.chess.app.data.characters.CatEmotion
import mdv.chess.app.data.characters.CatEvent
import mdv.chess.app.data.characters.gamePhase
import mdv.chess.app.data.characters.allowedTriggers
import mdv.chess.app.data.characters.CatIntroDirector
import mdv.chess.app.data.characters.CatMoveChooser
import mdv.chess.app.data.characters.CatMatchEvent
import mdv.chess.app.data.characters.CatReaction
import mdv.chess.app.data.characters.MatchReactionDirector
import mdv.chess.app.data.characters.CatRival
import mdv.chess.app.data.characters.CatRoster
import mdv.chess.app.data.characters.CatStateRepository
import mdv.chess.app.data.characters.EmotionEngine
import mdv.chess.app.data.characters.PlayerSnapshot
import mdv.chess.app.data.db.LocalData
import mdv.chess.app.data.learning.CanonicalPosition
import mdv.chess.app.engine.BotLevels
import mdv.chess.app.engine.EngineManager
import mdv.chess.app.engine.SearchInfo
import mdv.chess.app.engine.SearchLimits
import mdv.chess.app.engine.audit.BlindSpotRegistry
import mdv.chess.app.engine.audit.PhaseDetector
import mdv.chess.app.engine.audit.SearchAuditSession
import mdv.chess.app.engine.audit.toBlindSpot
import mdv.chess.app.ui.chess.BoardPalettes
import mdv.chess.app.ui.chess.ChessGameStatus
import mdv.chess.app.ui.chess.PieceSets
import mdv.chess.app.ui.chess.buildPgn
import mdv.chess.app.ui.chess.GameAutoSave
import mdv.chess.app.ui.chess.isWhitePiece
import mdv.chess.app.ui.chess.positionsAfter
import mdv.chess.app.ui.chess.resolve
import mdv.chess.app.ui.chess.sansForMoves
import mdv.chess.app.ui.chess.snapshotLegalMoves
import mdv.chess.app.ui.rememberHaptics
import mdv.chess.app.ui.rememberMdvSounds
import mdv.chess.app.ui.components.ChessBoard
import mdv.chess.app.ui.components.TypewriterText
import mdv.chess.app.ui.components.CatSpeechBubble
import mdv.chess.app.ui.components.MdvButton
import mdv.chess.app.ui.components.MdvButtonSize
import mdv.chess.app.ui.components.MdvButtonVariant
import mdv.chess.app.ui.components.MdvIcon
import mdv.chess.app.ui.components.MdvIconButton
import mdv.chess.app.ui.components.blockHorizontalDrags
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
    val sounds = rememberMdvSounds(prefs.sounds)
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
    // Una sola generación de movimientos legales por posición: la comparten
    // selección, validación de la promoción y el toque.
    val legalSnapshot = remember(position) { snapshotLegalMoves(position) }
    var toolsOpen by remember { mutableStateOf(false) }
    var immersive by remember { mutableStateOf(false) }
    var resignOpen by remember { mutableStateOf(false) }
    var drawOpen by remember { mutableStateOf(false) }
    var abandonSaved by remember { mutableStateOf(false) }
    var beginJob by remember { mutableStateOf<Job?>(null) }

    // Gato rival de la partida y registro de auditoría en vivo.
    val scope = rememberCoroutineScope()
    val catRepository = remember { CatStateRepository(LocalData.database(context).characterDao()) }
    var rival by remember { mutableStateOf(CatRoster.all.first()) }
    var auditNote by remember { mutableStateOf<String?>(null) }
    // Reacción visible del gato rival durante la partida (texto + pose).
    val reactionDirector = remember { MatchReactionDirector() }
    var currentReaction by remember { mutableStateOf<CatReaction?>(null) }
    var rivalEmotion by remember { mutableStateOf(CatEmotion.CALM) }

    // Relojes
    var whiteMs by remember { mutableLongStateOf(0L) }
    var blackMs by remember { mutableLongStateOf(0L) }
    var incrementMs by remember { mutableLongStateOf(0L) }
    var clockRunning by remember { mutableStateOf(false) }
    var clockHistory by remember { mutableStateOf(listOf<Pair<Long, Long>>()) }

    fun modeTag(): String = when {
        twoPlayers -> "2p"
        playerWhite -> "bot|w"
        else -> "bot|b"
    }

    /** Instantánea del jugador con lo que ya existe en la app (sin inventar datos). */
    fun playerSnapshot(): PlayerSnapshot = CatRival.snapshot(stats)

    fun finish(reason: String, token: String, isMate: Boolean = false, isTimeOut: Boolean = false) {
        if (resultMessage != null) return
        resultMessage = reason
        clockRunning = false
        if (isTimeOut) sounds.flagFall()
        if (!twoPlayers) {
            val outcome = when {
                token == "1/2-1/2" -> GameOutcome.DRAW
                token == "1-0" && playerWhite -> GameOutcome.WIN
                token == "0-1" && !playerWhite -> GameOutcome.WIN
                else -> GameOutcome.LOSS
            }
            stats.recordGame(outcome)
            val catEvent = when (outcome) {
                GameOutcome.WIN -> CatEvent.GameLost(blunder = true) // el gato perdió
                GameOutcome.LOSS -> CatEvent.GameWon(brilliant = true) // el gato ganó
                GameOutcome.DRAW -> CatEvent.Idle(EmotionEngine.DECAY_MINUTES)
            }
            scope.launch(Dispatchers.IO) {
                runCatching { catRepository.applyEvent(rival.id, catEvent) }
            }
            when (outcome) {
                GameOutcome.WIN -> sounds.win()
                GameOutcome.DRAW, GameOutcome.LOSS -> if (!isTimeOut) sounds.drawLoss()
            }
        } else {
            // Dos jugadores: sonido neutro de fin (mate/derrota o tablas).
            if (!isTimeOut) sounds.drawLoss()
        }
        runCatching {
            // Escritura en scope de proceso: no bloquea el frame final.
            library.saveDetached(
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
        val before = position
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
        clockHistory = clockHistory + (whiteMs to blackMs)
        // Dos jugadores: el tablero se orienta hacia quien mueve.
        if (twoPlayers && prefs.autoFlip) flipped = !next.isWhiteTurn()
        // Sonido según tipo de jugada.
        val isCapture = before.pieceAt(move.to) != '.' || (before.pieceAt(move.from).lowercaseChar() == 'p' && move.from % 8 != move.to % 8 && before.pieceAt(move.to) == '.')
        val isCastle = before.pieceAt(move.from).lowercaseChar() == 'k' && kotlin.math.abs(move.from % 8 - move.to % 8) == 2
        when {
            isCastle -> sounds.castle()
            isCapture -> sounds.capture()
            else -> sounds.move()
        }
        if (move.promotion != null) sounds.promote()
        if (MoveGeneratorKt.isInCheck(next) && !MoveGeneratorKt.isCheckmate(next)) sounds.check()
        // Háptica inmersiva experimental.
        if (prefs.immersiveHaptics) {
            if (move.promotion != null && prefs.hapticPromotion) {
                haptics.celebratePromotion()
            } else if (prefs.hapticBrilliant && isBrilliantMove(before, move, next)) {
                haptics.celebrateBrilliant()
            }
        }
        val status = ChessGameStatus.statusOf(next, positions)
        // Reacción del gato rival ante eventos de la partida (frecuencia acotada).
        // Solo ante jugadas del humano; las del bot no generan reacción del rival.
        if (!twoPlayers && moverWasWhite == playerWhite) {
            val nowMs = System.currentTimeMillis()
            val event = when {
                // Mate se maneja en la reacción de final de partida (WIN/LOSS), no aquí.
                MoveGeneratorKt.isCheckmate(next) -> null
                MoveGeneratorKt.isInCheck(next) -> CatMatchEvent.CHECK
                move.promotion != null -> CatMatchEvent.PROMOTION
                isCapture -> CatMatchEvent.CAPTURE
                else -> null
            }
            val phase = gamePhase(sans.size)
            if (event != null && event.trigger in allowedTriggers(phase)) {
                scope.launch(Dispatchers.IO) {
                    val emotion = catRepository.emotion(rival.id)
                    withContext(Dispatchers.Main) {
                        rivalEmotion = emotion
                        val reaction = reactionDirector.reaction(event, emotion, rival.id, nowMs)
                        if (reaction != null) currentReaction = reaction
                    }
                }
            }
        }
        if (status != null) {
            if (MoveGeneratorKt.isCheckmate(next) && prefs.hapticMate) haptics.celebrateMate()
            val token = when {
                MoveGeneratorKt.isCheckmate(next) -> if (next.isWhiteTurn()) "0-1" else "1-0"
                else -> "1/2-1/2"
            }
            // Reacción de final de partida.
            if (!twoPlayers && moverWasWhite == playerWhite) {
                val nowMs = System.currentTimeMillis()
                val endEvent = when {
                    MoveGeneratorKt.isCheckmate(next) -> if (next.isWhiteTurn() == playerWhite) CatMatchEvent.LOSS else CatMatchEvent.WIN
                    else -> CatMatchEvent.DRAW
                }
                scope.launch(Dispatchers.IO) {
                    val emotion = catRepository.emotion(rival.id)
                    withContext(Dispatchers.Main) {
                        rivalEmotion = emotion
                        val reaction = reactionDirector.reaction(endEvent, emotion, rival.id, nowMs)
                        if (reaction != null) currentReaction = reaction
                    }
                }
            }
            finish(status, token, isMate = MoveGeneratorKt.isCheckmate(next))
        } else {
            prefs.saveLastGame(startFen, ucis, modeTag(), null, whiteMs, blackMs, incrementMs)
        }
    }

    /** Guarda en la biblioteca una partida abandonada sin terminarla. */
    fun saveAbandoned() {
        if (!GameAutoSave.shouldSave(started, sans.size, resultMessage != null, abandonSaved)) return
        abandonSaved = true
        runCatching {
            library.saveDetached(
                LibraryItem(
                    type = LibraryType.PGN,
                    title = GameAutoSave.title(sans.size),
                    content = buildPgn(startFen, sans, "*"),
                ),
            )
        }
    }

    // Al salir de la pantalla (pestaña, pager o activity) se guarda la partida.
    val saveAbandonedLatest by rememberUpdatedState<() -> Unit> { saveAbandoned() }
    DisposableEffect(Unit) {
        onDispose { saveAbandonedLatest() }
    }

    fun begin(
        fromFen: String? = null,
        fromUcis: List<String> = emptyList(),
        twoPlayerOverride: Boolean? = null,
        playerWhiteOverride: Boolean? = null,
        restoreWhiteMs: Long? = null,
        restoreBlackMs: Long? = null,
        restoreIncrementMs: Long? = null,
    ) {
        val twoP = twoPlayerOverride ?: (mode == 1)
        val pw = playerWhiteOverride ?: when (colorChoice) {
            0 -> true
            1 -> false
            else -> Random.nextBoolean()
        }
        val baseFen = fromFen ?: Position.START_FEN
        val startFenSafe = if (runCatching { Position.INSTANCE.parse(baseFen) }.isSuccess) baseFen else Position.START_FEN
        beginJob?.cancel()
        beginJob = scope.launch {
            // Reconstruir una partida larga no puede bloquear el frame del toque.
            val loaded = withContext(Dispatchers.Default) {
                runCatching {
                    positionsAfter(startFenSafe, fromUcis) ?: listOf(Position.INSTANCE.parse(startFenSafe))
                }.getOrElse {
                    listOf(runCatching { Position.INSTANCE.parse(Position.START_FEN) }.getOrElse { Position.INSTANCE.start() })
                }
            }
            val restoredSans = withContext(Dispatchers.Default) { sansForMoves(startFenSafe, fromUcis) }
            twoPlayers = twoP
            playerWhite = pw
            startFen = startFenSafe
            positions = loaded
            position = loaded.last()
            ucis = fromUcis
            sans = restoredSans
            lastMove = null
            selected = null
            targets = emptySet()
            resultMessage = null
            pendingPromotion = null
            thinking = false
            flipped = if (twoP && prefs.autoFlip) !position.isWhiteTurn() else !pw
            val base = if (clockEnabled) clockMinutes * 60_000L else 0L
            incrementMs = restoreIncrementMs ?: if (clockEnabled) clockIncrementSeconds * 1_000L else 0L
            whiteMs = restoreWhiteMs ?: base
            blackMs = restoreBlackMs ?: base
            clockHistory = listOf(whiteMs to blackMs)
            val restoredClock = restoreWhiteMs != null && restoreBlackMs != null
            clockEnabled = if (restoredClock) (whiteMs > 0L || blackMs > 0L || (restoreIncrementMs ?: 0L) > 0L) else clockEnabled
            clockRunning = if (restoredClock) (whiteMs > 0L && blackMs > 0L) && resultMessage == null else base > 0
            rival = CatRoster.byId(prefs.selectedRivalId ?: CatIntroDirector.featured(stats.gamesPlayed, playerSnapshot()).id) ?: CatIntroDirector.featured(stats.gamesPlayed, playerSnapshot())
            auditNote = null
            currentReaction = null
            reactionDirector.reset()
            // Asegurar roster en IO.
            scope.launch(Dispatchers.IO) {
                runCatching { catRepository.ensureRoster(listOf(rival)) }
            }
            // No resetear selectedRivalId: se conserva la elección del usuario.
            abandonSaved = false
            scope.launch(Dispatchers.IO) {
                runCatching { catRepository.ensureRoster(listOf(rival)) }
            }
            started = true
        }
    }

    LaunchedEffect(continueGame) {
        if (continueGame) {
            val recent = prefs.recentGame()
            if (recent != null) {
                val twoP = recent.mode == "2p"
                val pw = if (recent.mode == "bot|b") false else true
                val hasClock = recent.whiteMs > 0L || recent.blackMs > 0L
                begin(
                    fromFen = recent.fen,
                    fromUcis = recent.moves,
                    twoPlayerOverride = twoP,
                    playerWhiteOverride = pw,
                    restoreWhiteMs = if (hasClock) recent.whiteMs else null,
                    restoreBlackMs = if (hasClock) recent.blackMs else null,
                    restoreIncrementMs = if (hasClock) recent.incrementMs else null,
                )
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
                    finish("Tiempo agotado · ganan negras", "0-1", isTimeOut = true)
                }
            } else {
                blackMs -= 200
                if (blackMs <= 0) {
                    blackMs = 0
                    finish("Tiempo agotado · ganan blancas", "1-0", isTimeOut = true)
                }
            }
        }
    }

    // Reacción de inicio de partida (tras 2s para que el jugador vea el tablero).
    LaunchedEffect(started, rival) {
        if (!started) return@LaunchedEffect
        delay(2_000)
        if (resultMessage != null) return@LaunchedEffect
        val emotion = withContext(Dispatchers.IO) { catRepository.emotion(rival.id) }
        rivalEmotion = emotion
        val reaction = reactionDirector.reaction(CatMatchEvent.START, emotion, rival.id, System.currentTimeMillis())
        if (reaction != null) currentReaction = reaction
    }

    // Detección de inactividad del jugador: dispara IDLE y LONG_THINK.
    LaunchedEffect(position, started, twoPlayers, resultMessage) {
        if (!started || twoPlayers || resultMessage != null) return@LaunchedEffect
        val botWhite = !playerWhite
        if (position.isWhiteTurn() == botWhite) return@LaunchedEffect
        // Es turno del humano: esperar y disparar reacciones de inactividad.
        delay(15_000)
        if (resultMessage != null) return@LaunchedEffect
        val idleEmotion = withContext(Dispatchers.IO) { catRepository.emotion(rival.id) }
        rivalEmotion = idleEmotion
        val idleReaction = reactionDirector.reaction(CatMatchEvent.IDLE, idleEmotion, rival.id, System.currentTimeMillis())
        if (idleReaction != null) currentReaction = idleReaction
        delay(20_000)
        if (resultMessage != null) return@LaunchedEffect
        val longThinkEmotion = withContext(Dispatchers.IO) { catRepository.emotion(rival.id) }
        rivalEmotion = longThinkEmotion
        val longThinkReaction = reactionDirector.reaction(CatMatchEvent.LONG_THINK, longThinkEmotion, rival.id, System.currentTimeMillis())
        if (longThinkReaction != null) currentReaction = longThinkReaction
    }

    // Turno del bot: el gato rival modula la búsqueda y la auditoría corre en vivo.
    LaunchedEffect(position, started, twoPlayers, resultMessage) {
        if (!started || twoPlayers || resultMessage != null) return@LaunchedEffect
        val botWhite = !playerWhite
        if (position.isWhiteTurn() != botWhite) return@LaunchedEffect
        thinking = true
        var lastInfo: SearchInfo? = null
        val audit = SearchAuditSession(phase = PhaseDetector.fromFen(position.fen()))
        try {
            val snapshot = playerSnapshot()
            val limits = CatRival
                .limits(BotLevels.limits(difficulty), rival, CatRival.patterns(snapshot))
                .copy(multiPv = 3)
            engineManager.search(position.fen(), emptyList(), limits).collect { info ->
                lastInfo = info
                audit.onInfo(info).forEach { anomaly ->
                    val spot = anomaly.toBlindSpot(CanonicalPosition.epd(position.fen()))
                    if (BlindSpotRegistry.record(spot)) {
                        val sign = if (anomaly.deltaCp >= 0) "+" else ""
                        auditNote = "${rival.name} · d${anomaly.depth}: $sign${anomaly.deltaCp} cp"
                        scope.launch(Dispatchers.IO) {
                            runCatching {
                                catRepository.remember(
                                    rival.id,
                                    "blind_spot:${spot.id}",
                                    spot.features.joinToString(","),
                                )
                            }
                        }
                    }
                }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            // Motor no disponible: la partida sigue jugable por el humano.
        } finally {
            thinking = false
        }
        val info = lastInfo
        val chosen = CatMoveChooser.choose(
            info?.lines.orEmpty(),
            rival.playStyle().blunderRisk,
            Random.nextFloat(),
        )
        val uci = chosen ?: info?.bestMove
        if (uci != null && resultMessage == null) {
            val legal = MoveGeneratorKt.legalMoves(position)
            val move = legal.firstOrNull { it.uci == uci }
                ?: legal.firstOrNull { it.uci == info?.bestMove }
            if (move != null) applyMove(move)
        }
    }

    fun undo() {
        // No revivir una partida terminada: el resultado ya fue registrado/guardado.
        if (resultMessage != null) return
        val drop = if (!twoPlayers) 2 else 1
        if (positions.size <= drop) return
        val newSize = (positions.size - drop).coerceAtLeast(1)
        positions = positions.take(newSize)
        ucis = ucis.take(newSize - 1)
        sans = sans.take(newSize - 1)
        clockHistory = clockHistory.take(newSize)
        val restoredClock = clockHistory.lastOrNull()
        if (restoredClock != null) {
            whiteMs = restoredClock.first
            blackMs = restoredClock.second
        }
        position = positions.last()
        lastMove = null
        selected = null
        targets = emptySet()
        pendingPromotion = null
        if (twoPlayers && prefs.autoFlip) flipped = !position.isWhiteTurn()
        prefs.saveLastGame(startFen, ucis, modeTag(), null, whiteMs, blackMs, incrementMs)
    }

    fun onSquare(square: Int) {
        if (resultMessage != null || thinking) return
        // Se resuelve contra la posición viva del tap: una clausura puede
        // ejecutarse después de una jugada del bot o de un evento tardío.
        val legalMoves = legalSnapshot.resolve(position)
        val piece = position.pieceAt(square)
        val side = position.isWhiteTurn()
        val sel = selected
        if (sel == null) {
            if (piece != '.' && isWhitePiece(piece) == side) {
                selected = square
                targets = legalMoves.filter { it.from == square }.map { it.to }.toSet()
            }
            return
        }
        if (square == sel) {
            selected = null
            targets = emptySet()
            return
        }
        val candidates = legalMoves.filter { it.from == sel && it.to == square }
        if (candidates.isEmpty()) {
            if (piece != '.' && isWhitePiece(piece) == side) {
                selected = square
                targets = legalMoves.filter { it.from == square }.map { it.to }.toSet()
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
                            val candidates = legalSnapshot.resolve(position)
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
                    onSelect = { sounds.uiTap(); mode = it },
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
                        onSelect = { sounds.uiTap(); colorChoice = it },
                        compact = true,
                        contentPadding = PaddingValues(0.dp),
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "Dificultad · nivel $difficulty/${BotLevels.MAX} · ${BotLevels.label(difficulty)}",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Slider(
                        value = difficulty.toFloat(),
                        onValueChange = {
                            val v = it.roundToInt().coerceIn(BotLevels.MIN, BotLevels.MAX)
                            if (v != difficulty) sounds.uiTick()
                            difficulty = v
                        },
                        onValueChangeFinished = { prefs.updateBotLevel(difficulty) },
                        valueRange = BotLevels.MIN.toFloat()..BotLevels.MAX.toFloat(),
                        steps = BotLevels.MAX - BotLevels.MIN - 1,
                    )
                    Text(
                        "${BotLevels.MAX} niveles: más nivel, más profundidad y tiempo de búsqueda.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                    val metCats = CatIntroDirector.metCats(stats.gamesPlayed)
                    val teaser = CatIntroDirector.nextTeaser(stats.gamesPlayed)
                    val defaultRival = CatIntroDirector.featured(stats.gamesPlayed, playerSnapshot())
                    if (prefs.selectedRivalId == null) {
                        LaunchedEffect(defaultRival.id) {
                            prefs.updateSelectedRivalId(defaultRival.id)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Rival", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        metCats.forEach { cat ->
                            val selected = prefs.selectedRivalId == cat.id
                            OutlinedButton(
                                onClick = { sounds.uiTap(); prefs.updateSelectedRivalId(cat.id) },
                                colors = if (selected) ButtonDefaults.outlinedButtonColors(
                                    containerColor = cs.primaryContainer,
                                    contentColor = cs.onPrimaryContainer,
                                ) else ButtonDefaults.outlinedButtonColors(),
                            ) {
                                Text(cat.name, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        teaser?.let { t ->
                            OutlinedButton(
                                onClick = {},
                                enabled = false,
                            ) {
                                Text("???", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    val chosenRival = CatRoster.byId(prefs.selectedRivalId ?: defaultRival.id) ?: defaultRival
                    Text(
                        "${chosenRival.name} · ${chosenRival.specialty}",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.primary,
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text("Reloj", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                PillSelector(
                    options = listOf("Sin reloj", "Personalizado"),
                    selectedIndex = if (clockEnabled) 1 else 0,
                    onSelect = { sounds.uiTap(); clockEnabled = it == 1 },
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
                        onValueChange = {
                            val v = it.roundToInt().coerceIn(1, 60)
                            if (v != clockMinutes) sounds.uiTick()
                            clockMinutes = v
                        },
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
                        onValueChange = {
                            val v = it.roundToInt().coerceIn(0, 30)
                            if (v != clockIncrementSeconds) sounds.uiTick()
                            clockIncrementSeconds = v
                        },
                        valueRange = 0f..30f,
                        steps = 29,
                    )
                }
                Spacer(Modifier.height(16.dp))
                Button(onClick = { sounds.uiTap(); begin() }, modifier = Modifier.fillMaxWidth()) {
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

    if (immersive) {
        Box(modifier.fillMaxSize()) {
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
                rotatePieces = prefs.rotatePieces && !(twoPlayers && prefs.autoFlip),
                onSquare = ::onSquare,
                modifier = Modifier.align(Alignment.Center).fillMaxWidth().padding(8.dp).blockHorizontalDrags(),
            )
            Row(
                Modifier.align(Alignment.TopEnd).padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (position.isWhiteTurn()) "Turno: blancas" else "Turno: negras",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                )
                MdvIconButton(MdvIcon.Tools, "Herramientas de la partida", onClick = { toolsOpen = true })
                MdvIconButton(
                    MdvIcon.Close,
                    "Salir de pantalla completa",
                    onClick = { immersive = false },
                    variant = MdvButtonVariant.Ghost,
                )
            }
        }
        if (toolsOpen) {
            MatchToolsDialog(
                prefs = prefs,
                flipped = flipped,
                onFlip = { flipped = !flipped },
                pgn = { buildPgn(startFen, sans, "*") },
                fen = { position.fen() },
                onClose = { toolsOpen = false },
            )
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
                    if (twoPlayers) "Dos jugadores" else "Contra ${rival.name}",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    if (resultMessage != null) resultMessage.orEmpty()
                    else if (thinking) "El bot piensa…"
                    else if (position.isWhiteTurn()) "Turno: blancas" else "Turno: negras",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (resultMessage != null) cs.primary else cs.onSurfaceVariant,
                )
                auditNote?.let {
                    Mono(it, size = 10.sp, color = cs.tertiary)
                }

            }
            if (thinking) {
                CircularProgressIndicator(Modifier.height(18.dp), strokeWidth = 2.dp, color = cs.primary)
            }
            MdvIconButton(MdvIcon.Tools, "Herramientas de la partida", onClick = { toolsOpen = true })
            Spacer(Modifier.height(4.dp))
            MdvIconButton(MdvIcon.Fullscreen, "Pantalla completa", onClick = { immersive = true })
            MdvButton(
                "Nueva",
                onClick = {
                    saveAbandoned()
                    started = false
                    clockRunning = false
                    resultMessage = null
                },
                variant = MdvButtonVariant.Ghost,
                size = MdvButtonSize.Sm,
            )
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

        // Burbuja verde del gato rival (aparece a un lado del gato, temporal).
        // Espacio reservado para que el tablero no se mueva al aparecer/desaparecer.
        Box(Modifier.fillMaxWidth().heightIn(min = 64.dp)) {
            if (!twoPlayers) {
                CatSpeechBubble(
                    reaction = currentReaction,
                    catId = rival.id,
                    sounds = sounds,
                    catName = rival.name,
                    emotion = rivalEmotion,
                )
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
            rotatePieces = prefs.rotatePieces && !(twoPlayers && prefs.autoFlip),
            onSquare = ::onSquare,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).blockHorizontalDrags(),
        )

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MdvButton(
                "Deshacer",
                onClick = ::undo,
                enabled = resultMessage == null && positions.size > if (!twoPlayers) 2 else 1,
                modifier = Modifier.weight(1f),
                variant = MdvButtonVariant.Outline,
            )
            MdvIconButton(MdvIcon.Flip, "Girar tablero", onClick = { flipped = (flipped == false) })
            MdvButton(
                "Rendirse",
                onClick = { resignOpen = true },
                enabled = resultMessage == null,
                modifier = Modifier.weight(1f),
                variant = MdvButtonVariant.Outline,
                leading = { MdvIcon(MdvIcon.Flag, size = 16.dp) },
            )
            MdvIconButton(MdvIcon.Draw, "Tablas", onClick = { drawOpen = true }, enabled = resultMessage == null)
        }

        Panel(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            contentPadding = PaddingValues(12.dp),
        ) {
            Text("Jugadas", style = MaterialTheme.typography.titleSmall)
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

    if (toolsOpen) {
        MatchToolsDialog(
            prefs = prefs,
            flipped = flipped,
            onFlip = { flipped = !flipped },
            pgn = { buildPgn(startFen, sans, "*") },
            fen = { position.fen() },
            onClose = { toolsOpen = false },
        )
    }

    if (resignOpen) {
        AlertDialog(
            onDismissRequest = { resignOpen = false },
            title = { Text("Rendirse") },
            text = {
                if (twoPlayers) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("¿Quién se rinde?", style = MaterialTheme.typography.bodyMedium)
                        Button(
                            onClick = {
                                resignOpen = false
                                finish("Se rindieron las blancas", "0-1")
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Blancas") }
                        Button(
                            onClick = {
                                resignOpen = false
                                finish("Se rindieron las negras", "1-0")
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Negras") }
                    }
                } else {
                    Text("¿Seguro que quieres rendirte?")
                }
            },
            confirmButton = {
                if (!twoPlayers) {
                    TextButton(onClick = {
                        resignOpen = false
                        val token = if (position.isWhiteTurn()) "0-1" else "1-0"
                        finish("Te rendiste", token)
                    }) { Text("Rendirme") }
                }
            },
            dismissButton = { TextButton(onClick = { resignOpen = false }) { Text("Cancelar") } },
        )
    }

    if (drawOpen) {
        AlertDialog(
            onDismissRequest = { drawOpen = false },
            title = { Text("Tablas") },
            text = { Text("¿Acordar tablas y terminar la partida?") },
            confirmButton = {
                TextButton(onClick = {
                    drawOpen = false
                    finish("Tablas acordadas", "1/2-1/2")
                }) { Text("Aceptar tablas") }
            },
            dismissButton = { TextButton(onClick = { drawOpen = false }) { Text("Cancelar") } },
        )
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

private fun pieceValue(piece: Char): Int = when (piece.uppercaseChar()) {
    'P' -> 100; 'N' -> 320; 'B' -> 330; 'R' -> 500; 'Q' -> 900; 'K' -> 20_000
    else -> 0
}

/**
 * Heurística experimental de "jugada brillante": la pieza movida queda capturable
 * y aun así la jugada gana material o da jaque (sacrificio con intención).
 */
private fun isBrilliantMove(before: Position, move: Move, after: Position): Boolean {
    val moved = pieceValue(before.pieceAt(move.from))
    val captured = pieceValue(before.pieceAt(move.to))
    val attacked = MoveGeneratorKt.legalMoves(after).any { it.to == move.to }
    val givesCheck = MoveGeneratorKt.isInCheck(after)
    return attacked && (captured > moved || (givesCheck && moved >= 300))
}

/** Ventana flotante de ajustes de la partida en curso (llave inglesa). */
@Composable
private fun MatchToolsDialog(
    prefs: AppPrefs,
    flipped: Boolean,
    onFlip: () -> Unit,
    pgn: () -> String,
    fen: () -> String,
    onClose: () -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onClose,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ajustes", modifier = Modifier.weight(1f))
                TextButton(onClick = onClose) { Text("✕") }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SwitchRow("Tablero invertido", flipped, { onFlip() })
                SwitchRow("Orientar por turno (2 jugadores)", prefs.autoFlip, prefs::updateAutoFlip)
                SwitchRow(
                    "Girar piezas del rival",
                    prefs.rotatePieces,
                    prefs::updateRotatePieces,
                    enabled = !prefs.autoFlip,
                )
                if (prefs.autoFlip) {
                    Text(
                        "Desactiva \"Orientar por turno\" para usar piezas giradas fijas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(4.dp))
                Text(
                    "VIBRACIÓN INMERSIVA (EXPERIMENTAL)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                SwitchRow("Activar", prefs.immersiveHaptics, prefs::updateImmersiveHaptics)
                SwitchRow("Al dar mate", prefs.hapticMate, prefs::updateHapticMate, prefs.immersiveHaptics)
                SwitchRow("Al promover", prefs.hapticPromotion, prefs::updateHapticPromotion, prefs.immersiveHaptics)
                SwitchRow("Jugada brillante", prefs.hapticBrilliant, prefs::updateHapticBrilliant, prefs.immersiveHaptics)

                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(pgn()))
                            Toast.makeText(context, "PGN copiado", Toast.LENGTH_SHORT).show()
                        },
                        contentPadding = PaddingValues(horizontal = 6.dp),
                    ) { Text("Copiar PGN") }
                    TextButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(fen()))
                            Toast.makeText(context, "FEN copiado", Toast.LENGTH_SHORT).show()
                        },
                        contentPadding = PaddingValues(horizontal = 6.dp),
                    ) { Text("Copiar FEN") }
                }
            }
        },
        confirmButton = {},
    )
}

@Composable
private fun SwitchRow(
    title: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}
