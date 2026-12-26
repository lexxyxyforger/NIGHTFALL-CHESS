package com.nightfall.chess.ui.screens.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.customization.CustomizationCatalog
import com.nightfall.chess.core.customization.EmojiCatalog
import com.nightfall.chess.core.customization.ProfileBannerCatalog
import com.nightfall.chess.core.rating.AchievementEngine
import com.nightfall.chess.core.rating.ChallengeEngine
import com.nightfall.chess.core.rating.ChallengeProgress
import com.nightfall.chess.core.rating.GameActivity
import com.nightfall.chess.core.rating.LeagueEngine
import com.nightfall.chess.core.rating.TimeControlPreset
import com.nightfall.chess.core.rating.buildChallengeStats
import com.nightfall.chess.core.training.LessonCatalog
import com.nightfall.chess.data.local.db.ActiveMatchEntity
import com.nightfall.chess.data.local.db.EndgameCompletionEntity
import com.nightfall.chess.data.local.db.GameEntity
import com.nightfall.chess.data.local.db.LessonCompletionEntity
import com.nightfall.chess.data.local.db.ProfileEntity
import com.nightfall.chess.data.local.db.PuzzleAttemptEntity
import com.nightfall.chess.data.local.db.RatingHistoryEntity
import com.nightfall.chess.engine.AnimeBotPack
import com.nightfall.chess.engine.NightfallBot
import com.nightfall.chess.ui.theme.AvatarChip
import com.nightfall.chess.ui.theme.BannerArtworkCanvas
import com.nightfall.chess.ui.theme.BotAvatarEmblem
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallPill
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground
import java.time.LocalDate

@Composable
fun HomeDashboardScreen(
    profile: ProfileEntity?,
    recentGames: List<GameEntity>,
    ratingHistory: List<RatingHistoryEntity>,
    puzzleAttempts: List<PuzzleAttemptEntity>,
    lessonCompletions: List<LessonCompletionEntity>,
    endgameCompletions: List<EndgameCompletionEntity>,
    unlockedAchievementsCount: Int,
    lessonsCompletedCount: Int,
    onOpenDrawer: () -> Unit,
    onQuickPlayPreset: (TimeControlPreset) -> Unit,
    onChallengeBot: (NightfallBot) -> Unit,
    onPlayScreen: () -> Unit,
    onOpenPuzzles: () -> Unit,
    onOpenDailyPuzzle: () -> Unit,
    onOpenLearn: () -> Unit,
    onOpenTrain: () -> Unit,
    onOpenWatch: () -> Unit,
    onOpenCommunity: () -> Unit,
    onOpenAnalysis: () -> Unit,
    onOpenTournaments: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenCustomization: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenGameReview: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenExperienceCenter: () -> Unit = {},
    activeMatch: ActiveMatchEntity? = null,
    playerCoins: Int = 0,
    onResumeInterruptedMatch: (ActiveMatchEntity) -> Unit = {},
    onDiscardInterruptedMatch: () -> Unit = {},
) {
    val p = profile ?: ProfileEntity(username = "NightfallPlayer")
    val level = AchievementEngine.levelForXp(p.xp)
    val xpProgress = AchievementEngine.levelProgress(p.xp)
    val leagueProgress = LeagueEngine.progressFor(p.rapidRating)
    val rapidLeague = leagueProgress.league
    val rankColor = Color(rapidLeague.colorHex)
    val totalLessonSteps = LessonCatalog.courses.sumOf { it.steps.size }.coerceAtLeast(1)

    val bgDef = remember(p.profileBackgroundId) { CustomizationCatalog.backgroundById(p.profileBackgroundId) }
    val frameDef = remember(p.profileFrameId) { CustomizationCatalog.frameById(p.profileFrameId) }
    val badgeDef = remember(p.profileBadgeId) { CustomizationCatalog.badgeById(p.profileBadgeId) }
    val flairEmojis = remember(p.profileEmojisCsv) { EmojiCatalog.parseCsvIds(p.profileEmojisCsv) }

    val featuredAnimeBot = remember {
        val idx = (LocalDate.now().toEpochDay() % AnimeBotPack.all.size).toInt().coerceAtLeast(0)
        AnimeBotPack.all[idx]
    }

    val wins = recentGames.count { (it.result == "1-0" && it.playerIsWhite) || (it.result == "0-1" && !it.playerIsWhite) }
    val draws = recentGames.count { it.result == "1/2-1/2" }
    val losses = (recentGames.size - wins - draws).coerceAtLeast(0)

    val challengeStats =
        buildChallengeStats(
            games =
                recentGames.filter { it.mode != "IMPORTED" }.map { g ->
                    GameActivity(
                        playedAt = g.playedAt,
                        won = (g.result == "1-0" && g.playerIsWhite) || (g.result == "0-1" && !g.playerIsWhite),
                    )
                },
            puzzleSolvedAt = puzzleAttempts.filter { it.solvedClean }.map { it.attemptedAt },
            lessonOrDrillAt = lessonCompletions.map { it.completedAt } + endgameCompletions.map { it.completedAt },
            bestRushScore = p.bestRushScore,
        )
    val dailyProgress = ChallengeEngine.progress(ChallengeEngine.daily(), challengeStats)
    val weeklyProgress = ChallengeEngine.progress(ChallengeEngine.weekly(), challengeStats)

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "NIGHTFALL CHESS",
            subtitle = "${rapidLeague.emblem} ${rapidLeague.name} · Lv.$level · 100% Free & Offline",
            actions = {
                IconButton(onClick = onOpenDrawer) {
                    Icon(Icons.Rounded.Menu, contentDescription = "Menu", tint = NfColors.TextPrimary)
                }
                IconButton(onClick = onOpenCustomization) {
                    Icon(Icons.Rounded.Palette, contentDescription = "Customize", tint = NfColors.ElectricPurple)
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = NfColors.TextSecondary)
                }
            },
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Spacer(Modifier.height(2.dp)) }

            // Customized Profile Showcase Banner
            item {
                val bannerDef = remember(p.profileBackgroundId) { ProfileBannerCatalog.byId(p.profileBackgroundId) }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(2.dp, Brush.linearGradient(listOf(Color(frameDef.primaryHex), Color(frameDef.secondaryHex))), RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenProfile),
                ) {
                    BannerArtworkCanvas(banner = bannerDef, modifier = Modifier.matchParentSize())
                    Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.28f)))
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AvatarChip(
                                avatarKey = p.avatarKey,
                                username = p.username,
                                size = 56.dp,
                                frameId = p.profileFrameId,
                                customUri = p.customAvatarUri,
                                badgeEmoji = badgeDef.emoji,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("${p.displayName} ${flairEmojis.take(3).joinToString("")}", style = nfDisplay(17, Color.White), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${rapidLeague.emblem} ${rapidLeague.name} · Rapid ${p.rapidRating} (Local Rating)", style = nfBody(12, FontWeight.Bold, rankColor))
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = NfColors.Amber, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("${p.dailyActivityStreak}d", style = nfDisplay(14, NfColors.Amber))
                                }
                                Text("${p.xp} XP · $playerCoins 🪙", style = nfBody(11, FontWeight.Bold, Color.White.copy(alpha = 0.85f)))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { xpProgress },
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                            color = Color(frameDef.secondaryHex),
                            trackColor = Color.Black.copy(alpha = 0.35f),
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            RatingStatCell("Bullet", p.bulletRating, Color.White)
                            RatingStatCell("Blitz", p.blitzRating, Color.White)
                            RatingStatCell("Rapid", p.rapidRating, Color.White)
                            RatingStatCell("Classical", p.classicalRating, Color.White)
                            RatingStatCell("Puzzle", p.puzzleRating, NfColors.Amber)
                        }
                    }
                }
            }

            // Interrupted Match Restoration Banner (Room ActiveMatchEntity)
            if (activeMatch != null) {
                item {
                    val plyCount = activeMatch.movesUciCsv.split(',').count { it.isNotBlank() }
                    NightfallCard(highlighted = true) {
                        Text("Interrupted Match Saved", style = nfDisplay(15, NfColors.Amber))
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${if (activeMatch.isTwoPlayer) "Pass & Play" else "vs ${activeMatch.botId}"} · $plyCount half-moves · White ${com.nightfall.chess.core.chess.Clock.show(activeMatch.whiteClockSec)} / Black ${com.nightfall.chess.core.chess.Clock.show(activeMatch.blackClockSec)}",
                            style = nfBody(12, color = NfColors.TextSecondary),
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NightfallPrimaryButton(
                                text = "Resume Match",
                                onClick = { onResumeInterruptedMatch(activeMatch) },
                                modifier = Modifier.weight(1.4f),
                                height = 42.dp,
                            )
                            NightfallSecondaryButton(
                                text = "Discard",
                                onClick = onDiscardInterruptedMatch,
                                modifier = Modifier.weight(0.8f),
                                height = 42.dp,
                            )
                        }
                    }
                }
            }

            // Chess.com-style Hero Quick-Play Card
            item {
                NightfallCard(highlighted = true) {
                    Text("Quick Play", style = nfDisplay(16))
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NightfallPill("Bullet 1+0", false, { onQuickPlayPreset(TimeControlPreset.presets[0]) }, Modifier.weight(1f))
                        NightfallPill("Blitz 3+2", false, { onQuickPlayPreset(TimeControlPreset.presets[4]) }, Modifier.weight(1f))
                        NightfallPill("Rapid 10+0", true, { onQuickPlayPreset(TimeControlPreset.presets[7]) }, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    NightfallPrimaryButton(
                        text = "Open Full Play Hub (Bots, Variants & Clocks)",
                        onClick = onPlayScreen,
                        height = 46.dp,
                    )
                }
            }

            // Continue Last Match + Personal Records + Mistake Recommendation
            val lastMatch = recentGames.firstOrNull { it.mode != "IMPORTED" }
            if (lastMatch != null) {
                item {
                    val oppName = if (lastMatch.playerIsWhite) lastMatch.blackName else lastMatch.whiteName
                    NightfallCard(onClick = { onOpenGameReview(lastMatch.id) }) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Continue & Review Last Match", style = nfDisplay(15))
                                Text(
                                    "vs $oppName · ${lastMatch.result} · ${lastMatch.openingName ?: lastMatch.termination}",
                                    style = nfBody(12, color = NfColors.TextSecondary),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text("Review →", style = nfDisplay(13, NfColors.ElectricPurple))
                        }
                    }
                }
            }

            item {
                val weekCutoff = remember { System.currentTimeMillis() - 7L * 86_400_000L }
                val weekGames = remember(recentGames) { recentGames.filter { it.playedAt >= weekCutoff } }
                val weekWins = weekGames.count { (it.result == "1-0" && it.playerIsWhite) || (it.result == "0-1" && !it.playerIsWhite) }
                val peakAll = maxOf(p.bestBullet, p.bestBlitz, p.bestRapid, p.bestClassical)
                NightfallCard(onClick = onOpenStats) {
                    Text("Personal Records & 7-Day Summary", style = nfDisplay(15))
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Peak Rating $peakAll · Best Streak ${p.longestWinStreak} · Best Rush ${p.bestRushScore}",
                        style = nfBody(12, FontWeight.Bold, NfColors.Lavender),
                    )
                    Text(
                        "Last 7 Days: ${weekGames.size} games played ($weekWins wins)",
                        style = nfBody(12, color = NfColors.TextSecondary),
                    )
                }
            }

            item {
                val missedThemeCounts = remember(puzzleAttempts) {
                    puzzleAttempts.filter { !it.solvedClean }
                        .flatMap { it.themes.split(',') }
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                        .groupingBy { it }
                        .eachCount()
                        .entries
                        .sortedByDescending { it.value }
                        .firstOrNull()
                }
                val reviewedGames = remember(recentGames) { recentGames.filter { it.hasReview } }
                val avgBlunders = if (reviewedGames.isEmpty()) 0 else reviewedGames.sumOf { it.blunderCount } / reviewedGames.size
                val recTitle: String
                val recBody: String
                val recAction: () -> Unit
                when {
                    missedThemeCounts != null -> {
                        recTitle = "Recommended Drill: ${missedThemeCounts.key}"
                        recBody = "You missed ${missedThemeCounts.value} puzzles tagged '${missedThemeCounts.key}'. Sharpen this pattern now."
                        recAction = onOpenPuzzles
                    }
                    avgBlunders >= 2 -> {
                        recTitle = "Recommended Focus: Blunder Check"
                        recBody = "Averaging $avgBlunders blunders per reviewed match. Practice Calculation & Traps."
                        recAction = onOpenTrain
                    }
                    else -> {
                        recTitle = "Nightfall Experience Center (100% Free)"
                        recBody = "Explore Plus, Pro & Elite offline visual and engine presets anytime."
                        recAction = onOpenExperienceCenter
                    }
                }
                NightfallCard(onClick = recAction) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(recTitle, style = nfDisplay(14, NfColors.Cyan))
                            Text(recBody, style = nfBody(12, color = NfColors.TextSecondary))
                        }
                        Text("Train →", style = nfDisplay(13, NfColors.Cyan))
                    }
                }
            }

            // Featured Anime Collection Bot Card
            item {
                NightfallCard(onClick = { onChallengeBot(featuredAnimeBot) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BotAvatarEmblem(featuredAnimeBot, size = 50.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Featured Anime Bot · ${featuredAnimeBot.animeSeries}", style = nfBody(11, FontWeight.Bold, Color(featuredAnimeBot.accentHex)))
                            Text("${featuredAnimeBot.name} (${featuredAnimeBot.rating})", style = nfDisplay(15))
                            Text(featuredAnimeBot.introduction, style = nfBody(12, color = NfColors.TextSecondary), maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        Text("Play →", style = nfDisplay(13, NfColors.ElectricPurple))
                    }
                }
            }

            // Primary Feature Tiles (Daily Puzzle, Train, Learn, Watch, Community, Analyze)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ActionTile("Daily Puzzle", "Unlimited Tactics", Icons.Rounded.Bolt, NfColors.Cyan, Modifier.weight(1f), onOpenDailyPuzzle)
                        ActionTile("Train Studio", "Openings · Calc · Viz", Icons.Rounded.Psychology, NfColors.ElectricPurple, Modifier.weight(1f), onOpenTrain)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ActionTile("Learn", "$lessonsCompletedCount/$totalLessonSteps Courses", Icons.Rounded.School, NfColors.Emerald, Modifier.weight(1f), onOpenLearn)
                        ActionTile("Watch & Replays", "Masters & Saved", Icons.Rounded.PlayCircle, NfColors.Amber, Modifier.weight(1f), onOpenWatch)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ActionTile("Tournaments", "Knockout & Arena", Icons.Rounded.EmojiEvents, NfColors.Amber, Modifier.weight(1f), onOpenTournaments)
                        ActionTile("Community", "Bots & Profiles", Icons.Rounded.Groups, NfColors.Lavender, Modifier.weight(1f), onOpenCommunity)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ActionTile("Puzzles Hub", "Rush & 15 Themes", Icons.Rounded.Extension, NfColors.Cyan, Modifier.weight(1f), onOpenPuzzles)
                        ActionTile("Analysis Board", "Stockfish Multi-PV", Icons.Rounded.AutoGraph, NfColors.Emerald, Modifier.weight(1f), onOpenAnalysis)
                    }
                }
            }

            // Performance & Rating Mini Sparkline
            item {
                NightfallCard(onClick = onOpenStats) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Performance Overview", style = nfDisplay(15))
                            Text("${recentGames.size} games · ${wins}W / ${draws}D / ${losses}L · Streak ${p.currentWinStreak}", style = nfBody(12, color = NfColors.TextSecondary))
                        }
                        Text("12 Charts →", style = nfBody(12, FontWeight.Bold, NfColors.ElectricPurple))
                    }
                    val rapidSeries = ratingHistory.filter { it.category == "RAPID" }.takeLast(14).map { it.rating }
                    if (rapidSeries.size >= 2) {
                        Spacer(Modifier.height(8.dp))
                        MiniSparkline(rapidSeries)
                    }
                }
            }

            // Daily & Weekly Offline Challenges + Achievements link
            item {
                NightfallCard(onClick = onOpenAchievements) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Challenges & Achievements", style = nfDisplay(15))
                        Text("$unlockedAchievementsCount/${AchievementEngine.catalog.size} →", style = nfBody(12, FontWeight.Bold, NfColors.Amber))
                    }
                    Spacer(Modifier.height(8.dp))
                    ChallengeProgressRow("Daily", dailyProgress)
                    Spacer(Modifier.height(8.dp))
                    ChallengeProgressRow("Weekly", weeklyProgress)
                }
            }

            // Recent Games / One-Tap Review
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Recent Games", style = nfDisplay(16))
                    Text(
                        "All History",
                        style = nfBody(13, FontWeight.Bold, NfColors.ElectricPurple),
                        modifier = Modifier.clickable(onClick = onOpenHistory).padding(4.dp),
                    )
                }
            }

            if (recentGames.isEmpty()) {
                item {
                    NightfallCard {
                        Text("Ready for your first local match", style = nfDisplay(15))
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Challenge an Anime or Nightfall bot, play pass-and-play, or import PGNs to unlock charts and reviews.",
                            style = nfBody(13, color = NfColors.TextSecondary),
                        )
                    }
                }
            } else {
                items(recentGames.take(4), key = { it.id }) { g ->
                    val won = (g.result == "1-0" && g.playerIsWhite) || (g.result == "0-1" && !g.playerIsWhite)
                    val draw = g.result == "1/2-1/2"
                    val badge = if (won) NfColors.Emerald else if (draw) NfColors.Amber else NfColors.Crimson
                    NightfallCard(onClick = { onOpenGameReview(g.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(badge.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(if (won) "W" else if (draw) "D" else "L", style = nfDisplay(14, badge))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                val opp = if (g.playerIsWhite) g.blackName else g.whiteName
                                Text("vs $opp", style = nfDisplay(14), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${g.timeCategory} · ${g.openingName ?: g.termination}",
                                    style = nfBody(11, color = NfColors.TextSecondary),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                if (g.hasReview) "${(if (g.playerIsWhite) g.accuracyWhite else g.accuracyBlack).toInt()}%" else "Review",
                                style = nfDisplay(13, NfColors.ElectricPurple),
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun MiniSparkline(points: List<Int>) {
    val min = points.min()
    val max = points.max()
    val span = (max - min).coerceAtLeast(1)
    val c = NfColors.ElectricPurple
    Canvas(Modifier.fillMaxWidth().height(42.dp)) {
        val path = Path()
        points.forEachIndexed { idx, v ->
            val x = idx.toFloat() / (points.size - 1) * size.width
            val y = size.height - ((v - min).toFloat() / span * (size.height - 8f)) - 4f
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, c, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
    }
}

@Composable
private fun ChallengeProgressRow(label: String, progress: ChallengeProgress) {
    val fraction = (progress.progress.toFloat() / progress.challenge.target.coerceAtLeast(1)).coerceIn(0f, 1f)
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("$label · ${progress.challenge.description}", style = nfBody(12, FontWeight.Bold))
            Text(
                if (progress.complete) "Completed (+${progress.challenge.xpReward} XP)" else "${progress.progress}/${progress.challenge.target}",
                style = nfBody(11, FontWeight.Bold, if (progress.complete) NfColors.Emerald else NfColors.Lavender),
            )
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = if (progress.complete) NfColors.Emerald else NfColors.ElectricPurple,
            trackColor = NfColors.SurfaceHigh,
        )
    }
}

@Composable
private fun RatingStatCell(label: String, rating: Int, textColor: Color = NfColors.TextPrimary) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(rating.toString(), style = nfDisplay(15, textColor))
        Text(label, style = nfBody(11, color = textColor.copy(alpha = 0.72f)))
    }
}

@Composable
private fun ActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    NightfallCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, style = nfDisplay(14), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = nfBody(11, color = NfColors.TextSecondary), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
