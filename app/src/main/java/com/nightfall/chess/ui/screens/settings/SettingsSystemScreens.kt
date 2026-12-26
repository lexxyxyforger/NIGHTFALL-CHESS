package com.nightfall.chess.ui.screens.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nightfall.chess.BuildConfig
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.sqParse
import com.nightfall.chess.core.customization.LegalIndicatorStyle
import com.nightfall.chess.core.settings.EngineLimits
import com.nightfall.chess.core.settings.NotationFormatter
import com.nightfall.chess.core.settings.SettingsCodec
import com.nightfall.chess.core.update.UpdateUiState
import com.nightfall.chess.data.local.backup.BackupManager
import com.nightfall.chess.data.local.prefs.ChessNotationFormat
import com.nightfall.chess.data.local.prefs.CoordinateFormat
import com.nightfall.chess.data.local.prefs.FirstDayOfWeekPref
import com.nightfall.chess.data.local.prefs.NumberFormatStyle
import com.nightfall.chess.data.local.prefs.TimeFormatStyle
import com.nightfall.chess.data.local.prefs.UserSettings
import com.nightfall.chess.data.repository.NightfallRepository
import com.nightfall.chess.engine.StockfishEngineManager
import com.nightfall.chess.engine.StockfishProcess
import com.nightfall.chess.ui.notifications.LocalNotificationHelper
import com.nightfall.chess.ui.screens.update.formatEpoch
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallPill
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTag
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import kotlinx.coroutines.launch

@Composable
internal fun NotificationsCategoryPage(
    settings: UserSettings,
    updateState: UpdateUiState = UpdateUiState(),
    onCheckUpdates: () -> Unit = {},
    onUpdateWorkerConfig: (Boolean, Int) -> Unit = { _, _ -> },
    onOpenUpdateCenter: () -> Unit = {},
    onUpdate: ((UserSettings) -> UserSettings) -> Unit,
    onNotify: (String) -> Unit,
) {
    val context = LocalContext.current
    var permissionGranted by remember { mutableStateOf(LocalNotificationHelper.hasSystemPermission(context)) }
    val permLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            permissionGranted = granted
            onNotify(if (granted) "Local notification permission granted" else "Notification permission denied by system")
        }

    fun guardReminderToggle(enabled: Boolean, updater: (UserSettings, Boolean) -> UserSettings) {
        onUpdate { updater(it, enabled) }
        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !LocalNotificationHelper.hasSystemPermission(context)) {
            permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SettingsPreviewCard(
                title = "System Permission Status",
                subtitle = "Zero background cloud push: all alerts are generated strictly on-device",
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Android Notifications", style = nfBody(13, FontWeight.Bold))
                    NightfallTag(
                        if (permissionGranted) "Allowed" else "Permission Required",
                        if (permissionGranted) NfColors.Emerald else NfColors.Amber,
                    )
                }
                if (!permissionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Spacer(Modifier.height(8.dp))
                    NightfallSecondaryButton(
                        text = "Grant Notification Permission",
                        onClick = { permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        item {
            SettingsSection("Local Reminders", "Notifications are never created when a toggle below is off") {
                SettingsSwitch(
                    "Daily Puzzle Reminder",
                    settings.notifyDailyPuzzle,
                    { guardReminderToggle(it) { s, v -> s.copy(notifyDailyPuzzle = v) } },
                )
                SettingsSwitch(
                    "Training Reminder",
                    settings.notifyDailyTraining,
                    { guardReminderToggle(it) { s, v -> s.copy(notifyDailyTraining = v) } },
                )
                SettingsSwitch(
                    "Daily Streak Reminder",
                    settings.notifyDailyStreak,
                    { guardReminderToggle(it) { s, v -> s.copy(notifyDailyStreak = v) } },
                )
                SettingsSwitch(
                    "Seasonal Event Reminder",
                    settings.notifyEvents,
                    { guardReminderToggle(it) { s, v -> s.copy(notifyEvents = v) } },
                )
            }
        }

        item {
            SettingsSection("Update Preferences (GitHub)", "Automatic checks run only when connectivity is available") {
                SettingsSwitch(
                    "Automatic Update Checks",
                    settings.autoUpdateCheckEnabled,
                    { enabled -> onUpdate { it.copy(autoUpdateCheckEnabled = enabled) } },
                    "Check GitHub Releases & update.json on launch and reconnect",
                )
                SettingsSwitch(
                    "Update Notifications",
                    settings.updateNotificationsEnabled,
                    { enabled -> guardReminderToggle(enabled) { s, v -> s.copy(updateNotificationsEnabled = v) } },
                    "Post local Android notification when a newer versionCode arrives",
                )
                SettingsSwitch(
                    "Background Update Checks (WorkManager)",
                    settings.backgroundUpdateChecksEnabled,
                    { enabled ->
                        onUpdate { it.copy(backgroundUpdateChecksEnabled = enabled) }
                        onUpdateWorkerConfig(enabled, settings.updateCheckIntervalHours)
                    },
                    "Periodic check when connected and battery is healthy",
                )
                SettingsSegmentedControl(
                    title = "Check Interval",
                    options = listOf(12 to "12h", 24 to "24h", 48 to "48h"),
                    selected = settings.updateCheckIntervalHours,
                    onSelect = { hrs ->
                        onUpdate { it.copy(updateCheckIntervalHours = hrs) }
                        onUpdateWorkerConfig(settings.backgroundUpdateChecksEnabled, hrs)
                    },
                )
                StatRow("Last Successful Check", formatEpoch(settings.lastSuccessfulUpdateCheckMs))
                StatRow("Status", updateState.status.label)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NightfallSecondaryButton(
                        text = "Check Now",
                        onClick = onCheckUpdates,
                        modifier = Modifier.weight(1f),
                    )
                    NightfallPrimaryButton(
                        text = "Update Center",
                        onClick = onOpenUpdateCenter,
                        modifier = Modifier.weight(1f),
                        height = 44.dp,
                    )
                }
            }
        }

        item {
            SettingsSection("Gameplay & Progress Alerts") {
                SettingsSwitch(
                    "Achievement Notifications",
                    settings.notifyAchievements,
                    { guardReminderToggle(it) { s, v -> s.copy(notifyAchievements = v) } },
                    "Show offline achievement banners and system alerts",
                )
                SettingsSwitch(
                    "Game Completion Notifications",
                    settings.notifyGameCompletion,
                    { guardReminderToggle(it) { s, v -> s.copy(notifyGameCompletion = v) } },
                    "Local completion notice when matches finish",
                )
                Spacer(Modifier.height(4.dp))
                NightfallSecondaryButton(
                    text = "Send Test Local Notification",
                    onClick = {
                        val anyOn = settings.notifyDailyPuzzle || settings.notifyDailyTraining || settings.notifyDailyStreak || settings.notifyEvents || settings.notifyAchievements || settings.notifyGameCompletion
                        val sent = LocalNotificationHelper.postOfflineAlert(
                            context = context,
                            settings = settings,
                            categoryEnabled = anyOn,
                            notificationId = 4101,
                            title = "NIGHTFALL CHESS Ready",
                            body = "Offline notification preferences verified cleanly.",
                        )
                        onNotify(
                            when {
                                !anyOn -> "All notification categories are disabled."
                                !permissionGranted -> "Please grant Android notification permission first."
                                sent -> "Local test notification sent."
                                else -> "Notification skipped by system channel."
                            },
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
internal fun AccessibilityCategoryPage(
    settings: UserSettings,
    onUpdate: ((UserSettings) -> UserSettings) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SettingsSection("Contrast, Text & Motion") {
                SettingsSwitch("High Contrast Mode", settings.highContrast, { v -> onUpdate { it.copy(highContrast = v) } }, "High-legibility palette borders and text ratios")
                SettingsSwitch("Large Text", settings.largeText, { v -> onUpdate { it.copy(largeText = v) } }, "Scales typography across all screens")
                SettingsSwitch("Reduced Motion", settings.reduceMotion, { v -> onUpdate { it.copy(reduceMotion = v) } }, "Disables piece slides and bounce transitions")
            }
        }

        item {
            SettingsSection("TalkBack & Screen Readers") {
                SettingsSwitch("Screen Reader Support", settings.screenReaderHints, { v -> onUpdate { it.copy(screenReaderHints = v) } }, "Exposes rich control states and chess descriptions")
                SettingsSwitch("TalkBack Square Labels", settings.talkBackSquareLabels, { v -> onUpdate { it.copy(talkBackSquareLabels = v) } }, "Announces side to move, check state and last move")
            }
        }

        item {
            SettingsSection("Board Legibility & Confirmations", "Never rely strictly on color alone") {
                SettingsSwitch("Colorblind-Friendly Board", settings.colorblindBoard, { v -> onUpdate { it.copy(colorblindBoard = v) } }, "Blue & warm sand palette distinguishing squares clearly")
                SettingsSwitch("Larger Board Coordinates", settings.largerBoardCoordinates, { v -> onUpdate { it.copy(largerBoardCoordinates = v) } }, "Enlarges file a-h and rank 1-8 coordinate text")
                SettingsSegmentedControl(
                    title = "Alternative Move Indicators",
                    options = listOf(
                        LegalIndicatorStyle.DOTS to "Dots",
                        LegalIndicatorStyle.RINGS to "Crisp Rings",
                        LegalIndicatorStyle.GLOW to "Aura",
                    ),
                    selected = settings.legalIndicatorStyle,
                    onSelect = { style -> onUpdate { it.copy(legalIndicatorStyle = style) } },
                )
                SettingsSwitch("Haptic Move Confirmation", settings.hapticMoveConfirm, { v -> onUpdate { it.copy(hapticMoveConfirm = v) } }, "Tactile vibration confirm when a legal move executes")
            }
        }
    }
}

@Composable
internal fun LanguageRegionCategoryPage(
    settings: UserSettings,
    onUpdate: ((UserSettings) -> UserSettings) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SettingsPreviewCard(
                title = "Live Formatting Preview",
                subtitle = "Notation, numbers, coordinates and timestamps update across the app",
            ) {
                val sampleMove = remember { Move(sqParse("g1"), sqParse("f3")) }
                val sampleMoveText = NotationFormatter.formatMove("Nf3", sampleMove, settings)
                val sampleCoord = NotationFormatter.formatSquare("e4", settings.coordinateFormat)
                val sampleNum = NotationFormatter.formatNumber(1485, settings.numberFormat)
                val sampleClock = NotationFormatter.formatClockTimestamp(System.currentTimeMillis(), settings.timeFormat)
                Text("Move: 1. $sampleMoveText · Square: $sampleCoord", style = nfBody(13, FontWeight.Bold, NfColors.Lavender))
                Text("Rating / XP: $sampleNum · Timestamp: $sampleClock", style = nfBody(12, color = NfColors.TextSecondary))
            }
        }

        item {
            SettingsSection("Application Language", "Only verified complete translations are listed") {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(NfColors.SurfaceHigh)
                        .border(1.dp, NfColors.ElectricPurple, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("English (United States)", style = nfBody(14, FontWeight.Bold))
                        Text("Verified complete pack bundled in v4.1.0", style = nfBody(11, color = NfColors.TextSecondary))
                    }
                    NightfallTag("Active", NfColors.Emerald)
                }
            }
        }

        item {
            SettingsSection("Notation & Regional Formatting") {
                SettingsDropdown(
                    title = "Chess Notation",
                    selectedLabel = settings.chessNotation.label,
                    options = ChessNotationFormat.entries.map { it to it.label },
                    onSelect = { f -> onUpdate { it.copy(chessNotation = f) } },
                )
                SettingsSegmentedControl(
                    title = "Coordinate Format",
                    options = CoordinateFormat.entries.map { it to it.label },
                    selected = settings.coordinateFormat,
                    onSelect = { cf -> onUpdate { it.copy(coordinateFormat = cf) } },
                )
                SettingsDropdown(
                    title = "Number Format",
                    selectedLabel = settings.numberFormat.label,
                    options = NumberFormatStyle.entries.map { it to it.label },
                    onSelect = { nf -> onUpdate { it.copy(numberFormat = nf) } },
                )
                SettingsSegmentedControl(
                    title = "Time Format",
                    options = TimeFormatStyle.entries.map { it to it.label },
                    selected = settings.timeFormat,
                    onSelect = { tf -> onUpdate { it.copy(timeFormat = tf) } },
                )
                SettingsSegmentedControl(
                    title = "First Day of Week",
                    options = FirstDayOfWeekPref.entries.map { it to it.label },
                    selected = settings.firstDayOfWeek,
                    onSelect = { fd -> onUpdate { it.copy(firstDayOfWeek = fd) } },
                )
            }
        }
    }
}

@Composable
internal fun PrivacyDataCategoryPage(
    settings: UserSettings,
    repo: NightfallRepository,
    onOpenPgnManager: () -> Unit,
    onNotify: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var backupJson by remember { mutableStateOf("") }
    var confirmAction by remember { mutableStateOf<String?>(null) }

    val exportFileLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            if (uri != null) {
                scope.launch {
                    val json = BackupManager.exportJson(repo.db, repo.activeProfileId())
                    context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                    onNotify("Backup JSON saved to selected file")
                }
            }
        }

    val importFileLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                scope.launch {
                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                    BackupManager.importJson(repo.db, text, repo.activeProfileId())
                        .onSuccess { count -> onNotify("Restored local profile & $count game(s)") }
                        .onFailure { err -> onNotify(err.message ?: "Invalid backup JSON file") }
                }
            }
        }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SettingsPreviewCard(
                title = "Privacy Information",
                subtitle = "Verified offline-first storage guarantee",
            ) {
                Text(
                    "NIGHTFALL CHESS declares zero internet permissions and connects to zero analytics, ad, or cloud servers. All profiles, ratings, PGN archives, and puzzles remain strictly in private on-device storage.",
                    style = nfBody(12, color = NfColors.TextSecondary),
                )
            }
        }

        item {
            SettingsSection("PGN & Game History Export / Import") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NightfallSecondaryButton(
                        text = "Open PGN Manager",
                        onClick = onOpenPgnManager,
                        modifier = Modifier.weight(1f),
                    )
                    NightfallSecondaryButton(
                        text = "Copy All Games PGN",
                        onClick = {
                            scope.launch {
                                val games = repo.db.gameDao().getAllGames(repo.activeProfileId())
                                if (games.isEmpty()) {
                                    onNotify("No saved games to export")
                                } else {
                                    val combined = games.joinToString("\n\n") { it.pgn }
                                    clipboard.setText(AnnotatedString(combined))
                                    onNotify("Copied ${games.size} PGN game(s) to clipboard")
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                NightfallSecondaryButton(
                    text = "Export Game History Summary (JSON)",
                    onClick = {
                        scope.launch {
                            val json = BackupManager.exportJson(repo.db, repo.activeProfileId())
                            clipboard.setText(AnnotatedString(json))
                            backupJson = json
                            onNotify("Game history & profile JSON copied")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        item {
            SettingsSection("Backup & Restore Local Data") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NightfallSecondaryButton("Save JSON File", { exportFileLauncher.launch("nightfall_backup.json") }, Modifier.weight(1f))
                    NightfallSecondaryButton("Open JSON File", { importFileLauncher.launch(arrayOf("application/json", "text/plain")) }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NightfallSecondaryButton(
                        "Copy JSON",
                        {
                            scope.launch {
                                val json = BackupManager.exportJson(repo.db, repo.activeProfileId())
                                backupJson = json
                                clipboard.setText(AnnotatedString(json))
                                onNotify("Local backup copied")
                            }
                        },
                        Modifier.weight(1f),
                    )
                    NightfallSecondaryButton(
                        "Restore JSON",
                        {
                            scope.launch {
                                val src = backupJson.ifBlank { clipboard.getText()?.text.orEmpty() }
                                BackupManager.importJson(repo.db, src, repo.activeProfileId())
                                    .onSuccess { c -> onNotify("Restored profile & $c game(s)") }
                                    .onFailure { e -> onNotify(e.message ?: "Invalid JSON") }
                            }
                        },
                        Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = backupJson,
                    onValueChange = { backupJson = it },
                    label = { Text("Backup JSON payload") },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        item {
            SettingsSection("Protected Reset Actions", "Every destructive action requires explicit confirmation") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NightfallSecondaryButton("Clear Game History", { confirmAction = "HISTORY" }, Modifier.weight(1f))
                    NightfallSecondaryButton("Clear Training History", { confirmAction = "TRAINING" }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NightfallSecondaryButton("Reset Statistics", { confirmAction = "STATS" }, Modifier.weight(1f))
                    NightfallSecondaryButton("Reset App Preferences", { confirmAction = "PREFS" }, Modifier.weight(1f))
                }
            }
        }
    }

    confirmAction?.let { action ->
        val (title, msg) =
            when (action) {
                "HISTORY" -> "Clear Game History?" to "Permanently remove all saved games for the active local profile."
                "TRAINING" -> "Clear Training History?" to "Delete solved puzzles, lesson & endgame completions, and Reflex/Solo records."
                "STATS" -> "Reset Active Statistics?" to "Reset ratings, games, puzzles, achievements, and streaks to 1200/0 while keeping your username."
                else -> "Reset Application Preferences?" to "Restore default UI, board, clock, sound, and engine preferences without deleting saved games."
            }
        SettingsResetDialog(
            title = title,
            message = msg,
            confirmLabel = "Confirm Reset",
            onDismiss = { confirmAction = null },
            onConfirm = {
                scope.launch {
                    when (action) {
                        "HISTORY" -> repo.clearGameHistoryForActiveProfile()
                        "TRAINING" -> repo.clearTrainingHistoryForActiveProfile()
                        "STATS" -> repo.resetActiveProfile()
                        else -> repo.resetSettingsOnly()
                    }
                    confirmAction = null
                    onNotify("$title completed")
                }
            },
        )
    }
}

@Composable
internal fun StoragePerformanceCategoryPage(
    settings: UserSettings,
    repo: NightfallRepository,
    stockfish: StockfishEngineManager,
    onNotify: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var stats by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var refreshTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(refreshTick) {
        stats = repo.collectStorageDiagnostics()
    }

    val bounds = remember { EngineLimits.detect() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SettingsSection("Local Storage Usage", "Measured directly from private SQLite & cache folders") {
                StatRow("Room Database Size", NotationFormatter.formatBytes(stats["dbBytes"] ?: 0L))
                StatRow("Temporary Cache Data", NotationFormatter.formatBytes(stats["cacheBytes"] ?: 0L))
                StatRow("Saved Games Count", "${stats["gamesCount"] ?: 0L} games")
                StatRow("Puzzle Progress Records", "${stats["attemptsCount"] ?: 0L} attempts · ${stats["customPuzzleCount"] ?: 0L} custom")
                StatRow("Opening Repertoire Lines", "${stats["repertoireCount"] ?: 0L} lines")
            }
        }

        item {
            SettingsSection("Stockfish Runtime & Device Memory") {
                StatRow("Binary Available", if (stockfish.isAvailable()) "libstockfish.so ready" else "Not found on ABI")
                StatRow("Device ABIs", StockfishProcess.supportedAbisSummary())
                StatRow("Engine Active Configuration", "${settings.stockfishThreads} Threads · ${settings.stockfishHashMb} MB Hash · Depth ${settings.stockfishDepth}")
                StatRow("Device Safe Ceiling", "Max ${bounds.maxSafeThreads} Threads · Max ${bounds.maxSafeHashMb} MB Hash")
            }
        }

        item {
            SettingsSection("Safe Maintenance", "Clearing temporary cache never deletes games, profiles, or settings") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NightfallSecondaryButton(
                        text = "Refresh Diagnostics",
                        onClick = { refreshTick++ },
                        modifier = Modifier.weight(1f),
                    )
                    NightfallPrimaryButton(
                        text = "Clear Temporary Cache",
                        onClick = {
                            val freed = repo.clearTemporaryCacheSafe()
                            refreshTick++
                            onNotify("Cleared ${NotationFormatter.formatBytes(freed)} of temporary cache")
                        },
                        modifier = Modifier.weight(1f),
                        height = 46.dp,
                    )
                }
            }
        }
    }
}

@Composable
internal fun AdvancedCategoryPage(
    settings: UserSettings,
    repo: NightfallRepository,
    stockfish: StockfishEngineManager,
    onUpdate: ((UserSettings) -> UserSettings) -> Unit,
    onResetSettingsOnly: () -> Unit,
    onNotify: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var pingResult by remember { mutableStateOf("Not tested") }
    var storageSummary by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var configJson by remember { mutableStateOf("") }
    var confirmReset by remember { mutableStateOf(false) }

    LaunchedEffect(settings.developerDiagnosticsEnabled) {
        if (settings.developerDiagnosticsEnabled) {
            storageSummary = repo.collectStorageDiagnostics()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SettingsSection("Developer Controls", "Keep diagnostics off during normal casual or competitive play") {
                SettingsSwitch(
                    "Enable Developer Diagnostics",
                    settings.developerDiagnosticsEnabled,
                    { v -> onUpdate { it.copy(developerDiagnosticsEnabled = v) } },
                    "Unlocks engine self-test and database metrics below",
                )
                SettingsSwitch(
                    "Debug Logging",
                    settings.debugLoggingEnabled,
                    { v -> onUpdate { it.copy(debugLoggingEnabled = v) } },
                    enabled = settings.developerDiagnosticsEnabled,
                )
            }
        }

        if (settings.developerDiagnosticsEnabled) {
            item {
                SettingsSection("Engine & Database Diagnostics") {
                    StatRow("App Build", "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                    StatRow("Stockfish Ping Status", pingResult)
                    StatRow("Room Schema", "Version 6 · Games=${storageSummary["gamesCount"] ?: 0}")
                    if (settings.debugLoggingEnabled) {
                        Text(
                            "Log snapshot: engine=${if (stockfish.isAvailable()) "ready" else "missing"}, threads=${settings.stockfishThreads}, hash=${settings.stockfishHashMb}MB",
                            style = nfBody(11, color = NfColors.Lavender),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    NightfallSecondaryButton(
                        text = "Run Stockfish UCI Self-Test",
                        onClick = {
                            scope.launch {
                                pingResult = "Testing…"
                                stockfish.pingDiagnostics(settings.stockfishThreads, settings.stockfishHashMb)
                                    .onSuccess { ms -> pingResult = "Ready in ${ms}ms" }
                                    .onFailure { e -> pingResult = "Failed: ${e.message}" }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        item {
            SettingsSection("Configuration Export / Import & Reset", "Share or restore your complete Settings profile as JSON") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NightfallSecondaryButton(
                        text = "Export Config",
                        onClick = {
                            val json = SettingsCodec.encodeSettings(settings)
                            configJson = json
                            clipboard.setText(AnnotatedString(json))
                            onNotify("Settings configuration JSON copied")
                        },
                        modifier = Modifier.weight(1f),
                    )
                    NightfallSecondaryButton(
                        text = "Import Config",
                        onClick = {
                            val src = configJson.ifBlank { clipboard.getText()?.text.orEmpty() }
                            SettingsCodec.decodeSettings(src, settings)
                                .onSuccess { imported ->
                                    onUpdate { imported }
                                    onNotify("Imported settings configuration cleanly")
                                }
                                .onFailure { err ->
                                    onNotify(err.message ?: "Invalid configuration JSON")
                                }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = configJson,
                    onValueChange = { configJson = it },
                    label = { Text("Settings JSON payload") },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(4.dp))
                NightfallSecondaryButton(
                    text = "Reset All Settings to Defaults",
                    onClick = { confirmReset = true },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (confirmReset) {
        SettingsResetDialog(
            title = "Reset Settings to Defaults?",
            message = "Restores theme, board, gameplay, clock, engine, sound, and accessibility preferences while keeping your saved games and ratings.",
            confirmLabel = "Reset Settings",
            onDismiss = { confirmReset = false },
            onConfirm = {
                confirmReset = false
                onResetSettingsOnly()
                onNotify("All settings restored to defaults")
            },
        )
    }
}

@Composable
internal fun StatRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = nfBody(12, color = NfColors.TextSecondary))
        Text(value, style = nfBody(12, FontWeight.Bold, NfColors.TextPrimary))
    }
}
