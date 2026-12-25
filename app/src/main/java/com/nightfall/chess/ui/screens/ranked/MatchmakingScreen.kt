package com.nightfall.chess.ui.screens.ranked

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nightfall.chess.core.customization.AvatarCatalog
import com.nightfall.chess.core.customization.ProfileBannerCatalog
import com.nightfall.chess.core.rating.DailyRewardEngine
import com.nightfall.chess.core.rating.EloCalculator
import com.nightfall.chess.core.rating.LeagueDef
import com.nightfall.chess.core.rating.LeagueEngine
import com.nightfall.chess.engine.MatchmakingEngine
import com.nightfall.chess.engine.RotatedOpponent
import com.nightfall.chess.ui.MatchLaunchConfig
import com.nightfall.chess.ui.NightfallViewModel
import com.nightfall.chess.ui.audio.SoundEvent
import com.nightfall.chess.ui.audio.SoundPlayer
import com.nightfall.chess.ui.theme.AvatarPortraitCanvas
import com.nightfall.chess.ui.theme.BannerArtworkCanvas
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTag
import com.nightfall.chess.ui.theme.nightfallBackground
import kotlinx.coroutines.delay
import java.time.LocalDate
import kotlin.random.Random

private enum class SearchPhase { SCANNING, LOCKED }

@Composable
fun MatchmakingScreen(
    vm: NightfallViewModel,
    onCancel: () -> Unit,
    onMatchReady: () -> Unit,
) {
    val ctx = LocalContext.current
    val profile by vm.profile.collectAsState()
    val settings by vm.settings.collectAsState()
    val games by vm.games.collectAsState()

    val preset = vm.pendingMatchmakingPreset
    val playerElo = LeagueEngine.ratingForCategory(profile, preset.category)
    val playerLeague = LeagueEngine.leagueFor(playerElo)
    val playerAvatar = AvatarCatalog.byId(profile?.avatarKey ?: "knight_violet")
    val playerBanner = ProfileBannerCatalog.byId(profile?.profileBackgroundId ?: "chess_vault")

    val trustedDay = DailyRewardEngine.trustedEpochDay(LocalDate.now().toEpochDay(), settings.highestSeenEpochDay)
    val pool = remember(playerElo, trustedDay) { MatchmakingEngine.dailyPool(playerElo, trustedDay) }
    val recentBotNames = remember(games) {
        games.take(3).map { if (it.playerIsWhite) it.blackName else it.whiteName }
    }
    val matchedOpponent = remember(pool, recentBotNames) {
        MatchmakingEngine.matchOpponent(playerElo, trustedDay, recentBotNames)
    }

    var phase by remember { mutableStateOf(SearchPhase.SCANNING) }
    var cycleIdx by remember { mutableIntStateOf(0) }
    var cancelled by remember { mutableStateOf(false) }

    val soundPlayer = remember { SoundPlayer(ctx.applicationContext) }

    fun launchIntoMatch() {
        if (cancelled) return
        val playerIsWhite = Random.nextBoolean()
        vm.pendingMatchConfig =
            MatchLaunchConfig(
                isTwoPlayer = false,
                bot = matchedOpponent.bot,
                playerIsWhite = playerIsWhite,
                timePreset = preset,
                rated = true,
                opponentAvatarId = matchedOpponent.avatar.id,
                opponentBannerId = matchedOpponent.banner.id,
            )
        onMatchReady()
    }

    LaunchedEffect(Unit) {
        // Cycle through daily pool opponents to show real calibrated search scan
        repeat(8) {
            if (cancelled) return@LaunchedEffect
            delay(200L)
            cycleIdx = (cycleIdx + 1) % pool.size
        }
        if (cancelled) return@LaunchedEffect
        phase = SearchPhase.LOCKED
        soundPlayer.play(SoundEvent.Castle, settings)
        delay(1450L)
        if (!cancelled) {
            launchIntoMatch()
        }
    }

    val infinite = rememberInfiniteTransition(label = "matchmaking_radar")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse",
    )
    val vsScale by animateFloatAsState(
        targetValue = if (phase == SearchPhase.LOCKED) 1f else 0.72f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "vs_scale",
    )

    val displayedOpponent = if (phase == SearchPhase.SCANNING) pool[cycleIdx] else matchedOpponent
    val gamesInCat = games.size
    val winEst = EloCalculator.update(playerElo, matchedOpponent.bot.rating, 1.0, gamesInCat)
    val lossEst = EloCalculator.update(playerElo, matchedOpponent.bot.rating, 0.0, gamesInCat)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nightfallBackground()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Animated radar backdrop
        if (!settings.reduceMotion) {
            Canvas(Modifier.fillMaxSize()) {
                val center = Offset(size.width * 0.5f, size.height * 0.45f)
                val maxR = size.minDimension * 0.62f
                listOf(0f, 0.33f, 0.66f).forEach { offset ->
                    val frac = (pulse + offset) % 1f
                    drawCircle(
                        color = NfColors.ElectricPurple.copy(alpha = (1f - frac) * 0.24f),
                        radius = maxR * frac,
                        center = center,
                        style = Stroke(width = 2.5f),
                    )
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NfColors.ElectricPurple.copy(alpha = 0.14f), Color.Transparent),
                        center = center,
                        radius = maxR * 0.75f,
                    ),
                    radius = maxR * 0.75f,
                    center = center,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NightfallTag("OFFLINE RANKED · ${preset.category.label.uppercase()} ${preset.label}", NfColors.ElectricPurple)
                Text(
                    text = if (phase == SearchPhase.SCANNING) "Scanning Pool..." else "Match Found!",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (phase == SearchPhase.LOCKED) NfColors.Emerald else NfColors.Lavender,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = if (phase == SearchPhase.SCANNING) "Finding Calibrated AI Opponent" else "Ranked Clash Ready",
                style = MaterialTheme.typography.headlineSmall,
                color = NfColors.TextPrimary,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = if (phase == SearchPhase.SCANNING) {
                    "Matching your ${playerElo} Elo against today's 24h AI pool"
                } else {
                    "Win +${winEst.delta} Elo  ·  Loss ${lossEst.delta} Elo  ·  Calibrated Stockfish Engine"
                },
                style = MaterialTheme.typography.bodySmall,
                color = NfColors.TextSecondary,
                textAlign = TextAlign.Center,
            )

            // Player Identity Card
            MatchmakingParticipantCard(
                label = "YOU",
                name = profile?.displayName ?: "Nightfall Player",
                subtitle = "Lv ${com.nightfall.chess.core.rating.AchievementEngine.levelForXp(profile?.xp ?: 0)} · Permanent Ranked Rating",
                elo = playerElo,
                league = playerLeague,
                banner = playerBanner,
                avatar = playerAvatar,
                highlightColor = NfColors.ElectricPurple,
            )

            // Animated VS Emblem
            Surface(
                modifier = Modifier
                    .size(58.dp)
                    .scale(vsScale),
                shape = CircleShape,
                color = if (phase == SearchPhase.LOCKED) NfColors.ElectricPurple else NfColors.SurfaceHigh,
                border = BorderStroke(2.dp, if (phase == SearchPhase.LOCKED) NfColors.Lavender else NfColors.Border),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "VS",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = if (phase == SearchPhase.LOCKED) Color.White else NfColors.TextSecondary,
                    )
                }
            }

            // Opponent Identity Card (cycles while scanning, locks with spring animation)
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + scaleIn(initialScale = 0.96f),
            ) {
                MatchmakingOpponentCard(
                    opponent = displayedOpponent,
                    locked = phase == SearchPhase.LOCKED,
                )
            }

            Spacer(Modifier.height(6.dp))

            if (phase == SearchPhase.LOCKED) {
                NightfallPrimaryButton(
                    text = "Enter Match Now",
                    onClick = { launchIntoMatch() },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            NightfallSecondaryButton(
                text = "Cancel Search",
                onClick = {
                    cancelled = true
                    onCancel()
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun MatchmakingParticipantCard(
    label: String,
    name: String,
    subtitle: String,
    elo: Int,
    league: LeagueDef,
    banner: com.nightfall.chess.core.customization.ProfileBannerDef,
    avatar: com.nightfall.chess.core.customization.AvatarProfileDef,
    highlightColor: Color,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = NfColors.Surface,
        border = BorderStroke(1.5.dp, highlightColor.copy(alpha = 0.65f)),
    ) {
        Box {
            BannerArtworkCanvas(banner, Modifier.fillMaxWidth().height(112.dp).alpha(0.38f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .border(2.5.dp, highlightColor, CircleShape),
                ) {
                    AvatarPortraitCanvas(avatar, Modifier.fillMaxSize())
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NightfallTag(label, highlightColor)
                        NightfallTag("${league.emblem} ${league.name}", Color(league.colorHex))
                    }
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = NfColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = NfColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$elo",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = NfColors.TextPrimary,
                    )
                    Text(
                        text = "ELO",
                        style = MaterialTheme.typography.labelSmall,
                        color = NfColors.TextMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchmakingOpponentCard(
    opponent: RotatedOpponent,
    locked: Boolean,
) {
    val borderColor = if (locked) Color(opponent.league.colorHex) else NfColors.Border
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (locked) 1f else 0.85f),
        shape = RoundedCornerShape(20.dp),
        color = NfColors.Surface,
        border = BorderStroke(if (locked) 2.dp else 1.dp, borderColor),
    ) {
        Box {
            BannerArtworkCanvas(opponent.banner, Modifier.fillMaxWidth().height(126.dp).alpha(if (locked) 0.45f else 0.25f))
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .border(2.5.dp, Color(opponent.league.colorHex), CircleShape),
                    ) {
                        AvatarPortraitCanvas(opponent.avatar, Modifier.fillMaxSize())
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            NightfallTag(opponent.difficultyTag, if (locked) NfColors.Amber else NfColors.TextMuted)
                            NightfallTag("${opponent.league.emblem} ${opponent.league.name}", Color(opponent.league.colorHex))
                        }
                        Text(
                            text = opponent.bot.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = NfColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${opponent.bot.playingStyle} · ${opponent.bot.preferredOpenings.firstOrNull().orEmpty()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NfColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${opponent.bot.rating}",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(opponent.league.colorHex),
                        )
                        Text("BOT ELO", style = MaterialTheme.typography.labelSmall, color = NfColors.TextMuted)
                    }
                }
                if (locked) {
                    Text(
                        text = opponent.bot.tagline,
                        style = MaterialTheme.typography.labelMedium,
                        color = NfColors.Lavender,
                    )
                }
            }
        }
    }
}
