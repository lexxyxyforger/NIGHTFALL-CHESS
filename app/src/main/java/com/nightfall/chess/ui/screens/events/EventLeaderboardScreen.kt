package com.nightfall.chess.ui.screens.events

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.events.LocalEventLeaderboardEngine
import com.nightfall.chess.core.events.LocalEventLeaderboardEngine.LeaderboardSortMetric
import com.nightfall.chess.core.events.LocalLeaderboardRow
import com.nightfall.chess.core.events.PhantomEventsCatalog
import com.nightfall.chess.core.events.SeasonManager
import com.nightfall.chess.ui.NightfallViewModel
import com.nightfall.chess.ui.navigation.Routes
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallPill
import com.nightfall.chess.ui.theme.NightfallTag
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground

@Composable
fun EventLeaderboardScreen(
    vm: NightfallViewModel,
    onNavigate: (String) -> Unit,
    onOpenChessPass: () -> Unit,
) {
    val profile by vm.profile.collectAsState()
    val settings by vm.settings.collectAsState()
    val games by vm.games.collectAsState()
    val puzzles by vm.puzzleAttempts.collectAsState()
    val claimKeys by vm.claimKeys.collectAsState()
    val chessPass by vm.chessPass.collectAsState()
    val persistedBoard by vm.seasonLeaderboard.collectAsState()

    val seasonSummary = remember(settings.highestSeenTimestampMs) {
        SeasonManager.evaluate(SeasonManager.phantomAscension, System.currentTimeMillis(), settings.highestSeenTimestampMs)
    }

    val metrics = remember(games, puzzles, profile, claimKeys) { vm.buildSeasonActivityMetrics() }
    val snapshots = remember(metrics, claimKeys) { PhantomEventsCatalog.evaluateAll(metrics, claimKeys) }
    val humanEventPts = snapshots.sumOf { it.earnedPoints }
    val bossDone = snapshots.firstOrNull { it.def.id == "ev_dragons_gambit" }?.completedObjectives ?: 0

    var sortMetric by remember { mutableStateOf(LeaderboardSortMetric.EVENT_POINTS) }

    val otherProfiles = remember(persistedBoard, profile) {
        val pid = profile?.id ?: "local_player"
        persistedBoard.filter { it.profileId != pid }.map { e ->
            LocalLeaderboardRow(
                rank = 0,
                id = e.profileId,
                displayName = e.displayName,
                subtitle = "Device Profile",
                isHumanPlayer = false,
                eventPoints = e.eventPoints,
                passXp = e.passXp,
                puzzleBest = e.puzzleBest,
                bestWinStreak = e.bestWinStreak,
                bossStages = e.bossStages,
            )
        }
    }

    val rows = remember(profile, humanEventPts, chessPass, bossDone, otherProfiles, sortMetric) {
        LocalEventLeaderboardEngine.rankEntries(
            humanProfileId = profile?.id ?: "local_player",
            humanName = profile?.displayName ?: "NightfallPlayer",
            humanEventPoints = humanEventPts,
            humanPassXp = chessPass?.totalPassXp ?: 0,
            humanPuzzleBest = profile?.bestRushScore ?: 0,
            humanWinStreak = profile?.longestWinStreak ?: 0,
            humanBossStages = bossDone,
            otherLocalProfiles = otherProfiles,
            sortBy = sortMetric,
        )
    }

    EventsSidebarScaffold(
        currentRoute = Routes.EVENT_LEADERBOARD,
        seasonSummary = seasonSummary,
        activeEventCount = 8,
        unclaimedRewardCount = 0,
        reduceMotion = settings.reduceMotion,
        onNavigate = onNavigate,
    ) { openSidebar, isDocked ->
        Column(Modifier.fillMaxSize().nightfallBackground()) {
            EventsHeaderBar(
                title = "Event Leaderboard",
                subtitle = "Local Offline Standings · Phantom Ascension",
                activeEventCount = 8,
                unclaimedRewardCount = 0,
                showSidebarButton = !isDocked,
                onOpenSidebar = openSidebar,
                onOpenChessPass = onOpenChessPass,
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    NightfallCard {
                        Text("Local Offline Rankings Only", style = nfDisplay(14, NfColors.Cyan))
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Rankings compare your on-device profiles and calibrated Phantom Ascension rivals offline. No internet connection or global server required.",
                            style = nfBody(12, color = NfColors.TextSecondary),
                        )
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(LeaderboardSortMetric.entries) { m ->
                            NightfallPill(m.label, sortMetric == m, { sortMetric = m })
                        }
                    }
                }

                items(rows, key = { it.id }) { row ->
                    NightfallCard(highlighted = row.isHumanPlayer) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (row.rank == 1) NfColors.Amber.copy(alpha = 0.25f) else NfColors.Obsidian)
                                        .border(1.dp, if (row.rank == 1) NfColors.Amber else NfColors.Border, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("#${row.rank}", style = nfDisplay(14, if (row.rank == 1) NfColors.Amber else NfColors.TextPrimary))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(row.displayName, style = nfBody(14, FontWeight.Bold))
                                    Text(
                                        "${row.subtitle} · Streak ${row.bestWinStreak} · Boss ${row.bossStages}/3",
                                        style = nfBody(11, color = NfColors.TextSecondary),
                                    )
                                }
                            }
                            NightfallTag(
                                when (sortMetric) {
                                    LeaderboardSortMetric.EVENT_POINTS -> "${row.eventPoints} pts"
                                    LeaderboardSortMetric.PASS_XP -> "${row.passXp} XP"
                                    LeaderboardSortMetric.PUZZLE_SCORE -> "Rush ${row.puzzleBest}"
                                    LeaderboardSortMetric.WIN_STREAK -> "${row.bestWinStreak} Streak"
                                    LeaderboardSortMetric.BOSS_STAGES -> "${row.bossStages}/3 Boss"
                                },
                                if (row.isHumanPlayer) NfColors.Emerald else NfColors.Lavender,
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}
