package com.nightfall.chess.core.events

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

enum class PhantomEventKind {
    PHANTOM_ARENA,
    PUZZLE_RUSH_CHAMPIONSHIP,
    KNIGHTS_TRIAL,
    GOLDEN_GAMBIT,
    BLITZ_OVERDRIVE,
    FROZEN_KINGDOM,
    DRAGONS_GAMBIT_BOSS,
    NIGHTFALL_GRAND_FINALE,
}

enum class EventObjectiveMetric {
    RANKED_WINS,
    WIN_STREAK,
    MATCHES_PLAYED,
    SOLVED_PUZZLES,
    RUSH_HIGH_SCORE,
    TACTICAL_THEMES_COUNT,
    RAPID_GAMES,
    BLITZ_WINS,
    BULLET_GAMES,
    DRAWS_OR_WINS,
    BOSS_STAGES_DEFEATED,
    SEASON_EVENTS_COMPLETED,
    HIGH_ACCURACY_REVIEWS,
}

data class PhantomObjectiveDef(
    val id: String,
    val eventId: String,
    val title: String,
    val metric: EventObjectiveMetric,
    val target: Int,
    val passXpReward: Int,
    val coinReward: Int,
    val eventPointsReward: Int,
    val rewardId: String? = null,
)

data class BossPhaseDef(
    val stage: Int,
    val botId: String,
    val bossName: String,
    val title: String,
    val rating: Int,
    val hpWeight: Int,
)

data class PhantomEventDef(
    val id: String,
    val kind: PhantomEventKind,
    val title: String,
    val subtitle: String,
    val description: String,
    val themeName: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long,
    val bannerId: String,
    val iconKey: String,
    val startDayOffset: Int, // 1-indexed day inside 50-day season
    val endDayOffset: Int,
    val launchDestination: String, // "ranked", "puzzles", "play", "rush", "analysis"
    val rules: List<String>,
    val objectives: List<PhantomObjectiveDef>,
    val bossPhases: List<BossPhaseDef> = emptyList(),
)

data class PhantomObjectiveState(
    val def: PhantomObjectiveDef,
    val progress: Int,
    val completed: Boolean,
    val claimed: Boolean,
    val claimableNow: Boolean,
)

data class PhantomEventSnapshot(
    val def: PhantomEventDef,
    val status: EventStatus,
    val daysLeft: Int,
    val hoursLeft: Int,
    val objectives: List<PhantomObjectiveState>,
    val earnedPoints: Int,
    val maxPoints: Int,
    val completedObjectives: Int,
    val claimableRewardsCount: Int,
    val allObjectivesDone: Boolean,
    val bossRemainingHpPercent: Int = 100,
)

data class SeasonActivityMetrics(
    val matchesInSeason: Int,
    val winsInSeason: Int,
    val rankedWinsInSeason: Int,
    val drawsOrWinsInSeason: Int,
    val rapidGamesInSeason: Int,
    val blitzWinsInSeason: Int,
    val bulletGamesInSeason: Int,
    val maxWinStreak: Int,
    val puzzlesSolvedInSeason: Int,
    val distinctTacticalThemesSolved: Int,
    val bestRushScore: Int,
    val analyzedGamesWithHighAccuracy: Int,
    val defeatedBotIds: Set<String>,
    val distinctCompletedEventsCount: Int = 0,
)

/**
 * 8 simultaneous/structured events running inside PHANTOM ASCENSION (50 days).
 * Works 100% offline from persisted Room game/puzzle/analysis history.
 */
object PhantomEventsCatalog {
    val events: List<PhantomEventDef> = listOf(
        PhantomEventDef(
            id = "ev_phantom_arena",
            kind = PhantomEventKind.PHANTOM_ARENA,
            title = "Phantom Arena",
            subtitle = "Progressive Ranked Bot Ladder",
            description = "Climb ranked bot duels with escalating ratings, win streak bonuses, and arena points.",
            themeName = "Phantom Violet",
            primaryHex = 0xFF1A1230,
            secondaryHex = 0xFF3E227A,
            accentHex = 0xFFA855F7,
            bannerId = "b_031",
            iconKey = "arena",
            startDayOffset = 1,
            endDayOffset = 50,
            launchDestination = "ranked",
            rules = listOf(
                "Only rated offline games completed in Season 1 count toward Phantom Arena.",
                "Consecutive victories grant bonus streak progression and Arena Points.",
                "Rewards unlock offline immediately and sync with Chess Pass XP.",
            ),
            objectives = listOf(
                PhantomObjectiveDef("obj_arena_1", "ev_phantom_arena", "Win 2 ranked matches", EventObjectiveMetric.RANKED_WINS, 2, 180, 90, 200),
                PhantomObjectiveDef("obj_arena_2", "ev_phantom_arena", "Reach a 3-game win streak", EventObjectiveMetric.WIN_STREAK, 3, 260, 140, 350, "frame_phantom_crest"),
                PhantomObjectiveDef("obj_arena_3", "ev_phantom_arena", "Win 6 ranked matches", EventObjectiveMetric.RANKED_WINS, 6, 400, 240, 600, "badge_phantom_arena"),
            ),
        ),
        PhantomEventDef(
            id = "ev_puzzle_rush_champ",
            kind = PhantomEventKind.PUZZLE_RUSH_CHAMPIONSHIP,
            title = "Puzzle Rush Championship",
            subtitle = "Timed Calculation Sprint",
            description = "Beat personal Puzzle Rush thresholds, chain clean solves, and push your local championship record.",
            themeName = "Lightning Cyan",
            primaryHex = 0xFF0E2334,
            secondaryHex = 0xFF154E6E,
            accentHex = 0xFF22D3EE,
            bannerId = "b_045",
            iconKey = "rush",
            startDayOffset = 1,
            endDayOffset = 50,
            launchDestination = "rush",
            rules = listOf(
                "Play offline Puzzle Rush (3m/5m) or Survival sessions using bundled CC0 tactics.",
                "Clean accuracy maintains multipliers toward higher personal Rush thresholds.",
            ),
            objectives = listOf(
                PhantomObjectiveDef("obj_rush_1", "ev_puzzle_rush_champ", "Solve 15 tactical puzzles cleanly", EventObjectiveMetric.SOLVED_PUZZLES, 15, 160, 80, 220),
                PhantomObjectiveDef("obj_rush_2", "ev_puzzle_rush_champ", "Score 8+ in a Puzzle Rush run", EventObjectiveMetric.RUSH_HIGH_SCORE, 8, 250, 130, 380, "avatar_rush_ace"),
                PhantomObjectiveDef("obj_rush_3", "ev_puzzle_rush_champ", "Score 15+ in a Puzzle Rush run", EventObjectiveMetric.RUSH_HIGH_SCORE, 15, 380, 220, 650, "badge_rush_champ"),
            ),
        ),
        PhantomEventDef(
            id = "ev_knights_trial",
            kind = PhantomEventKind.KNIGHTS_TRIAL,
            title = "Knight's Trial",
            subtitle = "Master Tactical Motifs",
            description = "Demonstrate tactical vision across forks, pins, skewers, discovered attacks, sacrifices, and mates.",
            themeName = "Royal Amber",
            primaryHex = 0xFF241B12,
            secondaryHex = 0xFF5A3B14,
            accentHex = 0xFFF59E0B,
            bannerId = "b_018",
            iconKey = "knight",
            startDayOffset = 1,
            endDayOffset = 50,
            launchDestination = "puzzles",
            rules = listOf(
                "Filter or encounter tactical puzzles across different Lichess tactical tags.",
                "Each distinct solved motif theme advances Knight's Trial milestones.",
            ),
            objectives = listOf(
                PhantomObjectiveDef("obj_kt_1", "ev_knights_trial", "Solve puzzles across 2 motif tags", EventObjectiveMetric.TACTICAL_THEMES_COUNT, 2, 150, 75, 180),
                PhantomObjectiveDef("obj_kt_2", "ev_knights_trial", "Solve puzzles across 4 motif tags", EventObjectiveMetric.TACTICAL_THEMES_COUNT, 4, 240, 140, 340, "emoji_knight_salute"),
                PhantomObjectiveDef("obj_kt_3", "ev_knights_trial", "Solve 30 seasonal tactical puzzles", EventObjectiveMetric.SOLVED_PUZZLES, 30, 350, 200, 520, "badge_knights_trial"),
            ),
        ),
        PhantomEventDef(
            id = "ev_golden_gambit",
            kind = PhantomEventKind.GOLDEN_GAMBIT,
            title = "Golden Gambit",
            subtitle = "Rapid, Blitz & Bullet Circuit",
            description = "Earn steady milestones across all major time controls through wins, draws, and full game completions.",
            themeName = "Gilded Gold",
            primaryHex = 0xFF251E10,
            secondaryHex = 0xFF544118,
            accentHex = 0xFFFDE047,
            bannerId = "b_077",
            iconKey = "gambit",
            startDayOffset = 1,
            endDayOffset = 50,
            launchDestination = "play",
            rules = listOf(
                "Every completed game grants progress, rewarding fighting draws as well as victories.",
                "Play at least one Rapid match alongside open circuit games.",
            ),
            objectives = listOf(
                PhantomObjectiveDef("obj_gg_1", "ev_golden_gambit", "Complete 2 Rapid games", EventObjectiveMetric.RAPID_GAMES, 2, 160, 90, 210),
                PhantomObjectiveDef("obj_gg_2", "ev_golden_gambit", "Earn 5 wins or draws", EventObjectiveMetric.DRAWS_OR_WINS, 5, 250, 150, 360, "board_newyear_gold"),
                PhantomObjectiveDef("obj_gg_3", "ev_golden_gambit", "Complete 12 seasonal matches", EventObjectiveMetric.MATCHES_PLAYED, 12, 340, 210, 520, "badge_golden_gambit"),
            ),
        ),
        PhantomEventDef(
            id = "ev_blitz_overdrive",
            kind = PhantomEventKind.BLITZ_OVERDRIVE,
            title = "Blitz Overdrive",
            subtitle = "High-Tempo Clock Endurance",
            description = "Master fast time controls by chaining Blitz victories and maintaining speed in Bullet rounds.",
            themeName = "Crimson Velocity",
            primaryHex = 0xFF2A1219,
            secondaryHex = 0xFF6B182D,
            accentHex = 0xFFF43F5E,
            bannerId = "b_060",
            iconKey = "blitz",
            startDayOffset = 1,
            endDayOffset = 50,
            launchDestination = "play",
            rules = listOf(
                "Blitz victories (3+0, 3+2, 5+0, 5+3) and Bullet games count immediately upon termination.",
                "Avoid forfeiting on move 1: games must complete naturally.",
            ),
            objectives = listOf(
                PhantomObjectiveDef("obj_bo_1", "ev_blitz_overdrive", "Play 2 Bullet games", EventObjectiveMetric.BULLET_GAMES, 2, 150, 80, 200),
                PhantomObjectiveDef("obj_bo_2", "ev_blitz_overdrive", "Win 3 Blitz matches", EventObjectiveMetric.BLITZ_WINS, 3, 240, 140, 350, "effect_blitz_surge"),
                PhantomObjectiveDef("obj_bo_3", "ev_blitz_overdrive", "Achieve a 2+ game streak", EventObjectiveMetric.WIN_STREAK, 2, 220, 120, 300, "badge_blitz_overdrive"),
            ),
        ),
        PhantomEventDef(
            id = "ev_frozen_kingdom",
            kind = PhantomEventKind.FROZEN_KINGDOM,
            title = "Frozen Kingdom",
            subtitle = "Winter Sanctum Board & Frost Rewards",
            description = "Solve glacial studies and defend endgame fortresses to claim exclusive Frost Kingdom cosmetics.",
            themeName = "Glacial Frost",
            primaryHex = 0xFF0E252E,
            secondaryHex = 0xFF1A4F5C,
            accentHex = 0xFF67E8F9,
            bannerId = "event_xmas_2026",
            iconKey = "frost",
            startDayOffset = 1,
            endDayOffset = 40,
            launchDestination = "puzzles",
            rules = listOf(
                "Available Days 1 to 40 of Phantom Ascension before archiving into season history.",
                "Unlocks Frost Baize board, Frost Sovereign frame, and Ice piece styling.",
            ),
            objectives = listOf(
                PhantomObjectiveDef("obj_fk_1", "ev_frozen_kingdom", "Solve 10 tactical puzzles", EventObjectiveMetric.SOLVED_PUZZLES, 10, 170, 90, 220, "board_christmas_frost"),
                PhantomObjectiveDef("obj_fk_2", "ev_frozen_kingdom", "Win 3 matches during Frozen Kingdom", EventObjectiveMetric.RANKED_WINS, 3, 260, 160, 380, "frame_frost_crown"),
                PhantomObjectiveDef("obj_fk_3", "ev_frozen_kingdom", "Review 1 game with Stockfish (>=70% Acc)", EventObjectiveMetric.HIGH_ACCURACY_REVIEWS, 1, 240, 140, 320, "badge_frozen_kingdom"),
            ),
        ),
        PhantomEventDef(
            id = "ev_dragons_gambit",
            kind = PhantomEventKind.DRAGONS_GAMBIT_BOSS,
            title = "Dragon's Gambit",
            subtitle = "Three-Stage AI Boss Raid",
            description = "Chip away at the Dragon's 3-phase boss health bar by defeating escalating Stockfish guardians in live matches.",
            themeName = "Inferno Dragon",
            primaryHex = 0xFF281010,
            secondaryHex = 0xFF7C1D1D,
            accentHex = 0xFFFB923C,
            bannerId = "b_088",
            iconKey = "dragon",
            startDayOffset = 5,
            endDayOffset = 50,
            launchDestination = "boss_raid",
            rules = listOf(
                "Defeat Phase 1, Phase 2, and Phase 3 Boss bots in order or individually.",
                "Each defeated phase reduces Dragon Boss HP and unlocks dragonic rewards.",
            ),
            objectives = listOf(
                PhantomObjectiveDef("obj_dg_1", "ev_dragons_gambit", "Defeat 1 Dragon Boss phase", EventObjectiveMetric.BOSS_STAGES_DEFEATED, 1, 220, 120, 300, "avatar_dragon_slayer"),
                PhantomObjectiveDef("obj_dg_2", "ev_dragons_gambit", "Defeat 2 Dragon Boss phases", EventObjectiveMetric.BOSS_STAGES_DEFEATED, 2, 340, 200, 480, "pieces_obsidian"),
                PhantomObjectiveDef("obj_dg_3", "ev_dragons_gambit", "Slay all 3 Dragon Boss phases", EventObjectiveMetric.BOSS_STAGES_DEFEATED, 3, 550, 350, 800, "badge_dragon_slayer"),
            ),
            bossPhases = listOf(
                BossPhaseDef(1, "ember_squire_boss", "Ignis Whelp (Phase I)", "Bronze Dragon Guardian", 1050, 33),
                BossPhaseDef(2, "obsidian_wyrm_boss", "Obsidian Wyrm (Phase II)", "Tactical Dragon General", 1450, 33),
                BossPhaseDef(3, "elder_crimson_boss", "Vaelgor the Eternal (Phase III)", "Grandmaster Dragon Boss", 1900, 34),
            ),
        ),
        PhantomEventDef(
            id = "ev_grand_finale",
            kind = PhantomEventKind.NIGHTFALL_GRAND_FINALE,
            title = "Nightfall Grand Finale",
            subtitle = "Combined Season Capstone",
            description = "Master multiple Phantom Ascension events to unlock the Grand Finale emblem and Phantom Ascendant title.",
            themeName = "Ascendant Obsidian",
            primaryHex = 0xFF100B22,
            secondaryHex = 0xFF2D1659,
            accentHex = 0xFFC084FC,
            bannerId = "event_ny_2027",
            iconKey = "finale",
            startDayOffset = 20,
            endDayOffset = 50,
            launchDestination = "events",
            rules = listOf(
                "Opens Day 20 of Phantom Ascension through Day 50.",
                "Combines completed seasonal events, wins, and high-accuracy game reviews.",
            ),
            objectives = listOf(
                PhantomObjectiveDef("obj_gf_1", "ev_grand_finale", "Complete 2 other seasonal events", EventObjectiveMetric.SEASON_EVENTS_COMPLETED, 2, 320, 180, 400),
                PhantomObjectiveDef("obj_gf_2", "ev_grand_finale", "Analyze 2 matches with Stockfish (>=75% Acc)", EventObjectiveMetric.HIGH_ACCURACY_REVIEWS, 2, 380, 220, 500, "title_grand_finalist"),
                PhantomObjectiveDef("obj_gf_3", "ev_grand_finale", "Complete 4 seasonal events", EventObjectiveMetric.SEASON_EVENTS_COMPLETED, 4, 650, 500, 1000, "badge_grand_finale"),
            ),
        ),
    )

    fun eventWindowDates(event: PhantomEventDef, season: SeasonDef = SeasonManager.phantomAscension): Pair<LocalDate, LocalDate> {
        val start = season.startDateUtc.plusDays((event.startDayOffset - 1).coerceAtLeast(0).toLong())
        val end = season.startDateUtc.plusDays((event.endDayOffset - 1).coerceAtLeast(event.startDayOffset - 1).toLong())
        return start to end
    }

    fun evaluateEventStatus(
        event: PhantomEventDef,
        season: SeasonDef = SeasonManager.phantomAscension,
        nowMs: Long = System.currentTimeMillis(),
        highestSeenMs: Long = 0L,
    ): Triple<EventStatus, Int, Int> {
        val effectiveMs = maxOf(nowMs, highestSeenMs)
        val effectiveDate = Instant.ofEpochMilli(effectiveMs).atZone(ZoneOffset.UTC).toLocalDate()
        val (startDate, endDate) = eventWindowDates(event, season)
        return when {
            effectiveDate.isBefore(startDate) -> {
                val days = (startDate.toEpochDay() - effectiveDate.toEpochDay()).toInt().coerceAtLeast(1)
                Triple(EventStatus.UPCOMING, days, 0)
            }
            effectiveDate.isAfter(endDate) -> Triple(EventStatus.EXPIRED, 0, 0)
            else -> {
                val endInstant = endDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant()
                val hrsTotal = java.time.Duration.between(Instant.ofEpochMilli(effectiveMs), endInstant).toHours().coerceAtLeast(0L)
                Triple(EventStatus.ACTIVE, (hrsTotal / 24L).toInt(), (hrsTotal % 24L).toInt())
            }
        }
    }

    fun objectiveClaimKey(objectiveId: String): String = "phantom_obj_$objectiveId"

    fun rawMetricValue(
        metric: EventObjectiveMetric,
        stats: SeasonActivityMetrics,
        event: PhantomEventDef,
    ): Int =
        when (metric) {
            EventObjectiveMetric.RANKED_WINS -> stats.rankedWinsInSeason
            EventObjectiveMetric.WIN_STREAK -> stats.maxWinStreak
            EventObjectiveMetric.MATCHES_PLAYED -> stats.matchesInSeason
            EventObjectiveMetric.SOLVED_PUZZLES -> stats.puzzlesSolvedInSeason
            EventObjectiveMetric.RUSH_HIGH_SCORE -> stats.bestRushScore
            EventObjectiveMetric.TACTICAL_THEMES_COUNT -> stats.distinctTacticalThemesSolved
            EventObjectiveMetric.RAPID_GAMES -> stats.rapidGamesInSeason
            EventObjectiveMetric.BLITZ_WINS -> stats.blitzWinsInSeason
            EventObjectiveMetric.BULLET_GAMES -> stats.bulletGamesInSeason
            EventObjectiveMetric.DRAWS_OR_WINS -> stats.drawsOrWinsInSeason
            EventObjectiveMetric.BOSS_STAGES_DEFEATED -> event.bossPhases.count { it.botId in stats.defeatedBotIds }
            EventObjectiveMetric.SEASON_EVENTS_COMPLETED -> stats.distinctCompletedEventsCount
            EventObjectiveMetric.HIGH_ACCURACY_REVIEWS -> stats.analyzedGamesWithHighAccuracy
        }

    fun evaluateAll(
        stats: SeasonActivityMetrics,
        claimedKeys: Set<String>,
        nowMs: Long = System.currentTimeMillis(),
        highestSeenMs: Long = 0L,
        season: SeasonDef = SeasonManager.phantomAscension,
    ): List<PhantomEventSnapshot> {
        // First pass: evaluate non-finale events to count completed events for Nightfall Grand Finale
        fun evalSingle(ev: PhantomEventDef, metrics: SeasonActivityMetrics): PhantomEventSnapshot {
            val (status, days, hrs) = evaluateEventStatus(ev, season, nowMs, highestSeenMs)
            val isLive = status == EventStatus.ACTIVE
            var pts = 0
            var maxPts = 0
            val objStates =
                ev.objectives.map { obj ->
                    val raw = rawMetricValue(obj.metric, metrics, ev).coerceAtMost(obj.target)
                    val done = raw >= obj.target
                    val claimed = objectiveClaimKey(obj.id) in claimedKeys
                    maxPts += obj.eventPointsReward
                    if (done) pts += obj.eventPointsReward
                    PhantomObjectiveState(
                        def = obj,
                        progress = raw,
                        completed = done,
                        claimed = claimed,
                        claimableNow = isLive && done && !claimed,
                    )
                }
            val defeatedHp =
                if (ev.bossPhases.isEmpty()) 0
                else ev.bossPhases.filter { it.botId in metrics.defeatedBotIds }.sumOf { it.hpWeight }
            return PhantomEventSnapshot(
                def = ev,
                status = status,
                daysLeft = days,
                hoursLeft = hrs,
                objectives = objStates,
                earnedPoints = pts,
                maxPoints = maxPts,
                completedObjectives = objStates.count { it.completed },
                claimableRewardsCount = objStates.count { it.claimableNow },
                allObjectivesDone = objStates.all { it.completed },
                bossRemainingHpPercent = (100 - defeatedHp).coerceIn(0, 100),
            )
        }

        val initial = events.map { evalSingle(it, stats) }
        val completedOtherCount = initial.count { it.def.id != "ev_grand_finale" && it.allObjectivesDone }
        val updatedStats = stats.copy(distinctCompletedEventsCount = completedOtherCount)
        return events.map { evalSingle(it, updatedStats) }
    }
}
