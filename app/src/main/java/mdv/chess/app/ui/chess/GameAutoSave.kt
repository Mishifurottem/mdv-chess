package mdv.chess.app.ui.chess

/**
 * Regla de autoguardado al abandonar una partida sin terminarla.
 *
 * Solo se guarda si hay una partida empezada, con jugadas y sin resultado
 * (las terminadas ya se guardan al finalizar) y solo una vez.
 */
object GameAutoSave {

    fun shouldSave(
        started: Boolean,
        moves: Int,
        finished: Boolean,
        alreadySaved: Boolean,
    ): Boolean = started && moves > 0 && !finished && !alreadySaved

    fun title(moves: Int): String = "Partida abandonada · $moves jugadas"
}
