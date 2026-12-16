package mdv.chess.app.engine

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.BufferedWriter
import java.io.File

/**
 * Cliente UCI asíncrono sobre un proceso externo.
 * - Lectura en hilo IO, comandos serializados.
 * - Una sola búsqueda a la vez (responsabilidad de quien lo usa).
 * - Cancelación del Flow envía `stop` y no bloquea el hilo principal.
 */
class UciEngineClient(
    private val command: List<String>,
    private val environment: Map<String, String> = emptyMap(),
    private val workingDirectory: File? = null,
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var process: Process? = null
    private var writer: BufferedWriter? = null
    private var readerJob: Job? = null
    private var lines = Channel<String>(Channel.UNLIMITED)
    private val writeLock = Mutex()
    private val recentLines = ArrayDeque<String>()

    /** Últimas líneas del proceso (para diagnosticar por qué no respondió). */
    fun recentOutput(limit: Int = 5): List<String> = synchronized(recentLines) { recentLines.toList() }.takeLast(limit)

    val isRunning: Boolean get() = process?.isAlive == true

    suspend fun start() {
        if (isRunning) return
        lines = Channel(Channel.UNLIMITED)
        val p = withContext(Dispatchers.IO) {
            ProcessBuilder(command)
                .apply {
                    environment().putAll(environment)
                    workingDirectory?.let { directory(it) }
                }
                .redirectErrorStream(true)
                .start()
        }
        process = p
        writer = p.outputStream.bufferedWriter()
        readerJob = scope.launch {
            try {
                p.inputStream.bufferedReader().useLines { sequence ->
                    for (line in sequence) {
                        synchronized(recentLines) {
                            recentLines.addLast(line)
                            if (recentLines.size > 40) recentLines.removeFirst()
                        }
                        lines.send(line)
                    }
                }
            } catch (_: Throwable) {
                // Proceso cerrado.
            } finally {
                lines.close()
            }
        }
    }

    private suspend fun send(command: String) {
        writeLock.withLock {
            withContext(Dispatchers.IO) {
                val w = writer ?: throw IllegalStateException("Motor UCI no iniciado")
                w.write(command)
                w.newLine()
                w.flush()
            }
        }
    }

    private fun drain() {
        while (lines.tryReceive().isSuccess) {
            // descarta restos de operaciones anteriores
        }
    }

    private suspend fun awaitLine(timeoutMs: Long, predicate: (String) -> Boolean): String =
        withTimeout(timeoutMs) {
            while (true) {
                val line = lines.receive()
                if (predicate(line)) return@withTimeout line
            }
            @Suppress("UNREACHABLE_CODE")
            ""
        }

    suspend fun handshake(timeoutMs: Long = 20_000): Boolean {
        drain()
        send("uci")
        return awaitLine(timeoutMs) { it == "uciok" } == "uciok"
    }

    suspend fun isReady(timeoutMs: Long = 10_000): Boolean {
        drain()
        send("isready")
        return awaitLine(timeoutMs) { it == "readyok" } == "readyok"
    }

    suspend fun setOption(name: String, value: String?) {
        send(if (value.isNullOrBlank()) "setoption name $name" else "setoption name $name value $value")
    }

    suspend fun newGame() = send("ucinewgame")

    suspend fun setPosition(fen: String, moves: List<String> = emptyList()) {
        val suffix = if (moves.isEmpty()) "" else " moves ${moves.joinToString(" ")}"
        send("position fen $fen$suffix")
    }

    suspend fun stop() {
        runCatching { send("stop") }
    }

    /** Búsqueda UCI como Flow de actualizaciones; termina con bestmove. */
    fun go(limits: SearchLimits): Flow<SearchInfo> = flow {
        drain()
        send(UciProtocol.formatGo(limits))
        var finished = false
        try {
            while (true) {
                val line = try {
                    lines.receive()
                } catch (_: Throwable) {
                    break
                }
                val best = UciProtocol.parseBestMove(line)
                if (best != null || line.startsWith("bestmove")) {
                    emit(SearchInfo(bestMove = best, finished = true))
                    finished = true
                    break
                }
                UciProtocol.parseInfo(line)?.let { emit(it) }
            }
        } finally {
            if (!finished) {
                withContext(NonCancellable) { runCatching { send("stop") } }
            }
        }
    }.flowOn(Dispatchers.IO)

    suspend fun quit() {
        runCatching { send("quit") }
        withContext(Dispatchers.IO) {
            process?.let { p ->
                runCatching { p.waitFor(1500, java.util.concurrent.TimeUnit.MILLISECONDS) }
                if (p.isAlive) p.destroy()
            }
        }
        readerJob?.cancel()
        lines.close()
        process = null
        writer = null
    }

    fun close() {
        scope.cancel()
    }
}
