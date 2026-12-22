package mdv.chess.app.ui.cats.logic

import mdv.chess.app.ui.cats.model.CamadaBlurMode
import mdv.chess.app.ui.cats.model.CamadaLayer
import mdv.chess.app.ui.cats.model.CamadaPerformanceTier
import mdv.chess.app.ui.cats.model.CamadaStage
import mdv.chess.app.ui.cats.model.ParticleKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CamadaSystemsTest {

    // ---- Rendimiento -------------------------------------------------------

    @Test
    fun `el tier es conservador en gama baja`() {
        assertEquals(CamadaPerformanceTier.LOW, CamadaPerformance.tierFor(36, true, 420))
        assertEquals(CamadaPerformanceTier.LOW, CamadaPerformance.tierFor(36, false, 320))
        assertEquals(CamadaPerformanceTier.MID, CamadaPerformance.tierFor(26, false, 390))
        assertEquals(CamadaPerformanceTier.HIGH, CamadaPerformance.tierFor(36, false, 420))
    }

    @Test
    fun `el blur nativo solo se usa en API 31 o superior y tier no bajo`() {
        assertEquals(CamadaBlurMode.NATIVE, CamadaPerformance.blurModeFor(31, CamadaPerformanceTier.MID, false))
        assertEquals(CamadaBlurMode.NATIVE, CamadaPerformance.blurModeFor(36, CamadaPerformanceTier.HIGH, false))
        assertEquals(CamadaBlurMode.PREBLURRED, CamadaPerformance.blurModeFor(26, CamadaPerformanceTier.MID, false))
        assertEquals(CamadaBlurMode.PREBLURRED, CamadaPerformance.blurModeFor(30, CamadaPerformanceTier.MID, false))
        assertEquals(CamadaBlurMode.PREBLURRED, CamadaPerformance.blurModeFor(36, CamadaPerformanceTier.LOW, false))
        assertEquals(CamadaBlurMode.VEIL, CamadaPerformance.blurModeFor(26, CamadaPerformanceTier.LOW, true))
    }

    @Test
    fun `el presupuesto crece con el tier y nunca es negativo`() {
        val low = CamadaPerformance.budgetFor(CamadaPerformanceTier.LOW, 26, true)
        val mid = CamadaPerformance.budgetFor(CamadaPerformanceTier.MID, 36, false)
        val high = CamadaPerformance.budgetFor(CamadaPerformanceTier.HIGH, 36, false)
        assertTrue(low.ambientParticles <= mid.ambientParticles)
        assertTrue(mid.ambientParticles <= high.ambientParticles)
        assertTrue(low.burstParticles <= mid.burstParticles)
        assertTrue(mid.burstParticles <= high.burstParticles)
        assertTrue(low.animatedCards <= mid.animatedCards)
        assertTrue(mid.animatedCards <= high.animatedCards)
        assertEquals(0, low.ambientParticles)
    }

    @Test
    fun `el radio de blur baja con el tier`() {
        assertTrue(
            CamadaPerformance.maxTeaserBlurDp(CamadaPerformanceTier.LOW) <
                CamadaPerformance.maxTeaserBlurDp(CamadaPerformanceTier.HIGH),
        )
    }

    // ---- Visibilidad y accesibilidad ---------------------------------------

    @Test
    fun `el movimiento reducido viene del usuario, del sistema o del preview`() {
        assertFalse(CamadaVisibility.reducedMotionRequested(false, 1f, false))
        assertTrue(CamadaVisibility.reducedMotionRequested(true, 1f, false))
        assertTrue(CamadaVisibility.reducedMotionRequested(false, 0f, false))
        assertTrue(CamadaVisibility.reducedMotionRequested(false, 1f, true))
    }

    @Test
    fun `la visibilidad del retrato intersecta el viewport`() {
        assertTrue(CamadaVisibility.isPortraitVisible(0f, 100f, 1_000f))
        assertTrue(CamadaVisibility.isPortraitVisible(-50f, 50f, 1_000f))
        assertTrue(CamadaVisibility.isPortraitVisible(950f, 1_050f, 1_000f))
        assertFalse(CamadaVisibility.isPortraitVisible(1_000f, 1_100f, 1_000f))
        assertFalse(CamadaVisibility.isPortraitVisible(-100f, -1f, 1_000f))
        assertFalse(CamadaVisibility.isPortraitVisible(0f, 100f, 0f))
    }

    @Test
    fun `el movimiento reducido apaga las particulas`() {
        val all = CamadaLayer.All
        assertEquals(all, CamadaVisibility.effectiveLayers(all, reducedMotion = false))
        val reduced = CamadaVisibility.effectiveLayers(all, reducedMotion = true)
        assertFalse(CamadaLayer.AMBIENT in reduced)
        assertFalse(CamadaLayer.BURST in reduced)
        assertTrue(CamadaLayer.FACE in reduced)
    }

    // ---- Movimiento --------------------------------------------------------

    @Test
    fun `la semilla es estable y distinta por gato`() {
        assertEquals(CamadaMotion.seed("rulo"), CamadaMotion.seed("rulo"))
        assertNotEquals(CamadaMotion.seed("rulo"), CamadaMotion.seed("noctis"))
        assertTrue(CamadaMotion.seed("mopa") >= 0)
    }

    @Test
    fun `la respiracion tiene periodo y fase validos`() {
        for (cat in listOf("rulo", "noctis", "mopa")) {
            val seed = CamadaMotion.seed(cat)
            val period = CamadaMotion.breathingPeriodMs(seed)
            assertTrue(period in 2_800..3_599)
            val phase = CamadaMotion.breathingPhaseMs(seed, period)
            assertTrue(phase in 0 until period)
        }
    }

    @Test
    fun `el plan de parpadeo es determinista y esta en rango`() {
        val seed = CamadaMotion.seed("tamal")
        val first = CamadaMotion.blinkIntervalsMs(seed, 8)
        val second = CamadaMotion.blinkIntervalsMs(seed, 8)
        assertEquals(first, second)
        assertEquals(8, first.size)
        first.forEach { assertTrue("intervalo $it", it in 2_800L..6_399L) }
        assertNotEquals(first, CamadaMotion.blinkIntervalsMs(CamadaMotion.seed("turbo"), 8))
    }

    @Test
    fun `el doble parpadeo aparece a veces y es estable`() {
        val seed = CamadaMotion.seed("cheto")
        val hits = (0 until 40).count { CamadaMotion.doubleBlink(seed, it) }
        assertTrue("doble parpadeos: $hits", hits in 1..20)
        assertEquals(CamadaMotion.doubleBlink(seed, 3), CamadaMotion.doubleBlink(seed, 3))
    }

    @Test
    fun `el stagger crece y se corta en el tope`() {
        assertEquals(0, CamadaMotion.staggerDelayMs(0))
        assertEquals(70, CamadaMotion.staggerDelayMs(1))
        assertEquals(CamadaMotion.STAGGER_CAP_MS, CamadaMotion.staggerDelayMs(10))
        assertEquals(CamadaMotion.STAGGER_CAP_MS, CamadaMotion.staggerDelayMs(Int.MAX_VALUE))
        assertEquals(0, CamadaMotion.staggerDelayMs(-3))
    }

    @Test
    fun `la silueta del teaser es mas tenue que la revelada`() {
        assertEquals(0.24f, CamadaStage.TEASED.silhouetteInk, 0.0001f)
        assertEquals(1f, CamadaStage.REVEALED.silhouetteInk, 0.0001f)
    }

    @Test
    fun `el bucket de blur baja al acercarse el desbloqueo`() {
        assertEquals(4, CamadaMotion.teaserBlurBucket(0, 3))
        assertEquals(3, CamadaMotion.teaserBlurBucket(1, 3))
        assertEquals(2, CamadaMotion.teaserBlurBucket(2, 3))
        assertEquals(3, CamadaMotion.teaserBlurBucket(4, 3))
        assertEquals(4, CamadaMotion.teaserBlurBucket(9, 3))
    }

    @Test
    fun `el bitmap preblureado se acota por arriba`() {
        assertEquals(CamadaMotion.preblurSidePx(4), CamadaMotion.preblurSidePx(9))
    }

    @Test
    fun `las particulas son deterministas y estan en rango`() {
        val seed = CamadaMotion.seed("copito")
        val ambient = CamadaMotion.ambientSpecs(seed, 5)
        val burst = CamadaMotion.burstSpecs(seed, 8)
        assertEquals(ambient, CamadaMotion.ambientSpecs(seed, 5))
        assertEquals(burst, CamadaMotion.burstSpecs(seed, 8))
        assertEquals(5, ambient.size)
        assertEquals(8, burst.size)
        (ambient + burst).forEach {
            assertTrue(it.alpha in 0f..1f)
            assertTrue(it.phase in 0f..1f)
            assertTrue(it.speed > 0f)
            assertTrue(it.radius > 0f)
            assertTrue(it.colorIndex in 0..2)
            assertTrue(it.depth in 0f..1f)
        }
        assertTrue(CamadaMotion.ambientSpecs(seed, 0).isEmpty())
        assertTrue(CamadaMotion.burstSpecs(seed, -2).isEmpty())
    }

    @Test
    fun `las particulas cambian de familia por tier`() {
        val seed = CamadaMotion.seed("copito")
        assertTrue(
            CamadaMotion.ambientSpecs(seed, 5, CamadaPerformanceTier.MID)
                .none { it.kind == ParticleKind.PETAL },
        )
        assertTrue(
            CamadaMotion.ambientSpecs(seed, 5, CamadaPerformanceTier.HIGH)
                .any { it.kind == ParticleKind.PETAL },
        )
        assertTrue(CamadaMotion.burstSpecs(seed, 8).all { it.kind == ParticleKind.SPARK })
    }

    @Test
    fun `el blur nativo jamas aparece antes de API 31`() {
        for (sdk in listOf(26, 30)) {
            for (tier in CamadaPerformanceTier.entries) {
                for (lowRam in listOf(true, false)) {
                    assertNotEquals(
                        "sdk=$sdk tier=$tier lowRam=$lowRam",
                        CamadaBlurMode.NATIVE,
                        CamadaPerformance.blurModeFor(sdk, tier, lowRam),
                    )
                }
            }
        }
        assertEquals(
            CamadaBlurMode.VEIL,
            CamadaPerformance.blurModeFor(31, CamadaPerformanceTier.LOW, true),
        )
    }

    @Test
    fun `el bucket de blur es monotono y tolera negativos`() {
        val buckets = (0..2).map { CamadaMotion.teaserBlurBucket(it, 3) }
        assertEquals(listOf(4, 3, 2), buckets)
        assertTrue(buckets.zipWithNext().all { (a, b) -> a >= b })
        assertEquals(2, CamadaMotion.teaserBlurBucket(-1, 3))
    }

    @Test
    fun `el lado del preblur se acota y decrece con el blur`() {
        assertEquals(96, CamadaMotion.preblurSidePx(1))
        assertEquals(48, CamadaMotion.preblurSidePx(4))
        assertEquals(96, CamadaMotion.preblurSidePx(0))
        assertEquals(48, CamadaMotion.preblurSidePx(99))
        assertTrue(CamadaMotion.preblurSidePx(1) > CamadaMotion.preblurSidePx(4))
        assertThrows(IllegalArgumentException::class.java) { CamadaMotion.preblurSidePx(1, buckets = 0) }
        assertThrows(IllegalArgumentException::class.java) { CamadaMotion.preblurSidePx(1, buckets = 65) }
    }

    @Test
    fun `las entradas sin sentido fallan`() {
        assertThrows(IllegalArgumentException::class.java) { CamadaMotion.breathingPhaseMs(1, 0) }
        assertThrows(IllegalArgumentException::class.java) { CamadaMotion.blinkIntervalsMs(1, 0) }
        assertThrows(IllegalArgumentException::class.java) { CamadaMotion.teaserBlurBucket(0, 0) }
    }
}
