package mdv.chess.app.data.db.core

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/**
 * DAO de solo lectura del dominio CORE.
 *
 * No contiene ninguna anotación de escritura (`@Insert`, `@Update`, `@Delete`,
 * `@Query` de modificación). Es la única puerta de entrada de CORE para el
 * resto del sistema, a través de [CoreReadOnlyPort].
 */
@Dao
interface CoreReadDao {

    @Query("SELECT * FROM games ORDER BY favorite DESC, created_at DESC")
    fun games(): List<GameEntity>

    @Query("SELECT * FROM games WHERE id = :id")
    fun game(id: String): GameEntity?

    @Query("SELECT * FROM recent_games ORDER BY saved_at DESC LIMIT 1")
    fun recentGame(): RecentGameEntity?

    @Query("SELECT * FROM recent_games ORDER BY saved_at DESC")
    fun recentGames(): List<RecentGameEntity>

    @Query("SELECT * FROM positions WHERE canonical_epd = :canonicalEpd")
    fun position(canonicalEpd: String): PositionEntity?

    @Query("SELECT * FROM positions ORDER BY canonical_epd")
    fun allPositions(): List<PositionEntity>

    /** Serie base: excluye siempre las muestras de sonda (DB-02). */
    @Query(
        "SELECT * FROM position_stats " +
            "WHERE canonical_epd = :canonicalEpd AND is_probe = 0 ORDER BY move_san",
    )
    fun positionStats(canonicalEpd: String): List<PositionStatEntity>

    /** Serie de sonda explícita; solo para diagnóstico, nunca para el perfil base. */
    @Query(
        "SELECT * FROM position_stats " +
            "WHERE canonical_epd = :canonicalEpd AND is_probe = 1 ORDER BY move_san",
    )
    fun probeStats(canonicalEpd: String): List<PositionStatEntity>

    @Query("SELECT * FROM position_stats ORDER BY canonical_epd, move_san, is_probe")
    fun allPositionStats(): List<PositionStatEntity>

    @Query("SELECT * FROM statistics ORDER BY namespace, stat_key")
    fun statistics(): List<StatisticEntity>

    @Query("SELECT value FROM statistics WHERE id = :id")
    fun statistic(id: String): Long?

    @Query("SELECT * FROM openings ORDER BY eco, name")
    fun openings(): List<OpeningEntity>
}

/**
 * Escrituras de CORE limitadas a la importación de datos existentes.
 *
 * Solo inserta con `IGNORE`: no existe ninguna operación de actualización ni
 * borrado, de modo que una importación no puede perder los datos originales ni
 * sobrescribir datos ya migrados.
 */
@Dao
interface CoreImportDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertGames(games: List<GameEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertRecentGame(game: RecentGameEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertPositions(positions: List<PositionEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertPositionStats(stats: List<PositionStatEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertStatistics(stats: List<StatisticEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertOpenings(openings: List<OpeningEntity>): List<Long>
}
