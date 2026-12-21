package mdv.chess.app.ui.cats.render

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mdv.chess.app.data.characters.CatEmotion
import mdv.chess.app.data.characters.CatRival
import mdv.chess.app.data.characters.CatRoster
import mdv.chess.app.data.characters.PlayerSnapshot
import mdv.chess.app.ui.cats.logic.CamadaPatternLink
import mdv.chess.app.ui.cats.logic.CamadaPerformance
import mdv.chess.app.ui.cats.logic.CamadaRhythm
import mdv.chess.app.ui.cats.model.CamadaConfig
import mdv.chess.app.ui.cats.model.CamadaPerformanceTier
import mdv.chess.app.ui.components.Mono
import mdv.chess.app.ui.components.PillSelector
import mdv.chess.app.ui.components.SectionHeader

private val TierOptions: List<CamadaPerformanceTier?> = listOf(
    null,
    CamadaPerformanceTier.LOW,
    CamadaPerformanceTier.MID,
    CamadaPerformanceTier.HIGH,
)

/**
 * Pantalla de prototipo de “La camada”.
 *
 * Es autocontenida y no toca la navegación de producción: sirve para ver todas
 * las capas juntas, cambiar el ritmo y el tier, y comparar estados. No lee datos
 * reales del jugador: la instantánea es sintética por defecto.
 */
@Composable
fun CamadaPrototypeScreen(
    modifier: Modifier = Modifier,
    initialGames: Int = 6,
    initialIntroduced: Int = 1,
    initialReducedMotion: Boolean = false,
    tierOverride: CamadaPerformanceTier? = null,
    sdkOverride: Int? = null,
    config: CamadaConfig = CamadaConfig.Default,
    showControls: Boolean = true,
) {
    var games by remember { mutableIntStateOf(initialGames.coerceAtLeast(0)) }
    var introduced by remember { mutableIntStateOf(initialIntroduced.coerceAtLeast(0)) }
    var replay by remember { mutableIntStateOf(0) }
    var reducedMotion by remember { mutableStateOf(initialReducedMotion) }
    var selectedTier by remember { mutableStateOf(tierOverride) }

    // Respeta el ajuste del sistema y los previews estáticos, además del switch.
    val context = LocalContext.current
    val inspection = LocalInspectionMode.current
    val systemAnimationsOff = remember(context) {
        android.provider.Settings.Global.getFloat(
            context.contentResolver,
            android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) <= 0f
    }
    val effectiveReducedMotion = reducedMotion || inspection || systemAnimationsOff

    val budget = rememberCamadaBudget(tierOverride = selectedTier, sdkOverride = sdkOverride)
    val progress = remember(games, introduced, config) {
        CamadaRhythm.progress(games, introduced, config = config)
    }
    val featured = remember(games, config) {
        CamadaRhythm.featured(games, CatRoster.all, config)
    }

    // Instantánea sintética: el prototipo nunca lee estadísticas reales.
    val snapshot = remember {
        PlayerSnapshot(
            games = 8,
            wins = 5,
            losses = 3,
            puzzlesAttempted = 24,
            puzzlesSolved = 17,
            categoryAccuracy = mapOf("TACTICS" to 42, "ENDGAME" to 61),
        )
    }
    val patterns = remember(snapshot) { CatRival.patterns(snapshot) }
    val spotlights = remember(patterns) {
        CamadaPatternLink.rank(patterns, CatRoster.all).associateBy { it.catId }
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionHeader(
            kicker = "Gatos · prototipo",
            title = "La camada",
            subtitle = "Revelación por capas · ritmo objetivo ${config.catsPerCycle} gatos cada ${config.gamesPerCycle} partidas · rival cada ${config.rivalRotationGames}",
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        if (showControls) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StepperRow(
                    label = "Partidas jugadas",
                    value = games,
                    onMinus = { games = (games - 1).coerceAtLeast(0) },
                    onPlus = { games++ },
                )
                StepperRow(
                    label = "Gatos presentados",
                    value = progress.introduced,
                    onMinus = { introduced = (progress.introduced - 1).coerceAtLeast(0) },
                    onPlus = { introduced = (progress.introduced + 1).coerceAtMost(progress.earned) },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (progress.pending > 0) {
                        Button(
                            onClick = { introduced = progress.introduced + 1 },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                if (progress.pending > 1) {
                                    "Conocer · quedan ${progress.pending - 1}"
                                } else {
                                    "Conocer"
                                },
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { replay++ },
                        modifier = Modifier.weight(1f),
                    ) { Text("Repetir revelación") }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Movimiento reducido", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.weight(1f))
                    Switch(checked = reducedMotion, onCheckedChange = { reducedMotion = it })
                }
                if (systemAnimationsOff) {
                    Text(
                        "El sistema tiene las animaciones desactivadas: se respeta igual.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text("Presupuesto de animación", style = MaterialTheme.typography.labelSmall)
                PillSelector(
                    options = listOf("Auto", "Baja", "Media", "Alta"),
                    selectedIndex = TierOptions.indexOf(selectedTier),
                    onSelect = { selectedTier = TierOptions[it] },
                    compact = true,
                    contentPadding = PaddingValues(0.dp),
                )
            }
        }

        Column(Modifier.padding(horizontal = 20.dp)) {
            Text(
                "Conocidos ${progress.introduced}/${CatRoster.all.size}" +
                    when {
                        progress.gamesToNextUnlock != null -> " · próximo en ${progress.gamesToNextUnlock} partida(s)"
                        progress.pending > 0 -> " · todos ganados, quedan ${progress.pending} por conocer"
                        else -> " · camada completa"
                    },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                "Rival actual: ${featured.name} · tier ${budget.tier} · blur ${budget.blurMode}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Mono(
                "ambiental=${budget.ambientParticles} · burst=${budget.burstParticles} · tarjetas animadas=${budget.animatedCards}",
                size = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        val arriving = CatRoster.all.getOrNull(progress.introduced)
        if (progress.pending > 0 && arriving != null) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    "NUEVO EN LA CAMADA",
                    fontSize = 10.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Box(Modifier.fillMaxWidth(0.72f)) {
                    CatRevealCard(
                        cat = arriving,
                        emotion = arriving.baseEmotion,
                        spotlight = spotlights.getValue(arriving.id),
                        budget = budget,
                        featured = arriving.id == featured.id,
                        reducedMotion = effectiveReducedMotion,
                        animate = !effectiveReducedMotion,
                        revealKey = replay + progress.introduced,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        // El gato que llega se muestra en el héroe: no se duplica en la grilla.
        val gridCats = CatRoster.all.withIndex().filterNot {
            progress.pending > 0 && it.index == progress.introduced
        }
        gridCats.chunked(2).forEach { pair ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                pair.forEach { indexed ->
                    val index = indexed.index
                    val cat = indexed.value
                    val cardModifier = Modifier.weight(1f)
                    when {
                        index < progress.introduced -> CatRevealCard(
                            cat = cat,
                            emotion = cat.baseEmotion,
                            spotlight = spotlights.getValue(cat.id),
                            budget = budget,
                            featured = cat.id == featured.id,
                            reducedMotion = effectiveReducedMotion,
                            animate = !effectiveReducedMotion && index < budget.animatedCards,
                            revealKey = replay,
                            staggerIndex = index,
                            modifier = cardModifier,
                        )

                        index == progress.introduced && progress.pending == 0 && !progress.complete -> CatTeaserCard(
                            cat = cat,
                            gamesToUnlock = progress.gamesToNextUnlock ?: 0,
                            spotlight = spotlights.getValue(cat.id),
                            budget = budget,
                            gamesIntoCycle = progress.gamesIntoCycle,
                            gamesPerCycle = config.gamesPerCycle,
                            reducedMotion = effectiveReducedMotion,
                            animate = !effectiveReducedMotion,
                            modifier = cardModifier,
                        )

                        else -> SealedCatCard(cat = cat, budget = budget, modifier = cardModifier)
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        if (progress.allIntroduced) {
            Text(
                "Camada completa: los 11 gatos te acompañan.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        Text(
            "Prototipo aislado · no modifica la pestaña Gatos real · sin datos del jugador",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        )
    }
}

@Composable
private fun StepperRow(
    label: String,
    value: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.weight(1f))
        OutlinedButton(onClick = onMinus, contentPadding = PaddingValues(horizontal = 10.dp)) {
            Text("−")
        }
        Text(
            value.toString(),
            Modifier.width(40.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleSmall,
        )
        OutlinedButton(onClick = onPlus, contentPadding = PaddingValues(horizontal = 10.dp)) {
            Text("+")
        }
    }
}
