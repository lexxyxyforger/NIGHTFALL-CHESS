package com.nightfall.chess.core.analytics

import com.nightfall.chess.data.local.db.GameEntity
import com.nightfall.chess.data.local.db.PuzzleAttemptEntity
import com.nightfall.chess.data.local.db.RatingHistoryEntity
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

enum class StatsDateRange(val label: String, val daysBack: Long?) {
    LAST_7("7 Days", 7L),
    LAST_30("30 Days", 30L),
    LAST_90("90 Days", 90L),
    YEARLY("1 Year", 365L),
    ALL("All Time", null),
    CUSTOM("Custom", null),
}

data class NamedCount(val label: String, val value: Double, val secondary: String = "")
data class BotPerfSummary(val botName: String, val games: Int, val wins: Int, val draws: Int, val losses: Int)
data class OpeningPerfSummary(val opening: String, val games: Int, val wins: Int, val draws: Int, val losses: Int)

data class FullStatsSnapshot(
    val totalGames: Int,
    val wins: Int,
    val draws: Int,
    val losses: Int,
    val ratingSeries: List<Int>,
    val accuracySeries: List<Double>,
    val timeControlPerf: List<NamedCount>,
    val openingPerf: List<OpeningPerfSummary>,
    val puzzleRatingSeries: List<Int>,
    val dailyActivityCounts: List<NamedCount>,
    val durationBuckets: List<NamedCount>,
    val mistakesAndBlundersPerGame: List<NamedCount>,
    val botPerf: List<BotPerfSummary>,
    val streakTimeline: List<Int>,
    val maxStreakInWindow: Int,
    val monthlyPerf: List<NamedCount>,
)

object StatsAnalytics {
    fun filterTimestamp(
        ts: Long,
        range: StatsDateRange,
        customStartEpochDay: Long? = null,
        customEndEpochDay: Long? = null,
        nowMillis: Long = System.currentTimeMillis(),
    ): Boolean {
        return when (range) {
            StatsDateRange.ALL -> true
            StatsDateRange.CUSTOM -> {
                val day = Instant.ofEpochMilli(ts).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()
                val start = customStartEpochDay ?: Long.MIN_VALUE
                val end = customEndEpochDay ?: Long.MAX_VALUE
                day in start..end
            }
            else -> {
                val cutoff = nowMillis - (range.daysBack ?: 30L) * 86_400_000L
                ts >= cutoff
            }
        }
    }

    fun isWin(g: GameEntity): Boolean =
        (g.result == "1-0" && g.playerIsWhite) || (g.result == "0-1" && !g.playerIsWhite)

    fun isDraw(g: GameEntity): Boolean = g.result == "1/2-1/2"

    fun compute(
        games: List<GameEntity>,
        ratingHistory: List<RatingHistoryEntity>,
        puzzleAttempts: List<PuzzleAttemptEntity>,
        selectedCategoryName: String,
        range: StatsDateRange,
        customStartDay: Long? = null,
        customEndDay: Long? = null,
        nowMillis: Long = System.currentTimeMillis(),
    ): FullStatsSnapshot {
        val gWindow = games.filter { filterTimestamp(it.playedAt, range, customStartDay, customEndDay, nowMillis) }
            .sortedBy { it.playedAt }
        val rWindow = ratingHistory.filter {
            it.category == selectedCategoryName && filterTimestamp(it.recordedAt, range, customStartDay, customEndDay, nowMillis)
        }.sortedBy { it.recordedAt }
        val pWindow = puzzleAttempts.filter { filterTimestamp(it.attemptedAt, range, customStartDay, customEndDay, nowMillis) }
            .sortedBy { it.attemptedAt }

        val wins = gWindow.count(::isWin)
        val draws = gWindow.count(::isDraw)
        val losses = (gWindow.size - wins - draws).coerceAtLeast(0)

        // 1. Rating progression
        val ratingSeries = rWindow.map { it.rating }

        // 3. Accuracy progression (real reviewed games only)
        val reviewed = gWindow.filter { it.hasReview }
        val accuracySeries = reviewed.map { if (it.playerIsWhite) it.accuracyWhite else it.accuracyBlack }

        // 4. Performance by time control (win % per category)
        val tcPerf =
            gWindow.groupBy { it.timeCategory }.entries.sortedBy { it.key }.map { (cat, list) ->
                val w = list.count(::isWin)
                val pct = if (list.isEmpty()) 0.0 else w * 100.0 / list.size
                NamedCount(cat, pct, "$w/${list.size} wins")
            }

        // 5. Opening performance
        val openingPerf =
            gWindow.mapNotNull { g -> g.openingName?.takeIf { it.isNotBlank() }?.let { it to g } }
                .groupBy({ it.first }, { it.second })
                .entries
                .sortedByDescending { it.value.size }
                .take(8)
                .map { (op, list) ->
                    val w = list.count(::isWin)
                    val d = list.count(::isDraw)
                    OpeningPerfSummary(op, list.size, w, d, (list.size - w - d).coerceAtLeast(0))
                }

        // 6. Puzzle rating progression
        val puzzleSeries = pWindow.map { it.ratingAfter }

        // 7. Daily activity (last 10 active dates in window)
        val zone = ZoneId.systemDefault()
        val activityMap = HashMap<LocalDate, Int>()
        for (g in gWindow) {
            val d = Instant.ofEpochMilli(g.playedAt).atZone(zone).toLocalDate()
            activityMap[d] = (activityMap[d] ?: 0) + 1
        }
        for (p in pWindow) {
            val d = Instant.ofEpochMilli(p.attemptedAt).atZone(zone).toLocalDate()
            activityMap[d] = (activityMap[d] ?: 0) + 1
        }
        val dailyActivity =
            activityMap.entries.sortedBy { it.key }.takeLast(12).map { (d, cnt) ->
                NamedCount("${d.monthValue}/${d.dayOfMonth}", cnt.toDouble(), "$cnt events")
            }

        // 8. Game duration buckets
        val durationBuckets =
            listOf("<2m" to gWindow.count { it.durationSeconds in 1 until 120 }, "2–10m" to gWindow.count { it.durationSeconds in 120..600 }, "10m+" to gWindow.count { it.durationSeconds > 600 })
                .map { (label, cnt) -> NamedCount(label, cnt.toDouble(), "$cnt games") }

        // 9. Blunders + Mistakes trend per reviewed game
        val errTrend =
            reviewed.takeLast(14).mapIndexed { i, g ->
                NamedCount("#${i + 1}", (g.mistakeCount + g.blunderCount).toDouble(), "${g.mistakeCount}M/${g.blunderCount}B")
            }

        // 10. Bot match performance
        val botPerf =
            gWindow.filter { it.mode.startsWith("BOT") || it.mode == "TOURNAMENT" }
                .groupBy { if (it.playerIsWhite) it.blackName else it.whiteName }
                .entries
                .sortedByDescending { it.value.size }
                .take(10)
                .map { (name, list) ->
                    val w = list.count(::isWin)
                    val d = list.count(::isDraw)
                    BotPerfSummary(name, list.size, w, d, (list.size - w - d).coerceAtLeast(0))
                }

        // 11. Winning streak progression
        var curStreak = 0
        var maxStreak = 0
        val streakTimeline = ArrayList<Int>(gWindow.size)
        for (g in gWindow) {
            if (isWin(g)) {
                curStreak++
                if (curStreak > maxStreak) maxStreak = curStreak
            } else if (!isDraw(g)) {
                curStreak = 0
            }
            streakTimeline.add(curStreak)
        }

        // 12. Monthly performance
        val monthlyPerf =
            gWindow.groupBy { YearMonth.from(Instant.ofEpochMilli(it.playedAt).atZone(zone)) }
                .entries.sortedBy { it.key }.takeLast(6).map { (ym, list) ->
                    val w = list.count(::isWin)
                    val pct = if (list.isEmpty()) 0.0 else w * 100.0 / list.size
                    NamedCount("${ym.monthValue}/${ym.year % 100}", pct, "${list.size}g · $w wins")
                }

        return FullStatsSnapshot(
            totalGames = gWindow.size,
            wins = wins,
            draws = draws,
            losses = losses,
            ratingSeries = ratingSeries,
            accuracySeries = accuracySeries,
            timeControlPerf = tcPerf,
            openingPerf = openingPerf,
            puzzleRatingSeries = puzzleSeries,
            dailyActivityCounts = dailyActivity,
            durationBuckets = durationBuckets,
            mistakesAndBlundersPerGame = errTrend,
            botPerf = botPerf,
            streakTimeline = streakTimeline,
            maxStreakInWindow = maxStreak,
            monthlyPerf = monthlyPerf,
        )
    }

    fun exportReportText(
        username: String,
        snap: FullStatsSnapshot,
        categoryLabel: String,
        rangeLabel: String,
        currentRating: Int,
    ): String {
        val avgAcc = if (snap.accuracySeries.isEmpty()) "N/A" else "%.1f%%".format(snap.accuracySeries.average())
        val topOpen = snap.openingPerf.firstOrNull()?.let { "${it.opening} (${it.games}g, ${it.wins}W)" } ?: "No openings yet"
        val topBot = snap.botPerf.firstOrNull()?.let { "${it.botName} (${it.games}g, ${it.wins}W-${it.losses}L)" } ?: "No bot matches yet"
        return buildString {
            appendLine("=== NIGHTFALL CHESS 3.0 · PERFORMANCE REPORT ===")
            appendLine("Player: $username")
            appendLine("Category: $categoryLabel (Current Local Elo: $currentRating)")
            appendLine("Window: $rangeLabel")
            appendLine("Games: ${snap.totalGames} (${snap.wins}W / ${snap.draws}D / ${snap.losses}L)")
            appendLine("Reviewed Accuracy Avg: $avgAcc")
            appendLine("Max Win Streak in Window: ${snap.maxStreakInWindow}")
            appendLine("Top Opening: $topOpen")
            appendLine("Most Played Opponent: $topBot")
            append("Note: Local offline Nightfall rating & records (not FIDE/Chess.com).")
        }
    }
}
