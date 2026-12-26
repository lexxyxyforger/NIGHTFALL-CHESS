package com.nightfall.chess.ui.screens.profile

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.analytics.NamedCount
import com.nightfall.chess.core.analytics.StatsAnalytics
import com.nightfall.chess.core.analytics.StatsDateRange
import com.nightfall.chess.core.rating.EloCalculator
import com.nightfall.chess.core.rating.LeagueEngine
import com.nightfall.chess.core.rating.TimeCategory
import com.nightfall.chess.data.local.db.GameEntity
import com.nightfall.chess.data.local.db.ProfileEntity
import com.nightfall.chess.data.local.db.PuzzleAttemptEntity
import com.nightfall.chess.data.local.db.RatingHistoryEntity
import com.nightfall.chess.engine.BotCatalog
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallPill
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun FullStatisticsDashboardScreen(
    profile: ProfileEntity?,
    history: List<RatingHistoryEntity>,
    games: List<GameEntity>,
    puzzleAttempts: List<PuzzleAttemptEntity>,
    onBack: (() -> Unit)? = null,
) {
    var selectedCat by remember { mutableStateOf(TimeCategory.RAPID) }
    var selectedRange by remember { mutableStateOf(StatsDateRange.ALL) }
    var customStartDaysAgo by remember { mutableFloatStateOf(30f) }
    var customEndDaysAgo by remember { mutableFloatStateOf(0f) }
    var exportedBanner by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current

    val todayEpoch = remember { LocalDate.now().toEpochDay() }
    val snap =
        remember(games, history, puzzleAttempts, selectedCat, selectedRange, customStartDaysAgo, customEndDaysAgo) {
            val startDay = todayEpoch - customStartDaysAgo.roundToInt().toLong()
            val endDay = todayEpoch - minOf(customEndDaysAgo.roundToInt(), customStartDaysAgo.roundToInt()).toLong()
            StatsAnalytics.compute(
                games = games,
                ratingHistory = history,
                puzzleAttempts = puzzleAttempts,
                selectedCategoryName = selectedCat.name,
                range = selectedRange,
                customStartDay = startDay,
                customEndDay = endDay,
            )
        }

    val curRating =
        when (selectedCat) {
            TimeCategory.BULLET -> profile?.bulletRating ?: 1200
            TimeCategory.BLITZ -> profile?.blitzRating ?: 1200
            TimeCategory.RAPID -> profile?.rapidRating ?: 1200
            TimeCategory.CLASSICAL -> profile?.classicalRating ?: 1200
            TimeCategory.PUZZLE -> profile?.puzzleRating ?: 1200
            TimeCategory.TRAINING -> profile?.trainingRating ?: 1200
            TimeCategory.VARIANT -> profile?.variantRating ?: 1200
        }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Statistics & Analytics",
            subtitle = "Real Local Records · 12 Charts · Local Bot/Game Elo",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                val bots = remember { BotCatalog.bots.take(18) }
                var compIdx by remember { mutableStateOf(0) }
                val targetBot = bots[compIdx.coerceIn(0, bots.lastIndex)]
                val expectedPct = (EloCalculator.expectedScore(curRating, targetBot.rating) * 100.0).roundToInt()
                val h2hGames = remember(games, targetBot.name) {
                    games.filter {
                        val opp = if (it.playerIsWhite) it.blackName else it.whiteName
                        opp.equals(targetBot.name, ignoreCase = true)
                    }
                }
                val h2hWins = h2hGames.count { (it.result == "1-0" && it.playerIsWhite) || (it.result == "0-1" && !it.playerIsWhite) }
                val h2hDraws = h2hGames.count { it.result == "1/2-1/2" }
                val h2hLosses = (h2hGames.size - h2hWins - h2hDraws).coerceAtLeast(0)
                val myLeague = LeagueEngine.leagueFor(curRating)
                val botLeague = LeagueEngine.leagueFor(targetBot.rating)

                NightfallCard(highlighted = true) {
                    Text("Competitor Compare (Player vs AI)", style = nfDisplay(15))
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        bots.forEachIndexed { i, b ->
                            NightfallPill("${b.name} (${b.rating})", compIdx == i, { compIdx = i })
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(profile?.displayName ?: "You", style = nfDisplay(14, NfColors.Emerald))
                            Text("${myLeague.emblem} $curRating Elo (${selectedCat.label})", style = nfBody(12, color = NfColors.TextSecondary))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(targetBot.name, style = nfDisplay(14, NfColors.Lavender))
                            Text("${botLeague.emblem} ${targetBot.rating} Elo (${targetBot.archetype.label})", style = nfBody(12, color = NfColors.TextSecondary))
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Expected Win Score: $expectedPct% · Head-to-Head Record: $h2hWins W / $h2hDraws D / $h2hLosses L (${h2hGames.size} games)",
                        style = nfBody(12, FontWeight.Bold, NfColors.Cyan),
                    )
                }
            }

            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (r in StatsDateRange.entries) {
                        NightfallPill(r.label, selectedRange == r, { selectedRange = r })
                    }
                }
                if (selectedRange == StatsDateRange.CUSTOM) {
                    Spacer(Modifier.height(6.dp))
                    NightfallCard {
                        Text("Custom Window: ${customStartDaysAgo.roundToInt()}d ago → ${customEndDaysAgo.roundToInt()}d ago", style = nfBody(12, FontWeight.Bold))
                        Slider(value = customStartDaysAgo, onValueChange = { customStartDaysAgo = it }, valueRange = 1f..365f)
                        Slider(value = customEndDaysAgo, onValueChange = { customEndDaysAgo = it }, valueRange = 0f..customStartDaysAgo.coerceAtLeast(1f))
                    }
                }
            }

            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (cat in TimeCategory.entries) {
                        NightfallPill(cat.label, selectedCat == cat, { selectedCat = cat })
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NightfallCard(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val report =
                                StatsAnalytics.exportReportText(
                                    username = profile?.username ?: "NightfallPlayer",
                                    snap = snap,
                                    categoryLabel = selectedCat.label,
                                    rangeLabel = selectedRange.label,
                                    currentRating = curRating,
                                )
                            clipboard.setText(AnnotatedString(report))
                            exportedBanner = true
                        },
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Export Performance Report (Copy Text)", style = nfDisplay(14, NfColors.ElectricPurple))
                            Text(if (exportedBanner) "Copied ✓" else "Copy", style = nfBody(12, FontWeight.Bold, if (exportedBanner) NfColors.Emerald else NfColors.Lavender))
                        }
                    }
                }
            }

            // 1. Rating Progression
            item {
                NightfallCard(highlighted = true) {
                    Text("1. Rating Progression (${selectedCat.label})", style = nfDisplay(15))
                    Text("Current: $curRating · ${LeagueEngine.leagueFor(curRating).name} (local bot rating)", style = nfBody(12, color = NfColors.Lavender))
                    Spacer(Modifier.height(8.dp))
                    LineSeriesChart(
                        values = snap.ratingSeries.map { it.toDouble() },
                        lineColor = NfColors.ElectricPurple,
                        unitSuffix = "",
                        emptyHint = "Finish at least 2 rated ${selectedCat.label.lowercase()} sessions to plot progression.",
                    )
                }
            }

            // 2. Win/Loss/Draw Distribution
            item {
                NightfallCard {
                    Text("2. Win / Loss / Draw Distribution (${snap.totalGames} games)", style = nfDisplay(15))
                    Spacer(Modifier.height(8.dp))
                    val total = snap.totalGames.coerceAtLeast(1).toFloat()
                    Row(Modifier.fillMaxWidth().height(18.dp).clip(RoundedCornerShape(9.dp))) {
                        if (snap.wins > 0) Box(Modifier.weight(snap.wins / total).fillMaxSize().background(NfColors.Emerald))
                        if (snap.draws > 0) Box(Modifier.weight(snap.draws / total).fillMaxSize().background(NfColors.Amber))
                        if (snap.losses > 0) Box(Modifier.weight(snap.losses / total).fillMaxSize().background(NfColors.Crimson))
                        if (snap.totalGames == 0) Box(Modifier.weight(1f).fillMaxSize().background(NfColors.SurfaceHigh))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Wins: ${snap.wins} (${(snap.wins * 100f / total).roundToInt()}%)", style = nfBody(12, FontWeight.Bold, NfColors.Emerald))
                        Text("Draws: ${snap.draws}", style = nfBody(12, FontWeight.Bold, NfColors.Amber))
                        Text("Losses: ${snap.losses}", style = nfBody(12, FontWeight.Bold, NfColors.Crimson))
                    }
                }
            }

            // 3. Accuracy Progression
            item {
                NightfallCard {
                    val avg = if (snap.accuracySeries.isEmpty()) 0.0 else snap.accuracySeries.average()
                    Text("3. Accuracy Progression (Avg %.1f%%)".format(avg), style = nfDisplay(15))
                    Spacer(Modifier.height(8.dp))
                    LineSeriesChart(
                        values = snap.accuracySeries,
                        lineColor = NfColors.Cyan,
                        unitSuffix = "%",
                        emptyHint = "Run Stockfish Game Review on at least 2 games to chart accuracy.",
                    )
                }
            }

            // 4. Performance by Time Control
            item {
                BarSeriesCard("4. Performance by Time Control (Win %)", snap.timeControlPerf, NfColors.ElectricPurple, "%")
            }

            // 5. Opening Performance
            item {
                NightfallCard {
                    Text("5. Opening Performance (Top 8 Played)", style = nfDisplay(15))
                    Spacer(Modifier.height(8.dp))
                    if (snap.openingPerf.isEmpty()) {
                        Text("No named openings recorded in this date window.", style = nfBody(12, color = NfColors.TextSecondary))
                    } else {
                        for (op in snap.openingPerf) {
                            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(op.opening, style = nfBody(12), modifier = Modifier.weight(1f))
                                Text("${op.wins}W-${op.draws}D-${op.losses}L (${op.games})", style = nfBody(12, FontWeight.Bold, NfColors.Lavender))
                            }
                        }
                    }
                }
            }

            // 6. Puzzle Rating Progression
            item {
                NightfallCard {
                    Text("6. Puzzle Rating Progression (Current ${profile?.puzzleRating ?: 1200})", style = nfDisplay(15))
                    Spacer(Modifier.height(8.dp))
                    LineSeriesChart(
                        values = snap.puzzleRatingSeries.map { it.toDouble() },
                        lineColor = NfColors.Amber,
                        unitSuffix = "",
                        emptyHint = "Solve at least 2 rated puzzles to chart puzzle progression.",
                    )
                }
            }

            // 7. Daily Activity
            item {
                BarSeriesCard("7. Daily Activity (Games + Puzzles)", snap.dailyActivityCounts, NfColors.Emerald, "")
            }

            // 8. Game Duration
            item {
                BarSeriesCard("8. Game Duration Buckets", snap.durationBuckets, NfColors.Cyan, " games")
            }

            // 9. Blunders & Mistakes
            item {
                BarSeriesCard("9. Blunders + Mistakes per Reviewed Game", snap.mistakesAndBlundersPerGame, NfColors.Crimson, "")
            }

            // 10. Bot Match Performance
            item {
                NightfallCard {
                    Text("10. Bot Match Performance", style = nfDisplay(15))
                    Spacer(Modifier.height(8.dp))
                    if (snap.botPerf.isEmpty()) {
                        Text("Play against AI bots to track per-opponent win/loss records.", style = nfBody(12, color = NfColors.TextSecondary))
                    } else {
                        for (b in snap.botPerf) {
                            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(b.botName, style = nfBody(13, FontWeight.Bold), modifier = Modifier.weight(1f))
                                Text("${b.wins}W / ${b.draws}D / ${b.losses}L", style = nfBody(12, color = NfColors.Lavender))
                            }
                        }
                    }
                }
            }

            // 11. Winning Streak
            item {
                NightfallCard {
                    Text("11. Winning Streak Progression (Peak in Window: ${snap.maxStreakInWindow})", style = nfDisplay(15))
                    Spacer(Modifier.height(8.dp))
                    LineSeriesChart(
                        values = snap.streakTimeline.map { it.toDouble() },
                        lineColor = NfColors.Emerald,
                        unitSuffix = " wins",
                        emptyHint = "Play at least 2 games to chart streak momentum.",
                    )
                }
            }

            // 12. Monthly Performance
            item {
                BarSeriesCard("12. Monthly Performance (Win %)", snap.monthlyPerf, NfColors.Amber, "%")
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun LineSeriesChart(
    values: List<Double>,
    lineColor: Color,
    unitSuffix: String,
    emptyHint: String,
) {
    if (values.size < 2) {
        Text(emptyHint, style = nfBody(12, color = NfColors.TextSecondary))
        return
    }
    var selectedIdx by remember(values) { mutableStateOf(values.lastIndex) }
    val minV = values.min()
    val maxV = values.max()
    val span = (maxV - minV).coerceAtLeast(1.0)

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Min: ${minV.roundToInt()}$unitSuffix", style = nfBody(10, color = NfColors.TextMuted))
        Text("Point #${selectedIdx + 1}: ${values.getOrElse(selectedIdx) { 0.0 }.roundToInt()}$unitSuffix", style = nfBody(11, FontWeight.Bold, lineColor))
        Text("Max: ${maxV.roundToInt()}$unitSuffix", style = nfBody(10, color = NfColors.TextMuted))
    }
    Spacer(Modifier.height(4.dp))
    Canvas(Modifier.fillMaxWidth().height(120.dp)) {
        val grid = NfColors.Border.copy(alpha = 0.45f)
        drawLine(grid, Offset(0f, 0f), Offset(size.width, 0f), 1f)
        drawLine(grid, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), 1f)
        drawLine(grid, Offset(0f, size.height), Offset(size.width, size.height), 1f)

        val pts = values.mapIndexed { i, v ->
            val x = (i.toFloat() / (values.size - 1)) * size.width
            val y = size.height - ((v - minV) / span * (size.height - 16f)).toFloat() - 8f
            Offset(x, y)
        }
        val path = Path().apply {
            pts.forEachIndexed { idx, p -> if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
        }
        val fill = Path().apply {
            addPath(path)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(fill, Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.28f), Color.Transparent)))
        drawPath(path, lineColor, style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        pts.lastOrNull()?.let { drawCircle(lineColor, radius = 6f, center = it) }
    }
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        values.forEachIndexed { idx, v ->
            Text(
                "#${idx + 1}:${v.roundToInt()}",
                style = nfBody(10, if (selectedIdx == idx) FontWeight.Bold else FontWeight.Normal, if (selectedIdx == idx) lineColor else NfColors.TextMuted),
                modifier = Modifier.clip(RoundedCornerShape(4.dp)).clickable { selectedIdx = idx }.padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
private fun BarSeriesCard(
    title: String,
    items: List<NamedCount>,
    barColor: Color,
    suffix: String,
) {
    var selected by remember(items) { mutableStateOf<Int?>(null) }
    NightfallCard {
        Text(title, style = nfDisplay(15))
        selected?.let { idx ->
            items.getOrNull(idx)?.let { item ->
                Text("${item.label}: ${item.value.roundToInt()}$suffix ${if (item.secondary.isNotBlank()) "(${item.secondary})" else ""}", style = nfBody(12, FontWeight.Bold, barColor))
            }
        }
        Spacer(Modifier.height(8.dp))
        if (items.isEmpty()) {
            Text("No data recorded for this period yet.", style = nfBody(12, color = NfColors.TextSecondary))
        } else {
            val maxV = (items.maxOfOrNull { it.value } ?: 1.0).coerceAtLeast(1.0)
            Row(Modifier.fillMaxWidth().height(92.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
                items.forEachIndexed { i, item ->
                    val frac = (item.value / maxV).toFloat().coerceIn(0.06f, 1f)
                    Column(
                        modifier = Modifier.weight(1f).clickable { selected = i },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        Text("${item.value.roundToInt()}", style = nfBody(9, color = NfColors.TextSecondary))
                        Spacer(Modifier.height(2.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height((64f * frac).dp)
                                .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                .background(if (selected == i) NfColors.Amber else barColor),
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items.forEach { item ->
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(item.label.take(6), style = nfBody(9, color = NfColors.TextMuted))
                    }
                }
            }
        }
    }
}
