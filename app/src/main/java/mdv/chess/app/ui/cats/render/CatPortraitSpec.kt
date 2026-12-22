package mdv.chess.app.ui.cats.render

import mdv.chess.app.data.characters.CatRoster
import mdv.chess.app.ui.cats.character.CatPersonalities
import mdv.chess.app.ui.cats.character.PersonalityArchetype
import mdv.chess.app.ui.cats.model.CatMarking

/**
 * Nivel de detalle del retrato. Se deriva del **tamaño de dibujo**, nunca del
 * tier: LOW conserva la identidad del gato; lo que se apaga en LOW son las
 * partículas y los eventos.
 */
enum class PortraitDetail {
    COMPACT,
    STANDARD,
    FULLSCREEN,
    ;

    val showWhiskers: Boolean get() = this != COMPACT
    val showSecondIrisTone: Boolean get() = this != COMPACT
    val showFurTufts: Boolean get() = this != COMPACT
}

fun portraitDetailFor(sizeDp: Float): PortraitDetail = when {
    sizeDp < 80f -> PortraitDetail.COMPACT
    sizeDp < 200f -> PortraitDetail.STANDARD
    else -> PortraitDetail.FULLSCREEN
}

/** Estado del ojo a partir de la abertura 0..1. */
fun eyeStateFor(open: Float): mdv.chess.app.ui.cats.character.CatEyeState =
    when {
        open > 0.7f -> mdv.chess.app.ui.cats.character.CatEyeState.OPEN
        open > 0.25f -> mdv.chess.app.ui.cats.character.CatEyeState.HALF
        else -> mdv.chess.app.ui.cats.character.CatEyeState.CLOSED
    }

/** Una marca concreta: primitiva + posición + escala + tono (0 sombra, 1 luz). */
data class MarkingSpec(
    val primitive: CatMarking,
    val x: Float,
    val y: Float,
    val scale: Float,
    val tone: Int = 0,
) {
    init {
        require(scale > 0f) { "scale debe ser > 0" }
        require(tone in 0..1) { "tone debe ser 0 o 1" }
    }

    /** Firma única para comprobar que cada gato tiene una combinación distinta. */
    val signature: String get() = "$primitive:$x:$y:$scale:$tone"
}

/** La postura cambia la silueta: no es solo una cara distinta. */
data class CatPoseSpec(
    val headTiltBase: Float,
    val earBase: Float,
    val eyeOpenBias: Float,
    val bodySquash: Float,
    val tailCurve: Float,
)

/**
 * Especificación inmutable de un retrato.
 *
 * `pathCount` es conservador: cuenta los paths fijos del retrato más una
 * operación por marca. El límite del brief es 40.
 */
data class CatPortraitSpec(
    val catId: String,
    val palette: CatPalette,
    val markings: List<MarkingSpec>,
    val pose: CatPoseSpec,
) {
    val pathCount: Int get() = FixedPathCount + markings.size

    companion object {
        /**
         * Nombres de los paths fijos del retrato. El conteo se deriva de aquí,
         * no de un número escrito a mano: head, chest, 2 orejas, 2 interiores,
         * nariz, 2 mejillas, ruff, bloom y parche de oreja.
         */
        val FixedPathNames: List<String> = listOf(
            "head", "chest", "earLeft", "earRight", "innerEarLeft", "innerEarRight",
            "nose", "cheekLeft", "cheekRight", "ruff", "bloom", "patchEar",
        )
        val FixedPathCount: Int get() = FixedPathNames.size
        const val MAX_PATH_COUNT = 40
    }
}

/** Los 11 retratos: datos, no código por gato. */
object CatPortraitSpecs {

    val byId: Map<String, CatPortraitSpec> = CatRoster.all.associate { cat ->
        cat.id to CatPortraitSpec(
            catId = cat.id,
            palette = CatPalettes.of(cat.id),
            markings = markingsFor(cat.id),
            pose = poseFor(CatPersonalities.archetypeOf(cat.id)),
        )
    }

    fun of(catId: String): CatPortraitSpec =
        byId[catId] ?: error("Gato sin especificación de retrato: $catId")

    fun poseFor(archetype: PersonalityArchetype): CatPoseSpec = when (archetype) {
        PersonalityArchetype.ENERGETIC -> CatPoseSpec(0.6f, 2f, 0.05f, -0.01f, 1.2f)
        PersonalityArchetype.CURIOUS -> CatPoseSpec(1.5f, 1f, 0f, 0f, 0.8f)
        PersonalityArchetype.CALM -> CatPoseSpec(-0.4f, -1.5f, -0.15f, 0.01f, 1.4f)
        PersonalityArchetype.SLEEPY -> CatPoseSpec(-0.8f, -3f, -0.35f, 0.02f, 1.6f)
    }

    /** Combinaciones únicas por gato; algunas comparten primitiva con otros parámetros. */
    private fun markingsFor(catId: String): List<MarkingSpec> = when (catId) {
        "rulo" -> listOf(
            MarkingSpec(CatMarking.TABBY, x = 50f, y = 20f, scale = 1f),
            MarkingSpec(CatMarking.TABBY, x = 22f, y = 45f, scale = 0.5f),
        )
        "chismoso" -> listOf(
            MarkingSpec(CatMarking.TABBY, x = 50f, y = 18f, scale = 0.9f),
            MarkingSpec(CatMarking.MASK, x = 50f, y = 40f, scale = 0.7f),
        )
        "noctis" -> listOf(MarkingSpec(CatMarking.MASK, x = 50f, y = 41f, scale = 1f))
        "cheto" -> listOf(MarkingSpec(CatMarking.PATCH, x = 60f, y = 34f, scale = 1f))
        "tamal" -> listOf(
            MarkingSpec(CatMarking.SPOTTED, x = 50f, y = 36f, scale = 0.6f),
            MarkingSpec(CatMarking.PLAIN, x = 50f, y = 50f, scale = 1f, tone = 1),
        )
        "rubico" -> listOf(
            MarkingSpec(CatMarking.PATCH, x = 58f, y = 33f, scale = 1.1f),
            MarkingSpec(CatMarking.PATCH, x = 30f, y = 55f, scale = 0.5f, tone = 1),
        )
        "tostada" -> listOf(MarkingSpec(CatMarking.TABBY, x = 50f, y = 22f, scale = 0.8f))
        "copito" -> listOf(MarkingSpec(CatMarking.PLAIN, x = 50f, y = 50f, scale = 1f, tone = 1))
        "turbo" -> listOf(
            MarkingSpec(CatMarking.TABBY, x = 50f, y = 19f, scale = 1.1f),
            MarkingSpec(CatMarking.TABBY, x = 76f, y = 44f, scale = 0.6f),
        )
        "sardina" -> listOf(MarkingSpec(CatMarking.SPOTTED, x = 50f, y = 38f, scale = 1f))
        "mopa" -> listOf(MarkingSpec(CatMarking.CALICO, x = 50f, y = 42f, scale = 1f))
        else -> listOf(MarkingSpec(CatMarking.PLAIN, x = 50f, y = 50f, scale = 1f))
    }
}
