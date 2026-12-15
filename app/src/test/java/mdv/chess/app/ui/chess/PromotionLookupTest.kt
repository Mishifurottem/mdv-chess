package mdv.chess.app.ui.chess

import mdv.chess.core.MoveGeneratorKt
import mdv.chess.core.Position
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PromotionLookupTest {

    @Test
    fun `encuentra la jugada de promocion por codigo`() {
        val position = Position.INSTANCE.parse("4k3/P7/8/8/8/8/8/4K3 w - - 0 1")
        val candidates = MoveGeneratorKt.legalMoves(position)
            .filter { it.from == 48 && it.to == 56 && it.promotion != null }
        assertTrue("hay 4 promociones", candidates.size == 4)
        assertNotNull("dama encontrada", candidates.firstOrNull { it.promotion?.lowercaseChar() == 'q' })
    }
}
