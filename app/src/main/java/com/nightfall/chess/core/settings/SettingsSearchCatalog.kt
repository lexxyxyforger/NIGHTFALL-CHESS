package com.nightfall.chess.core.settings

import com.nightfall.chess.data.local.prefs.UserSettings

enum class SettingsCategoryId(
    val id: String,
    val title: String,
    val subtitle: String,
    val summary: (UserSettings) -> String,
) {
    APPEARANCE(
        id = "appearance",
        title = "Appearance",
        subtitle = "Theme mode, background, accent colors, density & typography",
        summary = { s -> "${s.themeMode.label} · ${s.uiDensity.label}" },
    ),
    BOARD_PIECES(
        id = "board_pieces",
        title = "Board & Pieces",
        subtitle = "Board themes, piece sets, coordinates, indicators & live preview",
        summary = { s -> "${s.boardThemeId} · ${s.pieceSetId}" },
    ),
    GAMEPLAY(
        id = "gameplay",
        title = "Gameplay",
        subtitle = "Defaults, confirmations, promotion, premoves & auto-review",
        summary = { s -> "${s.defaultGameMode.label} · Premoves ${if (s.enablePremoves) "On" else "Off"}" },
    ),
    GAME_CLOCK(
        id = "game_clock",
        title = "Game Clock",
        subtitle = "Time presets, custom controls, increment, delay & low-time alerts",
        summary = { s -> "${s.customBaseMinutes}+${s.customIncrementSec} · Warn ${s.lowTimeThresholdSec}s" },
    ),
    ENGINE(
        id = "engine",
        title = "Computer & Engine",
        subtitle = "Stockfish 17.1 threads, hash memory, depth, Multi-PV & limits",
        summary = { s -> if (s.engineEnabled) "Depth ${s.stockfishDepth} · ${s.stockfishThreads}T · ${s.stockfishHashMb}MB" else "Engine Disabled" },
    ),
    ANALYSIS_REVIEW(
        id = "analysis_review",
        title = "Analysis & Game Review",
        subtitle = "Eval graph, classifications, accuracy & Coach Persona defaults",
        summary = { s -> "Review Depth ${s.reviewAnalysisDepth} · Coach ${if (s.coachEnabled) "On" else "Off"}" },
    ),
    PUZZLES_TRAINING(
        id = "puzzles_training",
        title = "Puzzles & Training",
        subtitle = "Puzzle offset, themes, hints, auto-advance & Reflex defaults",
        summary = { s -> "Hints ${if (s.puzzleHintsEnabled) "On" else "Off"} · Reflex ${s.defaultReflexTier}" },
    ),
    SOUND_HAPTICS(
        id = "sound_haptics",
        title = "Sound & Haptics",
        subtitle = "Sound pack, volume, individual move/check audio & vibration",
        summary = { s -> if (s.playSounds) "${s.soundSetId} (${(s.soundVolume * 100).toInt()}%)" else "Muted" },
    ),
    NOTIFICATIONS(
        id = "notifications",
        title = "Notifications",
        subtitle = "Offline reminders, streaks, achievements & Android permissions",
        summary = { s ->
            val enabled = listOf(s.notifyDailyPuzzle, s.notifyDailyTraining, s.notifyDailyStreak, s.notifyEvents, s.notifyAchievements, s.notifyGameCompletion).count { it }
            "$enabled local reminder(s) active"
        },
    ),
    ACCESSIBILITY(
        id = "accessibility",
        title = "Accessibility",
        subtitle = "High contrast, large text, reduced motion, TalkBack & colorblind",
        summary = { s ->
            val active = listOf(s.highContrast, s.largeText, s.reduceMotion, s.colorblindBoard).count { it }
            if (active == 0) "Standard defaults" else "$active aid(s) active"
        },
    ),
    LANGUAGE_REGION(
        id = "language_region",
        title = "Language & Region",
        subtitle = "English (US), SAN/Figurine/UCI notation, number & clock formats",
        summary = { s -> "${s.chessNotation.label} · ${s.timeFormat.label}" },
    ),
    PRIVACY_DATA(
        id = "privacy_data",
        title = "Privacy & Data",
        subtitle = "PGN import/export, JSON backup/restore & safe local resets",
        summary = { _ -> "100% offline local storage" },
    ),
    STORAGE_PERFORMANCE(
        id = "storage_performance",
        title = "Storage & Performance",
        subtitle = "Database size, cache usage, saved counts & safe cache clearing",
        summary = { _ -> "Diagnostics & temporary cache" },
    ),
    ADVANCED(
        id = "advanced",
        title = "Advanced Settings",
        subtitle = "Developer diagnostics, Stockfish test, config JSON import/export",
        summary = { s -> if (s.developerDiagnosticsEnabled) "Diagnostics Enabled" else "Standard Mode" },
    ),
    ABOUT(
        id = "about",
        title = "About NIGHTFALL CHESS",
        subtitle = "Version 4.0.0, GPL-3.0 compliance & open-source notices",
        summary = { _ -> "v4.0.0 · Zero Subscriptions" },
    ),
}

data class SettingSearchItem(
    val id: String,
    val title: String,
    val description: String,
    val category: SettingsCategoryId,
    val keywords: List<String>,
    val currentValue: (UserSettings) -> String = { "" },
)

object SettingsSearchCatalog {
    val entries: List<SettingSearchItem> =
        listOf(
            // Appearance
            SettingSearchItem("theme_mode", "Theme Mode", "Follow System, Light, Dark, AMOLED Black", SettingsCategoryId.APPEARANCE, listOf("dark", "light", "amoled", "system", "theme"), { it.themeMode.label }),
            SettingSearchItem("bg_style", "Background Style", "Solid, Nightfall Gradient, Custom Accent Background", SettingsCategoryId.APPEARANCE, listOf("background", "gradient", "solid", "accent"), { it.backgroundStyle.label }),
            SettingSearchItem("accent_color", "Accent Color", "Nightfall Purple, Violet, Blue, Emerald, Crimson, Custom", SettingsCategoryId.APPEARANCE, listOf("color", "purple", "violet", "blue", "emerald", "crimson")),
            SettingSearchItem("ui_density", "Layout Density", "Comfortable, Standard, Compact spacing", SettingsCategoryId.APPEARANCE, listOf("density", "compact", "comfortable", "layout"), { it.uiDensity.label }),
            SettingSearchItem("typography", "Font Scale & Bold Text", "Default font, larger text, bold body weight & scale", SettingsCategoryId.APPEARANCE, listOf("font", "text", "bold", "scale", "typography"), { "${(it.fontScaleMultiplier * 100).toInt()}%" }),
            SettingSearchItem("interface_chrome", "Navigation Labels & Rounded Cards", "Show nav labels, compact bottom bar, card corners, UI haptics", SettingsCategoryId.APPEARANCE, listOf("navigation", "labels", "cards", "rounded", "haptic", "animations")),
            // Board & Pieces
            SettingSearchItem("board_theme", "Board Theme & Custom Colors", "Classic Green, Tournament Brown, Obsidian Violet, Midnight Blue, Wooden, Marble, Custom", SettingsCategoryId.BOARD_PIECES, listOf("board", "green", "brown", "violet", "marble", "wood", "custom"), { it.boardThemeId }),
            SettingSearchItem("piece_set", "Piece Set & Aura", "Classic, Neo, Shadow, Tournament, Warm, Spatial, Anime Aura", SettingsCategoryId.BOARD_PIECES, listOf("pieces", "neo", "classic", "shadow", "tournament", "anime"), { it.pieceSetId }),
            SettingSearchItem("board_highlights", "Legal Moves, Last Move & King in Check", "Control legal hints, capture rings, last-move and check square highlights", SettingsCategoryId.BOARD_PIECES, listOf("legal", "capture", "last move", "check", "highlight")),
            SettingSearchItem("board_coords", "Coordinates & Coordinate Position", "Inside squares, Outside frame, Hidden", SettingsCategoryId.BOARD_PIECES, listOf("coordinates", "files", "ranks", "inside", "outside"), { it.coordinateStyle.label }),
            SettingSearchItem("board_interaction", "Drag / Tap, Confirm Moves & Orientation", "Flip board automatically, move confirmation, piece scale & animation speed", SettingsCategoryId.BOARD_PIECES, listOf("drag", "tap", "confirm", "orientation", "flip", "scale", "speed"), { it.boardOrientation.label }),
            // Gameplay
            SettingSearchItem("default_match", "Default Opponent, Time & Mode", "Bot, Ranked, Local 2-Player, Custom preset", SettingsCategoryId.GAMEPLAY, listOf("opponent", "bot", "mode", "ranked", "default"), { it.defaultGameMode.label }),
            SettingSearchItem("match_confirmations", "Confirm Resignation & Draw Offer", "Prompt dialog before resigning or offering draws", SettingsCategoryId.GAMEPLAY, listOf("resign", "draw", "confirm")),
            SettingSearchItem("promotion_mode", "Auto Queen / Ask Before Promotion", "Automatic queen promotion vs piece chooser dialog", SettingsCategoryId.GAMEPLAY, listOf("promotion", "queen", "pawn"), { if (it.autoQueen) "Auto Queen" else "Ask" }),
            SettingSearchItem("casual_takebacks", "Allow Takebacks in Casual Games", "Locked off automatically in rated competitive games", SettingsCategoryId.GAMEPLAY, listOf("takeback", "undo", "casual", "rated"), { if (it.allowCasualTakebacks) "Casual On" else "Off" }),
            SettingSearchItem("premoves", "Enable Premoves & Premove Confirmation", "Queue moves while bot thinks", SettingsCategoryId.GAMEPLAY, listOf("premove", "queue", "fast")),
            SettingSearchItem("hud_gameplay", "Move History, Captured Pieces & Material", "Show notation bar, captured icons, material score, victory animation", SettingsCategoryId.GAMEPLAY, listOf("history", "captured", "material", "victory", "save", "auto review")),
            // Game Clock
            SettingSearchItem("clock_presets", "Time Control & Custom Presets", "Create and save custom minutes, increment, and delay presets", SettingsCategoryId.GAME_CLOCK, listOf("clock", "time", "increment", "delay", "preset", "bullet", "blitz", "rapid"), { "${it.customBaseMinutes}+${it.customIncrementSec}" }),
            SettingSearchItem("clock_display", "Clock Position, Font Size & Move Times", "Top/bottom vs prominent clocks, opponent clock, per-move seconds", SettingsCategoryId.GAME_CLOCK, listOf("position", "font", "opponent clock", "move time"), { it.clockPosition.label }),
            SettingSearchItem("low_time", "Low Time Warning, Sound & Vibration", "Threshold in seconds plus audio/haptic alert", SettingsCategoryId.GAME_CLOCK, listOf("low time", "warning", "alert", "flag", "vibration"), { "${it.lowTimeThresholdSec}s" }),
            // Computer & Engine
            SettingSearchItem("engine_enable", "Engine Enabled & Restart Behavior", "Stockfish 17.1 toggle and crash recovery mode", SettingsCategoryId.ENGINE, listOf("stockfish", "engine", "restart", "enable"), { if (it.engineEnabled) "Enabled" else "Disabled" }),
            SettingSearchItem("engine_search", "Analysis Depth, Multi-PV & Time Cap", "Configure Stockfish search depth, candidate lines and time limit", SettingsCategoryId.ENGINE, listOf("stockfish", "depth", "multipv", "lines", "time", "limit"), { "Depth ${it.stockfishDepth} · ${it.multiPvLines}PV" }),
            SettingSearchItem("engine_hardware", "Threads & Hash Memory (Device Safe)", "Hardware-bounded Stockfish CPU threads and hash table MB", SettingsCategoryId.ENGINE, listOf("stockfish", "threads", "hash", "memory", "ram", "cpu"), { "${it.stockfishThreads}T · ${it.stockfishHashMb}MB" }),
            SettingSearchItem("engine_visuals", "Evaluation Bar, PV & Auto-Analyze", "Live eval bar, principal variation lines, auto-analyze completed games", SettingsCategoryId.ENGINE, listOf("eval", "evaluation", "pv", "bar", "auto analyze")),
            // Analysis & Game Review
            SettingSearchItem("review_depth", "Review Depth & Classification Highlights", "Default review depth, eval graph, mistakes, blunders, brilliants, accuracy", SettingsCategoryId.ANALYSIS_REVIEW, listOf("review", "brilliant", "blunder", "mistake", "accuracy", "graph", "opening"), { "Depth ${it.reviewAnalysisDepth}" }),
            SettingSearchItem("coach_persona", "Coach Explanations & Default Coach Persona", "Enable coaching insights and choose default persona", SettingsCategoryId.ANALYSIS_REVIEW, listOf("coach", "persona", "nyx", "sage", "mentor", "explain"), { it.selectedCoachId }),
            // Puzzles & Training
            SettingSearchItem("puzzle_tuning", "Puzzle Difficulty Offset & Theme Preference", "Adjust target rating delta and preferred tactical motif", SettingsCategoryId.PUZZLES_TRAINING, listOf("puzzle", "difficulty", "theme", "fork", "pin", "mate"), { if (it.puzzleDifficultyOffset >= 0) "+${it.puzzleDifficultyOffset}" else "${it.puzzleDifficultyOffset}" }),
            SettingSearchItem("puzzle_behavior", "Puzzle Sound, Hints, Explanation & Auto-Advance", "Control hint button, post-solve notes, and next-puzzle advance", SettingsCategoryId.PUZZLES_TRAINING, listOf("hints", "explanation", "auto advance", "solution")),
            SettingSearchItem("training_reflex", "Training Timer, Reflex Difficulty & Progress Saving", "Default Coordinate Reflex tier, board orientation, save progress", SettingsCategoryId.PUZZLES_TRAINING, listOf("reflex", "coordinate", "timer", "training", "orientation"), { it.defaultReflexTier }),
            // Sound & Haptics
            SettingSearchItem("sound_pack", "Master Volume & Sound Pack", "Classic Wood, Marble, Steel, Timber, Synth, Muted + preview", SettingsCategoryId.SOUND_HAPTICS, listOf("sound", "audio", "volume", "pack", "preview"), { "${it.soundSetId} · ${(it.soundVolume * 100).toInt()}%" }),
            SettingSearchItem("sound_events", "Move, Capture, Check, Start, End & Button Audio", "Fine-grained per-event sound toggles", SettingsCategoryId.SOUND_HAPTICS, listOf("move sound", "capture", "check", "checkmate", "button", "notification sound")),
            SettingSearchItem("haptics", "Haptic Feedback & Vibration Intensity", "Master toggle and Light/Medium/Strong intensity", SettingsCategoryId.SOUND_HAPTICS, listOf("haptic", "vibrate", "vibration", "intensity"), { if (it.hapticFeedback) "Level ${it.hapticIntensity}" else "Off" }),
            // Notifications
            SettingSearchItem("local_reminders", "Daily Puzzle, Training, Streak & Event Reminders", "Local notification channels and Android 13+ permission", SettingsCategoryId.NOTIFICATIONS, listOf("notification", "reminder", "daily", "streak", "event", "permission")),
            SettingSearchItem("github_updates", "Automatic Updates & GitHub Release Checks", "Auto-check GitHub Releases, update notifications, background interval & Update Center", SettingsCategoryId.NOTIFICATIONS, listOf("update", "github", "release", "check", "interval", "version", "apk"), { "${it.updateCheckIntervalHours}h" }),
            SettingSearchItem("event_notifications", "Achievement & Game Completion Alerts", "Control in-app/local alerts when milestones complete", SettingsCategoryId.NOTIFICATIONS, listOf("achievement", "completion", "alert")),
            // Accessibility
            SettingSearchItem("visual_access", "High Contrast, Large Text & Colorblind Board", "Contrast-boosted palettes and colorblind-safe board squares", SettingsCategoryId.ACCESSIBILITY, listOf("contrast", "large text", "colorblind", "accessibility", "reduced motion")),
            SettingSearchItem("talkback_access", "Screen Reader, TalkBack Labels & Large Coordinates", "Algebraic square descriptions, alternate move indicators, haptic confirm", SettingsCategoryId.ACCESSIBILITY, listOf("talkback", "screen reader", "coordinates", "haptic confirm", "indicators")),
            // Language & Region
            SettingSearchItem("language_app", "Application Language", "English (United States): verified complete language pack", SettingsCategoryId.LANGUAGE_REGION, listOf("language", "english", "locale"), { "English (US)" }),
            SettingSearchItem("notation_region", "Chess Notation, Coordinates, Numbers & Clock Format", "SAN/Figurine/UCI moves, a1 vs A1, 24h vs 12h, week start", SettingsCategoryId.LANGUAGE_REGION, listOf("notation", "figurine", "uci", "san", "number", "time format", "monday", "sunday"), { it.chessNotation.label }),
            // Privacy & Data
            SettingSearchItem("pgn_backup", "Export/Import PGN & Local JSON Backup", "Share/save PGN archives and full profile JSON backup/restore", SettingsCategoryId.PRIVACY_DATA, listOf("pgn", "export", "import", "backup", "restore", "json")),
            SettingSearchItem("data_resets", "Clear History, Clear Training, Reset Stats & Preferences", "Guarded reset actions with confirmation dialogs + Privacy Policy", SettingsCategoryId.PRIVACY_DATA, listOf("clear", "delete", "reset", "privacy", "history", "training", "stats")),
            // Storage & Performance
            SettingSearchItem("storage_metrics", "Database Size, Cache Size & Saved Counts", "Inspect SQLite size, Stockfish memory, saved games & puzzles", SettingsCategoryId.STORAGE_PERFORMANCE, listOf("storage", "database", "size", "cache", "games", "stockfish")),
            SettingSearchItem("clear_cache", "Clear Temporary Cache", "Remove temporary files safely without deleting saved games or profiles", SettingsCategoryId.STORAGE_PERFORMANCE, listOf("clear cache", "temp", "storage cleanup")),
            // Advanced
            SettingSearchItem("dev_diag", "Developer, Engine & Database Diagnostics", "Gated diagnostics switch, live Stockfish ping, Room table counts, logs", SettingsCategoryId.ADVANCED, listOf("developer", "diagnostics", "stockfish test", "database", "logs", "debug")),
            SettingSearchItem("config_json", "Configuration Export / Import & Reset Settings", "Export or import standalone Nightfall settings JSON or reset preferences", SettingsCategoryId.ADVANCED, listOf("export config", "import config", "reset settings", "json")),
            // About
            SettingSearchItem("about_app", "Version, GPL-3.0 Licenses & Open-Source Notices", "Stockfish 17.1, SonderChess reference, Lichess datasets, fonts", SettingsCategoryId.ABOUT, listOf("about", "version", "license", "gpl", "stockfish", "credits"), { "v4.0.0" }),
        )

    fun search(query: String): List<SettingSearchItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        val tokens = q.split(Regex("\\s+")).filter { it.isNotBlank() }
        return entries.filter { item ->
            val haystack = buildString {
                append(item.title).append(' ')
                append(item.description).append(' ')
                append(item.category.title).append(' ')
                append(item.keywords.joinToString(" "))
            }.lowercase()
            tokens.all { tok -> haystack.contains(tok) }
        }
    }
}
