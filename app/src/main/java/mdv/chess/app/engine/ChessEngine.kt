package mdv.chess.app.engine

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import mdv.chess.core.Position

/**
 * Contrato común de motores. La UI nunca depende de un motor concreto.
 * Toda operación potencialmente larga es asíncrona o devuelve un Flow cancelable.
 */
interface ChessEngine {
    val id: EngineId

    suspend fun initialize()
    suspend fun configure(options: Map<String, String>)
    suspend fun setPosition(fen: String, moves: List<String> = emptyList())
    fun analyze(limits: SearchLimits): Flow<SearchInfo>
    suspend fun stop()
    suspend fun reset()
    suspend fun shutdown()
}

/**
 * Motores locales (en proceso). Ejecutan la búsqueda en Dispatchers.Default
 * y permiten cancelación inmediata al dejar de recolectar el Flow.
 */
abstract class LocalSearchEngine(
    override val id: EngineId,
    private val runSearch: (Position, SearchLimits, (SearchInfo) -> Unit, () -> Boolean) -> Unit,
) : ChessEngine {

    private val lock = Mutex()
    private var fen: String = Position.START_FEN
    private var moves: List<String> = emptyList()
    private var activeJob: Job? = null

    override suspend fun initialize() = Unit

    override suspend fun configure(options: Map<String, String>) = Unit

    override suspend fun setPosition(fen: String, moves: List<String>) {
        lock.withLock {
            this.fen = fen
            this.moves = moves
        }
    }

    override fun analyze(limits: SearchLimits): Flow<SearchInfo> = channelFlow {
        val (currentFen, currentMoves) = lock.withLock { fen to moves }
        val job = launch(Dispatchers.Default) {
            try {
                var position = Position.INSTANCE.parse(currentFen)
                for (uci in currentMoves) {
                    val move = mdv.chess.core.MoveGeneratorKt.legalMoves(position)
                        .firstOrNull { it.uci == uci } ?: break
                    position = mdv.chess.core.MoveGeneratorKt.makeMove(position, move)
                }
                runSearch(position, limits, { trySend(it) }, { !isActive })
            } finally {
                close()
            }
        }
        activeJob = job
        awaitClose { job.cancel() }
    }

    override suspend fun stop() {
        activeJob?.cancel()
        activeJob = null
    }

    override suspend fun reset() = stop()

    override suspend fun shutdown() = stop()
}

/** Motor propio MDV sobre [MdvSearch]. */
class MdvEngine : LocalSearchEngine(
    EngineId(
        key = "mdv",
        name = "MDV Engine",
        kind = EngineKind.LOCAL,
        description = "Motor propio: alfa-beta, TT, quiescencia y tablas de posición.",
    ),
    runSearch = { position, limits, onInfo, cancelled ->
        MdvSearch.search(position.fen(), emptyList(), limits, onInfo, cancelled)
    },
)

/** Bot básico conservado como alternativa ligera/experimental. */
class LegacyBotEngine : LocalSearchEngine(
    EngineId(
        key = "legacy",
        name = "Experimental",
        kind = EngineKind.LOCAL,
        description = "Bot básico conservado como adversario ligero. Fuerza no calibrada.",
    ),
    runSearch = { position, limits, onInfo, cancelled ->
        val depth = limits.depth ?: 2
        val budget = limits.timeMs ?: 800L
        val move = mdv.chess.app.ui.chess.BotEngine.bestMove(position, depth, budget)
        if (!cancelled()) {
            onInfo(
                SearchInfo(
                    depth = depth,
                    lines = listOf(EngineLine(pv = listOfNotNull(move?.uci))),
                    bestMove = move?.uci,
                    finished = true,
                ),
            )
        }
    },
)
