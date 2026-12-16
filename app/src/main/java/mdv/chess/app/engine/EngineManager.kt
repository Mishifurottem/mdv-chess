package mdv.chess.app.engine

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import mdv.chess.app.data.AppPrefs

/**
 * Selección, ciclo de vida y errores del subsistema de motores.
 * Una sola instancia activa y un candado global: nunca dos búsquedas a la vez.
 */
class EngineManager private constructor(private val context: Context) {

    private val prefs = AppPrefs.of(context)
    private var active: ChessEngine? = null
    private val searchLock = Mutex()

    fun engineIds(): List<EngineId> = listOf(
        MdvEngine().id,
        RushaEngine().id,
    )

    fun selectedEngineId(): EngineId =
        engineIds().firstOrNull { it.key == prefs.engineKey } ?: MdvEngine().id

    /**
     * Punto único de búsqueda: fija la posición y analiza bajo un candado global,
     * de modo que nunca corran dos búsquedas sobre la misma instancia.
     */
    fun search(fen: String, moves: List<String> = emptyList(), limits: SearchLimits): Flow<SearchInfo> = channelFlow {
        searchLock.withLock {
            val engine = acquire()
            engine.setPosition(fen, moves)
            if (limits.multiPv > 1 && engine.id.kind == EngineKind.UCI) {
                runCatching { engine.configure(mapOf("MultiPV" to limits.multiPv.toString())) }
            }
            engine.analyze(limits).collect { send(it) }
        }
    }

    /** Devuelve el motor activo, inicializándolo si cambió la selección. */
    suspend fun acquire(): ChessEngine {
        val wantedKey = selectedEngineId().key
        val current = active
        if (current != null && current.id.key == wantedKey) return current
        current?.shutdown()
        val engine = create(wantedKey)
        engine.initialize()
        active = engine
        return engine
    }

    private suspend fun create(key: String): ChessEngine = when (key) {
        "legacy" -> RushaEngine()
        else -> MdvEngine()
    }

    suspend fun shutdown() {
        active?.shutdown()
        active = null
    }

    companion object {
        @Volatile
        private var instance: EngineManager? = null

        fun of(context: Context): EngineManager =
            instance ?: synchronized(this) {
                instance ?: EngineManager(context.applicationContext).also { instance = it }
            }
    }
}
