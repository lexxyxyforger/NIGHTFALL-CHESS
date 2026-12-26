package com.nightfall.chess.ui.screens.events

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.customization.AvatarCatalog
import com.nightfall.chess.core.customization.CustomizationCatalog
import com.nightfall.chess.core.events.ChessPassCatalog
import com.nightfall.chess.core.events.PhantomEventsCatalog
import com.nightfall.chess.core.events.RewardCategory
import com.nightfall.chess.core.events.RewardInventoryBuilder
import com.nightfall.chess.core.events.RewardInventoryItem
import com.nightfall.chess.core.events.SeasonManager
import com.nightfall.chess.ui.NightfallViewModel
import com.nightfall.chess.ui.navigation.Routes
import com.nightfall.chess.ui.theme.AvatarPortraitCanvas
import com.nightfall.chess.ui.theme.BoardThemes
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallPill
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTag
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground

@Composable
fun RewardsInventoryScreen(
    vm: NightfallViewModel,
    onNavigate: (String) -> Unit,
    onOpenChessPass: () -> Unit,
) {
    val profile by vm.profile.collectAsState()
    val settings by vm.settings.collectAsState()
    val claimKeys by vm.claimKeys.collectAsState()
    val chessPass by vm.chessPass.collectAsState()
    val playerRewards by vm.playerRewards.collectAsState()

    val seasonSummary = remember(settings.highestSeenTimestampMs) {
        SeasonManager.evaluate(SeasonManager.phantomAscension, System.currentTimeMillis(), settings.highestSeenTimestampMs)
    }

    val passProgress = remember(chessPass, claimKeys) {
        val claimed = (1..ChessPassCatalog.MAX_TIERS)
            .filter { ChessPassCatalog.tierClaimKey(SeasonManager.phantomAscension.id, it) in claimKeys }
            .toSet()
        ChessPassCatalog.progressForXp(chessPass?.totalPassXp ?: 0, claimed)
    }

    val completedEventObjectiveIds = remember(claimKeys) {
        PhantomEventsCatalog.events
            .flatMap { it.objectives }
            .filter { PhantomEventsCatalog.objectiveClaimKey(it.id) in claimKeys }
            .map { it.id }
            .toSet()
    }

    val ownedIds = remember(playerRewards) { playerRewards.map { it.rewardId }.toSet() }
    val allItems = remember(
        ownedIds,
        passProgress.unlockedTiers,
        completedEventObjectiveIds,
        settings.boardThemeId,
        settings.pieceSetId,
        profile,
        settings.soundSetId,
        settings.victoryAnimation,
        settings.favoriteEmojiIdsCsv,
    ) {
        RewardInventoryBuilder.buildCatalog(
            ownedRewardIds = ownedIds,
            unlockedPassTiers = passProgress.unlockedTiers,
            completedEventObjectiveIds = completedEventObjectiveIds,
            equippedBoardId = settings.boardThemeId,
            equippedPieceSetId = settings.pieceSetId,
            equippedFrameId = profile?.profileFrameId ?: "obsidian_edge",
            equippedAvatarId = profile?.avatarKey ?: "knight_violet",
            equippedSoundId = settings.soundSetId,
            equippedVictoryStyle = settings.victoryAnimation.name,
            equippedTitle = profile?.title ?: "Initiate",
            equippedBadgeId = profile?.profileBadgeId ?: "initiate",
            equippedEmojiCsv = settings.favoriteEmojiIdsCsv,
        )
    }

    var selectedCategory by remember { mutableStateOf<RewardCategory?>(null) }
    var previewItem by remember { mutableStateOf<RewardInventoryItem?>(null) }
    val filterTabs = listOf(
        null to "All",
        RewardCategory.AVATAR to "Avatars",
        RewardCategory.FRAME to "Frames",
        RewardCategory.CHESSBOARD to "Chessboards",
        RewardCategory.CHESS_PIECES to "Chess Pieces",
        RewardCategory.SOUND to "Sounds",
        RewardCategory.EFFECT to "Effects",
        RewardCategory.EMOJI to "Emojis",
        RewardCategory.TITLE to "Titles",
        RewardCategory.BADGE to "Event Badges",
    )

    val filtered = remember(allItems, selectedCategory) {
        val list = if (selectedCategory == null) allItems else allItems.filter { it.category == selectedCategory }
        list.sortedWith(compareByDescending<RewardInventoryItem> { it.claimed }.thenByDescending { it.unlocked })
    }

    EventsSidebarScaffold(
        currentRoute = Routes.REWARDS,
        seasonSummary = seasonSummary,
        activeEventCount = 8,
        unclaimedRewardCount = passProgress.claimableTiers.size,
        reduceMotion = settings.reduceMotion,
        onNavigate = onNavigate,
    ) { openSidebar, isDocked ->
        Column(Modifier.fillMaxSize().nightfallBackground()) {
            EventsHeaderBar(
                title = "Rewards Vault",
                subtitle = "${ownedIds.size} Owned · ${settings.playerCoins} Nightfall Coins",
                activeEventCount = 8,
                unclaimedRewardCount = passProgress.claimableTiers.size,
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
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(filterTabs) { (cat, label) ->
                            NightfallPill(
                                text = label,
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                            )
                        }
                    }
                }

                items(filtered, key = { it.rewardId }) { item ->
                    NightfallCard(highlighted = item.equipped) {
                        Row(
                            Modifier.fillMaxWidth().clickable { previewItem = item },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(item.title, style = nfBody(14, FontWeight.Bold))
                                    if (item.equipped) NightfallTag("Equipped", NfColors.Emerald)
                                }
                                Text(item.description, style = nfBody(11, color = NfColors.TextSecondary))
                                Text("${item.category.label} · ${item.sourceLabel}", style = nfBody(10, color = NfColors.Lavender))
                            }
                            Spacer(Modifier.width(8.dp))
                            when {
                                item.equipped -> NightfallSecondaryButton(
                                    text = "Unequip",
                                    onClick = { vm.equipRewardItem(item, false) },
                                    modifier = Modifier.width(92.dp),
                                    height = 38.dp,
                                )
                                item.claimed -> NightfallPrimaryButton(
                                    text = "Equip",
                                    onClick = { vm.equipRewardItem(item, true) },
                                    modifier = Modifier.width(92.dp),
                                    height = 38.dp,
                                )
                                item.unlocked -> NightfallPrimaryButton(
                                    text = "Unlock",
                                    onClick = onOpenChessPass,
                                    modifier = Modifier.width(92.dp),
                                    height = 38.dp,
                                )
                                else -> Box(
                                    Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(NfColors.Obsidian)
                                        .border(1.dp, NfColors.Border, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                ) {
                                    Text("Locked", style = nfBody(11, color = NfColors.TextMuted))
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    previewItem?.let { item ->
        AlertDialog(
            onDismissRequest = { previewItem = null },
            containerColor = NfColors.Charcoal,
            title = { Text(item.title, style = nfDisplay(17)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    when (item.category) {
                        RewardCategory.CHESSBOARD -> {
                            val b = BoardThemes.boardById(item.linkedAssetId)
                            Column(Modifier.size(112.dp).clip(RoundedCornerShape(10.dp)).border(1.dp, NfColors.Border, RoundedCornerShape(10.dp))) {
                                for (r in 0..3) {
                                    Row(Modifier.weight(1f)) {
                                        for (c in 0..3) {
                                            Box(Modifier.weight(1f).fillMaxSize().background(if ((r + c) % 2 == 0) b.light else b.dark))
                                        }
                                    }
                                }
                            }
                            Text(b.name, style = nfBody(12, color = NfColors.Lavender))
                        }
                        RewardCategory.CHESS_PIECES -> {
                            val ps = BoardThemes.pieceSetById(item.linkedAssetId)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(ps.white[5], ps.white[4], ps.black[1], ps.black[0]).forEach { resId ->
                                    Image(painterResource(resId), contentDescription = ps.name, modifier = Modifier.size(38.dp))
                                }
                            }
                            Text("${ps.name} (${ps.styleTag})", style = nfBody(12, color = NfColors.Lavender))
                        }
                        RewardCategory.AVATAR -> {
                            val av = AvatarCatalog.byId(item.linkedAssetId)
                            AvatarPortraitCanvas(avatar = av, modifier = Modifier.size(72.dp).clip(RoundedCornerShape(14.dp)))
                            Text(av.name, style = nfBody(12, color = NfColors.Lavender))
                        }
                        RewardCategory.FRAME -> {
                            val fr = CustomizationCatalog.frameById(item.linkedAssetId)
                            Box(
                                Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(3.dp, Color(fr.primaryHex), RoundedCornerShape(16.dp))
                                    .background(NfColors.Obsidian),
                                contentAlignment = Alignment.Center,
                            ) { Text(fr.cornerGlyph, style = nfDisplay(26, Color(fr.secondaryHex))) }
                            Text(fr.name, style = nfBody(12, color = NfColors.Lavender))
                        }
                        else -> Text("${item.category.label} · ${item.sourceLabel}", style = nfBody(13, FontWeight.SemiBold, NfColors.Lavender))
                    }
                    Text(item.description, style = nfBody(12, color = NfColors.TextSecondary))
                }
            },
            confirmButton = {
                if (item.claimed && !item.equipped) {
                    TextButton(onClick = {
                        vm.equipRewardItem(item, true)
                        previewItem = null
                    }) { Text("Equip", color = NfColors.Emerald, fontWeight = FontWeight.Bold) }
                } else if (item.unlocked && !item.claimed) {
                    TextButton(onClick = {
                        previewItem = null
                        onOpenChessPass()
                    }) { Text("Claim in Pass", color = NfColors.ElectricPurple, fontWeight = FontWeight.Bold) }
                }
            },
            dismissButton = {
                TextButton(onClick = { previewItem = null }) { Text("Close", color = NfColors.TextSecondary) }
            },
        )
    }
}
