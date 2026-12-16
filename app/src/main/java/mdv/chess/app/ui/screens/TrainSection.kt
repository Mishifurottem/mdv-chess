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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mdv.chess.app.data.AppPrefs
import mdv.chess.app.data.PuzzleCategory
import mdv.chess.app.data.PuzzleLibrary
import mdv.chess.app.data.StatsStore
import mdv.chess.app.ui.chess.BoardPalettes
import mdv.chess.app.ui.chess.MateSolver
import mdv.chess.app.ui.chess.PieceSets
import mdv.chess.app.ui.chess.isWhitePiece
import mdv.chess.app.ui.chess.squareName
import mdv.chess.app.ui.rememberHaptics
import mdv.chess.app.ui.components.ChessBoard
import mdv.chess.app.ui.components.EmptyState
import mdv.chess.app.ui.components.MetricTile
import mdv.chess.app.ui.components.Panel
import mdv.chess.app.ui.components.PillSelector
import mdv.chess.app.ui.components.SectionHeader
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
    val scope = rememberCoroutineScope()

    val categoryLabels = listOf("Todo") + PuzzleCategory.entries.map { it.label }
    var categoryIndex by remember { mutableIntStateOf(0) }
    val filtered = remember(categoryIndex) {
        if (categoryIndex == 0) PuzzleLibrary
        else PuzzleLibrary.filter { it.category == PuzzleCategory.entries[categoryIndex - 1] }
    }
    var index by remember(categoryIndex) { mutableIntStateOf(0) }
    if (filtered.isEmpty()) {
        EmptyState("Sin puzzles", "Esta categoría todavía no tiene contenido.")
        return
    }
    val puzzle = filtered[index.coerceIn(filtered.indices)]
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
    var streak by remember { mutableIntStateOf(0) }
    val solvedTitles = remember { listOf<String>().toMutableStateList() }

    val legalMoves = remember(position) { MoveGeneratorKt.legalMoves(position) }
    // Piezas del bando que resuelve: punto indicador para saber qué se puede mover.
    val movable = remember(position, solved, validating) {
        if (solved || validating) emptySet()
        else legalMoves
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
    }

    fun register(success: Boolean) {
        if (success) {
            solved = true
            streak++
            stats.recordPuzzle(true, streak)
            haptics.success()
            message = if (puzzle.mateIn > 0) "¡Resuelto! Mate en ${puzzle.mateIn}" else "¡Jugada correcta!"
            messageIsError = false
            if (puzzle.title !in solvedTitles) solvedTitles.add(puzzle.title)
        } else {
            streak = 0
            stats.recordPuzzle(false, 0)
            haptics.error()
            message = "Esa no es la jugada… inténtalo de nuevo"
            messageIsError = true
        }
    }

    fun selectSquare(square: Int) {
        selected = square
        targets = legalMoves.filter { it.from == square }.map { it.to }.toSet()
    }

    fun applyMove(move: Move) {
        val previous = position
        val next = MoveGeneratorKt.makeMove(position, move)
        position = next
        lastMove = Pair(move.from, move.to)
        selected = null
        targets = emptySet()

        if (puzzle.mateIn > 0) {
            // El solver puede tardar: fuera del hilo principal y con la UI bloqueada.
            validating = true
            message = "Verificando mate forzado…"
            messageIsError = false
            scope.launch {
                try {
                    val success = withContext(Dispatchers.Default) {
                        MateSolver.hasForcedMate(next, attackerWhite, 2 * puzzle.mateIn - 2)
                    }
                    if (success) {
                        register(true)
                    } else {
                        position = previous
                        lastMove = null
                        register(false)
                    }
                } finally {
                    validating = false
                }
            }
        } else {
            val success = move.uci.substring(0, 4) == puzzle.solution.substring(0, 4)
            if (success) {
                register(true)
            } else {
                position = previous
                lastMove = null
                register(false)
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
        val candidates = legalMoves.filter { it.from == sel && it.to == square }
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
        val from = mdv.chess.core.MoveKt.squareIndex(puzzle.solution.substring(0, 2))
        val piece = position.pieceAt(from)
        if (piece == '.') return
        selected = from
        targets = legalMoves.filter { it.from == from }.map { it.to }.toSet()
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
                            val candidates = legalMoves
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
            .verticalScroll(rememberScrollState())
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionHeader(
            kicker = "Entrenamiento",
            title = "Entrenar",
            subtitle = "Puzzles offline · se valida mate forzado y jugadas legales",
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        PillSelector(
            options = categoryLabels,
            selectedIndex = categoryIndex,
            onSelect = { categoryIndex = it },
            compact = true,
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
                    Text(
                        "${puzzle.category.label} · ${if (position.isWhiteTurn()) "juegan blancas" else "juegan negras"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
                Text(
                    "${index + 1}/${filtered.size}",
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
                OutlinedButton(onClick = { flipped = (flipped == false) }) { Text("⇅") }
                Button(
                    onClick = {
                        index = (index + 1) % filtered.size
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(if (solved) "Siguiente" else "Saltar")
                }
            }
        }

        Panel(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            contentPadding = PaddingValues(14.dp),
        ) {
            Text("Colección", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
            filtered.forEachIndexed { i, item ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { index = i }
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "${i + 1}. ${item.title}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (i == index) cs.primary else cs.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    if (item.title in solvedTitles) {
                        Text(
                            "✓",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.primary,
                            modifier = Modifier.padding(end = 6.dp),
                        )
                    }
                    Text(
                        item.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
