package mdv.chess.app.experiments

import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import mdv.chess.app.engine.MdvSearch
import mdv.chess.app.engine.SearchLimits
import mdv.chess.app.engine.UciEngineClient
import mdv.chess.app.engine.audit.HardPosition
import mdv.chess.app.engine.audit.HardPositionCorpus
import mdv.chess.app.engine.audit.SelfEnrichment
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Auto-enriquecimiento + reaprendizaje:
 * 1. El corpus de posiciones difíciles parte de las documentadas y crece con
 *    las que fallan Stockfish al máximo (solo si está disponible).
 * 2. MDV se mide sobre el corpus con varias configuraciones y la
 *    retroalimentación `¿funcionó?` elige la mejor.
 */
class SelfEnrichmentExperimentTest {

    private val stockfish: String? = System.getenv("STOCKFISH_PATH")
        ?.takeIf { File(it).canExecute() }
        ?: File(
            System.getProperty("user.home"),
            ".local/opt/stockfish/stockfish/stockfish-linux-x86-64-universal",
        ).takeIf { it.canExecute() }?.absolutePath

    private val root: File by lazy {
        var dir = File(System.getProperty("user.dir")!!)
        while (dir.parentFile != null && !File(dir, "settings.gradle.kts").isFile) dir = dir.parentFile
        dir
    }

    private fun baseCorpus(): List<HardPosition> =
        javaClass.classLoader!!.getResourceAsStream("hard_positions.tsv")!!
            .bufferedReader()
            .use { HardPositionCorpus.parse(it.readText()) }

    @Test
    fun `el corpus se auto-enriquece y mdv reaprende la mejor configuracion`() = runBlocking {
        val base = baseCorpus()
        assertTrue("El corpus base no puede estar vacío", base.isNotEmpty())

        val binary = stockfish
        val enriched = if (binary != null) {
            HardPositionCorpus.merge(base, discover(binary))
        } else {
            base
        }
        println("Corpus: ${base.size} base -> ${enriched.size} enriquecido")

        val configs = listOf(
            "por defecto" to MdvSearch.SearchTuning(),
            "aspiración 25" to MdvSearch.SearchTuning(aspirationDelta = 25),
            "sin extensión" to MdvSearch.SearchTuning(checkExtension = false),
        )
        val outcomes = SelfEnrichment.evaluate(enriched, configs, depth = 5)

        println("configuración      resueltas  ¿funcionó?     nodos")
        outcomes.forEach {
            println("%-18s %4d/%-4d %-10s %8d".format(it.config, it.solved, it.total, it.worked, it.nodes))
        }
        val best = SelfEnrichment.recommend(outcomes)!!
        println("Recomendación: ${best.config} (${best.successPercent} %)")

        outcomes.forEach { assertEquals(enriched.size, it.total) }
        assertTrue("MDV debe resolver alguna posición difícil", outcomes.any { it.solved > 0 })
    }

    @Test
    fun `el corpus se parsea, serializa y no duplica`() {
        val corpus = baseCorpus()
        assertEquals(2, corpus.size)
        assertEquals(corpus, HardPositionCorpus.parse(HardPositionCorpus.serialize(corpus)))

        val merged = HardPositionCorpus.merge(
            corpus,
            listOf(
                corpus.first(), // duplicado exacto
                HardPosition("8/8/8/8/8/8/8/K6k w - - 0 1", "a1a2", "test"),
            ),
        )
        assertEquals(3, merged.size)
    }

    @Test
    fun `el corpus se acota al maximo`() {
        val many = (1..600).map { HardPosition("fen$it", "e2e4", "test") }
        assertEquals(HardPositionCorpus.MAX_POSITIONS, HardPositionCorpus.merge(emptyList(), many).size)
    }

    /** Descubre posiciones donde Stockfish al máximo falla a poca profundidad. */
    private suspend fun discover(binary: String): List<HardPosition> {
        val client = UciEngineClient(listOf(binary))
        try {
            client.start()
            client.handshake()
            client.isReady()
            client.setOption("Threads", "1")
            client.setOption("Hash", "32")
            client.setOption("Skill Level", "20")
            client.newGame()
            val found = mutableListOf<HardPosition>()
            positions(12).forEach { fen ->
                client.setPosition(fen)
                val shallow = client.go(SearchLimits(depth = 5)).toList()
                    .lastOrNull { it.bestMove != null }?.bestMove ?: return@forEach
                client.setPosition(fen)
                val deep = client.go(SearchLimits(timeMs = 800)).toList()
                    .lastOrNull { it.bestMove != null }?.bestMove ?: return@forEach
                if (shallow.take(4) != deep.take(4)) {
                    found += HardPosition(fen, deep.take(4), "stockfish-max-skill20")
                }
            }
            return found
        } finally {
            client.quit()
            client.close()
        }
    }

    private fun positions(n: Int): List<String> {
        val csv = File(root, "app/src/main/assets/puzzles/lichess_puzzles.csv")
        return csv.readLines()
            .asSequence()
            .filter { it.isNotBlank() && !it.startsWith("#") }
            .mapNotNull { line ->
                val parts = line.split('|')
                if (parts.size < 7) return@mapNotNull null
                val start = runCatching { Position.INSTANCE.parse(parts[1]) }.getOrNull()
                    ?: return@mapNotNull null
                val setup = MoveGeneratorKt.legalMoves(start)
                    .firstOrNull { it.uci.substring(0, 4) == parts[3] } ?: return@mapNotNull null
                MoveGeneratorKt.makeMove(start, setup).fen()
            }
            .take(n)
            .toList()
    }
}
