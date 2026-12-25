package com.nightfall.chess.ui.screens.events

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nightfall.chess.core.customization.AvatarCatalog
import com.nightfall.chess.core.customization.ProfileBannerCatalog
import com.nightfall.chess.core.events.EventActivityStats
import com.nightfall.chess.core.events.EventMissionProgress
import com.nightfall.chess.core.events.EventStatus
import com.nightfall.chess.core.events.SeasonalEventsEngine
import com.nightfall.chess.ui.NightfallViewModel
import com.nightfall.chess.ui.theme.AvatarPortraitCanvas
import com.nightfall.chess.ui.theme.BannerArtworkCanvas
import com.nightfall.chess.ui.theme.BoardThemes
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTag
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.nightfallBackground
import kotlinx.coroutines.delay
import java.time.ZoneId
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun EventsScreen(
    vm: NightfallViewModel,
    onOpenDrawer: () -> Unit,
    onPlayRanked: () -> Unit,
) {
    val profile by vm.profile.collectAsState()
    val settings by vm.settings.collectAsState()
    val games by vm.games.collectAsState()
    val puzzles by vm.puzzleAttempts.collectAsState()
    val claimKeys by vm.claimKeys.collectAsState()

    val events = SeasonalEventsEngine.allEvents
    var selectedTab by remember { mutableIntStateOf(0) }
    val activeEvent = events[selectedTab.coerceIn(0, events.lastIndex)]

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val zone = ZoneId.systemDefault()
    val countdown = SeasonalEventsEngine.evaluateStatus(activeEvent, nowMs, settings.highestSeenTimestampMs, zone)
    val startMs = SeasonalEventsEngine.startMillis(activeEvent, zone)
    val endMs = SeasonalEventsEngine.endMillis(activeEvent, zone)

    val activityStats = remember(games, puzzles, startMs, endMs) {
        val windowGames = games.filter { it.playedAt in startMs..endMs }
        val wins = windowGames.count { (it.playerIsWhite && it.result == "1-0") || (!it.playerIsWhite && it.result == "0-1") }
        val upset = windowGames.any { g ->
            val won = (g.playerIsWhite && g.result == "1-0") || (!g.playerIsWhite && g.result == "0-1")
            val opp = if (g.playerIsWhite) g.blackElo else g.whiteElo
            val me = if (g.playerIsWhite) g.whiteElo else g.blackElo
            won && opp != null && me != null && opp > me
        }
        val rankedMoves = windowGames.filter { it.mode == "BOT_RANKED" }.sumOf { g ->
            val tokens = g.pgn.split(' ').count { tok -> tok.isNotBlank() && !tok.endsWith(".") && tok !in listOf("1-0", "0-1", "1/2-1/2", "*") }
            tokens
        }
        val solvedPuzzles = puzzles.count { it.attemptedAt in startMs..endMs && it.solvedClean }
        EventActivityStats(
            matchesInWindow = windowGames.size,
            winsInWindow = wins,
            puzzlesInWindow = solvedPuzzles,
            beatStrongerInWindow = upset,
            rankedMovesInWindow = rankedMoves,
        )
    }

    val missions = remember(activeEvent, activityStats, countdown, claimKeys) {
        SeasonalEventsEngine.progressFor(activeEvent, activityStats, countdown, claimKeys)
    }
    val completedCount = missions.count { it.complete }
    val eventProgress = completedCount.toFloat() / missions.size.coerceAtLeast(1)

    val featuredBanner = ProfileBannerCatalog.byId(activeEvent.featuredBannerId)
    val featuredAvatar = AvatarCatalog.byId(activeEvent.featuredAvatarId)
    val featuredBoard = BoardThemes.boardById(activeEvent.featuredBoardId)

    val infinite = rememberInfiniteTransition(label = "event_fx")
    val animPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4500, easing = LinearEasing), RepeatMode.Restart),
        label = "fx_phase",
    )

    val isChristmas = activeEvent.id == "xmas_2026"
    val primaryCol = Color(activeEvent.primaryHex)
    val secondaryCol = Color(activeEvent.secondaryHex)
    val accentCol = Color(activeEvent.accentHex)

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            NightfallTopBar(
                title = "Live Seasonal Events",
                subtitle = "Holiday Festival & New Year 2027",
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Rounded.Menu, "Menu", tint = NfColors.TextPrimary)
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .nightfallBackground()
                .padding(padding),
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = NfColors.Charcoal,
                contentColor = accentCol,
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("🎄 Christmas 2026", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("🎆 New Year 2027", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // 1. Seasonal Hero Card with Theme ParticleFX & Fixed Deadline Countdown
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = primaryCol,
                        border = BorderStroke(1.5.dp, accentCol.copy(alpha = 0.7f)),
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            BannerArtworkCanvas(featuredBanner, Modifier.fillMaxWidth().height(210.dp).alpha(0.32f))
                            if (!settings.reduceMotion && countdown.status != EventStatus.EXPIRED) {
                                Canvas(Modifier.matchParentSize()) {
                                    val rng = Random(if (isChristmas) 2026 else 2027)
                                    if (isChristmas) {
                                        // Falling snowflakes
                                        repeat(28) { i ->
                                            val x = rng.nextFloat() * size.width
                                            val speed = 0.55f + rng.nextFloat() * 0.7f
                                            val baseY = rng.nextFloat()
                                            val y = ((baseY + animPhase * speed) % 1f) * size.height
                                            drawCircle(
                                                color = Color.White.copy(alpha = 0.45f),
                                                radius = 2f + (i % 3) * 1.3f,
                                                center = Offset(x, y),
                                            )
                                        }
                                    } else {
                                        // Midnight fireworks sparkles
                                        val burstCenters = listOf(Offset(size.width * 0.22f, size.height * 0.28f), Offset(size.width * 0.78f, size.height * 0.34f))
                                        burstCenters.forEachIndexed { idx, c ->
                                            val localT = (animPhase + idx * 0.5f) % 1f
                                            repeat(12) { ray ->
                                                val ang = ray * (Math.PI * 2.0 / 12.0)
                                                val r = localT * 68f
                                                val px = c.x + (cos(ang) * r).toFloat()
                                                val py = c.y + (sin(ang) * r).toFloat()
                                                drawCircle(
                                                    color = accentCol.copy(alpha = (1f - localT) * 0.75f),
                                                    radius = 3.2f * (1f - localT * 0.4f),
                                                    center = Offset(px, py),
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)),
                                        ),
                                    )
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    NightfallTag(activeEvent.themeTag, accentCol)
                                    NightfallTag(
                                        text = when (countdown.status) {
                                            EventStatus.ACTIVE -> "LIVE NOW"
                                            EventStatus.UPCOMING -> "UPCOMING"
                                            EventStatus.EXPIRED -> "ARCHIVED"
                                        },
                                        color = when (countdown.status) {
                                            EventStatus.ACTIVE -> NfColors.Emerald
                                            EventStatus.UPCOMING -> NfColors.Cyan
                                            EventStatus.EXPIRED -> NfColors.TextMuted
                                        },
                                    )
                                }

                                Text(
                                    text = activeEvent.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                )
                                Text(
                                    text = activeEvent.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                )

                                // Deadline / Archived Strip
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = secondaryCol.copy(alpha = 0.78f),
                                    border = BorderStroke(1.dp, accentCol.copy(alpha = 0.5f)),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (countdown.status == EventStatus.EXPIRED) Icons.Rounded.Archive else Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            tint = accentCol,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = countdown.formatted(),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (countdown.status == EventStatus.EXPIRED) Color.White.copy(alpha = 0.75f) else accentCol,
                                            )
                                            Text(
                                                text = "Global Event Cutoff: Jan 4, 2027 · 23:59:59 Local Time",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.72f),
                                            )
                                        }
                                    }
                                }

                                // Overall Progress Bar
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Event Completion", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                                        Text("$completedCount / ${missions.size} Missions", style = MaterialTheme.typography.labelSmall, color = accentCol, fontWeight = FontWeight.Bold)
                                    }
                                    LinearProgressIndicator(
                                        progress = { eventProgress },
                                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                                        color = accentCol,
                                        trackColor = Color.Black.copy(alpha = 0.35f),
                                    )
                                }
                            }
                        }
                    }
                }

                // Archived Notice Card if Expired
                if (countdown.status == EventStatus.EXPIRED) {
                    item {
                        NightfallCard(highlighted = false) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Archived Event State", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NfColors.Amber)
                                Text(
                                    "This event concluded on January 4, 2027 at 23:59:59 local time. Progress remains archived here for your records, and unclaimed rewards are now closed.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NfColors.TextSecondary,
                                )
                            }
                        }
                    }
                }

                // 2. Event Cosmetics Showcase + One-Tap Equip
                item {
                    NightfallCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Event Featured Cosmetics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, accentCol, CircleShape),
                                ) {
                                    AvatarPortraitCanvas(featuredAvatar, Modifier.fillMaxSize())
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(featuredAvatar.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Banner: ${featuredBanner.name}", style = MaterialTheme.typography.bodySmall, color = NfColors.TextSecondary)
                                    Text("Board: ${featuredBoard.name}", style = MaterialTheme.typography.bodySmall, color = NfColors.TextSecondary)
                                }
                            }

                            val expired = countdown.status == EventStatus.EXPIRED
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                NightfallSecondaryButton(
                                    text = if (settings.boardThemeId == featuredBoard.id) "Board Active" else "Use Board",
                                    enabled = !expired,
                                    onClick = {
                                        vm.updateSettings { it.copy(boardThemeId = featuredBoard.id) }
                                        vm.showMessage("Applied board theme: ${featuredBoard.name}")
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                                NightfallSecondaryButton(
                                    text = "Equip Banner & Portrait",
                                    enabled = !expired,
                                    onClick = {
                                        val p = profile
                                        if (p != null) {
                                            vm.saveAvatar(featuredAvatar.id)
                                            vm.saveProfileCustomization(
                                                profileBackgroundId = featuredBanner.id,
                                                profileFrameId = p.profileFrameId,
                                                profileBadgeId = p.profileBadgeId,
                                                profileAccentHex = activeEvent.accentHex,
                                                profileLayout = p.profileLayout,
                                                profileEmojisCsv = p.profileEmojisCsv,
                                                customAvatarUri = "",
                                                favoriteTimeMode = p.favoriteTimeMode,
                                            )
                                        }
                                    },
                                    modifier = Modifier.weight(1.3f),
                                )
                            }
                        }
                    }
                }

                // 3. Missions List
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Event Missions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (countdown.status == EventStatus.ACTIVE) {
                            NightfallSecondaryButton(
                                text = "Play Matches",
                                onClick = onPlayRanked,
                                modifier = Modifier.width(126.dp),
                            )
                        }
                    }
                }

                items(missions, key = { it.mission.id }) { mProg ->
                    EventMissionCard(
                        progress = mProg,
                        accentCol = accentCol,
                        expired = countdown.status == EventStatus.EXPIRED,
                        onClaim = { vm.claimEventMission(mProg) },
                    )
                }
            }
        }
    }
}

@Composable
private fun EventMissionCard(
    progress: EventMissionProgress,
    accentCol: Color,
    expired: Boolean,
    onClaim: () -> Unit,
) {
    NightfallCard(highlighted = progress.claimableNow) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(progress.mission.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                val cosmeticSuffix = progress.mission.cosmeticLabel?.let { " · Reward: $it" }.orEmpty()
                Text(
                    "+${progress.mission.xpReward} Event EXP · +${progress.mission.coinReward} Coins$cosmeticSuffix",
                    style = MaterialTheme.typography.bodySmall,
                    color = accentCol,
                )
                LinearProgressIndicator(
                    progress = { (progress.progress.toFloat() / progress.mission.target.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = if (progress.complete) NfColors.Emerald else accentCol,
                    trackColor = NfColors.SurfaceHigh,
                )
            }

            when {
                progress.claimed -> NightfallTag("Claimed", NfColors.Emerald)
                expired -> NightfallPrimaryButton(
                    text = "Ended",
                    enabled = false,
                    onClick = {},
                    modifier = Modifier.width(92.dp),
                )
                progress.claimableNow -> NightfallPrimaryButton(
                    text = "Claim",
                    enabled = true,
                    onClick = onClaim,
                    modifier = Modifier.width(92.dp),
                )
                else -> NightfallTag("${progress.progress}/${progress.mission.target}", NfColors.TextMuted)
            }
        }
    }
}
