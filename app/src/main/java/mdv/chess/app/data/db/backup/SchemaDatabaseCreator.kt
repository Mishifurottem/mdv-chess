package mdv.chess.app.data.db.backup

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import mdv.chess.app.data.db.MdvDatabase
import org.json.JSONObject
import java.io.File

/**
 * Crea un archivo SQLite vacío con el esquema exacto de una versión antigua de
 * la BD, a partir del esquema exportado por Room (`app/schemas/`, empaquetado
 * como asset). Solo se usa para migrar un respaldo en una copia temporal: la
 * BD real nunca se abre aquí.
 */
internal object SchemaDatabaseCreator {

    fun create(context: Context, file: File, schemaVersion: Int) {
        file.parentFile?.mkdirs()
        file.delete()
        val asset = "${MdvDatabase::class.java.name}/$schemaVersion.json"
        val json = context.assets.open(asset).bufferedReader().use { it.readText() }
        val database = JSONObject(json).getJSONObject("database")
        val db = SQLiteDatabase.openOrCreateDatabase(file, null)
        try {
            val entities = database.getJSONArray("entities")
            for (i in 0 until entities.length()) {
                val entity = entities.getJSONObject(i)
                val table = entity.getString("tableName")
                db.execSQL(entity.getString("createSql").replace("\${TABLE_NAME}", table))
                val indices = entity.optJSONArray("indices") ?: continue
                for (j in 0 until indices.length()) {
                    val index = indices.getJSONObject(j)
                    db.execSQL(index.getString("createSql").replace("\${TABLE_NAME}", table))
                }
            }
            database.optJSONArray("views")?.let { views ->
                for (i in 0 until views.length()) {
                    db.execSQL(views.getJSONObject(i).getString("createSql"))
                }
            }
            // Room comprueba user_version y room_master_table al abrir.
            db.version = schemaVersion
            val setup = database.getJSONArray("setupQueries")
            for (i in 0 until setup.length()) db.execSQL(setup.getString(i))
        } finally {
            db.close()
        }
    }

    /** Columnas de una tabla según el esquema exportado de [schemaVersion]. */
    fun columns(context: Context, schemaVersion: Int, table: String): List<String> {
        val asset = "${MdvDatabase::class.java.name}/$schemaVersion.json"
        val json = context.assets.open(asset).bufferedReader().use { it.readText() }
        val entities = JSONObject(json).getJSONObject("database").getJSONArray("entities")
        for (i in 0 until entities.length()) {
            val entity = entities.getJSONObject(i)
            if (entity.getString("tableName") != table) continue
            val fields = entity.getJSONArray("fields")
            return (0 until fields.length()).map { fields.getJSONObject(it).getString("columnName") }
        }
        return emptyList()
    }
}
