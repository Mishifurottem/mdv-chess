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

    @Query("SELECT * FROM cat_preferences WHERE character_id = :characterId ORDER BY pref_key")
    fun preferences(characterId: String): List<CatPreferenceEntity>

    @Query("SELECT * FROM cat_assets WHERE character_id = :characterId ORDER BY kind, path")
    fun assets(characterId: String): List<CatAssetEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertCharacter(character: CharacterEntity): Long
}
