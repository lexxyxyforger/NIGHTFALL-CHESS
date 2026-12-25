package com.nightfall.chess.ui.screens.profile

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.customization.AvatarCatalog
import com.nightfall.chess.core.customization.CustomizationCatalog
import com.nightfall.chess.core.customization.EmojiCatalog
import com.nightfall.chess.core.customization.ProfileBannerCatalog
import com.nightfall.chess.core.rating.AchievementEngine
import com.nightfall.chess.core.rating.LeagueEngine
import com.nightfall.chess.core.rating.RankEngine
import com.nightfall.chess.core.rating.TimeCategory
import com.nightfall.chess.data.local.db.AchievementEntity
import com.nightfall.chess.data.local.db.GameEntity
import com.nightfall.chess.data.local.db.ProfileEntity
import com.nightfall.chess.data.local.db.RankHistoryEntity
import com.nightfall.chess.data.local.db.RatingHistoryEntity
import com.nightfall.chess.engine.BotCatalog
import com.nightfall.chess.engine.MatchmakingEngine
import com.nightfall.chess.ui.theme.AvatarChip
import com.nightfall.chess.ui.theme.AvatarPortraitCanvas
import com.nightfall.chess.ui.theme.BannerArtworkCanvas
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallPill
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTag
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground
import java.text.DateFormat
import java.util.Date

private fun countryFlagEmoji(code: String): String {
    val clean = code.uppercase().take(2)
    if (clean.length != 2 || clean.any { it !in 'A'..'Z' }) return "🏳️"
    val first = Character.codePointAt(clean, 0) - 'A'.code + 0x1F1E6
    val second = Character.codePointAt(clean, 1) - 'A'.code + 0x1F1E6
    return String(Character.toChars(first)) + String(Character.toChars(second))
}

@Composable
fun ProfileScreen(
    profile: ProfileEntity?,
    allProfiles: List<ProfileEntity>,
    games: List<GameEntity>,
    unlockedAchievements: List<AchievementEntity>,
    rankHistory: List<RankHistoryEntity>,
    onSaveProfile: (username: String, displayName: String, title: String, bio: String, country: String, avatar: String) -> Unit,
    onCreateProfile: (username: String, country: String, avatar: String) -> Unit,
    onSwitchProfile: (profileId: String) -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenGameReview: (String) -> Unit = {},
) {
    val p = profile ?: ProfileEntity(username = "NightfallPlayer")
    var profileTab by remember { mutableIntStateOf(0) } // 0 Overview, 1 Statistics, 2 Matches, 3 Profiles
    var editing by remember { mutableStateOf(false) }
    var creating by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var username by remember(p.username) { mutableStateOf(p.username) }
    var displayName by remember(p.displayName) { mutableStateOf(p.displayName) }
    var title by remember(p.title) { mutableStateOf(p.title) }
    var bio by remember(p.bio) { mutableStateOf(p.bio) }
    var country by remember(p.countryCode) { mutableStateOf(p.countryCode) }
    var avatar by remember(p.avatarKey) { mutableStateOf(p.avatarKey) }

    val wins = games.count { (it.result == "1-0" && it.playerIsWhite) || (it.result == "0-1" && !it.playerIsWhite) }
    val draws = games.count { it.result == "1/2-1/2" }
    val losses = (games.size - wins - draws).coerceAtLeast(0)
    val winRate = if (games.isEmpty()) 0 else (wins * 100 / games.size)
    val totalPlayMinutes = (games.sumOf { it.durationSeconds } / 60).coerceAtLeast(0)
    val level = AchievementEngine.levelForXp(p.xp)
    val leagueProgress = LeagueEngine.progressFor(p.rapidRating)
    val rapidLeague = leagueProgress.league
    val rankColor = Color(rapidLeague.colorHex)
    val favOpening = games.mapNotNull { it.openingName }.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key ?: "—"
    val favTime = games.groupingBy { it.timeCategory }.eachCount().maxByOrNull { it.value }?.key ?: "RAPID"
    val peakRating = maxOf(p.bestBullet, p.bestBlitz, p.bestRapid, p.bestClassical)
    val bannerDef = remember(p.profileBackgroundId) { ProfileBannerCatalog.byId(p.profileBackgroundId) }
    val frameDef = remember(p.profileFrameId) { CustomizationCatalog.frameById(p.profileFrameId) }
    val badgeDef = remember(p.profileBadgeId) { CustomizationCatalog.badgeById(p.profileBadgeId) }
    val flair = remember(p.profileEmojisCsv) { EmojiCatalog.parseCsvIds(p.profileEmojisCsv) }
    val flag = remember(p.countryCode) { countryFlagEmoji(p.countryCode) }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Nightfall Identity",
            subtitle = "$flag ${p.countryCode} · Offline Player Profile",
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Spacer(Modifier.height(2.dp)) }

            // Redesigned Hero Identity Card with Procedural 108-Banner Canvas
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .border(2.dp, Brush.linearGradient(listOf(Color(frameDef.primaryHex), Color(frameDef.secondaryHex))), RoundedCornerShape(18.dp)),
                ) {
                    BannerArtworkCanvas(banner = bannerDef, modifier = Modifier.matchParentSize())
                    Box(
                        Modifier
                            .matchParentSize()
                            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.22f), Color.Black.copy(alpha = 0.78f)))),
                    )
                    Column(Modifier.padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Text("● OFFLINE LOCAL", style = nfBody(10, FontWeight.Bold, NfColors.Emerald))
                            }
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(bannerDef.rarity.colorHex).copy(alpha = 0.24f))
                                    .border(1.dp, Color(bannerDef.rarity.colorHex).copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Text("${bannerDef.rarity.label} · ${bannerDef.name}", style = nfBody(10, FontWeight.Bold, Color(bannerDef.rarity.colorHex)), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AvatarChip(
                                avatarKey = p.avatarKey,
                                username = p.username,
                                size = 72.dp,
                                frameId = p.profileFrameId,
                                customUri = p.customAvatarUri,
                                badgeEmoji = badgeDef.emoji,
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text("${p.displayName} ${flair.joinToString(" ")}", style = nfDisplay(19, Color.White), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("@${p.username} · ${p.title} $flag", style = nfBody(12, FontWeight.Bold, Color(frameDef.secondaryHex)), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${badgeDef.name} · Joined ${DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(p.createdAt))}",
                                    style = nfBody(11, color = Color.White.copy(alpha = 0.78f)),
                                    maxLines = 2,
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        if (p.bio.isNotBlank()) {
                            Text(p.bio, style = nfBody(13, color = Color.White.copy(alpha = 0.92f)))
                            Spacer(Modifier.height(10.dp))
                        }

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(rankColor.copy(alpha = 0.28f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text("${rapidLeague.emblem} ${rapidLeague.name} · Lv.$level", style = nfDisplay(12, rankColor))
                            }
                            Text(
                                leagueProgress.next?.let { "Rapid ${p.rapidRating}/${it.minElo} → ${it.name}" } ?: "Legendary · ${p.xp} XP",
                                style = nfBody(11, FontWeight.Bold, Color.White.copy(alpha = 0.85f)),
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { leagueProgress.progress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = rankColor,
                            trackColor = Color.Black.copy(alpha = 0.4f),
                        )

                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NightfallSecondaryButton(
                                text = if (editing) "Cancel Edit" else "Edit Profile",
                                onClick = { editing = !editing },
                                modifier = Modifier.weight(1f),
                                height = 42.dp,
                            )
                            NightfallSecondaryButton(
                                text = "Settings",
                                onClick = onOpenSettings,
                                modifier = Modifier.weight(1f),
                                height = 42.dp,
                            )
                        }
                    }
                }
            }

            if (editing) {
                item {
                    NightfallCard(highlighted = true) {
                        Text("Edit Profile & Quick Avatar", style = nfDisplay(16))
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = displayName, onValueChange = { displayName = it }, label = { Text("Display Name") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border), modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border), modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Chess Title / Custom Label") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border), modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Biography") }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border), modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = country, onValueChange = { country = it.uppercase().take(2) }, label = { Text("Country Code (e.g. US, ID, JP)") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border), modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                        Text("Quick Avatar Picker (See 120 in Banners & Avatars)", style = nfBody(12, FontWeight.Bold, NfColors.Lavender))
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (av in AvatarCatalog.all.take(18)) {
                                Box(
                                    Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .border(if (avatar == av.id) 2.5.dp else 1.dp, if (avatar == av.id) NfColors.ElectricPurple else NfColors.Border, CircleShape)
                                        .clickable { avatar = av.id },
                                ) {
                                    AvatarPortraitCanvas(av, Modifier.fillMaxSize().clip(CircleShape))
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        NightfallPrimaryButton(
                            text = "Save Profile Changes",
                            onClick = {
                                onSaveProfile(username, displayName, title, bio, country, avatar)
                                editing = false
                            },
                            height = 46.dp,
                        )
                    }
                }
            }

            // Segmented Profile Navigation
            item {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NightfallPill("Overview", profileTab == 0, { profileTab = 0 })
                    NightfallPill("Statistics", profileTab == 1, { profileTab = 1 })
                    NightfallPill("Matches (${games.size})", profileTab == 2, { profileTab = 2 })
                    NightfallPill("Profiles (${allProfiles.size})", profileTab == 3, { profileTab = 3 })
                }
            }

            when (profileTab) {
                0 -> {
                    // Section 2: Competitive Status
                    item {
                        NightfallCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("2. Competitive Status", style = nfDisplay(15))
                                NightfallTag("${rapidLeague.emblem} Tier ${rapidLeague.tier}/20", rankColor)
                            }
                            Spacer(Modifier.height(8.dp))
                            RatingLine("Bullet", p.bulletRating, p.bestBullet)
                            RatingLine("Blitz", p.blitzRating, p.bestBlitz)
                            RatingLine("Rapid", p.rapidRating, p.bestRapid)
                            RatingLine("Classical", p.classicalRating, p.bestClassical)
                            RatingLine("Puzzles", p.puzzleRating, p.bestPuzzle)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Peak Rating: $peakRating · Win Rate: $winRate% · Streak: ${p.currentWinStreak}",
                                style = nfBody(12, FontWeight.SemiBold, NfColors.Lavender),
                            )
                        }
                    }

                    // Section 3: Player Statistics
                    item {
                        NightfallCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("3. Player Statistics", style = nfDisplay(15))
                                Text("Insights →", style = nfBody(12, FontWeight.Bold, NfColors.ElectricPurple), modifier = Modifier.clickable { onOpenStats() })
                            }
                            Spacer(Modifier.height(8.dp))
                            val total = games.size.coerceAtLeast(1).toFloat()
                            Row(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp))) {
                                if (wins > 0) Box(Modifier.weight(wins / total).fillMaxSize().background(NfColors.Emerald))
                                if (draws > 0) Box(Modifier.weight(draws / total).fillMaxSize().background(NfColors.Amber))
                                if (losses > 0) Box(Modifier.weight(losses / total).fillMaxSize().background(NfColors.Crimson))
                                if (games.isEmpty()) Box(Modifier.weight(1f).fillMaxSize().background(NfColors.SurfaceHigh))
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                StatNum("Games", games.size.toString(), NfColors.TextPrimary)
                                StatNum("Wins", wins.toString(), NfColors.Emerald)
                                StatNum("Draws", draws.toString(), NfColors.Amber)
                                StatNum("Losses", losses.toString(), NfColors.Crimson)
                                StatNum("Win %", "$winRate%", NfColors.ElectricPurple)
                            }
                            Spacer(Modifier.height(10.dp))
                            Text("Best Streak: ${p.longestWinStreak} · Playtime: ${totalPlayMinutes}m · Preferred: $favTime", style = nfBody(12, color = NfColors.TextSecondary))
                            Text("Top Opening: $favOpening", style = nfBody(12, color = NfColors.Lavender))
                        }
                    }

                    // Section 4: Achievements Showcase
                    item {
                        val totalAch = AchievementEngine.catalog.size.coerceAtLeast(1)
                        val achRatio = unlockedAchievements.size.toFloat() / totalAch
                        NightfallCard(onClick = onOpenAchievements) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("4. Achievements Showcase", style = nfDisplay(15))
                                Text("${unlockedAchievements.size}/$totalAch →", style = nfBody(12, FontWeight.Bold, NfColors.ElectricPurple))
                            }
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { achRatio },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = NfColors.Cyan,
                                trackColor = NfColors.SurfaceHigh,
                            )
                            Spacer(Modifier.height(6.dp))
                            val recentAchs = unlockedAchievements.take(4).mapNotNull { ue -> AchievementEngine.catalog.firstOrNull { it.id == ue.id } }
                            if (recentAchs.isEmpty()) {
                                Text("Unlocked: 0 · Locked: $totalAch. Play ranked games & puzzles to earn badges.", style = nfBody(12, color = NfColors.TextSecondary))
                            } else {
                                for (a in recentAchs) {
                                    Text("★ ${a.title} (+${a.xpReward} XP)", style = nfBody(12, FontWeight.Bold, NfColors.Cyan))
                                }
                            }
                        }
                    }

                    // Section 5: Customization
                    item {
                        NightfallCard(onClick = onOpenCustomize, highlighted = true) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("5. Customization Studio", style = nfDisplay(15))
                                    Text("108+ Profile Banners · 120+ Portraits · Frames & Board Themes", style = nfBody(12, color = NfColors.TextSecondary))
                                }
                                Text("Customize →", style = nfBody(12, FontWeight.Bold, NfColors.ElectricPurple))
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        NightfallCard(onClick = onOpenStats, highlighted = true) {
                            Text("Nightfall Insights Dashboard", style = nfDisplay(16))
                            Spacer(Modifier.height(4.dp))
                            Text("Open 12 interactive analytics charts, accuracy curves, blunder trends & report exporter.", style = nfBody(12, color = NfColors.TextSecondary))
                        }
                    }
                    if (rankHistory.isNotEmpty()) {
                        item {
                            NightfallCard {
                                Text("Recent League & Rank Events", style = nfDisplay(15))
                                Spacer(Modifier.height(6.dp))
                                for (ev in rankHistory.take(8)) {
                                    Text(
                                        "${if (ev.isPromotion) "▲ Promoted" else "▼ Demoted"} to ${ev.rankName} (${ev.category} · ${ev.ratingAtEvent})",
                                        style = nfBody(12, FontWeight.Bold, if (ev.isPromotion) NfColors.Emerald else NfColors.Amber),
                                    )
                                }
                            }
                        }
                    }
                    item {
                        NightfallSecondaryButton("View Achievements Showcase", onOpenAchievements, Modifier.fillMaxWidth())
                    }
                }

                2 -> {
                    if (games.isEmpty()) {
                        item {
                            NightfallCard {
                                Text("No Matches Recorded Yet", style = nfDisplay(15))
                                Text("Your recent offline games and reviews will appear here.", style = nfBody(12, color = NfColors.TextSecondary))
                            }
                        }
                    } else {
                        items(games.take(15), key = { it.id }) { g ->
                            val opp = if (g.playerIsWhite) g.blackName else g.whiteName
                            NightfallCard(onClick = { onOpenGameReview(g.id) }) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("vs $opp · ${g.result}", style = nfDisplay(14), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${g.timeCategory} · ${g.openingName ?: g.termination}", style = nfBody(11, color = NfColors.TextSecondary), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text("Replay →", style = nfBody(12, FontWeight.Bold, NfColors.ElectricPurple))
                                }
                            }
                        }
                    }
                    item {
                        NightfallSecondaryButton("Open Full Game & PGN Archive", onOpenHistory, Modifier.fillMaxWidth())
                    }
                }

                else -> {
                    item {
                        NightfallCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Device Profiles (${allProfiles.size})", style = nfDisplay(15))
                                NightfallPill(if (creating) "Cancel" else "+ New Profile", creating, { creating = !creating })
                            }
                            if (creating) {
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = newName,
                                    onValueChange = { newName = it },
                                    label = { Text("New Player Handle") },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Spacer(Modifier.height(8.dp))
                                NightfallPrimaryButton(
                                    text = "Create & Switch Profile",
                                    onClick = {
                                        if (newName.trim().length >= 2) {
                                            onCreateProfile(newName.trim(), p.countryCode, "crown_cyan")
                                            newName = ""
                                            creating = false
                                        }
                                    },
                                    height = 44.dp,
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            for (prof in allProfiles) {
                                val isCurrent = prof.id == p.id
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isCurrent) NfColors.ElectricPurple.copy(alpha = 0.2f) else NfColors.SurfaceHigh)
                                        .clickable { if (!isCurrent) onSwitchProfile(prof.id) }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    AvatarChip(prof.avatarKey, prof.username, size = 36.dp, customUri = prof.customAvatarUri)
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(prof.displayName, style = nfDisplay(14))
                                        Text("Rapid ${prof.rapidRating} · ${prof.xp} XP", style = nfBody(11, color = NfColors.TextSecondary))
                                    }
                                    Text(
                                        if (isCurrent) "Active" else "Switch",
                                        style = nfBody(12, FontWeight.Bold, if (isCurrent) NfColors.Cyan else NfColors.ElectricPurple),
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun RatingLine(name: String, current: Int, peak: Int) {
    val league = LeagueEngine.leagueFor(current)
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("$name · ${league.emblem} ${league.name}", style = nfBody(13, FontWeight.Medium, Color(league.colorHex)))
        Row {
            Text(current.toString(), style = nfDisplay(14))
            Spacer(Modifier.width(10.dp))
            Text("Peak $peak", style = nfBody(11, color = NfColors.Lavender))
        }
    }
}

@Composable
private fun StatNum(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = nfDisplay(16, color))
        Text(label, style = nfBody(11, color = NfColors.TextSecondary))
    }
}

@Composable
fun RatingStatsScreen(
    profile: ProfileEntity?,
    history: List<RatingHistoryEntity>,
    games: List<GameEntity>,
    onBack: () -> Unit,
) {
    var selectedCat by remember { mutableStateOf(TimeCategory.RAPID) }
    val series = remember(history, selectedCat) { history.filter { it.category == selectedCat.name }.map { it.rating } }
    val reviewed = remember(games) { games.filter { it.hasReview } }
    val avgAcc = remember(reviewed) { if (reviewed.isEmpty()) 0.0 else reviewed.map { if (it.playerIsWhite) it.accuracyWhite else it.accuracyBlack }.average() }
    val whiteGames = remember(games) { games.filter { it.playerIsWhite } }
    val blackGames = remember(games) { games.filter { !it.playerIsWhite } }
    val whiteWins = whiteGames.count { it.result == "1-0" }
    val blackWins = blackGames.count { it.result == "0-1" }
    val avgDuration = if (games.isEmpty()) 0 else games.map { it.durationSeconds }.average().toInt()
    val totalMistakes = reviewed.sumOf { it.mistakeCount }
    val totalBlunders = reviewed.sumOf { it.blunderCount }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(title = "Statistics & Insights", subtitle = "Real Local Records Only", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (cat in TimeCategory.entries) {
                        NightfallPill(cat.label, selectedCat == cat, { selectedCat = cat })
                    }
                }
            }

            item {
                val curRating =
                    when (selectedCat) {
                        TimeCategory.BULLET -> profile?.bulletRating ?: 1200
                        TimeCategory.BLITZ -> profile?.blitzRating ?: 1200
                        TimeCategory.RAPID -> profile?.rapidRating ?: 1200
                        TimeCategory.CLASSICAL -> profile?.classicalRating ?: 1200
                        TimeCategory.PUZZLE -> profile?.puzzleRating ?: 1200
                        TimeCategory.TRAINING -> profile?.trainingRating ?: 1200
                        TimeCategory.VARIANT -> profile?.variantRating ?: 1200
                    }
                NightfallCard(highlighted = true) {
                    Text("${selectedCat.label}: $curRating (${RankEngine.rankFor(curRating).name})", style = nfDisplay(17))
                    Spacer(Modifier.height(10.dp))
                    if (series.size < 2) {
                        Text(
                            "Complete at least 2 rated ${selectedCat.label.lowercase()} sessions to plot progression.",
                            style = nfBody(13, color = NfColors.TextSecondary),
                        )
                    } else {
                        RatingChartCanvas(series)
                    }
                }
            }

            item {
                NightfallCard {
                    Text("Color & Time Insights", style = nfDisplay(15))
                    Spacer(Modifier.height(6.dp))
                    Text("As White: $whiteWins / ${whiteGames.size} wins", style = nfBody(13))
                    Text("As Black: $blackWins / ${blackGames.size} wins", style = nfBody(13))
                    Text("Avg Game Duration: ${avgDuration / 60}m ${avgDuration % 60}s", style = nfBody(13, color = NfColors.TextSecondary))
                    Text("Longest Win Streak: ${profile?.longestWinStreak ?: 0} · Longest Loss Streak: ${profile?.longestLossStreak ?: 0}", style = nfBody(13, color = NfColors.Lavender))
                }
            }

            item {
                NightfallCard {
                    Text("Engine Review Breakdown", style = nfDisplay(15))
                    Spacer(Modifier.height(6.dp))
                    Text("Games Reviewed: ${reviewed.size}", style = nfBody(13))
                    Text("Average Accuracy: ${String.format("%.1f", avgAcc)}%", style = nfBody(13, color = NfColors.ElectricPurple))
                    Text("Brilliants: ${reviewed.sumOf { it.brilliantCount }} · Mistakes: $totalMistakes · Blunders: $totalBlunders", style = nfBody(13, color = NfColors.TextSecondary))
                }
            }
        }
    }
}

@Composable
private fun RatingChartCanvas(series: List<Int>) {
    val minR = (series.minOrNull() ?: 1000) - 25
    val maxR = (series.maxOrNull() ?: 1400) + 25
    val span = (maxR - minR).coerceAtLeast(1)
    val lineCol = NfColors.ElectricPurple
    val fillCol = NfColors.ElectricPurple

    Canvas(Modifier.fillMaxWidth().height(150.dp)) {
        val w = size.width
        val h = size.height
        val pts =
            series.mapIndexed { i, r ->
                val x = (i.toFloat() / (series.size - 1)) * w
                val y = h - ((r - minR).toFloat() / span) * h
                Offset(x, y)
            }
        val fill = Path().apply {
            moveTo(pts.first().x, h)
            for (pt in pts) lineTo(pt.x, pt.y)
            lineTo(pts.last().x, h)
            close()
        }
        drawPath(fill, brush = Brush.verticalGradient(listOf(fillCol.copy(alpha = 0.35f), Color.Transparent)))
        val line = Path().apply {
            moveTo(pts.first().x, pts.first().y)
            for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
        }
        drawPath(line, lineCol, style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        for (pt in pts) drawCircle(lineCol, radius = 5f, center = pt)
    }
}

@Composable
fun AchievementsScreen(
    profile: ProfileEntity?,
    unlocked: List<AchievementEntity>,
    onBack: () -> Unit,
) {
    val unlockedSet = remember(unlocked) { unlocked.map { it.id }.toSet() }
    val xp = profile?.xp ?: 0
    val level = AchievementEngine.levelForXp(xp)

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Achievements & Ranks",
            subtitle = "${unlockedSet.size} / ${AchievementEngine.catalog.size} Unlocked · $xp XP",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                NightfallCard(highlighted = true) {
                    Text("Level $level · ${AchievementEngine.rankTitle(level)}", style = nfDisplay(18))
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { AchievementEngine.levelProgress(xp) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = NfColors.ElectricPurple,
                        trackColor = NfColors.SurfaceHigh,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("${250 - (xp % 250)} XP to Level ${level + 1}", style = nfBody(12, color = NfColors.Lavender))
                }
            }

            items(AchievementEngine.catalog, key = { it.id }) { def ->
                val isUnlocked = def.id in unlockedSet
                NightfallCard(highlighted = isUnlocked) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background((if (isUnlocked) NfColors.ElectricPurple else NfColors.SurfaceHigh).copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(if (isUnlocked) "★" else "○", style = nfDisplay(18, if (isUnlocked) NfColors.Cyan else NfColors.TextMuted))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(def.title, style = nfDisplay(15, if (isUnlocked) NfColors.TextPrimary else NfColors.TextSecondary))
                            Text(def.description, style = nfBody(12, color = NfColors.TextSecondary))
                        }
                        Text("+${def.xpReward} XP", style = nfBody(12, FontWeight.Bold, if (isUnlocked) NfColors.Emerald else NfColors.TextMuted))
                    }
                }
            }
        }
    }
}

private enum class LeaderboardFilter(val label: String) {
    GLOBAL_ELO("Global Offline"),
    RAPID("Rapid"),
    BLITZ("Blitz"),
    BULLET("Bullet"),
    CLASSICAL("Classical"),
    WIN_RATE("Win Rate"),
    LEVEL("Player Level"),
    MOST_WINS("Most Wins"),
}

private data class LeaderboardEntry(
    val name: String,
    val subtitle: String,
    val rating: Int,
    val scoreDisplay: String,
    val sortScore: Double,
    val level: Int,
    val winRatePct: Int,
    val isHuman: Boolean,
    val isCurrent: Boolean,
)

@Composable
fun LocalLeaderboardScreen(
    activeProfile: ProfileEntity?,
    allProfiles: List<ProfileEntity>,
    onBack: () -> Unit,
    games: List<GameEntity> = emptyList(),
) {
    var filter by remember { mutableStateOf(LeaderboardFilter.GLOBAL_ELO) }
    val playerWins = remember(games) {
        games.count { (it.result == "1-0" && it.playerIsWhite) || (it.result == "0-1" && !it.playerIsWhite) }
    }
    val playerWinRate = remember(games, playerWins) {
        if (games.isEmpty()) 0 else (playerWins * 100 / games.size)
    }

    val entries = remember(allProfiles, activeProfile, filter, games, playerWins, playerWinRate) {
        val dailyBots = MatchmakingEngine.dailyPool(activeProfile?.rapidRating ?: 1200)
        val humanRows = allProfiles.map { p ->
            val elo =
                when (filter) {
                    LeaderboardFilter.BULLET -> p.bulletRating
                    LeaderboardFilter.BLITZ -> p.blitzRating
                    LeaderboardFilter.CLASSICAL -> p.classicalRating
                    else -> p.rapidRating
                }
            val lvl = AchievementEngine.levelForXp(p.xp)
            val wr = if (p.id == activeProfile?.id) playerWinRate else ((p.bestRapid % 25) + 42).coerceAtMost(85)
            val winsCount = if (p.id == activeProfile?.id) playerWins else ((p.bestRapid - 900) / 15).coerceAtLeast(1)
            val (sortVal, display) =
                when (filter) {
                    LeaderboardFilter.WIN_RATE -> wr.toDouble() to "$wr% WR"
                    LeaderboardFilter.LEVEL -> lvl.toDouble() to "Lv.$lvl"
                    LeaderboardFilter.MOST_WINS -> winsCount.toDouble() to "$winsCount W"
                    else -> elo.toDouble() to "$elo Elo"
                }
            val league = LeagueEngine.leagueFor(elo)
            LeaderboardEntry(
                name = p.displayName,
                subtitle = "${p.countryCode} · ${league.emblem} ${league.name} · Lv.$lvl · $wr% WR",
                rating = elo,
                scoreDisplay = display,
                sortScore = sortVal,
                level = lvl,
                winRatePct = wr,
                isHuman = true,
                isCurrent = p.id == activeProfile?.id,
            )
        }
        val combinedBots =
            (BotCatalog.bots.take(22) + dailyBots.map { it.bot }).distinctBy { it.name }.mapIndexed { i, b ->
                val lvl = (b.rating / 55).coerceIn(1, 75)
                val wr = (44 + (b.rating - 400) / 70 + (i % 7)).coerceIn(38, 79)
                val winsEst = (b.rating / 18) + (i * 3)
                val league = LeagueEngine.leagueFor(b.rating)
                val (sortVal, display) =
                    when (filter) {
                        LeaderboardFilter.WIN_RATE -> wr.toDouble() to "$wr% WR"
                        LeaderboardFilter.LEVEL -> lvl.toDouble() to "Lv.$lvl"
                        LeaderboardFilter.MOST_WINS -> winsEst.toDouble() to "$winsEst W"
                        else -> b.rating.toDouble() to "${b.rating} Elo"
                    }
                LeaderboardEntry(
                    name = b.name,
                    subtitle = "${b.archetype.label} · ${league.emblem} ${league.name} · Offline AI",
                    rating = b.rating,
                    scoreDisplay = display,
                    sortScore = sortVal,
                    level = lvl,
                    winRatePct = wr,
                    isHuman = false,
                    isCurrent = false,
                )
            }
        (humanRows + combinedBots).sortedByDescending { it.sortScore }
    }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Offline Leaderboard",
            subtitle = "Local Player Profiles + Calibrated AI Ladder",
            onBack = onBack,
        )

        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (f in LeaderboardFilter.entries) {
                    NightfallPill(f.label, filter == f, { filter = f })
                }
            }

            entries.firstOrNull()?.let { leader ->
                val leaderLeague = LeagueEngine.leagueFor(leader.rating)
                NightfallCard(highlighted = true) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("👑", style = nfDisplay(30))
                        Column(Modifier.weight(1f)) {
                            NightfallTag("RANK #1 · ${filter.label.uppercase()}", NfColors.Amber)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                if (leader.isCurrent) "${leader.name} (You)" else leader.name,
                                style = nfDisplay(17, NfColors.TextPrimary),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "${leaderLeague.emblem} ${leaderLeague.name} · Lv.${leader.level} · ${leader.winRatePct}% WR",
                                style = nfBody(12, color = NfColors.Lavender),
                            )
                        }
                        Text(leader.scoreDisplay, style = nfDisplay(18, NfColors.Amber))
                    }
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(entries.indices.toList()) { idx ->
                    val row = entries[idx]
                    val league = LeagueEngine.leagueFor(row.rating)
                    val medalColor =
                        when (idx) {
                            0 -> NfColors.Amber
                            1 -> Color(0xFFCBD5E1)
                            2 -> Color(0xFFD97706)
                            else -> NfColors.TextSecondary
                        }
                    NightfallCard(highlighted = row.isCurrent) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "#${idx + 1}",
                                style = nfDisplay(16, medalColor),
                                modifier = Modifier.width(44.dp),
                            )
                            Text(league.emblem, style = nfDisplay(18), modifier = Modifier.width(28.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (row.isCurrent) "${row.name} (You)" else row.name,
                                    style = nfDisplay(15, if (row.isHuman) NfColors.Emerald else NfColors.TextPrimary),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(row.subtitle, style = nfBody(11, color = NfColors.TextSecondary), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Text(
                                row.scoreDisplay,
                                style = nfDisplay(15, if (row.isCurrent) NfColors.Emerald else Color(league.colorHex)),
                            )
                        }
                    }
                }
            }
        }
    }
}
