package mdv.chess.app.ui.cats.logic

import mdv.chess.app.ui.cats.model.CamadaBudget
import mdv.chess.app.ui.cats.model.CamadaBlurMode
import mdv.chess.app.ui.cats.model.CamadaLayer
import mdv.chess.app.ui.cats.model.CamadaPerformanceTier
import mdv.chess.app.ui.cats.model.ParticleKind
import mdv.chess.app.ui.cats.model.ParticleSpec
import kotlin.math.floor
import kotlin.random.Random

/**
 * Presupuesto de rendimiento.
 *
 * El tier se elige de forma conservadora: un dispositivo de gama baja nunca
 * recibe animaciones de gama alta solo porque su API sea moderna. Todo es puro
 * para poder probar la matriz API × RAM × pantalla sin emulador.
 */
object CamadaPerformance {

    fun tierFor(
        sdkInt: Int,
        isLowRam: Boolean,
        smallestWidthDp: Int,
    ): CamadaPerformanceTier = when {
        isLowRam || smallestWidthDp < 360 -> CamadaPerformanceTier.LOW
        sdkInt < 31 -> CamadaPerformanceTier.MID
        smallestWidthDp >= 400 -> CamadaPerformanceTier.HIGH
        else -> CamadaPerformanceTier.MID
    }

    /**
     * `Modifier.blur` solo usa RenderEffect en API ≥ 31; por debajo Compose
     * recurre a un blur software caro. En gama baja se prefiere siempre lo
     * barato, aunque la API sea moderna.
     */
    fun blurModeFor(
        sdkInt: Int,
        tier: CamadaPerformanceTier,
        isLowRam: Boolean,
    ): CamadaBlurMode = when {
        sdkInt >= 31 && tier != CamadaPerformanceTier.LOW -> CamadaBlurMode.NATIVE
        tier == CamadaPerformanceTier.LOW && isLowRam -> CamadaBlurMode.VEIL
        else -> CamadaBlurMode.PREBLURRED
    }

    fun budgetFor(
        sdkInt: Int,
        isLowRam: Boolean,
        smallestWidthDp: Int,
    ): CamadaBudget = budgetFor(
        tier = tierFor(sdkInt, isLowRam, smallestWidthDp),
        sdkInt = sdkInt,
        isLowRam = isLowRam,
    )

    fun budgetFor(
        tier: CamadaPerformanceTier,
        sdkInt: Int,
        isLowRam: Boolean,
    ): CamadaBudget {
        val ambient = when (tier) {
            CamadaPerformanceTier.LOW -> 0
            CamadaPerformanceTier.MID -> 3
            CamadaPerformanceTier.HIGH -> 5
        }
        val burst = when (tier) {
            CamadaPerformanceTier.LOW -> 6
            CamadaPerformanceTier.MID -> 8
            CamadaPerformanceTier.HIGH -> 12
        }
        val animated = when (tier) {
            CamadaPerformanceTier.LOW -> 1
            CamadaPerformanceTier.MID -> 2
            CamadaPerformanceTier.HIGH -> 4
        }
        return CamadaBudget(
            tier = tier,
            blurMode = blurModeFor(sdkInt, tier, isLowRam),
            ambientParticles = ambient,
            burstParticles = burst,
            animatedCards = animated,
        )
    }

    /** Radio máximo del teaser: menos píxeles cuanto más pobre el tier. */
    fun maxTeaserBlurDp(tier: CamadaPerformanceTier): Int = when (tier) {
        CamadaPerformanceTier.LOW -> 12
        CamadaPerformanceTier.MID -> 16
        CamadaPerformanceTier.HIGH -> 18
    }
}

/**
 * Decisiones de visibilidad y accesibilidad sin tocar Android: se pueden
 * probar en JVM y las usa tanto la pestaña de producción como el prototipo.
 */
object CamadaVisibility {

    /** Movimiento reducido pedido por el usuario, el sistema o un preview. */
    fun reducedMotionRequested(
        userRequested: Boolean,
        systemAnimatorScale: Float,
        inspection: Boolean,
    ): Boolean = userRequested || inspection || systemAnimatorScale <= 0f

    /** Un retrato está visible si su rango vertical intersecta el viewport. */
    fun isPortraitVisible(topPx: Float, bottomPx: Float, viewportHeightPx: Float): Boolean =
        viewportHeightPx > 0f && bottomPx > 0f && topPx < viewportHeightPx

    /** En movimiento reducido no se dibujan partículas ambientales ni burst. */
    fun effectiveLayers(requested: Set<CamadaLayer>, reducedMotion: Boolean): Set<CamadaLayer> =
        if (reducedMotion) requested - CamadaLayer.AMBIENT - CamadaLayer.BURST else requested
}

/**
 * Movimiento determinista.
 *
 * Misma semilla (id del gato) → mismo plan de parpadeo, misma fase de
 * respiración y mismas partículas. Nada de `Random` global en el dibujo: los
 * specs se calculan una vez y luego solo se anima un `Float`.
 */
object CamadaMotion {

    const val STAGGER_STEP_MS = 70
    const val STAGGER_CAP_MS = 350
    const val BLINK_CLOSE_MS = 70
    const val BLINK_HOLD_MS = 20
    const val BLINK_OPEN_MS = 110
    const val DOUBLE_BLINK_PROBABILITY = 0.15f

    /** FNV-1a estable, sin depender del `hashCode` de la plataforma. */
    fun seed(id: String): Int {
        var hash = 0x811C9DC5.toInt()
        id.forEach { char ->
            hash = hash xor char.code
            hash *= 16_777_619
        }
        return hash and 0x7FFF_FFFF
    }

    fun breathingPeriodMs(seed: Int): Int = 2_800 + seed % 800

    fun breathingPhaseMs(seed: Int, periodMs: Int): Int {
        require(periodMs > 0) { "periodMs debe ser > 0" }
        return seed % periodMs
    }

    /** Intervalos entre parpadeos, en milisegundos (2,8–6,4 s). */
    fun blinkIntervalsMs(seed: Int, count: Int): List<Long> {
        require(count >= 1) { "count debe ser >= 1" }
        val random = Random(seed xor 0x51ED270B)
        return List(count) { 2_800L + random.nextLong(3_600L) }
    }

    fun doubleBlink(seed: Int, index: Int): Boolean {
        require(index >= 0) { "index debe ser >= 0" }
        val random = Random(seed xor (0x9E3779B9.toInt() + index * 0x45D9F3B))
        return random.nextFloat() < DOUBLE_BLINK_PROBABILITY
    }

    fun staggerDelayMs(index: Int): Int =
        (index.coerceAtLeast(0).toLong() * STAGGER_STEP_MS)
            .coerceAtMost(STAGGER_CAP_MS.toLong())
            .toInt()

    /**
     * Bucket 1..buckets del blur del teaser. Más partidas dentro del ciclo =
     * menos blur. Se cuantiza para no regenerar el bitmap preblureado por frame.
     */
    fun teaserBlurBucket(
        gamesIntoCycle: Int,
        gamesPerCycle: Int,
        buckets: Int = 4,
    ): Int {
        require(gamesPerCycle >= 1) { "gamesPerCycle debe ser >= 1" }
        require(buckets >= 1) { "buckets debe ser >= 1" }
        val into = Math.floorMod(gamesIntoCycle, gamesPerCycle)
        val progress = into.toFloat() / gamesPerCycle
        val bucket = buckets - floor(progress * buckets).toInt()
        return bucket.coerceIn(1, buckets)
    }

    /** Lado del bitmap preblureado: menos lado = más blur al escalar. */
    fun preblurSidePx(bucket: Int, buckets: Int = 4): Int {
        require(buckets in 1..64) { "buckets debe estar en 1..64: $buckets" }
        val clamped = bucket.coerceIn(1, buckets)
        // Bucket 1 = más cerca = más detalle; bucket alto = más lejos = bitmap
        // más pequeño (y por tanto más difuminado al escalar).
        return 32 + 16 * (buckets - clamped + 1)
    }

    fun ambientSpecs(
        seed: Int,
        count: Int,
        tier: CamadaPerformanceTier = CamadaPerformanceTier.MID,
    ): List<ParticleSpec> {
        if (count <= 0) return emptyList()
        val random = Random(seed xor 0x2545F491)
        return List(count) { index ->
            val kind = when {
                tier == CamadaPerformanceTier.HIGH && index % 3 == 2 -> ParticleKind.PETAL
                index % 2 == 1 -> ParticleKind.FIREFLY
                else -> ParticleKind.DUST
            }
            ParticleSpec(
                angleDeg = random.nextFloat() * 360f,
                speed = 0.2f + random.nextFloat() * 0.6f,
                radius = 0.8f + random.nextFloat() * 1.8f,
                alpha = 0.06f + random.nextFloat() * 0.14f,
                phase = random.nextFloat(),
                colorIndex = random.nextInt(3),
                kind = kind,
                depth = random.nextFloat(),
            )
        }
    }

    fun burstSpecs(seed: Int, count: Int): List<ParticleSpec> {
        if (count <= 0) return emptyList()
        val random = Random(seed xor 0x6C078965)
        val spread = 150f
        return List(count) { index ->
            val base = -90f - spread / 2f + spread * (index + 0.5f) / count
            ParticleSpec(
                angleDeg = base + (random.nextFloat() - 0.5f) * 12f,
                speed = 0.55f + random.nextFloat() * 0.9f,
                radius = 1.8f + random.nextFloat() * 2.6f,
                alpha = 0.5f + random.nextFloat() * 0.5f,
                phase = random.nextFloat(),
                colorIndex = random.nextInt(3),
                kind = ParticleKind.SPARK,
                depth = random.nextFloat(),
            )
        }
    }
}
