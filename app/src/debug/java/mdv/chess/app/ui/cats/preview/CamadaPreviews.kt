package mdv.chess.app.ui.cats.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import mdv.chess.app.data.characters.CatRoster
import mdv.chess.app.data.learning.PlayerPatterns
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

@Preview(name = "Reveal · 0 / 0,4 / 1", widthDp = 620, heightDp = 250, showBackground = true)
@Composable
private fun RevealProgressPreview() {
    MdvTheme(globalThemeId = GlobalThemeId.BOTANICAL) {
        Row(
            Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(0f, 0.4f, 1f).forEach { value ->
                CatRevealCard(
                    cat = CatRoster.RULO,
                    emotion = CatRoster.RULO.baseEmotion,
                    spotlight = neutralSpotlight,
                    budget = budget(),
                    previewProgress = value,
                    animate = false,
                    modifier = Modifier.width(190.dp),
                )
            }
        }
    }
}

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
