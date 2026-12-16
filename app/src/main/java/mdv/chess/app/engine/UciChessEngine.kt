package mdv.chess.app.engine

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Motor UCI externo genérico: gestiona el proceso y expone el contrato [ChessEngine].
 * El comando concreto lo decide cada subclase.
 */
open class UciChessEngine(
    override val id: EngineId,
    private val client: UciEngineClient,
) : ChessEngine {

    private val lock = Mutex()
    private var initialized = false

    override suspend fun initialize() = lock.withLock {
        if (initialized) return@withLock
        try {
            client.start()
            if (!client.handshake()) {
                val state = if (client.isRunning) "el proceso sigue vivo pero no responde" else "el proceso terminó"
                val output = client.recentOutput().joinToString(" | ")
                error("${id.name} no respondió al handshake UCI ($state${if (output.isBlank()) "" else ": $output"})")
            }
            client.newGame()
            client.isReady()
            initialized = true
        } catch (t: Throwable) {
            runCatching { client.quit() }
            initialized = false
            throw t
        }
    }

    override suspend fun configure(options: Map<String, String>) {
        initialize()
        for ((name, value) in options) client.setOption(name, value)
        client.isReady()
    }

    override suspend fun setPosition(fen: String, moves: List<String>) {
        initialize()
        client.setPosition(fen, moves)
    }

    override fun analyze(limits: SearchLimits): Flow<SearchInfo> = flow {
        initialize()
        emitAll(client.go(limits))
    }

    override suspend fun stop() {
        client.stop()
    }

    override suspend fun reset() {
        if (initialized) client.newGame()
    }

    override suspend fun shutdown() {
        lock.withLock {
            if (initialized) {
                client.quit()
                initialized = false
            }
        }
    }
}
