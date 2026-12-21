package mdv.chess.app.data.db.backup

import mdv.chess.app.engine.hybrid.EcosystemDefaults
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/** Límites anti zip-bomb (`DEFAULT_TUNABLE` en `EcosystemDefaults`). */
data class ArchiveLimits(
    val maxEntries: Int = EcosystemDefaults.SAF_MAX_ENTRIES,
    val maxUncompressedBytes: Long = EcosystemDefaults.SAF_MAX_UNCOMPRESSED_MB * 1024L * 1024L,
    val maxCompressionRatio: Int = EcosystemDefaults.SAF_MAX_COMPRESSION_RATIO,
)

/**
 * Contenedor ZIP del respaldo: escribe y lee las entradas con límites.
 *
 * Seguridad:
 * - Solo nombres de entrada de [BackupFiles] (anti zip-slip; nunca se escribe
 *   una entrada en disco usando su nombre).
 * - Límite de entradas y de bytes descomprimidos, con corte en cuanto se
 *   supera (no se reserva memoria por la cabecera del ZIP).
 * - Límite de ratio de compresión cuando el tamaño del archivo es conocido.
 * - `checksums.sha256` cubre todas las entradas salvo él mismo.
 */
object BackupArchive {

    fun write(entries: Map<String, ByteArray>, output: OutputStream) {
        require(entries.containsKey(BackupFiles.MANIFEST)) { "Falta ${BackupFiles.MANIFEST}" }
        require(!entries.containsKey(BackupFiles.CHECKSUMS)) { "checksums.sha256 lo genera el archivo" }
        entries.keys.forEach {
            if (!BackupFiles.isAllowed(it)) throw BackupException("Entrada no permitida: $it")
        }
        val checksums = buildString {
            entries.keys.sorted().forEach { name ->
                append(sha256Hex(entries.getValue(name))).append("  ").append(name).append('\n')
            }
        }
        val all = entries + (BackupFiles.CHECKSUMS to checksums.toByteArray(Charsets.UTF_8))
        ZipOutputStream(BufferedOutputStream(output)).use { zip ->
            all.toSortedMap().forEach { (name, bytes) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(bytes)
                zip.closeEntry()
            }
        }
    }

    /**
     * @param compressedSize tamaño del documento SAF si se conoce (para el
     *   ratio); si es null solo se aplican los límites de entradas y bytes.
     */
    fun read(
        input: InputStream,
        compressedSize: Long?,
        limits: ArchiveLimits = ArchiveLimits(),
    ): Map<String, ByteArray> {
        val entries = LinkedHashMap<String, ByteArray>()
        var totalBytes = 0L
        var entryCount = 0
        ZipInputStream(BufferedInputStream(input)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                entryCount++
                if (entryCount > limits.maxEntries) {
                    throw BackupException("zip-bomb: más de ${limits.maxEntries} entradas")
                }
                val name = entry.name
                if (entry.isDirectory) {
                    zip.closeEntry()
                    continue
                }
                if (!BackupFiles.isAllowed(name)) {
                    throw BackupException("Entrada no permitida (zip-slip): $name")
                }
                if (entries.containsKey(name)) throw BackupException("Entrada duplicada: $name")

                val buffer = ByteArrayOutputStream()
                val chunk = ByteArray(8192)
                while (true) {
                    val read = zip.read(chunk)
                    if (read < 0) break
                    totalBytes += read
                    if (totalBytes > limits.maxUncompressedBytes) {
                        throw BackupException("zip-bomb: más de ${limits.maxUncompressedBytes} bytes descomprimidos")
                    }
                    buffer.write(chunk, 0, read)
                }
                val bytes = buffer.toByteArray()
                if (entry.compressedSize > 0 &&
                    bytes.size.toDouble() / entry.compressedSize > limits.maxCompressionRatio
                ) {
                    throw BackupException("zip-bomb: ratio de compresión excesivo en $name")
                }
                entries[name] = bytes
                zip.closeEntry()
            }
        }
        if (compressedSize != null && compressedSize > 0 &&
            totalBytes.toDouble() / compressedSize > limits.maxCompressionRatio
        ) {
            throw BackupException("zip-bomb: ratio de compresión total excesivo")
        }
        if (!entries.containsKey(BackupFiles.MANIFEST)) throw BackupException("Falta ${BackupFiles.MANIFEST}")
        if (!entries.containsKey(BackupFiles.CHECKSUMS)) throw BackupException("Falta ${BackupFiles.CHECKSUMS}")
        verifyChecksums(entries)
        return entries
    }

    private fun verifyChecksums(entries: Map<String, ByteArray>) {
        val declared = buildMap {
            String(entries.getValue(BackupFiles.CHECKSUMS), Charsets.UTF_8)
                .lineSequence()
                .filter { it.isNotBlank() }
                .forEach { line ->
                    val parts = line.trim().split(Regex("\\s+"))
                    if (parts.size != 2 || !parts[0].matches(Regex("^[0-9a-f]{64}$"))) {
                        throw BackupException("Línea de checksum inválida: $line")
                    }
                    if (put(parts[1], parts[0]) != null) {
                        throw BackupException("Checksum duplicado: ${parts[1]}")
                    }
                }
        }
        val actual = entries.keys - BackupFiles.CHECKSUMS
        if (declared.keys != actual) {
            throw BackupException(
                "checksums.sha256 no cubre exactamente las entradas: sobran ${declared.keys - actual}, faltan ${actual - declared.keys}",
            )
        }
        declared.forEach { (name, expected) ->
            val real = sha256Hex(entries.getValue(name))
            if (real != expected) throw BackupException("Checksum no coincide: $name")
        }
    }

    fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
}
