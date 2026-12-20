package mdv.chess.app.data.db.characters

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Dominio CHARACTERS: personalidades de gato y sus satélites.
 *
 * Solo los satélites tienen `CASCADE` hacia [CharacterEntity]; ninguna tabla
 * CORE se borra en cascada desde aquí (`games.character_id` es `SET NULL`).
 */

@Entity(
    tableName = "characters",
    indices = [Index(value = ["name"], unique = true)],
)
data class CharacterEntity(
    @PrimaryKey val id: String,
    val name: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

@Entity(
    tableName = "cat_memory",
    foreignKeys = [
        ForeignKey(
            entity = CharacterEntity::class,
            parentColumns = ["id"],
            childColumns = ["character_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("character_id"),
        Index(value = ["character_id", "memory_key"], unique = true),
    ],
)
data class CatMemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "character_id") val characterId: String,
    @ColumnInfo(name = "memory_key") val memoryKey: String,
    val value: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

@Entity(
    tableName = "cat_preferences",
    foreignKeys = [
        ForeignKey(
            entity = CharacterEntity::class,
            parentColumns = ["id"],
            childColumns = ["character_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("character_id"),
        Index(value = ["character_id", "pref_key"], unique = true),
    ],
)
data class CatPreferenceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "character_id") val characterId: String,
    @ColumnInfo(name = "pref_key") val prefKey: String,
    val value: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

@Entity(
    tableName = "cat_assets",
    foreignKeys = [
        ForeignKey(
            entity = CharacterEntity::class,
            parentColumns = ["id"],
            childColumns = ["character_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("character_id"),
        Index(value = ["character_id", "kind", "path"], unique = true),
    ],
)
data class CatAssetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "character_id") val characterId: String,
    /** `image`, `sound`, `animation`, … */
    val kind: String,
    /** Ruta relativa dentro de `filesDir` (nunca una URL de red). */
    val path: String,
    /** Licencia verificable del recurso (`CC0`, `OFL`, `UNKNOWN`, …). */
    val license: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)
