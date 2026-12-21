package mdv.chess.app.data.db.core

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import mdv.chess.app.data.db.characters.CharacterEntity

/**
 * Entidades del dominio CORE: datos de ajedrez y progreso que no dependen de
 * personajes. La separación CORE/CHARACTERS es lógica (una sola BD Room):
 * los DAOs de escritura de CORE viven en [CoreImportDao] y el resto del
 * sistema solo puede leerlos a través de [mdv.chess.app.data.db.core.CoreReadOnlyPort].
 */

/**
 * Entrada guardada de la biblioteca (PGN o FEN), equivalente a un `.mdvlib`.
 *
 * `source_key` es la clave estable de origen (`mdvlib:<uuid>`) y su índice
 * único hace que la importación sea idempotente: reimportar nunca duplica ni
 * pisa datos.
 */
@Entity(
    tableName = "games",
    foreignKeys = [
        ForeignKey(
            entity = CharacterEntity::class,
            parentColumns = ["id"],
            childColumns = ["character_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index("character_id", "created_at"),
        Index("has_probe", "created_at"),
        Index(value = ["source_key"], unique = true),
    ],
)
data class GameEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "source_key") val sourceKey: String,
    val title: String,
    /** `PGN` o `FEN` (ver [mdv.chess.app.data.LibraryType]). */
    val kind: String,
    val content: String,
    /** Etiquetas separadas por `|`, igual que el formato `.mdvlib`. */
    val tags: String,
    val favorite: Boolean,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "character_id") val characterId: String? = null,
    /** La partida tuvo al menos una sonda (DB-02). */
    @ColumnInfo(name = "has_probe") val hasProbe: Boolean = false,
    /** Ply en el que se disparó la sonda; null si no hubo. */
    @ColumnInfo(name = "probe_triggered_at_ply") val probeTriggeredAtPly: Int? = null,
)

/** Última partida jugada ("Continuar"), importada de `SharedPreferences`. */
@Entity(
    tableName = "recent_games",
    indices = [Index(value = ["source_key"], unique = true)],
)
data class RecentGameEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "source_key") val sourceKey: String,
    val fen: String,
    /** Jugadas UCI separadas por espacio. */
    val moves: String,
    val mode: String,
    val result: String?,
    @ColumnInfo(name = "saved_at") val savedAt: Long,
    @ColumnInfo(name = "white_ms") val whiteMs: Long = 0L,
    @ColumnInfo(name = "black_ms") val blackMs: Long = 0L,
    @ColumnInfo(name = "increment_ms") val incrementMs: Long = 0L,
)

/**
 * Posición identificada por su EPD canónico de 4 campos.
 *
 * `canonical_epd` es la identidad exacta. `zobrist_hash`/`zobrist_version`
 * son solo un índice rápido (nullable: nunca se inventa un hash si el motor
 * todavía no lo ha calculado).
 */
@Entity(
    tableName = "positions",
    indices = [Index("zobrist_hash", "zobrist_version")],
)
data class PositionEntity(
    @PrimaryKey
    @ColumnInfo(name = "canonical_epd") val canonicalEpd: String,
    /** FEN completo tal y como se conoció por primera vez. */
    val fen: String,
    @ColumnInfo(name = "zobrist_hash") val zobristHash: Long? = null,
    @ColumnInfo(name = "zobrist_version") val zobristVersion: Int? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

/**
 * Estadística por posición y jugada.
 *
 * `is_probe` marca muestras obtenidas con una sonda: nunca cuentan para el
 * perfil base (ver `ProbePolicy`). El índice único incluye `is_probe` para que
 * una misma jugada pueda tener serie base y serie de sonda por separado.
 */
@Entity(
    tableName = "position_stats",
    foreignKeys = [
        ForeignKey(
            entity = PositionEntity::class,
            parentColumns = ["canonical_epd"],
            childColumns = ["canonical_epd"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("canonical_epd", "is_probe"),
        Index(value = ["canonical_epd", "move_san", "is_probe"], unique = true),
        Index("is_probe"),
    ],
)
data class PositionStatEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "canonical_epd") val canonicalEpd: String,
    @ColumnInfo(name = "move_san") val moveSan: String,
    val samples: Int,
    val successes: Int,
    @ColumnInfo(name = "is_probe") val isProbe: Boolean = false,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

/** Contador agregado con nombre (`games`, `wins`, `cat_MATE_1_sol`, …). */
@Entity(
    tableName = "statistics",
    indices = [Index(value = ["namespace", "stat_key"], unique = true)],
)
data class StatisticEntity(
    /** `namespace:stat_key`, p. ej. `game:wins` o `category:MATE_1:sol`. */
    @PrimaryKey val id: String,
    val namespace: String,
    @ColumnInfo(name = "stat_key") val statKey: String,
    val value: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

/** Apertura ECO. Tabla preparada; hoy no hay datos de origen que importar. */
@Entity(
    tableName = "openings",
    indices = [Index(value = ["eco", "name"], unique = true)],
)
data class OpeningEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eco: String,
    val name: String,
    val moves: String,
)
