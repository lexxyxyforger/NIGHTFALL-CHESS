package com.nightfall.chess.ui.screens.settings

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.customization.CoordinateStyle
import com.nightfall.chess.core.customization.CustomizationCatalog
import com.nightfall.chess.core.customization.VictoryAnimationStyle
import com.nightfall.chess.core.rating.TimeControlPreset
import com.nightfall.chess.core.review.CoachPersonaCatalog
import com.nightfall.chess.core.settings.CustomClockPreset
import com.nightfall.chess.core.settings.EngineLimits
import com.nightfall.chess.core.settings.SettingsCategoryId
import com.nightfall.chess.core.settings.SettingsCodec
import com.nightfall.chess.core.training.CoordinateReflexTier
import com.nightfall.chess.core.update.UpdateUiState
import com.nightfall.chess.data.local.prefs.BackgroundStyle
import com.nightfall.chess.data.local.prefs.BoardOrientation
import com.nightfall.chess.data.local.prefs.ClockPosition
import com.nightfall.chess.data.local.prefs.CoordinateFormat
import com.nightfall.chess.data.local.prefs.DefaultGameModePref
import com.nightfall.chess.data.local.prefs.EngineRestartMode
import com.nightfall.chess.data.local.prefs.ThemeMode
import com.nightfall.chess.data.local.prefs.UiDensity
import com.nightfall.chess.data.local.prefs.UserSettings
import com.nightfall.chess.data.repository.NightfallRepository
import com.nightfall.chess.engine.BotCatalog
import com.nightfall.chess.engine.StockfishEngineManager
import com.nightfall.chess.ui.audio.NightfallHaptics
import com.nightfall.chess.ui.audio.SoundEvent
import com.nightfall.chess.ui.audio.SoundPlayer
import com.nightfall.chess.ui.board.InteractiveBoard
import com.nightfall.chess.ui.theme.BoardThemeCard
import com.nightfall.chess.ui.theme.BoardThemes
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.PieceSetCard
import com.nightfall.chess.ui.theme.NightfallPill
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTag
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SettingsCategoryScreen(
    categoryId: SettingsCategoryId,
    settings: UserSettings,
    repo: NightfallRepository,
    stockfish: StockfishEngineManager,
    soundPlayer: SoundPlayer,
    updateState: UpdateUiState = UpdateUiState(),
    onCheckUpdates: () -> Unit = {},
    onUpdateWorkerConfig: (Boolean, Int) -> Unit = { _, _ -> },
    onOpenUpdateCenter: () -> Unit = {},
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onOpenPgnManager: () -> Unit,
    onOpenCustomization: () -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    fun updateCustom(transform: (UserSettings) -> UserSettings) {
        onUpdateSettings { cur ->
            EngineLimits.clamp(transform(cur).copy(activeExperiencePreset = "custom"))
        }
    }

    if (categoryId == SettingsCategoryId.ABOUT) {
        AboutLicensesScreen(onBack = onBack, onOpenUpdateCenter = onOpenUpdateCenter)
        return
    }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = categoryId.title,
            subtitle = categoryId.subtitle,
            onBack = onBack,
        )
        when (categoryId) {
            SettingsCategoryId.APPEARANCE -> AppearanceCategoryPage(settings, ::updateCustom)
            SettingsCategoryId.BOARD_PIECES -> BoardPiecesCategoryPage(settings, ::updateCustom, onOpenCustomization)
            SettingsCategoryId.GAMEPLAY -> GameplayCategoryPage(settings, ::updateCustom)
            SettingsCategoryId.GAME_CLOCK -> GameClockCategoryPage(settings, ::updateCustom, onNotify)
            SettingsCategoryId.ENGINE -> EngineCategoryPage(settings, stockfish, ::updateCustom)
            SettingsCategoryId.ANALYSIS_REVIEW -> AnalysisReviewCategoryPage(settings, ::updateCustom)
            SettingsCategoryId.PUZZLES_TRAINING -> PuzzlesTrainingCategoryPage(settings, ::updateCustom)
            SettingsCategoryId.SOUND_HAPTICS -> SoundHapticsCategoryPage(settings, soundPlayer, ::updateCustom)
            SettingsCategoryId.NOTIFICATIONS -> NotificationsCategoryPage(
                settings = settings,
                updateState = updateState,
                onCheckUpdates = onCheckUpdates,
                onUpdateWorkerConfig = onUpdateWorkerConfig,
                onOpenUpdateCenter = onOpenUpdateCenter,
                onUpdate = ::updateCustom,
                onNotify = onNotify,
            )
            SettingsCategoryId.ACCESSIBILITY -> AccessibilityCategoryPage(settings, ::updateCustom)
            SettingsCategoryId.LANGUAGE_REGION -> LanguageRegionCategoryPage(settings, ::updateCustom)
            SettingsCategoryId.PRIVACY_DATA -> PrivacyDataCategoryPage(settings, repo, onOpenPgnManager, onNotify)
            SettingsCategoryId.STORAGE_PERFORMANCE -> StoragePerformanceCategoryPage(settings, repo, stockfish, onNotify)
            SettingsCategoryId.ADVANCED ->
                AdvancedCategoryPage(
                    settings = settings,
                    repo = repo,
                    stockfish = stockfish,
                    onUpdate = ::updateCustom,
                    onResetSettingsOnly = {
                        scope.launch { repo.resetSettingsOnly() }
                    },
                    onNotify = onNotify,
                )
            SettingsCategoryId.ABOUT -> Unit
        }
    }
}

@Composable
private fun AppearanceCategoryPage(
    settings: UserSettings,
    onUpdate: ((UserSettings) -> UserSettings) -> Unit,
) {
    val accentChoices = listOf(
        0xFF8B5CF6L to "Nightfall Purple",
        0xFFA855F7L to "Violet",
        0xFF3B82F6L to "Blue",
        0xFF10B981L to "Emerald",
        0xFFEF4444L to "Crimson",
        0xFFF59E0BL to "Gold",
    )
    var customHexInput by remember { mutableStateOf("8B5CF6") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SettingsPreviewCard(
                title = "Live Theme & Density Preview",
                subtitle = "Changes apply across every screen immediately",
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Sample Match Card", style = nfDisplay(15))
                        Text("${settings.themeMode.label} · ${settings.uiDensity.label} · Font ${(settings.fontScaleMultiplier * 100).roundToInt()}%", style = nfBody(12, color = NfColors.TextSecondary))
                    }
                    NightfallTag("ACTIVE", NfColors.ElectricPurple)
                }
            }
        }

        item {
            SettingsSection("Theme & Background") {
                SettingsSegmentedControl(
                    title = "Theme",
                    options = listOf(
                        ThemeMode.SYSTEM to "System",
                        ThemeMode.LIGHT to "Light",
                        ThemeMode.DARK to "Dark",
                        ThemeMode.AMOLED to "AMOLED",
                    ),
                    selected = settings.themeMode,
                    onSelect = { m -> onUpdate { it.copy(themeMode = m) } },
                )
                SettingsSegmentedControl(
                    title = "Background",
                    options = listOf(
                        BackgroundStyle.SOLID to "Solid",
                        BackgroundStyle.GRADIENT to "Gradient",
                        BackgroundStyle.ACCENT_WASH to "Accent Wash",
                    ),
                    selected = settings.backgroundStyle,
                    onSelect = { b -> onUpdate { it.copy(backgroundStyle = b) } },
                )
            }
        }

        item {
            SettingsSection("Accent Colors") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(accentChoices, key = { it.first }) { (hex, name) ->
                        val active = settings.accentColorHex == hex
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier =
                                Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (active) Color(hex).copy(alpha = 0.2f) else NfColors.SurfaceHigh)
                                    .border(1.5.dp, if (active) Color(hex) else NfColors.Border, RoundedCornerShape(10.dp))
                                    .clickable { onUpdate { it.copy(accentColorHex = hex) } }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            Box(Modifier.size(22.dp).clip(CircleShape).background(Color(hex)))
                            Spacer(Modifier.height(4.dp))
                            Text(name, style = nfBody(11, FontWeight.Bold))
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = customHexInput,
                        onValueChange = { raw -> customHexInput = raw.filter { it.isLetterOrDigit() }.take(6) },
                        label = { Text("Custom Hex (RRGGBB)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border),
                        modifier = Modifier.weight(1f),
                    )
                    NightfallSecondaryButton(
                        text = "Apply Hex",
                        onClick = {
                            if (customHexInput.length == 6) {
                                runCatching { ("FF$customHexInput").toLong(16) }.onSuccess { parsed ->
                                    onUpdate { it.copy(accentColorHex = parsed) }
                                }
                            }
                        },
                    )
                }
            }
        }

        item {
            SettingsSection("Layout & Typography") {
                SettingsSegmentedControl(
                    title = "Layout Density",
                    options = UiDensity.entries.map { it to it.label },
                    selected = settings.uiDensity,
                    onSelect = { d -> onUpdate { it.copy(uiDensity = d) } },
                )
                SettingsSegmentedControl(
                    title = "Typography Preset",
                    options = listOf(false to "Default Font", true to "Larger Text"),
                    selected = settings.largeText,
                    onSelect = { large -> onUpdate { it.copy(largeText = large) } },
                )
                SettingsSlider(
                    title = "Font Scale",
                    valueText = "${(settings.fontScaleMultiplier * 100).roundToInt()}%",
                    value = settings.fontScaleMultiplier,
                    valueRange = 0.85f..1.35f,
                    onValueChange = { scale -> onUpdate { it.copy(fontScaleMultiplier = (scale * 20f).roundToInt() / 20f) } },
                )
                SettingsSwitch("Bold Body Text", settings.boldText, { b -> onUpdate { it.copy(boldText = b) } })
            }
        }

        item {
            SettingsSection("Interface & Navigation Chrome") {
                SettingsSwitch("Show Animations", settings.animationSpeed > 0 && !settings.reduceMotion, { on ->
                    onUpdate { it.copy(animationSpeed = if (on) maxOf(it.animationSpeed, 2) else 0, reduceMotion = !on) }
                })
                SettingsSwitch("Reduce Animations", settings.reduceMotion, { r -> onUpdate { it.copy(reduceMotion = r) } })
                SettingsSwitch("Show Navigation Labels", settings.showNavLabels, { l -> onUpdate { it.copy(showNavLabels = l) } })
                SettingsSwitch("Compact Navigation", settings.compactNavigation, { c -> onUpdate { it.copy(compactNavigation = c) } })
                SettingsSwitch("Rounded Cards", settings.roundedCards, { r -> onUpdate { it.copy(roundedCards = r) } })
                SettingsSwitch("Haptic UI Feedback", settings.hapticUiFeedback, { h -> onUpdate { it.copy(hapticUiFeedback = h) } })
            }
        }
    }
}

@Composable
private fun BoardPiecesCategoryPage(
    settings: UserSettings,
    onUpdate: ((UserSettings) -> UserSettings) -> Unit,
    onOpenFullStudio: () -> Unit,
) {
    var previewPos by remember { mutableStateOf(Position.fromFen("r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3")) }
    val featuredBoardIds = listOf("tournament", "walnut", "obsidian_violet", "blue", "brown", "marble")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SettingsPreviewCard(
                title = "Live Interactive Board Preview",
                subtitle = "Test piece scale, indicators, coordinates & move interaction directly",
            ) {
                InteractiveBoard(
                    position = previewPos,
                    flipped = settings.boardOrientation == BoardOrientation.BLACK,
                    last = null,
                    arrows = emptyList(),
                    theme = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard, settings.customBoardLightHex, settings.customBoardDarkHex),
                    pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
                    showCoordinates = settings.showCoordinates,
                    coordinateStyle = settings.coordinateStyle,
                    legalIndicatorStyle = settings.legalIndicatorStyle,
                    animePieceThemeId = settings.animePieceThemeId,
                    highlightLast = settings.highlightLastMove,
                    highlightCheckSquare = settings.highlightCheckSquare,
                    showCaptureIndicators = settings.showCaptureIndicators,
                    pieceScale = settings.pieceScale,
                    largerCoordinates = settings.largerBoardCoordinates,
                    uppercaseCoordinates = settings.coordinateFormat == CoordinateFormat.UPPERCASE,
                    animationSpeed = settings.animationSpeed,
                    reducedMotion = settings.reduceMotion,
                    dragAndDropEnabled = settings.dragAndDrop,
                    tapToMoveEnabled = settings.tapToMove,
                    legalHintsEnabled = settings.showLegalHints,
                    moveConfirmation = settings.moveConfirmation,
                    autoQueen = settings.autoQueen,
                    onMove = { m -> previewPos = previewPos.play(m) },
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NightfallSecondaryButton("Reset Preview", { previewPos = Position.fromFen("r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3") }, Modifier.weight(1f), height = 38.dp)
                    NightfallSecondaryButton("Profile & Emoji Studio", onOpenFullStudio, Modifier.weight(1f), height = 38.dp)
                }
            }
        }

        item {
            SettingsSection("Board Themes", "Featured & full 26+ offline theme palette") {
                val orderedBoards = remember {
                    val top = featuredBoardIds.mapNotNull { id -> BoardThemes.boards.firstOrNull { it.id == id } }
                    val rest = BoardThemes.boards.filter { it.id !in featuredBoardIds }
                    top + rest
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(orderedBoards, key = { it.id }) { t ->
                        val selected = t.id == settings.boardThemeId && !settings.colorblindBoard
                        BoardThemeCard(
                            theme = t,
                            selected = selected,
                            onClick = { onUpdate { it.copy(boardThemeId = t.id, colorblindBoard = false) } },
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Custom Board Color Presets", style = nfBody(12, FontWeight.Bold, NfColors.Lavender))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        Triple("Silver Onyx", 0xFFE5E7EBL, 0xFF374151L),
                        Triple("Lavender Mist", 0xFFF3E8FFL, 0xFF6B21A8L),
                        Triple("Ivory Pine", 0xFFFEF3C7L, 0xFF166534L),
                    ).forEach { (lbl, lHex, dHex) ->
                        NightfallPill(
                            lbl,
                            settings.boardThemeId == "custom" && settings.customBoardDarkHex == dHex,
                            { onUpdate { it.copy(boardThemeId = "custom", customBoardLightHex = lHex, customBoardDarkHex = dHex, colorblindBoard = false) } },
                            Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        item {
            SettingsSection("Piece Sets & Nightfall Aura") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(BoardThemes.pieces, key = { it.id }) { ps ->
                        val selected = ps.id == settings.pieceSetId && settings.animePieceThemeId == "none"
                        PieceSetCard(
                            pieceSet = ps,
                            selected = selected,
                            onClick = { onUpdate { it.copy(pieceSetId = ps.id, animePieceThemeId = "none") } },
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CustomizationCatalog.animePieceThemes, key = { it.id }) { st ->
                        NightfallPill(
                            if (st.badgeSymbol.isBlank()) st.name else "${st.badgeSymbol} ${st.name}",
                            settings.animePieceThemeId == st.id,
                            { onUpdate { it.copy(animePieceThemeId = st.id) } },
                        )
                    }
                }
            }
        }

        item {
            SettingsSection("Board Behavior & Indicators") {
                SettingsSwitch("Show Legal Moves", settings.showLegalHints, { v -> onUpdate { it.copy(showLegalHints = v) } })
                SettingsSwitch("Show Possible Capture Indicators", settings.showCaptureIndicators, { v -> onUpdate { it.copy(showCaptureIndicators = v) } })
                SettingsSwitch("Highlight Last Move", settings.highlightLastMove, { v -> onUpdate { it.copy(highlightLastMove = v) } })
                SettingsSwitch("Highlight King in Check", settings.highlightCheckSquare, { v -> onUpdate { it.copy(highlightCheckSquare = v) } })
                SettingsSwitch("Show Move Hints & Best Arrows", settings.showEngineArrows, { v -> onUpdate { it.copy(showEngineArrows = v) } })
                SettingsSwitch("Show Coordinates", settings.coordinateStyle != CoordinateStyle.NONE, { on ->
                    onUpdate { it.copy(coordinateStyle = if (on) CoordinateStyle.INSIDE else CoordinateStyle.NONE, showCoordinates = on) }
                })
                SettingsSegmentedControl(
                    title = "Board Coordinates Position",
                    options = CoordinateStyle.entries.map { it to it.label },
                    selected = settings.coordinateStyle,
                    onSelect = { st -> onUpdate { it.copy(coordinateStyle = st, showCoordinates = st != CoordinateStyle.NONE) } },
                )
            }
        }

        item {
            SettingsSection("Input, Perspective & Sizing") {
                val inputMode = when {
                    settings.dragAndDrop && settings.tapToMove -> "BOTH"
                    settings.dragAndDrop -> "DRAG"
                    else -> "TAP"
                }
                SettingsSegmentedControl(
                    title = "Tap or Drag to Move",
                    options = listOf("DRAG" to "Drag", "TAP" to "Tap", "BOTH" to "Tap + Drag"),
                    selected = inputMode,
                    onSelect = { mode ->
                        onUpdate {
                            it.copy(
                                dragAndDrop = mode == "DRAG" || mode == "BOTH",
                                tapToMove = mode == "TAP" || mode == "BOTH",
                            )
                        }
                    },
                )
                SettingsSwitch("Confirm Moves", settings.moveConfirmation, { v -> onUpdate { it.copy(moveConfirmation = v) } })
                SettingsSwitch("Board Animation", settings.animationSpeed > 0, { on ->
                    onUpdate { it.copy(animationSpeed = if (on) maxOf(it.animationSpeed, 2) else 0) }
                })
                SettingsSegmentedControl(
                    title = "Animation Speed",
                    options = listOf(0 to "Off", 1 to "Slow", 2 to "Normal", 3 to "Fast"),
                    selected = settings.animationSpeed,
                    onSelect = { sp -> onUpdate { it.copy(animationSpeed = sp) } },
                )
                SettingsSwitch("Flip Board Automatically", settings.boardOrientation == BoardOrientation.AUTO, { auto ->
                    onUpdate { it.copy(boardOrientation = if (auto) BoardOrientation.AUTO else BoardOrientation.WHITE) }
                }, "Automatically places your pieces at the bottom")
                SettingsSegmentedControl(
                    title = "Board Perspective / Orientation",
                    options = BoardOrientation.entries.map { it to it.label },
                    selected = settings.boardOrientation,
                    onSelect = { o -> onUpdate { it.copy(boardOrientation = o) } },
                )
                SettingsSlider(
                    title = "Piece Scale",
                    valueText = "${(settings.pieceScale * 100).roundToInt()}%",
                    value = settings.pieceScale,
                    valueRange = 0.72f..0.98f,
                    onValueChange = { sc -> onUpdate { it.copy(pieceScale = (sc * 50f).roundToInt() / 50f) } },
                )
            }
        }
    }
}

@Composable
private fun GameplayCategoryPage(
    settings: UserSettings,
    onUpdate: ((UserSettings) -> UserSettings) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SettingsSection("Match Defaults") {
                val botLabel = BotCatalog.botById(settings.defaultBotId).let { "${it.name} (${it.rating})" }
                SettingsDropdown(
                    title = "Default Opponent",
                    selectedLabel = botLabel,
                    options = BotCatalog.bots.take(24).map { it.id to "${it.name} (${it.rating})" },
                    onSelect = { id -> onUpdate { it.copy(defaultBotId = id) } },
                )
                val timeLabel = TimeControlPreset.byId(settings.defaultTimePresetId).label
                SettingsDropdown(
                    title = "Default Time Control",
                    selectedLabel = timeLabel,
                    options = TimeControlPreset.presets.map { it.id to "${it.category.label}: ${it.label}" },
                    onSelect = { id -> onUpdate { it.copy(defaultTimePresetId = id) } },
                )
                SettingsSegmentedControl(
                    title = "Default Game Mode",
                    options = DefaultGameModePref.entries.map { it to it.label },
                    selected = settings.defaultGameMode,
                    onSelect = { mode -> onUpdate { it.copy(defaultGameMode = mode) } },
                )
            }
        }

        item {
            SettingsSection("Rules, Confirmations & Premoves") {
                SettingsSwitch("Confirm Resignation", settings.confirmResignation, { v -> onUpdate { it.copy(confirmResignation = v) } })
                SettingsSwitch("Confirm Draw Offer", settings.confirmDrawOffer, { v -> onUpdate { it.copy(confirmDrawOffer = v) } })
                SettingsSwitch("Auto Queen Promotion", settings.autoQueen, { v -> onUpdate { it.copy(autoQueen = v) } })
                SettingsSwitch("Ask Before Promotion", !settings.autoQueen, { ask -> onUpdate { it.copy(autoQueen = !ask) } })
                SettingsSwitch(
                    "Allow Takebacks in Casual Games",
                    settings.allowCasualTakebacks,
                    { v -> onUpdate { it.copy(allowCasualTakebacks = v) } },
                    "Disabled automatically during competitive Ranked matches to protect rating integrity",
                )
                SettingsSwitch("Enable Premoves", settings.enablePremoves, { v -> onUpdate { it.copy(enablePremoves = v) } })
                SettingsSwitch(
                    "Premove Confirmation",
                    settings.premoveConfirmation,
                    { v -> onUpdate { it.copy(premoveConfirmation = v) } },
                    "Stage queued pre-moves and tap Confirm when bot finishes",
                    enabled = settings.enablePremoves,
                )
            }
        }

        item {
            SettingsSection("Board HUD, Review & Saving") {
                SettingsSwitch("Show Move History", settings.showMoveHistory, { v -> onUpdate { it.copy(showMoveHistory = v) } })
                SettingsSwitch("Show Captured Pieces", settings.showCapturedPieces, { v -> onUpdate { it.copy(showCapturedPieces = v) } })
                SettingsSwitch("Show Material Advantage", settings.showMaterialAdvantage, { v -> onUpdate { it.copy(showMaterialAdvantage = v) } })
                SettingsSwitch("Show Game Result Animation", settings.boardEffectsEnabled, { v -> onUpdate { it.copy(boardEffectsEnabled = v) } })
                SettingsSegmentedControl(
                    title = "Result Celebration Style",
                    options = VictoryAnimationStyle.entries.map { it to it.label.substringBefore(" ") },
                    selected = settings.victoryAnimation,
                    onSelect = { st -> onUpdate { it.copy(victoryAnimation = st) } },
                )
                SettingsSwitch("Automatically Open Game Review", settings.autoOpenReview, { v -> onUpdate { it.copy(autoOpenReview = v) } })
                SettingsSwitch(
                    "Save Every Game Automatically",
                    settings.autoSaveGames,
                    { v -> onUpdate { it.copy(autoSaveGames = v) } },
                    "Rated games always save for ELO history; controls unrated casual games",
                )
            }
        }
    }
}

@Composable
private fun GameClockCategoryPage(
    settings: UserSettings,
    onUpdate: ((UserSettings) -> UserSettings) -> Unit,
    onNotify: (String) -> Unit,
) {
    val savedPresets = remember(settings.customClockPresetsJson) { SettingsCodec.decodeClockPresets(settings.customClockPresetsJson) }
    var presetTitle by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SettingsSection("Default & Custom Time Control") {
                SettingsDropdown(
                    title = "Default Time Control",
                    selectedLabel = TimeControlPreset.byId(settings.defaultTimePresetId).label,
                    options = TimeControlPreset.presets.map { it.id to "${it.category.label}: ${it.label}" },
                    onSelect = { id -> onUpdate { it.copy(defaultTimePresetId = id) } },
                )
                SettingsSlider(
                    title = "Custom Base Time",
                    valueText = "${settings.customBaseMinutes} min",
                    value = settings.customBaseMinutes.toFloat(),
                    valueRange = 1f..60f,
                    onValueChange = { m -> onUpdate { it.copy(customBaseMinutes = m.roundToInt()) } },
                )
                SettingsSlider(
                    title = "Increment",
                    valueText = "+${settings.customIncrementSec} sec",
                    value = settings.customIncrementSec.toFloat(),
                    valueRange = 0f..30f,
                    onValueChange = { inc -> onUpdate { it.copy(customIncrementSec = inc.roundToInt()) } },
                )
                SettingsSlider(
                    title = "Delay",
                    valueText = "${settings.customDelaySec} sec",
                    value = settings.customDelaySec.toFloat(),
                    valueRange = 0f..15f,
                    onValueChange = { d -> onUpdate { it.copy(customDelaySec = d.roundToInt()) } },
                )
                OutlinedTextField(
                    value = presetTitle,
                    onValueChange = { presetTitle = it },
                    label = { Text("Custom Preset Name (optional)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                )
                NightfallPrimaryButton(
                    text = "Save Custom Clock Preset (${settings.customBaseMinutes}+${settings.customIncrementSec})",
                    onClick = {
                        val name = presetTitle.trim().ifBlank { "${settings.customBaseMinutes}+${settings.customIncrementSec}" }
                        val newPreset = CustomClockPreset(
                            id = "cp_${System.currentTimeMillis()}",
                            name = name,
                            baseMinutes = settings.customBaseMinutes,
                            incrementSec = settings.customIncrementSec,
                            delaySec = settings.customDelaySec,
                        )
                        val updated = (savedPresets + newPreset).takeLast(12)
                        onUpdate { it.copy(customClockPresetsJson = SettingsCodec.encodeClockPresets(updated)) }
                        presetTitle = ""
                        onNotify("Saved custom preset: ${newPreset.name}")
                    },
                    height = 44.dp,
                )
                if (savedPresets.isNotEmpty()) {
                    Text("Saved Presets (tap to apply, long list scrolls)", style = nfBody(12, FontWeight.Bold, NfColors.Lavender))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(savedPresets, key = { it.id }) { p ->
                            NightfallPill(
                                text = "${p.name} · ${p.label}",
                                selected = p.baseMinutes == settings.customBaseMinutes && p.incrementSec == settings.customIncrementSec && p.delaySec == settings.customDelaySec,
                                onClick = {
                                    onUpdate {
                                        it.copy(
                                            customBaseMinutes = p.baseMinutes,
                                            customIncrementSec = p.incrementSec,
                                            customDelaySec = p.delaySec,
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }

        item {
            SettingsSection("Clock Display & Warnings") {
                SettingsSegmentedControl(
                    title = "Clock Position",
                    options = ClockPosition.entries.map { it to it.label },
                    selected = settings.clockPosition,
                    onSelect = { pos -> onUpdate { it.copy(clockPosition = pos) } },
                )
                SettingsSlider(
                    title = "Clock Font Size",
                    valueText = "${(settings.clockFontScale * 100).roundToInt()}%",
                    value = settings.clockFontScale,
                    valueRange = 0.85f..1.40f,
                    onValueChange = { s -> onUpdate { it.copy(clockFontScale = (s * 20f).roundToInt() / 20f) } },
                )
                SettingsSwitch("Low Time Warning", settings.lowTimeWarningEnabled, { v -> onUpdate { it.copy(lowTimeWarningEnabled = v) } })
                SettingsSlider(
                    title = "Low Time Threshold",
                    valueText = "${settings.lowTimeThresholdSec} sec",
                    value = settings.lowTimeThresholdSec.toFloat(),
                    valueRange = 5f..60f,
                    onValueChange = { s -> onUpdate { it.copy(lowTimeThresholdSec = (s / 5f).roundToInt() * 5) } },
                    enabled = settings.lowTimeWarningEnabled,
                )
                SettingsSwitch("Clock Sound", settings.clockSoundEnabled, { v -> onUpdate { it.copy(clockSoundEnabled = v) } })
                SettingsSwitch("Clock Vibration", settings.clockVibrationEnabled, { v -> onUpdate { it.copy(clockVibrationEnabled = v) } })
                SettingsSwitch("Show Opponent Clock", settings.showOpponentClock, { v -> onUpdate { it.copy(showOpponentClock = v) } })
                SettingsSwitch("Show Move Time", settings.showMoveTimes, { v -> onUpdate { it.copy(showMoveTimes = v) } })
            }
        }
    }
}

@Composable
private fun EngineCategoryPage(
    settings: UserSettings,
    stockfish: StockfishEngineManager,
    onUpdate: ((UserSettings) -> UserSettings) -> Unit,
) {
    val bounds = remember { EngineLimits.detect() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SettingsPreviewCard(
                title = "Device Stockfish Capabilities",
                subtitle = "Settings are clamped automatically to avoid CPU/RAM overload",
            ) {
                StatRow("Engine Binary", if (stockfish.isAvailable()) "Stockfish 17.1 NNUE Ready" else "Binary Missing")
                StatRow("CPU Cores Detected", "${bounds.cpuCores} cores (safe max ${bounds.maxSafeThreads} threads)")
                StatRow("JVM Heap Ceiling", "${bounds.totalRamMb} MB (safe max ${bounds.maxSafeHashMb} MB hash)")
            }
        }

        item {
            SettingsSection("Engine Configuration") {
                SettingsSwitch("Engine Enabled", settings.engineEnabled, { v -> onUpdate { it.copy(engineEnabled = v) } }, "Toggles automatic Stockfish search in Analysis Board")
                SettingsDropdown(
                    title = "Default Engine",
                    selectedLabel = if (settings.defaultEngineId == "stockfish_17_1") "Stockfish 17.1 (NNUE Local)" else "Lightweight Fallback",
                    options = listOf("stockfish_17_1" to "Stockfish 17.1 (NNUE Local)"),
                    onSelect = { id -> onUpdate { it.copy(defaultEngineId = id) } },
                )
                SettingsSlider(
                    title = "Analysis Depth",
                    valueText = "Depth ${settings.stockfishDepth}",
                    value = settings.stockfishDepth.toFloat(),
                    valueRange = bounds.minDepth.toFloat()..bounds.maxDepth.toFloat(),
                    onValueChange = { d -> onUpdate { it.copy(stockfishDepth = d.roundToInt()) } },
                    enabled = settings.engineEnabled,
                )
                SettingsSlider(
                    title = "Multi-PV Count",
                    valueText = "${settings.multiPvLines} lines",
                    value = settings.multiPvLines.toFloat(),
                    valueRange = 1f..bounds.maxMultiPv.toFloat(),
                    onValueChange = { n -> onUpdate { it.copy(multiPvLines = n.roundToInt()) } },
                    enabled = settings.engineEnabled,
                )
                SettingsSlider(
                    title = "Threads (Safe Max ${bounds.maxSafeThreads})",
                    valueText = "${settings.stockfishThreads} threads",
                    value = settings.stockfishThreads.toFloat(),
                    valueRange = 1f..bounds.maxSafeThreads.toFloat(),
                    onValueChange = { t -> onUpdate { it.copy(stockfishThreads = t.roundToInt()) } },
                    enabled = settings.engineEnabled,
                )
                SettingsSlider(
                    title = "Hash Memory (Safe Max ${bounds.maxSafeHashMb} MB)",
                    valueText = "${settings.stockfishHashMb} MB",
                    value = settings.stockfishHashMb.toFloat(),
                    valueRange = 16f..bounds.maxSafeHashMb.toFloat(),
                    onValueChange = { h -> onUpdate { it.copy(stockfishHashMb = (h / 16f).roundToInt() * 16) } },
                    enabled = settings.engineEnabled,
                )
                SettingsSlider(
                    title = "Analysis Time Limit",
                    valueText = if (settings.stockfishTimeMs > 0) "${settings.stockfishTimeMs} ms" else "Depth only",
                    value = settings.stockfishTimeMs.toFloat(),
                    valueRange = 0f..5000f,
                    onValueChange = { t -> onUpdate { it.copy(stockfishTimeMs = (t / 100f).roundToInt() * 100) } },
                    enabled = settings.engineEnabled,
                )
            }
        }

        item {
            SettingsSection("Engine Lines & Lifecycle") {
                SettingsSwitch("Show Evaluation Bar", settings.evalBarEnabled, { v -> onUpdate { it.copy(evalBarEnabled = v) } })
                SettingsSwitch("Show Principal Variation", settings.showPvLines, { v -> onUpdate { it.copy(showPvLines = v) } })
                SettingsSwitch("Show Engine Lines", settings.showEngineLines, { v -> onUpdate { it.copy(showEngineLines = v) } })
                SettingsSwitch("Automatically Analyze Completed Games", settings.autoAnalyzeCompleted, { v -> onUpdate { it.copy(autoAnalyzeCompleted = v) } })
                SettingsSegmentedControl(
                    title = "Engine Restart Behavior",
                    options = EngineRestartMode.entries.map { it to it.label },
                    selected = settings.engineRestartMode,
                    onSelect = { m -> onUpdate { it.copy(engineRestartMode = m) } },
                )
            }
        }
    }
}

@Composable
private fun AnalysisReviewCategoryPage(
    settings: UserSettings,
    onUpdate: ((UserSettings) -> UserSettings) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SettingsSection("Game Review Engine Settings") {
                SettingsSlider(
                    title = "Default Analysis Depth",
                    valueText = "Depth ${settings.reviewAnalysisDepth}",
                    value = settings.reviewAnalysisDepth.toFloat(),
                    valueRange = 8f..18f,
                    onValueChange = { d -> onUpdate { it.copy(reviewAnalysisDepth = d.roundToInt()) } },
                )
                SettingsSlider(
                    title = "Multi-PV Lines",
                    valueText = "${settings.multiPvLines} lines",
                    value = settings.multiPvLines.toFloat(),
                    valueRange = 1f..5f,
                    onValueChange = { n -> onUpdate { it.copy(multiPvLines = n.roundToInt()) } },
                )
                SettingsSwitch("Automatic Game Review", settings.autoOpenReview, { v -> onUpdate { it.copy(autoOpenReview = v) } }, "Opens Game Review automatically after finished Standard games")
                SettingsSwitch("Review Animation", settings.reviewAnimationEnabled, { v -> onUpdate { it.copy(reviewAnimationEnabled = v) } })
            }
        }

        item {
            SettingsSection("Displayed Review Elements") {
                SettingsSwitch("Show Evaluation Graph", settings.showEvalGraph, { v -> onUpdate { it.copy(showEvalGraph = v) } })
                SettingsSwitch("Show Move Classifications", settings.showMoveClassifications, { v -> onUpdate { it.copy(showMoveClassifications = v) } })
                SettingsSwitch("Show Best Move Arrows", settings.showEngineArrows, { v -> onUpdate { it.copy(showEngineArrows = v) } })
                SettingsSwitch("Show Mistakes", settings.highlightMistakes, { v -> onUpdate { it.copy(highlightMistakes = v) } })
                SettingsSwitch("Show Blunders", settings.highlightBlunders, { v -> onUpdate { it.copy(highlightBlunders = v) } })
                SettingsSwitch("Show Brilliant Moves", settings.highlightBrilliants, { v -> onUpdate { it.copy(highlightBrilliants = v) } })
                SettingsSwitch("Show Opening Information", settings.showOpeningInfo, { v -> onUpdate { it.copy(showOpeningInfo = v) } })
                SettingsSwitch("Show Accuracy", settings.showAccuracyScore, { v -> onUpdate { it.copy(showAccuracyScore = v) } })
            }
        }

        item {
            SettingsSection("Coach Explanations & Persona") {
                SettingsSwitch("Coach Explanations", settings.coachEnabled, { v -> onUpdate { it.copy(coachEnabled = v) } })
                val curPersona = CoachPersonaCatalog.byId(settings.selectedCoachId)
                SettingsDropdown(
                    title = "Default Coach Persona",
                    selectedLabel = "${curPersona.glyph} ${curPersona.name} · ${curPersona.focusTag}",
                    options = CoachPersonaCatalog.all.map { it.id to "${it.glyph} ${it.name} (${it.focusTag})" },
                    onSelect = { id -> onUpdate { it.copy(selectedCoachId = id) } },
                )
            }
        }
    }
}

@Composable
private fun PuzzlesTrainingCategoryPage(
    settings: UserSettings,
    onUpdate: ((UserSettings) -> UserSettings) -> Unit,
) {
    val themes = listOf(
        "" to "All Themes",
        "fork" to "Fork",
        "pin" to "Pin",
        "mate" to "Checkmate",
        "sacrifice" to "Sacrifice",
        "endgame" to "Endgame",
        "discoveredAttack" to "Discovered Attack",
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SettingsSection("Puzzle Matching & Behavior") {
                SettingsSegmentedControl(
                    title = "Puzzle Difficulty",
                    options = listOf(-150 to "Easier (-150)", 0 to "Balanced", 150 to "Harder (+150)"),
                    selected = settings.puzzleDifficultyOffset,
                    onSelect = { off -> onUpdate { it.copy(puzzleDifficultyOffset = off) } },
                )
                val themeLabel = themes.firstOrNull { it.first == settings.preferredPuzzleTheme }?.second ?: "All Themes"
                SettingsDropdown(
                    title = "Puzzle Theme Preference",
                    selectedLabel = themeLabel,
                    options = themes,
                    onSelect = { th -> onUpdate { it.copy(preferredPuzzleTheme = th) } },
                )
                SettingsSwitch("Puzzle Sound", settings.puzzleSoundEnabled, { v -> onUpdate { it.copy(puzzleSoundEnabled = v) } })
                SettingsSwitch("Puzzle Hints", settings.puzzleHintsEnabled, { v -> onUpdate { it.copy(puzzleHintsEnabled = v) } })
                SettingsSwitch("Show Solution Explanation", settings.showSolutionExplanation, { v -> onUpdate { it.copy(showSolutionExplanation = v) } })
                SettingsSwitch("Auto Advance Solved Puzzles", settings.puzzleAutoAdvance, { v -> onUpdate { it.copy(puzzleAutoAdvance = v) } })
            }
        }

        item {
            SettingsSection("Coordinate Reflex & Training Studio") {
                SettingsSwitch("Training Timer", settings.trainingTimerEnabled, { v -> onUpdate { it.copy(trainingTimerEnabled = v) } }, "Starts Coordinate Reflex timed by default when on")
                val curReflex = CoordinateReflexTier.entries.firstOrNull { it.name == settings.defaultReflexTier } ?: CoordinateReflexTier.FOUNDATION
                SettingsDropdown(
                    title = "Coordinate Trainer Difficulty",
                    selectedLabel = "${curReflex.title} (Level ${curReflex.level})",
                    options = CoordinateReflexTier.entries.map { it.name to "Lv.${it.level} ${it.title} (${it.durationSec}s)" },
                    onSelect = { id -> onUpdate { it.copy(defaultReflexTier = id) } },
                )
                SettingsSegmentedControl(
                    title = "Training Orientation",
                    options = BoardOrientation.entries.map { it to it.label },
                    selected = settings.trainingOrientation,
                    onSelect = { o -> onUpdate { it.copy(trainingOrientation = o) } },
                )
                SettingsSwitch("Daily Training Reminder", settings.notifyDailyTraining, { v -> onUpdate { it.copy(notifyDailyTraining = v) } })
                SettingsSwitch("Save Training Progress", settings.saveTrainingProgress, { v -> onUpdate { it.copy(saveTrainingProgress = v) } })
            }
        }
    }
}

@Composable
private fun SoundHapticsCategoryPage(
    settings: UserSettings,
    soundPlayer: SoundPlayer,
    onUpdate: ((UserSettings) -> UserSettings) -> Unit,
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SettingsSection("Sound Pack & Master Volume") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SoundPlayer.sets, key = { it.first }) { (id, name) ->
                        NightfallPill(
                            text = name,
                            selected = settings.soundSetId == id,
                            onClick = {
                                val next = settings.copy(soundSetId = id)
                                onUpdate { next }
                                soundPlayer.playPreview(next)
                            },
                        )
                    }
                }
                SettingsSlider(
                    title = "Master Volume",
                    valueText = "${(settings.soundVolume * 100).roundToInt()}%",
                    value = settings.soundVolume,
                    valueRange = 0f..1f,
                    onValueChange = { v -> onUpdate { it.copy(soundVolume = v) } },
                )
                Text("Preview Audio Events", style = nfBody(12, FontWeight.Bold, NfColors.Lavender))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        SoundEvent.Move to "Move",
                        SoundEvent.Capture to "Capture",
                        SoundEvent.Check to "Check",
                        SoundEvent.End to "End",
                    ).forEach { (ev, lbl) ->
                        NightfallSecondaryButton(
                            text = lbl,
                            onClick = {
                                soundPlayer.playEventPreview(ev, settings)
                                NightfallHaptics.pulse(context, settings)
                            },
                            modifier = Modifier.weight(1f),
                            height = 38.dp,
                        )
                    }
                }
            }
        }

        item {
            SettingsSection("Individual Sound Events") {
                SettingsSwitch("Master Gameplay Audio", settings.playSounds, { v -> onUpdate { it.copy(playSounds = v) } })
                SettingsSwitch("Move Sound", settings.moveSounds, { v -> onUpdate { it.copy(moveSounds = v) } }, enabled = settings.playSounds)
                SettingsSwitch("Capture Sound", settings.captureSounds, { v -> onUpdate { it.copy(captureSounds = v) } }, enabled = settings.playSounds)
                SettingsSwitch("Check Sound", settings.checkSounds, { v -> onUpdate { it.copy(checkSounds = v) } }, enabled = settings.playSounds)
                SettingsSwitch("Checkmate Sound", settings.checkmateSounds, { v -> onUpdate { it.copy(checkmateSounds = v) } }, enabled = settings.playSounds)
                SettingsSwitch("Game Start Sound", settings.gameStartSounds, { v -> onUpdate { it.copy(gameStartSounds = v) } }, enabled = settings.playSounds)
                SettingsSwitch("Game End Sound", settings.gameEndSounds, { v -> onUpdate { it.copy(gameEndSounds = v) } }, enabled = settings.playSounds)
                SettingsSwitch("Button Sound", settings.interfaceSounds, { v -> onUpdate { it.copy(interfaceSounds = v) } }, enabled = settings.playSounds)
                SettingsSwitch("Notification Sound", settings.notificationSounds, { v -> onUpdate { it.copy(notificationSounds = v) } }, enabled = settings.playSounds)
            }
        }

        item {
            SettingsSection("Haptic Feedback & Intensity") {
                SettingsSwitch("Haptic Feedback", settings.hapticFeedback, { v -> onUpdate { it.copy(hapticFeedback = v) } })
                SettingsSegmentedControl(
                    title = "Vibration Intensity",
                    options = listOf(1 to "Light", 2 to "Medium", 3 to "Strong"),
                    selected = settings.hapticIntensity,
                    onSelect = { lvl ->
                        val next = settings.copy(hapticIntensity = lvl)
                        onUpdate { next }
                        NightfallHaptics.pulse(context, next)
                    },
                )
            }
        }
    }
}
