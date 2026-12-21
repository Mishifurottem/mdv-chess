package mdv.chess.app.experiments

import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import mdv.chess.app.engine.MdvSearch
import mdv.chess.app.engine.SearchLimits
import mdv.chess.app.engine.UciEngineClient
import mdv.chess.app.engine.audit.SearchAuditSession
import mdv.chess.app.data.PuzzleLibrary
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Test
import java.io.File

/**
 * "Zoológico de errores" de Stockfish y su valor como banco de pruebas para MDV.
 *
 * Para cada posición táctica:
 * 1. Stockfish a profundidades 1..8 → `SearchAuditSession` marca saltos anómalos
 *    (efecto horizonte). Esas posiciones forman el zoo.
 * 2. Stockfish profundo (14) es la verdad: jugada y evaluación.
 * 3. MDV con presupuesto fijo se compara con la verdad, dentro y fuera del zoo.
 *
 * Stockfish es una herramienta local de desarrollo: no entra al repo ni al APK.
 */
class EngineZooExperimentTest {

    private val stockfish: String? = System.getenv("STOCKFISH_PATH")
        ?.takeIf { File(it).canExecute() }
        ?: File(
            System.getProperty("user.home"),
            ".local/opt/stockfish/stockfish/stockfish-linux-x86-64-universal",
        ).takeIf { it.canExecute() }?.absolutePath

    private val maxPositions = 60
    private val mdvBudgetMs = 400L
    private val shallowDepths = 1..8
    private val deepTimeMs = 2000L

    private val root: File by lazy {
        var dir = File(System.getProperty("user.dir")!!)
        while (dir.parentFile != null && !File(dir, "settings.gradle.kts").isFile) dir = dir.parentFile
        dir
    }

    @Test
    fun `el zoo de errores de Stockfish revela los puntos ciegos de MDV`() = runBlocking {
        val binary = stockfish
        Assume.assumeTrue("Stockfish no disponible en esta máquina", binary != null)

        val corpus = corpus()
        assertTrue("Debe haber posiciones en el corpus", corpus.size >= 10)

        val client = UciEngineClient(listOf(binary!!))
        try {
            client.start()
            assertTrue(client.handshake())
            assertTrue(client.isReady())
            // Stockfish al máximo práctico: fuerza completa e hilos de la máquina.
            client.setOption("Threads", Runtime.getRuntime().availableProcessors().coerceIn(1, 4).toString())
            client.setOption("Hash", "128")
            client.setOption("Skill Level", "20")
            client.newGame()

            var solved = 0
            var matches = 0
            var zooMatches = 0
            var zooCount = 0
            var outsideMatches = 0
            var outsideCount = 0
            var anomaliesTotal = 0
            var errorSum = 0L
            var zooErrorSum = 0L
            var outsideErrorSum = 0L

            corpus.forEachIndexed { index, case ->
                val fen = case.fen
                println("INICIO p${index + 1} fen=$fen")
                // 1) Zoo: anomalías de Stockfish entre profundidades.
                val audit = SearchAuditSession()
                for (depth in shallowDepths) {
                    client.setPosition(fen)
                    val info = client.go(SearchLimits(depth = depth)).toList()
                        .lastOrNull { it.primary != null } ?: continue
                    audit.onInfo(info)
                }
                val anomalies = audit.anomalies()
                anomaliesTotal += anomalies.size
                val inZoo = anomalies.isNotEmpty()
                val shallowMove = audit.iterations().lastOrNull()?.bestMove?.take(4)

                // 2) Verdad: Stockfish profundo.
                client.setPosition(fen)
                val deepInfos = client.go(SearchLimits(timeMs = deepTimeMs)).toList()
                val truthMove = deepInfos.lastOrNull { it.bestMove != null }?.bestMove?.take(4)
                    ?: error("Stockfish profundo no respondió en la posición $index")
                val truthScore = normalize(deepInfos.lastOrNull { it.primary != null }?.primary)

                // 3) MDV con presupuesto fijo.
                val mdvFen = Position.INSTANCE.parse(fen)
                val mdv = MdvSearch.search(fen, emptyList(), SearchLimits(timeMs = mdvBudgetMs), {}, { false })
                val mdvMove = mdv.bestMove?.take(4)
                val mdvScore = normalize(mdv.lines.firstOrNull())

                if (shallowMove != null && shallowMove != truthMove) {
                    println("ZOO_FEN\t$fen\t$truthMove\t$shallowMove")
                }
                val hit = mdvMove == truthMove
                val solve = mdvMove == case.solution.take(4)
                if (solve) solved++
                if (!solve && anomalies.isEmpty()) {
                    val long = MdvSearch.search(fen, emptyList(), SearchLimits(timeMs = 1500), {}, { false })
                    println(
                        "    reintento p$index sol=${case.solution.take(4)} 400ms=$mdvMove 1500ms=${long.bestMove?.take(4)}",
                    )
                }
                val error = kotlin.math.abs(mdvScore - truthScore)
                if (hit) matches++
                if (inZoo) {
                    zooCount++
                    if (hit) zooMatches++
                    zooErrorSum += error
                } else {
                    outsideCount++
                    if (hit) outsideMatches++
                    outsideErrorSum += error
                }
                errorSum += error

                println(
                    "p${(index + 1).toString().padStart(2)} ${if (inZoo) "ZOO" else "   "} " +
                        "anom=${anomalies.size} sf=${truthMove}/${truthScore} mdv=${mdvMove}/${mdvScore} " +
                        "${if (hit) "OK " else "DIFF"} ${if (solve) "SOL" else "---"} err=$error turno=${if (mdvFen.isWhiteTurn()) "w" else "b"}",
                )
            }

            fun pct(a: Int, b: Int) = if (b == 0) 0 else a * 100 / b
            println()
            println("=== Resumen (${corpus.size} posiciones, MDV ${mdvBudgetMs} ms) ===")
            println("Anomalías de Stockfish: $anomaliesTotal · posiciones en el zoo: $zooCount")
            println("Solución conocida encontrada por MDV: $solved/${corpus.size} (${pct(solved, corpus.size)} %)")
            println("Acierto MDV vs Stockfish profundo: $matches/${corpus.size} (${pct(matches, corpus.size)} %)")
            println("  en el zoo: $zooMatches/$zooCount (${pct(zooMatches, zooCount)} %)")
            println("  fuera:     $outsideMatches/$outsideCount (${pct(outsideMatches, outsideCount)} %)")
            println("Error de evaluación MDV: media ${errorSum / corpus.size} cp")
            println("  en el zoo: ${if (zooCount == 0) 0 else zooErrorSum / zooCount} cp")
            println("  fuera:     ${if (outsideCount == 0) 0 else outsideErrorSum / outsideCount} cp")

            // El arnés debe producir datos, no solo ejecutarse.
            assertTrue("El zoo debe tener posiciones", zooCount > 0)
            assertTrue("MDV debe resolver algunas soluciones", solved > 0)
        } finally {
            client.quit()
            client.close()
        }
    }

    private data class Case(val fen: String, val solution: String)

    /** Posiciones tácticas reales: puzzles Lichess CC0 + puzzles curados con solución. */
    private fun corpus(): List<Case> {
        val csv = File(root, "app/src/main/assets/puzzles/lichess_puzzles.csv")
        Assume.assumeTrue("Falta el corpus de puzzles", csv.isFile)
        val lichess = csv.readLines()
            .asSequence()
            .filter { it.isNotBlank() && !it.startsWith("#") }
            .mapNotNull { line ->
                val parts = line.split('|')
                if (parts.size < 7) return@mapNotNull null
                val start = runCatching { Position.INSTANCE.parse(parts[1]) }.getOrNull() ?: return@mapNotNull null
                val setup = MoveGeneratorKt.legalMoves(start)
                    .firstOrNull { it.uci.substring(0, 4) == parts[3] } ?: return@mapNotNull null
                val solution = parts[4].trim().split(' ').firstOrNull() ?: return@mapNotNull null
                val rating = parts[6].toIntOrNull() ?: 0
                Triple(MoveGeneratorKt.makeMove(start, setup).fen(), solution, rating)
            }
            .sortedByDescending { it.third }
            .take(maxPositions)
            .map { Case(it.first, it.second) }
            .toList()
        val curated = PuzzleLibrary.map { Case(it.fen, it.solution) }
        val all = lichess + curated
        val legal = all.filter { isLegalPosition(it.fen) }
        println("Corpus: ${all.size} posiciones, ${all.size - legal.size} descartadas por ilegales")
        all.filterNot { isLegalPosition(it.fen) }.forEach { println("  ILEGAL: ${it.fen}") }
        return legal
    }

    /** El lado que NO mueve no puede estar en jaque (posición ilegal). */
    private fun isLegalPosition(fen: String): Boolean {
        val parts = fen.trim().split(Regex("\\s+")).toMutableList()
        if (parts.size < 2) return false
        parts[1] = if (parts[1] == "w") "b" else "w"
        val flipped = runCatching { Position.INSTANCE.parse(parts.joinToString(" ")) }.getOrNull()
            ?: return false
        return !MoveGeneratorKt.isInCheck(flipped)
    }

    /** Cp desde la perspectiva del lado que mueve; el mate se convierte a banda. */
    private fun normalize(line: mdv.chess.app.engine.EngineLine?): Int {
        if (line == null) return 0
        return when {
            line.mateIn != null -> if (line.mateIn >= 0) 10_000 - line.mateIn * 10 else -10_000 - line.mateIn * 10
            line.scoreCp != null -> line.scoreCp
            else -> 0
        }
    }
}
