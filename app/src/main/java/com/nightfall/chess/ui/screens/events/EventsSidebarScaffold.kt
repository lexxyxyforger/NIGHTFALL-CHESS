package com.nightfall.chess.ui.screens.events

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.events.SeasonProgressSummary
import com.nightfall.chess.ui.navigation.Routes
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallEmblem
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import kotlinx.coroutines.launch

data class EventsSidebarItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val liveCount: Int = 0,
    val unclaimedDot: Boolean = false,
)

/**
 * Dedicated responsive Events Sidebar shell:
 * - On tablets / wide panes (>= 840dp), docks persistently on the left.
 * - On compact mobile viewports, slides out cleanly via ModalNavigationDrawer.
 * Exposes Home, Play, Ranked, Events (with live badge + unclaimed dot + countdown), Chess Pass, Rewards, Leaderboard, and Profile.
 */
@Composable
fun EventsSidebarScaffold(
    currentRoute: String,
    seasonSummary: SeasonProgressSummary,
    activeEventCount: Int,
    unclaimedRewardCount: Int,
    reduceMotion: Boolean,
    onNavigate: (String) -> Unit,
    content: @Composable (openMobileSidebar: () -> Unit, isDockedSidebar: Boolean) -> Unit,
) {
    val items = listOf(
        EventsSidebarItem(Routes.HOME, "Home", Icons.Rounded.Home),
        EventsSidebarItem(Routes.PLAY, "Play", Icons.Rounded.SportsEsports),
        EventsSidebarItem(Routes.RANKED, "Ranked", Icons.Rounded.EmojiEvents),
        EventsSidebarItem(
            Routes.EVENTS,
            "Events",
            Icons.Rounded.AutoAwesome,
            liveCount = activeEventCount,
            unclaimedDot = unclaimedRewardCount > 0,
        ),
        EventsSidebarItem(Routes.CHESS_PASS, "Chess Pass", Icons.Rounded.MilitaryTech, unclaimedDot = unclaimedRewardCount > 0),
        EventsSidebarItem(Routes.REWARDS, "Rewards", Icons.Rounded.CardGiftcard),
        EventsSidebarItem(Routes.EVENT_LEADERBOARD, "Leaderboard", Icons.Rounded.Leaderboard),
        EventsSidebarItem(Routes.PROFILE, "Profile", Icons.Rounded.Person),
    )

    val pulseAlpha =
        if (reduceMotion) {
            1f
        } else {
            val inf = rememberInfiniteTransition(label = "liveDot")
            inf.animateFloat(
                initialValue = 0.45f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse),
                label = "pulse",
            ).value
        }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val isDocked = maxWidth >= 840.dp
        if (isDocked) {
            Row(Modifier.fillMaxSize()) {
                EventsSidebarContent(
                    items = items,
                    currentRoute = currentRoute,
                    seasonSummary = seasonSummary,
                    activeEventCount = activeEventCount,
                    unclaimedRewardCount = unclaimedRewardCount,
                    pulseAlpha = pulseAlpha,
                    onNavigate = onNavigate,
                    modifier = Modifier.width(268.dp).fillMaxHeight(),
                )
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    content({}, true)
                }
            }
        } else {
            val drawerState = rememberDrawerState(DrawerValue.Closed)
            val scope = rememberCoroutineScope()
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = Color(0xFF0E0B18),
                        modifier = Modifier.width(292.dp).fillMaxHeight(),
                    ) {
                        EventsSidebarContent(
                            items = items,
                            currentRoute = currentRoute,
                            seasonSummary = seasonSummary,
                            activeEventCount = activeEventCount,
                            unclaimedRewardCount = unclaimedRewardCount,
                            pulseAlpha = pulseAlpha,
                            onNavigate = { route ->
                                scope.launch { drawerState.close() }
                                onNavigate(route)
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                },
            ) {
                content({ scope.launch { drawerState.open() } }, false)
            }
        }
    }
}

@Composable
private fun EventsSidebarContent(
    items: List<EventsSidebarItem>,
    currentRoute: String,
    seasonSummary: SeasonProgressSummary,
    activeEventCount: Int,
    unclaimedRewardCount: Int,
    pulseAlpha: Float,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0C0915), Color(0xFF141026), Color(0xFF0A0910)),
                ),
            )
            .border(1.dp, NfColors.Border)
            .padding(14.dp),
    ) {
        // Season Header Card
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF28194D), Color(0xFF17122B))))
                .border(1.dp, NfColors.ElectricPurple.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .padding(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NightfallEmblem(size = 34.dp)
                Column(Modifier.weight(1f)) {
                    Text(seasonSummary.season.title, style = nfDisplay(13), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(seasonSummary.season.subtitle, style = nfBody(10, color = NfColors.Lavender))
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(8.dp).alpha(pulseAlpha).clip(CircleShape).background(NfColors.Emerald))
                    Text("LIVE · $activeEventCount Active", style = nfBody(10, FontWeight.Bold, NfColors.Emerald))
                }
                if (unclaimedRewardCount > 0) {
                    Text(
                        "$unclaimedRewardCount Unclaimed",
                        style = nfBody(10, FontWeight.Bold, NfColors.Amber),
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(seasonSummary.countdownLabel(), style = nfBody(11, color = NfColors.TextSecondary))
        }

        Spacer(Modifier.height(14.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
            items(items, key = { it.route }) { item ->
                val active = currentRoute == item.route
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) NfColors.ElectricPurple.copy(alpha = 0.22f) else Color.Transparent)
                        .border(1.dp, if (active) NfColors.ElectricPurple.copy(alpha = 0.55f) else Color.Transparent, RoundedCornerShape(10.dp))
                        .clickable { onNavigate(item.route) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            item.icon,
                            contentDescription = item.label,
                            tint = if (active) NfColors.ElectricPurple else NfColors.TextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            item.label,
                            style = nfBody(13, if (active) FontWeight.Bold else FontWeight.Medium, if (active) NfColors.TextPrimary else NfColors.TextSecondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (item.liveCount > 0) {
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NfColors.Emerald.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Text("${item.liveCount}", style = nfBody(10, FontWeight.Bold, NfColors.Emerald))
                            }
                        }
                        if (item.unclaimedDot) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(NfColors.Amber))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EventsHeaderBar(
    title: String,
    subtitle: String,
    activeEventCount: Int,
    unclaimedRewardCount: Int,
    showSidebarButton: Boolean,
    onOpenSidebar: () -> Unit,
    onOpenChessPass: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(NfColors.Charcoal)
            .border(1.dp, NfColors.Border)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            if (showSidebarButton) {
                IconButton(
                    onClick = onOpenSidebar,
                    modifier = Modifier.semantics { contentDescription = "Open Events Navigation Sidebar ($activeEventCount active events)" },
                ) {
                    Icon(Icons.Rounded.Menu, contentDescription = "Events Sidebar", tint = NfColors.TextPrimary)
                }
            }
            Column(Modifier.padding(start = if (showSidebarButton) 2.dp else 6.dp)) {
                Text(title, style = nfDisplay(17), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = nfBody(11, color = NfColors.Lavender), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Row(
            Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(NfColors.ElectricPurple.copy(alpha = 0.2f))
                .border(1.dp, NfColors.ElectricPurple.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenChessPass)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(Icons.Rounded.MilitaryTech, contentDescription = null, tint = NfColors.Lavender, modifier = Modifier.size(16.dp))
            Text("Pass", style = nfBody(12, FontWeight.Bold, NfColors.TextPrimary))
            if (unclaimedRewardCount > 0) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(NfColors.Amber))
            }
        }
    }
}
