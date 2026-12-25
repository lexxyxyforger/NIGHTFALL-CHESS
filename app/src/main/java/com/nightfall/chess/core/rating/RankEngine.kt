package com.nightfall.chess.core.rating

import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import kotlin.math.roundToInt

/** Competitive rank ladder. Thresholds are rating points in any rated category. */
data class RankDef(
    val id: String,
    val name: String,
    val minRating: Int,
    val tier: Int,
    val emblem: String,
    val accentHex: Long,
    val rewardXp: Int,
    val perk: String,
)

data class RankProgress(
    val rank: RankDef,
    val next: RankDef?,
    val rating: Int,
    val pointsIntoRank: Int,
    val pointsForNext: Int,
    val progress: Float,
)

data class RankChange(
    val from: RankDef,
    val to: RankDef,
    val promoted: Boolean,
    val rating: Int,
    val category: TimeCategory,
)

object RankEngine {
    val ranks =
        listOf(
            RankDef("rookie", "Rookie", 0, 1, "♟", 0xFF94A3B8, 0, "First steps on the board"),
            RankDef("bronze", "Bronze", 900, 2, "♟", 0xFFB87333, 50, "Bronze emblem"),
            RankDef("silver", "Silver", 1100, 3, "♞", 0xFFCBD5E1, 100, "Silver emblem"),
            RankDef("gold", "Gold", 1300, 4, "♝", 0xFFF59E0B, 150, "Gold emblem"),
            RankDef("platinum", "Platinum", 1500, 5, "♜", 0xFF22D3EE, 225, "Platinum emblem"),
            RankDef("diamond", "Diamond", 1700, 6, "♛", 0xFF38BDF8, 300, "Diamond emblem"),
            RankDef("master", "Master", 1900, 7, "♚", 0xFFA855F7, 450, "Master title"),
            RankDef("grandmaster", "Grandmaster", 2100, 8, "✦", 0xFFF472B6, 600, "Grandmaster title"),
            RankDef("elite_gm", "Elite Grandmaster", 2300, 9, "✧", 0xFFFB7185, 800, "Elite Grandmaster title"),
            RankDef("nightfall_legend", "Nightfall Legend", 2500, 10, "★", 0xFFFDE047, 1000, "Nightfall Legend title"),
        )

    fun rankFor(rating: Int): RankDef = ranks.lastOrNull { rating >= it.minRating } ?: ranks.first()

    fun rankById(id: String): RankDef = ranks.firstOrNull { it.id == id } ?: ranks.first()

    fun progressFor(rating: Int): RankProgress {
        val rank = rankFor(rating)
        val next = ranks.getOrNull(ranks.indexOf(rank) + 1)
        return if (next == null) {
            RankProgress(rank, null, rating, rating - rank.minRating, 0, 1f)
        } else {
            val span = (next.minRating - rank.minRating).coerceAtLeast(1)
            val into = (rating - rank.minRating).coerceIn(0, span)
            RankProgress(rank, next, rating, into, span, (into.toFloat() / span).coerceIn(0f, 1f))
        }
    }

    /** Returns a promotion/demotion event when the rating crosses a rank boundary. */
    fun changeFor(
        oldRating: Int,
        newRating: Int,
        category: TimeCategory,
    ): RankChange? {
        val from = rankFor(oldRating)
        val to = rankFor(newRating)
        if (from.id == to.id) return null
        return RankChange(from, to, to.tier > from.tier, newRating, category)
    }

    /** Rank protection is opt-in only for an explicitly tagged casual mode. */
    fun applyOptionalProtection(
        oldRating: Int,
        delta: Int,
        protectedMode: Boolean,
    ): Int {
        if (!protectedMode || delta >= 0) return oldRating + delta
        // Explicit protection only prevents demotion below the current rank floor.
        val floor = rankFor(oldRating).minRating
        return maxOf(oldRating + delta, maxOf(floor, oldRating - 25))
    }
}

/** Local seasons: one per calendar quarter. All comparisons are local to the device. */
data class SeasonInfo(
    val id: String,
    val name: String,
    val startEpochDay: Long,
    val endEpochDay: Long,
) {
    val daysLeft: Int
        get() = (endEpochDay - LocalDate.now().toEpochDay()).coerceAtLeast(0).toInt()
}

object SeasonEngine {
    fun current(date: LocalDate = LocalDate.now()): SeasonInfo {
        val quarter = (date.monthValue - 1) / 3 + 1
        val startMonth = (quarter - 1) * 3 + 1
        val start = LocalDate.of(date.year, startMonth, 1)
        val end = start.plusMonths(3).minusDays(1)
        return SeasonInfo(
            id = "${date.year}-Q$quarter",
            name = "Nightfall Season $quarter · ${date.year}",
            startEpochDay = start.toEpochDay(),
            endEpochDay = end.toEpochDay(),
        )
    }

    fun seasonOfEpochDay(epochDay: Long): String {
        val season = current(LocalDate.ofEpochDay(epochDay))
        return season.id
    }

    /** Deterministic seasonal challenge list based on the season id. */
    fun challenges(season: SeasonInfo): List<SeasonChallenge> {
        val seed = season.id.hashCode()
        val gamesTarget = 8 + (kotlin.math.abs(seed) % 5)
        val puzzleTarget = 15 + (kotlin.math.abs(seed / 7) % 11)
        val rankTarget = listOf("gold", "platinum", "diamond")[kotlin.math.abs(seed / 13) % 3]
        return listOf(
            SeasonChallenge("season_games", "Play $gamesTarget rated games this season", gamesTarget, 300),
            SeasonChallenge("season_puzzles", "Solve $puzzleTarget puzzles this season", puzzleTarget, 350),
            SeasonChallenge("season_rank", "Reach ${RankEngine.rankById(rankTarget).name} this season", 1, 500),
        )
    }
}

data class SeasonChallenge(
    val id: String,
    val description: String,
    val target: Int,
    val xpReward: Int,
)

/** Daily and weekly local challenges derived from the date, tracked from real activity. */
data class DailyChallenge(
    val id: String,
    val periodKey: String,
    val title: String,
    val description: String,
    val target: Int,
    val xpReward: Int,
)

data class ChallengeProgress(
    val challenge: DailyChallenge,
    val progress: Int,
    val complete: Boolean,
    val claimed: Boolean,
)

data class GameActivity(
    val playedAt: Long,
    val won: Boolean,
)

data class ChallengeStats(
    val gamesToday: Int = 0,
    val winsToday: Int = 0,
    val puzzlesToday: Int = 0,
    val lessonsToday: Int = 0,
    val gamesThisWeek: Int = 0,
    val puzzlesThisWeek: Int = 0,
    val lessonsThisWeek: Int = 0,
    val bestRushScore: Int = 0,
)

fun startOfDayMillis(date: LocalDate = LocalDate.now()): Long =
    date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun startOfWeekMillis(date: LocalDate = LocalDate.now()): Long {
    val monday = date.minusDays((date.dayOfWeek.value - 1).toLong())
    return monday.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}

fun buildChallengeStats(
    now: LocalDate = LocalDate.now(),
    games: List<GameActivity>,
    puzzleSolvedAt: List<Long>,
    lessonOrDrillAt: List<Long>,
    bestRushScore: Int,
): ChallengeStats {
    val dayStart = startOfDayMillis(now)
    val weekStart = startOfWeekMillis(now)
    return ChallengeStats(
        gamesToday = games.count { it.playedAt >= dayStart },
        winsToday = games.count { it.playedAt >= dayStart && it.won },
        puzzlesToday = puzzleSolvedAt.count { it >= dayStart },
        lessonsToday = lessonOrDrillAt.count { it >= dayStart },
        gamesThisWeek = games.count { it.playedAt >= weekStart },
        puzzlesThisWeek = puzzleSolvedAt.count { it >= weekStart },
        lessonsThisWeek = lessonOrDrillAt.count { it >= weekStart },
        bestRushScore = bestRushScore,
    )
}

object ChallengeEngine {
    fun daily(date: LocalDate = LocalDate.now()): DailyChallenge {
        val day = date.toEpochDay()
        val templates =
            listOf(
                Triple("daily_win", "Win a game", 1),
                Triple("daily_play", "Play 2 games", 2),
                Triple("daily_puzzles", "Solve 3 puzzles", 3),
                Triple("daily_lesson", "Complete a lesson or drill", 1),
                Triple("daily_rush", "Score 5+ in Puzzle Rush", 1),
            )
        val pick = templates[(kotlin.math.abs(day) % templates.size).toInt()]
        val period = date.toString()
        return DailyChallenge(
            id = pick.first,
            periodKey = period,
            title = "Daily Challenge",
            description = pick.second,
            target = pick.third,
            xpReward = 75,
        )
    }

    fun weekly(date: LocalDate = LocalDate.now()): DailyChallenge {
        val week = date.minusDays((date.dayOfWeek.value - 1).toLong())
        val weekNum = (week.toEpochDay() / 7).toInt()
        val period = "W$weekNum"
        val options =
            listOf(
                DailyChallenge("weekly_puzzles", period, "Weekly Tactics", "Solve 15 puzzles this week", 15, 250),
                DailyChallenge("weekly_games", period, "Weekly Campaign", "Play 6 games this week", 6, 250),
                DailyChallenge("weekly_lessons", period, "Weekly Study", "Complete 3 lessons or drills this week", 3, 250),
            )
        return options[(kotlin.math.abs(weekNum) % options.size)]
    }

    fun streakMultiplier(streak: Int): Double = 1.0 + (streak.coerceIn(0, 10) * 0.05)

    fun progress(challenge: DailyChallenge, stats: ChallengeStats): ChallengeProgress {
        val raw =
            when (challenge.id) {
                "daily_win" -> stats.winsToday
                "daily_play" -> stats.gamesToday
                "daily_puzzles" -> stats.puzzlesToday
                "daily_lesson" -> stats.lessonsToday
                "daily_rush" -> if (stats.bestRushScore >= 5) 1 else 0
                "weekly_puzzles" -> stats.puzzlesThisWeek
                "weekly_games" -> stats.gamesThisWeek
                "weekly_lessons" -> stats.lessonsThisWeek
                else -> 0
            }
        val clamped = raw.coerceAtMost(challenge.target)
        val complete = clamped >= challenge.target
        return ChallengeProgress(challenge, clamped, complete, claimed = complete)
    }
}

/** Rating helper for the separate training rating. */
object TrainingRating {
    fun update(current: Int, lessonRating: Int, completed: Boolean, sessions: Int): RatingUpdate =
        EloCalculator.update(current, lessonRating, if (completed) 1.0 else 0.25, sessions).let {
            // Training never punishes below an attempted baseline; completed = win vs lesson rating.
            if (completed) it else it.copy(newRating = current, delta = 0)
        }

    fun rounded(rating: Int): Int = (rating / 25.0).roundToInt() * 25
}

object PuzzleRating {
    fun update(current: Int, puzzleRating: Int, solved: Boolean, attempts: Int): RatingUpdate =
        EloCalculator.update(current, puzzleRating, if (solved) 1.0 else 0.0, attempts)
}

// Re-exported for compatibility with older references.
fun YearMonth.seasonId(): String = SeasonEngine.current(atDay(1)).id
