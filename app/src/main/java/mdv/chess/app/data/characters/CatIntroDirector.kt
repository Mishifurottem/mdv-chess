package mdv.chess.app.data.characters

/**
 * Presentación gradual y rotación de los gatos.
 *
 * - **Sin agobiar**: los gatos se van conociendo poco a poco. Al empezar ya
 *   conoces uno y cada [GAMES_PER_INTRODUCTION] partidas aparece uno nuevo.
 * - **Rotación periódica**: el rival destacado cambia cada [ROTATION_GAMES]
 *   partidas.
 * - **Fuera de la zona de confort**: dentro de cada ciclo se priorizan los
 *   gatos que más te retan según tu estilo (precisión de puzzles y victorias).
 *
 * Todo es determinista a partir de las partidas jugadas y la instantánea del
 * jugador: no necesita persistencia extra ni escribe nada.
 */
object CatIntroDirector {

    const val GAMES_PER_INTRODUCTION = 3
    const val ROTATION_GAMES = 4

    /** Gatos conocidos tras [gamesPlayed] partidas (siempre al menos uno). */
    fun metCount(gamesPlayed: Int, rosterSize: Int = CatRoster.all.size): Int =
        (Math.floorDiv(gamesPlayed.coerceAtLeast(0), GAMES_PER_INTRODUCTION) + 1)
            .coerceIn(1, rosterSize)

    fun metCats(gamesPlayed: Int, roster: List<CatProfile> = CatRoster.all): List<CatProfile> =
        roster.take(metCount(gamesPlayed, roster.size))

    /** Gatos que ya se ganaron pero aún no se han presentado. */
    fun pendingIntroductions(gamesPlayed: Int, introduced: Int, roster: List<CatProfile> = CatRoster.all): Int =
        (metCount(gamesPlayed, roster.size) - introduced).coerceAtLeast(0)

    /** Gatos que ya forman parte de la colección visible. */
    fun introducedCats(gamesPlayed: Int, introduced: Int, roster: List<CatProfile> = CatRoster.all): List<CatProfile> =
        roster.take(metCount(gamesPlayed, roster.size).coerceAtMost(introduced.coerceAtLeast(0)))

    /** Siguiente gato por conocer, mostrado como silueta misteriosa. */
    fun nextTeaser(gamesPlayed: Int, roster: List<CatProfile> = CatRoster.all): CatProfile? =
        roster.getOrNull(metCount(gamesPlayed, roster.size))

    /**
     * Cuánto te saca de la zona un gato. Con poca precisión demuestra reta la
     * técnica; cuando ya dominas, reta el caos (agresividad y juego).
     */
    fun challengeScore(cat: CatProfile, snapshot: PlayerSnapshot): Int {
        val pressure = comfortPressure(snapshot)
        val tactical = cat.knobs.precision + cat.tacticalFloor / 2
        val chaos = cat.knobs.playfulness + cat.knobs.aggression
        return if (pressure < 50) tactical * 2 + chaos / 2 else chaos * 2 + tactical / 2
    }

    /** 0..100: qué cómodo estás hoy con tu nivel mostrado. */
    fun comfortPressure(snapshot: PlayerSnapshot): Int {
        val puzzleAccuracy = if (snapshot.puzzlesAttempted > 0) {
            snapshot.puzzlesSolved * 100 / snapshot.puzzlesAttempted
        } else {
            50
        }
        val winRate = if (snapshot.games > 0) snapshot.wins * 100 / snapshot.games else 50
        return ((puzzleAccuracy + winRate) / 2).coerceIn(0, 100)
    }

    /**
     * Gato destacado de la partida: rota cada [ROTATION_GAMES] partidas entre
     * los ya conocidos, ordenados de más a menos desafiante.
     */
    fun featured(
        gamesPlayed: Int,
        snapshot: PlayerSnapshot,
        roster: List<CatProfile> = CatRoster.all,
    ): CatProfile {
        val met = metCats(gamesPlayed, roster)
        if (met.size == 1) return met.first()
        val ranked = met.sortedWith(
            compareByDescending<CatProfile> { challengeScore(it, snapshot) }.thenBy { it.id },
        )
        val slot = Math.floorDiv(gamesPlayed.coerceAtLeast(0), ROTATION_GAMES)
        return ranked[Math.floorMod(slot, ranked.size)]
    }
}
