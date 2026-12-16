package mdv.chess.app.engine

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import mdv.chess.app.data.AppPrefs
import java.io.File

/**
 * Selección, ciclo de vida y errores del subsistema de motores.
 * Una sola instancia activa y un candado global: nunca dos búsquedas a la vez.
 */
class EngineManager private constructor(private val context: Context) {

    private val prefs = AppPrefs.of(context)
    private val calvinDir = File(context.filesDir, "calvin")
    private val calvinDex = File(calvinDir, "classes.dex")
    private val calvinNnue = File(calvinDir, "calvin1024_8b.nnue")
    private var active: ChessEngine? = null
    private val searchLock = Mutex()

    fun calvinPath(): String = calvinDir.absolutePath

    fun engineIds(): List<EngineId> = listOf(
        MdvEngine().id,
        LegacyBotEngine().id,
        CalvinEngineId,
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
        "legacy" -> LegacyBotEngine()
        "calvin" -> {
            ensureCalvinFiles()
            CalvinEngine(calvinDex, calvinNnue, calvinDir)
        }
        else -> MdvEngine()
    }

    private suspend fun ensureCalvinFiles() = withContext(Dispatchers.IO) {
        calvinDir.mkdirs()
        copyAsset("calvin/classes.dex", calvinDex)
        copyAsset("calvin/calvin1024_8b.nnue", calvinNnue)
    }

    private fun copyAsset(name: String, target: File) {
        if (!target.isFile || target.length() == 0L) {
            context.assets.open(name).use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
        }
        // ART rechaza dex escribibles: el dex y la red se dejan de solo lectura.
        target.setReadOnly()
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
