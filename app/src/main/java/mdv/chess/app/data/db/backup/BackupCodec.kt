package mdv.chess.app.data.db.backup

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
import mdv.chess.app.data.learning.CanonicalPosition
import org.json.JSONArray
import org.json.JSONObject

/** Archivos que incluye cada modo de respaldo. */
fun BackupMode.files(): List<String> =
    if (this == BackupMode.FULL) BackupFiles.ALL else BackupFiles.CHARACTERS_TABLES

/**
 * Serialización JSON de un respaldo (claves = nombres de columna de Room).
 *
 * El códec es puro salvo por `org.json` (incluido en Android); no toca disco,
 * `SharedPreferences` ni Room. Cualquier dato inválido lanza [BackupException]
 * antes de que se escriba nada.
 */
object BackupCodec {

    // ── Manifest ────────────────────────────────────────────────────────────

    fun encodeManifest(manifest: BackupManifest): ByteArray {
        val json = JSONObject()
            .put("format", manifest.format)
            .put("version", manifest.version)
            .put("room_schema_version", manifest.roomSchemaVersion)
            .put("created_at", manifest.createdAt)
            .put("mode", manifest.mode.wire)
            .put("app_version", manifest.appVersion)
            .put("counts", JSONObject().apply {
                manifest.counts.toSortedMap().forEach { (file, count) -> put(file, count) }
            })
        return json.toString().toByteArray(Charsets.UTF_8)
    }

    fun decodeManifest(bytes: ByteArray): BackupManifest {
        val json = parseObject(bytes, BackupFiles.MANIFEST)
        val format = json.optString("format", "")
        if (format != BACKUP_FORMAT) throw BackupException("Formato desconocido: $format")
        val version = json.optInt("version", -1)
        if (version != BACKUP_FORMAT_VERSION) {
            throw BackupException("Versión de respaldo no soportada: $version")
        }
        val mode = BackupMode.fromWire(json.optString("mode", ""))
            ?: throw BackupException("Modo de respaldo inválido")
        val countsJson = json.optJSONObject("counts") ?: throw BackupException("Falta counts en manifest")
        val counts = buildMap {
            countsJson.keys().forEach { file ->
                val count = countsJson.optInt(file, -1)
                if (count < 0) throw BackupException("Conteo inválido para $file")
                put(file, count)
            }
        }
        return BackupManifest(
            format = format,
            version = version,
            roomSchemaVersion = json.optInt("room_schema_version", -1).also {
                if (it < 1) throw BackupException("room_schema_version inválida")
            },
            createdAt = json.optLong("created_at", 0L),
            mode = mode,
            appVersion = json.optString("app_version", ""),
            counts = counts,
        )
    }

    // ── Tablas ─────────────────────────────────────────────────────────────

    fun encodeTables(contents: BackupContents, mode: BackupMode): Map<String, ByteArray> {
        val all = mapOf(
            BackupFiles.GAMES to contents.games.toJsonArray { it.toJson() },
            BackupFiles.RECENT_GAMES to contents.recentGames.toJsonArray { it.toJson() },
            BackupFiles.POSITIONS to contents.positions.toJsonArray { it.toJson() },
            BackupFiles.POSITION_STATS to contents.positionStats.toJsonArray { it.toJson() },
            BackupFiles.STATISTICS to contents.statistics.toJsonArray { it.toJson() },
            BackupFiles.OPENINGS to contents.openings.toJsonArray { it.toJson() },
            BackupFiles.CHARACTERS to contents.characters.toJsonArray { it.toJson() },
            BackupFiles.CAT_MEMORY to contents.catMemory.toJsonArray { it.toJson() },
            BackupFiles.CAT_PREFERENCES to contents.catPreferences.toJsonArray { it.toJson() },
            BackupFiles.CAT_ASSETS to contents.catAssets.toJsonArray { it.toJson() },
        )
        return mode.files().associateWith { file ->
            all.getValue(file).toString().toByteArray(Charsets.UTF_8)
        }
    }

    fun decodeTables(entries: Map<String, ByteArray>, manifest: BackupManifest): BackupContents =
        try {
            decodeTablesUnchecked(entries, manifest)
        } catch (e: BackupException) {
            throw e
        } catch (e: Exception) {
            // JSON con tipos inesperados, números fuera de rango, etc.
            throw BackupException("Respaldo dañado: ${e.message}", e)
        }

    private fun decodeTablesUnchecked(entries: Map<String, ByteArray>, manifest: BackupManifest): BackupContents {
        val expected = manifest.mode.files().toSet()
        val present = entries.keys - setOf(BackupFiles.MANIFEST, BackupFiles.CHECKSUMS)
        if (present != expected) {
            throw BackupException(
                "Entradas inesperadas o faltantes: sobran ${present - expected}, faltan ${expected - present}",
            )
        }
        fun array(file: String): JSONArray =
            entries[file]?.let { parseArray(it, file) } ?: JSONArray()

        val contents = BackupContents(
            games = array(BackupFiles.GAMES).mapObjects { it.toGame() },
            recentGames = array(BackupFiles.RECENT_GAMES).mapObjects { it.toRecentGame() },
            positions = array(BackupFiles.POSITIONS).mapObjects { it.toPosition() },
            positionStats = array(BackupFiles.POSITION_STATS).mapObjects { it.toPositionStat() },
            statistics = array(BackupFiles.STATISTICS).mapObjects { it.toStatistic() },
            openings = array(BackupFiles.OPENINGS).mapObjects { it.toOpening() },
            characters = array(BackupFiles.CHARACTERS).mapObjects { it.toCharacter() },
            catMemory = array(BackupFiles.CAT_MEMORY).mapObjects { it.toCatMemory() },
            catPreferences = array(BackupFiles.CAT_PREFERENCES).mapObjects { it.toCatPreference() },
            catAssets = array(BackupFiles.CAT_ASSETS).mapObjects { it.toCatAsset() },
        )
        val realCounts = contents.counts().filterKeys { it in expected }
        if (realCounts != manifest.counts) {
            throw BackupException("Los conteos del manifest no coinciden con el contenido")
        }
        validate(contents, manifest.mode)
        return contents
    }

    /** Integridad referencial y unicidad que Room también exigiría al insertar. */
    fun validate(contents: BackupContents, mode: BackupMode) {
        val positionIds = contents.positions.map { it.canonicalEpd }
        positionIds.forEach { epd ->
            if (runCatching { CanonicalPosition.epd(epd) }.getOrNull() != epd) {
                throw BackupException("EPD canónico inválido: $epd")
            }
        }
        requireUnique(positionIds, "positions.canonical_epd")
        requireUnique(contents.positionStats.map { "${it.canonicalEpd}|${it.moveSan}|${it.isProbe}" }, "position_stats")
        contents.positionStats.forEach {
            if (it.canonicalEpd !in positionIds) throw BackupException("position_stats huérfano: ${it.canonicalEpd}")
            if (it.samples < 0 || it.successes !in 0..it.samples) {
                throw BackupException("Contadores inválidos en position_stats: ${it.canonicalEpd}")
            }
        }

        requireUnique(contents.games.map { it.id }, "games.id")
        requireUnique(contents.games.map { it.sourceKey }, "games.source_key")
        requireUnique(contents.recentGames.map { it.id }, "recent_games.id")
        requireUnique(contents.recentGames.map { it.sourceKey }, "recent_games.source_key")
        requireUnique(contents.statistics.map { it.id }, "statistics.id")
        contents.statistics.forEach {
            if (it.id != "${it.namespace}:${it.statKey}") throw BackupException("statistics.id incoherente: ${it.id}")
        }

        val characterIds = contents.characters.map { it.id }
        requireUnique(characterIds, "characters.id")
        requireUnique(contents.characters.map { it.name }, "characters.name")
        contents.games.mapNotNull { it.characterId }.forEach {
            if (it !in characterIds) throw BackupException("games.character_id huérfano: $it")
        }
        contents.games.forEach {
            if (it.probeTriggeredAtPly != null && it.probeTriggeredAtPly < 0) {
                throw BackupException("probe_triggered_at_ply inválido en ${it.id}")
            }
        }
        (contents.catMemory.map { it.characterId } +
            contents.catPreferences.map { it.characterId } +
            contents.catAssets.map { it.characterId }).forEach {
            if (it !in characterIds) throw BackupException("Satélite de personaje huérfano: $it")
        }
        requireUnique(contents.catMemory.map { "${it.characterId}|${it.memoryKey}" }, "cat_memory")
        requireUnique(contents.catPreferences.map { "${it.characterId}|${it.prefKey}" }, "cat_preferences")
        requireUnique(contents.catAssets.map { "${it.characterId}|${it.kind}|${it.path}" }, "cat_assets")

        if (mode == BackupMode.CHARACTERS) {
            // Un respaldo selectivo no puede traer datos de CORE.
            val coreEmpty = contents.games.isEmpty() && contents.recentGames.isEmpty() &&
                contents.positions.isEmpty() && contents.positionStats.isEmpty() &&
                contents.statistics.isEmpty() && contents.openings.isEmpty()
            if (!coreEmpty) throw BackupException("Un respaldo selectivo no debe contener CORE")
        }
    }

    private fun requireUnique(values: List<String>, what: String) {
        if (values.size != values.toSet().size) throw BackupException("Clave duplicada en $what")
    }

    private fun parseObject(bytes: ByteArray, file: String): JSONObject = try {
        JSONObject(String(bytes, Charsets.UTF_8))
    } catch (e: Exception) {
        throw BackupException("JSON inválido en $file", e)
    }

    private fun parseArray(bytes: ByteArray, file: String): JSONArray = try {
        JSONArray(String(bytes, Charsets.UTF_8))
    } catch (e: Exception) {
        throw BackupException("JSON inválido en $file", e)
    }
}

// ── Helpers JSON ────────────────────────────────────────────────────────────

private fun JSONObject.putNullable(name: String, value: Any?): JSONObject =
    put(name, value ?: JSONObject.NULL)

private fun JSONObject.stringOrNull(name: String): String? =
    if (isNull(name)) null else getString(name)

private fun JSONObject.longOrNull(name: String): Long? =
    if (isNull(name)) null else getLong(name)

private fun JSONObject.intOrNull(name: String): Int? =
    if (isNull(name)) null else getInt(name)

private fun <T> List<T>.toJsonArray(map: (T) -> JSONObject): JSONArray =
    JSONArray().also { array -> forEach { array.put(map(it)) } }

private fun <T> JSONArray.mapObjects(map: (JSONObject) -> T): List<T> =
    (0 until length()).map { map(getJSONObject(it)) }

// ── Entidades ↔ JSON (claves = columnas Room) ──────────────────────────────

private fun GameEntity.toJson(): JSONObject = JSONObject()
    .put("id", id)
    .put("source_key", sourceKey)
    .put("title", title)
    .put("kind", kind)
    .put("content", content)
    .put("tags", tags)
    .put("favorite", favorite)
    .put("created_at", createdAt)
    .putNullable("character_id", characterId)
    .put("has_probe", hasProbe)
    .putNullable("probe_triggered_at_ply", probeTriggeredAtPly)

private fun JSONObject.toGame(): GameEntity = GameEntity(
    id = getString("id"),
    sourceKey = getString("source_key"),
    title = getString("title"),
    kind = getString("kind"),
    content = getString("content"),
    tags = getString("tags"),
    favorite = getBoolean("favorite"),
    createdAt = getLong("created_at"),
    characterId = stringOrNull("character_id"),
    hasProbe = getBoolean("has_probe"),
    probeTriggeredAtPly = intOrNull("probe_triggered_at_ply"),
)

private fun RecentGameEntity.toJson(): JSONObject = JSONObject()
    .put("id", id)
    .put("source_key", sourceKey)
    .put("fen", fen)
    .put("moves", moves)
    .put("mode", mode)
    .putNullable("result", result)
    .put("saved_at", savedAt)
    .put("white_ms", whiteMs)
    .put("black_ms", blackMs)
    .put("increment_ms", incrementMs)

private fun JSONObject.toRecentGame(): RecentGameEntity = RecentGameEntity(
    id = getString("id"),
    sourceKey = getString("source_key"),
    fen = getString("fen"),
    moves = getString("moves"),
    mode = getString("mode"),
    result = stringOrNull("result"),
    savedAt = getLong("saved_at"),
    whiteMs = getLong("white_ms"),
    blackMs = getLong("black_ms"),
    incrementMs = getLong("increment_ms"),
)

private fun PositionEntity.toJson(): JSONObject = JSONObject()
    .put("canonical_epd", canonicalEpd)
    .put("fen", fen)
    .putNullable("zobrist_hash", zobristHash)
    .putNullable("zobrist_version", zobristVersion)
    .put("created_at", createdAt)

private fun JSONObject.toPosition(): PositionEntity = PositionEntity(
    canonicalEpd = getString("canonical_epd"),
    fen = getString("fen"),
    zobristHash = longOrNull("zobrist_hash"),
    zobristVersion = intOrNull("zobrist_version"),
    createdAt = getLong("created_at"),
)

private fun PositionStatEntity.toJson(): JSONObject = JSONObject()
    .put("id", id)
    .put("canonical_epd", canonicalEpd)
    .put("move_san", moveSan)
    .put("samples", samples)
    .put("successes", successes)
    .put("is_probe", isProbe)
    .put("updated_at", updatedAt)

private fun JSONObject.toPositionStat(): PositionStatEntity = PositionStatEntity(
    id = getLong("id"),
    canonicalEpd = getString("canonical_epd"),
    moveSan = getString("move_san"),
    samples = getInt("samples"),
    successes = getInt("successes"),
    isProbe = getBoolean("is_probe"),
    updatedAt = getLong("updated_at"),
)

private fun StatisticEntity.toJson(): JSONObject = JSONObject()
    .put("id", id)
    .put("namespace", namespace)
    .put("stat_key", statKey)
    .put("value", value)
    .put("updated_at", updatedAt)

private fun JSONObject.toStatistic(): StatisticEntity = StatisticEntity(
    id = getString("id"),
    namespace = getString("namespace"),
    statKey = getString("stat_key"),
    value = getLong("value"),
    updatedAt = getLong("updated_at"),
)

private fun OpeningEntity.toJson(): JSONObject = JSONObject()
    .put("id", id)
    .put("eco", eco)
    .put("name", name)
    .put("moves", moves)

private fun JSONObject.toOpening(): OpeningEntity = OpeningEntity(
    id = getLong("id"),
    eco = getString("eco"),
    name = getString("name"),
    moves = getString("moves"),
)

private fun CharacterEntity.toJson(): JSONObject = JSONObject()
    .put("id", id)
    .put("name", name)
    .put("created_at", createdAt)

private fun JSONObject.toCharacter(): CharacterEntity = CharacterEntity(
    id = getString("id"),
    name = getString("name"),
    createdAt = getLong("created_at"),
)

private fun CatMemoryEntity.toJson(): JSONObject = JSONObject()
    .put("id", id)
    .put("character_id", characterId)
    .put("memory_key", memoryKey)
    .put("value", value)
    .put("updated_at", updatedAt)

private fun JSONObject.toCatMemory(): CatMemoryEntity = CatMemoryEntity(
    id = getLong("id"),
    characterId = getString("character_id"),
    memoryKey = getString("memory_key"),
    value = getString("value"),
    updatedAt = getLong("updated_at"),
)

private fun CatPreferenceEntity.toJson(): JSONObject = JSONObject()
    .put("id", id)
    .put("character_id", characterId)
    .put("pref_key", prefKey)
    .put("value", value)
    .put("updated_at", updatedAt)

private fun JSONObject.toCatPreference(): CatPreferenceEntity = CatPreferenceEntity(
    id = getLong("id"),
    characterId = getString("character_id"),
    prefKey = getString("pref_key"),
    value = getString("value"),
    updatedAt = getLong("updated_at"),
)

private fun CatAssetEntity.toJson(): JSONObject = JSONObject()
    .put("id", id)
    .put("character_id", characterId)
    .put("kind", kind)
    .put("path", path)
    .put("license", license)
    .put("created_at", createdAt)

private fun JSONObject.toCatAsset(): CatAssetEntity = CatAssetEntity(
    id = getLong("id"),
    characterId = getString("character_id"),
    kind = getString("kind"),
    path = getString("path"),
    license = getString("license"),
    createdAt = getLong("created_at"),
)
