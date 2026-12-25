package com.nightfall.chess

import com.nightfall.chess.core.chess.Clock
import com.nightfall.chess.core.chess.Game
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.rating.ChallengeEngine
import com.nightfall.chess.core.rating.ChallengeStats
import com.nightfall.chess.core.rating.EloCalculator
import com.nightfall.chess.core.rating.GameActivity
import com.nightfall.chess.core.rating.PuzzleRating
import com.nightfall.chess.core.rating.RankEngine
import com.nightfall.chess.core.rating.SeasonEngine
import com.nightfall.chess.core.rating.TimeCategory
import com.nightfall.chess.core.rating.TrainingRating
import com.nightfall.chess.core.rating.buildChallengeStats
import com.nightfall.chess.core.rating.seasonId
import com.nightfall.chess.core.rating.startOfDayMillis
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class CorePlatformLogicTest {
    @Test
    fun rankLadderProgressAndTransitionsAreConsistent() {
        assertEquals(
            listOf("rookie", "bronze", "silver", "gold", "platinum", "diamond", "master", "grandmaster", "elite_gm", "nightfall_legend"),
            RankEngine.ranks.map { it.id },
        )
        assertEquals("rookie", RankEngine.rankFor(899).id)
        assertEquals("bronze", RankEngine.rankFor(900).id)
        assertEquals("silver", RankEngine.rankFor(1250).id)
        assertEquals("gold", RankEngine.rankFor(1300).id)
        assertEquals("nightfall_legend", RankEngine.rankFor(2500).id)
        assertEquals("nightfall_legend", RankEngine.rankFor(4000).id)
        assertEquals("rookie", RankEngine.rankById("missing").id)

        val progress = RankEngine.progressFor(1250)
        assertEquals("silver", progress.rank.id)
        assertEquals("gold", progress.next?.id)
        assertEquals(150, progress.pointsIntoRank)
        assertEquals(200, progress.pointsForNext)
        assertEquals(0.75f, progress.progress, 0.0001f)
        assertEquals(1f, RankEngine.progressFor(2600).progress, 0.0001f)
        assertNull(RankEngine.progressFor(2600).next)

        val promotion = RankEngine.changeFor(1290, 1310, TimeCategory.RAPID)
        assertNotNull(promotion)
        assertEquals("silver", promotion!!.from.id)
        assertEquals("gold", promotion.to.id)
        assertTrue(promotion.promoted)
        val demotion = RankEngine.changeFor(1310, 1290, TimeCategory.RAPID)
        assertNotNull(demotion)
        assertFalse(demotion!!.promoted)
        assertNull(RankEngine.changeFor(1310, 1320, TimeCategory.RAPID))

        assertEquals(1150, RankEngine.applyOptionalProtection(1250, -100, protectedMode = false))
        assertEquals(1225, RankEngine.applyOptionalProtection(1250, -100, protectedMode = true))
        assertEquals(1270, RankEngine.applyOptionalProtection(1250, 20, protectedMode = true))
    }

    @Test
    fun seasonsAreDeterministicPerQuarterAndExposeChallenges() {
        val q1 = SeasonEngine.current(LocalDate.of(2026, 2, 15))
        assertEquals("2026-Q1", q1.id)
        assertEquals(LocalDate.of(2026, 1, 1).toEpochDay(), q1.startEpochDay)
        assertEquals(LocalDate.of(2026, 3, 31).toEpochDay(), q1.endEpochDay)
        assertTrue(q1.name.contains("2026"))

        assertEquals("2026-Q2", SeasonEngine.current(LocalDate.of(2026, 4, 1)).id)
        assertEquals("2026-Q4", SeasonEngine.current(LocalDate.of(2026, 12, 31)).id)
        assertEquals("2026-Q4", SeasonEngine.seasonOfEpochDay(LocalDate.of(2026, 10, 1).toEpochDay()))
        assertEquals("2026-Q1", YearMonth.of(2026, 2).seasonId())

        val challenges = SeasonEngine.challenges(q1)
        assertEquals(3, challenges.size)
        assertEquals(challenges.map { it.id }, SeasonEngine.challenges(q1).map { it.id })
        assertTrue(challenges.all { it.target > 0 && it.xpReward > 0 && it.description.isNotBlank() })
    }

    @Test
    fun challengeStatsRespectDayAndWeekBoundaries() {
        val now = LocalDate.of(2026, 12, 26) // Saturday
        val zone = ZoneId.systemDefault()
        val dayStart = startOfDayMillis(now)
        val previousWeek = now.minusDays(8).atStartOfDay(zone).toInstant().toEpochMilli()
        val stats =
            buildChallengeStats(
                now = now,
                games =
                    listOf(
                        GameActivity(dayStart + 1_000, won = true),
                        GameActivity(dayStart - 1_000, won = false),
                        GameActivity(previousWeek, won = true),
                    ),
                puzzleSolvedAt = listOf(dayStart + 500, dayStart - 500, previousWeek),
                lessonOrDrillAt = listOf(dayStart + 10, dayStart - 10, previousWeek),
                bestRushScore = 7,
            )
        assertEquals(1, stats.gamesToday)
        assertEquals(1, stats.winsToday)
        assertEquals(2, stats.gamesThisWeek)
        assertEquals(1, stats.puzzlesToday)
        assertEquals(2, stats.puzzlesThisWeek)
        assertEquals(1, stats.lessonsToday)
        assertEquals(2, stats.lessonsThisWeek)
        assertEquals(7, stats.bestRushScore)
    }

    @Test
    fun dailyAndWeeklyChallengesProgressFromRealStats() {
        val date = generateSequence(LocalDate.of(2026, 1, 1)) { it.plusDays(1) }.first { kotlin.math.abs(it.toEpochDay()) % 5 == 0L }
        val daily = ChallengeEngine.daily(date)
        assertEquals("daily_win", daily.id)
        assertEquals(1, daily.target)
        assertEquals(daily.periodKey, ChallengeEngine.daily(date).periodKey)
        assertFalse(ChallengeEngine.progress(daily, ChallengeStats()).complete)
        val dailyDone = ChallengeEngine.progress(daily, ChallengeStats(winsToday = 1))
        assertTrue(dailyDone.complete)
        assertEquals(1, dailyDone.progress)

        val weekly = ChallengeEngine.weekly(date)
        assertTrue(weekly.id.startsWith("weekly_"))
        val weeklyStats = ChallengeStats(gamesThisWeek = 50, puzzlesThisWeek = 50, lessonsThisWeek = 50)
        val weeklyDone = ChallengeEngine.progress(weekly, weeklyStats)
        assertTrue(weeklyDone.complete)
        assertEquals(weekly.target, weeklyDone.progress)
        assertFalse(ChallengeEngine.progress(weekly, ChallengeStats()).complete)
        assertEquals(1.0, ChallengeEngine.streakMultiplier(0), 0.0001)
        assertEquals(1.3, ChallengeEngine.streakMultiplier(6), 0.0001)
    }

    @Test
    fun eloAndIndependentRatingsNeverProtectLosses() {
        assertEquals(40.0, EloCalculator.kFactor(1200, gamesPlayed = 0), 0.0001)
        assertEquals(24.0, EloCalculator.kFactor(1200, gamesPlayed = 30), 0.0001)
        assertEquals(16.0, EloCalculator.kFactor(2200, gamesPlayed = 30), 0.0001)
        assertEquals(1.0, EloCalculator.kFactor(2200, gamesPlayed = 30, customK = 0.0), 0.0001)
        assertEquals(64.0, EloCalculator.kFactor(2200, gamesPlayed = 30, customK = 100.0), 0.0001)
        assertEquals(0.5, EloCalculator.expectedScore(1500, 1500), 0.0001)

        val loss = EloCalculator.update(1200, 900, 0.0, 30)
        assertTrue(loss.delta < 0)
        assertTrue(loss.newRating < 1200)
        val floorLoss = EloCalculator.update(100, 3200, 0.0, 100)
        assertEquals(EloCalculator.MIN_RATING, floorLoss.newRating)
        assertTrue(floorLoss.provisional.not())

        assertTrue(PuzzleRating.update(1200, 1200, solved = true, attempts = 5).delta > 0)
        assertTrue(PuzzleRating.update(1200, 1200, solved = false, attempts = 5).delta < 0)
        assertTrue(TrainingRating.update(1200, 1200, completed = true, sessions = 20).newRating > 1200)
        val incomplete = TrainingRating.update(1200, 1200, completed = false, sessions = 20)
        assertEquals(1200, incomplete.newRating)
        assertEquals(0, incomplete.delta)
    }

    @Test
    fun clockParsingFormattingAndMoveTimesAreAccurate() {
        assertEquals(5.0, Clock.seconds("0:05")!!, 0.0001)
        assertEquals(3723.4, Clock.seconds("1:02:03.4")!!, 0.0001)
        assertNull(Clock.seconds("bad"))
        assertNull(Clock.seconds(null))
        assertEquals("0:01:05.3", Clock.pgn(65.3))
        assertEquals("1:05", Clock.show(65.3))
        assertEquals("0:05.2", Clock.show(5.25))
        assertEquals("0:00.0", Clock.show(-2.0))
        assertEquals("9.4s", Clock.spent(9.4))
        assertEquals("42s", Clock.spent(42.0))
        assertEquals("2m 05s", Clock.spent(125.0))

        val game =
            Game(
                headers = mapOf("Event" to "Clock Test", "TimeControl" to "300+2", "Result" to "*"),
                startFen = Position.START_FEN,
                moves = listOf(Move.fromUci("e2e4"), Move.fromUci("e7e5")),
                clocks = listOf(298.0, 295.0),
            )
        assertEquals(300 to 2, game.timeControl())
        assertEquals(listOf(4.0, 7.0), game.spent())
        assertNull(Game(mapOf("TimeControl" to "invalid"), Position.START_FEN, emptyList()).timeControl())
    }
}
