package mdv.chess.app.data.characters

/**
 * Las 5 perillas de personalidad de un gato (0..100).
 *
 * Modulan cómo juega y cómo reacciona, pero nunca por debajo de su
 * [CatProfile.tacticalFloor].
 */
data class CatKnobs(
    /** Preferencia por el ataque y las capturas. */
    val aggression: Int,
    /** Exactitud de cálculo: profundidad efectiva y riesgo de error. */
    val precision: Int,
    /** Tiempo de reflexión por jugada. */
    val patience: Int,
    /** Variedad y ganas de explorar jugadas distintas. */
    val playfulness: Int,
    /** Sensibilidad al estado del jugador (pistas, ánimo). */
    val empathy: Int,
) {
    init {
        listOf(aggression, precision, patience, playfulness, empathy).forEach {
            require(it in 0..100) { "Perilla fuera de 0..100: $it" }
        }
    }
}

/**
 * Perfil de un gato base.
 *
 * `tacticalFloor` es explícito y por gato: el mínimo táctico que se aplica
 * aunque las perillas digan lo contrario (un gato despistado nunca cuelga una
 * pieza de mate en 1 por "personalidad").
 */
data class CatProfile(
    val id: String,
    val name: String,
    val knobs: CatKnobs,
    val tacticalFloor: Int,
    val baseEmotion: CatEmotion,
    val specialty: String,
    val description: String,
) {
    init {
        require(id.matches(Regex("^[a-z][a-z0-9-]*$"))) { "id de gato inválido: $id" }
        require(tacticalFloor in 0..100) { "tacticalFloor fuera de 0..100" }
    }

    /** Precisión efectiva: la perilla nunca puede perforar el suelo táctico. */
    val effectivePrecision: Int get() = maxOf(knobs.precision, tacticalFloor)

    /** Ajustes de juego derivados de las perillas, ya limitados por el suelo. */
    fun playStyle(): CatPlayStyle {
        val precision = effectivePrecision
        return CatPlayStyle(
            depthBias = ((precision - 50) / 25).coerceIn(-2, 2),
            timeBudgetFactor = (0.5f + knobs.patience / 100f).coerceIn(0.5f, 1.5f),
            // El suelo táctico también acota el riesgo de error.
            blunderRisk = ((100 - precision) / 100f) * (0.5f + knobs.playfulness / 200f),
            aggressionBonusCp = (knobs.aggression - 50) * 2,
        )
    }
}

/** Parámetros que un gato aportaría a una búsqueda del motor. */
data class CatPlayStyle(
    /** Profundidad extra (o recorte) respecto a la base del nivel. */
    val depthBias: Int,
    /** Multiplicador del presupuesto de tiempo. */
    val timeBudgetFactor: Float,
    /** Probabilidad de elegir una jugada no óptima entre las legales. */
    val blunderRisk: Float,
    /** Sesgo de evaluación hacia posiciones agresivas (centipeones). */
    val aggressionBonusCp: Int,
)

/**
 * Los 11 gatos base.
 *
 * Orden estable = orden del roster (se usa para rotación y para sembrar la BD).
 * Las perillas son valores iniciales `DEFAULT_TUNABLE`: se pueden ajustar sin
 * tocar la lógica.
 */
object CatRoster {

    val RULO = CatProfile(
        id = "rulo",
        name = "Hyper",
        knobs = CatKnobs(aggression = 60, precision = 55, patience = 40, playfulness = 85, empathy = 70),
        tacticalFloor = 55,
        baseEmotion = CatEmotion.HAPPY,
        specialty = "Juguetón",
        description = "Curioso y juguetón: explora líneas raras antes de decidirse.",
    )

    val CHISMOSO = CatProfile(
        id = "chismoso",
        name = "Michis Moso",
        knobs = CatKnobs(aggression = 45, precision = 60, patience = 55, playfulness = 75, empathy = 80),
        tacticalFloor = 60,
        baseEmotion = CatEmotion.HAPPY,
        specialty = "Charlatán",
        description = "Opina de todo y reacciona a cada jugada del jugador.",
    )

    val NOCTIS = CatProfile(
        id = "noctis",
        name = "Chucho",
        knobs = CatKnobs(aggression = 50, precision = 85, patience = 80, playfulness = 35, empathy = 40),
        tacticalFloor = 80,
        baseEmotion = CatEmotion.FOCUSED,
        specialty = "Sigiloso",
        description = "Nocturno y calculador: castiga cualquier descuido táctico.",
    )

    val CHETO = CatProfile(
        id = "cheto",
        name = "Cheto",
        knobs = CatKnobs(aggression = 70, precision = 65, patience = 35, playfulness = 70, empathy = 45),
        tacticalFloor = 65,
        baseEmotion = CatEmotion.CALM,
        specialty = "Tramposo",
        description = "Busca el truco: sacrificios dudosos que a veces funcionan.",
    )

    val TAMAL = CatProfile(
        id = "tamal",
        name = "Mr. Albóndiga",
        knobs = CatKnobs(aggression = 25, precision = 50, patience = 90, playfulness = 40, empathy = 60),
        tacticalFloor = 50,
        baseEmotion = CatEmotion.SLEEPY,
        specialty = "Somnoliento",
        description = "Lento y tranquilo; piensa mucho y se duerme a mitad de partida.",
    )

    val RUBICO = CatProfile(
        id = "rubico",
        name = "Pi Signo",
        knobs = CatKnobs(aggression = 40, precision = 90, patience = 70, playfulness = 30, empathy = 50),
        tacticalFloor = 85,
        baseEmotion = CatEmotion.FOCUSED,
        specialty = "Analista",
        description = "Ajedrecista frío: la línea más precisa, sin distracciones.",
    )

    val TOSTADA = CatProfile(
        id = "tostada",
        name = "Melocotón",
        knobs = CatKnobs(aggression = 30, precision = 45, patience = 85, playfulness = 55, empathy = 65),
        tacticalFloor = 45,
        baseEmotion = CatEmotion.SLEEPY,
        specialty = "Relajada",
        description = "Tranquila como pan tostado; juega sin prisa y sin rencor.",
    )

    val COPITO = CatProfile(
        id = "copito",
        name = "Nieves",
        knobs = CatKnobs(aggression = 35, precision = 55, patience = 60, playfulness = 65, empathy = 75),
        tacticalFloor = 55,
        baseEmotion = CatEmotion.CALM,
        specialty = "Tierno",
        description = "Suave y empático: ajusta su nivel cuando te ve frustrado.",
    )

    val TURBO = CatProfile(
        id = "turbo",
        name = "Pin Pon",
        knobs = CatKnobs(aggression = 80, precision = 50, patience = 15, playfulness = 80, empathy = 35),
        tacticalFloor = 45,
        baseEmotion = CatEmotion.EXCITED,
        specialty = "Impulsivo",
        description = "Rápido e impulsivo: ataca antes de terminar de mirar el tablero.",
    )

    val SARDINA = CatProfile(
        id = "sardina",
        name = "El Babas",
        knobs = CatKnobs(aggression = 55, precision = 75, patience = 50, playfulness = 60, empathy = 50),
        tacticalFloor = 70,
        baseEmotion = CatEmotion.CALM,
        specialty = "Escurridiza",
        description = "Esquiva el peligro: encuentra la única jugada que salva.",
    )

    val MOPA = CatProfile(
        id = "mopa",
        name = "Copi",
        knobs = CatKnobs(aggression = 40, precision = 70, patience = 75, playfulness = 45, empathy = 55),
        tacticalFloor = 65,
        baseEmotion = CatEmotion.FOCUSED,
        specialty = "Ordenada",
        description = "Limpia las tablas: convierte posiciones igualadas en técnicas.",
    )

    val all: List<CatProfile> = listOf(
        RULO, CHISMOSO, NOCTIS, CHETO, TAMAL, RUBICO, TOSTADA, COPITO, TURBO, SARDINA, MOPA,
    )

    init {
        require(all.size == 11) { "El roster base tiene 11 gatos" }
        require(all.map { it.id }.toSet().size == all.size) { "ids de gato duplicados" }
        require(all.map { it.name }.toSet().size == all.size) { "nombres de gato duplicados" }
    }

    fun byId(id: String): CatProfile? = all.firstOrNull { it.id == id }
}
