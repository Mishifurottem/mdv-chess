package mdv.chess.app.data.characters

import androidx.test.core.app.ApplicationProvider
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** `cats_manifest.json` perezoso: licencias verificadas y caché LRU. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CatMediaTest {

    private fun manifestJson(entries: List<Pair<String, Pair<String?, String?>>>): String {
        val cats = entries.joinToString(",") { (id, imageLicense) ->
            val (image, license) = imageLicense
            val imageJson = image?.let { "\"$it\"" } ?: "null"
            val licenseJson = license?.let { "\"$it\"" } ?: "null"
            """{"id":"$id","image":$imageJson,"license":$licenseJson}"""
        }
        return """{"version":1,"cats":[$cats]}"""
    }

    private fun fullRoster(
        overrides: Map<String, Pair<String?, String?>> = emptyMap(),
    ): String = manifestJson(
        CatRoster.all.map { it.id to (overrides[it.id] ?: (null to null)) },
    )

    @Test
    fun `el manifest empaquetado cubre el roster sin imagenes todavia`() {
        val manifest = CatMediaManifest.fromAssets(ApplicationProvider.getApplicationContext())
        assertEquals(1, manifest.version)
        assertEquals(11, manifest.entries.size)
        CatRoster.all.forEach {
            assertNull(manifest.imageOf(it.id))
            assertNull(manifest.entry(it.id)!!.license)
        }
    }

    @Test
    fun `rechaza version desconocida`() {
        val json = JSONObject(fullRoster()).put("version", 2).toString()
        expectIllegal { CatMediaManifest.parse(json) }
    }

    @Test
    fun `exige exactamente el roster`() {
        expectIllegal { CatMediaManifest.parse(manifestJson(CatRoster.all.drop(1).map { it.id to (null to null) })) }
        expectIllegal {
            CatMediaManifest.parse(
                manifestJson(CatRoster.all.map { it.id to (null to null) } + ("gato-fantasma" to (null to null))),
            )
        }
        expectIllegal {
            CatMediaManifest.parse(
                manifestJson(CatRoster.all.dropLast(1).map { it.id to (null to null) } + (CatRoster.all.first().id to (null to null))),
            )
        }
    }

    @Test
    fun `una imagen exige licencia verificable`() {
        expectIllegal { CatMediaManifest.parse(fullRoster(mapOf("rulo" to ("cats/rulo.png" to null)))) }
        expectIllegal { CatMediaManifest.parse(fullRoster(mapOf("rulo" to ("cats/rulo.png" to "BLOCKED")))) }
        expectIllegal { CatMediaManifest.parse(fullRoster(mapOf("rulo" to ("cats/rulo.png" to "UNKNOWN")))) }

        val ok = CatMediaManifest.parse(fullRoster(mapOf("rulo" to ("cats/rulo.png" to "CC0"))))
        assertEquals("cats/rulo.png", ok.imageOf("rulo"))
    }

    @Test
    fun `rechaza rutas no locales o con traversal`() {
        listOf("https://ejemplo/rulo.png", "../rulo.png", "/data/rulo.png", "cats/../../x.png", "rulo.png")
            .forEach { path ->
                expectIllegal {
                    CatMediaManifest.parse(fullRoster(mapOf("rulo" to (path to "CC0"))))
                }
            }
    }

    @Test
    fun `sin imagen no se admite licencia`() {
        expectIllegal { CatMediaManifest.parse(fullRoster(mapOf("rulo" to (null to "CC0")))) }
    }

    @Test
    fun `la cache LRU carga una vez y descarta lo menos usado`() {
        var decodes = 0
        val cache = LazyMediaCache<String>(capacity = 2) { path ->
            decodes++
            path.uppercase()
        }
        assertEquals("A", cache.get("a"))
        assertEquals("A", cache.get("a")) // sin recarga
        assertEquals(1, cache.loads)
        assertEquals("B", cache.get("b"))
        assertEquals("C", cache.get("c")) // expulsa "a"
        assertEquals(setOf("b", "c"), cache.cachedKeys())
        assertEquals("B", cache.get("b")) // sigue en caché
        assertEquals("A", cache.get("a")) // recarga
        assertEquals(4, cache.loads)
        assertEquals(4, decodes)
        assertEquals(2, cache.size)
    }

    @Test
    fun `los recursos pendientes o ilegibles no se cachean`() {
        val cache = LazyMediaCache<String>(capacity = 2) { if (it == "malo") null else it }
        assertNull(cache.get(null))
        assertNull(cache.get("malo"))
        assertEquals(0, cache.loads)
        assertEquals(0, cache.size)
        assertTrue(cache.cachedKeys().isEmpty())
    }

    private fun expectIllegal(block: () -> Unit) {
        try {
            block()
            throw AssertionError("Debe rechazar el manifest")
        } catch (_: IllegalArgumentException) {
        }
    }
}
