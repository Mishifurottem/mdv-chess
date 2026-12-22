package mdv.chess.app.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class GameLibraryTest {

    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun `guarda y relee un elemento`() {
        val library = GameLibrary(tmp.newFolder("library"))
        val saved = library.save(LibraryItem(type = LibraryType.FEN, title = "Prueba", content = "8/8/8/8/8/8/8/K6k w - - 0 1"))
        val items = library.list()
        assertEquals(1, items.size)
        assertEquals(saved.id, items[0].id)
        assertEquals("Prueba", items[0].title)
        assertEquals(LibraryType.FEN, items[0].type)
    }

    @Test
    fun `no deja archivos temporales tras guardar`() {
        val dir = tmp.newFolder("library")
        val library = GameLibrary(dir)
        library.save(LibraryItem(title = "A", content = "1. e4 e5"))
        assertTrue(dir.listFiles()!!.none { it.name.endsWith(".tmp") })
    }

    @Test
    fun `un archivo truncado no rompe el listado`() {
        val dir = tmp.newFolder("library")
        File(dir, "roto.mdvlib").writeText("MDVLIB 1\nTYPE PGN\nTITLE roto")
        val library = GameLibrary(dir)
        assertEquals(emptyList<LibraryItem>(), library.list())
    }

    @Test
    fun `conserva contenido con acentos y multilinea`() {
        val library = GameLibrary(tmp.newFolder("library"))
        val content = "[Event \"Ñandú\"]\n1. e4 e5 {comentario} 2. Nf3\n"
        library.save(LibraryItem(title = "Acentos", content = content))
        assertEquals(content, library.list().single().content)
    }

    @Test
    fun `borrar elimina el elemento`() {
        val library = GameLibrary(tmp.newFolder("library"))
        val saved = library.save(LibraryItem(title = "Borrar", content = "x"))
        assertTrue(library.delete(saved.id))
        assertEquals(0, library.list().size)
    }

    @Test
    fun `las variantes async guardan, listan y borran`() = runBlocking {
        val library = GameLibrary(tmp.newFolder("library"))
        val saved = library.saveAsync(LibraryItem(title = "Async", content = "1. e4"))
        assertEquals(listOf(saved.id), library.listAsync().map { it.id })
        assertTrue(library.deleteAsync(saved.id))
        assertEquals(0, library.listAsync().size)
    }
}
