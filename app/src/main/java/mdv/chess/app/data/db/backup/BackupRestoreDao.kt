package mdv.chess.app.data.db.backup

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import mdv.chess.app.data.db.characters.CatAssetEntity
import mdv.chess.app.data.db.characters.CatMemoryEntity
import mdv.chess.app.data.db.characters.CatPreferenceEntity
import mdv.chess.app.data.db.characters.CharacterEntity
import mdv.chess.app.data.db.core.GameEntity
import mdv.chess.app.data.db.core.OpeningEntity
import mdv.chess.app.data.db.core.PositionEntity
import mdv.chess.app.data.db.core.PositionStatEntity
import mdv.chess.app.data.db.core.RecentGameEntity
import mdv.chess.app.data.db.core.StatisticEntity

/**
 * Escrituras exclusivas de la restauración de respaldos SAF.
 *
 * No se expone a la UI ni a la capa CHARACTERS (que solo usa
 * `CoreReadOnlyPort`): solo `SafBackupService` la usa, dentro de una única
 * transacción y con `OnConflictStrategy.ABORT`, de modo que cualquier violación
 * de integridad revierte la restauración completa.
 */
@Dao
interface BackupRestoreDao {

    // ── Borrado (solo dentro de la transacción de restauración completa) ────
    @Query("DELETE FROM position_stats") fun clearPositionStats()
    @Query("DELETE FROM positions") fun clearPositions()
    @Query("DELETE FROM games") fun clearGames()
    @Query("DELETE FROM recent_games") fun clearRecentGames()
    @Query("DELETE FROM statistics") fun clearStatistics()
    @Query("DELETE FROM openings") fun clearOpenings()
    @Query("DELETE FROM cat_memory") fun clearCatMemory()
    @Query("DELETE FROM cat_preferences") fun clearCatPreferences()
    @Query("DELETE FROM cat_assets") fun clearCatAssets()
    @Query("DELETE FROM characters") fun clearCharacters()

    /** Restauración selectiva: solo los satélites de los personajes respaldados. */
    @Query("DELETE FROM cat_memory WHERE character_id IN (:characterIds)")
    fun clearCatMemoryOf(characterIds: List<String>)

    @Query("DELETE FROM cat_preferences WHERE character_id IN (:characterIds)")
    fun clearCatPreferencesOf(characterIds: List<String>)

    @Query("DELETE FROM cat_assets WHERE character_id IN (:characterIds)")
    fun clearCatAssetsOf(characterIds: List<String>)

    /**
     * Actualiza sin borrar: un `DELETE`/`REPLACE` dispararía `SET NULL` sobre
     * `games.character_id` en CORE. Devuelve las filas actualizadas.
     */
    @Query("UPDATE characters SET name = :name, created_at = :createdAt WHERE id = :id")
    fun updateCharacter(id: String, name: String, createdAt: Long): Int

    // ── Inserción exacta (ids explícitos, sin remapear) ──────────────────────
    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertCharacters(rows: List<CharacterEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertGames(rows: List<GameEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertRecentGames(rows: List<RecentGameEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertPositions(rows: List<PositionEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertPositionStats(rows: List<PositionStatEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertStatistics(rows: List<StatisticEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertOpenings(rows: List<OpeningEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertCatMemory(rows: List<CatMemoryEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertCatPreferences(rows: List<CatPreferenceEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertCatAssets(rows: List<CatAssetEntity>)
}
