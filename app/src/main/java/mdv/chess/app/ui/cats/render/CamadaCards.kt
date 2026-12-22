package mdv.chess.app.ui.cats.render

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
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
import mdv.chess.app.ui.cats.character.CamadaBehavior
import mdv.chess.app.ui.cats.character.CamadaRevealTimeline
import mdv.chess.app.ui.cats.character.CatPersonalities
import mdv.chess.app.ui.cats.character.RevealBeat
import mdv.chess.app.ui.cats.logic.CamadaMotion
import mdv.chess.app.ui.cats.logic.CamadaPerformance
import mdv.chess.app.ui.cats.logic.CamadaVisibility
import mdv.chess.app.ui.cats.logic.CamadaSpotlight
import mdv.chess.app.ui.cats.model.CamadaBlurMode
import mdv.chess.app.ui.cats.model.CamadaBudget
import mdv.chess.app.ui.cats.model.CamadaLayer
import mdv.chess.app.ui.cats.model.CamadaPerformanceTier
import mdv.chess.app.ui.cats.model.CamadaStage
import kotlin.math.roundToInt

/** Reloj de los drivers: 10 minutos antes de reiniciar (el comportamiento se repite cada 120 s). */
private const val ClockPeriodMs = 600_000L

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

/** Un solo reloj lineal por tarjeta; los drivers derivan de él en el dibujo. */
@Composable
private fun rememberCamadaClock(animate: Boolean, reducedMotion: Boolean): State<Float>? {
    if (!animate || reducedMotion) return null
    val transition = rememberInfiniteTransition(label = "camada-clock")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(ClockPeriodMs.toInt(), easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "camada-clock-phase",
    )
}

/**
 * Tarjeta de gato conocido.
 *
 * El estado animado se lee en dibujo: `timeMs` y `bloomProgress` son lambdas que
 * el `Canvas` evalúa, y el pop del reveal se aplica en `graphicsLayer`. Nada de
 * esto recompone la tarjeta por frame.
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
    previewTimeMs: Long? = null,
    layers: Set<CamadaLayer> = CamadaLayer.All,
) {
    val palette = remember(cat.id) { CatPalettes.of(cat.id) }
    val seed = remember(cat.id) { CamadaMotion.seed(cat.id) }
    val personality = remember(cat.id) { CatPersonalities.of(cat.id) }
    val behaviorPlan = remember(cat.id, budget.tier, emotion) {
        CamadaBehavior.plan(seed, personality, emotion, budget.tier)
    }
    val clock = rememberCamadaClock(animate, reducedMotion)
    val timeMs: () -> Long = {
        previewTimeMs ?: ((clock?.value ?: 0f) * ClockPeriodMs).toLong()
    }

    val progress = remember(revealKey) { Animatable(previewProgress ?: 0f) }
    val revealMs: () -> Long = { (progress.value * CamadaRevealTimeline.TOTAL_MS).toLong() }
    val burst = remember(revealKey) {
        Animatable(if (previewProgress != null && previewProgress >= 1f) 0.35f else 0f)
    }

    LaunchedEffect(revealKey, animate, reducedMotion, previewProgress, staggerIndex) {
        if (previewProgress != null) {
            progress.snapTo(previewProgress)
            return@LaunchedEffect
        }
        progress.snapTo(0f)
        burst.snapTo(0f)
        if (!animate) {
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        if (reducedMotion) {
            progress.animateTo(1f, tween(CamadaRevealTimeline.REDUCED_FADE_MS))
            return@LaunchedEffect
        }
        delay(CamadaMotion.staggerDelayMs(staggerIndex).toLong())
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(CamadaRevealTimeline.TOTAL_MS, easing = LinearEasing),
        )
        burst.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
    }

    val accent = palette.accent
    val accessible = "${cat.name}, gato conocido, ánimo ${emotion.label}, ${cat.specialty}"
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
            .clearAndSetSemantics { contentDescription = accessible }
            .padding(10.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(112.dp)
                .graphicsLayer {
                    val p = progress.value.coerceIn(0f, 1f)
                    val pop = CamadaRevealTimeline.popScale(revealMs(), reducedMotion)
                    val anticipation = if (reducedMotion) {
                        0f
                    } else {
                        CamadaRevealTimeline.value(RevealBeat.ANTICIPATION, revealMs())
                    }
                    val presence = CamadaRevealTimeline.value(
                        RevealBeat.PRESENCE,
                        revealMs(),
                        reducedMotion,
                    )
                    val base = 0.94f + 0.06f * p
                    scaleX = base * pop * (1f + 0.01f * anticipation)
                    scaleY = base * pop * (1f - 0.02f * anticipation)
                    alpha = 0.65f + 0.35f * presence
                },
            contentAlignment = Alignment.Center,
        ) {
            CatPortraitCanvas(
                catId = cat.id,
                budget = budget,
                modifier = Modifier.fillMaxSize(),
                layers = renderLayers,
                bloomProgress = {
                    CamadaRevealTimeline.value(RevealBeat.BLOOM, revealMs(), reducedMotion)
                },
                burstProgress = { burst.value },
                timeMs = timeMs,
                behaviorPlan = behaviorPlan,
                mood = emotion,
                reducedMotion = reducedMotion,
                inkProgress = {
                    CamadaRevealTimeline.value(RevealBeat.INK, revealMs(), reducedMotion)
                },
                lifeProgress = {
                    CamadaRevealTimeline.value(RevealBeat.LIFE, revealMs(), reducedMotion)
                },
                eyeColorProgress = {
                    CamadaRevealTimeline.eyeColor(revealMs(), reducedMotion)
                },
            )
        }
        Spacer(Modifier.height(4.dp))
        Column(
            Modifier.graphicsLayer {
                alpha = CamadaRevealTimeline.value(RevealBeat.CHROME, revealMs(), reducedMotion)
            },
        ) {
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
    previewTimeMs: Long? = null,
) {
    val bucket = previewBlurBucket ?: CamadaMotion.teaserBlurBucket(gamesIntoCycle, gamesPerCycle)
    val effectiveBucket = (bucket - spotlight.teaserRelief * (bucket - 1))
        .roundToInt()
        .coerceIn(1, 4)
    val radius = (CamadaPerformance.maxTeaserBlurDp(budget.tier) * effectiveBucket / 4f).dp
    val colorLeak = ((4 - effectiveBucket) / 3f).coerceIn(0f, 1f)
    val clock = rememberCamadaClock(animate, reducedMotion)
    val timeMs: () -> Long = {
        previewTimeMs ?: ((clock?.value ?: 0f) * CamadaBehavior.HORIZON_MS).toLong()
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
            .clearAndSetSemantics { contentDescription = accessible }
            .padding(10.dp),
    ) {
        Box(
            Modifier.fillMaxWidth().height(112.dp),
            contentAlignment = Alignment.Center,
        ) {
            when (budget.blurMode) {
                CamadaBlurMode.NATIVE -> NativeBlurredTeaser(
                    catId = cat.id,
                    radius = radius,
                    budget = budget,
                    timeMs = timeMs,
                    reducedMotion = reducedMotion,
                    colorLeak = colorLeak,
                    modifier = Modifier.matchParentSize(),
                )
                CamadaBlurMode.PREBLURRED -> PreblurredTeaser(
                    catId = cat.id,
                    bucket = effectiveBucket,
                    budget = budget,
                    colorLeak = colorLeak,
                    modifier = Modifier.matchParentSize(),
                )
                CamadaBlurMode.VEIL -> {
                    CatPortraitCanvas(
                        catId = cat.id,
                        budget = budget,
                        modifier = Modifier.matchParentSize(),
                        layers = setOf(CamadaLayer.SILHOUETTE),
                        bloomProgress = { 0f },
                        silhouetteInk = CamadaStage.TEASED.silhouetteInk,
                        timeMs = timeMs,
                        reducedMotion = reducedMotion,
                        colorLeak = colorLeak,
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


/**
 * Retrato reutilizable por producción y prototipo.
 *
 * Encapsula el reloj (solo si la tarjeta está visible y el tier lo permite), el
 * plan de comportamientos del gato y el respeto del movimiento reducido. No
 * crea animaciones infinitas para tarjetas fuera de pantalla.
 */
@Composable
fun CamadaPortrait(
    catId: String,
    modifier: Modifier = Modifier,
    budget: CamadaBudget = rememberCamadaBudget(),
    mood: CatEmotion = CatEmotion.CALM,
    animate: Boolean = true,
    layers: Set<CamadaLayer> = CamadaLayer.All,
    bloomProgress: () -> Float = { 1f },
    silhouetteInk: Float = 1f,
) {
    val context = LocalContext.current
    val inspection = LocalInspectionMode.current
    val systemScale = remember(context, inspection) {
        if (inspection) {
            1f
        } else {
            runCatching {
                android.provider.Settings.Global.getFloat(
                    context.contentResolver,
                    android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f,
                )
            }.getOrDefault(1f)
        }
    }
    val reducedMotion = CamadaVisibility.reducedMotionRequested(
        userRequested = false,
        systemAnimatorScale = systemScale,
        inspection = inspection,
    )

    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val viewportHeight = with(density) { configuration.screenHeightDp.dp.toPx() }
    var top by remember { mutableFloatStateOf(0f) }
    var bottom by remember { mutableFloatStateOf(0f) }
    val visible by remember(viewportHeight) {
        derivedStateOf { CamadaVisibility.isPortraitVisible(top, bottom, viewportHeight) }
    }
    val clock = rememberCamadaClock(animate && visible, reducedMotion)
    val timeMs: () -> Long = { ((clock?.value ?: 0f) * ClockPeriodMs).toLong() }
    val plan = remember(catId, budget.tier, mood) {
        CamadaBehavior.plan(CamadaMotion.seed(catId), CatPersonalities.of(catId), mood, budget.tier)
    }

    Box(
        modifier.onGloballyPositioned { coordinates ->
            val position = coordinates.positionInWindow()
            top = position.y
            bottom = position.y + coordinates.size.height
        },
    ) {
        CatPortraitCanvas(
            catId = catId,
            budget = budget,
            modifier = Modifier.fillMaxSize(),
            layers = layers,
            bloomProgress = bloomProgress,
            silhouetteInk = silhouetteInk,
            timeMs = timeMs,
            behaviorPlan = plan,
            mood = mood,
            reducedMotion = reducedMotion,
        )
    }
}

@Composable
private fun NativeBlurredTeaser(
    catId: String,
    radius: Dp,
    budget: CamadaBudget,
    timeMs: () -> Long,
    reducedMotion: Boolean,
    colorLeak: Float,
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
                timeMs = timeMs,
                reducedMotion = reducedMotion,
                colorLeak = colorLeak,
            )
        }
    } else {
        // Defensa: nunca debería elegirse NATIVE por debajo de API 31.
        PreblurredTeaser(catId, bucket = 3, budget = budget, colorLeak = colorLeak, modifier = modifier)
    }
}

@Composable
private fun PreblurredTeaser(
    catId: String,
    bucket: Int,
    budget: CamadaBudget,
    colorLeak: Float,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val bitmap = remember(catId, bucket, density, budget.tier) {
        renderPreblurredCat(density, catId, bucket, budget, colorLeak)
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
    colorLeak: Float,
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
            colorLeak = colorLeak,
        )
    }
    return bitmap
}
