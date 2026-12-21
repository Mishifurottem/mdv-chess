package mdv.chess.app.engine

import mdv.chess.core.Move
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position
import kotlin.math.abs

/**
 * Motor local propio: negamax alfa-beta con profundización iterativa,
 * tabla de transposición, quiescencia, ordenamiento MVV-LVA/killers/historial
 * y evaluación material + tablas de posición.
 *
 * La fuerza en Elo NO está calibrada; los perfiles solo limitan profundidad/tiempo.
 */
object MdvSearch {
    const val MATE = 30_000
    private const val INF = 1_000_000

    /** Ancho inicial de la ventana de aspiración (cp). */
    private const val ASPIRATION_DELTA = 50

    /** Tope de la extensión de jaque (evita jaques perpetuos). */
    private const val MAX_EXTENSION_PLY = 32

    /**
     * Parámetros de búsqueda ajustables. Los valores por defecto son los
     * adoptados tras medir; el banco de ajuste puede probar otras combinaciones
     * sin recompilar (`EngineTuningExperimentTest`).
     */
    data class SearchTuning(
        val aspirationDelta: Int = ASPIRATION_DELTA,
        val checkExtension: Boolean = true,
        val maxExtensionPly: Int = MAX_EXTENSION_PLY,
    )

    private fun value(piece: Char): Int = when (piece.lowercaseChar()) {
        'p' -> 100
        'n' -> 320
        'b' -> 330
        'r' -> 500
        'q' -> 900
        else -> 0
    }

    // Tablas de la perspectiva de blancas, escritas visualmente (fila superior = rango 8).
    private val PAWN_PST = intArrayOf(
        0, 0, 0, 0, 0, 0, 0, 0,
        50, 50, 50, 50, 50, 50, 50, 50,
        10, 10, 20, 30, 30, 20, 10, 10,
        5, 5, 10, 25, 25, 10, 5, 5,
        0, 0, 0, 20, 20, 0, 0, 0,
        5, -5, -10, 0, 0, -10, -5, 5,
        5, 10, 10, -20, -20, 10, 10, 5,
        0, 0, 0, 0, 0, 0, 0, 0,
    )
    private val KNIGHT_PST = intArrayOf(
        -50, -40, -30, -30, -30, -30, -40, -50,
        -40, -20, 0, 5, 5, 0, -20, -40,
        -30, 5, 10, 15, 15, 10, 5, -30,
        -30, 0, 15, 20, 20, 15, 0, -30,
        -30, 5, 15, 20, 20, 15, 5, -30,
        -30, 0, 10, 15, 15, 10, 0, -30,
        -40, -20, 0, 0, 0, 0, -20, -40,
        -50, -40, -30, -30, -30, -30, -40, -50,
    )
    private val BISHOP_PST = intArrayOf(
        -20, -10, -10, -10, -10, -10, -10, -20,
        -10, 5, 0, 0, 0, 0, 5, -10,
        -10, 10, 10, 10, 10, 10, 10, -10,
        -10, 0, 10, 10, 10, 10, 0, -10,
        -10, 5, 5, 10, 10, 5, 5, -10,
        -10, 0, 5, 10, 10, 5, 0, -10,
        -10, 0, 0, 0, 0, 0, 0, -10,
        -20, -10, -10, -10, -10, -10, -10, -20,
    )
    private val ROOK_PST = intArrayOf(
        0, 0, 0, 5, 5, 0, 0, 0,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        5, 10, 10, 10, 10, 10, 10, 5,
        0, 0, 0, 0, 0, 0, 0, 0,
    )
    private val QUEEN_PST = intArrayOf(
        -20, -10, -10, -5, -5, -10, -10, -20,
        -10, 0, 5, 0, 0, 0, 0, -10,
        -10, 5, 5, 5, 5, 5, 0, -10,
        0, 0, 5, 5, 5, 5, 0, -5,
        -5, 0, 5, 5, 5, 5, 0, -5,
        -10, 0, 5, 5, 5, 5, 0, -10,
        -10, 0, 0, 0, 0, 0, 0, -10,
        -20, -10, -10, -5, -5, -10, -10, -20,
    )
    private val KING_PST = intArrayOf(
        20, 30, 10, 0, 0, 10, 30, 20,
        20, 20, 0, 0, 0, 0, 20, 20,
        -10, -20, -20, -20, -20, -20, -20, -10,
        -20, -30, -30, -40, -40, -30, -30, -20,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
    )

    private fun pstFor(piece: Char): IntArray? = when (piece.lowercaseChar()) {
        'p' -> PAWN_PST
        'n' -> KNIGHT_PST
        'b' -> BISHOP_PST
        'r' -> ROOK_PST
        'q' -> QUEEN_PST
        'k' -> KING_PST
        else -> null
    }

    /** Evaluación estática desde el punto de vista del lado que mueve. */
    fun evaluate(position: Position): Int {
        var score = 0
        var whiteBishops = 0
        var blackBishops = 0
        val board = position.board
        for (sq in 0..63) {
            val piece = board[sq]
            if (piece == '.') continue
            val white = piece.isUpperCase()
            val table = pstFor(piece)
            val rel = if (white) sq xor 56 else sq
            val positional = table?.get(rel) ?: 0
            val signed = value(piece) + positional
            score += if (white) signed else -signed
            if (piece == 'B') whiteBishops++ else if (piece == 'b') blackBishops++
        }
        if (whiteBishops >= 2) score += 25
        if (blackBishops >= 2) score -= 25
        return if (position.isWhiteTurn()) score else -score
    }

    /** Ejecuta una búsqueda desde FEN + jugadas UCI. Bloqueante: llamar fuera del hilo principal. */
    fun search(
        fen: String,
        moves: List<String>,
        limits: SearchLimits,
        onInfo: (SearchInfo) -> Unit,
        isCancelled: () -> Boolean,
        tuning: SearchTuning = SearchTuning(),
    ): SearchInfo {
        var position = Position.INSTANCE.parse(fen)
        for (uci in moves) {
            val move = MoveGeneratorKt.legalMoves(position).firstOrNull { it.uci == uci } ?: break
            position = MoveGeneratorKt.makeMove(position, move)
        }
        return Searcher(position, limits, onInfo, isCancelled, tuning).run()
    }

    private data class TTEntry(val score: Int, val depth: Int, val flag: Int, val move: Move?)

    private class Searcher(
        private val root: Position,
        private val limits: SearchLimits,
        private val onInfo: (SearchInfo) -> Unit,
        private val isCancelled: () -> Boolean,
        private val tuning: SearchTuning,
    ) {
        private val started = System.currentTimeMillis()
        private var nodes = 0L
        private var seldepth = 0
        private var aborted = false
        private val tt = HashMap<Long, TTEntry>()
        private val killers = Array(128) { arrayOfNulls<Move>(2) }
        private val history = IntArray(64 * 64)
        private val pvTable = Array(64) { arrayOfNulls<Move>(64) }
        private var bestMove: Move? = null
        private var bestScore = 0
        private var bestPv: List<String> = emptyList()

        private fun elapsed(): Long = System.currentTimeMillis() - started

        private fun shouldAbort(): Boolean {
            if (isCancelled()) return true
            val limit = limits.timeMs ?: return false
            return elapsed() >= limit
        }

        private fun key(position: Position): Long =
            position.hashCode().toLong() * 31L + if (position.isWhiteTurn()) 1L else 0L

        fun run(): SearchInfo {
            val legal = MoveGeneratorKt.legalMoves(root)
            if (legal.isEmpty()) {
                val info = SearchInfo(finished = true)
                onInfo(info)
                return info
            }
            bestMove = legal.first()
            val maxDepth = limits.depth ?: 64
            var last: SearchInfo? = null
            for (depth in 1..maxDepth) {
                seldepth = 0
                val prevMove = bestMove
                val prevScore = bestScore
                val prevPv = bestPv
                // Ventana de aspiración alrededor de la iteración anterior.
                val aspire = depth >= 3 && limits.multiPv <= 1
                val delta = tuning.aspirationDelta
                var info = searchRoot(
                    depth,
                    if (aspire) prevScore - delta else -INF,
                    if (aspire) prevScore + delta else INF,
                )
                if (!aborted && aspire && (bestScore <= prevScore - delta || bestScore >= prevScore + delta)) {
                    info = searchRoot(depth, -INF, INF)
                    if (aborted) {
                        bestMove = prevMove
                        bestScore = prevScore
                        bestPv = prevPv
                    }
                }
                if (aborted) break
                last = info
                onInfo(info)
                if (abs(bestScore) > MATE - 1000) break
                if (limits.timeMs != null && elapsed() >= limits.timeMs) break
            }
            val base = last ?: SearchInfo(
                depth = 0,
                nodes = nodes,
                timeMs = elapsed(),
                lines = listOf(EngineLine(pv = listOfNotNull(bestMove?.uci))),
            )
            val finalInfo = base.copy(
                nodes = nodes,
                nps = if (elapsed() > 0) nodes * 1000 / elapsed() else 0,
                timeMs = elapsed(),
                bestMove = bestMove?.uci,
                finished = true,
            )
            onInfo(finalInfo)
            return finalInfo
        }

        private fun searchRoot(depth: Int, alpha0: Int = -INF, beta0: Int = INF): SearchInfo {
            val previousBestMove = bestMove
            val previousBestScore = bestScore
            val previousBestPv = bestPv
            val moves = orderMoves(root, MoveGeneratorKt.legalMoves(root), 0, null)
            var alpha = alpha0
            val beta = beta0
            val scored = ArrayList<Triple<Move, Int, List<String>>>()
            for (move in moves) {
                if (shouldAbort()) {
                    aborted = true
                    break
                }
                val next = MoveGeneratorKt.makeMove(root, move)
                // En MultiPV no se eleva alpha, así que el hijo recibe ventana completa.
                val score = -negamax(next, depth - 1, -beta, -alpha, 1)
                if (aborted) break
                val pv = listOf(move.uci) + extractPv(1, depth - 1)
                scored += Triple(move, score, pv)
                if (score > alpha) {
                    if (limits.multiPv <= 1) alpha = score
                    bestMove = move
                    bestScore = score
                    bestPv = pv
                }
            }
            if (aborted) {
                bestMove = previousBestMove
                bestScore = previousBestScore
                bestPv = previousBestPv
            }
            if (scored.isNotEmpty() && !aborted) {
                val sorted = scored.sortedByDescending { it.second }
                val count = limits.multiPv.coerceIn(1, 5)
                val lines = sorted.take(count).mapIndexed { i, (_, score, pv) ->
                    scoreToLine(score, depth, pv, i + 1)
                }
                bestMove = sorted.first().first
                bestScore = sorted.first().second
                bestPv = sorted.first().third
                return SearchInfo(
                    depth = depth,
                    seldepth = seldepth,
                    nodes = nodes,
                    nps = if (elapsed() > 0) nodes * 1000 / elapsed() else 0,
                    timeMs = elapsed(),
                    lines = lines,
                    bestMove = bestMove?.uci,
                )
            }
            return SearchInfo(
                depth = depth,
                seldepth = seldepth,
                nodes = nodes,
                timeMs = elapsed(),
                lines = listOf(scoreToLine(bestScore, depth, bestPv, 1)),
                bestMove = bestMove?.uci,
            )
        }

        private fun scoreToLine(score: Int, depth: Int, pv: List<String>, multipv: Int): EngineLine =
            when {
                score > MATE - 1000 -> EngineLine(
                    multipv = multipv,
                    mateIn = (MATE - score + 1) / 2,
                    depth = depth,
                    pv = pv,
                )
                score < -MATE + 1000 -> EngineLine(
                    multipv = multipv,
                    mateIn = -((MATE + score + 1) / 2),
                    depth = depth,
                    pv = pv,
                )
                else -> EngineLine(multipv = multipv, scoreCp = score, depth = depth, pv = pv)
            }

        private fun negamax(position: Position, depth: Int, alpha0: Int, beta: Int, ply: Int): Int {
            nodes++
            if (ply > seldepth) seldepth = ply
            if (nodes and 511L == 0L && shouldAbort()) {
                aborted = true
                return 0
            }
            if (depth <= 0) return quiesce(position, alpha0, beta, ply)

            val alphaOrig = alpha0
            var alpha = alpha0
            val positionKey = key(position)
            val entry = tt[positionKey]
            if (entry != null && entry.depth >= depth) {
                when (entry.flag) {
                    0 -> return entry.score
                    1 -> if (entry.score >= beta) return entry.score
                    2 -> if (entry.score <= alpha) return entry.score
                }
            }

            val moves = MoveGeneratorKt.legalMoves(position)
            if (moves.isEmpty()) {
                return if (MoveGeneratorKt.isInCheck(position)) -MATE + ply else 0
            }
            // Extensión de jaque: el horizonte no corta una línea en jaque.
            val extension = if (tuning.checkExtension &&
                MoveGeneratorKt.isInCheck(position) &&
                ply < tuning.maxExtensionPly
            ) 1 else 0
            var best = -INF
            var localBestMove: Move? = null
            for (move in orderMoves(position, moves, ply, entry?.move)) {
                val score = -negamax(MoveGeneratorKt.makeMove(position, move), depth - 1 + extension, -beta, -alpha, ply + 1)
                if (aborted) return 0
                if (score > best) {
                    best = score
                    localBestMove = move
                    if (score > alpha) alpha = score
                }
                if (alpha >= beta) {
                    if (position.pieceAt(move.to) == '.' && move.promotion == null) {
                        val k = killers[ply]
                        if (k[0] != move) {
                            k[1] = k[0]
                            k[0] = move
                        }
                        history[move.from * 64 + move.to] += depth * depth
                    }
                    break
                }
            }
            val flag = when {
                best <= alphaOrig -> 2
                best >= beta -> 1
                else -> 0
            }
            tt[positionKey] = TTEntry(best, depth, flag, localBestMove)

            pvTable[ply][ply] = localBestMove
            for (i in ply + 1 until 64) {
                val m = pvTable[ply + 1][i] ?: break
                pvTable[ply][i] = m
            }
            return best
        }

        private fun quiesce(position: Position, alpha0: Int, beta: Int, ply: Int): Int {
            nodes++
            if (ply > seldepth) seldepth = ply
            if (nodes and 511L == 0L && shouldAbort()) {
                aborted = true
                return 0
            }
            if (ply >= 40) return evaluate(position)
            val inCheck = MoveGeneratorKt.isInCheck(position)
            var alpha = alpha0
            if (!inCheck) {
                val stand = evaluate(position)
                if (stand >= beta) return stand
                if (stand > alpha) alpha = stand
                val captures = MoveGeneratorKt.legalMoves(position)
                    .filter { position.pieceAt(it.to) != '.' || it.promotion != null }
                    .sortedByDescending { captureScore(position, it) }
                for (move in captures) {
                    val score = -quiesce(MoveGeneratorKt.makeMove(position, move), -beta, -alpha, ply + 1)
                    if (aborted) return 0
                    if (score >= beta) return score
                    if (score > alpha) alpha = score
                }
                return alpha
            }
            val moves = MoveGeneratorKt.legalMoves(position)
            if (moves.isEmpty()) return -MATE + ply
            for (move in moves) {
                val score = -quiesce(MoveGeneratorKt.makeMove(position, move), -beta, -alpha, ply + 1)
                if (aborted) return 0
                if (score >= beta) return score
                if (score > alpha) alpha = score
            }
            return alpha
        }

        private fun captureScore(position: Position, move: Move): Int {
            val victim = if (move.enPassant) 100 else value(position.pieceAt(move.to))
            val attacker = value(position.pieceAt(move.from))
            val promotion = move.promotion?.let { value(it) } ?: 0
            return victim * 10 - attacker + promotion
        }

        private fun orderMoves(position: Position, moves: List<Move>, ply: Int, ttMove: Move?): List<Move> =
            moves.sortedByDescending { move ->
                when {
                    ttMove != null && move == ttMove -> 1_000_000
                    position.pieceAt(move.to) != '.' || move.enPassant -> 100_000 + captureScore(position, move)
                    move.promotion != null -> 90_000 + (move.promotion?.let { value(it) } ?: 0)
                    killers[ply][0] == move -> 80_000
                    killers[ply][1] == move -> 79_000
                    else -> history[move.from * 64 + move.to]
                }
            }

        private fun extractPv(startPly: Int, maxLen: Int): List<String> {
            val pv = ArrayList<String>()
            var ply = startPly
            val limit = (startPly + maxLen).coerceAtMost(63)
            while (ply <= limit) {
                val move = pvTable[ply][ply] ?: break
                pv += move.uci
                ply++
            }
            return pv
        }
    }
}
