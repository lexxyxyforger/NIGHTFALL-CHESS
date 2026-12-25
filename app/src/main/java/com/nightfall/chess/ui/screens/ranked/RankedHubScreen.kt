package com.nightfall.chess.ui.screens.ranked

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nightfall.chess.core.rating.AchievementEngine
import com.nightfall.chess.core.rating.DailyActivitySnapshot
import com.nightfall.chess.core.rating.DailyRewardEngine
import com.nightfall.chess.core.rating.DailyTaskStatus
import com.nightfall.chess.core.rating.LeagueDef
import com.nightfall.chess.core.rating.LeagueEngine
import com.nightfall.chess.core.rating.MysteryRewardOutcome
import com.nightfall.chess.core.rating.TimeCategory
import com.nightfall.chess.core.rating.TimeControlPreset
import com.nightfall.chess.engine.MatchmakingEngine
import com.nightfall.chess.engine.RotatedOpponent
import com.nightfall.chess.ui.MatchLaunchConfig
import com.nightfall.chess.ui.NightfallViewModel
import com.nightfall.chess.ui.theme.AvatarPortraitCanvas
import com.nightfall.chess.ui.theme.BannerArtworkCanvas
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTag
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.nightfallBackground
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankedHubScreen(
    vm: NightfallViewModel,
    onOpenDrawer: () -> Unit,
    onStartMatchmaking: () -> Unit,
    onChallengeRotatedOpponent: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenEvents: () -> Unit,
) {
    val profile by vm.profile.collectAsState()
    val settings by vm.settings.collectAsState()
    val games by vm.games.collectAsState()
    val puzzles by vm.puzzleAttempts.collectAsState()
    val claimKeys by vm.claimKeys.collectAsState()

    var selectedCategory by remember { mutableStateOf(TimeCategory.RAPID) }
    val categoryPresets = remember(selectedCategory) {
        TimeControlPreset.presets.filter { it.category == selectedCategory }
    }
    var selectedPreset by remember(selectedCategory) {
        mutableStateOf(categoryPresets.firstOrNull() ?: TimeControlPreset.presets[7])
    }
    var showAllLeagues by remember { mutableStateOf(false) }
    var mysteryDialogOutcome by remember { mutableStateOf<MysteryRewardOutcome?>(null) }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val playerElo = LeagueEngine.ratingForCategory(profile, selectedCategory)
    val progress = LeagueEngine.progressFor(playerElo)
    val playerLevel = AchievementEngine.levelForXp(profile?.xp ?: 0)
    val levelProg = AchievementEngine.levelProgress(profile?.xp ?: 0)

    val zone = ZoneId.systemDefault()
    val deviceDay = LocalDate.now(zone).toEpochDay()
    val trustedDay = DailyRewardEngine.trustedEpochDay(deviceDay, settings.highestSeenEpochDay)
    val rotationPool = remember(playerElo, trustedDay) { MatchmakingEngine.dailyPool(playerElo, trustedDay) }
    val (rotH, rotM, rotS) = MatchmakingEngine.rotationCountdown(nowMs, zone)

    val dailySnapshot = remember(games, puzzles, trustedDay, zone) {
        val todayGames = games.filter { Instant.ofEpochMilli(it.playedAt).atZone(zone).toLocalDate().toEpochDay() == trustedDay }
        val todayPuzzles = puzzles.count { it.solvedClean && Instant.ofEpochMilli(it.attemptedAt).atZone(zone).toLocalDate().toEpochDay() == trustedDay }
        DailyActivitySnapshot(
            gamesToday = todayGames.size,
            winsToday = todayGames.count { (it.playerIsWhite && it.result == "1-0") || (!it.playerIsWhite && it.result == "0-1") },
            puzzlesToday = todayPuzzles,
            beatStrongerToday = todayGames.any { g ->
                val won = (g.playerIsWhite && g.result == "1-0") || (!g.playerIsWhite && g.result == "0-1")
                val oppElo = if (g.playerIsWhite) g.blackElo else g.whiteElo
                val meElo = if (g.playerIsWhite) g.whiteElo else g.blackElo
                won && oppElo != null && meElo != null && oppElo > meElo
            },
        )
    }
    val dailyTasks = remember(dailySnapshot, trustedDay, claimKeys) {
        DailyRewardEngine.evaluateTasks(dailySnapshot, trustedDay, claimKeys)
    }
    val chestClaimedToday = DailyRewardEngine.chestClaimKey(trustedDay) in claimKeys

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            NightfallTopBar(
                title = "Ranked Arena",
                subtitle = "20-Tier League · 24h AI Rotation",
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Rounded.Menu, "Menu", tint = NfColors.TextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = onOpenEvents) {
                        Icon(Icons.Rounded.Celebration, "Seasonal Events", tint = NfColors.Amber)
                    }
                    IconButton(onClick = onOpenLeaderboard) {
                        Icon(Icons.Rounded.Leaderboard, "Leaderboard", tint = NfColors.ElectricPurple)
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nightfallBackground()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Category & Preset Selector + Find Ranked Match CTA
            item {
                NightfallCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Ranked Queue (Offline AI)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            NightfallTag("🪙 ${settings.playerCoins} Coins", NfColors.Amber)
                        }

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(TimeCategory.BULLET, TimeCategory.BLITZ, TimeCategory.RAPID, TimeCategory.CLASSICAL).forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat.label) },
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            categoryPresets.forEach { preset ->
                                FilterChip(
                                    selected = selectedPreset.id == preset.id,
                                    onClick = { selectedPreset = preset },
                                    label = { Text(preset.label) },
                                )
                            }
                        }

                        NightfallPrimaryButton(
                            text = "⚡ Find Ranked Match (${selectedPreset.label})",
                            onClick = {
                                vm.pendingMatchmakingPreset = selectedPreset
                                onStartMatchmaking()
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NightfallSecondaryButton(
                                text = "Leaderboard",
                                onClick = onOpenLeaderboard,
                                modifier = Modifier.weight(1f),
                            )
                            NightfallSecondaryButton(
                                text = "Live Events",
                                onClick = onOpenEvents,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // 2. Current 20-Tier League Card + Player Level vs Chess ELO
            item {
                NightfallCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(Color(progress.league.colorHex).copy(alpha = 0.2f))
                                        .border(2.dp, Color(progress.league.colorHex), CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(progress.league.emblem, fontSize = 24.sp)
                                }
                                Column {
                                    Text(
                                        text = progress.league.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Black,
                                        color = Color(progress.league.colorHex),
                                    )
                                    Text(
                                        text = "Tier ${progress.league.tier}/20 · ${selectedCategory.label} $playerElo Elo",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NfColors.TextSecondary,
                                    )
                                }
                            }
                            NightfallTag("Lv $playerLevel", NfColors.ElectricPurple)
                        }

                        Text(progress.league.description, style = MaterialTheme.typography.bodySmall, color = NfColors.TextSecondary)

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = progress.next?.let { "Next: ${it.emblem} ${it.name} (${it.minElo} Elo)" } ?: "Maximum Competitive Tier Reached!",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NfColors.TextPrimary,
                                )
                                Text(
                                    text = progress.next?.let { "${(it.minElo - playerElo).coerceAtLeast(0)} Elo left" } ?: "MAX",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NfColors.Lavender,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress.progress },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = Color(progress.league.colorHex),
                                trackColor = NfColors.SurfaceHigh,
                            )
                            progress.next?.let { next ->
                                Text(
                                    text = "Promotion Bonus: +${next.rewardXp} EXP & +${next.rewardCoins} Coins (Earned through ranked matches)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NfColors.TextMuted,
                                )
                            }
                        }

                        // Separate Player Level XP meter (distinct from Chess Elo)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Player Level Progression (EXP)", style = MaterialTheme.typography.labelSmall, color = NfColors.TextSecondary)
                                Text("${profile?.xp ?: 0} total XP", style = MaterialTheme.typography.labelSmall, color = NfColors.Lavender)
                            }
                            LinearProgressIndicator(
                                progress = { levelProg },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = NfColors.ElectricPurple,
                                trackColor = NfColors.SurfaceHigh,
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showAllLeagues = !showAllLeagues }
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                if (showAllLeagues) "Hide All 20 Leagues" else "Inspect Full 20-Tier League Ladder",
                                style = MaterialTheme.typography.labelLarge,
                                color = NfColors.Lavender,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Icon(
                                if (showAllLeagues) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                null,
                                tint = NfColors.Lavender,
                            )
                        }

                        if (showAllLeagues) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                LeagueEngine.leagues.reversed().forEach { tierDef ->
                                    LeagueLadderRow(
                                        league = tierDef,
                                        isCurrent = tierDef.id == progress.league.id,
                                        isUnlocked = playerElo >= tierDef.minElo,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Daily Mystery Chest + Daily Reward Activities
            item {
                NightfallCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("Daily Rewards & Random Chest", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Resets at midnight · Anti-clock-tamper active", style = MaterialTheme.typography.labelSmall, color = NfColors.TextMuted)
                            }
                            Icon(Icons.Rounded.CardGiftcard, null, tint = NfColors.Amber)
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = NfColors.SurfaceHigh,
                            border = BorderStroke(1.dp, NfColors.Amber.copy(alpha = 0.5f)),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text("🎁", fontSize = 28.sp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Daily Mystery Reward", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "Random drop: 50–200 EXP, 50–100 Coins, or rare Banner/Portrait",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NfColors.TextSecondary,
                                    )
                                }
                                NightfallPrimaryButton(
                                    text = if (chestClaimedToday) "Claimed" else "Open",
                                    enabled = !chestClaimedToday,
                                    onClick = {
                                        vm.claimDailyMysteryChest { outcome ->
                                            if (outcome != null) mysteryDialogOutcome = outcome
                                        }
                                    },
                                    modifier = Modifier.width(96.dp),
                                )
                            }
                        }

                        dailyTasks.forEach { taskStatus ->
                            DailyTaskRow(
                                status = taskStatus,
                                onClaim = { vm.claimDailyTask(taskStatus) },
                            )
                        }
                    }
                }
            }

            // 4. 24-Hour Rotated Opponent Pool Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Today's 24h Rotated Opponents", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Offline calibrated AI pool matched near $playerElo Elo",
                            style = MaterialTheme.typography.bodySmall,
                            color = NfColors.TextSecondary,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NfColors.SurfaceHigh,
                        border = BorderStroke(1.dp, NfColors.Border),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(Icons.Rounded.Refresh, null, tint = NfColors.Cyan, modifier = Modifier.size(14.dp))
                            Text(
                                text = "%02d:%02d:%02d".format(rotH, rotM, rotS),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = NfColors.Cyan,
                            )
                        }
                    }
                }
            }

            items(rotationPool, key = { it.slotId }) { opp ->
                RotatedOpponentCard(
                    opponent = opp,
                    presetLabel = selectedPreset.label,
                    onChallenge = {
                        vm.pendingMatchConfig =
                            MatchLaunchConfig(
                                isTwoPlayer = false,
                                bot = opp.bot,
                                playerIsWhite = true,
                                timePreset = selectedPreset,
                                rated = true,
                                opponentAvatarId = opp.avatar.id,
                                opponentBannerId = opp.banner.id,
                            )
                        onChallengeRotatedOpponent()
                    },
                )
            }
        }
    }

    mysteryDialogOutcome?.let { outcome ->
        AlertDialog(
            onDismissRequest = { mysteryDialogOutcome = null },
            containerColor = NfColors.Surface,
            title = {
                Text("${outcome.emoji} Daily Mystery Reward!", fontWeight = FontWeight.ExtraBold, color = NfColors.Amber)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(outcome.label, style = MaterialTheme.typography.titleMedium, color = NfColors.TextPrimary)
                    if (outcome.xpGain > 0) {
                        Text("+${outcome.xpGain} EXP added to your Player Level.", style = MaterialTheme.typography.bodySmall, color = NfColors.Lavender)
                    }
                    if (outcome.coinGain > 0) {
                        Text("+${outcome.coinGain} Nightfall Coins added.", style = MaterialTheme.typography.bodySmall, color = NfColors.Amber)
                    }
                }
            },
            confirmButton = {
                NightfallPrimaryButton(
                    text = "Awesome",
                    onClick = { mysteryDialogOutcome = null },
                )
            },
        )
    }
}

@Composable
private fun LeagueLadderRow(
    league: LeagueDef,
    isCurrent: Boolean,
    isUnlocked: Boolean,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isUnlocked) 1f else 0.58f),
        shape = RoundedCornerShape(12.dp),
        color = if (isCurrent) Color(league.colorHex).copy(alpha = 0.16f) else NfColors.SurfaceHigh,
        border = BorderStroke(if (isCurrent) 1.5.dp else 1.dp, if (isCurrent) Color(league.colorHex) else NfColors.Border),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(league.emblem, fontSize = 18.sp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${league.tier}. ${league.name}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = if (isCurrent) Color(league.colorHex) else NfColors.TextPrimary,
                )
                Text("${league.minElo}+ Elo", style = MaterialTheme.typography.labelSmall, color = NfColors.TextMuted)
            }
            if (isCurrent) {
                NightfallTag("CURRENT", Color(league.colorHex))
            } else if (league.rewardCoins > 0) {
                Text("+${league.rewardCoins}🪙", style = MaterialTheme.typography.labelSmall, color = NfColors.Amber)
            }
        }
    }
}

@Composable
private fun DailyTaskRow(
    status: DailyTaskStatus,
    onClaim: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = NfColors.SurfaceHigh,
        border = BorderStroke(1.dp, if (status.complete && !status.claimed) NfColors.Emerald else NfColors.Border),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(status.task.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "${status.task.description} · +${status.task.xpReward} XP · +${status.task.coinReward} Coins",
                    style = MaterialTheme.typography.bodySmall,
                    color = NfColors.TextSecondary,
                )
                LinearProgressIndicator(
                    progress = { (status.progress.toFloat() / status.task.target.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                    color = if (status.complete) NfColors.Emerald else NfColors.ElectricPurple,
                    trackColor = NfColors.Surface,
                )
            }
            when {
                status.claimed -> NightfallTag("Claimed", NfColors.Emerald)
                status.complete -> {
                    NightfallPrimaryButton(
                        text = "Claim",
                        onClick = onClaim,
                        modifier = Modifier.width(88.dp),
                    )
                }
                else -> {
                    NightfallTag("${status.progress}/${status.task.target}", NfColors.TextMuted)
                }
            }
        }
    }
}

@Composable
private fun RotatedOpponentCard(
    opponent: RotatedOpponent,
    presetLabel: String,
    onChallenge: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = NfColors.Surface,
        border = BorderStroke(1.dp, if (opponent.isDailyFeatured) Color(opponent.league.colorHex) else NfColors.Border),
    ) {
        Box {
            BannerArtworkCanvas(opponent.banner, Modifier.fillMaxWidth().height(98.dp).alpha(0.32f))
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .border(2.dp, Color(opponent.league.colorHex), CircleShape),
                ) {
                    AvatarPortraitCanvas(opponent.avatar, Modifier.fillMaxSize())
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            opponent.bot.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        NightfallTag("${opponent.league.emblem} ${opponent.bot.rating}", Color(opponent.league.colorHex))
                    }
                    Text(
                        "${opponent.difficultyTag} · ${opponent.bot.playingStyle} · ${opponent.bot.preferredOpenings.firstOrNull().orEmpty()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NfColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                NightfallPrimaryButton(
                    text = "Play $presetLabel",
                    onClick = onChallenge,
                    modifier = Modifier.width(104.dp),
                )
            }
        }
    }
}
