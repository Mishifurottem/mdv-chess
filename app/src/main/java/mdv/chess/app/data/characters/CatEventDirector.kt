package mdv.chess.app.data.characters

import mdv.chess.app.engine.hybrid.EcosystemDefaults

/**
 * Las 3 compuertas del Cat Event Director.
 *
 * Ninguna mira dinero, moneda ni compras: solo actividad real de juego
 * (sin pay-to-win).
 */
enum class DirectorGate {
    /** Progreso: partidas válidas nuevas desde la última llegada. */
    PROGRESS,

    /** Variedad: no repite al último gato y rota por el roster. */
    VARIETY,

    /** Descanso: como máximo 2 llegadas por semana y 2 en cola. */
    COOLDOWN,
}

/** Una llegada ya entregada al jugador. */
data class CatArrival(
    val catId: String,
    val at: Long,
    /** Partidas válidas acumuladas en ese momento (para medir progreso). */
    val validGames: Int,
)

data class EventDirectorState(
    val arrivals: List<CatArrival> = emptyList(),
    val queue: List<String> = emptyList(),
    val seen: Set<String> = emptySet(),
)

/** Única entrada del director: reloj real y partidas válidas. Nada de compras. */
data class DirectorContext(
    val now: Long,
    val validGames: Int,
)

sealed interface DirectorDecision {
    data class Planned(val state: EventDirectorState, val catId: String) : DirectorDecision
    data class Rejected(val gate: DirectorGate, val reason: String) : DirectorDecision
}

/**
 * Decide qué gato llega y cuándo, con límites estrictos:
 * máx. 2 llegadas por ventana de 7 días, máx. 2 en cola y progreso mínimo
 * desde la última llegada.
 */
object CatEventDirector {

    val WINDOW_MS: Long = 7L * 24 * 60 * 60 * 1000
    val MAX_PER_WEEK: Int = EcosystemDefaults.CAT_ARRIVAL_MAX_PER_WEEK
    val MAX_QUEUE: Int = EcosystemDefaults.CAT_ARRIVAL_MAX_QUEUE
    val MIN_NEW_GAMES: Int = EcosystemDefaults.CAT_ARRIVAL_MIN_NEW_GAMES

    /**
     * Intenta planificar una llegada. No entrega: solo la encola.
     * Devuelve el estado nuevo o la compuerta que la bloquea.
     */
    fun plan(
        state: EventDirectorState,
        context: DirectorContext,
        roster: List<CatProfile> = CatRoster.all,
    ): DirectorDecision {
        if (state.queue.size >= MAX_QUEUE) {
            return DirectorDecision.Rejected(DirectorGate.COOLDOWN, "La cola ya tiene $MAX_QUEUE llegadas")
        }
        val recent = state.arrivals.count { it.at > context.now - WINDOW_MS }
        if (recent >= MAX_PER_WEEK) {
            return DirectorDecision.Rejected(DirectorGate.COOLDOWN, "Máximo $MAX_PER_WEEK llegadas por semana")
        }
        val last = state.arrivals.maxByOrNull { it.at }
        val newGames = if (last == null) context.validGames else context.validGames - last.validGames
        if (newGames < if (last == null) 1 else MIN_NEW_GAMES) {
            return DirectorDecision.Rejected(
                DirectorGate.PROGRESS,
                if (last == null) "Aún no hay partidas válidas" else "Faltan partidas desde la última llegada",
            )
        }

        val candidate = pickCandidate(state, roster)
            ?: return DirectorDecision.Rejected(DirectorGate.VARIETY, "No hay gato distinto al último")
        return DirectorDecision.Planned(state.copy(queue = state.queue + candidate.id), candidate.id)
    }

    /**
     * Entrega la primera llegada de la cola. Devuelve null si no hay nada en
     * cola; de lo contrario, el estado actualizado.
     */
    fun deliver(state: EventDirectorState, now: Long, validGames: Int): EventDirectorState? {
        val next = state.queue.firstOrNull() ?: return null
        return state.copy(
            queue = state.queue.drop(1),
            arrivals = state.arrivals + CatArrival(next, now, validGames),
            seen = state.seen + next,
        )
    }

    /**
     * Rotación determinista: primero gatos nunca vistos (en orden de roster),
     * luego el visto hace más tiempo. Nunca el último que llegó ni uno ya en cola.
     */
    fun pickCandidate(state: EventDirectorState, roster: List<CatProfile> = CatRoster.all): CatProfile? {
        val lastArrival = state.arrivals.maxByOrNull { it.at }?.catId
        val candidates = roster.filter { it.id !in state.queue && it.id != lastArrival }
        if (candidates.isEmpty()) return null
        val lastSeenAt = state.arrivals.associate { it.catId to it.at }
        return candidates.minWithOrNull(
            compareBy<CatProfile> { lastSeenAt[it.id] ?: Long.MIN_VALUE }
                .thenBy { roster.indexOf(it) },
        )
    }
}
