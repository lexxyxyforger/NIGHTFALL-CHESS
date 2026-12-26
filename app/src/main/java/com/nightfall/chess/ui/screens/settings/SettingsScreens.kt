package com.nightfall.chess.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nightfall.chess.BuildConfig
import com.nightfall.chess.core.settings.SettingsCategoryId
import com.nightfall.chess.core.settings.SettingsPresets
import com.nightfall.chess.core.settings.SettingsSearchCatalog
import com.nightfall.chess.data.local.prefs.UserSettings
import com.nightfall.chess.data.repository.NightfallRepository
import com.nightfall.chess.engine.StockfishProcess
import com.nightfall.chess.ui.theme.BoardThemes
import com.nightfall.chess.ui.theme.EmptyStateCard
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallEmblem
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTag
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground
import kotlinx.coroutines.launch

private fun SettingsCategoryId.iconAndAccent(): Pair<ImageVector, Color> =
    when (this) {
        SettingsCategoryId.APPEARANCE -> Icons.Rounded.Palette to NfColors.ElectricPurple
        SettingsCategoryId.BOARD_PIECES -> Icons.Rounded.GridOn to NfColors.Emerald
        SettingsCategoryId.GAMEPLAY -> Icons.Rounded.SportsEsports to NfColors.Lavender
        SettingsCategoryId.GAME_CLOCK -> Icons.Rounded.Timer to NfColors.Cyan
        SettingsCategoryId.ENGINE -> Icons.Rounded.Memory to NfColors.Amber
        SettingsCategoryId.ANALYSIS_REVIEW -> Icons.Rounded.Analytics to NfColors.ElectricPurple
        SettingsCategoryId.PUZZLES_TRAINING -> Icons.Rounded.Extension to NfColors.Emerald
        SettingsCategoryId.SOUND_HAPTICS -> Icons.AutoMirrored.Rounded.VolumeUp to NfColors.Cyan
        SettingsCategoryId.NOTIFICATIONS -> Icons.Rounded.Notifications to NfColors.Amber
        SettingsCategoryId.ACCESSIBILITY -> Icons.Rounded.AccessibilityNew to NfColors.Lavender
        SettingsCategoryId.LANGUAGE_REGION -> Icons.Rounded.Language to NfColors.ElectricPurple
        SettingsCategoryId.PRIVACY_DATA -> Icons.Rounded.Shield to NfColors.Emerald
        SettingsCategoryId.STORAGE_PERFORMANCE -> Icons.Rounded.Storage to NfColors.Cyan
        SettingsCategoryId.ADVANCED -> Icons.Rounded.Build to NfColors.Amber
        SettingsCategoryId.ABOUT -> Icons.Rounded.Info to NfColors.TextSecondary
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
    onOpenCategory: (SettingsCategoryId) -> Unit = {},
    onOpenExperienceCenter: () -> Unit = {},
    onOpenUpdateCenter: () -> Unit = {},
    updateAvailableBadge: String? = null,
    onBack: (() -> Unit)? = null,
) {
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var confirmResetSettings by remember { mutableStateOf(false) }

    val searchHits = remember(query) { SettingsSearchCatalog.search(query) }
    val activePresetTitle = remember(settings.activeExperiencePreset) {
        SettingsPresets.all.firstOrNull { it.id == settings.activeExperiencePreset }?.title ?: "Custom Preset"
    }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Settings Center",
            subtitle = "Offline Preferences, Engine, Board, Clocks & Data",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                SettingsSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                )
            }

            if (query.isNotBlank()) {
                item {
                    Text(
                        "${searchHits.size} matching setting group(s)",
                        style = nfBody(12, FontWeight.Bold, NfColors.Lavender),
                    )
                }
                if (searchHits.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Matching Settings",
                            subtitle = "Try keywords such as AMOLED, Stockfish, clock, premove, TalkBack, PGN, or cache.",
                            actionLabel = "Clear Search",
                            onAction = { query = "" },
                        )
                    }
                } else {
                    items(searchHits, key = { it.id }) { hit ->
                        val (icon, accent) = hit.category.iconAndAccent()
                        val curVal = hit.currentValue(settings)
                        SettingsCategoryCard(
                            title = hit.title,
                            subtitle = "${hit.category.title}: ${hit.description}",
                            icon = icon,
                            badgeValue = if (curVal.isNotBlank()) "Current: $curVal" else "Open ${hit.category.title}",
                            accent = accent,
                            onClick = {
                                if (hit.category == SettingsCategoryId.ABOUT) onOpenAbout()
                                else onOpenCategory(hit.category)
                            },
                        )
                    }
                }
            } else {
                item {
                    SettingsPreviewCard(
                        title = "Active Configuration Summary",
                        subtitle = "$activePresetTitle · 100% Free & Offline",
                    ) {
                        val boardName = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard).name
                        val pieceName = BoardThemes.pieceSetById(settings.pieceSetId).name
                        Text(
                            "${settings.themeMode.label} · $boardName · $pieceName",
                            style = nfBody(13, FontWeight.Bold, NfColors.Lavender),
                        )
                        Text(
                            if (settings.engineEnabled) "Stockfish Depth ${settings.stockfishDepth} · ${settings.stockfishThreads} Threads · ${settings.stockfishHashMb} MB Hash"
                            else "Local Engine Disabled (Manual Study Mode)",
                            style = nfBody(12, color = NfColors.TextSecondary),
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NightfallSecondaryButton(
                                text = "Configure Presets",
                                onClick = onOpenExperienceCenter,
                                modifier = Modifier.weight(1f),
                            )
                            NightfallSecondaryButton(
                                text = "Customize Profile",
                                onClick = onOpenThemeStudio,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                item {
                    NightfallCard(onClick = onOpenUpdateCenter, highlighted = updateAvailableBadge != null) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = NfColors.ElectricPurple)
                                Spacer(Modifier.size(10.dp))
                                Column {
                                    Text("GitHub Update Center", style = nfDisplay(15))
                                    Text(
                                        if (updateAvailableBadge != null) "Update v$updateAvailableBadge ready from lexxyxyforger/NIGHTFALL-CHESS"
                                        else "v${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE}) · Check releases & checksums",
                                        style = nfBody(12, color = NfColors.TextSecondary),
                                    )
                                }
                            }
                            NightfallTag(
                                if (updateAvailableBadge != null) "Update" else "Up to Date",
                                if (updateAvailableBadge != null) NfColors.Emerald else NfColors.Cyan,
                            )
                        }
                    }
                }

                item {
                    NightfallCard(onClick = onOpenExperienceCenter) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.Tune, contentDescription = null, tint = NfColors.ElectricPurple)
                                Spacer(Modifier.size(10.dp))
                                Column {
                                    Text("Nightfall Experience Presets", style = nfDisplay(15))
                                    Text("Competitive, Tactical, Learning & Custom (diff preview)", style = nfBody(12, color = NfColors.TextSecondary))
                                }
                            }
                            NightfallTag(activePresetTitle.removeSuffix(" Preset"), NfColors.ElectricPurple)
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(2.dp))
                    Text("All Settings Categories", style = nfDisplay(15, NfColors.Lavender))
                }

                items(SettingsCategoryId.entries, key = { it.id }) { cat ->
                    val (icon, accent) = cat.iconAndAccent()
                    SettingsCategoryCard(
                        title = cat.title,
                        subtitle = cat.subtitle,
                        icon = icon,
                        badgeValue = cat.summary(settings),
                        accent = accent,
                        onClick = {
                            if (cat == SettingsCategoryId.ABOUT) onOpenAbout()
                            else onOpenCategory(cat)
                        },
                    )
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    NightfallSecondaryButton(
                        text = "Reset All Settings to Defaults",
                        onClick = { confirmResetSettings = true },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (confirmResetSettings) {
        SettingsResetDialog(
            title = "Reset Settings Center Preferences?",
            message = "Restores theme, board, gameplay, clock, Stockfish, audio, and accessibility settings to defaults. Your saved games and local ratings stay intact.",
            confirmLabel = "Reset Preferences",
            onDismiss = { confirmResetSettings = false },
            onConfirm = {
                confirmResetSettings = false
                scope.launch {
                    repo.resetSettingsOnly()
                    onNotify("All preferences restored to defaults")
                }
            },
        )
    }
}

@Composable
fun AboutLicensesScreen(
    onBack: () -> Unit,
    onOpenUpdateCenter: () -> Unit = {},
) {
    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(title = "About NIGHTFALL CHESS", subtitle = "v${BuildConfig.VERSION_NAME} · GPL-3.0 & Open-Source Notices", onBack = onBack)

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
                            Text("Version ${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE}) · 100% Offline", style = nfBody(12, color = NfColors.ElectricPurple))
                            Text("Device ABIs: ${StockfishProcess.supportedAbisSummary()}", style = nfBody(11, color = NfColors.TextSecondary))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    NightfallSecondaryButton(
                        text = "Open GitHub Update Center",
                        onClick = onOpenUpdateCenter,
                        modifier = Modifier.fillMaxWidth(),
                    )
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
                    Text("• Stockfish 17.1 Chess Engine (GPL-3.0, stockfishchess.org)", style = nfBody(12))
                    Text("• SonderChess v2.1.0 Research Reference (GPL-3.0)", style = nfBody(12))
                    Text("• Lichess Opening Book (7,981 lines, CC0 1.0)", style = nfBody(12))
                    Text("• Lichess Puzzle Database (46,345 puzzles, CC0 1.0)", style = nfBody(12))
                    Text("• Piece Sets: RhosGFX/Warm/Neo (CC0), Chessnut (Apache 2.0), Spatial (MIT), Classic & Merida (GPL-2.0+), Mono (GPL-3.0+)", style = nfBody(12))
                    Text("• Fonts: Montserrat & Roboto (SIL Open Font License 1.1)", style = nfBody(12))
                }
            }
        }
    }
}
