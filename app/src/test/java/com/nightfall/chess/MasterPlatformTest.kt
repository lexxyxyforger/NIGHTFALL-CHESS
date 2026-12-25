package com.nightfall.chess

import com.nightfall.chess.core.rating.EloCalculator
import com.nightfall.chess.core.rating.RankEngine
import com.nightfall.chess.core.training.LessonCatalog
import com.nightfall.chess.core.training.MasterGames
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Pgn
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.rating.TournamentEngine
import com.nightfall.chess.core.rating.TournamentFormat
import com.nightfall.chess.engine.BotCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MasterPlatformTest {
    @Test
    fun eloStrictlyRewardsWinsAndDeductsLosses() {
        val winVsStronger = EloCalculator.update(1200, 1500, 1.0, gamesPlayed = 30)
        val winVsWeaker = EloCalculator.update(1200, 900, 1.0, gamesPlayed = 30)
        assertTrue(winVsStronger.delta > winVsWeaker.delta)
        assertTrue(winVsStronger.newRating > 1200)

        val loss = EloCalculator.update(1200, 1200, 0.0, gamesPlayed = 30)
        assertTrue(loss.delta < 0)
        assertTrue(loss.newRating < 1200)

        val drawEqual = EloCalculator.update(1200, 1200, 0.5, gamesPlayed = 30)
        assertEquals(0, drawEqual.delta)
    }

    @Test
    fun competitiveRanksMapThresholdsProperly() {
        assertEquals("rookie", RankEngine.rankFor(650).id)
        assertEquals("bronze", RankEngine.rankFor(950).id)
        assertEquals("gold", RankEngine.rankFor(1350).id)
        assertEquals("master", RankEngine.rankFor(1950).id)
        assertEquals("nightfall_legend", RankEngine.rankFor(2600).id)
    }

    @Test
    fun botCatalogHasAtLeastThirtyDistinctBots() {
        assertTrue(BotCatalog.bots.size >= 30)
        assertEquals(BotCatalog.bots.size, BotCatalog.bots.map { it.id }.distinct().size)
    }

    @Test
    fun allLessonsAndMasterGamesAreValidAndPlayable() {
        assertEquals(10, LessonCatalog.courses.size)
        for (course in LessonCatalog.courses) {
            assertTrue(course.steps.isNotEmpty())
            for (step in course.steps) {
                val pos = Position.validateFen(step.fen).getOrThrow()
                val move = Move.fromUci(step.expectedUci)
                assertTrue("Illegal lesson move ${step.id}: ${step.expectedUci}", pos.legalMoves().contains(move))
            }
        }
        assertTrue(MasterGames.games.size >= 4)
        for (mg in MasterGames.games) {
            val g = Pgn.parse(mg.pgn)
            assertTrue(g.moves.isNotEmpty())
        }
    }

    @Test
    fun localTournamentSimulatesAndCompletesRounds() {
        var state = TournamentEngine.createTournament("t1", "Tester", 1300, TournamentFormat.ROUND_ROBIN)
        assertEquals(3, state.totalRounds)
        for (r in 1..state.totalRounds) {
            val humanWhite = TournamentEngine.findHumanOpponentBot(state)?.second ?: true
            val pgnResult = if (humanWhite) "1-0" else "0-1"
            state = TournamentEngine.completeHumanRound(state, pgnResult, seed = r.toLong())
        }
        assertTrue(state.finished)
        val human = state.competitors.first { it.isHuman }
        assertEquals(3.0, human.points, 0.001)
    }
}
