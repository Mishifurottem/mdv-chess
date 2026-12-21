package mdv.chess.app.experiments

import mdv.chess.app.data.PuzzleLibrary
import mdv.chess.app.engine.MdvSearch
import mdv.chess.app.engine.SearchLimits
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position
import org.junit.Test
import java.io.File

/**
 * Banco de ajuste de parámetros: "alimenta" al motor con el corpus táctico
 * medido y compara combinaciones de `SearchTuning` a profundidad fija.
 *
 * No asserta cifras: imprime la tabla para decidir con evidencia. Un cambio
 * de parámetros solo se adopta si mejora de forma reproducible.
 */
class EngineTuningExperimentTest {

    private val depth = 5
    private val maxPositions = 30

    private val root: File by lazy {
        var dir = File(System.getProperty("user.dir")!!)
        while (dir.parentFile != null && !File(dir, "settings.gradle.kts").isFile) dir = dir.parentFile
        dir
    }

    private data class Case(val fen: String, val solution: String)

    private data class TuningConfig(val name: String, val tuning: MdvSearch.SearchTuning)

    private val configs = listOf(
        TuningConfig("por defecto", MdvSearch.SearchTuning()),
        TuningConfig("aspiración 25", MdvSearch.SearchTuning(aspirationDelta = 25)),
        TuningConfig("aspiración 100", MdvSearch.SearchTuning(aspirationDelta = 100)),
        TuningConfig("sin extensión de jaque", MdvSearch.SearchTuning(checkExtension = false)),
        TuningConfig("extensión tope 16", MdvSearch.SearchTuning(maxExtensionPly = 16)),
    )

    @Test
    fun `barrido de parametros a tiempo fijo`() {
        val corpus = corpus()
        val timeMs = 150L
        println("Banco de ajuste (tiempo): ${corpus.size} posiciones · ${timeMs} ms")
        listOf(configs[0], configs[3], configs[1], configs[2]).forEach { config ->
            var solved = 0
            corpus.forEach { case ->
                val result = MdvSearch.search(
                    case.fen, emptyList(), SearchLimits(timeMs = timeMs), {}, { false },
                    tuning = config.tuning,
                )
                if (result.bestMove?.take(4) == case.solution.take(4)) solved++
            }
            println("%-24s %4d/%d".format(config.name, solved, corpus.size))
        }
    }

    @Test
    fun `barrido de parametros sobre tacticas`() {
        val corpus = corpus()
        println("Banco de ajuste: ${corpus.size} posiciones · profundidad $depth")
        println("configuración            resueltas   nodos   ¿funcionó?")
        val feedback = configs.map { config ->
            var solved = 0
            var nodes = 0L
            corpus.forEach { case ->
                val result = MdvSearch.search(
                    case.fen,
                    emptyList(),
                    SearchLimits(depth = depth),
                    {},
                    { false },
                    tuning = config.tuning,
                )
                nodes += result.nodes
                if (result.bestMove?.take(4) == case.solution.take(4)) solved++
            }
            val worked = solved == corpus.size
            println("%-24s %4d/%d %10d   %s".format(config.name, solved, corpus.size, nodes, worked))
            Triple(config.name, solved, nodes)
        }
        // Realimentación: máximo de soluciones y, a igualdad, menos nodos.
        val best = feedback.maxWith(compareBy({ it.second }, { -it.third }))
        println("Recomendación: ${best.first} (${best.second}/${corpus.size}, ${best.third} nodos)")
    }

    private fun corpus(): List<Case> {
        val csv = File(root, "app/src/main/assets/puzzles/lichess_puzzles.csv")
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
        return (lichess + curated).filter { isLegalPosition(it.fen) }
    }

    /** El lado que NO mueve no puede estar en jaque. */
    private fun isLegalPosition(fen: String): Boolean {
        val parts = fen.trim().split(Regex("\\s+")).toMutableList()
        if (parts.size < 2) return false
        parts[1] = if (parts[1] == "w") "b" else "w"
        val flipped = runCatching { Position.INSTANCE.parse(parts.joinToString(" ")) }.getOrNull()
            ?: return false
        return !MoveGeneratorKt.isInCheck(flipped)
    }
}
