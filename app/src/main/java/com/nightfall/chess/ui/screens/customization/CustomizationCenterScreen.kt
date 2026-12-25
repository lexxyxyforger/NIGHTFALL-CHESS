package com.nightfall.chess.ui.screens.customization

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.customization.AvatarCatalog
import com.nightfall.chess.core.customization.AvatarCategory
import com.nightfall.chess.core.customization.BannerCategory
import com.nightfall.chess.core.customization.CoordinateStyle
import com.nightfall.chess.core.customization.CustomizationCatalog
import com.nightfall.chess.core.customization.EmojiCatalog
import com.nightfall.chess.core.customization.EmojiCategory
import com.nightfall.chess.core.customization.LegalIndicatorStyle
import com.nightfall.chess.core.customization.ProfileBannerCatalog
import com.nightfall.chess.core.customization.ProfileLayoutMode
import com.nightfall.chess.core.customization.VictoryAnimationStyle
import com.nightfall.chess.data.local.db.ProfileEntity
import com.nightfall.chess.data.local.prefs.ThemeMode
import com.nightfall.chess.data.local.prefs.UserSettings
import com.nightfall.chess.engine.BotCatalog
import com.nightfall.chess.ui.audio.SoundPlayer
import com.nightfall.chess.ui.board.ChessBoard
import com.nightfall.chess.ui.theme.AvatarChip
import com.nightfall.chess.ui.theme.AvatarPortraitCanvas
import com.nightfall.chess.ui.theme.BannerArtworkCanvas
import com.nightfall.chess.ui.theme.BoardThemes
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallPill
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizationCenterScreen(
    profile: ProfileEntity?,
    settings: UserSettings,
    soundPlayer: SoundPlayer,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onSaveProfileCustom: (
        profileBackgroundId: String,
        profileFrameId: String,
        profileBadgeId: String,
        profileAccentHex: Long,
        profileLayout: String,
        profileEmojisCsv: String,
        customAvatarUri: String,
        favoriteTimeMode: String,
    ) -> Unit,
    onSaveAvatar: (String) -> Unit = {},
    onNotify: (String) -> Unit,
    onBack: () -> Unit,
) {
    val p = profile ?: ProfileEntity(username = "NightfallPlayer")
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) } // 0 Identity Look, 1 Banners (108), 2 Avatars (120), 3 Emojis, 4 Board & Pieces, 5 Effects & Imports

    var avatarId by remember(p.avatarKey) { mutableStateOf(p.avatarKey) }
    var bgId by remember(p.profileBackgroundId) { mutableStateOf(p.profileBackgroundId) }
    var frameId by remember(p.profileFrameId) { mutableStateOf(p.profileFrameId) }
    var badgeId by remember(p.profileBadgeId) { mutableStateOf(p.profileBadgeId) }
    var layoutMode by remember(p.profileLayout) { mutableStateOf(p.profileLayout) }
    var flairCsv by remember(p.profileEmojisCsv) { mutableStateOf(p.profileEmojisCsv) }
    var customUri by remember(p.customAvatarUri) { mutableStateOf(p.customAvatarUri) }
    var favTimeMode by remember(p.favoriteTimeMode) { mutableStateOf(p.favoriteTimeMode) }

    var bannerQuery by remember { mutableStateOf("") }
    var bannerCategory by remember { mutableStateOf<BannerCategory?>(null) }
    var avatarQuery by remember { mutableStateOf("") }
    var avatarCategory by remember { mutableStateOf<AvatarCategory?>(null) }

    var emojiCategoryFilter by remember { mutableStateOf<EmojiCategory?>(null) }
    var customEmojiText by remember { mutableStateOf("") }
    var previewBurstEmoji by remember { mutableStateOf<String?>(null) }
    var showBotImportDialog by remember { mutableStateOf(false) }
    var importBotJson by remember { mutableStateOf("") }

    val imagePicker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                customUri = uri.toString()
                onSaveProfileCustom(bgId, frameId, badgeId, settings.accentColorHex, layoutMode, flairCsv, customUri, favTimeMode)
                onNotify("Custom profile image selected")
            }
        }

    val burstScale = remember { Animatable(0.8f) }
    LaunchedEffect(previewBurstEmoji) {
        if (previewBurstEmoji != null) {
            burstScale.snapTo(0.4f)
            burstScale.animateTo(1.35f, spring(dampingRatio = 0.4f, stiffness = 420f))
            burstScale.animateTo(1f, spring())
        }
    }

    val favSet = remember(settings.favoriteEmojiIdsCsv) { EmojiCatalog.parseCsvIds(settings.favoriteEmojiIdsCsv).toSet() }
    val flairList = remember(flairCsv) { EmojiCatalog.parseCsvIds(flairCsv) }
    val filteredBanners = remember(bannerQuery, bannerCategory) { ProfileBannerCatalog.search(bannerQuery, bannerCategory) }
    val activeBanner = remember(bgId) { ProfileBannerCatalog.byId(bgId) }
    val filteredAvatars = remember(avatarQuery, avatarCategory) { AvatarCatalog.search(avatarQuery, avatarCategory) }
    val activeAvatar = remember(avatarId) { AvatarCatalog.byId(avatarId) }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Customization Center",
            subtitle = "All Profiles, Emojis, Boards & Anime Sets 100% Free",
            onBack = onBack,
        )

        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NightfallPill("Identity Look", tab == 0, { tab = 0 })
            NightfallPill("Banners (${ProfileBannerCatalog.all.size})", tab == 1, { tab = 1 })
            NightfallPill("Avatars (${AvatarCatalog.all.size})", tab == 2, { tab = 2 })
            NightfallPill("Emojis", tab == 3, { tab = 3 })
            NightfallPill("Board & Pieces", tab == 4, { tab = 4 })
            NightfallPill("Effects & Imports", tab == 5, { tab = 5 })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (tab == 0) {
                item {
                    val bannerDef = remember(bgId) { ProfileBannerCatalog.byId(bgId) }
                    val frameDef = CustomizationCatalog.frameById(frameId)
                    val badgeDef = CustomizationCatalog.badgeById(badgeId)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(2.dp, Brush.linearGradient(listOf(Color(frameDef.primaryHex), Color(frameDef.secondaryHex))), RoundedCornerShape(16.dp)),
                    ) {
                        BannerArtworkCanvas(banner = bannerDef, modifier = Modifier.matchParentSize())
                        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.15f), Color.Black.copy(alpha = 0.62f)))))
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AvatarChip(
                                    avatarKey = avatarId,
                                    username = p.username,
                                    size = 64.dp,
                                    frameId = frameId,
                                    customUri = customUri,
                                    badgeEmoji = badgeDef.emoji,
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("${frameDef.cornerGlyph} ${p.displayName}", style = nfDisplay(18, Color.White))
                                    Text("@${p.username} · ${badgeDef.name} · $favTimeMode", style = nfBody(12, FontWeight.Bold, Color(frameDef.secondaryHex)))
                                    Text("Banner: ${bannerDef.name}", style = nfBody(11, color = Color.White.copy(alpha = 0.8f)))
                                    if (flairList.isNotEmpty()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(flairList.joinToString(" "), style = nfBody(16))
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                NightfallSecondaryButton("Browse Banners", { tab = 1 }, Modifier.weight(1f))
                                NightfallSecondaryButton("Browse Avatars", { tab = 2 }, Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                NightfallSecondaryButton("Upload Photo", { imagePicker.launch(arrayOf("image/*")) }, Modifier.weight(1f))
                                if (customUri.isNotBlank()) {
                                    NightfallSecondaryButton("Use Gallery Avatar", {
                                        customUri = ""
                                        onSaveProfileCustom(bgId, frameId, badgeId, settings.accentColorHex, layoutMode, flairCsv, "", favTimeMode)
                                    }, Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                item {
                    NightfallCard {
                        Text("Featured Banners", style = nfDisplay(15))
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ProfileBannerCatalog.all.take(12), key = { it.id }) { bg ->
                                val on = bg.id == bgId
                                Box(
                                    Modifier
                                        .width(136.dp)
                                        .height(64.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(if (on) 2.5.dp else 1.dp, if (on) NfColors.ElectricPurple else NfColors.Border, RoundedCornerShape(12.dp))
                                        .clickable { bgId = bg.id },
                                ) {
                                    BannerArtworkCanvas(bg, Modifier.fillMaxSize())
                                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.28f)))
                                    Text(
                                        bg.name,
                                        style = nfBody(11, FontWeight.Bold, Color.White),
                                        maxLines = 2,
                                        modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Profile Frame", style = nfDisplay(15))
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CustomizationCatalog.frames, key = { it.id }) { fr ->
                                NightfallPill("${fr.cornerGlyph} ${fr.name}", frameId == fr.id, { frameId = fr.id })
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Profile Badge", style = nfDisplay(15))
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CustomizationCatalog.badges, key = { it.id }) { bd ->
                                NightfallPill("${bd.emoji} ${bd.name}", badgeId == bd.id, { badgeId = bd.id })
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Profile Layout & Favorite Mode", style = nfDisplay(15))
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (lm in ProfileLayoutMode.entries) {
                                NightfallPill(lm.label.substringBefore(" "), layoutMode == lm.name, { layoutMode = lm.name }, Modifier.weight(1f))
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (tc in listOf("BULLET", "BLITZ", "RAPID", "CLASSICAL", "PUZZLE")) {
                                NightfallPill(tc.lowercase().replaceFirstChar { it.uppercase() }, favTimeMode == tc, { favTimeMode = tc })
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("App & Profile Accent Color", style = nfDisplay(15))
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CustomizationCatalog.accents, key = { it.id }) { ac ->
                                val on = settings.accentColorHex == ac.primaryHex
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(ac.primaryHex).copy(alpha = if (on) 0.9f else 0.25f))
                                        .border(1.5.dp, Color(ac.primaryHex), RoundedCornerShape(10.dp))
                                        .clickable { onUpdateSettings { it.copy(accentColorHex = ac.primaryHex) } }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                ) {
                                    Text(ac.name, style = nfBody(12, FontWeight.Bold, if (on) Color.White else NfColors.TextPrimary))
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        NightfallPrimaryButton(
                            text = "Save Profile Customization",
                            onClick = {
                                onSaveProfileCustom(bgId, frameId, badgeId, settings.accentColorHex, layoutMode, flairCsv, customUri, favTimeMode)
                            },
                            height = 46.dp,
                        )
                    }
                }
            }

            if (tab == 1) {
                item {
                    val frameDef = CustomizationCatalog.frameById(frameId)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(2.dp, Color(frameDef.primaryHex), RoundedCornerShape(16.dp)),
                    ) {
                        BannerArtworkCanvas(activeBanner, Modifier.fillMaxSize())
                        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)))))
                        Row(
                            Modifier.align(Alignment.BottomStart).padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AvatarChip(avatarId, p.username, size = 48.dp, frameId = frameId, customUri = customUri)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(activeBanner.name, style = nfDisplay(16, Color.White))
                                Text("${activeBanner.category.label} · Active Preview", style = nfBody(12, FontWeight.Bold, Color(activeBanner.accentHex)))
                            }
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = bannerQuery,
                        onValueChange = { bannerQuery = it },
                        label = { Text("Search ${ProfileBannerCatalog.all.size} Original Banners") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item { NightfallPill("All (${ProfileBannerCatalog.all.size})", bannerCategory == null, { bannerCategory = null }) }
                        items(BannerCategory.entries) { cat ->
                            NightfallPill(cat.label, bannerCategory == cat, { bannerCategory = cat })
                        }
                    }
                }
                val rows = filteredBanners.chunked(2)
                items(rows.size) { rowIdx ->
                    val pair = rows[rowIdx]
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (b in pair) {
                            val selected = b.id == bgId
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(92.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(if (selected) 2.5.dp else 1.dp, if (selected) NfColors.ElectricPurple else NfColors.Border, RoundedCornerShape(12.dp))
                                    .clickable {
                                        bgId = b.id
                                        onSaveProfileCustom(b.id, frameId, badgeId, settings.accentColorHex, layoutMode, flairCsv, customUri, favTimeMode)
                                    },
                            ) {
                                BannerArtworkCanvas(b, Modifier.fillMaxSize())
                                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)))))
                                Column(Modifier.align(Alignment.BottomStart).padding(8.dp)) {
                                    Text(b.name, style = nfBody(11, FontWeight.Bold, Color.White), maxLines = 2)
                                    Text("${b.rarity.label} · ${b.category.label}", style = nfBody(9, FontWeight.Bold, Color(b.rarity.colorHex)))
                                }
                                if (selected) {
                                    Box(
                                        Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .clip(CircleShape)
                                            .background(NfColors.ElectricPurple)
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                    ) {
                                        Text("✓", style = nfBody(10, FontWeight.Bold, Color.White))
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            if (tab == 2) {
                item {
                    NightfallCard(highlighted = true) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AvatarChip(
                                avatarKey = avatarId,
                                username = p.username,
                                size = 76.dp,
                                frameId = frameId,
                                customUri = customUri,
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(if (customUri.isNotBlank()) "Custom Uploaded Photo" else activeAvatar.name, style = nfDisplay(16))
                                Text(activeAvatar.category.label, style = nfBody(12, FontWeight.Bold, NfColors.ElectricPurple))
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    NightfallSecondaryButton("Upload Custom", { imagePicker.launch(arrayOf("image/*")) }, Modifier.weight(1f), height = 38.dp)
                                    if (customUri.isNotBlank()) {
                                        NightfallSecondaryButton("Clear", {
                                            customUri = ""
                                            onSaveProfileCustom(bgId, frameId, badgeId, settings.accentColorHex, layoutMode, flairCsv, "", favTimeMode)
                                        }, height = 38.dp)
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = avatarQuery,
                        onValueChange = { avatarQuery = it },
                        label = { Text("Search ${AvatarCatalog.all.size} Avatars") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item { NightfallPill("All (${AvatarCatalog.all.size})", avatarCategory == null, { avatarCategory = null }) }
                        items(AvatarCategory.entries) { cat ->
                            NightfallPill(cat.label, avatarCategory == cat, { avatarCategory = cat })
                        }
                    }
                }
                val avatarRows = filteredAvatars.chunked(3)
                items(avatarRows.size) { rowIdx ->
                    val trio = avatarRows[rowIdx]
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (av in trio) {
                            val selected = av.id == avatarId && customUri.isBlank()
                            Column(
                                Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) NfColors.ElectricPurple.copy(alpha = 0.22f) else NfColors.Surface)
                                    .border(if (selected) 2.dp else 1.dp, if (selected) NfColors.ElectricPurple else NfColors.Border, RoundedCornerShape(14.dp))
                                    .clickable {
                                        avatarId = av.id
                                        if (customUri.isNotBlank()) {
                                            customUri = ""
                                            onSaveProfileCustom(bgId, frameId, badgeId, settings.accentColorHex, layoutMode, flairCsv, "", favTimeMode)
                                        }
                                        onSaveAvatar(av.id)
                                    }
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                AvatarPortraitCanvas(
                                    avatar = av,
                                    modifier = Modifier.size(64.dp).clip(CircleShape).border(1.5.dp, Color(av.accentHex), CircleShape),
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    av.name,
                                    style = nfBody(11, FontWeight.Bold, if (selected) NfColors.ElectricPurple else NfColors.TextPrimary),
                                    maxLines = 2,
                                )
                            }
                        }
                        repeat(3 - trio.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }

            if (tab == 3) {
                item {
                    NightfallCard(highlighted = true) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("Profile Flair & Reaction Studio", style = nfDisplay(16))
                                Text("Selected Flair: ${flairList.ifEmpty { listOf("None") }.joinToString(" ")}", style = nfBody(13, color = NfColors.Lavender))
                            }
                            previewBurstEmoji?.let { g ->
                                Text(g, style = nfDisplay(28), modifier = Modifier.scale(burstScale.value))
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = customEmojiText,
                                onValueChange = { customEmojiText = it.take(4) },
                                label = { Text("Add Custom Unicode Emoji") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border),
                                modifier = Modifier.weight(1f),
                            )
                            NightfallSecondaryButton("Add", {
                                val trimmed = customEmojiText.trim()
                                if (trimmed.isNotBlank()) {
                                    val updated = (flairList + trimmed).distinct().takeLast(6)
                                    flairCsv = EmojiCatalog.serializeCsv(updated)
                                    customEmojiText = ""
                                    onSaveProfileCustom(bgId, frameId, badgeId, settings.accentColorHex, layoutMode, flairCsv, customUri, favTimeMode)
                                }
                            })
                        }
                    }
                }

                item {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        NightfallPill("All", emojiCategoryFilter == null, { emojiCategoryFilter = null })
                        for (cat in EmojiCategory.entries) {
                            NightfallPill(cat.label, emojiCategoryFilter == cat, { emojiCategoryFilter = cat })
                        }
                    }
                }

                item {
                    val itemsList = EmojiCatalog.all.filter { emojiCategoryFilter == null || it.category == emojiCategoryFilter }
                    NightfallCard {
                        Text("Tap emoji to add/remove Profile Flair · Long label toggles In-Game Favorite", style = nfBody(12, color = NfColors.TextSecondary))
                        Spacer(Modifier.height(10.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (em in itemsList) {
                                val inFlair = em.glyph in flairList
                                val isFav = em.id in favSet
                                Column(
                                    Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (inFlair) Color(em.pulseHex).copy(alpha = 0.25f) else NfColors.SurfaceHigh)
                                        .border(1.dp, if (inFlair) Color(em.pulseHex) else NfColors.Border, RoundedCornerShape(12.dp))
                                        .clickable {
                                            previewBurstEmoji = em.glyph
                                            val nextFlair = if (inFlair) flairList - em.glyph else (flairList + em.glyph).takeLast(6)
                                            flairCsv = EmojiCatalog.serializeCsv(nextFlair)
                                            onSaveProfileCustom(bgId, frameId, badgeId, settings.accentColorHex, layoutMode, flairCsv, customUri, favTimeMode)
                                        }
                                        .padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(em.glyph, style = nfDisplay(22))
                                    Text(em.label, style = nfBody(10, color = NfColors.TextSecondary))
                                    Text(
                                        if (isFav) "★ Fav" else "☆ Fav",
                                        style = nfBody(10, FontWeight.Bold, if (isFav) NfColors.Amber else NfColors.TextMuted),
                                        modifier = Modifier.clickable {
                                            val nextFavs = if (isFav) favSet - em.id else favSet + em.id
                                            onUpdateSettings { it.copy(favoriteEmojiIdsCsv = EmojiCatalog.serializeCsv(nextFavs)) }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (tab == 4) {
                item {
                    ChessBoard(
                        position = remember { Position.start() },
                        last = null,
                        label = null,
                        arrows = emptyList(),
                        flipped = false,
                        theme = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard, settings.customBoardLightHex, settings.customBoardDarkHex),
                        pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
                        showCoordinates = settings.coordinateStyle != CoordinateStyle.NONE,
                        coordinateStyle = settings.coordinateStyle,
                        animePieceThemeId = settings.animePieceThemeId,
                        animate = false,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )
                }

                item {
                    NightfallCard {
                        Text("Board Theme: ${BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard, settings.customBoardLightHex, settings.customBoardDarkHex).name}", style = nfDisplay(15))
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(BoardThemes.boards, key = { it.id }) { t ->
                                val selected = t.id == settings.boardThemeId && !settings.colorblindBoard
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(if (selected) 2.5.dp else 1.dp, if (selected) NfColors.ElectricPurple else NfColors.Border, RoundedCornerShape(10.dp))
                                            .clickable { onUpdateSettings { it.copy(boardThemeId = t.id, colorblindBoard = false) } },
                                    ) {
                                        Canvas(Modifier.fillMaxSize()) {
                                            val h = size.width / 2f
                                            drawRect(t.light, Offset.Zero, Size(h, h))
                                            drawRect(t.dark, Offset(h, 0f), Size(h, h))
                                            drawRect(t.dark, Offset(0f, h), Size(h, h))
                                            drawRect(t.light, Offset(h, h), Size(h, h))
                                        }
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(t.name.take(11), style = nfBody(10, color = NfColors.TextSecondary))
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Custom Square Presets", style = nfBody(13, FontWeight.Bold))
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val presets = listOf(
                                Triple("Sakura", 0xFFFCE7F3L, 0xFFBE185DL),
                                Triple("Cyber", 0xFFE0F2FEL, 0xFF0369A1L),
                                Triple("Gold Noir", 0xFFFEF3C7L, 0xFF3F3F46L),
                                Triple("Mint", 0xFFD1FAE5L, 0xFF065F46L),
                            )
                            for ((label, lHex, dHex) in presets) {
                                NightfallPill(label, settings.boardThemeId == "custom" && settings.customBoardDarkHex == dHex, {
                                    onUpdateSettings { it.copy(boardThemeId = "custom", colorblindBoard = false, customBoardLightHex = lHex, customBoardDarkHex = dHex) }
                                })
                            }
                        }
                    }
                }

                item {
                    NightfallCard {
                        Text("Standard Piece Sets", style = nfDisplay(15))
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(BoardThemes.pieces, key = { it.id }) { ps ->
                                val selected = ps.id == settings.pieceSetId && settings.animePieceThemeId == "none"
                                Column(
                                    Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) NfColors.ElectricPurple.copy(alpha = 0.2f) else NfColors.SurfaceHigh)
                                        .border(1.dp, if (selected) NfColors.ElectricPurple else NfColors.Border, RoundedCornerShape(12.dp))
                                        .clickable { onUpdateSettings { it.copy(pieceSetId = ps.id, animePieceThemeId = "none") } }
                                        .padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Image(painterResource(ps.white[1]), null, Modifier.size(36.dp))
                                    Text(ps.name, style = nfBody(11, FontWeight.Bold))
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Anime-Inspired Piece Themes", style = nfDisplay(15))
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CustomizationCatalog.animePieceThemes, key = { it.id }) { apt ->
                                val on = settings.animePieceThemeId == apt.id
                                NightfallPill("${apt.badgeSymbol} ${apt.name}".trim(), on, {
                                    onUpdateSettings { it.copy(animePieceThemeId = apt.id) }
                                })
                            }
                        }
                    }
                }
            }

            if (tab == 5) {
                item {
                    NightfallCard {
                        Text("Theme Mode & Coordinates", style = nfDisplay(15))
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (mode in ThemeMode.entries) {
                                NightfallPill(mode.label.removeSuffix(" Mode"), settings.themeMode == mode, {
                                    onUpdateSettings { it.copy(themeMode = mode) }
                                }, Modifier.weight(1f))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Coordinate Display", style = nfBody(13, FontWeight.Bold))
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (cs in CoordinateStyle.entries) {
                                NightfallPill(cs.label, settings.coordinateStyle == cs, {
                                    onUpdateSettings { it.copy(coordinateStyle = cs, showCoordinates = cs != CoordinateStyle.NONE) }
                                }, Modifier.weight(1f))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Legal Move Indicators", style = nfBody(13, FontWeight.Bold))
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (ls in LegalIndicatorStyle.entries) {
                                NightfallPill(ls.label, settings.legalIndicatorStyle == ls, {
                                    onUpdateSettings { it.copy(legalIndicatorStyle = ls) }
                                }, Modifier.weight(1f))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Victory Animation", style = nfBody(13, FontWeight.Bold))
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(VictoryAnimationStyle.entries) { vs ->
                                NightfallPill(vs.label, settings.victoryAnimation == vs, {
                                    onUpdateSettings { it.copy(victoryAnimation = vs) }
                                })
                            }
                        }
                    }
                }

                item {
                    NightfallCard {
                        Text("Audio Packs & Visual Effects", style = nfDisplay(15))
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SoundPlayer.sets, key = { it.first }) { (id, name) ->
                                NightfallPill(name, settings.soundSetId == id, {
                                    onUpdateSettings { it.copy(soundSetId = id) }
                                    soundPlayer.playPreview(settings.copy(soundSetId = id))
                                })
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Sound Volume: ${(settings.soundVolume * 100).roundToInt()}%", style = nfBody(12))
                        Slider(
                            value = settings.soundVolume,
                            onValueChange = { v -> onUpdateSettings { it.copy(soundVolume = v) } },
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(thumbColor = NfColors.ElectricPurple, activeTrackColor = NfColors.ElectricPurple),
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Board Glow & Capture Effects", style = nfBody(13))
                            Switch(checked = settings.boardEffectsEnabled, onCheckedChange = { c -> onUpdateSettings { it.copy(boardEffectsEnabled = c) } })
                        }
                    }
                }

                item {
                    NightfallCard {
                        Text("Extensible Bot Pack Importer (Local JSON)", style = nfDisplay(15))
                        Spacer(Modifier.height(4.dp))
                        Text("Import custom local opponent packs offline without third-party servers.", style = nfBody(12, color = NfColors.TextSecondary))
                        Spacer(Modifier.height(8.dp))
                        NightfallSecondaryButton("Import Custom Bots JSON", { showBotImportDialog = true }, Modifier.fillMaxWidth())
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showBotImportDialog) {
        AlertDialog(
            onDismissRequest = { showBotImportDialog = false },
            containerColor = NfColors.Charcoal,
            title = { Text("Import Local Custom Bots", style = nfDisplay(17)) },
            text = {
                OutlinedTextField(
                    value = importBotJson,
                    onValueChange = { importBotJson = it },
                    label = { Text("JSON Array [{name, rating, tagline, playingStyle}]") },
                    minLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val parsed = BotCatalog.parseImportedBotsJson(importBotJson)
                    if (parsed.isNotEmpty()) {
                        BotCatalog.importLocalBots(parsed)
                        onUpdateSettings { it.copy(customBotsJson = importBotJson) }
                        onNotify("Imported ${parsed.size} custom local bot(s)")
                    } else {
                        onNotify("No valid bot entries found in JSON")
                    }
                    showBotImportDialog = false
                }) {
                    Text("Import", style = nfBody(14, FontWeight.Bold, NfColors.ElectricPurple))
                }
            },
            dismissButton = {
                TextButton(onClick = { showBotImportDialog = false }) { Text("Cancel", style = nfBody(14, color = NfColors.TextSecondary)) }
            },
        )
    }
}
