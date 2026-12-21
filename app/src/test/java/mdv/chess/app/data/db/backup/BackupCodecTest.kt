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
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Códec JSON del respaldo: ida y vuelta y validación de integridad. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BackupCodecTest {

    private val epd = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -"

    private fun contents() = BackupContents(
        games = listOf(
            GameEntity(
                id = "g1",
                sourceKey = "mdvlib:g1",
                title = "Partida",
                kind = "PGN",
                content = "1. e4 e5 *\n",
                tags = "a|b",
                favorite = true,
                createdAt = 10L,
                characterId = "c1",
                hasProbe = true,
                probeTriggeredAtPly = 7,
            ),
        ),
        recentGames = listOf(RecentGameEntity("r1", "prefs:last_game", epd, "e2e4", "bot", null, 1L, 2L, 3L, 4L)),
        positions = listOf(PositionEntity(epd, epd, null, null, 5L)),
        positionStats = listOf(
            PositionStatEntity(1, epd, "e2e4", samples = 5, successes = 3, isProbe = false, updatedAt = 6L),
            PositionStatEntity(2, epd, "e2e4", samples = 1, successes = 0, isProbe = true, updatedAt = 7L),
        ),
        statistics = listOf(StatisticEntity("game:games", "game", "games", 3L, 8L)),
        openings = listOf(OpeningEntity(1, "C20", "King's Pawn", "e4 e5")),
        characters = listOf(CharacterEntity("c1", "Rulo", 9L)),
        catMemory = listOf(CatMemoryEntity(1, "c1", "clave", "valor", 9L)),
        catPreferences = listOf(CatPreferenceEntity(1, "c1", "clave", "valor", 9L)),
        catAssets = listOf(CatAssetEntity(1, "c1", "image", "cats/rulo.png", "CC0", 9L)),
    )

    private fun manifest(c: BackupContents, mode: BackupMode = BackupMode.FULL) = BackupManifest(
        roomSchemaVersion = 2,
        createdAt = 123L,
        mode = mode,
        appVersion = "v-test",
        counts = c.countsFor(mode),
    )

    private fun entries(c: BackupContents = contents(), mode: BackupMode = BackupMode.FULL): Map<String, ByteArray> =
        buildMap {
            put(BackupFiles.MANIFEST, BackupCodec.encodeManifest(manifest(c, mode)))
            putAll(BackupCodec.encodeTables(c, mode))
        }

    private fun expectFailure(entries: Map<String, ByteArray>): BackupException {
        try {
            val m = BackupCodec.decodeManifest(entries.getValue(BackupFiles.MANIFEST))
            BackupCodec.decodeTables(entries, m)
            fail("Debe rechazar el respaldo")
            error("inalcanzable")
        } catch (e: BackupException) {
            return e
        }
    }

    @Test
    fun `ida y vuelta completa`() {
        val original = contents()
        val decodedManifest = BackupCodec.decodeManifest(entries(original).getValue(BackupFiles.MANIFEST))
        val decoded = BackupCodec.decodeTables(entries(original), decodedManifest)
        assertEquals(original, decoded)
        assertEquals(original.countsFor(BackupMode.FULL), decodedManifest.counts)
        assertEquals(2, decodedManifest.roomSchemaVersion)
        assertEquals(BackupMode.FULL, decodedManifest.mode)
    }

    @Test
    fun `modo personajes solo incluye tablas de personajes`() {
        val original = contents()
        val files = entries(original, BackupMode.CHARACTERS)
        assertEquals(
            (setOf(BackupFiles.MANIFEST) + BackupFiles.CHARACTERS_TABLES),
            files.keys,
        )
        val m = BackupCodec.decodeManifest(files.getValue(BackupFiles.MANIFEST))
        val decoded = BackupCodec.decodeTables(files, m)
        assertEquals(original.characters, decoded.characters)
        assertTrue(decoded.games.isEmpty())
    }

    @Test
    fun `un respaldo selectivo no puede traer CORE`() {
        val files = entries(contents(), BackupMode.CHARACTERS) +
            (BackupFiles.GAMES to "[]".toByteArray())
        val error = expectFailure(files)
        assertTrue(error.message!!.contains("inesperadas"))
    }

    @Test
    fun `rechaza conteos que no coinciden`() {
        val c = contents()
        val m = manifest(c).copy(counts = manifest(c).counts + (BackupFiles.GAMES to 99))
        val files = mapOf(BackupFiles.MANIFEST to BackupCodec.encodeManifest(m)) +
            BackupCodec.encodeTables(c, BackupMode.FULL)
        assertTrue(expectFailure(files).message!!.contains("conteos"))
    }

    @Test
    fun `rechaza estadistica de posicion huerfana`() {
        val c = contents().copy(
            positionStats = listOf(
                PositionStatEntity(1, "8/8/8/8/8/8/8/8 w - -", "e2e4", 1, 1, false, 0L),
            ),
        )
        assertTrue(expectFailure(entries(c)).message!!.contains("huérfano"))
    }

    @Test
    fun `rechaza EPD invalido`() {
        val c = contents().copy(
            positions = listOf(PositionEntity("no es un fen", "no es un fen", null, null, 0L)),
            positionStats = emptyList(),
        )
        assertTrue(expectFailure(entries(c)).message!!.contains("EPD"))
    }

    @Test
    fun `rechaza claves duplicadas`() {
        val c = contents()
        val duplicated = c.copy(games = c.games + c.games.single().copy(sourceKey = "otra"))
        assertTrue(expectFailure(entries(duplicated)).message!!.contains("duplicada"))
    }

    @Test
    fun `rechaza id de estadistica incoherente`() {
        val c = contents().copy(
            statistics = listOf(StatisticEntity("foo", "game", "games", 1L, 0L)),
        )
        assertTrue(expectFailure(entries(c)).message!!.contains("incoherente"))
    }

    @Test
    fun `rechaza satelite de personaje huerfano`() {
        val c = contents().copy(catMemory = listOf(CatMemoryEntity(1, "no-existe", "k", "v", 0L)))
        assertTrue(expectFailure(entries(c)).message!!.contains("huérfano"))
    }

    @Test
    fun `un tipo inesperado se reporta como respaldo danado`() {
        val files = entries().toMutableMap()
        files[BackupFiles.GAMES] = (
            """[{"id":123,"source_key":1,"title":true,"kind":null,"content":[],"tags":{},""" +
                """"favorite":"no","created_at":"x","has_probe":[1]}]"""
            ).toByteArray()
        try {
            val m = BackupCodec.decodeManifest(files.getValue(BackupFiles.MANIFEST))
            BackupCodec.decodeTables(files, m)
            fail("Debe rechazar el JSON con tipos inesperados")
        } catch (e: BackupException) {
            assertTrue(e.message!!.contains("dañado"))
        }
    }

    @Test
    fun `rechaza version de formato desconocida`() {
        val json = JSONObject(
            String(BackupCodec.encodeManifest(manifest(contents())), Charsets.UTF_8),
        ).put("version", 99)
        try {
            BackupCodec.decodeManifest(json.toString().toByteArray())
            fail("Debe rechazar la versión")
        } catch (e: BackupException) {
            assertTrue(e.message!!.contains("Versión"))
        }
    }
}
