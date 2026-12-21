package mdv.chess.app.ui.cats.logic

import mdv.chess.app.data.characters.CatProfile
import mdv.chess.app.data.characters.CatRoster
import mdv.chess.app.ui.cats.model.CamadaConfig
import mdv.chess.app.ui.cats.model.CamadaProgress

/**
 * Ritmo de desbloqueo de la camada.
 *
 * Regla del brief: se empieza con [CamadaConfig.starterCats] gato(s) y cada
 * bloque completo de [CamadaConfig.gamesPerCycle] partidas se ganan
 * [CamadaConfig.catsPerCycle] más. El rival destacado rota cada
 * [CamadaConfig.rivalRotationGames] partidas.
 *
 * Es lógica pura y de solo lectura: no persiste nada. La presentación
 * (`introduced`) se lleva aparte de lo ya ganado (`earned`) para no confundir
 * “desbloqueado” con “ya presentado al jugador”.
 */
object CamadaRhythm {

    /**
     * Gatos ganados tras [gamesPlayed] partidas válidas, con tope en [rosterSize].
     *
     * Fórmula única: `starter + catsPerCycle · floorDiv(partidas, gamesPerCycle)`.
     * Con la configuración por defecto: 0-2 partidas → 1; 3-5 → 3; 6-8 → 5;
     * 9-11 → 7; 12-14 → 9; 15+ → 11.
     */
    fun earnedCount(
        gamesPlayed: Int,
        rosterSize: Int,
        config: CamadaConfig = CamadaConfig.Default,
    ): Int {
        require(rosterSize >= 1) { "El roster no puede estar vacío" }
        val games = gamesPlayed.coerceAtLeast(0)
        val cycles = Math.floorDiv(games, config.gamesPerCycle).toLong()
        val raw = config.starterCats.toLong() + cycles * config.catsPerCycle
        return raw.coerceIn(1L, rosterSize.toLong()).toInt()
    }

    /** Partidas jugadas dentro del ciclo actual (0 hasta gamesPerCycle-1). */
    fun gamesIntoCycle(gamesPlayed: Int, config: CamadaConfig = CamadaConfig.Default): Int =
        Math.floorMod(gamesPlayed.coerceAtLeast(0), config.gamesPerCycle)

    /**
     * Progreso completo. [introduced] se acota a lo ganado: nunca se muestra un
     * gato que no corresponda.
     */
    fun progress(
        gamesPlayed: Int,
        introduced: Int,
        rosterSize: Int = CatRoster.all.size,
        config: CamadaConfig = CamadaConfig.Default,
    ): CamadaProgress {
        require(rosterSize >= 1) { "El roster no puede estar vacío" }
        val games = gamesPlayed.coerceAtLeast(0)
        val earned = earnedCount(games, rosterSize, config)
        val shown = introduced.coerceIn(0, earned)
        val into = gamesIntoCycle(games, config)
        val complete = earned >= rosterSize
        return CamadaProgress(
            gamesPlayed = games,
            earned = earned,
            introduced = shown,
            pending = earned - shown,
            gamesIntoCycle = into,
            gamesToNextUnlock = if (complete) null else config.gamesPerCycle - into,
            complete = complete,
        )
    }

    /**
     * Gato destacado (rival) del slot actual.
     *
     * La rotación es **estable dentro del slot**: el conjunto se ancla al inicio
     * del slot ([anchor]) y se recorre en orden de roster. No depende de la
     * instantánea del jugador ni de cuántos gatos se hayan presentado ya: un
     * cambio de `introduced` a mitad de ciclo no cambia al rival. La adaptación
     * al estilo ocurre al jugar (`CatPatternAdapter`).
     */
    fun featured(
        gamesPlayed: Int,
        roster: List<CatProfile> = CatRoster.all,
        config: CamadaConfig = CamadaConfig.Default,
    ): CatProfile {
        require(roster.isNotEmpty()) { "El roster no puede estar vacío" }
        val games = gamesPlayed.coerceAtLeast(0)
        val slot = Math.floorDiv(games, config.rivalRotationGames)
        val anchor = slot * config.rivalRotationGames
        val pool = roster.take(earnedCount(anchor, roster.size, config))
        return pool[Math.floorMod(slot, pool.size)]
    }
}
