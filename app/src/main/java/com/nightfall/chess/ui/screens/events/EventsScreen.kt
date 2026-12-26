package com.nightfall.chess.ui.screens.events

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nightfall.chess.R
import com.nightfall.chess.core.customization.ProfileBannerCatalog
import com.nightfall.chess.core.events.ChessPassCatalog
import com.nightfall.chess.core.events.EventStatus
import com.nightfall.chess.core.events.PhantomEventKind
import com.nightfall.chess.core.events.PhantomEventSnapshot
import com.nightfall.chess.core.events.PhantomEventsCatalog
import com.nightfall.chess.core.events.SeasonChallengeEngine
import com.nightfall.chess.core.events.SeasonManager
import com.nightfall.chess.core.rating.DailyActivitySnapshot
import com.nightfall.chess.ui.NightfallViewModel
import com.nightfall.chess.ui.navigation.Routes
import com.nightfall.chess.ui.theme.BannerArtworkCanvas
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTag
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground
import kotlinx.coroutines.delay

@Composable
fun EventsScreen(
    vm: NightfallViewModel,
    onNavigate: (String) -> Unit,
    onOpenEventDetail: (String) -> Unit,
    onOpenChessPass: () -> Unit,
    onOpenRewards: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onPlayRanked: () -> Unit,
) {
    val profile by vm.profile.collectAsState()
    val settings by vm.settings.collectAsState()
    val games by vm.games.collectAsState()
    val puzzles by vm.puzzleAttempts.collectAsState()
    val claimKeys by vm.claimKeys.collectAsState()
    val chessPass by vm.chessPass.collectAsState()

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val seasonSummary = remember(nowMs, settings.highestSeenTimestampMs) {
        SeasonManager.evaluate(SeasonManager.phantomAscension, nowMs, settings.highestSeenTimestampMs)
    }

    val seasonMetrics = remember(games, puzzles, profile, claimKeys) {
        vm.buildSeasonActivityMetrics()
    }

    val eventSnapshots = remember(seasonMetrics, claimKeys, nowMs, settings.highestSeenTimestampMs) {
        PhantomEventsCatalog.evaluateAll(seasonMetrics, claimKeys, nowMs, settings.highestSeenTimestampMs)
    }

    val claimedPassTiers = remember(claimKeys) {
        (1..ChessPassCatalog.MAX_TIERS).filter { ChessPassCatalog.tierClaimKey(SeasonManager.phantomAscension.id, it) in claimKeys }.toSet()
    }
    val passProgress = remember(chessPass, claimedPassTiers) {
        ChessPassCatalog.progressForXp(chessPass?.totalPassXp ?: 0, claimedPassTiers)
    }

    val liveEvents = eventSnapshots.filter { it.status == EventStatus.ACTIVE }
    val completedEvents = eventSnapshots.filter { it.allObjectivesDone }
    val upcomingEvents = eventSnapshots.filter { it.status == EventStatus.UPCOMING }
    val archivedEvents = eventSnapshots.filter { it.status == EventStatus.EXPIRED }
    val featuredEvent = liveEvents.firstOrNull { it.def.kind == PhantomEventKind.DRAGONS_GAMBIT_BOSS }
        ?: liveEvents.firstOrNull()
        ?: eventSnapshots.first()

    val effectiveUtcDay = seasonSummary.effectiveEpochDay
    val effectiveUtcWeek = SeasonManager.weekNumberUtc(effectiveUtcDay)
    val dayStartMs = SeasonManager.dayMillisUtc(SeasonManager.currentUtcDate(maxOf(nowMs, settings.highestSeenTimestampMs)))
    val weekStartMs = dayStartMs - 6L * 86_400_000L

    val gamesToday = games.filter { it.playedAt >= dayStartMs && it.mode != "IMPORTED" }
    val winsToday = gamesToday.count { (it.playerIsWhite && it.result == "1-0") || (!it.playerIsWhite && it.result == "0-1") }
    val rapidWinsToday = gamesToday.count {
        it.timeCategory == "RAPID" && ((it.playerIsWhite && it.result == "1-0") || (!it.playerIsWhite && it.result == "0-1"))
    }
    val reviewsToday = gamesToday.count { it.hasReview }
    val puzzlesToday = puzzles.count { it.attemptedAt >= dayStartMs && it.solvedClean }

    val dailyStatuses = remember(gamesToday.size, puzzlesToday, reviewsToday, settings.bestReflexScore, effectiveUtcDay, claimKeys) {
        SeasonChallengeEngine.evaluateDaily(
            snapshot = DailyActivitySnapshot(gamesToday.size, winsToday, puzzlesToday, false),
            rapidWinsToday = rapidWinsToday,
            reviewsToday = reviewsToday,
            reflexSessionsDone = if (settings.bestReflexScore > 0) 1 else 0,
            utcEpochDay = effectiveUtcDay,
            claimedKeys = claimKeys,
        )
    }

    val gamesWeek = games.filter { it.playedAt >= weekStartMs && it.mode != "IMPORTED" }
    val winsWeek = gamesWeek.count { (it.playerIsWhite && it.result == "1-0") || (!it.playerIsWhite && it.result == "0-1") }
    val puzzlesWeekList = puzzles.filter { it.attemptedAt >= weekStartMs && it.solvedClean }
    val themesWeek = puzzlesWeekList.flatMap { it.themes.split(',') }.map { it.trim() }.filter { it.isNotEmpty() }.toSet().size
    val bossDoneCount = eventSnapshots.firstOrNull { it.def.id == "ev_dragons_gambit" }?.completedObjectives ?: 0

    val weeklyStatuses = remember(winsWeek, puzzlesWeekList.size, themesWeek, profile?.longestWinStreak, bossDoneCount, passProgress.totalXp, effectiveUtcWeek, claimKeys) {
        SeasonChallengeEngine.evaluateWeekly(
            weekly = com.nightfall.chess.core.events.WeeklyActivitySnapshot(
                gamesThisWeek = gamesWeek.size,
                winsThisWeek = winsWeek,
                puzzlesThisWeek = puzzlesWeekList.size,
                distinctThemesThisWeek = themesWeek,
                bestWinStreakThisWeek = profile?.longestWinStreak ?: 0,
                bossStagesDefeated = bossDoneCount,
                seasonXpTotal = passProgress.totalXp,
            ),
            utcWeek = effectiveUtcWeek,
            claimedKeys = claimKeys,
        )
    }

    LaunchedEffect(eventSnapshots, dailyStatuses, weeklyStatuses, chessPass?.totalPassXp) {
        vm.syncSeasonMetricsToDb(eventSnapshots, dailyStatuses, weeklyStatuses, effectiveUtcDay, effectiveUtcWeek)
    }

    val unclaimedEventCount = eventSnapshots.sumOf { it.claimableRewardsCount }
    val unclaimedDailyWeekly = dailyStatuses.count { it.complete && !it.claimed } + weeklyStatuses.count { it.complete && !it.claimed }
    val totalUnclaimed = passProgress.claimableTiers.size + unclaimedEventCount + unclaimedDailyWeekly

    EventsSidebarScaffold(
        currentRoute = Routes.EVENTS,
        seasonSummary = seasonSummary,
        activeEventCount = liveEvents.size,
        unclaimedRewardCount = totalUnclaimed,
        reduceMotion = settings.reduceMotion,
        onNavigate = onNavigate,
    ) { openSidebar, isDocked ->
        Column(Modifier.fillMaxSize().nightfallBackground()) {
            EventsHeaderBar(
                title = SeasonManager.phantomAscension.title,
                subtitle = "${SeasonManager.phantomAscension.subtitle} · ${seasonSummary.countdownLabel()}",
                activeEventCount = liveEvents.size,
                unclaimedRewardCount = totalUnclaimed,
                showSidebarButton = !isDocked,
                onOpenSidebar = openSidebar,
                onOpenChessPass = onOpenChessPass,
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Season + Pass Quick Strip
                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF1D1336), Color(0xFF0E0B1A))))
                            .border(1.dp, NfColors.ElectricPurple.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                            .padding(16.dp),
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Image(painterResource(R.drawable.ic_event_phantom), contentDescription = null, modifier = Modifier.size(30.dp))
                                Column {
                                    Text("NIGHTFALL CHESS PASS", style = nfDisplay(16))
                                    Text("Tier ${passProgress.currentTier}/${ChessPassCatalog.MAX_TIERS} · ${passProgress.totalXp} Pass XP", style = nfBody(12, FontWeight.SemiBold, NfColors.Lavender))
                                }
                            }
                            NightfallTag("${settings.playerCoins} Coins", NfColors.Amber)
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { passProgress.currentTierFraction },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = NfColors.ElectricPurple,
                            trackColor = NfColors.Obsidian,
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NightfallPrimaryButton(
                                text = if (passProgress.claimableTiers.isNotEmpty()) "Chess Pass (${passProgress.claimableTiers.size} New)" else "Open Chess Pass",
                                onClick = onOpenChessPass,
                                modifier = Modifier.weight(1.2f),
                                height = 40.dp,
                            )
                            NightfallSecondaryButton(
                                text = "Inventory",
                                onClick = onOpenRewards,
                                modifier = Modifier.weight(0.75f),
                                height = 40.dp,
                            )
                            NightfallSecondaryButton(
                                text = "Ranks",
                                onClick = onOpenLeaderboard,
                                modifier = Modifier.weight(0.65f),
                                height = 40.dp,
                            )
                        }
                    }
                }

                // Section 1: Featured Event
                item {
                    SectionLabel("Featured Event", NfColors.ElectricPurple)
                    Spacer(Modifier.height(6.dp))
                    EventSummaryCard(
                        snapshot = featuredEvent,
                        highlighted = true,
                        onOpenDetail = { onOpenEventDetail(featuredEvent.def.id) },
                    )
                }

                // Section 2: Live Now
                item {
                    SectionLabel("Live Now (${liveEvents.size})", NfColors.Emerald)
                }
                items(liveEvents, key = { it.def.id }) { snap ->
                    EventSummaryCard(
                        snapshot = snap,
                        highlighted = false,
                        onOpenDetail = { onOpenEventDetail(snap.def.id) },
                    )
                }

                // Section 3: Daily Challenges
                item {
                    SectionLabel("Daily Challenges (UTC Reset)", NfColors.Cyan)
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        dailyStatuses.forEach { st ->
                            val key = SeasonChallengeEngine.dailyClaimKey(st.def.id, effectiveUtcDay)
                            SeasonChallengeCard(
                                status = st,
                                onClaim = { vm.claimSeasonChallenge(st, key) },
                            )
                        }
                    }
                }

                // Section 4: Weekly Challenges
                item {
                    SectionLabel("Weekly Challenges", NfColors.Lavender)
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        weeklyStatuses.forEach { st ->
                            val key = SeasonChallengeEngine.weeklyClaimKey(st.def.id, effectiveUtcWeek)
                            SeasonChallengeCard(
                                status = st,
                                onClaim = { vm.claimSeasonChallenge(st, key) },
                            )
                        }
                    }
                }

                // Section 5 & 6: Completed Events & Upcoming / Archived
                if (completedEvents.isNotEmpty()) {
                    item {
                        SectionLabel("Completed Events (${completedEvents.size})", NfColors.Emerald)
                    }
                    items(completedEvents, key = { "done_${it.def.id}" }) { snap ->
                        EventSummaryCard(snapshot = snap, highlighted = false, onOpenDetail = { onOpenEventDetail(snap.def.id) })
                    }
                }

                if (upcomingEvents.isNotEmpty()) {
                    item { SectionLabel("Upcoming Events (${upcomingEvents.size})", NfColors.Amber) }
                    items(upcomingEvents, key = { "up_${it.def.id}" }) { snap ->
                        EventSummaryCard(snapshot = snap, highlighted = false, onOpenDetail = { onOpenEventDetail(snap.def.id) })
                    }
                }

                if (archivedEvents.isNotEmpty()) {
                    item { SectionLabel("Archived Seasonal Events (${archivedEvents.size})", NfColors.TextSecondary) }
                    items(archivedEvents, key = { "arch_${it.def.id}" }) { snap ->
                        EventSummaryCard(snapshot = snap, highlighted = false, onOpenDetail = { onOpenEventDetail(snap.def.id) })
                    }
                }

                // Section 7: Archived Seasons & Rewards Entry
                item {
                    val pastSeasons = remember(nowMs, settings.highestSeenTimestampMs) {
                        SeasonManager.archivedSeasons(nowMs, settings.highestSeenTimestampMs)
                    }
                    NightfallCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.History, contentDescription = null, tint = NfColors.TextSecondary)
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text("Archived Season History", style = nfDisplay(14))
                                    Text(
                                        pastSeasons.joinToString { "${it.title} (${it.durationDays}d)" }.ifBlank { "No prior seasons archived" },
                                        style = nfBody(11, color = NfColors.TextSecondary),
                                    )
                                }
                            }
                            NightfallSecondaryButton("Rewards", onClick = onOpenRewards, height = 38.dp)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String, accent: Color) {
    Text(text.uppercase(), style = nfDisplay(12, accent), modifier = Modifier.padding(top = 4.dp))
}

@Composable
private fun EventSummaryCard(
    snapshot: PhantomEventSnapshot,
    highlighted: Boolean,
    onOpenDetail: () -> Unit,
) {
    val ev = snapshot.def
    val accent = Color(ev.accentHex)
    val iconRes = when (ev.iconKey) {
        "dragon" -> R.drawable.ic_event_dragon
        "frost" -> R.drawable.ic_event_frost
        else -> R.drawable.ic_event_phantom
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(Color(ev.primaryHex), Color(ev.secondaryHex))))
            .border(
                width = if (highlighted) 1.5.dp else 1.dp,
                color = if (highlighted) accent.copy(alpha = 0.7f) else NfColors.Border,
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onOpenDetail)
            .padding(14.dp)
            .animateContentSize(),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Image(painterResource(iconRes), contentDescription = ev.title, modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(ev.title, style = nfDisplay(16), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(ev.subtitle, style = nfBody(11, color = NfColors.TextSecondary), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            when {
                snapshot.claimableRewardsCount > 0 -> NightfallTag("Claim ${snapshot.claimableRewardsCount}", NfColors.Emerald)
                snapshot.allObjectivesDone -> NightfallTag("Complete", NfColors.Cyan)
                snapshot.status == EventStatus.ACTIVE -> NightfallTag("${snapshot.daysLeft}d ${snapshot.hoursLeft}h", accent)
                snapshot.status == EventStatus.UPCOMING -> NightfallTag("Day ${ev.startDayOffset}", NfColors.Amber)
                else -> NightfallTag("Archived", NfColors.TextMuted)
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(ev.description, style = nfBody(12, color = NfColors.TextPrimary), maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(8.dp))

        val frac = if (ev.objectives.isNotEmpty()) snapshot.completedObjectives.toFloat() / ev.objectives.size.toFloat() else 0f
        LinearProgressIndicator(
            progress = { frac.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
            color = accent,
            trackColor = Color.Black.copy(alpha = 0.35f),
        )
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "${snapshot.completedObjectives}/${ev.objectives.size} Objectives · ${snapshot.earnedPoints}/${snapshot.maxPoints} pts",
                style = nfBody(11, FontWeight.SemiBold, NfColors.TextSecondary),
            )
            Text("Inspect ->", style = nfBody(11, FontWeight.Bold, accent))
        }
    }
}

@Composable
private fun SeasonChallengeCard(
    status: com.nightfall.chess.core.events.SeasonChallengeStatus,
    onClaim: () -> Unit,
) {
    NightfallCard(highlighted = status.complete && !status.claimed) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(status.def.title, style = nfBody(13, FontWeight.Bold))
                Text(status.def.description, style = nfBody(11, color = NfColors.TextSecondary))
                Text(
                    "${status.progress}/${status.def.target} · +${status.def.passXpReward} Pass XP · +${status.def.coinReward} Coins · ${status.resetLabel}",
                    style = nfBody(10, color = NfColors.Lavender),
                )
            }
            Spacer(Modifier.width(8.dp))
            when {
                status.claimed -> NightfallTag("Claimed", NfColors.Emerald)
                status.complete -> NightfallPrimaryButton("Claim", onClick = onClaim, modifier = Modifier.width(86.dp), height = 36.dp)
                else -> NightfallTag("${status.progress}/${status.def.target}", NfColors.TextSecondary)
            }
        }
    }
}

@Composable
fun EventDetailScreen(
    vm: NightfallViewModel,
    eventId: String,
    onBack: () -> Unit,
    onLaunchDestination: (String) -> Unit,
    onLaunchBossPhase: (String) -> Unit,
) {
    val profile by vm.profile.collectAsState()
    val settings by vm.settings.collectAsState()
    val games by vm.games.collectAsState()
    val puzzles by vm.puzzleAttempts.collectAsState()
    val claimKeys by vm.claimKeys.collectAsState()

    val event = PhantomEventsCatalog.events.firstOrNull { it.id == eventId } ?: PhantomEventsCatalog.events.first()
    val metrics = remember(games, puzzles, profile, claimKeys) { vm.buildSeasonActivityMetrics() }
    val snap = remember(event, metrics, claimKeys, settings.highestSeenTimestampMs) {
        PhantomEventsCatalog.evaluateAll(metrics, claimKeys, System.currentTimeMillis(), settings.highestSeenTimestampMs)
            .firstOrNull { it.def.id == event.id } ?: PhantomEventsCatalog.evaluateAll(metrics, claimKeys).first()
    }
    val banner = remember(event.bannerId) { ProfileBannerCatalog.byId(event.bannerId) }
    val accent = Color(event.accentHex)

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = event.title,
            subtitle = "${event.themeName} · Days ${event.startDayOffset}-${event.endDayOffset}",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
                ) {
                    BannerArtworkCanvas(banner = banner, modifier = Modifier.fillMaxSize())
                    Column(
                        Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(event.title, style = nfDisplay(20))
                            NightfallTag(
                                when (snap.status) {
                                    EventStatus.ACTIVE -> "${snap.daysLeft}d ${snap.hoursLeft}h Left"
                                    EventStatus.UPCOMING -> "Starts Day ${event.startDayOffset}"
                                    EventStatus.EXPIRED -> "Archived"
                                },
                                accent,
                            )
                        }
                        Text(event.description, style = nfBody(12, color = NfColors.TextPrimary))
                    }
                }
            }

            if (event.bossPhases.isNotEmpty()) {
                item {
                    NightfallCard(highlighted = true) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Dragon Boss Health", style = nfDisplay(15))
                            Text("${snap.bossRemainingHpPercent}% HP", style = nfDisplay(15, NfColors.Crimson))
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { snap.bossRemainingHpPercent / 100f },
                            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                            color = NfColors.Crimson,
                            trackColor = NfColors.Obsidian,
                        )
                        Spacer(Modifier.height(10.dp))
                        event.bossPhases.forEach { phase ->
                            val defeated = phase.botId in metrics.defeatedBotIds
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text("${phase.bossName} (${phase.rating} Elo)", style = nfBody(13, FontWeight.Bold))
                                    Text(phase.title, style = nfBody(11, color = NfColors.TextSecondary))
                                }
                                if (defeated) {
                                    NightfallTag("Slain", NfColors.Emerald)
                                } else {
                                    NightfallPrimaryButton(
                                        text = "Battle",
                                        onClick = { onLaunchBossPhase(phase.botId) },
                                        enabled = snap.status == EventStatus.ACTIVE,
                                        modifier = Modifier.width(88.dp),
                                        height = 36.dp,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                if (event.bossPhases.isEmpty()) {
                    NightfallPrimaryButton(
                        text = if (snap.completedObjectives > 0) "Continue ${event.title}" else "Start Event Mode",
                        onClick = { onLaunchDestination(event.launchDestination) },
                        enabled = snap.status == EventStatus.ACTIVE,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            item {
                SectionLabel("Objectives & Rewards", NfColors.Lavender)
            }
            items(snap.objectives, key = { it.def.id }) { st ->
                val obj = st.def
                NightfallCard(highlighted = st.claimableNow) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(obj.title, style = nfBody(14, FontWeight.Bold))
                            Text(
                                "${st.progress}/${obj.target} · +${obj.passXpReward} Pass XP · +${obj.coinReward} Coins · +${obj.eventPointsReward} pts",
                                style = nfBody(11, color = NfColors.Lavender),
                            )
                            obj.rewardId?.let { rid ->
                                Text("Unlocks cosmetic item: $rid", style = nfBody(11, FontWeight.SemiBold, NfColors.Amber))
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        when {
                            st.claimed -> NightfallTag("Claimed", NfColors.Emerald)
                            st.claimableNow -> NightfallPrimaryButton("Claim", onClick = { vm.claimPhantomObjective(st) }, modifier = Modifier.width(84.dp), height = 38.dp)
                            else -> NightfallTag("${st.progress}/${obj.target}", NfColors.TextSecondary)
                        }
                    }
                }
            }

            item {
                NightfallCard {
                    Text("Event Rules", style = nfDisplay(14))
                    Spacer(Modifier.height(6.dp))
                    event.rules.forEach { rule ->
                        Text("• $rule", style = nfBody(12, color = NfColors.TextSecondary))
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
