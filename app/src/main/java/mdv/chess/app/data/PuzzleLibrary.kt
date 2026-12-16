package mdv.chess.app.data

/** Categorías de entrenamiento. */
enum class PuzzleCategory(val label: String) {
    MATE_1("Mate en 1"),
    MATE_2("Mate en 2"),
    MATE_3("Mate en 3"),
    TACTICS("Tácticas"),
    ENDGAMES("Finales"),
}

/** Puzzle offline: FEN, primera jugada solución (pista) y tipo. */
data class ChessPuzzle(
    val category: PuzzleCategory,
    val title: String,
    val fen: String,
    val solution: String,
    val mateIn: Int = 0,
    /**
     * Línea completa de la solución en UCI desde esta posición (jugada del
     * usuario, respuesta del rival, ...). Vacía si solo hay una jugada.
     */
    val line: List<String> = emptyList(),
)

/**
 * Colección local verificada con python-chess durante el desarrollo:
 * todos los mate en N son mate forzado en N y las tácticas tienen la jugada legal.
 * Orden fijo: categoría, número de jugadas de mate y título (regresión en
 * `PuzzleLibraryTest`).
 */
val PuzzleLibrary: List<ChessPuzzle> = listOf(
    // Mate en 1 (clásicos)
    ChessPuzzle(PuzzleCategory.MATE_1, "Mate del loco", "rnbqkbnr/pppp1ppp/8/4p3/6P1/5P2/PPPPP2P/RNBQKBNR b KQkq - 0 2", "d8h4", 1, line = listOf("d8h4")),
    ChessPuzzle(PuzzleCategory.MATE_1, "Mate trasero", "6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 1", "a1a8", 1, line = listOf("a1a8")),
    ChessPuzzle(PuzzleCategory.MATE_1, "Mate del erudito", "r1bqkbnr/pppp1ppp/2n5/4p3/2B1P3/5Q2/PPPP1PPP/RNB1K1NR w KQkq - 4 4", "f3f7", 1, line = listOf("f3f7")),
    ChessPuzzle(PuzzleCategory.MATE_1, "Mate ahogado", "6rk/6pp/8/6N1/8/8/8/6K1 w - - 0 1", "g5f7", 1, line = listOf("g5f7")),
    ChessPuzzle(PuzzleCategory.MATE_1, "Escalera", "k7/8/1K6/8/8/8/8/7R w - - 0 1", "h1h8", 1, line = listOf("h1h8")),
    ChessPuzzle(PuzzleCategory.MATE_1, "Dama y rey", "k7/8/1K6/8/8/8/8/7Q w - - 0 1", "h1h8", 1, line = listOf("h1h8")),

    // Mate en 2 (verificados)
    ChessPuzzle(PuzzleCategory.MATE_2, "Dama activa", "8/2K2Q2/8/k7/8/8/8/8 w - - 0 1", "f7b3", 2, line = listOf("f7b3", "a5a6", "b3b6")),
    ChessPuzzle(PuzzleCategory.MATE_2, "Rey en el centro", "8/8/3K4/8/k7/8/1Q6/8 w - - 0 1", "d6c6", 2, line = listOf("d6c6", "a4a5", "b2b5")),
    ChessPuzzle(PuzzleCategory.MATE_2, "Dama y rey al borde", "8/8/8/8/k7/2K4Q/8/8 w - - 0 1", "h3h5", 2, line = listOf("h3h5", "a4a3", "h5a5")),

    // Mate en 3 (verificados)
    ChessPuzzle(PuzzleCategory.MATE_3, "Técnica de dama I", "k7/8/8/1Q6/3K4/8/8/8 w - - 0 1", "d4d5", 3, line = listOf("d4d5", "a8a7", "d5c6", "a7a8", "b5b7")),
    ChessPuzzle(PuzzleCategory.MATE_3, "Técnica de dama II", "8/8/8/8/2Q5/8/1K1k4/8 w - - 0 1", "c4e4", 3, line = listOf("c4e4", "d2d1", "b2c3", "d1c1", "e4e1")),
    ChessPuzzle(PuzzleCategory.MATE_3, "Técnica de dama III", "8/8/8/5K2/8/6k1/Q7/8 w - - 0 1", "a2e2", 3, line = listOf("a2e2", "g3h4", "e2e3", "h4h5", "e3h3")),

    // Tácticas (jugada legal verificada)
    ChessPuzzle(PuzzleCategory.TACTICS, "Horquilla de caballo", "4k3/8/8/3q4/6N1/8/8/4K3 w - - 0 1", "g4f6"),
    ChessPuzzle(PuzzleCategory.TACTICS, "Captura al jaque", "4k3/8/8/8/8/8/4r3/4KQ2 w - - 0 1", "f1e2"),

    // Finales
    ChessPuzzle(PuzzleCategory.ENDGAMES, "Dama y rey: borde", "8/8/8/8/k7/2K4Q/8/8 w - - 0 1", "h3h5", 2, line = listOf("h3h5", "a4a3", "h5a5")),
    ChessPuzzle(PuzzleCategory.ENDGAMES, "Dama y rey: centro", "8/8/3K4/8/k7/8/1Q6/8 w - - 0 1", "d6c6", 2, line = listOf("d6c6", "a4a5", "b2b5")),
).sortedWith(compareBy({ it.category.ordinal }, { it.mateIn }, { it.title }))
