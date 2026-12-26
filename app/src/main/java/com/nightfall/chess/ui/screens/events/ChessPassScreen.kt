package com.nightfall.chess.ui.screens.events

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nightfall.chess.R
import com.nightfall.chess.core.events.ChessPassCatalog
import com.nightfall.chess.core.events.PassTierDef
import com.nightfall.chess.core.events.SeasonManager
import com.nightfall.chess.ui.NightfallViewModel
import com.nightfall.chess.ui.navigation.Routes
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallPill
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTag
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground
import kotlinx.coroutines.launch

@Composable
fun ChessPassScreen(
    vm: NightfallViewModel,
    onNavigate: (String) -> Unit,
    onOpenRewards: () -> Unit,
) {
    val settings by vm.settings.collectAsState()
    val claimKeys by vm.claimKeys.collectAsState()
    val chessPass by vm.chessPass.collectAsState()

    val seasonSummary = remember(settings.highestSeenTimestampMs) {
        SeasonManager.evaluate(SeasonManager.phantomAscension, System.currentTimeMillis(), settings.highestSeenTimestampMs)
    }

    val claimedTiers = remember(claimKeys) {
        (1..ChessPassCatalog.MAX_TIERS)
            .filter { ChessPassCatalog.tierClaimKey(SeasonManager.phantomAscension.id, it) in claimKeys }
            .toSet()
    }
    val progress = remember(chessPass, claimedTiers) {
        ChessPassCatalog.progressForXp(chessPass?.totalPassXp ?: 0, claimedTiers)
    }

    val animatedXpFrac by animateFloatAsState(
        targetValue = progress.currentTierFraction,
        animationSpec = tween(if (settings.reduceMotion) 0 else 450),
        label = "passXpFill",
    )

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val milestoneTiers = listOf(1, 5, 10, 20, 30, 40, 50, 60, 70, 80, 90, 100)
    var justClaimedText by remember { mutableStateOf<String?>(null) }

    EventsSidebarScaffold(
        currentRoute = Routes.CHESS_PASS,
        seasonSummary = seasonSummary,
        activeEventCount = 8,
        unclaimedRewardCount = progress.claimableTiers.size,
        reduceMotion = settings.reduceMotion,
        onNavigate = onNavigate,
    ) { openSidebar, isDocked ->
        Column(Modifier.fillMaxSize().nightfallBackground()) {
            EventsHeaderBar(
                title = "NIGHTFALL CHESS PASS",
                subtitle = "100 Free Tiers · ${SeasonManager.phantomAscension.title}",
                activeEventCount = 8,
                unclaimedRewardCount = progress.claimableTiers.size,
                showSidebarButton = !isDocked,
                onOpenSidebar = openSidebar,
                onOpenChessPass = onOpenRewards,
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF28184B), Color(0xFF110D1E))))
                            .border(1.dp, NfColors.ElectricPurple.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                            .padding(16.dp),
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("Tier ${progress.currentTier} / 100", style = nfDisplay(22))
                                Text(
                                    if (progress.nextTier != null) "${progress.xpIntoCurrentTier}/${progress.xpNeededForNextTier} XP toward Tier ${progress.nextTier}"
                                    else "PHANTOM ASCENDANT · Season 100% Complete!",
                                    style = nfBody(12, color = NfColors.Lavender),
                                )
                            }
                            NightfallTag("100% Free Track", NfColors.Emerald)
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { animatedXpFrac },
                            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                            color = NfColors.ElectricPurple,
                            trackColor = NfColors.Obsidian,
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NightfallPrimaryButton(
                                text = if (progress.claimableTiers.isNotEmpty()) "Claim All (${progress.claimableTiers.size})" else "All Unlocked Claimed",
                                onClick = {
                                    justClaimedText = "Unlocked ${progress.claimableTiers.size} tier reward(s)!"
                                    vm.claimAllUnlockedPassTiers(progress.unlockedTiers, progress.claimedTiers)
                                },
                                enabled = progress.claimableTiers.isNotEmpty(),
                                modifier = Modifier.weight(1.2f),
                                height = 40.dp,
                            )
                            NightfallSecondaryButton(
                                text = "Inventory",
                                onClick = onOpenRewards,
                                modifier = Modifier.weight(0.8f),
                                height = 40.dp,
                            )
                        }
                        AnimatedVisibility(
                            visible = !justClaimedText.isNullOrBlank(),
                            enter = fadeIn(tween(if (settings.reduceMotion) 0 else 240)),
                            exit = fadeOut(tween(if (settings.reduceMotion) 0 else 200)),
                        ) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(NfColors.Emerald.copy(alpha = 0.2f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(justClaimedText.orEmpty(), style = nfBody(12, FontWeight.Bold, NfColors.Emerald))
                                NightfallPill("Dismiss", false, { justClaimedText = null })
                            }
                        }
                    }
                }

                // Quick Jump Milestones
                item {
                    Text("Jump to Milestone Tier", style = nfDisplay(13, NfColors.Lavender))
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(milestoneTiers) { t ->
                            NightfallPill(
                                text = "Tier $t",
                                selected = progress.currentTier >= t,
                                onClick = { scope.launch { listState.animateScrollToItem((t + 1).coerceIn(0, 101)) } },
                            )
                        }
                    }
                }

                items(ChessPassCatalog.tiers, key = { it.tier }) { tierDef ->
                    val unlocked = progress.unlockedTiers >= tierDef.tier
                    val claimed = tierDef.tier in claimedTiers
                    PassTierRow(
                        tierDef = tierDef,
                        unlocked = unlocked,
                        claimed = claimed,
                        onClaim = {
                            justClaimedText = "Tier ${tierDef.tier}: ${tierDef.reward.title}"
                            vm.claimChessPassTier(tierDef.tier)
                        },
                    )
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun PassTierRow(
    tierDef: PassTierDef,
    unlocked: Boolean,
    claimed: Boolean,
    onClaim: () -> Unit,
) {
    val reward = tierDef.reward
    val highlight = reward.isMilestoneHeadline || (unlocked && !claimed)
    NightfallCard(highlighted = highlight) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (unlocked) NfColors.ElectricPurple.copy(alpha = 0.24f) else NfColors.Obsidian,
                        )
                        .border(
                            1.dp,
                            if (reward.isMilestoneHeadline) NfColors.Amber else NfColors.Border,
                            RoundedCornerShape(10.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("${tierDef.tier}", style = nfDisplay(14, if (unlocked) NfColors.TextPrimary else NfColors.TextMuted))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(reward.title, style = nfBody(13, FontWeight.Bold))
                        if (reward.isMilestoneHeadline) {
                            Image(painterResource(R.drawable.ic_reward_chest), contentDescription = "Milestone", modifier = Modifier.size(16.dp))
                        }
                    }
                    Text("${reward.category.label} · ${reward.description}", style = nfBody(11, color = NfColors.TextSecondary))
                    Text("Requires ${tierDef.xpRequiredTotal} total Pass XP", style = nfBody(10, color = NfColors.Lavender))
                }
            }
            Spacer(Modifier.width(8.dp))
            when {
                claimed -> NightfallTag("Claimed", NfColors.Emerald)
                unlocked -> NightfallPrimaryButton("Claim", onClick = onClaim, modifier = Modifier.width(84.dp), height = 38.dp)
                else -> NightfallTag("Locked", NfColors.TextMuted)
            }
        }
    }
}
