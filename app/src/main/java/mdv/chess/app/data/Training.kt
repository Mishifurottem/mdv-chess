package mdv.chess.app.data

/**
 * Retrato local del progreso del jugador (sin cuentas ni red) usado para
 * recomendar el siguiente puzzle. Todo se calcula en el dispositivo.
 */
data class TrainingProfile(
    val games: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val puzzleAccuracy: Int = 0,
    /** Precisión (0..100) por categoría con al menos un intento. */
    val categoryAccuracy: Map<PuzzleCategory, Int> = emptyMap(),
)

/**
 * Elige la categoría del siguiente puzzle a partir de las partidas contra el bot
 * y de los puzzles resueltos:
 *
 * 1. Si hay un punto fuerte (>= 80 % de precisión en 3+ intentos), se refuerza esa
 *    categoría; si ya está al 100 %, se sube a la siguiente para progresar.
 * 2. Si no, se ataca la categoría más floja (< 50 %).
 * 3. Sin datos suficientes, se decide por el porcentaje de victorias contra el bot.
 */
fun recommendCategory(profile: TrainingProfile): PuzzleCategory {
    val strong = profile.categoryAccuracy.filter { (_, accuracy) -> accuracy >= 80 }
    if (strong.isNotEmpty()) {
        val best = strong.maxBy { it.value }
        return if (best.value >= 100) nextCategory(best.key) else best.key
    }
    val weak = profile.categoryAccuracy.filter { (_, accuracy) -> accuracy < 50 }
    if (weak.isNotEmpty()) return weak.minBy { it.value }.key

    val decided = profile.wins + profile.losses + profile.draws
    if (decided == 0) return PuzzleCategory.MATE_1
    val winRate = profile.wins.toDouble() / decided
    return when {
        winRate < 0.4 -> PuzzleCategory.MATE_1
        winRate < 0.6 -> PuzzleCategory.MATE_2
        else -> PuzzleCategory.MATE_3
    }
}

/** Siguiente categoría en la progresión de entrenamiento. */
fun nextCategory(category: PuzzleCategory): PuzzleCategory {
    val order = PuzzleCategory.entries
    return order[(order.indexOf(category) + 1).coerceAtMost(order.lastIndex)]
}
