package com.nightfall.chess

import com.nightfall.chess.core.events.EventActivityStats
import com.nightfall.chess.core.events.EventStatus
import com.nightfall.chess.core.events.SeasonalEventsEngine
import com.nightfall.chess.core.rating.DailyActivitySnapshot
import com.nightfall.chess.core.rating.DailyRewardEngine
import com.nightfall.chess.core.rating.EloCalculator
import com.nightfall.chess.core.rating.LeagueEngine
import com.nightfall.chess.core.rating.TimeCategory
import com.nightfall.chess.engine.MatchmakingEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class RankedEcosystemTest {
    @Test
    fun leagueEngineHas20SequentialTiersAndDetectsPromotionsAndDemotions() {
        val tiers = LeagueEngine.leagues
        assertEquals(20, tiers.size)
        assertEquals("Bronze III", tiers.first().name)
        assertEquals("Grandmaster", tiers[18].name)
        assertEquals("Legendary", tiers.last().name)

        // Thresholds are strictly ascending
        for (i in 1 until tiers.size) {
            assertTrue("Tier ${tiers[i].name} minElo must exceed previous", tiers[i].minElo > tiers[i - 1].minElo)
        }

        // Promotion & demotion checks
        val promo = LeagueEngine.transitionFor(1370, 1385, TimeCategory.RAPID)
        assertNotNull(promo)
        assertTrue(promo!!.promoted)
        assertEquals("Silver I", promo.from.name)
        assertEquals("Gold III", promo.to.name)

        val demo = LeagueEngine.transitionFor(1380, 1365, TimeCategory.RAPID)
        assertNotNull(demo)
        assertFalse(demo!!.promoted)
        assertEquals("Gold III", demo.from.name)
        assertEquals("Silver I", demo.to.name)

        assertNull(LeagueEngine.transitionFor(1200, 1215, TimeCategory.RAPID))
    }

    @Test
    fun eloCalculatorHandlesExpectedUpsetsLossesReasonsAndAntiRepeatDamping() {
        // Beating a much stronger bot yields bigger gain than beating a weak bot
        val upsetWin = EloCalculator.update(playerRating = 1200, opponentRating = 1550, score = 1.0, gamesPlayed = 30)
        val routineWin = EloCalculator.update(playerRating = 1200, opponentRating = 900, score = 1.0, gamesPlayed = 30)
        assertTrue(upsetWin.delta > routineWin.delta)
        assertTrue(upsetWin.reason.contains("higher-rated", ignoreCase = true))

        // Loss always lowers rating above floor
        val loss = EloCalculator.update(playerRating = 1200, opponentRating = 1200, score = 0.0, gamesPlayed = 30)
        assertTrue(loss.delta < 0)
        assertTrue(loss.newRating < loss.oldRating)

        // Anti-repeat damping lowers gain when grinding the exact same bot repeatedly
        val normal = EloCalculator.update(1200, 1200, 1.0, 30, repeatSameBotCount = 0)
        val damped = EloCalculator.update(1200, 1200, 1.0, 30, repeatSameBotCount = 4)
        assertTrue(damped.delta < normal.delta)
        assertTrue(damped.reason.contains("damping", ignoreCase = true))
    }

    @Test
    fun matchmakingEngineCreatesDistinct24hRotatedPoolsAndAvoidsImmediateRepeats() {
        val poolDay1 = MatchmakingEngine.dailyPool(playerElo = 1350, epochDay = 20813L)
        val poolDay2 = MatchmakingEngine.dailyPool(playerElo = 1350, epochDay = 20814L)
        assertEquals(6, poolDay1.size)
        assertEquals(6, poolDay1.map { it.bot.rating }.distinct().size)
        assertNotEquals(poolDay1.map { it.bot.name }, poolDay2.map { it.bot.name })

        // Dynamic matchmaking avoids immediate recent opponents
        val excluded = poolDay1.take(2).map { it.bot.name }
        val picked = MatchmakingEngine.matchOpponent(1350, 20813L, recentOpponentNames = excluded, rollSeed = 42L)
        assertFalse(picked.bot.name in excluded)

        val (h, m, s) = MatchmakingEngine.rotationCountdown()
        assertTrue(h in 0..23 && m in 0..59 && s in 0..59)
    }

    @Test
    fun dailyRewardEngineBlocksClockRollbackAndRollsValidMysteryOutcomes() {
        val trusted = DailyRewardEngine.trustedEpochDay(deviceEpochDay = 20800L, highestObservedEpochDay = 20813L)
        assertEquals(20813L, trusted)

        val claimed = setOf(DailyRewardEngine.claimKey("dr_play1", trusted))
        val snap = DailyActivitySnapshot(gamesToday = 2, winsToday = 1, puzzlesToday = 1, beatStrongerToday = false)
        val eval = DailyRewardEngine.evaluateTasks(snap, trusted, claimed)

        val play1 = eval.first { it.task.id == "dr_play1" }
        val win1 = eval.first { it.task.id == "dr_win1" }
        assertTrue(play1.claimed)
        assertTrue(win1.complete && !win1.claimed)

        // Roll multiple seeds to confirm no exceptions and valid non-empty rewards
        repeat(25) { seed ->
            val out = DailyRewardEngine.rollMysteryReward(seed = 9000L + seed)
            assertTrue(out.label.isNotBlank())
            assertTrue(out.xpGain > 0 || out.coinGain > 0)
        }
    }

    @Test
    fun seasonalEventsAreActiveInLateDec2026AndLockedAfterJan4_2027Deadline() {
        val zone = ZoneId.of("Asia/Jakarta")
        assertEquals(LocalDateTime.of(2027, 1, 4, 23, 59, 59), SeasonalEventsEngine.DEADLINE_2027)

        val dec26Ms = LocalDateTime.of(2026, 12, 26, 12, 0, 0).atZone(zone).toInstant().toEpochMilli()
        val afterCutoffMs = LocalDateTime.of(2027, 1, 5, 0, 0, 5).atZone(zone).toInstant().toEpochMilli()

        val activeStats = EventActivityStats(matchesInWindow = 5, winsInWindow = 3, puzzlesInWindow = 5, beatStrongerInWindow = true, rankedMovesInWindow = 40)

        for (ev in SeasonalEventsEngine.allEvents) {
            val activeCd = SeasonalEventsEngine.evaluateStatus(ev, nowMs = dec26Ms, highestSeenMs = 0L, zone = zone)
            assertEquals(EventStatus.ACTIVE, activeCd.status)
            assertTrue(activeCd.days >= 9)
            val activeMissions = SeasonalEventsEngine.progressFor(ev, activeStats, activeCd, emptySet())
            assertTrue(activeMissions.all { it.complete && it.claimableNow })

            // After Jan 4, 2027 23:59:59 -> expired & all claims locked even if completed
            val expCd = SeasonalEventsEngine.evaluateStatus(ev, nowMs = afterCutoffMs, highestSeenMs = afterCutoffMs, zone = zone)
            assertEquals(EventStatus.EXPIRED, expCd.status)
            assertTrue(expCd.formatted().contains("Archived", ignoreCase = true))
            val expMissions = SeasonalEventsEngine.progressFor(ev, activeStats, expCd, emptySet())
            assertTrue(expMissions.all { !it.claimableNow })

            // Rolling device clock back to Dec 26 after already reaching Jan 5 MUST stay expired
            val tamperedCd = SeasonalEventsEngine.evaluateStatus(ev, nowMs = dec26Ms, highestSeenMs = afterCutoffMs, zone = zone)
            assertEquals(EventStatus.EXPIRED, tamperedCd.status)
        }
    }
}
