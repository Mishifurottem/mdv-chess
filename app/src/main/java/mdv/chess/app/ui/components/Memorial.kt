package mdv.chess.app.ui.components

/** Una persona recordada en la app: nombre y dedicatoria breve. */
data class MemorialEntry(
    val name: String,
    val dedication: String,
)

/**
 * Memoria de personas fallecidas vinculadas al proyecto.
 *
 * CÓMO AÑADIR UNA ENTRADA: añade un [MemorialEntry] a [entries] con el nombre y
 * una dedicatoria corta (una línea). La sección “En memoria” de Ajustes no se
 * muestra mientras la lista esté vacía. No se inventan nombres: solo se añaden
 * personas reales cuando el usuario lo indique.
 */
object Memorial {
    val entries: List<MemorialEntry> = listOf(
        // Añadir aquí las entradas, por ejemplo:
        // MemorialEntry("Nombre", "Dedicatoria breve."),
    )
}
