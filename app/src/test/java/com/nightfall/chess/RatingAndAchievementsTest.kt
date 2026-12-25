package com.nightfall.chess

import com.nightfall.chess.core.rating.AchievementEngine
import com.nightfall.chess.core.rating.EloCalculator
import com.nightfall.chess.core.rating.PlayerStatsSnapshot
import com.nightfall.chess.core.rating.TimeCategory
import com.nightfall.chess.core.rating.TimeControlPreset
import com.nightfall.chess.core.training.EndgameDrills
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RatingAndAchievementsTest {
    @Test
    fun eloUpdatesAndCategorizesTimeControls() {
        assertEquals(TimeCategory.BULLET, TimeControlPreset.categorize(60, 0))
        assertEquals(TimeCategory.BLITZ, TimeControlPreset.categorize(180, 2))
        assertEquals(TimeCategory.RAPID, TimeControlPreset.categorize(600, 0))
        assertEquals(TimeCategory.CLASSICAL, TimeControlPreset.categorize(1800, 0))

        val winGain = EloCalculator.calculate(1200, 1400, 1.0, 5)
        val lossDrop = EloCalculator.calculate(1200, 1000, 0.0, 30)
        assertTrue(winGain > 1220)
        assertTrue(lossDrop < 1190)
    }

    @Test
    fun achievementsUnlockAndLevelsProgress() {
        val snap =
            PlayerStatsSnapshot(
                totalGames = 10,
                wins = 5,
                puzzlesSolved = 12,
                bestPuzzleStreak = 5,
                bestRushScore = 15,
                brilliantMoves = 1,
                highestAccuracy = 88.5,
                highestRating = 1520,
                openingsStudied = 2,
                endgamesCompleted = 1,
                reviewsCompleted = 3,
            )
        val unlocked = AchievementEngine.evaluateNewUnlocks(snap, emptySet())
        assertTrue(unlocked.any { it.id == "first_game" })
        assertTrue(unlocked.any { it.id == "first_brilliant" })
        assertTrue(unlocked.any { it.id == "rush_15" })
        assertTrue(unlocked.any { it.id == "scholar" })
        assertEquals(2, AchievementEngine.levelForXp(300))
        assertEquals(11, EndgameDrills.drills.size)
    }
}
