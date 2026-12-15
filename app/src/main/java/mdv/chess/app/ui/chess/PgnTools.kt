package mdv.chess.app.ui.chess

import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.PgnGame
import mdv.chess.core.PgnKt
import mdv.chess.core.Position
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Partida PGN ya convertida a posiciones navegables. */
data class ParsedGame(
    val startFen: String,
    val positions: List<Position>,
    val sans: List<String>,
    val result: String,
    val tags: Map<String, String>,
)

/**
 * PGN → posiciones (solo línea principal).
 * Parser propio: tolera comentarios {}, variantes (), NAGs $n, anotaciones !? y
 * resultados; usa el núcleo para SAN y para FEN inicial.
 */
fun parsePgnGame(text: String): ParsedGame? {
    val tags = LinkedHashMap<String, String>()
    val movetext = StringBuilder()
    for (raw in text.lines()) {
        val line = raw.trim()
        val match = Regex("^\\[(\\w+)\\s+\"(.*)\"\\]$").find(line)
        if (match != null) {
            tags[match.groupValues[1]] = match.groupValues[2]
            continue
        }
        if (line.isNotEmpty() && !line.startsWith(";")) movetext.append(line).append(' ')
    }
    val fen = tags["FEN"]
    val start = if (fen != null) {
        runCatching { Position.INSTANCE.parse(fen) }.getOrNull() ?: return null
    } else {
        Position.INSTANCE.start()
    }
    var body = movetext.toString()
    body = Regex("\\{[^}]*\\}").replace(body, " ")
    body = Regex("\\$\\d+").replace(body, " ")
    // Elimina variantes anidadas.
    val flat = StringBuilder()
    var depth = 0
    for (c in body) {
        when (c) {
            '(' -> depth++
            ')' -> if (depth > 0) depth--
            else -> if (depth == 0) flat.append(c)
        }
    }
    val tokens = flat.toString().split(Regex("\\s+")).filter { it.isNotBlank() }
    val positions = mutableListOf(start)
    val sans = mutableListOf<String>()
    var position = start
    var result: String? = null
    for (token in tokens) {
        val clean = token.trimEnd('.')
        if (clean.isEmpty()) continue
        if (clean == "1-0" || clean == "0-1" || clean == "1/2-1/2" || clean == "*") {
            result = clean
            break
        }
        if (clean.first().isDigit()) continue
        val san = clean.trimEnd('!', '?')
        if (san.isEmpty()) continue
        val move = runCatching { PgnKt.parseSan(position, san) }.getOrNull() ?: break
        position = MoveGeneratorKt.makeMove(position, move)
        positions += position
        sans += san
    }
    if (sans.isEmpty()) return null
    return ParsedGame(
        startFen = start.fen(),
        positions = positions,
        sans = sans,
        result = tags["Result"] ?: result ?: "*",
        tags = tags,
    )
}

/** Posiciones tras una lista de jugadas UCI. */
fun positionsAfter(startFen: String, uciMoves: List<String>): List<Position>? {
    val start = runCatching { Position.INSTANCE.parse(startFen) }.getOrNull() ?: return null
    val positions = mutableListOf(start)
    var position = start
    for (uci in uciMoves) {
        val move = MoveGeneratorKt.legalMoves(position).firstOrNull { it.uci == uci } ?: break
        position = MoveGeneratorKt.makeMove(position, move)
        positions += position
    }
    return positions
}

fun uciToSan(position: Position, uci: String): String? {
    val move = MoveGeneratorKt.legalMoves(position).firstOrNull { it.uci == uci } ?: return null
    return runCatching { PgnKt.san(position, move) }.getOrNull()
}

/** Variante UCI → texto SAN legible ("1. e4 e5 2. Nf3"). */
fun pvToSanText(position: Position, pv: List<String>, maxMoves: Int = 8): String {
    var pos = position
    val parts = mutableListOf<String>()
    var number = pos.fullmoveNumber
    var white = pos.isWhiteTurn()
    for (uci in pv.take(maxMoves)) {
        val san = uciToSan(pos, uci) ?: break
        if (white) parts += "$number. $san" else parts += if (parts.isEmpty()) "$number... $san" else san
        if (!white) number++
        white = !white
        pos = MoveGeneratorKt.makeMove(pos, MoveGeneratorKt.legalMoves(pos).first { it.uci == uci })
    }
    return parts.joinToString(" ")
}

/** Construye un PGN estándar desde jugadas SAN. */
fun buildPgn(
    startFen: String,
    sans: List<String>,
    result: String = "*",
    tags: Map<String, String> = emptyMap(),
): String {
    val start = runCatching { Position.INSTANCE.parse(startFen) }.getOrDefault(Position.INSTANCE.start())
    val date = SimpleDateFormat("yyyy.MM.dd", Locale.US).format(Date())
    val headers = linkedMapOf(
        "Event" to "MDV Chess",
        "Site" to "MDV Chess local",
        "Date" to date,
        "Round" to "-",
        "White" to "Blancas",
        "Black" to "Negras",
        "Result" to result,
    )
    tags.forEach { (k, v) -> headers[k] = v }
    val sb = StringBuilder()
    if (startFen != Position.START_FEN) {
        headers["SetUp"] = "1"
        headers["FEN"] = startFen
    }
    for ((k, v) in headers) sb.append('[').append(k).append(" \"").append(v).append("\"]\n")
    sb.append('\n')
    var whiteTurn = start.isWhiteTurn()
    var number = start.fullmoveNumber
    sans.forEachIndexed { i, san ->
        if (whiteTurn) {
            sb.append(number).append(". ")
        } else if (i == 0) {
            sb.append(number).append("... ")
        }
        sb.append(san).append(' ')
        if (!whiteTurn) number++
        whiteTurn = !whiteTurn
    }
    sb.append(result).append('\n')
    return sb.toString()
}

/** SAN de una lista de jugadas UCI desde una FEN. */
fun sansForMoves(startFen: String, ucis: List<String>): List<String> {
    val positions = positionsAfter(startFen, ucis) ?: return emptyList()
    return ucis.mapIndexedNotNull { i, uci ->
        positions.getOrNull(i)?.let { uciToSan(it, uci) }
    }
}
