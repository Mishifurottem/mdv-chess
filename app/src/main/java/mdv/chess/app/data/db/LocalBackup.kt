package mdv.chess.app.data.db

import android.content.Context
import java.io.File

/**
 * Copia local de seguridad previa a la migración a Room.
 *
 * Guarda los `.mdvlib` de la biblioteca y los XML de `SharedPreferences` en
 * `filesDir/backups/room-import-v1/pre-import/`. Es una copia: los originales
 * siguen intactos. Se ejecuta una sola vez (idempotente por ruta fija).
 */
object LocalBackup {

    const val DIR = "backups/room-import-v1/pre-import"

    /** Marca de copia completa: un directorio sin ella se considera incompleto. */
    const val MARKER = ".complete"

    fun capture(context: Context): File {
        val target = File(context.filesDir, DIR)
        if (File(target, MARKER).isFile) return target

        // Se construye aparte y se publica al final: si el proceso muere a
        // medias, el siguiente intento no confunde restos con un respaldo bueno.
        val staging = File(context.filesDir, "$DIR.tmp")
        staging.deleteRecursively()
        staging.mkdirs()
        val manifest = StringBuilder("MDV LOCAL BACKUP 1\n")

        // Biblioteca: copia byte a byte de cada .mdvlib.
        val libraryDir = File(context.filesDir, "library")
        val libraryTarget = File(staging, "library").apply { mkdirs() }
        libraryDir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".mdvlib") }
            ?.sortedBy { it.name }
            ?.forEach { file ->
                file.copyTo(File(libraryTarget, file.name), overwrite = false)
                manifest.appendLine("library/${file.name}")
            }

        // SharedPreferences: copia de los XML reales (solo lectura).
        val prefsDir = File(context.applicationInfo.dataDir, "shared_prefs")
        val prefsTarget = File(staging, "shared_prefs").apply { mkdirs() }
        prefsDir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".xml") }
            ?.sortedBy { it.name }
            ?.forEach { file ->
                file.copyTo(File(prefsTarget, file.name), overwrite = false)
                manifest.appendLine("shared_prefs/${file.name}")
            }

        File(staging, "MANIFEST.txt").writeText(manifest.toString())
        File(staging, MARKER).writeText("ok")
        target.deleteRecursively()
        if (!staging.renameTo(target)) {
            staging.copyRecursively(target, overwrite = true)
            staging.deleteRecursively()
        }
        return target
    }
}
