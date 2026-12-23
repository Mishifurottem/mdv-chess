package mdv.chess.app.ui.chess

import mdv.chess.core.Move
import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position

/**
 * Movimientos legales atados a la posición que los generó.
 *
 * La UI los guarda en `remember(position)` para no regenerarlos en cada
 * recomposición, pero una clausura puede invocarse después de que la posición
 * cambie (jugada del bot, evento tardío). Usar la lista sin validarla mezcla dos
 * posiciones y produce destinos imposibles, capturas de piezas propias o una
 * fila de atrás bloqueada. Resolverla contra la posición viva antes de usarla
 * conserva la caché y elimina la desincronización.
 */
internal data class LegalMovesSnapshot(val fen: String, val moves: List<Move>)

/** Genera la lista legal y la ata a la FEN de la que salió. */
internal fun snapshotLegalMoves(position: Position): LegalMovesSnapshot =
    LegalMovesSnapshot(position.fen(), MoveGeneratorKt.legalMoves(position))

/**
 * Movimientos de [position]: reutiliza la instantánea solo si pertenece a esa
 * misma posición; si la posición cambió, genera la lista correcta.
 */
internal fun LegalMovesSnapshot.resolve(position: Position): List<Move> =
    if (fen == position.fen()) moves else MoveGeneratorKt.legalMoves(position)
