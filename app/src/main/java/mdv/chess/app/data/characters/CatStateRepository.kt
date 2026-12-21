package mdv.chess.app.data.characters

import mdv.chess.app.data.db.characters.CatMemoryEntity
import mdv.chess.app.data.db.characters.CatPreferenceEntity
import mdv.chess.app.data.db.characters.CharacterDao
import mdv.chess.app.data.db.characters.CharacterEntity

/**
 * Persistencia del estado felino en el dominio CHARACTERS.
 *
 * Solo escribe sus propias tablas (`characters`, `cat_preferences`,
 * `cat_memory`): no tiene acceso a CORE. Si un personaje se borra, sus
 * satélites caen por CASCADE, pero ninguna partida de CORE se borra
 * (`games.character_id` pasa a NULL).
 */
class CatStateRepository(
    private val dao: CharacterDao,
    private val now: () -> Long = System::currentTimeMillis,
) {

    /** Crea los 11 gatos base si faltan y siembra perillas/emoción iniciales. */
    fun ensureRoster(roster: List<CatProfile> = CatRoster.all): Int {
        var created = 0
        roster.forEach { cat ->
            val at = now()
            if (dao.character(cat.id) == null) {
                if (dao.insertCharacter(CharacterEntity(cat.id, cat.name, at)) == -1L) {
                    // Choque de nombre único (u otro): no sembrar satélites huérfanos.
                    return@forEach
                }
                created++
            }
            seedKnobs(cat, at)
            if (dao.preference(cat.id, KEY_EMOTION) == null) {
                dao.upsertPreference(
                    CatPreferenceEntity(
                        characterId = cat.id,
                        prefKey = KEY_EMOTION,
                        value = cat.baseEmotion.wire,
                        updatedAt = at,
                    ),
                )
            }
        }
        return created
    }

    private fun seedKnobs(cat: CatProfile, at: Long) {
        knobsOf(cat).forEach { (knob, value) ->
            if (dao.preference(cat.id, knobKey(knob)) == null) {
                dao.upsertPreference(
                    CatPreferenceEntity(
                        characterId = cat.id,
                        prefKey = knobKey(knob),
                        value = value.toString(),
                        updatedAt = at,
                    ),
                )
            }
        }
    }

    /** Perillas actuales del gato (persistidas; si faltan, las del roster). */
    fun knobs(catId: String): CatKnobs {
        val cat = CatRoster.byId(catId) ?: error("Gato desconocido: $catId")
        fun read(knob: String, fallback: Int): Int =
            dao.preference(catId, knobKey(knob))?.value?.toIntOrNull()?.coerceIn(0, 100) ?: fallback
        val base = knobsOf(cat)
        return CatKnobs(
            aggression = read("aggression", base.getValue("aggression")),
            precision = read("precision", base.getValue("precision")),
            patience = read("patience", base.getValue("patience")),
            playfulness = read("playfulness", base.getValue("playfulness")),
            empathy = read("empathy", base.getValue("empathy")),
        )
    }

    fun setKnob(catId: String, knob: String, value: Int) {
        require(knob in KNOBS) { "Perilla desconocida: $knob" }
        require(value in 0..100) { "Perilla fuera de 0..100" }
        if (dao.character(catId) == null) return // defensivo: nunca una FK huérfana
        dao.upsertPreference(
            CatPreferenceEntity(
                characterId = catId,
                prefKey = knobKey(knob),
                value = value.toString(),
                updatedAt = now(),
            ),
        )
    }

    fun emotion(catId: String): CatEmotion {
        val wire = dao.preference(catId, KEY_EMOTION)?.value
        return CatEmotion.fromWire(wire ?: "") ?: CatRoster.byId(catId)?.baseEmotion ?: CatEmotion.CALM
    }

    fun setEmotion(catId: String, emotion: CatEmotion) {
        if (dao.character(catId) == null) return
        dao.upsertPreference(
            CatPreferenceEntity(
                characterId = catId,
                prefKey = KEY_EMOTION,
                value = emotion.wire,
                updatedAt = now(),
            ),
        )
    }

    /** Aplica un evento al ánimo actual y lo persiste. */
    fun applyEvent(catId: String, event: CatEvent): CatEmotion {
        val nextEmotion = EmotionEngine.next(emotion(catId), event)
        setEmotion(catId, nextEmotion)
        return nextEmotion
    }

    fun remember(catId: String, key: String, value: String) {
        if (dao.character(catId) == null) return
        dao.upsertMemory(
            CatMemoryEntity(
                characterId = catId,
                memoryKey = key,
                value = value,
                updatedAt = now(),
            ),
        )
    }

    fun recall(catId: String, key: String): String? = dao.memoryItem(catId, key)?.value

    private fun knobsOf(cat: CatProfile): Map<String, Int> = mapOf(
        "aggression" to cat.knobs.aggression,
        "precision" to cat.knobs.precision,
        "patience" to cat.knobs.patience,
        "playfulness" to cat.knobs.playfulness,
        "empathy" to cat.knobs.empathy,
    )

    private fun knobKey(knob: String) = "knob:$knob"

    companion object {
        const val KEY_EMOTION = "emotion"
        val KNOBS = listOf("aggression", "precision", "patience", "playfulness", "empathy")
    }
}
