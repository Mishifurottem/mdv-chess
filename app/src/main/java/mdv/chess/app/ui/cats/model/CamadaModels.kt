package mdv.chess.app.ui.cats.model

/**
 * Estado de presentación de un gato dentro de la camada.
 *
 * El estado nunca depende solo de la animación: [SEALED] y [TEASED] también se
 * distinguen por texto, forma y opacidad.
 */
enum class CamadaStage {
    /** Aún lejos: silueta tenue y candado. */
    SEALED,

    /** Es el siguiente: silueta reconocible con blur progresivo. */
    TEASED,

    /** Ya forma parte de la colección: retrato a color y animaciones idle. */
    REVEALED,
    ;

    val isVisible: Boolean get() = this != SEALED

    /**
     * Alpha de tinta de la silueta. El teaser se dibuja muy tenue (22 %); el
     * contenedor sellado aplica además su propia opacidad global.
     */
    val silhouetteInk: Float
        get() = when (this) {
            SEALED -> 1f
            TEASED -> 0.24f
            REVEALED -> 1f
        }
}

/** Capas de dibujo, en orden de pintado (de abajo hacia arriba). */
enum class CamadaLayer {
    BACKDROP,
    SILHOUETTE,
    BLOOM,
    FACE,
    AMBIENT,
    BURST,
    ;

    companion object {
        val All: Set<CamadaLayer> = entries.toSet()
    }
}

/** Nivel de rendimiento del dispositivo. Se elige conservadoramente. */
enum class CamadaPerformanceTier { LOW, MID, HIGH }

/** Cómo se resuelve el difuminado del teaser. */
enum class CamadaBlurMode {
    /** `Modifier.blur` (RenderEffect), solo API ≥ 31 y tier no bajo. */
    NATIVE,

    /** Bitmap propio ya reducido y escalado con filtro bilineal (API 26+). */
    PREBLURRED,

    /** Velo translúcido: el más barato, para gama muy baja. */
    VEIL,
}

/** Marcado del pelaje: da identidad a cada gato sin necesitar assets. */
enum class CatMarking { PLAIN, TABBY, TUXEDO, MASK, PATCH, SIAMESE, SPOTTED, CALICO }

/**
 * Parámetros del ritmo de la camada.
 *
 * Con los valores del brief (1 gato inicial, 2 por ciclo de 3 partidas) la
 * colección de 11 gatos se completa a las 15 partidas. Son parámetros, no
 * constantes escondidas: se pueden calibrar sin tocar la lógica.
 */
data class CamadaConfig(
    val starterCats: Int = 1,
    val catsPerCycle: Int = 2,
    val gamesPerCycle: Int = 3,
    val rivalRotationGames: Int = 4,
) {
    init {
        require(starterCats >= 1) { "starterCats debe ser >= 1" }
        require(catsPerCycle >= 1) { "catsPerCycle debe ser >= 1" }
        require(gamesPerCycle >= 1) { "gamesPerCycle debe ser >= 1" }
        require(rivalRotationGames >= 1) { "rivalRotationGames debe ser >= 1" }
    }

    companion object {
        val Default = CamadaConfig()
    }
}

/** Foto inmutable del progreso de la camada en un momento dado. */
data class CamadaProgress(
    val gamesPlayed: Int,
    val earned: Int,
    val introduced: Int,
    val pending: Int,
    val gamesIntoCycle: Int,
    val gamesToNextUnlock: Int?,
    val complete: Boolean,
) {
    init {
        require(gamesPlayed >= 0)
        require(earned >= 0)
        require(introduced in 0..earned)
        require(pending == earned - introduced)
        require(gamesIntoCycle >= 0)
        require(gamesToNextUnlock == null || gamesToNextUnlock > 0)
    }

    /** Todos ganados **y** presentados: la camada está realmente completa. */
    val allIntroduced: Boolean get() = complete && pending == 0
}

/** Familia visual de una partícula: cada una tiene una intención distinta. */
enum class ParticleKind { DUST, FIREFLY, SPARK, PETAL }

/**
 * Especificación inmutable de una partícula. Se calcula una vez y se reutiliza
 * en cada frame: el dibujo solo deriva posición/alpha de estos valores.
 */
data class ParticleSpec(
    val angleDeg: Float,
    val speed: Float,
    val radius: Float,
    val alpha: Float,
    val phase: Float,
    val colorIndex: Int,
    val kind: ParticleKind = ParticleKind.DUST,
    val depth: Float = 0.5f,
) {
    init {
        require(speed > 0f)
        require(radius > 0f)
        require(alpha in 0f..1f)
        require(phase in 0f..1f)
        require(colorIndex >= 0)
        require(depth in 0f..1f) { "depth fuera de 0..1: $depth" }
    }
}

/** Presupuesto de animación para un tier: todo lo caro es opcional. */
data class CamadaBudget(
    val tier: CamadaPerformanceTier,
    val blurMode: CamadaBlurMode,
    val ambientParticles: Int,
    val burstParticles: Int,
    val animatedCards: Int,
) {
    init {
        require(ambientParticles >= 0)
        require(burstParticles >= 0)
        require(animatedCards >= 0)
    }
}
