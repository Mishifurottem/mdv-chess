package mdv.chess.app.privacy

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Auditoría offline automatizada sobre el código fuente: nada de red,
 * telemetría ni SDK de rastreo, y el manifiesto no declara INTERNET.
 */
class OfflineIntegrityTest {

    private val root: File by lazy {
        var dir = File(System.getProperty("user.dir")!!)
        while (dir.parentFile != null && !File(dir, "settings.gradle.kts").isFile) {
            dir = dir.parentFile
        }
        dir
    }

    private val forbiddenImports = listOf(
        "java.net.",
        "okhttp3",
        "retrofit2",
        "com.google.firebase",
        "com.google.android.gms.ads",
        "android.webkit.WebView",
    )

    @Test
    fun `ningun import usa red ni telemetria`() {
        val sources = File(root, "app/src/main/java").walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .toList()
        assertTrue("Debe encontrar fuentes", sources.isNotEmpty())
        sources.forEach { file ->
            file.readLines()
                .filter { it.trimStart().startsWith("import ") }
                .forEach { line ->
                    forbiddenImports.forEach { token ->
                        assertFalse("$file: $line", line.contains(token))
                    }
                }
        }
    }

    @Test
    fun `el manifiesto no declara INTERNET y explicita el respaldo`() {
        val manifest = File(root, "app/src/main/AndroidManifest.xml").readText()
        assertFalse(manifest.contains("android.permission.INTERNET"))
        assertTrue(manifest.contains("""android:allowBackup="false""""))
        assertTrue(manifest.contains("""android:fullBackupContent="@xml/full_backup_content""""))
        assertTrue(manifest.contains("""android:dataExtractionRules="@xml/data_extraction_rules""""))
    }

    @Test
    fun `no hay dependencias de red en el catalogo`() {
        val catalog = File(root, "gradle/libs.versions.toml").readText().lowercase()
        listOf("okhttp", "retrofit", "firebase", "play-services", "volley").forEach {
            assertFalse("Dependencia prohibida: $it", catalog.contains(it))
        }
    }
}
