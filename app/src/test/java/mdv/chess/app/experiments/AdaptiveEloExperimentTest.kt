package mdv.chess.app.experiments

import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import mdv.chess.app.engine.MdvSearch
import mdv.chess.app.engine.SearchLimits
import mdv.chess.app.engine.UciEngineClient
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Test
import java.io.File
import kotlin.math.log10
import kotlin.math.ln
import kotlin.random.Random

/**
 * Elo adaptativo: MDV contra Stockfish con fuerza limitada (`UCI_Elo`).
 *
 * Es un experimento caro: solo corre con `MDV_ELO_MATCH=1` y Stockfish local.
 * Colores alternos, apertura aleatoria común para variar las partidas y
 * estimación de Elo por rendimiento. Menos de 50 partidas ≈ ±100 Elo.
 */
class AdaptiveEloExperimentTest {

    private val stockfish: String? = System.getenv("STOCKFISH_PATH")
        ?.takeIf { File(it).canExecute() }
        ?: File(
            System.getProperty("user.home"),
            ".local/opt/stockfish/stockfish/stockfish-linux-x86-64-universal",
        ).takeIf { it.canExecute() }?.absolutePath

    private val enabled = (System.getProperty("mdv.elo.match") ?: System.getenv("MDV_ELO_MATCH")) == "1"
    private val games = (System.getProperty("mdv.elo.games") ?: System.getenv("MDV_ELO_GAMES"))
        ?.toIntOrNull() ?: 30
    private val stockfishElo = (System.getProperty("mdv.elo.target") ?: System.getenv("MDV_ELO_TARGET"))
        ?.toIntOrNull() ?: 1600
    private val moveTimeMs = 100L
    private val maxPlies = 200

    @Test
    fun `match contra stockfish limitado y elo estimado`() = runBlocking {
        val binary = stockfish
        Assume.assumeTrue("Activa MDV_ELO_MATCH=1", enabled)
        Assume.assumeTrue("Stockfish no disponible", binary != null)

        val client = UciEngineClient(listOf(binary!!))
        var wins = 0
        var draws = 0
        var losses = 0
        try {
            client.start()
            assertTrue(client.handshake())
            assertTrue(client.isReady())
            client.setOption("Threads", "1")
            client.setOption("Hash", "32")
            client.setOption("UCI_LimitStrength", "true")
            client.setOption("UCI_Elo", stockfishElo.toString())
            client.newGame()
            client.isReady()

            repeat(games) { index ->
                val mdvWhite = index % 2 == 0
                var position = opening(Random(index))
                val history = mutableListOf(position.fen())
                var plies = 0
                var outcome: String? = null
                while (plies < maxPlies) {
                    val legal = MoveGeneratorKt.legalMoves(position)
                    if (legal.isEmpty()) {
                        outcome = if (MoveGeneratorKt.isInCheck(position)) {
                            if (position.isWhiteTurn()) "0-1" else "1-0"
                        } else {
                            "1/2-1/2"
                        }
                        break
                    }
                    if (history.count { it == position.fen() } >= 3) {
                        outcome = "1/2-1/2"
                        break
                    }
                    if ((position.fen().split(' ').getOrNull(4)?.toIntOrNull() ?: 0) >= 100) {
                        outcome = "1/2-1/2"
                        break
                    }
                    val uci = if (position.isWhiteTurn() == mdvWhite) {
                        MdvSearch.search(
                            position.fen(), emptyList(), SearchLimits(timeMs = moveTimeMs), {}, { false },
                        ).bestMove
                    } else {
                        client.setPosition(position.fen())
                        client.go(SearchLimits(timeMs = moveTimeMs)).toList()
                            .lastOrNull { it.bestMove != null }?.bestMove
                    }
                    val move = legal.firstOrNull { it.uci == uci } ?: legal.random(Random(index * 1000 + plies))
                    position = MoveGeneratorKt.makeMove(position, move)
                    history += position.fen()
                    plies++
                }
                val result = outcome ?: "1/2-1/2"
                val mdvScore = when {
                    result == "1/2-1/2" -> 0.5
                    (result == "1-0") == mdvWhite -> 1.0
                    else -> 0.0
                }
                when (mdvScore) {
                    1.0 -> wins++
                    0.5 -> draws++
                    else -> losses++
                }
                println(
                    "partida ${index + 1}: mdv=${if (mdvWhite) "blancas" else "negras"} " +
                        "resultado=$result plies=$plies score=$mdvScore",
                )
            }
        } finally {
            client.quit()
            client.close()
        }

        val played = wins + draws + losses
        val points = wins + draws / 2.0
        val performance = performanceElo(stockfishElo, points, played)
        println()
        println("=== MDV vs Stockfish limitado ($stockfishElo Elo) · $played partidas ===")
        println("W/D/L: $wins/$draws/$losses · puntos=${"%.1f".format(points)}/${played}")
        println(
            "Elo estimado de MDV: ${performance?.let { "%.0f".format(it) } ?: "indeterminado"}" +
                " (±${marginOfError(played, if (played == 0) 0.0 else points / played)})",
        )
        assertEquals(games, played)
    }

    /** Apertura aleatoria común: 4 plies legales para variar las partidas. */
    private fun opening(random: Random): Position {
        var position = Position.INSTANCE.parse(Position.START_FEN)
        repeat(4) {
            val legal = MoveGeneratorKt.legalMoves(position)
            if (legal.isEmpty()) return position
            position = MoveGeneratorKt.makeMove(position, legal[random.nextInt(legal.size)])
        }
        return position
    }

    /** Elo de rendimiento contra un rival de Elo conocido. */
    private fun performanceElo(opponentElo: Int, points: Double, games: Int): Double? {
        if (games == 0 || points <= 0.0 || points >= games) return null
        val p = points / games
        return opponentElo + 400.0 * log10(p / (1 - p))
    }

    /** Margen al 95 % a partir de la desviación estándar del Elo. */
    private fun marginOfError(games: Int, p: Double): Int {
        if (games <= 0 || p <= 0.0 || p >= 1.0) return 400
        val standardError = (400.0 / ln(10.0)) / kotlin.math.sqrt(games * p * (1 - p))
        return (1.96 * standardError).toInt()
    }
}
