package mdv.chess.app.engine.audit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BlindSpotClustererTest {

    private fun anomaly(features: Set<String>, depth: Int = 5) = HorizonAnomaly(
        depth = depth,
        previousCp = 0,
        currentCp = 0,
        deltaCp = 0,
        kind = AnomalyKind.SCORE_JUMP,
        features = features,
    )

    private fun spot(features: Set<String>, epd: String? = null) = anomaly(features).toBlindSpot(epd)

    @Test
    fun `rasgos identicos son variante de la misma familia`() {
        val clusterer = BlindSpotClusterer()
        val (families, first) = clusterer.add(spot(setOf("a", "b", "c")), emptyList())
        assertTrue(first is ClusterDecision.NewFamily)

        val (updated, second) = clusterer.add(spot(setOf("a", "b", "c")), families)
        assertTrue(second is ClusterDecision.VariantOf)
        assertEquals(1.0, (second as ClusterDecision.VariantOf).similarity, 0.0001)
        assertEquals(1, updated.size)
        assertEquals(2, updated.single().members.size)
    }

    @Test
    fun `rasgos disjuntos abren familia nueva`() {
        val clusterer = BlindSpotClusterer()
        val (families, _) = clusterer.add(spot(setOf("a", "b")), emptyList())
        val (updated, decision) = clusterer.add(spot(setOf("x", "y")), families)
        assertTrue(decision is ClusterDecision.NewFamily)
        assertEquals(2, updated.size)
    }

    @Test
    fun `el umbral decide entre variante y familia`() {
        // Jaccard({a,b,c}, {a,b,d}) = 2/4 = 0.5
        val base = listOf(
            BlindSpotFamily(
                id = "f",
                representative = setOf("a", "b", "c"),
                members = listOf(spot(setOf("a", "b", "c"))),
            ),
        )
        assertTrue(BlindSpotClusterer(0.5).decide(spot(setOf("a", "b", "d")), base) is ClusterDecision.VariantOf)
        assertTrue(BlindSpotClusterer(0.51).decide(spot(setOf("a", "b", "d")), base) is ClusterDecision.NewFamily)
    }

    @Test
    fun `la identidad de familia es estable sin importar el orden`() {
        val clusterer = BlindSpotClusterer()
        assertEquals(clusterer.familyId(setOf("b", "a")), clusterer.familyId(setOf("a", "b")))
        assertNotEquals(clusterer.familyId(setOf("a")), clusterer.familyId(setOf("b")))
    }

    @Test
    fun `el id del punto ciego distingue posiciones y es estable`() {
        val a = anomaly(setOf("x")).toBlindSpot("epd1").id
        val b = anomaly(setOf("x")).toBlindSpot("epd2").id
        val c = anomaly(setOf("x")).toBlindSpot("epd1").id
        assertNotEquals(a, b)
        assertEquals(a, c)
    }

    @Test
    fun `la similitud es simetrica y acotada`() {
        val clusterer = BlindSpotClusterer()
        val a = setOf("a", "b", "c")
        val b = setOf("b", "c", "d", "e")
        assertEquals(clusterer.similarity(a, b), clusterer.similarity(b, a), 0.0)
        assertTrue(clusterer.similarity(a, b) in 0.0..1.0)
        assertEquals(1.0, clusterer.similarity(emptySet(), emptySet()), 0.0)
        assertEquals(0.0, clusterer.similarity(emptySet(), a), 0.0)
    }
}
