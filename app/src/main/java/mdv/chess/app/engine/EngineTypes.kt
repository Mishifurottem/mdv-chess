package mdv.chess.app.engine

import java.util.Locale

enum class EngineKind { LOCAL, UCI }

data class EngineId(
    val key: String,
    val name: String,
    val kind: EngineKind,
    val description: String,
)

/** Límites de búsqueda. `null` significa "sin límite de ese tipo". */
data class SearchLimits(
    val depth: Int? = null,
    val timeMs: Long? = null,
    val nodes: Long? = null,
    val multiPv: Int = 1,
)

/** Una línea de análisis (principio de variante). */
data class EngineLine(
    val multipv: Int = 1,
    val scoreCp: Int? = null,
    val mateIn: Int? = null,
    val depth: Int = 0,
    val pv: List<String> = emptyList(),
) {
    /** Etiqueta corta: "+0.34", "-1.20", "#+3", "#-2". */
    fun scoreLabel(): String = when {
        mateIn != null -> if (mateIn >= 0) "#+$mateIn" else "#$mateIn"
        scoreCp != null -> String.format(Locale.ROOT, "%+.2f", scoreCp / 100.0)
        else -> "–"
    }

    /** Evaluación normalizada a la perspectiva de blancas. */
    fun whitePerspectiveCp(whiteToMove: Boolean): Int? {
        val cp = scoreCp ?: return null
        return if (whiteToMove) cp else -cp
    }
}

/** Actualización del motor durante (o al final de) una búsqueda. */
data class SearchInfo(
    val depth: Int = 0,
    val seldepth: Int = 0,
    val nodes: Long = 0,
    val nps: Long = 0,
    val timeMs: Long = 0,
    val lines: List<EngineLine> = emptyList(),
    val bestMove: String? = null,
    val finished: Boolean = false,
) {
    val primary: EngineLine? get() = lines.firstOrNull()
}

/** Estado del subsistema de motores para la UI. */
data class EngineStatus(
    val engine: EngineId? = null,
    val ready: Boolean = false,
    val detail: String = "",
)

/** Escala de dificultad del bot: 13 niveles (1 = más fácil, 13 = más difícil). */
object BotLevels {
    const val MIN = 1
    const val MAX = 13

    fun limits(level: Int): SearchLimits {
        val l = level.coerceIn(MIN, MAX)
        return SearchLimits(depth = 1 + l / 2, timeMs = 300L + l * 250L)
    }

    fun label(level: Int): String = when (level.coerceIn(MIN, MAX)) {
        in 1..3 -> "Principiante"
        in 4..6 -> "Fácil"
        in 7..9 -> "Intermedio"
        in 10..11 -> "Avanzado"
        else -> "Experto"
    }
}
