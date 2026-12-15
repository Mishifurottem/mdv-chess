package mdv.chess.app.engine

import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Prueba el cliente UCI real contra un motor falso en shell (sin Stockfish). */
class UciEngineClientTest {

    @Test
    fun `habla UCI con un motor falso`() = runBlocking {
        val script = File.createTempFile("fake-uci", ".sh")
        script.writeText(
            """
            #!/bin/sh
            while read line; do
              case "${'$'}line" in
                uci) echo "id name Fake"; echo "uciok";;
                isready) echo "readyok";;
                "go"*) echo "info depth 1 score cp 12 pv e2e4"; echo "bestmove e2e4";;
                quit) exit 0;;
              esac
            done
            """.trimIndent() + "\n",
        )
        script.setExecutable(true, false)
        val client = UciEngineClient(listOf(script.absolutePath))
        try {
            client.start()
            assertTrue(client.handshake())
            assertTrue(client.isReady())
            client.setPosition("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1")
            val updates = client.go(SearchLimits(depth = 1, timeMs = 3000)).toList()
            assertEquals("e2e4", updates.last().bestMove)
            assertEquals(12, updates.first().lines.first().scoreCp)
        } finally {
            client.quit()
            script.delete()
        }
    }
}
