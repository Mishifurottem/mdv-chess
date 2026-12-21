package mdv.chess.app.engine.audit

/**
 * Registro en memoria de puntos ciegos detectados durante el juego.
 *
 * Acotado (nunca crece sin límite) y agrupado en familias con el mismo
 * [BlindSpotClusterer] del resto del sistema. Es seguro entre hilos.
 */
object BlindSpotRegistry {

    private const val MAX_SPOTS = 100

    private val clusterer = BlindSpotClusterer()
    private val spots = mutableListOf<BlindSpot>()
    private var families = listOf<BlindSpotFamily>()

    /** Devuelve false si ya estaba registrado. */
    @Synchronized
    fun record(spot: BlindSpot): Boolean {
        if (spots.any { it.id == spot.id }) return false
        spots += spot
        while (spots.size > MAX_SPOTS) spots.removeAt(0)
        rebuild()
        return true
    }

    @Synchronized
    fun all(): List<BlindSpot> = spots.toList()

    @Synchronized
    fun families(): List<BlindSpotFamily> = families

    @Synchronized
    fun clear() {
        spots.clear()
        families = emptyList()
    }

    private fun rebuild() {
        var accumulated = emptyList<BlindSpotFamily>()
        spots.forEach { accumulated = clusterer.add(it, accumulated).first }
        families = accumulated
    }
}
