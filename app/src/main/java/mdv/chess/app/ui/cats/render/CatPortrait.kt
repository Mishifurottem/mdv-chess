package mdv.chess.app.ui.cats.render

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import mdv.chess.app.ui.cats.logic.CamadaMotion
import mdv.chess.app.ui.cats.model.CamadaBudget
import mdv.chess.app.ui.cats.model.CamadaLayer
import mdv.chess.app.ui.cats.model.CatMarking
import mdv.chess.app.ui.cats.model.ParticleSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * Paleta de un gato. Desaturada a propósito para convivir con el tema botánico.
 */
data class CatPalette(
    val fur: Color,
    val furShade: Color,
    val furLight: Color,
    val innerEar: Color,
    val eye: Color,
    val nose: Color,
    val accent: Color,
    val marking: CatMarking,
)

object CatPalettes {

    private val Ink = Color(0xFF2A2E27)

    private val byId: Map<String, CatPalette> = mapOf(
        "rulo" to CatPalette(Color(0xFFD98A4A), Color(0xFF9B5A2B), Color(0xFFF3CBA0), Color(0xFFE9A7A0), Color(0xFF7E8C3A), Color(0xFF7A4438), Color(0xFF8FA36B), CatMarking.TABBY),
        "chismoso" to CatPalette(Color(0xFF9A958C), Color(0xFF6B675F), Color(0xFFE4DFD4), Color(0xFFD8A9A2), Color(0xFFC79A3C), Color(0xFF7C5B55), Color(0xFF7D9B5C), CatMarking.TABBY),
        "noctis" to CatPalette(Color(0xFF4A5560), Color(0xFF2C343C), Color(0xFFB9C2C8), Color(0xFF8E7C86), Color(0xFF9FC4D4), Color(0xFF3A3F44), Color(0xFF5E7F8C), CatMarking.MASK),
        "cheto" to CatPalette(Color(0xFFE3D2B4), Color(0xFFA98B63), Color(0xFFF7EEDD), Color(0xFFD9A79C), Color(0xFFD3A63F), Color(0xFF8A5D52), Color(0xFFA98B63), CatMarking.PATCH),
        "tamal" to CatPalette(Color(0xFFE8C39A), Color(0xFFC08F63), Color(0xFFFAEBD8), Color(0xFFE7A9A0), Color(0xFF3A3A32), Color(0xFF9B6759), Color(0xFFBF9A6A), CatMarking.PLAIN),
        "rubico" to CatPalette(Color(0xFFEDEAE1), Color(0xFF8C8C86), Color(0xFFFFFFFF), Color(0xFFD8B5AE), Color(0xFF7FA9B8), Color(0xFF8A6A64), Color(0xFF6F7F78), CatMarking.PATCH),
        "tostada" to CatPalette(Color(0xFFE8B48C), Color(0xFFB97D57), Color(0xFFFBE6D3), Color(0xFFE2A79C), Color(0xFFA88B4A), Color(0xFF90685C), Color(0xFFC99A6A), CatMarking.TABBY),
        "copito" to CatPalette(Color(0xFFDCDDD8), Color(0xFF9FA3A0), Color(0xFFFFFFFF), Color(0xFFD8B5B0), Color(0xFF7FA6C4), Color(0xFF8A7770), Color(0xFF8FB0A2), CatMarking.PLAIN),
        "turbo" to CatPalette(Color(0xFFE0914F), Color(0xFFA85F2C), Color(0xFFF7D2A8), Color(0xFFE5A29A), Color(0xFF6F8C45), Color(0xFF84513F), Color(0xFF9BB06B), CatMarking.TABBY),
        "sardina" to CatPalette(Color(0xFFCBB58E), Color(0xFF957C56), Color(0xFFF2E5CC), Color(0xFFD9A79C), Color(0xFF5E9A94), Color(0xFF7C6252), Color(0xFF7FA89A), CatMarking.SPOTTED),
        "mopa" to CatPalette(Color(0xFF8C8378), Color(0xFF5C554C), Color(0xFFE9DCC8), Color(0xFFD2A29A), Color(0xFFC99A4A), Color(0xFF6E554E), Color(0xFF8A9A72), CatMarking.CALICO),
    )

    fun of(catId: String): CatPalette = byId[catId] ?: CatPalette(
        fur = Color(0xFFB9B2A4),
        furShade = Color(0xFF8A8376),
        furLight = Color(0xFFEDE8DD),
        innerEar = Color(0xFFD8A9A2),
        eye = Color(0xFF7D9B5C),
        nose = Ink.copy(alpha = 0.7f),
        accent = Color(0xFF7D9B5C),
        marking = CatMarking.PLAIN,
    )
}

/**
 * Paths normalizados en un espacio de 100×100. Se construyen una sola vez por
 * tarjeta y se reutilizan en cada frame; el dibujo solo aplica transformaciones.
 */
class CatPortraitPaths {

    val head: Path = Path().apply {
        moveTo(20f, 46f)
        cubicTo(15f, 39f, 15f, 28f, 19f, 22f)
        lineTo(22f, 8f)
        lineTo(37f, 18f)
        cubicTo(45f, 13f, 55f, 13f, 63f, 18f)
        lineTo(78f, 8f)
        lineTo(81f, 22f)
        cubicTo(85f, 28f, 85f, 39f, 80f, 46f)
        cubicTo(77f, 57f, 65f, 64f, 50f, 64f)
        cubicTo(35f, 64f, 23f, 57f, 20f, 46f)
        close()
    }

    val chest: Path = Path().apply {
        moveTo(26f, 60f)
        cubicTo(18f, 70f, 12f, 84f, 10f, 100f)
        lineTo(90f, 100f)
        cubicTo(88f, 84f, 82f, 70f, 74f, 60f)
        cubicTo(64f, 68f, 36f, 68f, 26f, 60f)
        close()
    }

    val innerEarLeft: Path = Path().apply {
        moveTo(25f, 14f)
        lineTo(33f, 20f)
        lineTo(25f, 25f)
        close()
    }

    val innerEarRight: Path = Path().apply {
        moveTo(75f, 14f)
        lineTo(67f, 20f)
        lineTo(75f, 25f)
        close()
    }

    val nose: Path = Path().apply {
        moveTo(46.5f, 49f)
        lineTo(53.5f, 49f)
        lineTo(50f, 53f)
        close()
    }

    /** Reutilizado en cada frame para el recorte radial del color. */
    val bloom: Path = Path()
}

private val Ink = Color(0xFF2A2E27)
private val RimStroke = Stroke(width = 1.1f)

/** Offsets fijos: no se asigna nada por frame. */
private val SpotOffsets = listOf(
    Offset(30f, 28f), Offset(58f, 24f), Offset(70f, 38f),
    Offset(24f, 40f), Offset(45f, 20f), Offset(62f, 55f),
)

/** Parche de oreja para la variante calicó, construido una sola vez. */
private val PatchEarPath = Path().apply {
    moveTo(67f, 9f)
    lineTo(78f, 8f)
    lineTo(81f, 22f)
    lineTo(73f, 20f)
    close()
}

/**
 * Retrato de gato por capas. Todo el estado caro (paths, paleta, specs) vive
 * fuera del dibujo; este solo lee valores y pinta.
 */
fun DrawScope.drawCatPortrait(
    paths: CatPortraitPaths,
    palette: CatPalette,
    layers: Set<CamadaLayer>,
    bloomProgress: Float,
    eyeOpen: Float,
    ambientPhase: Float,
    burstProgress: Float,
    ambientSpecs: List<ParticleSpec>,
    burstSpecs: List<ParticleSpec>,
    particleColors: List<Color>,
    budget: CamadaBudget,
    silhouetteInk: Float = 1f,
) {
    val bloom = bloomProgress.coerceIn(0f, 1f)
    val open = eyeOpen.coerceIn(0f, 1f)
    val s = portraitScale(size.width, size.height)
    translate(
        left = portraitOffsetX(size.width, size.height),
        top = portraitOffsetY(size.width, size.height),
    ) {
        scale(scaleX = s, scaleY = s, pivot = Offset.Zero) {
            if (CamadaLayer.BACKDROP in layers) drawBackdrop(palette)
            if (CamadaLayer.SILHOUETTE in layers) drawSilhouette(paths, palette, silhouetteInk)
            if (CamadaLayer.BLOOM in layers) drawBloom(paths, palette, bloom)
            if (CamadaLayer.FACE in layers) drawFace(paths, palette, bloom, open)
            if (CamadaLayer.AMBIENT in layers && budget.ambientParticles > 0) {
                drawAmbientParticles(ambientSpecs, ambientPhase, particleColors)
            }
            if (CamadaLayer.BURST in layers && burstProgress > 0f) {
                drawBurstParticles(burstSpecs, burstProgress.coerceIn(0f, 1f), particleColors)
            }
        }
    }
}

private fun DrawScope.drawBackdrop(palette: CatPalette) {
    drawCircle(palette.accent.copy(alpha = 0.05f), radius = 46f, center = Offset(50f, 56f))
    drawCircle(palette.accent.copy(alpha = 0.04f), radius = 34f, center = Offset(50f, 56f))
    rotate(degrees = -24f, pivot = Offset(14f, 92f)) {
        drawOval(palette.accent.copy(alpha = 0.10f), topLeft = Offset(2f, 87f), size = Size(24f, 8f))
    }
    rotate(degrees = 18f, pivot = Offset(86f, 94f)) {
        drawOval(palette.accent.copy(alpha = 0.08f), topLeft = Offset(74f, 90f), size = Size(24f, 8f))
    }
}

private fun DrawScope.drawSilhouette(paths: CatPortraitPaths, palette: CatPalette, ink: Float) {
    val strength = ink.coerceIn(0f, 1f)
    drawPath(paths.chest, Ink.copy(alpha = 0.86f * strength))
    drawPath(paths.head, Ink.copy(alpha = 0.92f * strength))
    drawPath(paths.head, palette.accent.copy(alpha = 0.55f * strength), style = RimStroke)
}

private const val CircleK = 0.5522848f

/** Círculo con 4 cúbicas: evita asignar un `Rect` en cada frame. */
private fun Path.setCircle(cx: Float, cy: Float, radius: Float) {
    val r = radius.coerceAtLeast(0f)
    val k = r * CircleK
    reset()
    moveTo(cx + r, cy)
    cubicTo(cx + r, cy + k, cx + k, cy + r, cx, cy + r)
    cubicTo(cx - k, cy + r, cx - r, cy + k, cx - r, cy)
    cubicTo(cx - r, cy - k, cx - k, cy - r, cx, cy - r)
    cubicTo(cx + k, cy - r, cx + r, cy - k, cx + r, cy)
    close()
}

private fun DrawScope.drawBloom(paths: CatPortraitPaths, palette: CatPalette, progress: Float) {
    if (progress <= 0f) return
    paths.bloom.reset()
    paths.bloom.setCircle(50f, 52f, 92f * progress)
    clipPath(paths.bloom) {
        drawPath(paths.chest, palette.fur)
        drawPath(paths.chest, palette.furLight.copy(alpha = 0.22f))
        drawPath(paths.head, palette.fur)
        clipPath(paths.head) { drawMarkings(paths, palette) }
    }
}

private fun DrawScope.drawMarkings(paths: CatPortraitPaths, palette: CatPalette) {
    val shade = palette.furShade.copy(alpha = 0.55f)
    val light = palette.furLight.copy(alpha = 0.75f)
    when (palette.marking) {
        CatMarking.PLAIN -> Unit
        CatMarking.TABBY -> {
            drawRoundRect(shade, topLeft = Offset(48f, 16f), size = Size(4f, 13f))
            drawRoundRect(shade, topLeft = Offset(41f, 19f), size = Size(3.5f, 10f))
            drawRoundRect(shade, topLeft = Offset(55.5f, 19f), size = Size(3.5f, 10f))
            drawRoundRect(shade.copy(alpha = 0.4f), topLeft = Offset(18f, 44f), size = Size(8f, 3f))
            drawRoundRect(shade.copy(alpha = 0.4f), topLeft = Offset(74f, 44f), size = Size(8f, 3f))
        }
        CatMarking.MASK -> drawOval(shade, topLeft = Offset(26f, 32f), size = Size(48f, 19f))
        CatMarking.PATCH -> {
            drawOval(shade, topLeft = Offset(55f, 28f), size = Size(22f, 19f))
            drawPath(PatchEarPath, shade)
        }
        CatMarking.TUXEDO -> {
            drawOval(light, topLeft = Offset(32f, 58f), size = Size(36f, 34f))
            drawOval(light, topLeft = Offset(38f, 48f), size = Size(24f, 15f))
        }
        CatMarking.SIAMESE -> {
            drawCircle(shade, radius = 12f, center = Offset(50f, 55f))
            drawPath(paths.innerEarLeft, shade)
            drawPath(paths.innerEarRight, shade)
        }
        CatMarking.SPOTTED -> {
            var spot = 0
            while (spot < SpotOffsets.size) {
                drawCircle(shade, radius = 3.2f, center = SpotOffsets[spot])
                spot++
            }
        }
        CatMarking.CALICO -> {
            drawOval(palette.accent.copy(alpha = 0.5f), topLeft = Offset(22f, 26f), size = Size(24f, 22f))
            drawOval(shade, topLeft = Offset(55f, 30f), size = Size(22f, 20f))
            drawOval(light, topLeft = Offset(34f, 58f), size = Size(32f, 28f))
        }
    }
}

private fun DrawScope.drawFace(
    paths: CatPortraitPaths,
    palette: CatPalette,
    appear: Float,
    eyeOpen: Float,
) {
    if (appear <= 0f) return
    val alpha = appear.coerceIn(0f, 1f)

    drawPath(paths.innerEarLeft, palette.innerEar.copy(alpha = 0.85f * alpha))
    drawPath(paths.innerEarRight, palette.innerEar.copy(alpha = 0.85f * alpha))

    drawCircle(palette.furLight.copy(alpha = 0.9f * alpha), radius = 6.2f, center = Offset(44f, 55f))
    drawCircle(palette.furLight.copy(alpha = 0.9f * alpha), radius = 6.2f, center = Offset(56f, 55f))

    drawEye(center = Offset(37f, 42f), open = eyeOpen, palette = palette, alpha = alpha)
    drawEye(center = Offset(63f, 42f), open = eyeOpen, palette = palette, alpha = alpha)

    drawPath(paths.nose, palette.nose.copy(alpha = alpha))

    // Boca: dos curvas cortas bajo la nariz.
    drawLine(palette.furShade.copy(alpha = alpha), Offset(50f, 53f), Offset(50f, 55f), strokeWidth = 0.9f, cap = StrokeCap.Round)
    drawLine(palette.furShade.copy(alpha = alpha), Offset(50f, 55f), Offset(46f, 57f), strokeWidth = 0.9f, cap = StrokeCap.Round)
    drawLine(palette.furShade.copy(alpha = alpha), Offset(50f, 55f), Offset(54f, 57f), strokeWidth = 0.9f, cap = StrokeCap.Round)

    // Bigotes.
    val whisker = palette.furShade.copy(alpha = 0.55f * alpha)
    drawLine(whisker, Offset(41f, 54f), Offset(22f, 51f), strokeWidth = 0.7f, cap = StrokeCap.Round)
    drawLine(whisker, Offset(41f, 57f), Offset(21f, 58f), strokeWidth = 0.7f, cap = StrokeCap.Round)
    drawLine(whisker, Offset(41f, 60f), Offset(23f, 65f), strokeWidth = 0.7f, cap = StrokeCap.Round)
    drawLine(whisker, Offset(59f, 54f), Offset(78f, 51f), strokeWidth = 0.7f, cap = StrokeCap.Round)
    drawLine(whisker, Offset(59f, 57f), Offset(79f, 58f), strokeWidth = 0.7f, cap = StrokeCap.Round)
    drawLine(whisker, Offset(59f, 60f), Offset(77f, 65f), strokeWidth = 0.7f, cap = StrokeCap.Round)
}

private fun DrawScope.drawEye(center: Offset, open: Float, palette: CatPalette, alpha: Float) {
    val rx = 7f
    val ry = 6.2f
    if (open <= 0.12f) {
        drawLine(
            palette.furShade.copy(alpha = alpha),
            Offset(center.x - rx, center.y),
            Offset(center.x + rx, center.y),
            strokeWidth = 1.3f,
            cap = StrokeCap.Round,
        )
        return
    }
    drawOval(
        palette.eye.copy(alpha = alpha),
        topLeft = Offset(center.x - rx, center.y - ry * open),
        size = Size(rx * 2f, ry * 2f * open),
    )
    drawOval(
        Ink.copy(alpha = alpha),
        topLeft = Offset(center.x - 2f, center.y - 4.6f * open),
        size = Size(4f, 9.2f * open),
    )
    drawCircle(
        Color.White.copy(alpha = 0.85f * alpha),
        radius = 1.5f,
        center = Offset(center.x - 2.1f, center.y - 2.2f),
    )
}

private fun DrawScope.drawAmbientParticles(
    specs: List<ParticleSpec>,
    phase: Float,
    colors: List<Color>,
) {
    if (colors.isEmpty()) return
    var index = 0
    while (index < specs.size) {
        val spec = specs[index]
        val t = (phase + spec.phase) % 1f
        val angle = spec.angleDeg * PI.toFloat() / 180f
        val x = 50f + cos(angle) * (spec.speed * 26f) + sin(t * 2f * PI.toFloat()) * 4f
        val y = 62f + sin(angle) * (spec.speed * 18f) - t * 22f
        drawCircle(
            colors[spec.colorIndex % colors.size].copy(alpha = spec.alpha * (1f - t)),
            radius = spec.radius,
            center = Offset(x, y),
        )
        index++
    }
}

private fun DrawScope.drawBurstParticles(
    specs: List<ParticleSpec>,
    progress: Float,
    colors: List<Color>,
) {
    if (colors.isEmpty()) return
    val eased = 1f - (1f - progress).pow(3)
    var index = 0
    while (index < specs.size) {
        val spec = specs[index]
        val angle = spec.angleDeg * PI.toFloat() / 180f
        val distance = 8f + 34f * spec.speed * eased
        val x = 50f + cos(angle) * distance
        val y = 52f + sin(angle) * distance + 9f * eased * eased
        val alpha = ((1f - progress) * spec.alpha).coerceIn(0f, 1f)
        drawCircle(
            colors[spec.colorIndex % colors.size].copy(alpha = alpha),
            radius = (spec.radius * (1f - 0.35f * progress)).coerceAtLeast(0.4f),
            center = Offset(x, y),
        )
        index++
    }
}

/**
 * Retrato listo para usar en una tarjeta o en un preview de capas.
 *
 * Los parámetros animados son lambdas a propósito: se leen dentro del bloque de
 * dibujo y no provocan recomposición de la tarjeta en cada frame.
 */
@Composable
fun CatPortraitCanvas(
    catId: String,
    budget: CamadaBudget,
    modifier: Modifier = Modifier,
    layers: Set<CamadaLayer> = CamadaLayer.All,
    bloomProgress: () -> Float = { 1f },
    eyeOpen: () -> Float = { 1f },
    ambientPhase: () -> Float = { 0f },
    burstProgress: () -> Float = { 0f },
    silhouetteInk: Float = 1f,
) {
    val paths = remember { CatPortraitPaths() }
    val palette = remember(catId) { CatPalettes.of(catId) }
    val seed = remember(catId) { CamadaMotion.seed(catId) }
    val ambientSpecs = remember(seed, budget.ambientParticles) {
        CamadaMotion.ambientSpecs(seed, budget.ambientParticles)
    }
    val burstSpecs = remember(seed, budget.burstParticles) {
        CamadaMotion.burstSpecs(seed, budget.burstParticles)
    }
    val particleColors = remember(palette) { listOf(palette.accent, palette.furLight, palette.eye) }

    Canvas(modifier) {
        drawCatPortrait(
            paths = paths,
            palette = palette,
            layers = layers,
            bloomProgress = bloomProgress(),
            eyeOpen = eyeOpen(),
            ambientPhase = ambientPhase(),
            burstProgress = burstProgress(),
            ambientSpecs = ambientSpecs,
            burstSpecs = burstSpecs,
            particleColors = particleColors,
            budget = budget,
            silhouetteInk = silhouetteInk,
        )
    }
}
