package mdv.chess.app.data

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

enum class LibraryType { PGN, FEN }

data class LibraryItem(
    val id: String = "",
    val type: LibraryType = LibraryType.PGN,
    val title: String = "Sin título",
    val content: String = "",
    val tags: List<String> = emptyList(),
    val favorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

/**
 * Biblioteca local de partidas (PGN) y posiciones (FEN).
 * Formato de archivo propio, legible y con longitud explícita del contenido
 * para no perder información al importar/exportar.
 */
class GameLibrary(private val dir: File) {

    constructor(context: Context) : this(File(context.filesDir, "library"))

    init {
        dir.mkdirs()
    }

    fun list(): List<LibraryItem> =
        dir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".mdvlib") }
            ?.mapNotNull { runCatching { read(it) }.getOrNull() }
            ?.sortedWith(compareByDescending<LibraryItem> { it.favorite }.thenByDescending { it.createdAt })
            ?: emptyList()

    fun save(item: LibraryItem): LibraryItem {
        val id = item.id.ifBlank { UUID.randomUUID().toString() }
        val stored = item.copy(id = id)
        val target = File(dir, "$id.mdvlib")
        val tmp = File(dir, "$id.mdvlib.tmp")
        // Escritura atómica: mismo directorio (misma partición) + fsync + rename.
        FileOutputStream(tmp).use { out ->
            out.write(encode(stored).toByteArray(Charsets.UTF_8))
            out.flush()
            out.fd.sync()
        }
        if (!tmp.renameTo(target)) {
            // renameTo puede fallar en algunos sistemas de archivos; nunca perder el original.
            tmp.copyTo(target, overwrite = true)
            tmp.delete()
        }
        return stored
    }

    fun delete(id: String): Boolean = File(dir, "$id.mdvlib").delete()

    fun toggleFavorite(item: LibraryItem): LibraryItem = save(item.copy(favorite = !item.favorite))

    fun importText(type: LibraryType, text: String, title: String): LibraryItem =
        save(
            LibraryItem(
                type = type,
                title = title.ifBlank { defaultTitle(type) },
                content = text.trim() + "\n",
            ),
        )

    fun exportText(item: LibraryItem): String = item.content

    private fun defaultTitle(type: LibraryType): String =
        when (type) {
            LibraryType.PGN -> "Partida importada"
            LibraryType.FEN -> "Posición importada"
        }

    private fun encode(item: LibraryItem): String = buildString {
        appendLine("MDVLIB 1")
        appendLine("TYPE ${item.type.name}")
        appendLine("TITLE ${item.title.replace('\n', ' ')}")
        appendLine("TAGS ${item.tags.joinToString("|")}")
        appendLine("FAV ${if (item.favorite) 1 else 0}")
        appendLine("CREATED ${item.createdAt}")
        appendLine("CONTENT_LENGTH ${item.content.toByteArray(Charsets.UTF_8).size}")
        appendLine("CONTENT")
        append(item.content)
    }

    private fun read(file: File): LibraryItem {
        val text = file.readText()
        val marker = "CONTENT\n"
        val headerEnd = text.indexOf(marker)
        require(headerEnd >= 0) { "Cabecera inválida: ${file.name}" }
        val header = text.substring(0, headerEnd).lines()
        val body = text.substring(headerEnd + marker.length)
        fun field(name: String): String =
            header.firstOrNull { it.startsWith("$name ") }?.substring(name.length + 1) ?: ""
        val length = field("CONTENT_LENGTH").toIntOrNull()
        val content = if (length != null && length <= body.toByteArray(Charsets.UTF_8).size) {
            String(body.toByteArray(Charsets.UTF_8), 0, length, Charsets.UTF_8)
        } else {
            body
        }
        return LibraryItem(
            id = file.nameWithoutExtension,
            type = runCatching { LibraryType.valueOf(field("TYPE")) }.getOrDefault(LibraryType.PGN),
            title = field("TITLE").ifBlank { "Sin título" },
            content = content,
            tags = field("TAGS").split('|').filter { it.isNotBlank() },
            favorite = field("FAV") == "1",
            createdAt = field("CREATED").toLongOrNull() ?: file.lastModified(),
        )
    }
}
