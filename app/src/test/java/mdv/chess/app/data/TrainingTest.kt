package mdv.chess.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class TrainingTest {

    @Test
    fun emptyProfileStartsAtMateIn1() {
        assertEquals(PuzzleCategory.MATE_1, recommendCategory(TrainingProfile()))
    }

    @Test
    fun strongPointIsReinforced() {
        val profile = TrainingProfile(categoryAccuracy = mapOf(PuzzleCategory.MATE_2 to 85))
        assertEquals(PuzzleCategory.MATE_2, recommendCategory(profile))
    }

    @Test
    fun perfectCategoryProgresses() {
        val profile = TrainingProfile(categoryAccuracy = mapOf(PuzzleCategory.MATE_1 to 100))
        assertEquals(PuzzleCategory.MATE_2, recommendCategory(profile))
    }

    @Test
    fun weakestCategoryIsChosenWhenStruggling() {
        val profile = TrainingProfile(
            categoryAccuracy = mapOf(PuzzleCategory.MATE_1 to 30, PuzzleCategory.TACTICS to 45),
        )
        assertEquals(PuzzleCategory.MATE_1, recommendCategory(profile))
    }

    @Test
    fun losingAgainstBotSuggestsBasics() {
        val profile = TrainingProfile(games = 4, wins = 0, losses = 4)
        assertEquals(PuzzleCategory.MATE_1, recommendCategory(profile))
    }

    @Test
    fun winningAgainstBotSuggestsHarderPuzzles() {
        val profile = TrainingProfile(games = 4, wins = 3, losses = 1)
        assertEquals(PuzzleCategory.MATE_3, recommendCategory(profile))
    }

    @Test
    fun nextCategoryStopsAtTheLast() {
        assertEquals(PuzzleCategory.MATE_2, nextCategory(PuzzleCategory.MATE_1))
        assertEquals(PuzzleCategory.ENDGAMES, nextCategory(PuzzleCategory.ENDGAMES))
    }
}
