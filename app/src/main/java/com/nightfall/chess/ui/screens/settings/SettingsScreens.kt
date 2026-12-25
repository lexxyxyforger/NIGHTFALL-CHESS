package com.nightfall.chess.ui.screens.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nightfall.chess.BuildConfig
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.rating.TimeControlPreset
import com.nightfall.chess.data.local.backup.BackupManager
import com.nightfall.chess.data.local.prefs.BackgroundStyle
import com.nightfall.chess.data.local.prefs.BoardOrientation
import com.nightfall.chess.data.local.prefs.ThemeMode
import com.nightfall.chess.data.local.prefs.UiDensity
import com.nightfall.chess.data.local.prefs.UserSettings
import com.nightfall.chess.data.repository.NightfallRepository
import com.nightfall.chess.engine.BotCatalog
import com.nightfall.chess.engine.StockfishProcess
import com.nightfall.chess.ui.audio.SoundPlayer
import com.nightfall.chess.ui.board.ChessBoard
import com.nightfall.chess.ui.theme.BoardThemes
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallEmblem
import com.nightfall.chess.ui.theme.NightfallPill
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ThemeCustomizationScreen(
    settings: UserSettings,
    soundPlayer: SoundPlayer,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onBack: () -> Unit,
) {
    val previewPos = remember { Position.start() }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(title = "Appearance & Audio Studio", subtitle = "Light/Dark Theme, Boards, Pieces & Sound", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                ChessBoard(
                    position = previewPos,
                    last = null,
                    label = null,
                    arrows = emptyList(),
                    flipped = false,
                    theme = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard),
                    pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
                    showCoordinates = settings.showCoordinates,
                    showLabels = settings.showBoardLabels,
                    animate = false,
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
            }

            item {
                NightfallCard {
                    Text("App Theme Mode", style = nfDisplay(15))
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (mode in ThemeMode.entries) {
                            NightfallPill(
                                text = mode.label.removeSuffix(" Mode"),
                                selected = settings.themeMode == mode,
                                onClick = { onUpdateSettings { it.copy(themeMode = mode) } },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            item {
                NightfallCard {
                    Text("Board Theme: ${BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard).name}", style = nfDisplay(15))
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(BoardThemes.boards, key = { it.id }) { t ->
                            val selected = t.id == settings.boardThemeId && !settings.colorblindBoard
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
                        }
                    }
                }
            }

            item {
                NightfallCard {
                    Text("Piece Set: ${BoardThemes.pieceSetById(settings.pieceSetId).name}", style = nfDisplay(15))
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(BoardThemes.pieces, key = { it.id }) { ps ->
                            val selected = ps.id == settings.pieceSetId
                            Column(
                                Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) NfColors.ElectricPurple.copy(alpha = 0.2f) else NfColors.SurfaceHigh)
                                    .border(1.dp, if (selected) NfColors.ElectricPurple else NfColors.Border, RoundedCornerShape(12.dp))
                                    .clickable { onUpdateSettings { it.copy(pieceSetId = ps.id) } }
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Image(painterResource(ps.white[1]), null, Modifier.size(38.dp))
                                Spacer(Modifier.height(4.dp))
                                Text(ps.name, style = nfBody(11, FontWeight.Bold))
                            }
                        }
                    }
                }
            }

            item {
                NightfallCard {
                    Text("Sound Pack & Volume", style = nfDisplay(15))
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
                    Text("Volume: ${(settings.soundVolume * 100).roundToInt()}%", style = nfBody(12, FontWeight.Bold))
                    Slider(
                        value = settings.soundVolume,
                        onValueChange = { v -> onUpdateSettings { it.copy(soundVolume = v) } },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(thumbColor = NfColors.ElectricPurple, activeTrackColor = NfColors.ElectricPurple),
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    settings: UserSettings,
    repo: NightfallRepository,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onOpenThemeStudio: () -> Unit,
    onOpenPgnManager: () -> Unit,
    onOpenAbout: () -> Unit,
    onNotify: (String) -> Unit,
    onOpenExperienceCenter: () -> Unit = {},
    onBack: (() -> Unit)? = null,
) {
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var backupJson by remember { mutableStateOf("") }
    var confirmResetMode by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(title = "Settings", subtitle = "Appearance, Gameplay, Engine, Accessibility & Data", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                NightfallCard {
                    Text("Theme Mode", style = nfDisplay(15))
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (mode in ThemeMode.entries) {
                            NightfallPill(
                                text = mode.label.removeSuffix(" Mode"),
                                selected = settings.themeMode == mode,
                                onClick = { onUpdateSettings { it.copy(themeMode = mode) } },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Background Style", style = nfDisplay(15))
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (bg in BackgroundStyle.entries) {
                            NightfallPill(
                                text = bg.label,
                                selected = settings.backgroundStyle == bg,
                                onClick = { onUpdateSettings { it.copy(backgroundStyle = bg) } },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Layout Density", style = nfDisplay(15))
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (density in UiDensity.entries) {
                            NightfallPill(
                                text = density.label,
                                selected = settings.uiDensity == density,
                                onClick = { onUpdateSettings { it.copy(uiDensity = density) } },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            item {
                NightfallCard {
                    Text("Match Defaults", style = nfDisplay(15))
                    Spacer(Modifier.height(6.dp))
                    val defaultBotLabel = BotCatalog.bots.firstOrNull { it.id == settings.defaultBotId }?.let { "${it.name} (${it.rating})" } ?: "Bastion (1150)"
                    Text("Default Opponent: $defaultBotLabel", style = nfBody(12, FontWeight.Bold, NfColors.Lavender))
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(BotCatalog.bots, key = { it.id }) { b ->
                            NightfallPill(
                                text = "${b.name} ${b.rating}",
                                selected = settings.defaultBotId == b.id,
                                onClick = { onUpdateSettings { it.copy(defaultBotId = b.id) } },
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    val defaultPresetLabel =
                        TimeControlPreset.presets.firstOrNull { it.id == settings.defaultTimePresetId }?.label ?: "10+0"
                    Text("Default Time Control: $defaultPresetLabel", style = nfBody(12, FontWeight.Bold, NfColors.Lavender))
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TimeControlPreset.presets, key = { it.id }) { p ->
                            NightfallPill(
                                text = p.label,
                                selected = settings.defaultTimePresetId == p.id,
                                onClick = { onUpdateSettings { it.copy(defaultTimePresetId = p.id) } },
                            )
                        }
                    }
                }
            }

            item {
                NightfallCard(onClick = onOpenThemeStudio) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Customization, Anime Sets & Emojis", style = nfDisplay(15))
                            Text("Profile Frames, Emojis, Boards, Anime Pieces & Sound", style = nfBody(12, color = NfColors.TextSecondary))
                        }
                        Text("→", style = nfDisplay(18, NfColors.ElectricPurple))
                    }
                }
            }

            item {
                NightfallCard(onClick = onOpenExperienceCenter) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Nightfall Experience Center (Free Tiers)", style = nfDisplay(15))
                            Text("Apply Plus, Pro or Elite presets with zero subscriptions", style = nfBody(12, color = NfColors.TextSecondary))
                        }
                        Text("→", style = nfDisplay(18, NfColors.Lavender))
                    }
                }
            }

            item {
                NightfallCard(onClick = onOpenPgnManager) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("PGN Import & Export Manager", style = nfDisplay(15))
                            Text("Import multi-game PGNs or export archive", style = nfBody(12, color = NfColors.TextSecondary))
                        }
                        Text("→", style = nfDisplay(18, NfColors.ElectricPurple))
                    }
                }
            }

            item {
                NightfallCard {
                    Text("Gameplay Controls", style = nfDisplay(15))
                    ToggleRow("Drag and Drop", settings.dragAndDrop) { c -> onUpdateSettings { it.copy(dragAndDrop = c) } }
                    ToggleRow("Tap to Move", settings.tapToMove) { c -> onUpdateSettings { it.copy(tapToMove = c) } }
                    ToggleRow("Legal Move Dots", settings.showLegalHints) { c -> onUpdateSettings { it.copy(showLegalHints = c) } }
                    ToggleRow("Show Coordinates", settings.showCoordinates) { c -> onUpdateSettings { it.copy(showCoordinates = c) } }
                    ToggleRow("Highlight Last Move", settings.highlightLastMove) { c -> onUpdateSettings { it.copy(highlightLastMove = c) } }
                    ToggleRow("Show Labels", settings.showBoardLabels) { c -> onUpdateSettings { it.copy(showBoardLabels = c) } }
                    ToggleRow("Show Move Times", settings.showMoveTimes) { c -> onUpdateSettings { it.copy(showMoveTimes = c) } }
                    ToggleRow("Auto-Promote to Queen", settings.autoQueen) { c -> onUpdateSettings { it.copy(autoQueen = c) } }
                    ToggleRow("Live Play Coach (Casual Mode)", settings.coachEnabled) { c -> onUpdateSettings { it.copy(coachEnabled = c) } }
                    ToggleRow("Bot Dialogue & Emotes", settings.botReactionsEnabled) { c -> onUpdateSettings { it.copy(botReactionsEnabled = c) } }
                    ToggleRow("Haptic Feedback", settings.hapticFeedback) { c -> onUpdateSettings { it.copy(hapticFeedback = c) } }
                    Spacer(Modifier.height(8.dp))
                    Text("Natural Bot Response Cadence: ${settings.botDelayMs} ms", style = nfBody(13, FontWeight.Bold, NfColors.ElectricPurple))
                    Slider(
                        value = settings.botDelayMs.toFloat(),
                        onValueChange = { v -> onUpdateSettings { it.copy(botDelayMs = (v / 50f).roundToInt() * 50) } },
                        valueRange = 300f..1800f,
                        colors = SliderDefaults.colors(thumbColor = NfColors.ElectricPurple, activeTrackColor = NfColors.ElectricPurple),
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NightfallPill("Fast (450ms)", settings.botDelayMs <= 500, { onUpdateSettings { it.copy(botDelayMs = 450) } }, Modifier.weight(1f))
                        NightfallPill("Natural (750ms)", settings.botDelayMs in 550..900, { onUpdateSettings { it.copy(botDelayMs = 750) } }, Modifier.weight(1f))
                        NightfallPill("Deliberate (1.2s)", settings.botDelayMs >= 950, { onUpdateSettings { it.copy(botDelayMs = 1200) } }, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Board Orientation", style = nfDisplay(14))
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (o in BoardOrientation.entries) {
                            NightfallPill(
                                text = o.label,
                                selected = settings.boardOrientation == o,
                                onClick = { onUpdateSettings { it.copy(boardOrientation = o) } },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Piece Animation Speed", style = nfDisplay(14))
                    Spacer(Modifier.height(6.dp))
                    val speeds = listOf(0 to "Off", 1 to "Slow", 2 to "Normal", 3 to "Fast")
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for ((value, label) in speeds) {
                            NightfallPill(
                                text = label,
                                selected = settings.animationSpeed == value,
                                onClick = { onUpdateSettings { it.copy(animationSpeed = value) } },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            item {
                NightfallCard {
                    Text("Sound & Audio", style = nfDisplay(15))
                    ToggleRow("All Gameplay Sounds", settings.playSounds) { c -> onUpdateSettings { it.copy(playSounds = c) } }
                    ToggleRow("Move & Promotion Sounds", settings.moveSounds) { c -> onUpdateSettings { it.copy(moveSounds = c) } }
                    ToggleRow("Capture Sounds", settings.captureSounds) { c -> onUpdateSettings { it.copy(captureSounds = c) } }
                    ToggleRow("Check Sounds", settings.checkSounds) { c -> onUpdateSettings { it.copy(checkSounds = c) } }
                    ToggleRow("Checkmate & Game End Sounds", settings.checkmateSounds) { c -> onUpdateSettings { it.copy(checkmateSounds = c) } }
                    ToggleRow("Interface & Preview Sounds", settings.interfaceSounds) { c -> onUpdateSettings { it.copy(interfaceSounds = c) } }
                }
            }

            item {
                NightfallCard {
                    Text("Accessibility", style = nfDisplay(15))
                    ToggleRow("High Contrast Palette", settings.highContrast) { c -> onUpdateSettings { it.copy(highContrast = c) } }
                    ToggleRow("Larger Text Scale", settings.largeText) { c -> onUpdateSettings { it.copy(largeText = c) } }
                    ToggleRow("Colorblind-Safe Board", settings.colorblindBoard) { c -> onUpdateSettings { it.copy(colorblindBoard = c) } }
                    ToggleRow("Reduced Motion", settings.reduceMotion) { c -> onUpdateSettings { it.copy(reduceMotion = c) } }
                }
            }

            item {
                NightfallCard {
                    Text("Stockfish 17.1 Engine", style = nfDisplay(15))
                    Spacer(Modifier.height(6.dp))
                    Text("Analysis Depth: ${settings.stockfishDepth}", style = nfBody(13, FontWeight.Bold, NfColors.ElectricPurple))
                    Slider(value = settings.stockfishDepth.toFloat(), onValueChange = { v -> onUpdateSettings { it.copy(stockfishDepth = v.roundToInt()) } }, valueRange = 8f..20f, colors = SliderDefaults.colors(thumbColor = NfColors.ElectricPurple, activeTrackColor = NfColors.ElectricPurple))
                    Text("Multi-PV Lines: ${settings.multiPvLines}", style = nfBody(13, FontWeight.Bold, NfColors.ElectricPurple))
                    Slider(value = settings.multiPvLines.toFloat(), onValueChange = { v -> onUpdateSettings { it.copy(multiPvLines = v.roundToInt()) } }, valueRange = 1f..5f, colors = SliderDefaults.colors(thumbColor = NfColors.ElectricPurple, activeTrackColor = NfColors.ElectricPurple))
                    Text("Threads: ${settings.stockfishThreads}", style = nfBody(13, FontWeight.Bold, NfColors.ElectricPurple))
                    Slider(value = settings.stockfishThreads.toFloat(), onValueChange = { v -> onUpdateSettings { it.copy(stockfishThreads = v.roundToInt()) } }, valueRange = 1f..4f, colors = SliderDefaults.colors(thumbColor = NfColors.ElectricPurple, activeTrackColor = NfColors.ElectricPurple))
                    Text(
                        "Analysis Time Cap: ${if (settings.stockfishTimeMs > 0) "${settings.stockfishTimeMs} ms" else "Depth only"}",
                        style = nfBody(13, FontWeight.Bold, NfColors.ElectricPurple),
                    )
                    Slider(
                        value = settings.stockfishTimeMs.toFloat(),
                        onValueChange = { v -> onUpdateSettings { it.copy(stockfishTimeMs = (v / 100f).roundToInt() * 100) } },
                        valueRange = 0f..3000f,
                        colors = SliderDefaults.colors(thumbColor = NfColors.ElectricPurple, activeTrackColor = NfColors.ElectricPurple),
                    )
                    Text("Hash Table: ${settings.stockfishHashMb} MB", style = nfBody(13, FontWeight.Bold, NfColors.ElectricPurple))
                    Slider(
                        value = settings.stockfishHashMb.toFloat(),
                        onValueChange = { v -> onUpdateSettings { it.copy(stockfishHashMb = (v / 16f).roundToInt() * 16) } },
                        valueRange = 16f..512f,
                        colors = SliderDefaults.colors(thumbColor = NfColors.ElectricPurple, activeTrackColor = NfColors.ElectricPurple),
                    )
                    ToggleRow("Engine Best-Move Arrows", settings.showEngineArrows) { c -> onUpdateSettings { it.copy(showEngineArrows = c) } }
                }
            }

            item {
                NightfallCard {
                    Text("Backup & Data Management", style = nfDisplay(15))
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NightfallSecondaryButton(
                            text = "Export JSON",
                            onClick = {
                                scope.launch {
                                    val pid = repo.activeProfileId()
                                    val json = BackupManager.exportJson(repo.db, pid)
                                    clipboard.setText(AnnotatedString(json))
                                    backupJson = json
                                    onNotify("Profile backup JSON copied to clipboard")
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )
                        NightfallSecondaryButton(
                            text = "Restore JSON",
                            onClick = {
                                scope.launch {
                                    val pid = repo.activeProfileId()
                                    val src = backupJson.ifBlank { clipboard.getText()?.text.orEmpty() }
                                    BackupManager.importJson(repo.db, src, pid).onSuccess { count ->
                                        onNotify("Restored profile & $count game(s)")
                                    }.onFailure { err ->
                                        onNotify(err.message ?: "Invalid backup JSON")
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = backupJson,
                        onValueChange = { backupJson = it },
                        label = { Text("Backup JSON payload") },
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NightfallSecondaryButton("Clear History", { confirmResetMode = "HISTORY" }, Modifier.weight(1f))
                        NightfallSecondaryButton("Reset Profile", { confirmResetMode = "PROFILE" }, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    NightfallSecondaryButton("Reset All Application Data", { confirmResetMode = "ALL" }, Modifier.fillMaxWidth())
                }
            }

            item {
                NightfallCard(onClick = onOpenAbout) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("About & Open-Source Licenses", style = nfDisplay(15))
                            Text("Nightfall Chess v${BuildConfig.VERSION_NAME} · GPL-3.0", style = nfBody(12, color = NfColors.TextSecondary))
                        }
                        Text("→", style = nfDisplay(18, NfColors.ElectricPurple))
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    confirmResetMode?.let { mode ->
        AlertDialog(
            onDismissRequest = { confirmResetMode = null },
            containerColor = NfColors.Charcoal,
            title = { Text("Confirm Local Data Reset", style = nfDisplay(17)) },
            text = {
                Text(
                    when (mode) {
                        "HISTORY" -> "Delete all saved games for the active local profile?"
                        "PROFILE" -> "Reset ratings, games, puzzles, and achievements for the active profile?"
                        else -> "Erase all local profiles, games, settings, and restore factory state?"
                    },
                    style = nfBody(13, color = NfColors.TextSecondary),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        when (mode) {
                            "HISTORY" -> repo.clearGameHistoryForActiveProfile()
                            "PROFILE" -> repo.resetActiveProfile()
                            else -> repo.resetAllApplicationData()
                        }
                        confirmResetMode = null
                        onNotify("Local data reset complete")
                    }
                }) { Text("Confirm", style = nfBody(14, FontWeight.Bold, NfColors.Crimson)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmResetMode = null }) { Text("Cancel", style = nfBody(14, FontWeight.Bold, NfColors.ElectricPurple)) }
            },
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = nfBody(14))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = NfColors.ElectricPurple),
        )
    }
}

@Composable
fun AboutLicensesScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(title = "About & Licenses", subtitle = "GPL-3.0 Compliance & Attributions", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                NightfallCard(highlighted = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NightfallEmblem(size = 52.dp)
                        Spacer(Modifier.size(14.dp))
                        Column {
                            Text("NIGHTFALL CHESS", style = nfDisplay(20))
                            Text("Version ${BuildConfig.VERSION_NAME} · 100% Offline Chess Platform", style = nfBody(12, color = NfColors.ElectricPurple))
                            Text("Device ABIs: ${StockfishProcess.supportedAbisSummary()}", style = nfBody(11, color = NfColors.TextSecondary))
                        }
                    }
                }
            }

            item {
                NightfallCard {
                    Text("License & Independence Statement", style = nfDisplay(16))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Nightfall Chess is free, open-source software licensed under GPL-3.0. All ratings, leagues, and leaderboards are Nightfall's own offline local progression systems (not official FIDE or Chess.com ratings). All features are free with zero subscriptions or internet dependency.",
                        style = nfBody(13, color = NfColors.TextSecondary),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("• Stockfish 17.1 Chess Engine — GPL-3.0 (stockfishchess.org)", style = nfBody(12))
                    Text("• SonderChess v2.1.0 Research Reference — GPL-3.0", style = nfBody(12))
                    Text("• Lichess Opening Book (7,981 lines) — CC0 1.0", style = nfBody(12))
                    Text("• Lichess Puzzle Database (46,345 puzzles) — CC0 1.0", style = nfBody(12))
                    Text("• Piece Sets: RhosGFX/Warm/Neo (CC0), Chessnut (Apache 2.0), Spatial (MIT), Classic & Merida (GPL-2.0+), Mono (GPL-3.0+)", style = nfBody(12))
                    Text("• Fonts: Montserrat & Roboto — SIL Open Font License 1.1", style = nfBody(12))
                }
            }
        }
    }
}
