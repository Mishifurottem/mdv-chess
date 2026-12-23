package mdv.chess.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.withContext
import mdv.chess.app.data.AppPrefs
import mdv.chess.app.data.PuzzleLibrary
import mdv.chess.app.data.recommendCategory
import mdv.chess.app.data.StatsStore
import mdv.chess.app.data.loadLichessPuzzles
import mdv.chess.app.ui.chess.BoardPalettes
import mdv.chess.app.ui.chess.MateSolver
import mdv.chess.app.ui.chess.PieceSets
import mdv.chess.app.ui.chess.PuzzleFlow
import mdv.chess.app.ui.chess.isWhitePiece
import mdv.chess.app.ui.chess.resolve
import mdv.chess.app.ui.chess.snapshotLegalMoves
import mdv.chess.app.ui.chess.squareName
import mdv.chess.app.ui.rememberHaptics
import mdv.chess.app.ui.rememberMdvSounds
import mdv.chess.app.ui.components.ChessBoard
import mdv.chess.app.ui.components.EmptyState
import mdv.chess.app.ui.components.MetricTile
import mdv.chess.app.ui.components.Panel
import mdv.chess.app.ui.components.PillSelector
import mdv.chess.app.ui.components.SectionHeader
import mdv.chess.app.ui.components.MdvIcon
import mdv.chess.app.ui.components.MdvIconButton
import mdv.chess.core.Move
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position

/** Nombre en español de una pieza FEN, con artículo (para mensajes de pista). */
private fun pieceName(piece: Char): String = when (piece.uppercaseChar()) {
    'K' -> "el rey"
    'Q' -> "la dama"
    'R' -> "la torre"
    'B' -> "el alfil"
    'N' -> "el caballo"
    'P' -> "el peón"
    else -> "la pieza"
}

@Composable
fun TrainSection(prefs: AppPrefs, stats: StatsStore, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val haptics = rememberHaptics(prefs.haptics)
    val sounds = rememberMdvSounds(prefs.sounds)
    val scope = rememberCoroutineScope()

    val context = LocalContext.current
    var lichessPuzzles by remember { mutableStateOf<List<mdv.chess.app.data.ChessPuzzle>>(emptyList()) }
    LaunchedEffect(Unit) {
        lichessPuzzles = withContext(kotlinx.coroutines.Dispatchers.IO) { loadLichessPuzzles(context) }
    }
    val allPuzzles = remember(lichessPuzzles) { PuzzleLibrary + lichessPuzzles }
    // Recomendación local: partidas contra el bot + precisión por categoría.
    val recommended = remember(stats.gamesPlayed) { recommendCategory(stats.trainingProfile()) }
    val pool = remember(recommended, allPuzzles) {
        allPuzzles.filter { it.category == recommended }.ifEmpty { allPuzzles }
    }
    var index by remember(recommended) { mutableIntStateOf(0) }
    if (pool.isEmpty()) {
        EmptyState("Sin puzzles", "Todavía no hay puzzles disponibles.")
        return
    }
    val safeIndex = index.coerceIn(pool.indices)
    val puzzle = pool[safeIndex]
    // Referencia viva al puzzle actual: evita que corrutinas del puzzle anterior
    // (respuesta del bot/validación) escriban estado al avanzar.
    val currentPuzzle = rememberUpdatedState(puzzle)
    // Clave por puzzle completo: hay FEN repetidos entre categorías y con solo el FEN
    // el estado (resuelto, tablero…) no se reiniciaba al cambiar de puzzle.
    val startPosition = remember(puzzle) { Position.INSTANCE.parse(puzzle.fen) }
    val attackerWhite = startPosition.isWhiteTurn()
    var flipped by remember(puzzle) { mutableStateOf(!attackerWhite) }

    var position by remember(puzzle) { mutableStateOf(startPosition) }
    var selected by remember(puzzle) { mutableStateOf<Int?>(null) }
    var targets by remember(puzzle) { mutableStateOf(emptySet<Int>()) }
    var lastMove by remember(puzzle) { mutableStateOf<Pair<Int, Int>?>(null) }
    var solved by remember(puzzle) { mutableStateOf(false) }
    var message by remember(puzzle) { mutableStateOf<String?>(null) }
    var messageIsError by remember(puzzle) { mutableStateOf(false) }
    var validating by remember(puzzle) { mutableStateOf(false) }
    var pendingPromotion by remember(puzzle) { mutableStateOf<Pair<Int, Int>?>(null) }
    var lineIndex by remember(puzzle) { mutableIntStateOf(0) }
    var attackerMovesMade by remember(puzzle) { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    val solvedTitles = remember { listOf<String>().toMutableStateList() }
    val seenTitles = remember { mutableStateListOf<String>() }

    val legalSnapshot = remember(position) { snapshotLegalMoves(position) }
    // Piezas del bando que resuelve: punto indicador para saber qué se puede mover.
    val movable = remember(position, solved, validating) {
        if (solved || validating) emptySet()
        else legalSnapshot.resolve(position)
            .filter { isWhitePiece(position.pieceAt(it.from)) == attackerWhite }
            .map { it.from }
            .toSet()
    }

    fun reset() {
        position = startPosition
        selected = null
        targets = emptySet()
        lastMove = null
        solved = false
        validating = false
        message = null
        messageIsError = false
        pendingPromotion = null
        lineIndex = 0
        attackerMovesMade = 0
    }

    fun register(success: Boolean) {
        if (success) {
            solved = true
            streak++
            stats.recordPuzzle(puzzle.category, true, streak)
            haptics.success()
            sounds.puzzleSolved()
            message = if (puzzle.mateIn > 0) "¡Resuelto! Mate en ${puzzle.mateIn}" else "¡Jugada correcta!"
            messageIsError = false
            if (puzzle.title !in solvedTitles) solvedTitles.add(puzzle.title)
            if (puzzle.title !in seenTitles) seenTitles.add(puzzle.title)
        } else {
            streak = 0
            stats.recordPuzzle(puzzle.category, false, 0)
            haptics.error()
            sounds.illegal()
            message = "No es la mejor jugada · intenta otra"
            messageIsError = true
        }
    }


    /** Juega la respuesta automática del rival tras una jugada correcta. */
    fun playBotReply(preferredReply: String?) {
        validating = true
        message = "Bien · responde el rival…"
        messageIsError = false
        val replySnapshot = preferredReply
        val posSnapshot = position
        scope.launch {
            try {
                delay(450)
                if (currentPuzzle.value !== puzzle) return@launch
                val replyMove = withContext(Dispatchers.Default) {
                    val remaining = puzzle.mateIn - attackerMovesMade
                    val legal = MoveGeneratorKt.legalMoves(posSnapshot)
                    // Si hay línea preferida y es legal, usarla.
                    val lineMove = replySnapshot?.let { uci ->
                        legal.firstOrNull { PuzzleFlow.sameMove(it.uci, uci) }
                    }
                    if (lineMove != null) return@withContext lineMove
                    // Si es puzzle de mate, elegir defensa que aún permita mate forzado (cualquier defensa válida).
                    if (puzzle.mateIn > 0 && remaining > 0) {
                        withTimeoutOrNull(15_000L) {
                            legal.firstOrNull { dm ->
                                val afterDef = MoveGeneratorKt.makeMove(posSnapshot, dm)
                                MoveGeneratorKt.isCheckmate(afterDef) ||
                                    MateSolver.hasForcedMate(afterDef, attackerWhite, 2 * remaining - 1)
                            }
                        } ?: legal.firstOrNull()
                    } else {
                        legal.firstOrNull()
                    }
                }
                if (replyMove != null) {
                    position = MoveGeneratorKt.makeMove(posSnapshot, replyMove)
                    lastMove = Pair(replyMove.from, replyMove.to)
                    sounds.move()
                    // Si el bot da jaque mate al usuario, el puzzle se pierde.
                    if (MoveGeneratorKt.isCheckmate(position)) {
                        solved = false
                        validating = false
                        message = "El rival da mate · reinicia el puzzle"
                        messageIsError = true
                        haptics.error()
                        sounds.illegal()
                        return@launch
                    }
                    // Avanzar índice de línea si coincidió con la línea.
                    val expectedLine = puzzle.line.getOrNull(lineIndex)
                    if (expectedLine != null && PuzzleFlow.sameMove(replyMove.uci, expectedLine)) {
                        lineIndex++
                    } else {
                        // Fuera de línea: invalidar seguimiento de línea.
                        lineIndex = puzzle.line.size
                    }
                }
                // No se registra como resuelto solo por conteo de jugadas del atacante;
                // el puzzle de mate se resuelve cuando el usuario da jaque mate (ver applyMove).
                val remaining = puzzle.mateIn - attackerMovesMade
                message = if (puzzle.mateIn > 0) "Tu turno · mate en $remaining" else "Tu turno"
                messageIsError = false
            } finally {
                validating = false
            }
        }
    }

    // Reutiliza la generación recordada solo si sigue siendo de esta posición.
    fun currentLegalMoves(): List<Move> = legalSnapshot.resolve(position)

    fun selectSquare(square: Int) {
        selected = square
        targets = currentLegalMoves().filter { it.from == square }.map { it.to }.toSet()
    }

    fun applyMove(move: Move) {
        val previous = position
        val next = MoveGeneratorKt.makeMove(position, move)
        position = next
        lastMove = Pair(move.from, move.to)
        selected = null
        targets = emptySet()

        val expectedLine = puzzle.line.getOrNull(lineIndex)
        val followsLine = expectedLine != null && PuzzleFlow.sameMove(move.uci, expectedLine)

        if (puzzle.mateIn > 0) {
            // Validación por objetivo: acepta cualquier jugada que mantenga mate forzado.
            val remainingMates = puzzle.mateIn - attackerMovesMade
            validating = true
            val moveWasOnLine = followsLine
            val lineReply = if (moveWasOnLine) puzzle.line.getOrNull(lineIndex + 1) else null
            if (moveWasOnLine) lineIndex++ // consumir jugada del atacante en la línea
            message = "Verificando jugada…"
            messageIsError = false
            scope.launch {
                var handedOff = false
                try {
                    val isMateNow = MoveGeneratorKt.isCheckmate(next)
                    val keepsMate = isMateNow || withTimeoutOrNull(15_000L) {
                        withContext(Dispatchers.Default) {
                            if (remainingMates <= 1) {
                                MoveGeneratorKt.isCheckmate(next)
                            } else {
                                MateSolver.hasForcedMate(next, attackerWhite, 2 * remainingMates - 2)
                            }
                        }
                    } ?: false
                    if (currentPuzzle.value !== puzzle) return@launch
                    if (keepsMate) {
                        attackerMovesMade++
                        // Un puzzle de mate se resuelve solo por objetivo: mate forzado alcanzado.
                        // No basta con haber hecho N jugadas; hay que dar jaque mate.
                        if (MoveGeneratorKt.isCheckmate(next)) {
                            register(true)
                        } else {
                            sounds.puzzleStep()
                            handedOff = true
                            playBotReply(lineReply)
                        }
                    } else {
                        // revertir
                        if (moveWasOnLine) lineIndex-- // deshacer consumo de línea
                        position = previous
                        lastMove = null
                        haptics.error()
                        sounds.illegal()
                        message = "No mantiene el mate en ${puzzle.mateIn} · intenta otra"
                        messageIsError = true
                    }
                } finally {
                    if (!handedOff) validating = false
                }
            }
        } else {
            // Táctica/final: seguir la línea si existe; si no, comparar solución.
            val success = if (expectedLine != null) {
                followsLine || MoveGeneratorKt.isCheckmate(next)
            } else {
                PuzzleFlow.sameMove(move.uci, puzzle.solution) || MoveGeneratorKt.isCheckmate(next)
            }
            if (success) {
                lineIndex++
                if (puzzle.line.isNotEmpty() && lineIndex >= puzzle.line.size) {
                    register(true)
                } else if (puzzle.line.isNotEmpty()) {
                    sounds.puzzleStep()
                    playBotReply(puzzle.line.getOrNull(lineIndex))
                } else {
                    register(true)
                }
            } else {
                position = previous
                lastMove = null
                haptics.error()
                sounds.illegal()
                message = "No es la mejor jugada · intenta otra"
                messageIsError = true
            }
        }
    }

    fun onSquare(square: Int) {
        if (solved || validating) return
        val piece = position.pieceAt(square)
        val side = position.isWhiteTurn()
        // En un puzzle solo juega el bando que resuelve; el resto de piezas no se toca.
        if (side != attackerWhite) return
        val sel = selected
        if (sel == null) {
            if (piece != '.' && isWhitePiece(piece) == side) selectSquare(square)
            return
        }
        if (square == sel) {
            selected = null
            targets = emptySet()
            return
        }
        val candidates = currentLegalMoves().filter { it.from == sel && it.to == square }
        if (candidates.isEmpty()) {
            if (piece != '.' && isWhitePiece(piece) == side) selectSquare(square)
            else {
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
        }
    }

    fun hint() {
        if (solved || validating) return
        val expected = puzzle.line.getOrNull(lineIndex) ?: puzzle.solution
        if (expected.length < 4) return
        val from = runCatching { mdv.chess.core.MoveKt.squareIndex(expected.substring(0, 2)) }.getOrDefault(-1)
        if (from !in 0..63) return
        val piece = position.pieceAt(from)
        if (piece == '.') return
        selected = from
        targets = currentLegalMoves().filter { it.from == from }.map { it.to }.toSet()
        message = "Pista: mueve ${pieceName(piece)} de ${squareName(from)}"
        messageIsError = false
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
                            val candidates = currentLegalMoves()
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

    Column(
        modifier
            .fillMaxSize()
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionHeader(
            kicker = "Entrenamiento",
            title = "Entrenar",
            subtitle = "Puzzles offline · se valida mate forzado y jugadas legales",
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        Text(
            "Recomendado: ${recommended.label}",
            style = MaterialTheme.typography.labelMedium,
            color = cs.primary,
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MetricTile("Racha", "$streak", Modifier.weight(1f))
            MetricTile("Resueltos", "${stats.puzzlesSolved}", Modifier.weight(1f))
            MetricTile("Precisión", "${stats.puzzleAccuracy}%", Modifier.weight(1f))
            MetricTile("Mejor", "${stats.bestStreak}", Modifier.weight(1f))
        }

        Panel(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(puzzle.title, style = MaterialTheme.typography.titleMedium)
                    val progress = if (puzzle.mateIn > 0 && !solved) " · jugada ${attackerMovesMade + 1}/${puzzle.mateIn}" else ""
                Text(
                    "${puzzle.category.label} · ${if (position.isWhiteTurn()) "juegan blancas" else "juegan negras"}$progress",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
                }
                Text(
                    "${safeIndex + 1}/${pool.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = cs.primary,
                )
            }
            Spacer(Modifier.height(12.dp))
            ChessBoard(
                position = position,
                palette = BoardPalettes[prefs.boardPalette.coerceIn(BoardPalettes.indices)],
                selected = selected,
                targets = targets,
                movablePieces = movable,
                lastMove = lastMove,
                flipped = flipped,
                showCoordinates = prefs.showCoordinates,
                pieceSet = PieceSets[prefs.pieceSet.coerceIn(PieceSets.indices)],
                showArrow = prefs.showArrow,
                onSquare = ::onSquare,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            AnimatedVisibility(message != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (validating) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(end = 8.dp).size(14.dp),
                            strokeWidth = 2.dp,
                            color = cs.primary,
                        )
                    }
                    Text(
                        message.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (messageIsError) cs.error else cs.primary,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = ::reset) { Text("Reiniciar") }
                TextButton(onClick = ::hint) { Text("Pista") }
                MdvIconButton(MdvIcon.Flip, "Girar tablero", onClick = { flipped = (flipped == false) })
                Button(
                    onClick = {
                        if (!solved && puzzle.title !in seenTitles) seenTitles.add(puzzle.title)
                        val next = PuzzleFlow.nextUnseen(pool.map { it.title }, safeIndex, seenTitles.toSet())
                        if (next == null) {
                            // Todos vistos: reiniciar ronda.
                            seenTitles.clear()
                            index = (safeIndex + 1) % pool.size
                            message = "Ronda completa · reiniciando lista"
                            messageIsError = false
                        } else {
                            index = next
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(if (solved) "Siguiente" else "Saltar")
                }
            }
        }

    }
}
