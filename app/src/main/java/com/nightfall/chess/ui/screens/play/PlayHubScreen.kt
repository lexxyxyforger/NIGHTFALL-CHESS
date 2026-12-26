package com.nightfall.chess.ui.screens.play

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.chess.ChessVariant
import com.nightfall.chess.core.chess.MaterialOdds
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.chess.VariantRules
import com.nightfall.chess.core.rating.TimeCategory
import com.nightfall.chess.core.rating.TimeControlPreset
import com.nightfall.chess.core.settings.SettingsCodec
import com.nightfall.chess.data.local.db.GameEntity
import com.nightfall.chess.data.local.db.ProfileEntity
import com.nightfall.chess.data.local.prefs.DefaultGameModePref
import com.nightfall.chess.data.local.prefs.UserSettings
import com.nightfall.chess.engine.AnimeBotPack
import com.nightfall.chess.engine.BotCatalog
import com.nightfall.chess.engine.BotCategory
import com.nightfall.chess.engine.NightfallBot
import com.nightfall.chess.ui.MatchLaunchConfig
import com.nightfall.chess.ui.board.FenEditorDialog
import com.nightfall.chess.ui.theme.BoardThemes
import com.nightfall.chess.ui.theme.BotAvatarEmblem
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallPill
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground
import org.json.JSONObject
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun PlayHubScreen(
    profile: ProfileEntity?,
    games: List<GameEntity>,
    settings: UserSettings,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onStartMatch: (MatchLaunchConfig) -> Unit,
    onOpenTournaments: () -> Unit,
    onOpenAnalysisBoard: () -> Unit,
    onOpenCustomize: () -> Unit,
) {
    val context = LocalContext.current
    var modeTab by remember(settings.defaultGameMode) {
        mutableIntStateOf(
            when (settings.defaultGameMode) {
                DefaultGameModePref.LOCAL_2P -> 1
                DefaultGameModePref.CUSTOM -> 3
                else -> 0
            },
        )
    }
    var selectedPreset by remember(settings.defaultTimePresetId) {
        mutableStateOf(TimeControlPreset.presets.firstOrNull { it.id == settings.defaultTimePresetId } ?: TimeControlPreset.presets[7])
    }
    var useCustomTime by remember { mutableStateOf(false) }
    var customMinutes by remember(settings.customBaseMinutes) { mutableFloatStateOf(settings.customBaseMinutes.toFloat()) }
    var customIncrement by remember(settings.customIncrementSec) { mutableFloatStateOf(settings.customIncrementSec.toFloat()) }
    var customDelay by remember(settings.customDelaySec) { mutableFloatStateOf(settings.customDelaySec.toFloat()) }

    var botCategory by remember { mutableStateOf(BotCategory.ANIME_STARLIGHT) }
    var selectedBot by remember(settings.defaultBotId) { mutableStateOf(BotCatalog.botById(settings.defaultBotId)) }
    var botMode by remember { mutableStateOf("CATALOG") } // CATALOG, MIRROR, CUSTOM
    var bandFilter by remember { mutableStateOf("All") }
    var customDialElo by remember { mutableFloatStateOf(1400f) }
    var inspectBot by remember { mutableStateOf<NightfallBot?>(null) }

    var selectedVariant by remember { mutableStateOf(ChessVariant.STANDARD) }
    var selectedOdds by remember { mutableStateOf(MaterialOdds.NONE) }
    var customPos by remember { mutableStateOf(Position.start()) }
    var showFenEditor by remember { mutableStateOf(false) }
    var colorChoice by remember { mutableIntStateOf(0) } // 0 White, 1 Random, 2 Black
    var rated by remember { mutableStateOf(true) }

    val avatarOverrides = remember(settings.botAvatarOverridesJson) {
        runCatching {
            val obj = JSONObject(settings.botAvatarOverridesJson.ifBlank { "{}" })
            obj.keys().asSequence().associateWith { k -> obj.optString(k) }
        }.getOrDefault(emptyMap())
    }

    val botAvatarPicker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            val target = inspectBot ?: return@rememberLauncherForActivityResult
            if (uri != null) {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val nextMap = avatarOverrides.toMutableMap().apply { put(target.id, uri.toString()) }
                val json = JSONObject().apply { nextMap.forEach { (k, v) -> put(k, v) } }.toString()
                onUpdateSettings { it.copy(botAvatarOverridesJson = json) }
                inspectBot = target.copy(customAvatarUri = uri.toString())
            }
        }

    val playerRapid = profile?.rapidRating ?: 1200
    val chosenBot: NightfallBot =
        BotCatalog.applyAvatarOverride(
            when (botMode) {
                "MIRROR" -> BotCatalog.mirrorBot(playerRapid)
                "CUSTOM" -> BotCatalog.customBot(customDialElo.roundToInt())
                else -> selectedBot
            },
            avatarOverrides,
        )

    val activePreset =
        if (useCustomTime) {
            val baseSec = customMinutes.roundToInt() * 60
            val incSec = customIncrement.roundToInt()
            val delSec = customDelay.roundToInt()
            TimeControlPreset(
                id = "custom",
                label = "${customMinutes.roundToInt()}+$incSec${if (delSec > 0) " d$delSec" else ""}",
                baseSeconds = baseSec,
                incrementSeconds = incSec,
                delaySeconds = delSec,
                category = TimeControlPreset.categorize(baseSec, incSec),
            )
        } else {
            selectedPreset
        }

    val categoryBots = remember(botCategory, settings.customBotsJson) {
        BotCatalog.botsByCategory(botCategory)
    }
    val bands = remember(categoryBots) { listOf("All") + categoryBots.map { it.ratingBand }.distinct() }
    val filteredBots = remember(categoryBots, bandFilter) {
        if (bandFilter == "All") categoryBots else categoryBots.filter { it.ratingBand == bandFilter }
    }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Play Chess",
            subtitle = "Anime Bots · Nightfall Originals · Variants · Clocks",
        )

        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NightfallPill("vs AI & Anime", modeTab == 0, { modeTab = 0 })
            NightfallPill("2P Local", modeTab == 1, { modeTab = 1 })
            NightfallPill("Variants & Odds", modeTab == 2, { modeTab = 2 })
            NightfallPill("Custom Position", modeTab == 3, { modeTab = 3 })
        }

        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (modeTab == 2) {
                item {
                    NightfallCard(highlighted = true) {
                        Text("Chess Variants (Verified Rules)", style = nfDisplay(16))
                        Spacer(Modifier.height(8.dp))
                        for (v in ChessVariant.entries) {
                            val on = selectedVariant == v
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (on) NfColors.ElectricPurple.copy(alpha = 0.22f) else NfColors.SurfaceHigh)
                                    .border(1.dp, if (on) NfColors.ElectricPurple else NfColors.Border, RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedVariant = v
                                        if (v != ChessVariant.STANDARD) selectedOdds = MaterialOdds.NONE
                                    }
                                    .padding(10.dp),
                            ) {
                                Column {
                                    Text(v.title, style = nfDisplay(14))
                                    Text(v.rulesSummary, style = nfBody(11, color = NfColors.TextSecondary))
                                }
                            }
                        }
                    }
                }
                if (selectedVariant == ChessVariant.STANDARD) {
                    item {
                        NightfallCard {
                            Text("Material Odds", style = nfDisplay(15))
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (o in MaterialOdds.entries) {
                                    NightfallPill(o.title, selectedOdds == o, { selectedOdds = o })
                                }
                            }
                        }
                    }
                }
            }

            if (modeTab == 3) {
                item {
                    NightfallCard(highlighted = true) {
                        Text("Practice / Custom Position Setup", style = nfDisplay(16))
                        Spacer(Modifier.height(4.dp))
                        Text("Current FEN: ${customPos.fen()}", style = nfBody(11, color = NfColors.TextSecondary), maxLines = 2)
                        Spacer(Modifier.height(8.dp))
                        NightfallSecondaryButton("Open Board Position Editor", { showFenEditor = true }, Modifier.fillMaxWidth())
                    }
                }
            }

            // Time Control Selector
            item {
                NightfallCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Time Control", style = nfDisplay(16))
                        NightfallPill(
                            text = if (useCustomTime) "Custom (${activePreset.label})" else activePreset.category.label,
                            selected = useCustomTime,
                            onClick = { useCustomTime = !useCustomTime },
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    if (!useCustomTime) {
                        for (cat in listOf(TimeCategory.BULLET, TimeCategory.BLITZ, TimeCategory.RAPID, TimeCategory.CLASSICAL)) {
                            val group = TimeControlPreset.presets.filter { it.category == cat }
                            Text(cat.label, style = nfBody(12, FontWeight.Bold, NfColors.Lavender))
                            Spacer(Modifier.height(4.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                group.forEach { preset ->
                                    NightfallPill(
                                        text = preset.label,
                                        selected = selectedPreset.id == preset.id,
                                        onClick = { selectedPreset = preset },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    } else {
                        Text("Minutes: ${customMinutes.roundToInt()}m · Increment: ${customIncrement.roundToInt()}s · Delay: ${customDelay.roundToInt()}s", style = nfBody(13, FontWeight.Bold))
                        Slider(value = customMinutes, onValueChange = { customMinutes = it }, valueRange = 1f..60f, colors = SliderDefaults.colors(thumbColor = NfColors.ElectricPurple, activeTrackColor = NfColors.ElectricPurple))
                        Slider(value = customIncrement, onValueChange = { customIncrement = it }, valueRange = 0f..30f, colors = SliderDefaults.colors(thumbColor = NfColors.Lavender, activeTrackColor = NfColors.Lavender))
                        Slider(value = customDelay, onValueChange = { customDelay = it }, valueRange = 0f..10f, colors = SliderDefaults.colors(thumbColor = NfColors.Cyan, activeTrackColor = NfColors.Cyan))
                    }
                }
            }

            // AI Opponent Roster
            if (modeTab != 1) {
                item {
                    NightfallCard(highlighted = true) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BotAvatarEmblem(chosenBot, size = 50.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("${chosenBot.name} · ${chosenBot.rating}", style = nfDisplay(16))
                                Text(
                                    "${chosenBot.animeSeries ?: chosenBot.archetype.label} · ${chosenBot.playingStyle}",
                                    style = nfBody(11, FontWeight.Bold, Color(chosenBot.accentHex)),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(chosenBot.preferredOpenings.joinToString(", "), style = nfBody(11, color = NfColors.TextSecondary), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            NightfallPill("Profile", false, { inspectBot = chosenBot })
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("\"${chosenBot.introduction}\"", style = nfBody(12, color = NfColors.Lavender))

                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NightfallPill("Bot Packs", botMode == "CATALOG", { botMode = "CATALOG" }, Modifier.weight(1f))
                            NightfallPill("Mirror", botMode == "MIRROR", { botMode = "MIRROR" }, Modifier.weight(1f))
                            NightfallPill("Custom Elo", botMode == "CUSTOM", { botMode = "CUSTOM" }, Modifier.weight(1f))
                        }

                        if (botMode == "CATALOG") {
                            Spacer(Modifier.height(10.dp))
                            Text("Opponent Collection", style = nfBody(12, FontWeight.Bold, NfColors.TextSecondary))
                            Spacer(Modifier.height(4.dp))
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                for (cat in BotCategory.entries) {
                                    val cnt = BotCatalog.botsByCategory(cat).size
                                    if (cnt > 0 || cat != BotCategory.CUSTOM_IMPORTS) {
                                        NightfallPill("${cat.label} ($cnt)", botCategory == cat, {
                                            botCategory = cat
                                            bandFilter = "All"
                                        })
                                    }
                                }
                            }
                            if (bands.size > 2) {
                                Spacer(Modifier.height(6.dp))
                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    bands.forEach { b ->
                                        NightfallPill(b, bandFilter == b, { bandFilter = b })
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            if (filteredBots.isEmpty()) {
                                NightfallSecondaryButton("Import Custom Bots in Customization Center", onOpenCustomize, Modifier.fillMaxWidth())
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    for (rowStart in filteredBots.indices step 2) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            for (idx in rowStart until minOf(rowStart + 2, filteredBots.size)) {
                                                val raw = filteredBots[idx]
                                                val b = BotCatalog.applyAvatarOverride(raw, avatarOverrides)
                                                val on = selectedBot.id == b.id
                                                val vsCount = games.count { it.whiteName == b.name || it.blackName == b.name }
                                                Row(
                                                    Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(if (on) Color(b.accentHex).copy(alpha = 0.22f) else NfColors.SurfaceHigh)
                                                        .border(1.dp, if (on) Color(b.accentHex) else NfColors.Border, RoundedCornerShape(10.dp))
                                                        .clickable { selectedBot = b }
                                                        .padding(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    BotAvatarEmblem(b, size = 34.dp)
                                                    Spacer(Modifier.width(8.dp))
                                                    Column {
                                                        Text(b.name, style = nfDisplay(12), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        Text(
                                                            "${b.rating} · ${b.title}${if (vsCount > 0) " · ${vsCount}g" else ""}",
                                                            style = nfBody(10, color = NfColors.TextSecondary),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    }
                                                }
                                            }
                                            if (rowStart + 1 >= filteredBots.size) Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        } else if (botMode == "CUSTOM") {
                            Spacer(Modifier.height(10.dp))
                            Text("Calibrated Elo: ${customDialElo.roundToInt()} (Target Stockfish strength)", style = nfBody(13, FontWeight.Bold, NfColors.Lavender))
                            Slider(
                                value = customDialElo,
                                onValueChange = { customDialElo = it },
                                valueRange = 350f..3000f,
                                colors = SliderDefaults.colors(thumbColor = NfColors.ElectricPurple, activeTrackColor = NfColors.ElectricPurple),
                            )
                        }
                    }
                }

                item {
                    NightfallCard {
                        Text("Match Rules & Color", style = nfDisplay(15))
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NightfallPill("White", colorChoice == 0, { colorChoice = 0 }, Modifier.weight(1f))
                            NightfallPill("Random", colorChoice == 1, { colorChoice = 1 }, Modifier.weight(1f))
                            NightfallPill("Black", colorChoice == 2, { colorChoice = 2 }, Modifier.weight(1f))
                        }
                        if (selectedOdds == MaterialOdds.NONE && modeTab != 3) {
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text("Ranked Match (Local Bot Elo)", style = nfDisplay(14))
                                    Text(
                                        "Local rating updates on actual match outcome; casual unlocks Live Play Coach",
                                        style = nfBody(11, color = NfColors.TextSecondary),
                                    )
                                }
                                Switch(
                                    checked = rated,
                                    onCheckedChange = { rated = it },
                                    colors = SwitchDefaults.colors(checkedTrackColor = NfColors.ElectricPurple),
                                )
                            }
                        }
                        if (!rated || modeTab == 3) {
                            Spacer(Modifier.height(6.dp))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Live In-Game Play Coach", style = nfBody(13, FontWeight.Bold))
                                Switch(
                                    checked = settings.coachEnabled,
                                    onCheckedChange = { c -> onUpdateSettings { it.copy(coachEnabled = c) } },
                                    colors = SwitchDefaults.colors(checkedTrackColor = NfColors.Emerald),
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NightfallSecondaryButton("Tournaments", onOpenTournaments, Modifier.weight(1f))
                    NightfallSecondaryButton("Analysis Board", onOpenAnalysisBoard, Modifier.weight(1f))
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }

        Box(Modifier.padding(16.dp)) {
            val is2P = modeTab == 1
            val effectiveVariant = if (modeTab == 2) selectedVariant else ChessVariant.STANDARD
            val effectiveOdds = if (modeTab == 2 && effectiveVariant == ChessVariant.STANDARD) selectedOdds else MaterialOdds.NONE
            val isCustomSetup = modeTab == 3
            NightfallPrimaryButton(
                text =
                    when {
                        is2P -> "Start Pass & Play (${activePreset.label})"
                        isCustomSetup -> "Play Custom Position (${activePreset.label})"
                        effectiveVariant != ChessVariant.STANDARD -> "Play ${effectiveVariant.title}"
                        else -> "Start ${if (rated && effectiveOdds == MaterialOdds.NONE) "Ranked" else "Casual"} vs ${chosenBot.name}"
                    },
                onClick = {
                    val isWhite =
                        when (colorChoice) {
                            0 -> true
                            2 -> false
                            else -> Random.nextBoolean()
                        }
                    val startFen =
                        when {
                            isCustomSetup -> customPos.fen()
                            effectiveVariant != ChessVariant.STANDARD || effectiveOdds != MaterialOdds.NONE ->
                                VariantRules.startFenFor(effectiveVariant, effectiveOdds)
                            else -> null
                        }
                    val effectiveCategory =
                        if (effectiveVariant != ChessVariant.STANDARD) TimeCategory.VARIANT else activePreset.category
                    onStartMatch(
                        MatchLaunchConfig(
                            isTwoPlayer = is2P,
                            bot = chosenBot,
                            playerIsWhite = isWhite,
                            timePreset = activePreset.copy(category = effectiveCategory),
                            rated = !is2P && !isCustomSetup && rated && effectiveOdds == MaterialOdds.NONE,
                            variant = effectiveVariant,
                            odds = effectiveOdds,
                            customStartFen = startFen,
                        ),
                    )
                },
            )
        }
    }

    inspectBot?.let { rawBot ->
        val b = BotCatalog.applyAvatarOverride(rawBot, avatarOverrides)
        val vsBot = games.filter { it.whiteName == b.name || it.blackName == b.name }
        val wins = vsBot.count { (it.result == "1-0" && it.playerIsWhite) || (it.result == "0-1" && !it.playerIsWhite) }
        val draws = vsBot.count { it.result == "1/2-1/2" }
        val losses = (vsBot.size - wins - draws).coerceAtLeast(0)
        AlertDialog(
            onDismissRequest = { inspectBot = null },
            containerColor = NfColors.Charcoal,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BotAvatarEmblem(b, size = 44.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(b.name, style = nfDisplay(17))
                        Text("${b.animeSeries ?: b.category.label} · Target ${b.rating}", style = nfBody(11, FontWeight.Bold, Color(b.accentHex)))
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("\"${b.introduction}\"", style = nfBody(13, FontWeight.Bold, NfColors.Lavender))
                    Text("Archetype: ${b.archetype.label} (${b.ratingBand})", style = nfBody(12))
                    Text("Style: ${b.playingStyle}", style = nfBody(12))
                    Text("Personality: ${b.personality}", style = nfBody(12, color = NfColors.TextSecondary))
                    Text("Preferred Openings: ${b.preferredOpenings.joinToString(", ")}", style = nfBody(12))
                    Text("Move Cadence: ${b.responseMinMs}–${b.responseMaxMs}ms", style = nfBody(12, color = NfColors.TextMuted))
                    Text("Match History vs ${b.name}: ${wins}W / ${draws}D / ${losses}L", style = nfBody(12, FontWeight.Bold, NfColors.Emerald))
                }
            },
            confirmButton = {
                TextButton(onClick = { botAvatarPicker.launch(arrayOf("image/*")) }) {
                    Text("Custom Photo", style = nfBody(13, FontWeight.Bold, NfColors.Cyan))
                }
            },
            dismissButton = {
                TextButton(onClick = { inspectBot = null }) {
                    Text("Close", style = nfBody(13, FontWeight.Bold, NfColors.ElectricPurple))
                }
            },
        )
    }

    if (showFenEditor) {
        FenEditorDialog(
            initialPosition = customPos,
            boardTheme = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard, settings.customBoardLightHex, settings.customBoardDarkHex),
            pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
            onDismiss = { showFenEditor = false },
            onApply = { p ->
                customPos = p
                showFenEditor = false
            },
        )
    }
}
