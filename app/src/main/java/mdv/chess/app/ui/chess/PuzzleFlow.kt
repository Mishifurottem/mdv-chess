package mdv.chess.app.ui.chess

/** Utilidades puras del flujo de puzzles (sin Compose, testeables en JVM). */
object PuzzleFlow {

    /** Compara jugadas UCI por su prefijo de 4 caracteres sin lanzar con cadenas cortas. */
    fun sameMove(a: String, b: String): Boolean =
        a.take(4).equals(b.take(4), ignoreCase = true)

    /**
     * Siguiente índice no visto dando la vuelta al pool, o null si el pool está vacío
     * o todos sus títulos ya se vieron.
     */
    fun nextUnseen(titles: List<String>, start: Int, seen: Set<String>): Int? {
        if (titles.isEmpty()) return null
        val s = start.coerceIn(titles.indices)
        for (i in 1..titles.size) {
            val cand = (s + i) % titles.size
            if (titles[cand] !in seen) return cand
        }
        return null
    }
}
