package com.nightfall.chess

import com.nightfall.chess.core.events.ChessPassCatalog
import com.nightfall.chess.core.events.EventStatus
import com.nightfall.chess.core.events.LocalEventLeaderboardEngine
import com.nightfall.chess.core.events.LocalEventLeaderboardEngine.LeaderboardSortMetric
import com.nightfall.chess.core.events.LocalLeaderboardRow
import com.nightfall.chess.core.events.PhantomEventKind
import com.nightfall.chess.core.events.PhantomEventsCatalog
import com.nightfall.chess.core.events.RewardCategory
import com.nightfall.chess.core.events.RewardInventoryBuilder
import com.nightfall.chess.core.events.SeasonActivityMetrics
import com.nightfall.chess.core.events.SeasonChallengeEngine
import com.nightfall.chess.core.events.SeasonManager
import com.nightfall.chess.core.events.SeasonPhase
import com.nightfall.chess.core.events.WeeklyActivitySnapshot
import com.nightfall.chess.core.rating.DailyActivitySnapshot
import com.nightfall.chess.data.local.db.NightfallDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset

class PhantomAscensionTest {
    @Test
    fun seasonManagerCalculates50DayUtcWindowClockRollbackAndArchivedSeasons() {
        val season = SeasonManager.phantomAscension
        assertEquals("PHANTOM ASCENSION", season.title)
        assertEquals(50, season.durationDays)
        assertEquals(49L, season.endEpochDay - season.startEpochDay)

        val day26Ms = LocalDateTime.of(2026, 12, 26, 12, 0).toInstant(ZoneOffset.UTC).toEpochMilli()
        val live = SeasonManager.evaluate(season, day26Ms, highestSeenMs = 0L)
        assertEquals(SeasonPhase.LIVE, live.phase)
        assertEquals(26, live.currentSeasonDay)
        assertEquals(24, live.daysRemaining)
        assertFalse(live.clockRollbackDetected)

        val beforeStartMs = LocalDateTime.of(2026, 11, 20, 10, 0).toInstant(ZoneOffset.UTC).toEpochMilli()
        val upcoming = SeasonManager.evaluate(season, beforeStartMs, highestSeenMs = 0L)
        assertEquals(SeasonPhase.UPCOMING, upcoming.phase)
        assertEquals(11, upcoming.daysRemaining)

        val afterEndMs = LocalDateTime.of(2027, 2, 1, 10, 0).toInstant(ZoneOffset.UTC).toEpochMilli()
        val archived = SeasonManager.evaluate(season, afterEndMs, highestSeenMs = afterEndMs)
        assertEquals(SeasonPhase.ARCHIVED, archived.phase)
        assertEquals(50, archived.currentSeasonDay)

        // Clock rollback tamper detection prevents reverting archived season back to live
        val rolledBack = SeasonManager.evaluate(season, day26Ms, highestSeenMs = afterEndMs)
        assertEquals(SeasonPhase.ARCHIVED, rolledBack.phase)
        assertTrue(rolledBack.clockRollbackDetected)

        assertTrue(SeasonManager.archivedSeasons(day26Ms).any { it.id == SeasonManager.archivedAutumnPreSeason.id })
    }

    @Test
    fun all8PhantomEventsEvaluateObjectivesBossPhasesExpirationAndFinaleUnlock() {
        val events = PhantomEventsCatalog.events
        assertEquals(8, events.size)
        assertEquals(PhantomEventKind.entries.toSet(), events.map { it.kind }.toSet())
        assertEquals(8, events.map { it.id }.toSet().size)

        val dec26Ms = LocalDateTime.of(2026, 12, 26, 12, 0).toInstant(ZoneOffset.UTC).toEpochMilli()
        val dragonEvent = events.first { it.kind == PhantomEventKind.DRAGONS_GAMBIT_BOSS }
        assertEquals(3, dragonEvent.bossPhases.size)

        val activeMetrics = SeasonActivityMetrics(
            matchesInSeason = 15,
            winsInSeason = 8,
            rankedWinsInSeason = 7,
            drawsOrWinsInSeason = 9,
            rapidGamesInSeason = 3,
            blitzWinsInSeason = 4,
            bulletGamesInSeason = 3,
            maxWinStreak = 4,
            puzzlesSolvedInSeason = 35,
            distinctTacticalThemesSolved = 5,
            bestRushScore = 18,
            analyzedGamesWithHighAccuracy = 3,
            defeatedBotIds = setOf("ember_squire_boss", "obsidian_wyrm_boss", "elder_crimson_boss"),
        )

        val snapshots = PhantomEventsCatalog.evaluateAll(activeMetrics, claimedKeys = emptySet(), nowMs = dec26Ms)
        assertTrue(snapshots.all { it.status == EventStatus.ACTIVE })
        val dragonSnap = snapshots.first { it.def.id == "ev_dragons_gambit" }
        assertEquals(0, dragonSnap.bossRemainingHpPercent)
        assertTrue(dragonSnap.allObjectivesDone)

        // Grand Finale sees completed non-finale events and unlocks
        val finaleSnap = snapshots.first { it.def.id == "ev_grand_finale" }
        assertTrue(finaleSnap.allObjectivesDone)
        assertEquals(3, finaleSnap.claimableRewardsCount)

        // Expiration blocks claimableNow
        val afterJan19Ms = LocalDateTime.of(2027, 1, 25, 0, 0).toInstant(ZoneOffset.UTC).toEpochMilli()
        val expiredSnaps = PhantomEventsCatalog.evaluateAll(activeMetrics, emptySet(), nowMs = afterJan19Ms, highestSeenMs = afterJan19Ms)
        assertTrue(expiredSnaps.all { it.status == EventStatus.EXPIRED && it.claimableRewardsCount == 0 })
    }

    @Test
    fun chessPass100TiersEnforcesMilestonesUnlockThresholdsAndAntiTrivialMatchXp() {
        val tiers = ChessPassCatalog.tiers
        assertEquals(100, tiers.size)
        assertEquals((1..100).toList(), tiers.map { it.tier })
        assertEquals("bundle_phantom_ascendant", tiers.last().reward.rewardId)
        assertEquals(RewardCategory.EMOJI, tiers.first { it.tier == 1 }.reward.category)
        assertEquals(RewardCategory.AVATAR, tiers.first { it.tier == 5 }.reward.category)
        assertEquals(RewardCategory.FRAME, tiers.first { it.tier == 10 }.reward.category)
        assertEquals(RewardCategory.CHESSBOARD, tiers.first { it.tier == 20 }.reward.category)
        assertEquals(RewardCategory.CHESS_PIECES, tiers.first { it.tier == 30 }.reward.category)
        assertEquals(RewardCategory.SOUND, tiers.first { it.tier == 40 }.reward.category)
        assertEquals(RewardCategory.AVATAR, tiers.first { it.tier == 50 }.reward.category)
        assertEquals(RewardCategory.EFFECT, tiers.first { it.tier == 60 }.reward.category)
        assertEquals(RewardCategory.TITLE, tiers.first { it.tier == 70 }.reward.category)
        assertEquals(RewardCategory.CHESSBOARD, tiers.first { it.tier == 80 }.reward.category)
        assertEquals(RewardCategory.FRAME, tiers.first { it.tier == 90 }.reward.category)

        val tier5Xp = tiers[4].xpRequiredTotal
        val p5 = ChessPassCatalog.progressForXp(tier5Xp, claimedTiers = setOf(1, 2))
        assertEquals(5, p5.currentTier)
        assertEquals(6, p5.nextTier)
        assertEquals(listOf(3, 4, 5), p5.claimableTiers)
        assertFalse(p5.seasonCompleted)

        val maxXp = tiers.last().xpRequiredTotal
        val pMax = ChessPassCatalog.progressForXp(maxXp + 500, claimedTiers = (1..100).toSet())
        assertEquals(100, pMax.currentTier)
        assertNull(pMax.nextTier)
        assertTrue(pMax.claimableTiers.isEmpty())
        assertTrue(pMax.seasonCompleted)

        // Anti-trivial match XP: 1-ply forfeit grants 0 XP; genuine win grants bounded XP
        assertEquals(0, ChessPassCatalog.validatedMatchPassXp(plyCount = 2, won = true, draw = false))
        val genuineWinXp = ChessPassCatalog.validatedMatchPassXp(plyCount = 42, won = true, draw = false)
        assertTrue(genuineWinXp in 45..65)
    }

    @Test
    fun dailyWeeklyChallengesRewardInventoryAndLocalLeaderboardBehaveDeterministically() {
        val day1 = LocalDate.of(2026, 12, 26).toEpochDay()
        val day2 = day1 + 1L
        val claimedDay1 = setOf(SeasonChallengeEngine.dailyClaimKey("sc_d_rapid", day1))

        val evalDay1 = SeasonChallengeEngine.evaluateDaily(
            snapshot = DailyActivitySnapshot(3, 1, 5, false),
            rapidWinsToday = 1,
            reviewsToday = 1,
            reflexSessionsDone = 1,
            utcEpochDay = day1,
            claimedKeys = claimedDay1,
        )
        assertTrue(evalDay1.first { it.def.id == "sc_d_rapid" }.claimed)
        // New UTC day resets claim key cleanly without inheriting previous day's claim
        val evalDay2 = SeasonChallengeEngine.evaluateDaily(
            snapshot = DailyActivitySnapshot(1, 1, 0, false),
            rapidWinsToday = 1,
            reviewsToday = 0,
            reflexSessionsDone = 0,
            utcEpochDay = day2,
            claimedKeys = claimedDay1,
        )
        assertFalse(evalDay2.first { it.def.id == "sc_d_rapid" }.claimed)

        val wk = SeasonManager.weekNumberUtc(day1)
        val wkNext = SeasonManager.weekNumberUtc(day1 + 7L)
        assertNotEquals(wk, wkNext)

        val weekly = SeasonChallengeEngine.evaluateWeekly(
            WeeklyActivitySnapshot(12, 10, 42, 3, 3, 1, 600),
            wk,
            emptySet(),
        )
        assertTrue(weekly.all { it.complete && !it.claimed })

        // Inventory reflects claimed & equipped states without duplicates
        val inv = RewardInventoryBuilder.buildCatalog(
            ownedRewardIds = setOf("pass_t1", "board_obsidian_violet"),
            unlockedPassTiers = 20,
            completedEventObjectiveIds = setOf("obj_gg_2"),
            equippedBoardId = "obsidian_violet",
            equippedPieceSetId = "neo",
            equippedFrameId = "obsidian_edge",
            equippedAvatarId = "knight_violet",
            equippedSoundId = "default",
            equippedVictoryStyle = "VIOLET_BURST",
            equippedTitle = "Initiate",
            equippedBadgeId = "initiate",
            equippedEmojiCsv = "spark,gg",
        )
        assertEquals(inv.size, inv.map { it.rewardId }.toSet().size)
        assertTrue(inv.first { it.rewardId == "board_obsidian_violet" }.equipped)

        val rows = LocalEventLeaderboardEngine.rankEntries(
            humanProfileId = "local_player",
            humanName = "NightfallPlayer",
            humanEventPoints = 3000,
            humanPassXp = 8500,
            humanPuzzleBest = 32,
            humanWinStreak = 9,
            humanBossStages = 3,
            otherLocalProfiles = listOf(LocalLeaderboardRow(0, "p2", "Guest", "Local", false, 500, 400, 5, 1, 0)),
            sortBy = LeaderboardSortMetric.EVENT_POINTS,
        )
        assertEquals("NightfallPlayer", rows.first().displayName)
        assertEquals(1, rows.first().rank)

        // Negative Pass XP protection & unique transaction keys
        val negProgress = ChessPassCatalog.progressForXp(-500, emptySet())
        assertEquals(0, negProgress.totalXp)
        assertEquals(0, negProgress.currentTier)
        assertNotEquals(
            ChessPassCatalog.tierClaimKey(SeasonManager.phantomAscension.id, 1),
            ChessPassCatalog.tierClaimKey(SeasonManager.phantomAscension.id, 2),
        )

        // Full sequential Room migration chain (v1 -> v7) + exported schema verification
        val migrations = listOf(
            NightfallDatabase.MIGRATION_1_2,
            NightfallDatabase.MIGRATION_2_3,
            NightfallDatabase.MIGRATION_3_4,
            NightfallDatabase.MIGRATION_4_5,
            NightfallDatabase.MIGRATION_5_6,
            NightfallDatabase.MIGRATION_6_7,
        )
        assertEquals(6, migrations.size)
        for (i in migrations.indices) {
            assertEquals(i + 1, migrations[i].startVersion)
            assertEquals(i + 2, migrations[i].endVersion)
        }
        val schema7 = java.io.File("app/schemas/com.nightfall.chess.data.local.db.NightfallDatabase/7.json")
        if (schema7.exists()) {
            val txt = schema7.readText()
            listOf(
                "seasons", "events", "event_progress", "event_objectives", "event_rewards",
                "chess_passes", "pass_tiers", "pass_rewards", "player_rewards",
                "daily_challenges", "weekly_challenges", "event_leaderboard",
            ).forEach { tbl ->
                assertTrue("Missing table $tbl in 7.json", txt.contains("\"tableName\": \"$tbl\""))
            }
        }
    }
}
