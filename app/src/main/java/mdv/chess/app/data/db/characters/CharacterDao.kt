package mdv.chess.app.data.db.characters

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/** Lectura de personajes y satélites; las escrituras se añadirán en el Sprint 3. */
@Dao
interface CharacterDao {

    @Query("SELECT * FROM characters ORDER BY name")
    fun characters(): List<CharacterEntity>

    @Query("SELECT * FROM characters WHERE id = :id")
    fun character(id: String): CharacterEntity?

    @Query("SELECT * FROM cat_memory WHERE character_id = :characterId ORDER BY memory_key")
    fun memory(characterId: String): List<CatMemoryEntity>

    @Query("SELECT * FROM cat_memory ORDER BY character_id, memory_key")
    fun allMemory(): List<CatMemoryEntity>

    @Query("SELECT * FROM cat_preferences WHERE character_id = :characterId ORDER BY pref_key")
    fun preferences(characterId: String): List<CatPreferenceEntity>

    @Query("SELECT * FROM cat_preferences ORDER BY character_id, pref_key")
    fun allPreferences(): List<CatPreferenceEntity>

    @Query("SELECT * FROM cat_assets WHERE character_id = :characterId ORDER BY kind, path")
    fun assets(characterId: String): List<CatAssetEntity>

    @Query("SELECT * FROM cat_assets ORDER BY character_id, kind, path")
    fun allAssets(): List<CatAssetEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertCharacter(character: CharacterEntity): Long

    // Escrituras limitadas a las tablas satélite del propio dominio CHARACTERS.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertMemory(row: CatMemoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertPreference(row: CatPreferenceEntity): Long

    @Query("SELECT * FROM cat_memory WHERE character_id = :characterId AND memory_key = :key")
    fun memoryItem(characterId: String, key: String): CatMemoryEntity?

    @Query("SELECT * FROM cat_preferences WHERE character_id = :characterId AND pref_key = :key")
    fun preference(characterId: String, key: String): CatPreferenceEntity?
}
