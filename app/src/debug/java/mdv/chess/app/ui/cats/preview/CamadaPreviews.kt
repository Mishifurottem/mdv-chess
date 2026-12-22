package mdv.chess.app.ui.cats.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mdv.chess.app.data.characters.CatEmotion
import mdv.chess.app.data.characters.CatRoster
import mdv.chess.app.data.learning.PlayerPatterns
import mdv.chess.app.ui.cats.character.BehaviorKind
import mdv.chess.app.ui.cats.character.CamadaBehavior
import mdv.chess.app.ui.cats.character.CamadaRevealTimeline
import mdv.chess.app.ui.cats.character.CatPersonalities
import mdv.chess.app.ui.cats.character.PersonalityArchetype
import mdv.chess.app.ui.cats.character.RevealBeat
import mdv.chess.app.ui.cats.logic.CamadaMotion
import mdv.chess.app.ui.cats.logic.CamadaPatternLink
import mdv.chess.app.ui.cats.logic.CamadaPerformance
import mdv.chess.app.ui.cats.model.CamadaBudget
import mdv.chess.app.ui.cats.model.CamadaLayer
import mdv.chess.app.ui.cats.model.CamadaPerformanceTier
import mdv.chess.app.ui.cats.render.CamadaPrototypeScreen
import mdv.chess.app.ui.cats.render.CatPortraitCanvas
import mdv.chess.app.ui.cats.render.CatRevealCard
import mdv.chess.app.ui.cats.render.CatTeaserCard
import mdv.chess.app.ui.cats.render.SealedCatCard
import mdv.chess.app.ui.theme.GlobalThemeId
import mdv.chess.app.ui.theme.MdvTheme

private fun budget(
    tier: CamadaPerformanceTier = CamadaPerformanceTier.MID,
    sdk: Int = 31,
): CamadaBudget = CamadaPerformance.budgetFor(tier, sdk, isLowRam = tier == CamadaPerformanceTier.LOW)

private val neutralSpotlight = CamadaPatternLink.spotlight(PlayerPatterns(), CatRoster.RULO)

@Composable
private fun PreviewShell(content: @Composable () -> Unit) {
    MdvTheme(globalThemeId = GlobalThemeId.BOTANICAL) { content() }
}

@Composable
private fun CharacterCard(
    catId: String,
    revealMs: Long,
    idleTimeMs: Long = 12_000,
    animationBudget: CamadaBudget = budget(CamadaPerformanceTier.HIGH, 36),
    width: Dp = 190.dp,
) {
    val cat = CatRoster.byId(catId) ?: CatRoster.RULO
    CatRevealCard(
        cat = cat,
        emotion = cat.baseEmotion,
        spotlight = neutralSpotlight,
        budget = animationBudget,
        animate = false,
        previewProgress = (revealMs.toFloat() / CamadaRevealTimeline.TOTAL_MS).coerceIn(0f, 1f),
        previewTimeMs = idleTimeMs,
        modifier = Modifier.width(width),
    )
}

@Composable
private fun BeatPreviewCard(beat: RevealBeat) {
    val window = CamadaRevealTimeline.window(beat)
    CharacterCard("rulo", revealMs = ((window.startMs + window.endMs) / 2).toLong())
}

// ---- Pantalla completa -----------------------------------------------------

@Preview(name = "Camada · botánico", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun CamadaBotanicalPreview() {
    MdvTheme(globalThemeId = GlobalThemeId.BOTANICAL) {
        CamadaPrototypeScreen(initialGames = 6, initialIntroduced = 3)
    }
}

@Preview(name = "Camada · oscuro", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun CamadaDarkPreview() {
    MdvTheme(globalThemeId = GlobalThemeId.DARK_CLASSIC) {
        CamadaPrototypeScreen(initialGames = 9, initialIntroduced = 5)
    }
}

@Preview(name = "Camada · gama baja API 26", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun CamadaLowTierPreview() {
    MdvTheme(globalThemeId = GlobalThemeId.BOTANICAL) {
        CamadaPrototypeScreen(
            initialGames = 4,
            initialIntroduced = 3,
            tierOverride = CamadaPerformanceTier.LOW,
            sdkOverride = 26,
        )
    }
}

@Preview(name = "Camada · movimiento reducido", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun CamadaReducedMotionPreview() {
    MdvTheme(globalThemeId = GlobalThemeId.BOTANICAL) {
        CamadaPrototypeScreen(
            initialGames = 6,
            initialIntroduced = 3,
            initialReducedMotion = true,
        )
    }
}

@Preview(name = "Camada · fuente grande", widthDp = 390, heightDp = 844, fontScale = 1.3f, showBackground = true)
@Composable
private fun CamadaLargeFontPreview() {
    MdvTheme(globalThemeId = GlobalThemeId.BOTANICAL) {
        CamadaPrototypeScreen(initialGames = 6, initialIntroduced = 3)
    }
}

// ---- Scrubber temporal -----------------------------------------------------

@Preview(name = "Character · scrubber", widthDp = 430, heightDp = 560, showBackground = true)
@Composable
private fun CharacterScrubberPreview() {
    PreviewShell {
        Column(
            Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(120L, 350L, 550L, 645L, 750L, 760L, 1000L, 1300L).chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { ms ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CharacterCard("rulo", revealMs = ms, width = 190.dp)
                            Text("$ms ms", fontSize = 9.sp)
                        }
                    }
                }
            }
        }
    }
}

// ---- Beats: un preview nombrado por punto medio ----------------------------

@Preview(name = "Beat · presencia 75", widthDp = 220, heightDp = 260, showBackground = true)
@Composable
private fun BeatPresencePreview() {
    PreviewShell { BeatPreviewCard(RevealBeat.PRESENCE) }
}

@Preview(name = "Beat · trazo 275", widthDp = 220, heightDp = 260, showBackground = true)
@Composable
private fun BeatInkPreview() {
    PreviewShell { BeatPreviewCard(RevealBeat.INK) }
}

@Preview(name = "Beat · bloom 525", widthDp = 220, heightDp = 260, showBackground = true)
@Composable
private fun BeatBloomPreview() {
    PreviewShell { BeatPreviewCard(RevealBeat.BLOOM) }
}

@Preview(name = "Beat · anticipacion 645", widthDp = 220, heightDp = 260, showBackground = true)
@Composable
private fun BeatAnticipationPreview() {
    PreviewShell { BeatPreviewCard(RevealBeat.ANTICIPATION) }
}

@Preview(name = "Beat · chrome 750", widthDp = 220, heightDp = 260, showBackground = true)
@Composable
private fun BeatChromePreview() {
    PreviewShell { BeatPreviewCard(RevealBeat.CHROME) }
}

@Preview(name = "Beat · pop 760", widthDp = 220, heightDp = 260, showBackground = true)
@Composable
private fun BeatPopPreview() {
    PreviewShell { BeatPreviewCard(RevealBeat.POP) }
}

@Preview(name = "Beat · vida 1000", widthDp = 220, heightDp = 260, showBackground = true)
@Composable
private fun BeatLifePreview() {
    PreviewShell { BeatPreviewCard(RevealBeat.LIFE) }
}

// ---- Personalidades y tiers ------------------------------------------------

@Preview(name = "Character · 4 arquetipos", widthDp = 430, heightDp = 540, showBackground = true)
@Composable
private fun PersonalityPreview() {
    PreviewShell {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PersonalityArchetype.entries.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { archetype ->
                        val catId = CatPersonalities.Assignment.entries.first { it.value == archetype }.key
                        Column {
                            CharacterCard(catId, revealMs = 1_300, width = 200.dp)
                            Text(archetype.name, fontSize = 9.sp)
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Character · tiers", widthDp = 430, heightDp = 300, showBackground = true)
@Composable
private fun TierPreview() {
    PreviewShell {
        Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                CamadaPerformanceTier.LOW to 26,
                CamadaPerformanceTier.MID to 31,
                CamadaPerformanceTier.HIGH to 36,
            ).forEach { (tier, sdk) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CharacterCard(
                        "noctis",
                        revealMs = 1_300,
                        animationBudget = budget(tier, sdk),
                        width = 132.dp,
                    )
                    Text("$tier · API $sdk", fontSize = 8.sp)
                }
            }
        }
    }
}

@Preview(name = "Character · movimiento reducido", widthDp = 220, heightDp = 260, showBackground = true)
@Composable
private fun CharacterReducedPreview() {
    PreviewShell {
        val cat = CatRoster.RULO
        CatRevealCard(
            cat = cat,
            emotion = cat.baseEmotion,
            spotlight = neutralSpotlight,
            budget = budget(),
            reducedMotion = true,
            animate = false,
            previewProgress = 1f,
            previewTimeMs = 12_000,
            modifier = Modifier.width(190.dp).padding(8.dp),
        )
    }
}

// ---- Teaser y sellado ------------------------------------------------------

@Preview(name = "Teaser · lejos / cerca", widthDp = 420, heightDp = 250, showBackground = true)
@Composable
private fun TeaserPreview() {
    MdvTheme(globalThemeId = GlobalThemeId.BOTANICAL) {
        Row(
            Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(4, 2).forEach { bucket ->
                CatTeaserCard(
                    cat = CatRoster.CHISMOSO,
                    gamesToUnlock = if (bucket == 4) 3 else 1,
                    spotlight = neutralSpotlight,
                    budget = budget(),
                    previewBlurBucket = bucket,
                    previewTimeMs = 9_000,
                    animate = false,
                    modifier = Modifier.width(190.dp),
                )
            }
        }
    }
}

@Preview(name = "Sellado", widthDp = 220, heightDp = 160, showBackground = true)
@Composable
private fun SealedPreview() {
    MdvTheme(globalThemeId = GlobalThemeId.BOTANICAL) {
        SealedCatCard(
            cat = CatRoster.NOCTIS,
            budget = budget(),
            modifier = Modifier.width(190.dp).padding(10.dp),
        )
    }
}

// ---- Capas y retrato -------------------------------------------------------

@Preview(name = "Capas acumulativas", widthDp = 480, heightDp = 140, showBackground = true)
@Composable
private fun LayerInspectorPreview() {
    MdvTheme(globalThemeId = GlobalThemeId.BOTANICAL) {
        Row(
            Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val stages = listOf(
                "Silueta" to setOf(CamadaLayer.SILHOUETTE),
                "+ Color" to setOf(CamadaLayer.SILHOUETTE, CamadaLayer.BLOOM),
                "+ Cara" to setOf(CamadaLayer.SILHOUETTE, CamadaLayer.BLOOM, CamadaLayer.FACE),
                "+ Fondo" to setOf(CamadaLayer.BACKDROP, CamadaLayer.SILHOUETTE, CamadaLayer.BLOOM, CamadaLayer.FACE),
                "+ Partículas" to CamadaLayer.All,
            )
            stages.forEach { (label, layers) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CatPortraitCanvas(
                        catId = CatRoster.RULO.id,
                        budget = budget(),
                        modifier = Modifier.size(64.dp),
                        layers = layers,
                        bloomProgress = { 1f },
                        burstProgress = { 0.45f },
                        timeMs = { 1_200L },
                    )
                    Text(label, fontSize = 9.sp)
                }
            }
        }
    }
}

@Preview(name = "Retrato · 64 dp (11 gatos)", widthDp = 440, heightDp = 190, showBackground = true)
@Composable
private fun Portrait64Preview() {
    PreviewShell {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            CatRoster.all.chunked(6).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { cat ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CatPortraitCanvas(
                                catId = cat.id,
                                budget = budget(CamadaPerformanceTier.HIGH, 36),
                                modifier = Modifier.size(64.dp),
                                bloomProgress = { 1f },
                                timeMs = { 12_000L },
                            )
                            Text(cat.name.take(6), fontSize = 7.sp)
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Retrato · 112 dp (4 arquetipos)", widthDp = 500, heightDp = 160, showBackground = true)
@Composable
private fun Portrait112Preview() {
    PreviewShell {
        Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("rulo", "chismoso", "noctis", "tamal").forEach { catId ->
                CatPortraitCanvas(
                    catId = catId,
                    budget = budget(CamadaPerformanceTier.HIGH, 36),
                    modifier = Modifier.size(112.dp),
                    bloomProgress = { 1f },
                    timeMs = { 12_000L },
                )
            }
        }
    }
}

@Preview(name = "Retrato · pantalla completa", widthDp = 390, heightDp = 720, showBackground = true)
@Composable
private fun PortraitFullscreenPreview() {
    PreviewShell {
        CatPortraitCanvas(
            catId = "noctis",
            budget = budget(CamadaPerformanceTier.HIGH, 36),
            modifier = Modifier.fillMaxSize(),
            bloomProgress = { 1f },
            timeMs = { 12_000L },
        )
    }
}

@Preview(name = "Comparativa · LOW vs HIGH", widthDp = 300, heightDp = 160, showBackground = true)
@Composable
private fun PortraitComparisonPreview() {
    PreviewShell {
        Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                "LOW · API 26" to budget(CamadaPerformanceTier.LOW, 26),
                "HIGH · API 36" to budget(CamadaPerformanceTier.HIGH, 36),
            ).forEach { (label, b) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CatPortraitCanvas(
                        catId = "cheto",
                        budget = b,
                        modifier = Modifier.size(112.dp),
                        bloomProgress = { 1f },
                        timeMs = { 12_000L },
                    )
                    Text(label, fontSize = 8.sp)
                }
            }
        }
    }
}

@Preview(name = "Retrato · antes/después v2", widthDp = 300, heightDp = 160, showBackground = true)
@Composable
private fun PortraitBeforeAfterPreview() {
    PreviewShell {
        Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(false, true).forEach { v2 ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CatPortraitCanvas(
                        catId = "mopa",
                        budget = budget(CamadaPerformanceTier.HIGH, 36),
                        modifier = Modifier.size(112.dp),
                        bloomProgress = { 1f },
                        timeMs = { 12_000L },
                        portraitV2Enabled = v2,
                    )
                    Text(if (v2) "v2" else "simple", fontSize = 8.sp)
                }
            }
        }
    }
}

@Preview(name = "Retrato · 64 dp reducido", widthDp = 440, heightDp = 110, showBackground = true)
@Composable
private fun Portrait64ReducedPreview() {
    PreviewShell {
        Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            CatRoster.all.take(6).forEach { cat ->
                CatPortraitCanvas(
                    catId = cat.id,
                    budget = budget(CamadaPerformanceTier.HIGH, 36),
                    modifier = Modifier.size(64.dp),
                    bloomProgress = { 1f },
                    timeMs = { 12_000L },
                    reducedMotion = true,
                )
            }
        }
    }
}

@Preview(name = "Retrato · 112 dp reducido", widthDp = 500, heightDp = 150, showBackground = true)
@Composable
private fun Portrait112ReducedPreview() {
    PreviewShell {
        Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("rulo", "chismoso", "noctis", "tamal").forEach { catId ->
                CatPortraitCanvas(
                    catId = catId,
                    budget = budget(CamadaPerformanceTier.HIGH, 36),
                    modifier = Modifier.size(112.dp),
                    bloomProgress = { 1f },
                    timeMs = { 12_000L },
                    reducedMotion = true,
                )
            }
        }
    }
}

@Preview(name = "Retrato · completa reducido", widthDp = 390, heightDp = 720, showBackground = true)
@Composable
private fun PortraitFullscreenReducedPreview() {
    PreviewShell {
        CatPortraitCanvas(
            catId = "noctis",
            budget = budget(CamadaPerformanceTier.HIGH, 36),
            modifier = Modifier.fillMaxSize(),
            bloomProgress = { 1f },
            timeMs = { 12_000L },
            reducedMotion = true,
        )
    }
}

@Preview(name = "Teaser · modos de blur", widthDp = 620, heightDp = 250, showBackground = true)
@Composable
private fun TeaserBlurModesPreview() {
    MdvTheme(globalThemeId = GlobalThemeId.BOTANICAL) {
        Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                "NATIVO" to CamadaPerformance.budgetFor(CamadaPerformanceTier.MID, 36, false),
                "PREBLUR" to CamadaPerformance.budgetFor(CamadaPerformanceTier.LOW, 26, false),
                "VELO" to CamadaPerformance.budgetFor(CamadaPerformanceTier.LOW, 26, true),
            ).forEach { (label, b) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CatTeaserCard(
                        cat = CatRoster.CHISMOSO,
                        gamesToUnlock = 2,
                        spotlight = neutralSpotlight,
                        budget = b,
                        previewBlurBucket = 3,
                        previewTimeMs = 9_000,
                        animate = false,
                        modifier = Modifier.width(190.dp),
                    )
                    Text(label, fontSize = 8.sp)
                }
            }
        }
    }
}

@Preview(name = "Inspector de comportamiento", widthDp = 360, heightDp = 320, showBackground = true)
@Composable
private fun BehaviorInspectorPreview() {
    PreviewShell {
        val personality = CatPersonalities.of("rulo")
        val plan = CamadaBehavior.plan(
            seed = CamadaMotion.seed("rulo"),
            personality = personality,
            mood = CatEmotion.HAPPY,
            tier = CamadaPerformanceTier.HIGH,
        )
        val active = FloatArray(BehaviorKind.entries.size)
        CamadaBehavior.evaluate(plan, 12_000L, active)
        Column(Modifier.padding(10.dp)) {
            Text("rulo · ${personality.archetype} · t=12 s", fontSize = 11.sp)
            plan.events.take(8).forEach {
                Text("${it.startMs}–${it.endMs} ms · ${it.kind} · i=${it.intensity}", fontSize = 9.sp)
            }
            Text(
                "activos: " + active.joinToString(prefix = "[", postfix = "]") { "%.2f".format(it) },
                fontSize = 9.sp,
            )
        }
    }
}
