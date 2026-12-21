package mdv.chess.app.data.characters

import android.content.Context
import org.json.JSONObject

/**
 * Multimedia de un gato.
 *
 * `image` es una ruta relativa dentro de `assets/` (nunca una URL) y solo se
 * acepta si tiene licencia verificable. `null` = recurso pendiente: la UI
 * debe degradar a un marcador, sin crash.
 */
data class CatMediaEntry(
    val catId: String,
    val image: String? = null,
    val license: String? = null,
)

/** `cats_manifest.json`: decodificación perezosa, sin assets `BLOCKED`. */
data class CatMediaManifest(val version: Int, val entries: List<CatMediaEntry>) {

    fun entry(catId: String): CatMediaEntry? = entries.firstOrNull { it.catId == catId }

    fun imageOf(catId: String): String? = entry(catId)?.image

    companion object {
        const val ASSET = "cats_manifest.json"
        const val SUPPORTED_VERSION = 1

        private val path = Regex("^cats/[a-z0-9_./-]+\\.(png|webp|jpg)$")
        private val blockedLicenses = setOf("UNKNOWN", "BLOCKED")

        fun fromAssets(context: Context): CatMediaManifest =
            context.assets.open(ASSET).bufferedReader().use { parse(it.readText()) }

        fun parse(json: String, roster: List<CatProfile> = CatRoster.all): CatMediaManifest {
            val root = JSONObject(json)
            val version = root.optInt("version", -1)
            require(version == SUPPORTED_VERSION) { "Versión de cats_manifest no soportada: $version" }
            val array = root.optJSONArray("cats") ?: error("cats_manifest sin lista de gatos")
            val entries = (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                CatMediaEntry(
                    catId = item.getString("id"),
                    image = if (item.isNull("image")) null else item.getString("image"),
                    license = if (item.isNull("license")) null else item.getString("license"),
                )
            }
            val rosterIds = roster.map { it.id }.toSet()
            require(entries.map { it.catId }.toSet().size == entries.size) { "Gato duplicado en cats_manifest" }
            require(entries.map { it.catId }.toSet() == rosterIds) {
                "cats_manifest debe cubrir exactamente el roster: faltan ${rosterIds - entries.map { it.catId }.toSet()}"
            }
            entries.forEach { entry ->
                val image = entry.image ?: run {
                    require(entry.license == null) { "Sin imagen no debe haber licencia: ${entry.catId}" }
                    return@forEach
                }
                require(path.matches(image)) { "Ruta de imagen inválida: $image" }
                require(!image.contains("..")) { "Ruta con '..': $image" }
                val license = entry.license
                require(!license.isNullOrBlank()) { "Imagen sin licencia: ${entry.catId}" }
                require(license.uppercase() !in blockedLicenses) { "Licencia no verificada: $license" }
            }
            return CatMediaManifest(version = version, entries = entries)
        }
    }
}

/**
 * Caché LRU con carga perezosa: un recurso se decodifica una vez y se
 * reutiliza; los menos usados se descartan al superar [capacity].
 */
class LazyMediaCache<T>(private val capacity: Int, private val load: (String) -> T?) {

    init {
        require(capacity > 0) { "Capacidad de caché inválida: $capacity" }
    }

    private val cache = object : LinkedHashMap<String, T>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, T>): Boolean =
            size > capacity
    }

    /** Veces que se decodificó de verdad (para métricas y tests). */
    var loads: Int = 0
        private set

    /** `path == null` (recurso pendiente) devuelve null sin intentar cargar. */
    fun get(path: String?): T? {
        if (path == null) return null
        cache[path]?.let { return it }
        val value = load(path) ?: return null
        loads++
        cache[path] = value
        return value
    }

    val size: Int get() = cache.size

    fun cachedKeys(): Set<String> = cache.keys.toSet()
}
