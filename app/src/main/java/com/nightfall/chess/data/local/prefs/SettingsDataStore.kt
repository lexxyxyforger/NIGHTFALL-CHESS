package com.nightfall.chess.data.local.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nightfall.chess.core.customization.CoordinateStyle
import com.nightfall.chess.core.customization.LegalIndicatorStyle
import com.nightfall.chess.core.customization.VictoryAnimationStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(name = "nightfall_settings")

enum class ThemeMode(val label: String) {
    SYSTEM("Follow System"),
    LIGHT("Light"),
    DARK("Dark"),
    AMOLED("AMOLED Black"),
}

enum class UiDensity(val label: String) {
    COMFORTABLE("Comfortable"),
    STANDARD("Standard"),
    COMPACT("Compact"),
}

enum class BackgroundStyle(val label: String) {
    SOLID("Solid"),
    GRADIENT("Nightfall Gradient"),
    ACCENT_WASH("Custom Accent Background"),
}

enum class BoardOrientation(val label: String) {
    AUTO("Player Side"),
    WHITE("White Bottom"),
    BLACK("Black Bottom"),
}

enum class ClockPosition(val label: String) {
    TOP_AND_BOTTOM("Top & Bottom"),
    COMPACT_STRIP("Compact Strip"),
    LARGE_PROMINENT("Prominent Clocks"),
}

enum class EngineRestartMode(val label: String) {
    AUTO_RECOVER("Auto Restart"),
    CONSERVATIVE("Retry Once"),
    MANUAL("Manual Only"),
}

enum class ChessNotationFormat(val label: String) {
    SAN_LETTER("Standard SAN (Nf3)"),
    FIGURINE("Figurine (♘f3)"),
    UCI("Coordinate (g1f3)"),
}

enum class CoordinateFormat(val label: String) {
    LOWERCASE("Lowercase (a1)"),
    UPPERCASE("Uppercase (A1)"),
}

enum class NumberFormatStyle(val label: String) {
    LOCALE_COMMA("Comma (1,250)"),
    PLAIN("Compact (1250)"),
    SPACE_GROUPED("Space (1 250)"),
}

enum class TimeFormatStyle(val label: String) {
    HOUR_24("24-Hour (14:30)"),
    HOUR_12("12-Hour (2:30 PM)"),
}

enum class FirstDayOfWeekPref(val label: String) {
    MONDAY("Monday"),
    SUNDAY("Sunday"),
}

enum class DefaultGameModePref(val label: String) {
    BOT("AI Bot"),
    RANKED("Ranked Arena"),
    LOCAL_2P("Local 2-Player"),
    CUSTOM("Custom Board"),
}

data class UserSettings(
    val onboardingDone: Boolean = false,
    // Appearance
    val themeMode: ThemeMode = ThemeMode.DARK,
    val backgroundStyle: BackgroundStyle = BackgroundStyle.GRADIENT,
    val accentColorHex: Long = 0xFF8B5CF6,
    val uiDensity: UiDensity = UiDensity.STANDARD,
    val fontScaleMultiplier: Float = 1.0f,
    val boldText: Boolean = false,
    val showNavLabels: Boolean = true,
    val compactNavigation: Boolean = false,
    val roundedCards: Boolean = true,
    val hapticUiFeedback: Boolean = true,
    val activeExperiencePreset: String = "custom",
    // Board & Pieces
    val boardThemeId: String = "obsidian_violet",
    val pieceSetId: String = "neo",
    val animePieceThemeId: String = "none",
    val customBoardLightHex: Long = 0L,
    val customBoardDarkHex: Long = 0L,
    val customBoardAssetUri: String = "",
    val customPieceAssetUri: String = "",
    val showCoordinates: Boolean = true,
    val coordinateStyle: CoordinateStyle = CoordinateStyle.INSIDE,
    val highlightLastMove: Boolean = true,
    val highlightCheckSquare: Boolean = true,
    val showLegalHints: Boolean = true,
    val showCaptureIndicators: Boolean = true,
    val legalIndicatorStyle: LegalIndicatorStyle = LegalIndicatorStyle.DOTS,
    val showEngineArrows: Boolean = true,
    val showBoardLabels: Boolean = true,
    val boardOrientation: BoardOrientation = BoardOrientation.AUTO,
    val pieceScale: Float = 0.86f,
    val animationSpeed: Int = 2, // 0 off, 1 slow, 2 normal, 3 fast
    val reduceMotion: Boolean = false,
    val dragAndDrop: Boolean = true,
    val tapToMove: Boolean = true,
    val moveConfirmation: Boolean = false,
    // Gameplay
    val defaultBotId: String = "phantom",
    val defaultTimePresetId: String = "rapid_10_0",
    val defaultGameMode: DefaultGameModePref = DefaultGameModePref.BOT,
    val confirmResignation: Boolean = true,
    val confirmDrawOffer: Boolean = true,
    val autoQueen: Boolean = false,
    val allowCasualTakebacks: Boolean = true,
    val enablePremoves: Boolean = true,
    val premoveConfirmation: Boolean = false,
    val showMoveHistory: Boolean = true,
    val showCapturedPieces: Boolean = true,
    val showMaterialAdvantage: Boolean = true,
    val boardEffectsEnabled: Boolean = true,
    val victoryAnimation: VictoryAnimationStyle = VictoryAnimationStyle.VIOLET_BURST,
    val autoOpenReview: Boolean = false,
    val autoSaveGames: Boolean = true,
    val botReactionsEnabled: Boolean = true,
    val botDelayMs: Int = 750,
    // Game Clock
    val customBaseMinutes: Int = 10,
    val customIncrementSec: Int = 0,
    val customDelaySec: Int = 0,
    val customClockPresetsJson: String = "[]",
    val clockPosition: ClockPosition = ClockPosition.TOP_AND_BOTTOM,
    val clockFontScale: Float = 1.0f,
    val lowTimeWarningEnabled: Boolean = true,
    val lowTimeThresholdSec: Int = 20,
    val clockSoundEnabled: Boolean = true,
    val clockVibrationEnabled: Boolean = true,
    val showOpponentClock: Boolean = true,
    val showMoveTimes: Boolean = true,
    // Computer & Engine
    val engineEnabled: Boolean = true,
    val defaultEngineId: String = "stockfish_17_1",
    val stockfishDepth: Int = 15,
    val multiPvLines: Int = 3,
    val stockfishThreads: Int = 2,
    val stockfishHashMb: Int = 64,
    val stockfishTimeMs: Int = 0,
    val evalBarEnabled: Boolean = true,
    val showPvLines: Boolean = true,
    val showEngineLines: Boolean = true,
    val autoAnalyzeCompleted: Boolean = false,
    val engineRestartMode: EngineRestartMode = EngineRestartMode.AUTO_RECOVER,
    // Analysis & Game Review
    val reviewAnalysisDepth: Int = 14,
    val showEvalGraph: Boolean = true,
    val showMoveClassifications: Boolean = true,
    val highlightMistakes: Boolean = true,
    val highlightBlunders: Boolean = true,
    val highlightBrilliants: Boolean = true,
    val showOpeningInfo: Boolean = true,
    val showAccuracyScore: Boolean = true,
    val reviewAnimationEnabled: Boolean = true,
    val coachEnabled: Boolean = true,
    val selectedCoachId: String = "phantom_default",
    // Puzzles & Training
    val puzzleDifficultyOffset: Int = 0, // -200 easier, 0 balanced, +200 harder
    val preferredPuzzleTheme: String = "",
    val puzzleSoundEnabled: Boolean = true,
    val puzzleHintsEnabled: Boolean = true,
    val showSolutionExplanation: Boolean = true,
    val puzzleAutoAdvance: Boolean = false,
    val trainingTimerEnabled: Boolean = true,
    val defaultReflexTier: String = "FOUNDATION",
    val trainingOrientation: BoardOrientation = BoardOrientation.AUTO,
    val saveTrainingProgress: Boolean = true,
    // Sound & Haptics
    val soundSetId: String = "default",
    val soundVolume: Float = 0.8f,
    val playSounds: Boolean = true,
    val moveSounds: Boolean = true,
    val captureSounds: Boolean = true,
    val checkSounds: Boolean = true,
    val checkmateSounds: Boolean = true,
    val gameStartSounds: Boolean = true,
    val gameEndSounds: Boolean = true,
    val interfaceSounds: Boolean = true,
    val notificationSounds: Boolean = true,
    val hapticFeedback: Boolean = true,
    val hapticIntensity: Int = 2, // 1 Light, 2 Medium, 3 Strong
    // Notifications (local only)
    val notifyDailyPuzzle: Boolean = false,
    val notifyDailyTraining: Boolean = false,
    val notifyDailyStreak: Boolean = false,
    val notifyEvents: Boolean = false,
    val notifyAchievements: Boolean = true,
    val notifyGameCompletion: Boolean = true,
    // Accessibility
    val highContrast: Boolean = false,
    val largeText: Boolean = false,
    val screenReaderHints: Boolean = true,
    val talkBackSquareLabels: Boolean = true,
    val colorblindBoard: Boolean = false,
    val largerBoardCoordinates: Boolean = false,
    val hapticMoveConfirm: Boolean = false,
    // Language & Region
    val appLanguageTag: String = "en-US",
    val chessNotation: ChessNotationFormat = ChessNotationFormat.SAN_LETTER,
    val coordinateFormat: CoordinateFormat = CoordinateFormat.LOWERCASE,
    val numberFormat: NumberFormatStyle = NumberFormatStyle.LOCALE_COMMA,
    val timeFormat: TimeFormatStyle = TimeFormatStyle.HOUR_24,
    val firstDayOfWeek: FirstDayOfWeekPref = FirstDayOfWeekPref.MONDAY,
    // Advanced
    val developerDiagnosticsEnabled: Boolean = false,
    val debugLoggingEnabled: Boolean = false,
    // GitHub Update Center (isolated from offline gameplay)
    val autoUpdateCheckEnabled: Boolean = true,
    val updateNotificationsEnabled: Boolean = true,
    val backgroundUpdateChecksEnabled: Boolean = true,
    val updateCheckIntervalHours: Int = 12,
    val lastUpdateCheckMs: Long = 0L,
    val lastSuccessfulUpdateCheckMs: Long = 0L,
    val lastNotifiedVersionCode: Long = 0L,
    val dismissedUpdateVersionCode: Long = 0L,
    val cachedUpdateJson: String = "",
    val updateConsecutiveFailures: Int = 0,
    val updateNextRetryAfterMs: Long = 0L,
    val downloadedApkPath: String = "",
    val downloadedApkVersionCode: Long = 0L,
    val downloadedApkSha256: String = "",
    // Internal state & user customization data preserved
    val favoriteEmojiIdsCsv: String = "gg,brilliant,fire,crown,lumen_bloom,crimson_ember",
    val achievementEmoji: String = "🏆",
    val customBotsJson: String = "",
    val botAvatarOverridesJson: String = "",
    val dailyPuzzleSolvedDate: String = "",
    val activeProfileId: String = "local_player",
    val playerCoins: Int = 0,
    val highestSeenEpochDay: Long = 0L,
    val highestSeenTimestampMs: Long = 0L,
    val bestReflexScore: Int = 0,
    val bestSoloChessStreak: Int = 0,
)

class SettingsDataStore(private val context: Context) {
    /** Drop retired/franchise emoji ids from older builds without touching valid favorites. */
    private fun sanitizeFavoriteEmojis(csv: String): String {
        val valid = com.nightfall.chess.core.customization.EmojiCatalog.all.map { it.id }.toSet()
        val cleaned = com.nightfall.chess.core.customization.EmojiCatalog.parseCsvIds(csv).filter { it in valid }
        return if (cleaned.isEmpty()) "gg,brilliant,fire,crown,lumen_bloom,crimson_ember" else cleaned.joinToString(",")
    }

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val BACKGROUND_STYLE = stringPreferencesKey("background_style")
        val ACCENT_HEX = longPreferencesKey("accent_hex")
        val UI_DENSITY = stringPreferencesKey("ui_density")
        val FONT_SCALE = floatPreferencesKey("font_scale_multiplier")
        val BOLD_TEXT = booleanPreferencesKey("bold_text")
        val SHOW_NAV_LABELS = booleanPreferencesKey("show_nav_labels")
        val COMPACT_NAV = booleanPreferencesKey("compact_navigation")
        val ROUNDED_CARDS = booleanPreferencesKey("rounded_cards")
        val HAPTIC_UI = booleanPreferencesKey("haptic_ui_feedback")
        val ACTIVE_PRESET = stringPreferencesKey("active_experience_preset")

        val BOARD_THEME = stringPreferencesKey("board_theme")
        val PIECE_SET = stringPreferencesKey("piece_set")
        val ANIME_PIECE_THEME = stringPreferencesKey("anime_piece_theme")
        val CUSTOM_BOARD_LIGHT = longPreferencesKey("custom_board_light")
        val CUSTOM_BOARD_DARK = longPreferencesKey("custom_board_dark")
        val CUSTOM_BOARD_URI = stringPreferencesKey("custom_board_uri")
        val CUSTOM_PIECE_URI = stringPreferencesKey("custom_piece_uri")
        val SHOW_COORDS = booleanPreferencesKey("show_coords")
        val COORD_STYLE = stringPreferencesKey("coord_style")
        val HIGHLIGHT_LAST = booleanPreferencesKey("highlight_last")
        val HIGHLIGHT_CHECK = booleanPreferencesKey("highlight_check_square")
        val LEGAL_HINTS = booleanPreferencesKey("legal_hints")
        val CAPTURE_INDICATORS = booleanPreferencesKey("show_capture_indicators")
        val LEGAL_STYLE = stringPreferencesKey("legal_indicator_style")
        val SHOW_ARROWS = booleanPreferencesKey("show_arrows")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val BOARD_ORIENTATION = stringPreferencesKey("board_orientation")
        val PIECE_SCALE = floatPreferencesKey("piece_scale")
        val ANIM_SPEED = intPreferencesKey("anim_speed")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val DRAG_DROP = booleanPreferencesKey("drag_drop")
        val TAP_MOVE = booleanPreferencesKey("tap_move")
        val MOVE_CONFIRM = booleanPreferencesKey("move_confirm")

        val DEFAULT_BOT = stringPreferencesKey("default_bot")
        val DEFAULT_TIME_PRESET = stringPreferencesKey("default_time_preset")
        val DEFAULT_GAME_MODE = stringPreferencesKey("default_game_mode")
        val CONFIRM_RESIGN = booleanPreferencesKey("confirm_resignation")
        val CONFIRM_DRAW = booleanPreferencesKey("confirm_draw_offer")
        val AUTO_QUEEN = booleanPreferencesKey("auto_queen")
        val ALLOW_TAKEBACKS = booleanPreferencesKey("allow_casual_takebacks")
        val ENABLE_PREMOVES = booleanPreferencesKey("enable_premoves")
        val PREMOVE_CONFIRM = booleanPreferencesKey("premove_confirmation")
        val SHOW_MOVE_HISTORY = booleanPreferencesKey("show_move_history")
        val SHOW_CAPTURED = booleanPreferencesKey("show_captured_pieces")
        val SHOW_MAT_ADV = booleanPreferencesKey("show_material_advantage")
        val BOARD_EFFECTS = booleanPreferencesKey("board_effects")
        val VICTORY_ANIM = stringPreferencesKey("victory_animation")
        val AUTO_OPEN_REVIEW = booleanPreferencesKey("auto_open_review")
        val AUTO_SAVE_GAMES = booleanPreferencesKey("auto_save_games")
        val BOT_REACTIONS = booleanPreferencesKey("bot_reactions_enabled")
        val BOT_DELAY_MS = intPreferencesKey("bot_delay_ms")

        val CUSTOM_BASE_MIN = intPreferencesKey("custom_base_minutes")
        val CUSTOM_INC_SEC = intPreferencesKey("custom_increment_sec")
        val CUSTOM_DELAY_SEC = intPreferencesKey("custom_delay_sec")
        val CUSTOM_CLOCK_PRESETS = stringPreferencesKey("custom_clock_presets_json")
        val CLOCK_POS = stringPreferencesKey("clock_position")
        val CLOCK_FONT_SCALE = floatPreferencesKey("clock_font_scale")
        val LOW_TIME_WARN = booleanPreferencesKey("low_time_warning_enabled")
        val LOW_TIME_SEC = intPreferencesKey("low_time_threshold_sec")
        val CLOCK_SOUND = booleanPreferencesKey("clock_sound_enabled")
        val CLOCK_VIB = booleanPreferencesKey("clock_vibration_enabled")
        val SHOW_OPP_CLOCK = booleanPreferencesKey("show_opponent_clock")
        val SHOW_MOVE_TIMES = booleanPreferencesKey("show_move_times")

        val ENGINE_ENABLED = booleanPreferencesKey("engine_enabled")
        val DEFAULT_ENGINE = stringPreferencesKey("default_engine_id")
        val SF_DEPTH = intPreferencesKey("sf_depth")
        val MULTIPV = intPreferencesKey("multipv")
        val SF_THREADS = intPreferencesKey("sf_threads")
        val SF_HASH = intPreferencesKey("sf_hash")
        val SF_TIME = intPreferencesKey("sf_time_ms")
        val EVAL_BAR_ENABLED = booleanPreferencesKey("eval_bar_enabled")
        val SHOW_PV_LINES = booleanPreferencesKey("show_pv_lines")
        val SHOW_ENGINE_LINES = booleanPreferencesKey("show_engine_lines")
        val AUTO_ANALYZE = booleanPreferencesKey("auto_analyze_completed")
        val ENGINE_RESTART = stringPreferencesKey("engine_restart_mode")

        val REVIEW_DEPTH = intPreferencesKey("review_analysis_depth")
        val SHOW_EVAL_GRAPH = booleanPreferencesKey("show_eval_graph")
        val SHOW_CLASSIFICATIONS = booleanPreferencesKey("show_move_classifications")
        val HL_MISTAKES = booleanPreferencesKey("highlight_mistakes")
        val HL_BLUNDERS = booleanPreferencesKey("highlight_blunders")
        val HL_BRILLIANTS = booleanPreferencesKey("highlight_brilliants")
        val SHOW_OPENING_INFO = booleanPreferencesKey("show_opening_info")
        val SHOW_ACCURACY = booleanPreferencesKey("show_accuracy_score")
        val REVIEW_ANIM = booleanPreferencesKey("review_animation_enabled")
        val COACH_ENABLED = booleanPreferencesKey("coach_enabled")
        val SELECTED_COACH_ID = stringPreferencesKey("selected_coach_id")

        val PUZZLE_DIFF_OFFSET = intPreferencesKey("puzzle_difficulty_offset")
        val PUZZLE_THEME_PREF = stringPreferencesKey("preferred_puzzle_theme")
        val PUZZLE_SOUND = booleanPreferencesKey("puzzle_sound_enabled")
        val PUZZLE_HINTS = booleanPreferencesKey("puzzle_hints_enabled")
        val PUZZLE_EXPLAIN = booleanPreferencesKey("show_solution_explanation")
        val PUZZLE_AUTO_ADV = booleanPreferencesKey("puzzle_auto_advance")
        val TRAINING_TIMER = booleanPreferencesKey("training_timer_enabled")
        val REFLEX_TIER = stringPreferencesKey("default_reflex_tier")
        val TRAINING_ORIENT = stringPreferencesKey("training_orientation")
        val SAVE_TRAINING = booleanPreferencesKey("save_training_progress")

        val SOUND_SET = stringPreferencesKey("sound_set")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val PLAY_SOUNDS = booleanPreferencesKey("play_sounds")
        val MOVE_SOUNDS = booleanPreferencesKey("move_sounds")
        val CAPTURE_SOUNDS = booleanPreferencesKey("capture_sounds")
        val CHECK_SOUNDS = booleanPreferencesKey("check_sounds")
        val CHECKMATE_SOUNDS = booleanPreferencesKey("checkmate_sounds")
        val GAME_START_SOUNDS = booleanPreferencesKey("game_start_sounds")
        val GAME_END_SOUNDS = booleanPreferencesKey("game_end_sounds")
        val UI_SOUNDS = booleanPreferencesKey("ui_sounds")
        val NOTIFY_SOUNDS = booleanPreferencesKey("notification_sounds")
        val HAPTICS = booleanPreferencesKey("haptics")
        val HAPTIC_INTENSITY = intPreferencesKey("haptic_intensity")

        val NOTIFY_DAILY_PUZZLE = booleanPreferencesKey("notify_daily_puzzle")
        val NOTIFY_DAILY_TRAIN = booleanPreferencesKey("notify_daily_training")
        val NOTIFY_STREAK = booleanPreferencesKey("notify_daily_streak")
        val NOTIFY_EVENTS = booleanPreferencesKey("notify_events")
        val NOTIFY_ACH = booleanPreferencesKey("notify_achievements")
        val NOTIFY_GAME_DONE = booleanPreferencesKey("notify_game_completion")

        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val LARGE_TEXT = booleanPreferencesKey("large_text")
        val SCREEN_READER_HINTS = booleanPreferencesKey("screen_reader_hints")
        val TALKBACK_SQUARES = booleanPreferencesKey("talkback_square_labels")
        val COLORBLIND_BOARD = booleanPreferencesKey("colorblind_board")
        val LARGER_COORDS = booleanPreferencesKey("larger_board_coordinates")
        val HAPTIC_MOVE_CONFIRM = booleanPreferencesKey("haptic_move_confirm")

        val APP_LANG = stringPreferencesKey("app_language_tag")
        val CHESS_NOTATION = stringPreferencesKey("chess_notation")
        val COORD_FORMAT = stringPreferencesKey("coordinate_format")
        val NUMBER_FORMAT = stringPreferencesKey("number_format")
        val TIME_FORMAT = stringPreferencesKey("time_format")
        val WEEK_START = stringPreferencesKey("first_day_of_week")

        val DEV_DIAGNOSTICS = booleanPreferencesKey("developer_diagnostics_enabled")
        val DEBUG_LOGGING = booleanPreferencesKey("debug_logging_enabled")

        val UPDATE_AUTO_CHECK = booleanPreferencesKey("update_auto_check_enabled")
        val UPDATE_NOTIFICATIONS = booleanPreferencesKey("update_notifications_enabled")
        val UPDATE_BACKGROUND = booleanPreferencesKey("update_background_checks_enabled")
        val UPDATE_INTERVAL_HOURS = intPreferencesKey("update_check_interval_hours")
        val UPDATE_LAST_CHECK_MS = longPreferencesKey("update_last_check_ms")
        val UPDATE_LAST_SUCCESS_MS = longPreferencesKey("update_last_success_ms")
        val UPDATE_LAST_NOTIFIED_CODE = longPreferencesKey("update_last_notified_version_code")
        val UPDATE_DISMISSED_CODE = longPreferencesKey("update_dismissed_version_code")
        val UPDATE_CACHED_JSON = stringPreferencesKey("update_cached_json")
        val UPDATE_FAILURES = intPreferencesKey("update_consecutive_failures")
        val UPDATE_RETRY_AFTER_MS = longPreferencesKey("update_next_retry_after_ms")
        val UPDATE_DOWNLOADED_PATH = stringPreferencesKey("update_downloaded_apk_path")
        val UPDATE_DOWNLOADED_CODE = longPreferencesKey("update_downloaded_version_code")
        val UPDATE_DOWNLOADED_SHA = stringPreferencesKey("update_downloaded_apk_sha256")

        val FAV_EMOJIS = stringPreferencesKey("fav_emojis")
        val ACH_EMOJI = stringPreferencesKey("ach_emoji")
        val CUSTOM_BOTS_JSON = stringPreferencesKey("custom_bots_json")
        val BOT_AVATARS_JSON = stringPreferencesKey("bot_avatars_json")
        val DAILY_SOLVED = stringPreferencesKey("daily_solved")
        val ACTIVE_PROFILE_ID = stringPreferencesKey("active_profile_id")
        val PLAYER_COINS = intPreferencesKey("player_coins")
        val HIGHEST_EPOCH_DAY = longPreferencesKey("highest_seen_epoch_day")
        val HIGHEST_TIMESTAMP_MS = longPreferencesKey("highest_seen_timestamp_ms")
        val BEST_REFLEX_SCORE = intPreferencesKey("best_reflex_score")
        val BEST_SOLO_STREAK = intPreferencesKey("best_solo_chess_streak")
    }

    private fun Preferences.toSettings(): UserSettings {
        val coordStyle = enumOr(
            this[Keys.COORD_STYLE],
            if (this[Keys.SHOW_COORDS] == false) CoordinateStyle.NONE else CoordinateStyle.INSIDE,
        )
        return UserSettings(
            onboardingDone = this[Keys.ONBOARDING_DONE] ?: false,
            themeMode = enumOr(this[Keys.THEME_MODE], ThemeMode.DARK),
            backgroundStyle = enumOr(this[Keys.BACKGROUND_STYLE], BackgroundStyle.GRADIENT),
            accentColorHex = this[Keys.ACCENT_HEX] ?: 0xFF8B5CF6,
            uiDensity = enumOr(this[Keys.UI_DENSITY], UiDensity.STANDARD),
            fontScaleMultiplier = (this[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.35f),
            boldText = this[Keys.BOLD_TEXT] ?: false,
            showNavLabels = this[Keys.SHOW_NAV_LABELS] ?: true,
            compactNavigation = this[Keys.COMPACT_NAV] ?: false,
            roundedCards = this[Keys.ROUNDED_CARDS] ?: true,
            hapticUiFeedback = this[Keys.HAPTIC_UI] ?: true,
            activeExperiencePreset = this[Keys.ACTIVE_PRESET] ?: "custom",
            boardThemeId = this[Keys.BOARD_THEME] ?: "obsidian_violet",
            pieceSetId = this[Keys.PIECE_SET] ?: "neo",
            animePieceThemeId = this[Keys.ANIME_PIECE_THEME] ?: "none",
            customBoardLightHex = this[Keys.CUSTOM_BOARD_LIGHT] ?: 0L,
            customBoardDarkHex = this[Keys.CUSTOM_BOARD_DARK] ?: 0L,
            customBoardAssetUri = this[Keys.CUSTOM_BOARD_URI] ?: "",
            customPieceAssetUri = this[Keys.CUSTOM_PIECE_URI] ?: "",
            showCoordinates = coordStyle != CoordinateStyle.NONE,
            coordinateStyle = coordStyle,
            highlightLastMove = this[Keys.HIGHLIGHT_LAST] ?: true,
            highlightCheckSquare = this[Keys.HIGHLIGHT_CHECK] ?: true,
            showLegalHints = this[Keys.LEGAL_HINTS] ?: true,
            showCaptureIndicators = this[Keys.CAPTURE_INDICATORS] ?: true,
            legalIndicatorStyle = enumOr(this[Keys.LEGAL_STYLE], LegalIndicatorStyle.DOTS),
            showEngineArrows = this[Keys.SHOW_ARROWS] ?: true,
            showBoardLabels = this[Keys.SHOW_LABELS] ?: true,
            boardOrientation = enumOr(this[Keys.BOARD_ORIENTATION], BoardOrientation.AUTO),
            pieceScale = (this[Keys.PIECE_SCALE] ?: 0.86f).coerceIn(0.72f, 0.98f),
            animationSpeed = (this[Keys.ANIM_SPEED] ?: 2).coerceIn(0, 3),
            reduceMotion = this[Keys.REDUCE_MOTION] ?: false,
            dragAndDrop = this[Keys.DRAG_DROP] ?: true,
            tapToMove = this[Keys.TAP_MOVE] ?: true,
            moveConfirmation = this[Keys.MOVE_CONFIRM] ?: false,
            defaultBotId = this[Keys.DEFAULT_BOT] ?: "phantom",
            defaultTimePresetId = this[Keys.DEFAULT_TIME_PRESET] ?: "rapid_10_0",
            defaultGameMode = enumOr(this[Keys.DEFAULT_GAME_MODE], DefaultGameModePref.BOT),
            confirmResignation = this[Keys.CONFIRM_RESIGN] ?: true,
            confirmDrawOffer = this[Keys.CONFIRM_DRAW] ?: true,
            autoQueen = this[Keys.AUTO_QUEEN] ?: false,
            allowCasualTakebacks = this[Keys.ALLOW_TAKEBACKS] ?: true,
            enablePremoves = this[Keys.ENABLE_PREMOVES] ?: true,
            premoveConfirmation = this[Keys.PREMOVE_CONFIRM] ?: false,
            showMoveHistory = this[Keys.SHOW_MOVE_HISTORY] ?: true,
            showCapturedPieces = this[Keys.SHOW_CAPTURED] ?: true,
            showMaterialAdvantage = this[Keys.SHOW_MAT_ADV] ?: true,
            boardEffectsEnabled = this[Keys.BOARD_EFFECTS] ?: true,
            victoryAnimation = enumOr(this[Keys.VICTORY_ANIM], VictoryAnimationStyle.VIOLET_BURST),
            autoOpenReview = this[Keys.AUTO_OPEN_REVIEW] ?: false,
            autoSaveGames = this[Keys.AUTO_SAVE_GAMES] ?: true,
            botReactionsEnabled = this[Keys.BOT_REACTIONS] ?: true,
            botDelayMs = (this[Keys.BOT_DELAY_MS] ?: 750).coerceIn(300, 1800),
            customBaseMinutes = (this[Keys.CUSTOM_BASE_MIN] ?: 10).coerceIn(1, 90),
            customIncrementSec = (this[Keys.CUSTOM_INC_SEC] ?: 0).coerceIn(0, 60),
            customDelaySec = (this[Keys.CUSTOM_DELAY_SEC] ?: 0).coerceIn(0, 30),
            customClockPresetsJson = this[Keys.CUSTOM_CLOCK_PRESETS] ?: "[]",
            clockPosition = enumOr(this[Keys.CLOCK_POS], ClockPosition.TOP_AND_BOTTOM),
            clockFontScale = (this[Keys.CLOCK_FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.4f),
            lowTimeWarningEnabled = this[Keys.LOW_TIME_WARN] ?: true,
            lowTimeThresholdSec = (this[Keys.LOW_TIME_SEC] ?: 20).coerceIn(5, 60),
            clockSoundEnabled = this[Keys.CLOCK_SOUND] ?: true,
            clockVibrationEnabled = this[Keys.CLOCK_VIB] ?: true,
            showOpponentClock = this[Keys.SHOW_OPP_CLOCK] ?: true,
            showMoveTimes = this[Keys.SHOW_MOVE_TIMES] ?: true,
            engineEnabled = this[Keys.ENGINE_ENABLED] ?: true,
            defaultEngineId = this[Keys.DEFAULT_ENGINE] ?: "stockfish_17_1",
            stockfishDepth = (this[Keys.SF_DEPTH] ?: 15).coerceIn(6, 22),
            multiPvLines = (this[Keys.MULTIPV] ?: 3).coerceIn(1, 5),
            stockfishThreads = (this[Keys.SF_THREADS] ?: 2).coerceIn(1, 8),
            stockfishHashMb = (this[Keys.SF_HASH] ?: 64).coerceIn(16, 512),
            stockfishTimeMs = (this[Keys.SF_TIME] ?: 0).coerceIn(0, 5000),
            evalBarEnabled = this[Keys.EVAL_BAR_ENABLED] ?: true,
            showPvLines = this[Keys.SHOW_PV_LINES] ?: true,
            showEngineLines = this[Keys.SHOW_ENGINE_LINES] ?: true,
            autoAnalyzeCompleted = this[Keys.AUTO_ANALYZE] ?: false,
            engineRestartMode = enumOr(this[Keys.ENGINE_RESTART], EngineRestartMode.AUTO_RECOVER),
            reviewAnalysisDepth = (this[Keys.REVIEW_DEPTH] ?: 14).coerceIn(8, 18),
            showEvalGraph = this[Keys.SHOW_EVAL_GRAPH] ?: true,
            showMoveClassifications = this[Keys.SHOW_CLASSIFICATIONS] ?: true,
            highlightMistakes = this[Keys.HL_MISTAKES] ?: true,
            highlightBlunders = this[Keys.HL_BLUNDERS] ?: true,
            highlightBrilliants = this[Keys.HL_BRILLIANTS] ?: true,
            showOpeningInfo = this[Keys.SHOW_OPENING_INFO] ?: true,
            showAccuracyScore = this[Keys.SHOW_ACCURACY] ?: true,
            reviewAnimationEnabled = this[Keys.REVIEW_ANIM] ?: true,
            coachEnabled = this[Keys.COACH_ENABLED] ?: true,
            selectedCoachId = this[Keys.SELECTED_COACH_ID] ?: "phantom_default",
            puzzleDifficultyOffset = (this[Keys.PUZZLE_DIFF_OFFSET] ?: 0).coerceIn(-250, 250),
            preferredPuzzleTheme = this[Keys.PUZZLE_THEME_PREF] ?: "",
            puzzleSoundEnabled = this[Keys.PUZZLE_SOUND] ?: true,
            puzzleHintsEnabled = this[Keys.PUZZLE_HINTS] ?: true,
            showSolutionExplanation = this[Keys.PUZZLE_EXPLAIN] ?: true,
            puzzleAutoAdvance = this[Keys.PUZZLE_AUTO_ADV] ?: false,
            trainingTimerEnabled = this[Keys.TRAINING_TIMER] ?: true,
            defaultReflexTier = this[Keys.REFLEX_TIER] ?: "FOUNDATION",
            trainingOrientation = enumOr(this[Keys.TRAINING_ORIENT], BoardOrientation.AUTO),
            saveTrainingProgress = this[Keys.SAVE_TRAINING] ?: true,
            soundSetId = this[Keys.SOUND_SET] ?: "default",
            soundVolume = (this[Keys.SOUND_VOLUME] ?: 0.8f).coerceIn(0f, 1f),
            playSounds = this[Keys.PLAY_SOUNDS] ?: true,
            moveSounds = this[Keys.MOVE_SOUNDS] ?: true,
            captureSounds = this[Keys.CAPTURE_SOUNDS] ?: true,
            checkSounds = this[Keys.CHECK_SOUNDS] ?: true,
            checkmateSounds = this[Keys.CHECKMATE_SOUNDS] ?: true,
            gameStartSounds = this[Keys.GAME_START_SOUNDS] ?: true,
            gameEndSounds = this[Keys.GAME_END_SOUNDS] ?: true,
            interfaceSounds = this[Keys.UI_SOUNDS] ?: true,
            notificationSounds = this[Keys.NOTIFY_SOUNDS] ?: true,
            hapticFeedback = this[Keys.HAPTICS] ?: true,
            hapticIntensity = (this[Keys.HAPTIC_INTENSITY] ?: 2).coerceIn(1, 3),
            notifyDailyPuzzle = this[Keys.NOTIFY_DAILY_PUZZLE] ?: false,
            notifyDailyTraining = this[Keys.NOTIFY_DAILY_TRAIN] ?: false,
            notifyDailyStreak = this[Keys.NOTIFY_STREAK] ?: false,
            notifyEvents = this[Keys.NOTIFY_EVENTS] ?: false,
            notifyAchievements = this[Keys.NOTIFY_ACH] ?: true,
            notifyGameCompletion = this[Keys.NOTIFY_GAME_DONE] ?: true,
            highContrast = this[Keys.HIGH_CONTRAST] ?: false,
            largeText = this[Keys.LARGE_TEXT] ?: false,
            screenReaderHints = this[Keys.SCREEN_READER_HINTS] ?: true,
            talkBackSquareLabels = this[Keys.TALKBACK_SQUARES] ?: true,
            colorblindBoard = this[Keys.COLORBLIND_BOARD] ?: false,
            largerBoardCoordinates = this[Keys.LARGER_COORDS] ?: false,
            hapticMoveConfirm = this[Keys.HAPTIC_MOVE_CONFIRM] ?: false,
            appLanguageTag = this[Keys.APP_LANG] ?: "en-US",
            chessNotation = enumOr(this[Keys.CHESS_NOTATION], ChessNotationFormat.SAN_LETTER),
            coordinateFormat = enumOr(this[Keys.COORD_FORMAT], CoordinateFormat.LOWERCASE),
            numberFormat = enumOr(this[Keys.NUMBER_FORMAT], NumberFormatStyle.LOCALE_COMMA),
            timeFormat = enumOr(this[Keys.TIME_FORMAT], TimeFormatStyle.HOUR_24),
            firstDayOfWeek = enumOr(this[Keys.WEEK_START], FirstDayOfWeekPref.MONDAY),
            developerDiagnosticsEnabled = this[Keys.DEV_DIAGNOSTICS] ?: false,
            debugLoggingEnabled = this[Keys.DEBUG_LOGGING] ?: false,
            autoUpdateCheckEnabled = this[Keys.UPDATE_AUTO_CHECK] ?: true,
            updateNotificationsEnabled = this[Keys.UPDATE_NOTIFICATIONS] ?: true,
            backgroundUpdateChecksEnabled = this[Keys.UPDATE_BACKGROUND] ?: true,
            updateCheckIntervalHours = (this[Keys.UPDATE_INTERVAL_HOURS] ?: 12).coerceIn(6, 72),
            lastUpdateCheckMs = this[Keys.UPDATE_LAST_CHECK_MS] ?: 0L,
            lastSuccessfulUpdateCheckMs = this[Keys.UPDATE_LAST_SUCCESS_MS] ?: 0L,
            lastNotifiedVersionCode = this[Keys.UPDATE_LAST_NOTIFIED_CODE] ?: 0L,
            dismissedUpdateVersionCode = this[Keys.UPDATE_DISMISSED_CODE] ?: 0L,
            cachedUpdateJson = this[Keys.UPDATE_CACHED_JSON] ?: "",
            updateConsecutiveFailures = (this[Keys.UPDATE_FAILURES] ?: 0).coerceAtLeast(0),
            updateNextRetryAfterMs = this[Keys.UPDATE_RETRY_AFTER_MS] ?: 0L,
            downloadedApkPath = this[Keys.UPDATE_DOWNLOADED_PATH] ?: "",
            downloadedApkVersionCode = this[Keys.UPDATE_DOWNLOADED_CODE] ?: 0L,
            downloadedApkSha256 = this[Keys.UPDATE_DOWNLOADED_SHA] ?: "",
            favoriteEmojiIdsCsv = sanitizeFavoriteEmojis(this[Keys.FAV_EMOJIS] ?: "gg,brilliant,fire,crown,lumen_bloom,crimson_ember"),
            achievementEmoji = this[Keys.ACH_EMOJI] ?: "🏆",
            customBotsJson = this[Keys.CUSTOM_BOTS_JSON] ?: "",
            botAvatarOverridesJson = this[Keys.BOT_AVATARS_JSON] ?: "",
            dailyPuzzleSolvedDate = this[Keys.DAILY_SOLVED] ?: "",
            activeProfileId = this[Keys.ACTIVE_PROFILE_ID] ?: "local_player",
            playerCoins = (this[Keys.PLAYER_COINS] ?: 0).coerceAtLeast(0),
            highestSeenEpochDay = this[Keys.HIGHEST_EPOCH_DAY] ?: 0L,
            highestSeenTimestampMs = this[Keys.HIGHEST_TIMESTAMP_MS] ?: 0L,
            bestReflexScore = (this[Keys.BEST_REFLEX_SCORE] ?: 0).coerceAtLeast(0),
            bestSoloChessStreak = (this[Keys.BEST_SOLO_STREAK] ?: 0).coerceAtLeast(0),
        )
    }

    private fun MutablePreferences.write(next: UserSettings) {
        this[Keys.ONBOARDING_DONE] = next.onboardingDone
        this[Keys.THEME_MODE] = next.themeMode.name
        this[Keys.BACKGROUND_STYLE] = next.backgroundStyle.name
        this[Keys.ACCENT_HEX] = next.accentColorHex
        this[Keys.UI_DENSITY] = next.uiDensity.name
        this[Keys.FONT_SCALE] = next.fontScaleMultiplier
        this[Keys.BOLD_TEXT] = next.boldText
        this[Keys.SHOW_NAV_LABELS] = next.showNavLabels
        this[Keys.COMPACT_NAV] = next.compactNavigation
        this[Keys.ROUNDED_CARDS] = next.roundedCards
        this[Keys.HAPTIC_UI] = next.hapticUiFeedback
        this[Keys.ACTIVE_PRESET] = next.activeExperiencePreset

        this[Keys.BOARD_THEME] = next.boardThemeId
        this[Keys.PIECE_SET] = next.pieceSetId
        this[Keys.ANIME_PIECE_THEME] = next.animePieceThemeId
        this[Keys.CUSTOM_BOARD_LIGHT] = next.customBoardLightHex
        this[Keys.CUSTOM_BOARD_DARK] = next.customBoardDarkHex
        this[Keys.CUSTOM_BOARD_URI] = next.customBoardAssetUri
        this[Keys.CUSTOM_PIECE_URI] = next.customPieceAssetUri
        this[Keys.COORD_STYLE] = next.coordinateStyle.name
        this[Keys.SHOW_COORDS] = next.coordinateStyle != CoordinateStyle.NONE
        this[Keys.HIGHLIGHT_LAST] = next.highlightLastMove
        this[Keys.HIGHLIGHT_CHECK] = next.highlightCheckSquare
        this[Keys.LEGAL_HINTS] = next.showLegalHints
        this[Keys.CAPTURE_INDICATORS] = next.showCaptureIndicators
        this[Keys.LEGAL_STYLE] = next.legalIndicatorStyle.name
        this[Keys.SHOW_ARROWS] = next.showEngineArrows
        this[Keys.SHOW_LABELS] = next.showBoardLabels
        this[Keys.BOARD_ORIENTATION] = next.boardOrientation.name
        this[Keys.PIECE_SCALE] = next.pieceScale
        this[Keys.ANIM_SPEED] = next.animationSpeed
        this[Keys.REDUCE_MOTION] = next.reduceMotion
        this[Keys.DRAG_DROP] = next.dragAndDrop
        this[Keys.TAP_MOVE] = next.tapToMove
        this[Keys.MOVE_CONFIRM] = next.moveConfirmation

        this[Keys.DEFAULT_BOT] = next.defaultBotId
        this[Keys.DEFAULT_TIME_PRESET] = next.defaultTimePresetId
        this[Keys.DEFAULT_GAME_MODE] = next.defaultGameMode.name
        this[Keys.CONFIRM_RESIGN] = next.confirmResignation
        this[Keys.CONFIRM_DRAW] = next.confirmDrawOffer
        this[Keys.AUTO_QUEEN] = next.autoQueen
        this[Keys.ALLOW_TAKEBACKS] = next.allowCasualTakebacks
        this[Keys.ENABLE_PREMOVES] = next.enablePremoves
        this[Keys.PREMOVE_CONFIRM] = next.premoveConfirmation
        this[Keys.SHOW_MOVE_HISTORY] = next.showMoveHistory
        this[Keys.SHOW_CAPTURED] = next.showCapturedPieces
        this[Keys.SHOW_MAT_ADV] = next.showMaterialAdvantage
        this[Keys.BOARD_EFFECTS] = next.boardEffectsEnabled
        this[Keys.VICTORY_ANIM] = next.victoryAnimation.name
        this[Keys.AUTO_OPEN_REVIEW] = next.autoOpenReview
        this[Keys.AUTO_SAVE_GAMES] = next.autoSaveGames
        this[Keys.BOT_REACTIONS] = next.botReactionsEnabled
        this[Keys.BOT_DELAY_MS] = next.botDelayMs

        this[Keys.CUSTOM_BASE_MIN] = next.customBaseMinutes
        this[Keys.CUSTOM_INC_SEC] = next.customIncrementSec
        this[Keys.CUSTOM_DELAY_SEC] = next.customDelaySec
        this[Keys.CUSTOM_CLOCK_PRESETS] = next.customClockPresetsJson
        this[Keys.CLOCK_POS] = next.clockPosition.name
        this[Keys.CLOCK_FONT_SCALE] = next.clockFontScale
        this[Keys.LOW_TIME_WARN] = next.lowTimeWarningEnabled
        this[Keys.LOW_TIME_SEC] = next.lowTimeThresholdSec
        this[Keys.CLOCK_SOUND] = next.clockSoundEnabled
        this[Keys.CLOCK_VIB] = next.clockVibrationEnabled
        this[Keys.SHOW_OPP_CLOCK] = next.showOpponentClock
        this[Keys.SHOW_MOVE_TIMES] = next.showMoveTimes

        this[Keys.ENGINE_ENABLED] = next.engineEnabled
        this[Keys.DEFAULT_ENGINE] = next.defaultEngineId
        this[Keys.SF_DEPTH] = next.stockfishDepth
        this[Keys.MULTIPV] = next.multiPvLines
        this[Keys.SF_THREADS] = next.stockfishThreads
        this[Keys.SF_HASH] = next.stockfishHashMb
        this[Keys.SF_TIME] = next.stockfishTimeMs
        this[Keys.EVAL_BAR_ENABLED] = next.evalBarEnabled
        this[Keys.SHOW_PV_LINES] = next.showPvLines
        this[Keys.SHOW_ENGINE_LINES] = next.showEngineLines
        this[Keys.AUTO_ANALYZE] = next.autoAnalyzeCompleted
        this[Keys.ENGINE_RESTART] = next.engineRestartMode.name

        this[Keys.REVIEW_DEPTH] = next.reviewAnalysisDepth
        this[Keys.SHOW_EVAL_GRAPH] = next.showEvalGraph
        this[Keys.SHOW_CLASSIFICATIONS] = next.showMoveClassifications
        this[Keys.HL_MISTAKES] = next.highlightMistakes
        this[Keys.HL_BLUNDERS] = next.highlightBlunders
        this[Keys.HL_BRILLIANTS] = next.highlightBrilliants
        this[Keys.SHOW_OPENING_INFO] = next.showOpeningInfo
        this[Keys.SHOW_ACCURACY] = next.showAccuracyScore
        this[Keys.REVIEW_ANIM] = next.reviewAnimationEnabled
        this[Keys.COACH_ENABLED] = next.coachEnabled
        this[Keys.SELECTED_COACH_ID] = next.selectedCoachId

        this[Keys.PUZZLE_DIFF_OFFSET] = next.puzzleDifficultyOffset
        this[Keys.PUZZLE_THEME_PREF] = next.preferredPuzzleTheme
        this[Keys.PUZZLE_SOUND] = next.puzzleSoundEnabled
        this[Keys.PUZZLE_HINTS] = next.puzzleHintsEnabled
        this[Keys.PUZZLE_EXPLAIN] = next.showSolutionExplanation
        this[Keys.PUZZLE_AUTO_ADV] = next.puzzleAutoAdvance
        this[Keys.TRAINING_TIMER] = next.trainingTimerEnabled
        this[Keys.REFLEX_TIER] = next.defaultReflexTier
        this[Keys.TRAINING_ORIENT] = next.trainingOrientation.name
        this[Keys.SAVE_TRAINING] = next.saveTrainingProgress

        this[Keys.SOUND_SET] = next.soundSetId
        this[Keys.SOUND_VOLUME] = next.soundVolume
        this[Keys.PLAY_SOUNDS] = next.playSounds
        this[Keys.MOVE_SOUNDS] = next.moveSounds
        this[Keys.CAPTURE_SOUNDS] = next.captureSounds
        this[Keys.CHECK_SOUNDS] = next.checkSounds
        this[Keys.CHECKMATE_SOUNDS] = next.checkmateSounds
        this[Keys.GAME_START_SOUNDS] = next.gameStartSounds
        this[Keys.GAME_END_SOUNDS] = next.gameEndSounds
        this[Keys.UI_SOUNDS] = next.interfaceSounds
        this[Keys.NOTIFY_SOUNDS] = next.notificationSounds
        this[Keys.HAPTICS] = next.hapticFeedback
        this[Keys.HAPTIC_INTENSITY] = next.hapticIntensity

        this[Keys.NOTIFY_DAILY_PUZZLE] = next.notifyDailyPuzzle
        this[Keys.NOTIFY_DAILY_TRAIN] = next.notifyDailyTraining
        this[Keys.NOTIFY_STREAK] = next.notifyDailyStreak
        this[Keys.NOTIFY_EVENTS] = next.notifyEvents
        this[Keys.NOTIFY_ACH] = next.notifyAchievements
        this[Keys.NOTIFY_GAME_DONE] = next.notifyGameCompletion

        this[Keys.HIGH_CONTRAST] = next.highContrast
        this[Keys.LARGE_TEXT] = next.largeText
        this[Keys.SCREEN_READER_HINTS] = next.screenReaderHints
        this[Keys.TALKBACK_SQUARES] = next.talkBackSquareLabels
        this[Keys.COLORBLIND_BOARD] = next.colorblindBoard
        this[Keys.LARGER_COORDS] = next.largerBoardCoordinates
        this[Keys.HAPTIC_MOVE_CONFIRM] = next.hapticMoveConfirm

        this[Keys.APP_LANG] = next.appLanguageTag
        this[Keys.CHESS_NOTATION] = next.chessNotation.name
        this[Keys.COORD_FORMAT] = next.coordinateFormat.name
        this[Keys.NUMBER_FORMAT] = next.numberFormat.name
        this[Keys.TIME_FORMAT] = next.timeFormat.name
        this[Keys.WEEK_START] = next.firstDayOfWeek.name

        this[Keys.DEV_DIAGNOSTICS] = next.developerDiagnosticsEnabled
        this[Keys.DEBUG_LOGGING] = next.debugLoggingEnabled

        this[Keys.UPDATE_AUTO_CHECK] = next.autoUpdateCheckEnabled
        this[Keys.UPDATE_NOTIFICATIONS] = next.updateNotificationsEnabled
        this[Keys.UPDATE_BACKGROUND] = next.backgroundUpdateChecksEnabled
        this[Keys.UPDATE_INTERVAL_HOURS] = next.updateCheckIntervalHours
        this[Keys.UPDATE_LAST_CHECK_MS] = next.lastUpdateCheckMs
        this[Keys.UPDATE_LAST_SUCCESS_MS] = next.lastSuccessfulUpdateCheckMs
        this[Keys.UPDATE_LAST_NOTIFIED_CODE] = next.lastNotifiedVersionCode
        this[Keys.UPDATE_DISMISSED_CODE] = next.dismissedUpdateVersionCode
        this[Keys.UPDATE_CACHED_JSON] = next.cachedUpdateJson
        this[Keys.UPDATE_FAILURES] = next.updateConsecutiveFailures
        this[Keys.UPDATE_RETRY_AFTER_MS] = next.updateNextRetryAfterMs
        this[Keys.UPDATE_DOWNLOADED_PATH] = next.downloadedApkPath
        this[Keys.UPDATE_DOWNLOADED_CODE] = next.downloadedApkVersionCode
        this[Keys.UPDATE_DOWNLOADED_SHA] = next.downloadedApkSha256

        this[Keys.FAV_EMOJIS] = next.favoriteEmojiIdsCsv
        this[Keys.ACH_EMOJI] = next.achievementEmoji
        this[Keys.CUSTOM_BOTS_JSON] = next.customBotsJson
        this[Keys.BOT_AVATARS_JSON] = next.botAvatarOverridesJson
        this[Keys.DAILY_SOLVED] = next.dailyPuzzleSolvedDate
        this[Keys.ACTIVE_PROFILE_ID] = next.activeProfileId
        this[Keys.PLAYER_COINS] = next.playerCoins
        this[Keys.HIGHEST_EPOCH_DAY] = next.highestSeenEpochDay
        this[Keys.HIGHEST_TIMESTAMP_MS] = next.highestSeenTimestampMs
        this[Keys.BEST_REFLEX_SCORE] = next.bestReflexScore
        this[Keys.BEST_SOLO_STREAK] = next.bestSoloChessStreak
    }

    private inline fun <reified T : Enum<T>> enumOr(name: String?, fallback: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: fallback

    val settings: Flow<UserSettings> =
        context.settingsStore.data.map { it.toSettings() }

    suspend fun update(transform: (UserSettings) -> UserSettings) {
        context.settingsStore.edit { p ->
            p.write(transform(p.toSettings()))
        }
    }

    /** Resets UI/preference fields to defaults while preserving user profile id, coins, and earned scores. */
    suspend fun resetPreferencesPreservingAccount() {
        update { cur ->
            UserSettings(
                onboardingDone = cur.onboardingDone,
                activeProfileId = cur.activeProfileId,
                playerCoins = cur.playerCoins,
                dailyPuzzleSolvedDate = cur.dailyPuzzleSolvedDate,
                highestSeenEpochDay = cur.highestSeenEpochDay,
                highestSeenTimestampMs = cur.highestSeenTimestampMs,
                bestReflexScore = cur.bestReflexScore,
                bestSoloChessStreak = cur.bestSoloChessStreak,
                customBotsJson = cur.customBotsJson,
                botAvatarOverridesJson = cur.botAvatarOverridesJson,
                lastUpdateCheckMs = cur.lastUpdateCheckMs,
                lastSuccessfulUpdateCheckMs = cur.lastSuccessfulUpdateCheckMs,
                lastNotifiedVersionCode = cur.lastNotifiedVersionCode,
                cachedUpdateJson = cur.cachedUpdateJson,
            )
        }
    }
}
