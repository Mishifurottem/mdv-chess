package mdv.chess.app.engine.audit

import mdv.chess.app.engine.EngineLine
import mdv.chess.app.engine.SearchInfo
import mdv.chess.app.engine.hybrid.EcosystemDefaults
import kotlin.math.abs

/** Fase de la partida, deducida del FEN sin ayuda del motor. */
enum class GamePhase { OPENING, MIDDLEGAME, ENDGAME }

/**
 * Una iteración de búsqueda tal como el motor ya la emite: profundidad,
 * evaluación de la línea principal y mejor jugada. No se calcula nada nuevo
 * en el motor.
 */
data class SearchIteration(
    val depth: Int,
    val seldepth: Int = 0,
    /** Score en centipeones desde la perspectiva del lado que mueve. */
    val scoreCp: Int?,
    val mateIn: Int?,
    val bestMove: String?,
) {
    /** Evaluación comparable: el mate se convierte en una banda de cp. */
    fun effectiveCp(mateBase: Int = MATE_BASE): Int? = when {
        mateIn != null -> if (mateIn >= 0) mateBase - mateIn * 100 else -mateBase + (-mateIn) * 100
        else -> scoreCp
    }

    companion object {
        const val MATE_BASE = 10_000
    }
}

enum class AnomalyKind {
    /** La evaluación salta más del umbral entre profundidades consecutivas. */
    SCORE_JUMP,

    /** Aparece, desaparece o cambia de signo un mate: señal fuerte de horizonte. */
    MATE_FLIP,
}

/** Punto ciego detectado en vivo. Sus `features` alimentan el agrupamiento. */
data class HorizonAnomaly(
    val depth: Int,
    val previousCp: Int,
    val currentCp: Int,
    val deltaCp: Int,
    val kind: AnomalyKind,
    /** Tokens estables (sin números continuos) para comparar por similitud. */
    val features: Set<String>,
) {
    val direction: String get() = if (deltaCp >= 0) "up" else "down"
}

data class AuditConfig(
    /** Salto mínimo para considerarlo anómalo (`DEFAULT_TUNABLE`). */
    val minDeltaCp: Int = EcosystemDefaults.AUDIT_MIN_DELTA_CP,
    val mateBase: Int = SearchIteration.MATE_BASE,
)

/**
 * Auto-auditoría del motor en vivo: consume las iteraciones que ya emite la
 * búsqueda y detecta saltos anómalos de evaluación entre profundidades
 * consecutivas (señal del efecto horizonte). Puro Kotlin, sin herramientas
 * externas y sin salir del teléfono.
 */
class SearchAuditSession(
    private val phase: GamePhase? = null,
    private val config: AuditConfig = AuditConfig(),
) {
    private val seen = mutableListOf<SearchIteration>()
    private val detected = mutableListOf<HorizonAnomaly>()

    /** Anomalías acumuladas hasta ahora. */
    fun anomalies(): List<HorizonAnomaly> = detected.toList()

    /** Iteraciones aceptadas (profundidad creciente). */
    fun iterations(): List<SearchIteration> = seen.toList()

    /**
     * Procesa una actualización del motor y devuelve las anomalías nuevas.
     * Ignora actualizaciones sin línea, sin profundidad nueva o repetidas.
     */
    fun onInfo(info: SearchInfo): List<HorizonAnomaly> {
        val iteration = iterationOf(info) ?: return emptyList()
        return onIteration(iteration)
    }

    fun onIteration(iteration: SearchIteration): List<HorizonAnomaly> {
        if (iteration.effectiveCp(config.mateBase) == null) return emptyList()
        if (seen.any { it.depth >= iteration.depth }) return emptyList()
        val previous = seen.lastOrNull()
        seen += iteration
        if (previous == null) return emptyList()
        val anomaly = compare(previous, iteration, config, phase) ?: return emptyList()
        detected += anomaly
        return listOf(anomaly)
    }

    companion object {
        fun iterationOf(info: SearchInfo): SearchIteration? {
            val line: EngineLine = info.primary ?: return null
            if (info.depth <= 0) return null
            return SearchIteration(
                depth = info.depth,
                seldepth = info.seldepth,
                scoreCp = line.scoreCp,
                mateIn = line.mateIn,
                bestMove = info.bestMove ?: line.pv.firstOrNull(),
            )
        }

        fun compare(
            previous: SearchIteration,
            current: SearchIteration,
            config: AuditConfig = AuditConfig(),
            phase: GamePhase? = null,
        ): HorizonAnomaly? {
            val before = previous.effectiveCp(config.mateBase) ?: return null
            val after = current.effectiveCp(config.mateBase) ?: return null
            val delta = after - before
            val mateFlip = previous.mateIn != null && current.mateIn != null &&
                (previous.mateIn >= 0) != (current.mateIn >= 0)
            val mateAppears = (previous.mateIn == null) != (current.mateIn == null)
            val kind = when {
                mateFlip -> AnomalyKind.MATE_FLIP
                mateAppears && abs(delta) >= config.minDeltaCp -> AnomalyKind.MATE_FLIP
                abs(delta) >= config.minDeltaCp -> AnomalyKind.SCORE_JUMP
                else -> return null
            }
            return HorizonAnomaly(
                depth = current.depth,
                previousCp = before,
                currentCp = after,
                deltaCp = delta,
                kind = kind,
                features = features(previous, current, delta, kind, phase),
            )
        }

        private fun features(
            previous: SearchIteration,
            current: SearchIteration,
            delta: Int,
            kind: AnomalyKind,
            phase: GamePhase?,
        ): Set<String> = buildSet {
            add("kind:${kind.name.lowercase()}")
            add("direction:${if (delta >= 0) "up" else "down"}")
            add("depth:${depthBucket(current.depth)}")
            add("delta:${deltaBucket(abs(delta))}")
            add("bestmove:${if (previous.bestMove != current.bestMove) "changed" else "same"}")
            if (previous.mateIn != null || current.mateIn != null) {
                add("mate:${if (previous.mateIn != null && current.mateIn != null) "flip" else "appears"}")
            }
            phase?.let { add("phase:${it.name.lowercase()}") }
        }

        private fun depthBucket(depth: Int): String = when {
            depth <= 4 -> "1-4"
            depth <= 8 -> "5-8"
            depth <= 12 -> "9-12"
            else -> "13+"
        }

        private fun deltaBucket(delta: Int): String = when {
            delta < 500 -> "250-499"
            delta < 1_000 -> "500-999"
            delta < 2_000 -> "1000-1999"
            else -> "2000+"
        }
    }
}

/** Fase aproximada a partir del FEN: material y número de jugada. */
object PhaseDetector {
    fun fromFen(fen: String): GamePhase {
        val parts = fen.trim().split(Regex("\\s+"))
        val board = parts.getOrElse(0) { "" }
        val fullmove = parts.getOrNull(5)?.toIntOrNull() ?: 1
        val material = board.sumOf { pieceValue(it) }
        return when {
            fullmove <= 10 && material >= 60 -> GamePhase.OPENING
            material <= 25 -> GamePhase.ENDGAME
            else -> GamePhase.MIDDLEGAME
        }
    }

    private fun pieceValue(piece: Char): Int = when (piece.uppercaseChar()) {
        'P' -> 1
        'N', 'B' -> 3
        'R' -> 5
        'Q' -> 9
        else -> 0
    }
}
