package mdv.chess.app.data.db.backup

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Contenedor ZIP: límites anti zip-bomb, zip-slip y checksums. */
class BackupArchiveTest {

    private fun entries(vararg extra: Pair<String, ByteArray>): Map<String, ByteArray> =
        mapOf(BackupFiles.MANIFEST to "{}".toByteArray()) + extra.toMap()

    private fun write(entries: Map<String, ByteArray>): ByteArray =
        ByteArrayOutputStream().also { BackupArchive.write(entries, it) }.toByteArray()

    private fun rawZip(entries: List<Pair<String, ByteArray>>): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            entries.forEach { (name, bytes) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(bytes)
                zip.closeEntry()
            }
        }
        return out.toByteArray()
    }

    private fun expectFailure(archive: ByteArray, vararg limits: ArchiveLimits): BackupException {
        try {
            BackupArchive.read(
                ByteArrayInputStream(archive),
                limits.firstOrNull()?.let { archive.size.toLong() },
                limits.firstOrNull() ?: ArchiveLimits(),
            )
            fail("Debe rechazar el archivo")
            error("inalcanzable")
        } catch (e: BackupException) {
            return e
        }
    }

    @Test
    fun `ida y vuelta conserva entradas y valida checksums`() {
        val archive = write(entries(BackupFiles.GAMES to "[]".toByteArray()))
        val read = BackupArchive.read(ByteArrayInputStream(archive), archive.size.toLong())
        assertEquals(
            setOf(BackupFiles.MANIFEST, BackupFiles.GAMES, BackupFiles.CHECKSUMS),
            read.keys,
        )
        assertArrayEquals("[]".toByteArray(), read.getValue(BackupFiles.GAMES))
    }

    @Test
    fun `rechaza zip-slip y nombres arbitrarios`() {
        val archive = rawZip(
            listOf(
                BackupFiles.MANIFEST to "{}".toByteArray(),
                BackupFiles.CHECKSUMS to ByteArray(0),
                "../fuera.json" to "x".toByteArray(),
            ),
        )
        assertTrue(expectFailure(archive).message!!.contains("zip-slip"))
    }

    @Test
    fun `rechaza ruta absoluta`() {
        val archive = rawZip(
            listOf(
                BackupFiles.MANIFEST to "{}".toByteArray(),
                BackupFiles.CHECKSUMS to ByteArray(0),
                "/etc/passwd" to "x".toByteArray(),
            ),
        )
        assertTrue(expectFailure(archive).message!!.contains("no permitida"))
    }

    @Test
    fun `rechaza zip-bomb por tamano descomprimido`() {
        val archive = write(entries(BackupFiles.GAMES to ByteArray(4096) { 1 }))
        val error = expectFailure(archive, ArchiveLimits(maxUncompressedBytes = 1024))
        assertTrue(error.message!!.contains("zip-bomb"))
    }

    @Test
    fun `rechaza zip-bomb por ratio de compresion`() {
        val archive = write(entries(BackupFiles.GAMES to ByteArray(100_000)))
        try {
            BackupArchive.read(
                ByteArrayInputStream(archive),
                compressedSize = 100L,
                limits = ArchiveLimits(maxUncompressedBytes = 10_000_000, maxCompressionRatio = 20),
            )
            fail("Debe rechazar el ratio")
        } catch (e: BackupException) {
            assertTrue(e.message!!.contains("ratio"))
        }
    }

    @Test
    fun `rechaza demasiadas entradas`() {
        val archive = write(entries(BackupFiles.GAMES to "[]".toByteArray()))
        val error = expectFailure(archive, ArchiveLimits(maxEntries = 2))
        assertTrue(error.message!!.contains("entradas"))
    }

    @Test
    fun `rechaza checksum que no coincide`() {
        val manifest = "{}".toByteArray()
        val games = "[]".toByteArray()
        val badChecksums = (
            BackupArchive.sha256Hex("otro".toByteArray()) + "  " + BackupFiles.MANIFEST + "\n" +
                BackupArchive.sha256Hex(games) + "  " + BackupFiles.GAMES + "\n"
            ).toByteArray()
        val archive = rawZip(
            listOf(
                BackupFiles.MANIFEST to manifest,
                BackupFiles.GAMES to games,
                BackupFiles.CHECKSUMS to badChecksums,
            ),
        )
        assertTrue(expectFailure(archive).message!!.contains("Checksum"))
    }

    @Test
    fun `rechaza checksums que no cubren todas las entradas`() {
        val games = "[]".toByteArray()
        val checksums = (BackupArchive.sha256Hex(games) + "  " + BackupFiles.GAMES + "\n").toByteArray()
        val archive = rawZip(
            listOf(
                BackupFiles.MANIFEST to "{}".toByteArray(),
                BackupFiles.GAMES to games,
                BackupFiles.CHECKSUMS to checksums,
            ),
        )
        assertTrue(expectFailure(archive).message!!.contains("no cubre"))
    }

    @Test
    fun `rechaza archivo sin manifest`() {
        val archive = rawZip(listOf(BackupFiles.CHECKSUMS to ByteArray(0)))
        assertTrue(expectFailure(archive).message!!.contains("manifest"))
    }

    @Test
    fun `rechaza archivo sin checksums`() {
        val archive = rawZip(listOf(BackupFiles.MANIFEST to "{}".toByteArray()))
        assertTrue(expectFailure(archive).message!!.contains("checksums"))
    }
}
