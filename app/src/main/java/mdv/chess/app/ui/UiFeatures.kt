package mdv.chess.app.ui

/**
 * Interruptores temporales de la interfaz.
 *
 * `LABORATORY_ENABLED = false` oculta el Laboratorio de posiciones (y su
 * pestaña) mientras se corrigen los errores detectados en masa. Para
 * reactivarlo basta con ponerlo a `true`: el código del editor sigue intacto
 * y probado.
 */
object UiFeatures {

    const val LABORATORY_ENABLED = false

    /** Pestañas de la Biblioteca según el interruptor. */
    fun libraryTabs(laboratoryEnabled: Boolean = LABORATORY_ENABLED): List<String> =
        listOf("Partidas", "Posiciones", "Gatos") +
            if (laboratoryEnabled) listOf("Laboratorio") else emptyList()
}
