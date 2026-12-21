package mdv.chess.app.engine.audit

import mdv.chess.app.engine.hybrid.EcosystemDefaults
import java.security.MessageDigest

/** Punto ciego capturado con identidad estable y rasgos comparables. */
data class BlindSpot(
    val id: String,
    val anomaly: HorizonAnomaly,
    val epd: String? = null,
) {
    val features: Set<String> get() = anomaly.features
}

/** Familia de puntos ciegos parecidos: una "especie" de error. */
data class BlindSpotFamily(
    val id: String,
    /** Rasgos del primer miembro: referencia determinista de la familia. */
    val representative: Set<String>,
    val members: List<BlindSpot>,
)

sealed interface ClusterDecision {
    data class NewFamily(val family: BlindSpotFamily) : ClusterDecision
    data class VariantOf(val familyId: String, val similarity: Double) : ClusterDecision
}

/**
 * Agrupa puntos ciegos por similitud de rasgos (Jaccard), sin clasificación
 * manual: el único parámetro es el umbral (`DEFAULT_TUNABLE`). Una familia se
 * identifica por el hash estable de los rasgos de su primer miembro.
 */
class BlindSpotClusterer(
    private val threshold: Double = EcosystemDefaults.BLIND_SPOT_SIMILARITY_THRESHOLD,
) {
    init {
        require(threshold in 0.0..1.0) { "Umbral inválido: $threshold" }
    }

    fun similarity(a: Set<String>, b: Set<String>): Double {
        if (a.isEmpty() && b.isEmpty()) return 1.0
        val intersection = a.count { it in b }
        val union = a.size + b.size - intersection
        return if (union == 0) 1.0 else intersection.toDouble() / union
    }

    /** Decide si [spot] abre familia nueva o es variante de una existente. */
    fun decide(spot: BlindSpot, families: List<BlindSpotFamily>): ClusterDecision {
        val best = families
            .map { it to similarity(spot.features, it.representative) }
            .maxByOrNull { it.second }
        return if (best != null && best.second >= threshold) {
            ClusterDecision.VariantOf(best.first.id, best.second)
        } else {
            ClusterDecision.NewFamily(
                BlindSpotFamily(
                    id = familyId(spot.features),
                    representative = spot.features,
                    members = listOf(spot),
                ),
            )
        }
    }

    /** Aplica la decisión y devuelve la colección nueva (inmutable). */
    fun add(
        spot: BlindSpot,
        families: List<BlindSpotFamily>,
    ): Pair<List<BlindSpotFamily>, ClusterDecision> =
        when (val decision = decide(spot, families)) {
            is ClusterDecision.NewFamily -> (families + decision.family) to decision
            is ClusterDecision.VariantOf -> families.map { family ->
                if (family.id == decision.familyId) {
                    family.copy(members = family.members + spot)
                } else {
                    family
                }
            } to decision
        }

    /** Id determinista: mismos rasgos iniciales → misma familia, en cualquier orden. */
    fun familyId(features: Set<String>): String =
        "family-" + shortHash(features.sorted().joinToString("|"))
}

/** Convierte una anomalía en punto ciego con id estable (posición incluida). */
fun HorizonAnomaly.toBlindSpot(epd: String? = null): BlindSpot {
    val identity = listOf(epd ?: "-", depth, kind.name, features.sorted().joinToString(","))
        .joinToString("|")
    return BlindSpot(id = "spot-" + shortHash(identity), anomaly = this, epd = epd)
}

private fun shortHash(text: String, length: Int = 10): String =
    MessageDigest.getInstance("SHA-256")
        .digest(text.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }
        .take(length)
