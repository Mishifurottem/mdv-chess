package mdv.chess.app.experiments

import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import mdv.chess.app.data.characters.CatPatternAdapter
import mdv.chess.app.data.characters.CatRoster
import mdv.chess.app.data.learning.ConfidenceLevel
import mdv.chess.app.data.learning.PlayerPatternAnalyzer
import mdv.chess.app.engine.SearchLimits
import mdv.chess.app.engine.UciEngineClient
import mdv.chess.app.engine.audit.PhaseDetector
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Test
import java.io.File
import kotlin.random.Random

/**
 * Experimento de "máximo aprendizaje" de los gatos con un motor fuerte local.
 *
 * Stockfish solo se usa como oráculo de desarrollo: no se empaqueta en el APK
 * ni forma parte del repo. Si no está disponible, el test se salta (CI).
 *
 * Flujo real: se juegan partidas con una apertura repetida; el lado débil es
 * aleatorio y Stockfish evalúa antes/después de cada jugada. De ahí salen
 * aperturas repetidas, motivos de error y respuesta a amenazas, que alimentan
 * `PlayerPatternAnalyzer` y el ajuste de cada gato.
 */
class CatLearningExperimentTest {

    private val stockfish: String? = System.getenv("STOCKFISH_PATH")
        ?.takeIf { File(it).canExecute() }
        ?: listOf(
            File(System.getProperty("user.home"), ".local/opt/stockfish/stockfish/stockfish-linux-x86-64-universal"),
        ).firstOrNull { it.canExecute() }
            ?.absolutePath

    private val openingBook = listOf(
        "e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "g8f6", "e1g1", "f8e7",
    )
    private val games = 24
    private val maxPlies = 60
    private val errorMinCp = 150
    private val threatCp = 150

    @Test
    fun `los gatos aprenden al maximo de un motor fuerte`() = runBlocking {
        val binary = stockfish
        Assume.assumeTrue("Stockfish no disponible en esta máquina", binary != null)

        val client = UciEngineClient(listOf(binary!!))
        try {
            client.start()
            assertTrue(client.handshake())
            assertTrue(client.isReady())
            client.setOption("Threads", "1")
            client.setOption("Hash", "16")
            client.newGame()

            val moveLists = mutableListOf<List<String>>()
            val errorMotifs = mutableListOf<String>()
            val threatSamples = mutableListOf<Boolean>()
            val random = Random(7)

            repeat(games) {
                var position = Position.INSTANCE.parse(Position.START_FEN)
                val moves = mutableListOf<String>()
                openingBook.forEach { uci ->
                    val move = MoveGeneratorKt.legalMoves(position).firstOrNull { it.uci == uci }
                        ?: return@forEach
                    position = MoveGeneratorKt.makeMove(position, move)
                    moves += uci
                }
                var plies = openingBook.size
                while (plies < maxPlies) {
                    val legal = MoveGeneratorKt.legalMoves(position)
                    if (legal.isEmpty()) break
                    if (position.isWhiteTurn()) {
                        // Lado débil: jugador aleatorio.
                        val before = evaluate(client, position)
                        val move = legal[random.nextInt(legal.size)]
                        val next = MoveGeneratorKt.makeMove(position, move)
                        val after = evaluate(client, next)
                        val drop = before - after
                        if (drop >= errorMinCp) {
                            val phase = PhaseDetector.fromFen(position.fen()).name.lowercase()
                            val bucket = when {
                                drop < 300 -> "150-300"
                                drop < 600 -> "300-600"
                                else -> "600+"
                            }
                            errorMotifs += "error-$phase-$bucket"
                        }
                        if (before <= -threatCp) threatSamples += (after >= before - 50)
                        moves += move.uci
                        position = next
                    } else {
                        client.setPosition(position.fen())
                        val best = client.go(SearchLimits(depth = 4, timeMs = 100))
                            .toList().lastOrNull { it.bestMove != null }?.bestMove ?: break
                        val move = legal.firstOrNull { it.uci == best } ?: break
                        position = MoveGeneratorKt.makeMove(position, move)
                        moves += best
                    }
                    plies++
                }
                moveLists += moves
            }

            // ---- Aprendizaje ----
            val patterns = PlayerPatternAnalyzer.analyze(
                gameMoves = moveLists,
                errorMotifs = errorMotifs,
                threatSamples = threatSamples,
            )

            val opening = patterns.frequentOpenings.first()
            val worstError = patterns.worstError()
            println("=== Aprendizaje máximo con Stockfish ($games partidas) ===")
            println("Apertura repetida: '${opening.line}' x${opening.games} -> ${opening.confidence}")
            println("Errores detectados: ${errorMotifs.size}")
            patterns.recurringErrors.take(6).forEach { println("  - ${it.motif} x${it.count} -> ${it.confidence}") }
            println("Respuesta a amenazas: ${patterns.threatResponse.answered}/${patterns.threatResponse.opportunities} (${patterns.threatResponse.ratePercent} %)")

            println("Gato      suelo  táctico  posicional  profundidad")
            CatRoster.all.forEach { cat ->
                val adjustment = CatPatternAdapter.adjust(cat, patterns)
                println(
                    "%-9s %5d %8d %11d %12d".format(
                        cat.name, cat.tacticalFloor,
                        adjustment.tacticalWeight, adjustment.positionalWeight, adjustment.depthBias,
                    ),
                )
                assertTrue(adjustment.tacticalWeight in 0..100)
                assertTrue(adjustment.tacticalWeight >= cat.tacticalFloor)
                assertTrue(adjustment.positionalWeight in 0..100)
                assertTrue(adjustment.depthBias in -1..1)
            }

            // Con 24 partidas y la misma apertura, el aprendizaje llega al máximo.
            assertEquals(ConfidenceLevel.CONFIRMED, opening.confidence)
            assertTrue("Debe haber errores reales", worstError != null)
            assertTrue("Debe haber muestras de amenazas", patterns.threatResponse.opportunities >= 5)
        } finally {
            client.quit()
            client.close()
        }
    }

    /** Evaluación en centipeones desde la perspectiva de blancas. */
    private suspend fun evaluate(client: UciEngineClient, position: Position): Int {
        client.setPosition(position.fen())
        val line = client.go(SearchLimits(depth = 4, timeMs = 100))
            .toList().lastOrNull { it.primary != null }
            ?.primary ?: return 0
        val score = when {
            line.mateIn != null -> if (line.mateIn >= 0) 10_000 - line.mateIn * 10 else -10_000 - line.mateIn * 10
            line.scoreCp != null -> line.scoreCp
            else -> 0
        }
        return if (position.isWhiteTurn()) score else -score
    }
}
