package com.nightfall.chess.ui.screens.watch

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.rating.ChallengeEngine
import com.nightfall.chess.core.rating.RankEngine
import com.nightfall.chess.core.rating.SeasonEngine
import com.nightfall.chess.core.training.EndgameDrills
import com.nightfall.chess.core.training.MasterGames
import com.nightfall.chess.data.local.db.AchievementEntity
import com.nightfall.chess.data.local.db.GameEntity
import com.nightfall.chess.data.local.db.ProfileEntity
import com.nightfall.chess.data.local.db.TournamentEntity
import com.nightfall.chess.data.repository.TournamentSerializer
import com.nightfall.chess.engine.BotCategory
import com.nightfall.chess.engine.BotCatalog
import com.nightfall.chess.engine.NightfallBot
import com.nightfall.chess.ui.theme.AvatarChip
import com.nightfall.chess.ui.theme.BotAvatarEmblem
import com.nightfall.chess.ui.theme.EmptyStateCard
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallPill
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground

@Composable
fun WatchScreen(
    games: List<GameEntity>,
    onReviewGame: (String) -> Unit,
    onOpenMasterGames: () -> Unit,
    onOpenPositionAnalysis: (String) -> Unit,
    onBack: (() -> Unit)? = null,
) {
    var tab by remember { mutableIntStateOf(0) } // 0 Featured & Saved, 1 Classic Masters, 2 Instructional Positions

    val featured = remember(games) {
        games.filter { it.isFavorite || it.hasReview || it.accuracyWhite >= 85.0 }
            .sortedByDescending { it.isFavorite }
            .ifEmpty { games.take(6) }
    }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Watch & Replays",
            subtitle = "Offline Saved Replays, Master Classics & Key Positions",
            onBack = onBack,
        )

        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NightfallPill("Featured & Saved", tab == 0, { tab = 0 })
            NightfallPill("Famous Classics", tab == 1, { tab = 1 })
            NightfallPill("Study Positions", tab == 2, { tab = 2 })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            when (tab) {
                0 -> {
                    if (featured.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No Saved Replays Yet",
                                subtitle = "Play a match or import a PGN to watch annotated move-by-move replays offline.",
                            )
                        }
                    } else {
                        items(featured, key = { it.id }) { g ->
                            NightfallCard(onClick = { onReviewGame(g.id) }) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("${g.whiteName} vs ${g.blackName}", style = nfDisplay(15))
                                        Text(
                                            "${g.openingName ?: g.timeCategory} · ${g.result}${if (g.hasReview) " · Accuracy %.1f%%".format(if (g.playerIsWhite) g.accuracyWhite else g.accuracyBlack) else ""}",
                                            style = nfBody(12, color = NfColors.TextSecondary),
                                        )
                                    }
                                    Text("Watch →", style = nfBody(12, FontWeight.Bold, NfColors.ElectricPurple))
                                }
                            }
                        }
                    }
                }

                1 -> {
                    items(MasterGames.games, key = { it.id }) { mg ->
                        NightfallCard(onClick = onOpenMasterGames) {
                            Text(mg.title, style = nfDisplay(16))
                            Text("${mg.players} · ${mg.year} (${mg.eco})", style = nfBody(12, FontWeight.Bold, NfColors.ElectricPurple))
                            Spacer(Modifier.height(4.dp))
                            Text(mg.summary, style = nfBody(12, color = NfColors.TextSecondary))
                            Spacer(Modifier.height(6.dp))
                            Text("Open Interactive Replay →", style = nfBody(12, FontWeight.Bold, NfColors.Cyan))
                        }
                    }
                }

                2 -> {
                    items(EndgameDrills.drills, key = { it.id }) { drill ->
                        NightfallCard {
                            Text(drill.title, style = nfDisplay(15))
                            Text(drill.category, style = nfBody(11, FontWeight.Bold, NfColors.Amber))
                            Spacer(Modifier.height(4.dp))
                            Text(drill.objective, style = nfBody(12, color = NfColors.TextSecondary))
                            Spacer(Modifier.height(8.dp))
                            NightfallSecondaryButton(
                                text = "Analyze Instructional Position",
                                onClick = { onOpenPositionAnalysis(drill.fen) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}

@Composable
fun CommunityScreen(
    activeProfile: ProfileEntity?,
    allProfiles: List<ProfileEntity>,
    games: List<GameEntity>,
    tournaments: List<TournamentEntity>,
    achievements: List<AchievementEntity>,
    onSwitchProfile: (String) -> Unit,
    onChallengeBot: (NightfallBot) -> Unit,
    onOpenTournaments: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenPgnShare: () -> Unit,
    onBack: (() -> Unit)? = null,
) {
    var tab by remember { mutableIntStateOf(0) } // 0 Bots Directory, 1 Local Profiles, 2 Standings & Challenges
    var categoryFilter by remember { mutableStateOf(BotCategory.ANIME_STARLIGHT) }
    val season = remember { SeasonEngine.current() }
    val dailyChallenge = remember { ChallengeEngine.daily() }
    val weeklyChallenge = remember { ChallengeEngine.weekly() }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Local Community",
            subtitle = "Offline Profiles, AI Roster, Standings & PGN Sharing",
            onBack = onBack,
        )

        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NightfallPill("Bot Directory", tab == 0, { tab = 0 })
            NightfallPill("Device Profiles", tab == 1, { tab = 1 })
            NightfallPill("Leagues & Share", tab == 2, { tab = 2 })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            when (tab) {
                0 -> {
                    item {
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (cat in BotCategory.entries) {
                                val count = BotCatalog.botsByCategory(cat).size
                                if (count > 0) {
                                    NightfallPill("${cat.label} ($count)", categoryFilter == cat, { categoryFilter = cat })
                                }
                            }
                        }
                    }
                    val list = BotCatalog.botsByCategory(categoryFilter)
                    items(list, key = { it.id }) { bot ->
                        val vs = games.filter { it.whiteName == bot.name || it.blackName == bot.name }
                        val wins = vs.count { (it.result == "1-0" && it.playerIsWhite) || (it.result == "0-1" && !it.playerIsWhite) }
                        NightfallCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BotAvatarEmblem(bot, size = 48.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("${bot.name} · ${bot.rating}", style = nfDisplay(15))
                                    Text("${bot.animeSeries ?: bot.category.label} · ${bot.title}", style = nfBody(11, FontWeight.Bold, Color(bot.accentHex)))
                                    Text(bot.introduction, style = nfBody(12, color = NfColors.TextSecondary))
                                    Text("Record vs You: $wins/${vs.size} wins", style = nfBody(11, color = NfColors.Lavender))
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            NightfallPrimaryButton("Challenge ${bot.name}", { onChallengeBot(bot) }, height = 40.dp)
                        }
                    }
                }

                1 -> {
                    items(allProfiles, key = { it.id }) { prof ->
                        val isCur = prof.id == activeProfile?.id
                        val rank = RankEngine.rankFor(prof.rapidRating)
                        NightfallCard(highlighted = isCur, onClick = { if (!isCur) onSwitchProfile(prof.id) }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AvatarChip(prof.avatarKey, prof.username, size = 48.dp, frameId = prof.profileFrameId, customUri = prof.customAvatarUri)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(prof.displayName, style = nfDisplay(15))
                                    Text("@${prof.username} · ${rank.name} (${prof.rapidRating}) · ${prof.xp} XP", style = nfBody(12, color = NfColors.TextSecondary))
                                }
                                Text(if (isCur) "Active" else "Switch", style = nfBody(12, FontWeight.Bold, if (isCur) NfColors.Emerald else NfColors.ElectricPurple))
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        NightfallCard(highlighted = true) {
                            Text("${season.name} · Local Challenges", style = nfDisplay(16))
                            Spacer(Modifier.height(4.dp))
                            Text("Daily: ${dailyChallenge.title} (+${dailyChallenge.xpReward} XP)", style = nfBody(13))
                            Text("Weekly: ${weeklyChallenge.title} (+${weeklyChallenge.xpReward} XP)", style = nfBody(13, color = NfColors.TextSecondary))
                            Spacer(Modifier.height(8.dp))
                            Text("Unlocked Achievements: ${achievements.size}", style = nfBody(12, FontWeight.Bold, NfColors.Amber))
                        }
                    }
                    item {
                        NightfallCard {
                            Text("Recent Local Tournament Standings", style = nfDisplay(15))
                            Spacer(Modifier.height(6.dp))
                            val latest = tournaments.firstOrNull()?.let { runCatching { TournamentSerializer.decode(it.stateJson) }.getOrNull() }
                            if (latest == null) {
                                Text("No local tournaments created yet.", style = nfBody(12, color = NfColors.TextSecondary))
                            } else {
                                Text("${latest.title} (${latest.round}/${latest.totalRounds})", style = nfBody(13, FontWeight.Bold, NfColors.ElectricPurple))
                                for (c in latest.competitors.take(4)) {
                                    Text("• ${c.name}: ${c.points} pts", style = nfBody(12))
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                NightfallSecondaryButton("Tournaments", onOpenTournaments, Modifier.weight(1f))
                                NightfallSecondaryButton("Share PGN", onOpenPgnShare, Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(6.dp))
                            NightfallSecondaryButton("All Achievements", onOpenAchievements, Modifier.fillMaxWidth())
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}
