package mdv.chess.app.ui.cats.render

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Canvas as GraphicsCanvas
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import mdv.chess.app.data.characters.CatEmotion
import mdv.chess.app.data.characters.CatProfile
import mdv.chess.app.ui.cats.logic.CamadaMotion
import mdv.chess.app.ui.cats.logic.CamadaPerformance
import mdv.chess.app.ui.cats.logic.CamadaSpotlight
import mdv.chess.app.ui.cats.model.CamadaBlurMode
import mdv.chess.app.ui.cats.model.CamadaBudget
import mdv.chess.app.ui.cats.model.CamadaLayer
import mdv.chess.app.ui.cats.model.CamadaPerformanceTier
import mdv.chess.app.ui.cats.model.CamadaStage
import kotlin.math.roundToInt

/**
 * Presupuesto real del dispositivo, con overrides para previews y tests.
 * Se elige una vez por configuración; no se re-evalúa por frame.
 */
@Composable
fun rememberCamadaBudget(
    tierOverride: CamadaPerformanceTier? = null,
    sdkOverride: Int? = null,
): CamadaBudget {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val sdk = sdkOverride ?: Build.VERSION.SDK_INT
    val width = configuration.smallestScreenWidthDp
    val lowRam = remember(context) {
        (context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager)?.isLowRamDevice == true
    }
    return remember(tierOverride, sdk, width, lowRam) {
        if (tierOverride != null) {
            CamadaPerformance.budgetFor(tierOverride, sdk, lowRam)
        } else {
            CamadaPerformance.budgetFor(sdk, lowRam, width)
        }
    }
}

/**
 * Tarjeta de gato conocido. Orquesta las capas:
 *
 * 1. silueta → color con spring (rebote);
 * 2. respiración idle desincronizada (solo `graphicsLayer`);
 * 3. parpadeo aleatorio determinista;
 * 4. burst de partículas y ambientales (según presupuesto).
 *
 * Ningún estado de animación se lee en composición: `progress`, `eyeOpen` y el
 * aliento se leen dentro de `graphicsLayer`/`Canvas`, que solo invalidan dibujo.
 */
@Composable
fun CatRevealCard(
    cat: CatProfile,
    emotion: CatEmotion,
    spotlight: CamadaSpotlight,
    budget: CamadaBudget,
    modifier: Modifier = Modifier,
    featured: Boolean = false,
    reducedMotion: Boolean = false,
    animate: Boolean = true,
    revealKey: Int = 0,
    staggerIndex: Int = 0,
    previewProgress: Float? = null,
    layers: Set<CamadaLayer> = CamadaLayer.All,
) {
    val palette = remember(cat.id) { CatPalettes.of(cat.id) }
    val seed = remember(cat.id) { CamadaMotion.seed(cat.id) }
    val period = remember(seed) { CamadaMotion.breathingPeriodMs(seed) }
    val phaseOffset = remember(seed, period) { CamadaMotion.breathingPhaseMs(seed, period) }

    val progress = remember(revealKey) { Animatable(previewProgress ?: 0f) }
    val burst = remember(revealKey) {
        Animatable(if (previewProgress != null && previewProgress >= 1f) 0.35f else 0f)
    }
    val eyeOpen = remember(revealKey) { Animatable(1f) }

    LaunchedEffect(revealKey, animate, reducedMotion, previewProgress) {
        if (previewProgress != null) {
            progress.snapTo(previewProgress)
            return@LaunchedEffect
        }
        progress.snapTo(0f)
        burst.snapTo(0f)
        if (!animate || reducedMotion) {
            progress.animateTo(1f, tween(180))
            return@LaunchedEffect
        }
        delay(CamadaMotion.staggerDelayMs(staggerIndex).toLong())
        progress.animateTo(1f, spring(dampingRatio = 0.58f, stiffness = 380f))
        burst.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(revealKey, animate, reducedMotion) {
        if (!animate || reducedMotion) {
            eyeOpen.snapTo(1f)
            return@LaunchedEffect
        }
        eyeOpen.snapTo(1f)
        val intervals = CamadaMotion.blinkIntervalsMs(seed, 8)
        var index = 0
        // Deja terminar el reveal antes del primer parpadeo.
        delay(1_200)
        while (true) {
            delay(intervals[index % intervals.size])
            eyeOpen.animateTo(0f, tween(CamadaMotion.BLINK_CLOSE_MS))
            delay(CamadaMotion.BLINK_HOLD_MS.toLong())
            eyeOpen.animateTo(1f, tween(CamadaMotion.BLINK_OPEN_MS))
            if (CamadaMotion.doubleBlink(seed, index)) {
                delay(90)
                eyeOpen.animateTo(0f, tween(60))
                eyeOpen.animateTo(1f, tween(100))
            }
            index++
        }
    }

    val breath: State<Float>? = if (animate && !reducedMotion && previewProgress == null) {
        val transition = rememberInfiniteTransition(label = "camada-breath-${cat.id}")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(period, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
                initialStartOffset = StartOffset(phaseOffset),
            ),
            label = "camada-breath-phase-${cat.id}",
        )
    } else {
        null
    }

    val accent = palette.accent
    val accessible = "${cat.name}, gato conocido, ánimo ${emotion.label}, ${cat.specialty}"
    // En movimiento reducido no se dibujan partículas ni burst, aunque el
    // llamador pida todas las capas.
    val renderLayers = if (reducedMotion) {
        layers - CamadaLayer.AMBIENT - CamadaLayer.BURST
    } else {
        layers
    }
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .background(accent.copy(alpha = 0.06f))
            .border(
                width = if (featured) 1.5.dp else 1.dp,
                color = if (featured) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = RoundedCornerShape(18.dp),
            )
            .clearAndSetSemantics {
                contentDescription = accessible
            }
            .padding(10.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(112.dp)
                .graphicsLayer {
                    val p = progress.value.coerceIn(0f, 1.03f)
                    val b = breath?.value ?: 0f
                    val revealScale = 0.92f + 0.08f * p
                    scaleX = revealScale * (1f - 0.006f * b)
                    scaleY = revealScale * (1f + 0.018f * b)
                    translationY = 1.dp.toPx() * b
                },
            contentAlignment = Alignment.Center,
        ) {
            CatPortraitCanvas(
                catId = cat.id,
                budget = budget,
                modifier = Modifier.fillMaxSize(),
                layers = renderLayers,
                bloomProgress = { progress.value },
                eyeOpen = { eyeOpen.value },
                ambientPhase = { ((breath?.value ?: 0f) + 1f) / 2f },
                burstProgress = { burst.value },
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            cat.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            cat.specialty,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(accent))
            Spacer(Modifier.width(4.dp))
            Text(
                emotion.label,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Spacer(Modifier.weight(1f))
            if (featured) {
                Text(
                    "RIVAL",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp,
                )
            }
        }
        Text(
            spotlight.reason,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Teaser del siguiente gato: silueta con blur progresivo según lo cerca que
 * esté el desbloqueo. El modo de blur lo decide el presupuesto:
 *
 * - `NATIVE`: `Modifier.blur` (RenderEffect, API ≥ 31, tier no bajo).
 * - `PREBLURRED`: bitmap de 48–96 px generado una vez y escalado (API 26+).
 * - `VEIL`: silueta + velo, para gama muy baja.
 */
@Composable
fun CatTeaserCard(
    cat: CatProfile,
    gamesToUnlock: Int,
    spotlight: CamadaSpotlight,
    budget: CamadaBudget,
    modifier: Modifier = Modifier,
    gamesIntoCycle: Int = 0,
    gamesPerCycle: Int = 3,
    reducedMotion: Boolean = false,
    animate: Boolean = true,
    previewBlurBucket: Int? = null,
) {
    val bucket = previewBlurBucket ?: CamadaMotion.teaserBlurBucket(gamesIntoCycle, gamesPerCycle)
    val effectiveBucket = (bucket - spotlight.teaserRelief * (bucket - 1))
        .roundToInt()
        .coerceIn(1, 4)
    val radius = (CamadaPerformance.maxTeaserBlurDp(budget.tier) * effectiveBucket / 4f).dp
    val seed = remember(cat.id) { CamadaMotion.seed(cat.id) }
    val period = remember(seed) { CamadaMotion.breathingPeriodMs(seed) }
    val phaseOffset = remember(seed, period) { CamadaMotion.breathingPhaseMs(seed, period) }

    val breath: State<Float>? = if (animate && !reducedMotion) {
        val transition = rememberInfiniteTransition(label = "camada-teaser-breath-${cat.id}")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(period, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
                initialStartOffset = StartOffset(phaseOffset),
            ),
            label = "camada-teaser-phase-${cat.id}",
        )
    } else {
        null
    }

    val unlockText = when {
        gamesToUnlock <= 0 -> "Muy pronto"
        gamesToUnlock == 1 -> "A 1 partida"
        else -> "A $gamesToUnlock partidas"
    }
    val accessible = "Gato misterioso, próximo encuentro, $unlockText"

    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .clearAndSetSemantics {
                contentDescription = accessible
            }
            .padding(10.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(112.dp)
                .graphicsLayer {
                    val b = breath?.value ?: 0f
                    scaleX = 1f - 0.004f * b
                    scaleY = 1f + 0.010f * b
                },
            contentAlignment = Alignment.Center,
        ) {
            when (budget.blurMode) {
                CamadaBlurMode.NATIVE -> NativeBlurredTeaser(cat.id, radius, budget, Modifier.matchParentSize())
                CamadaBlurMode.PREBLURRED -> PreblurredTeaser(cat.id, effectiveBucket, budget, Modifier.matchParentSize())
                CamadaBlurMode.VEIL -> {
                    CatPortraitCanvas(
                        catId = cat.id,
                        budget = budget,
                        modifier = Modifier.matchParentSize(),
                        layers = setOf(CamadaLayer.SILHOUETTE),
                        bloomProgress = { 0f },
                        silhouetteInk = CamadaStage.TEASED.silhouetteInk,
                    )
                    Box(
                        Modifier
                            .matchParentSize()
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)),
                    )
                }
            }
            Box(
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("?", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text("???", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(
            "Próximo encuentro",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                unlockText,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.weight(1f))
            if (spotlight.teaserRelief > 0f) {
                Text("encaja con tu juego", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

/** Gato aún lejano: sin animación, casi sin tinta, con candado semántico. */
@Composable
fun SealedCatCard(
    cat: CatProfile,
    budget: CamadaBudget,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.10f))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
            .clearAndSetSemantics { contentDescription = "Gato sellado, todavía no disponible" }
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(64.dp)
                .graphicsLayer { alpha = 0.10f },
        ) {
            CatPortraitCanvas(
                catId = cat.id,
                budget = budget,
                modifier = Modifier.fillMaxSize(),
                layers = setOf(CamadaLayer.SILHOUETTE),
                bloomProgress = { 0f },
            )
        }
        Text(
            "Sellado",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        )
    }
}

@Composable
private fun NativeBlurredTeaser(
    catId: String,
    radius: Dp,
    budget: CamadaBudget,
    modifier: Modifier = Modifier,
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Box(modifier.blur(radius.coerceAtLeast(0.dp), edgeTreatment = BlurredEdgeTreatment.Unbounded)) {
            CatPortraitCanvas(
                catId = catId,
                budget = budget,
                modifier = Modifier.matchParentSize(),
                layers = setOf(CamadaLayer.SILHOUETTE),
                bloomProgress = { 0f },
                silhouetteInk = CamadaStage.TEASED.silhouetteInk,
            )
        }
    } else {
        // Defensa: nunca debería elegirse NATIVE por debajo de API 31.
        PreblurredTeaser(catId, bucket = 3, budget = budget, modifier = modifier)
    }
}

@Composable
private fun PreblurredTeaser(
    catId: String,
    bucket: Int,
    budget: CamadaBudget,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val bitmap = remember(catId, bucket, density) {
        renderPreblurredCat(density, catId, bucket, budget)
    }
    Canvas(modifier) {
        drawImage(
            image = bitmap,
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(
                size.width.roundToInt().coerceAtLeast(1),
                size.height.roundToInt().coerceAtLeast(1),
            ),
            filterQuality = FilterQuality.Low,
            alpha = 0.92f,
        )
    }
}

/**
 * Precalcula una silueta a baja resolución. Al escalarla con filtro bilineal se
 * obtiene un blur barato y estable en cualquier API. El resultado se recuerda
 * por gato+bucket: nunca se regenera por frame.
 */
private fun renderPreblurredCat(
    density: Density,
    catId: String,
    bucket: Int,
    budget: CamadaBudget,
): ImageBitmap {
    val side = CamadaMotion.preblurSidePx(bucket)
    val bitmap = ImageBitmap(side, side)
    val canvas = GraphicsCanvas(bitmap)
    val paths = CatPortraitPaths()
    val palette = CatPalettes.of(catId)
    CanvasDrawScope().draw(
        density = density,
        layoutDirection = LayoutDirection.Ltr,
        canvas = canvas,
        size = androidx.compose.ui.geometry.Size(side.toFloat(), side.toFloat()),
    ) {
        drawCatPortrait(
            paths = paths,
            palette = palette,
            layers = setOf(CamadaLayer.BACKDROP, CamadaLayer.SILHOUETTE),
            bloomProgress = 0f,
            eyeOpen = 1f,
            ambientPhase = 0f,
            burstProgress = 0f,
            ambientSpecs = emptyList(),
            burstSpecs = emptyList(),
            particleColors = emptyList(),
            budget = budget,
            silhouetteInk = CamadaStage.TEASED.silhouetteInk,
        )
    }
    return bitmap
}
