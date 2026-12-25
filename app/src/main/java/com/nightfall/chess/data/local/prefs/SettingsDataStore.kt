package com.nightfall.chess.data.local.prefs

import android.content.Context
import androidx.datastore.core.DataStore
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
    LIGHT("Light Mode"),
    DARK("Dark Mode"),
}

enum class UiDensity(val label: String) {
    COMFORTABLE("Comfortable"),
    COMPACT("Compact"),
}

enum class BackgroundStyle(val label: String) {
    SOLID("Solid"),
    GRADIENT("Nightfall Gradient"),
}

enum class BoardOrientation(val label: String) {
    AUTO("Player Side"),
    WHITE("White at Bottom"),
    BLACK("Black at Bottom"),
}

data class UserSettings(
    val onboardingDone: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val backgroundStyle: BackgroundStyle = BackgroundStyle.GRADIENT,
    val uiDensity: UiDensity = UiDensity.COMFORTABLE,
    val boardThemeId: String = "obsidian_violet",
    val pieceSetId: String = "neo",
    val soundSetId: String = "default",
    val showCoordinates: Boolean = true,
    val highlightLastMove: Boolean = true,
    val showEngineArrows: Boolean = true,
    val showBoardLabels: Boolean = true,
    val showMoveTimes: Boolean = true,
    val animationSpeed: Int = 2, // 0 off, 1 slow, 2 normal, 3 fast
    val reduceMotion: Boolean = false,
    val dragAndDrop: Boolean = true,
    val tapToMove: Boolean = true,
    val showLegalHints: Boolean = true,
    val moveConfirmation: Boolean = false,
    val boardOrientation: BoardOrientation = BoardOrientation.AUTO,
    val stockfishDepth: Int = 15,
    val stockfishTimeMs: Int = 0,
    val stockfishThreads: Int = 2,
    val stockfishHashMb: Int = 64,
    val multiPvLines: Int = 3,
    val botDelayMs: Int = 750,
    val defaultBotId: String = "phantom",
    val defaultTimePresetId: String = "rapid_10_0",
    val hapticFeedback: Boolean = true,
    val autoQueen: Boolean = false,
    val playSounds: Boolean = true,
    val moveSounds: Boolean = true,
    val captureSounds: Boolean = true,
    val checkSounds: Boolean = true,
    val checkmateSounds: Boolean = true,
    val interfaceSounds: Boolean = true,
    val soundVolume: Float = 0.8f,
    val highContrast: Boolean = false,
    val largeText: Boolean = false,
    val colorblindBoard: Boolean = false,
    val coordinateStyle: CoordinateStyle = CoordinateStyle.INSIDE,
    val legalIndicatorStyle: LegalIndicatorStyle = LegalIndicatorStyle.DOTS,
    val victoryAnimation: VictoryAnimationStyle = VictoryAnimationStyle.VIOLET_BURST,
    val animePieceThemeId: String = "none",
    val customBoardLightHex: Long = 0L,
    val customBoardDarkHex: Long = 0L,
    val accentColorHex: Long = 0xFF8B5CF6,
    val coachEnabled: Boolean = true,
    val evalBarEnabled: Boolean = true,
    val boardEffectsEnabled: Boolean = true,
    val botReactionsEnabled: Boolean = true,
    val favoriteEmojiIdsCsv: String = "gg,brilliant,fire,crown,peanut,flame_hashira",
    val achievementEmoji: String = "🏆",
    val customBoardAssetUri: String = "",
    val customPieceAssetUri: String = "",
    val customBotsJson: String = "",
    val botAvatarOverridesJson: String = "",
    val dailyPuzzleSolvedDate: String = "",
    val activeProfileId: String = "local_player",
    val playerCoins: Int = 0,
    val highestSeenEpochDay: Long = 0L,
    val highestSeenTimestampMs: Long = 0L,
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
        val UI_DENSITY = stringPreferencesKey("ui_density")
        val BOARD_THEME = stringPreferencesKey("board_theme")
        val PIECE_SET = stringPreferencesKey("piece_set")
        val SOUND_SET = stringPreferencesKey("sound_set")
        val SHOW_COORDS = booleanPreferencesKey("show_coords")
        val HIGHLIGHT_LAST = booleanPreferencesKey("highlight_last")
        val SHOW_ARROWS = booleanPreferencesKey("show_arrows")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val SHOW_MOVE_TIMES = booleanPreferencesKey("show_move_times")
        val ANIM_SPEED = intPreferencesKey("anim_speed")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val DRAG_DROP = booleanPreferencesKey("drag_drop")
        val TAP_MOVE = booleanPreferencesKey("tap_move")
        val LEGAL_HINTS = booleanPreferencesKey("legal_hints")
        val MOVE_CONFIRM = booleanPreferencesKey("move_confirm")
        val BOARD_ORIENTATION = stringPreferencesKey("board_orientation")
        val SF_DEPTH = intPreferencesKey("sf_depth")
        val SF_TIME = intPreferencesKey("sf_time_ms")
        val SF_THREADS = intPreferencesKey("sf_threads")
        val SF_HASH = intPreferencesKey("sf_hash")
        val MULTIPV = intPreferencesKey("multipv")
        val BOT_DELAY_MS = intPreferencesKey("bot_delay_ms")
        val DEFAULT_BOT = stringPreferencesKey("default_bot")
        val DEFAULT_TIME_PRESET = stringPreferencesKey("default_time_preset")
        val HAPTICS = booleanPreferencesKey("haptics")
        val AUTO_QUEEN = booleanPreferencesKey("auto_queen")
        val PLAY_SOUNDS = booleanPreferencesKey("play_sounds")
        val MOVE_SOUNDS = booleanPreferencesKey("move_sounds")
        val CAPTURE_SOUNDS = booleanPreferencesKey("capture_sounds")
        val CHECK_SOUNDS = booleanPreferencesKey("check_sounds")
        val CHECKMATE_SOUNDS = booleanPreferencesKey("checkmate_sounds")
        val UI_SOUNDS = booleanPreferencesKey("ui_sounds")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val LARGE_TEXT = booleanPreferencesKey("large_text")
        val COLORBLIND_BOARD = booleanPreferencesKey("colorblind_board")
        val COORD_STYLE = stringPreferencesKey("coord_style")
        val LEGAL_STYLE = stringPreferencesKey("legal_indicator_style")
        val VICTORY_ANIM = stringPreferencesKey("victory_animation")
        val ANIME_PIECE_THEME = stringPreferencesKey("anime_piece_theme")
        val CUSTOM_BOARD_LIGHT = longPreferencesKey("custom_board_light")
        val CUSTOM_BOARD_DARK = longPreferencesKey("custom_board_dark")
        val ACCENT_HEX = longPreferencesKey("accent_hex")
        val COACH_ENABLED = booleanPreferencesKey("coach_enabled")
        val EVAL_BAR_ENABLED = booleanPreferencesKey("eval_bar_enabled")
        val BOARD_EFFECTS = booleanPreferencesKey("board_effects")
        val BOT_REACTIONS = booleanPreferencesKey("bot_reactions_enabled")
        val FAV_EMOJIS = stringPreferencesKey("fav_emojis")
        val ACH_EMOJI = stringPreferencesKey("ach_emoji")
        val CUSTOM_BOARD_URI = stringPreferencesKey("custom_board_uri")
        val CUSTOM_PIECE_URI = stringPreferencesKey("custom_piece_uri")
        val CUSTOM_BOTS_JSON = stringPreferencesKey("custom_bots_json")
        val BOT_AVATARS_JSON = stringPreferencesKey("bot_avatars_json")
        val DAILY_SOLVED = stringPreferencesKey("daily_solved")
        val ACTIVE_PROFILE_ID = stringPreferencesKey("active_profile_id")
        val PLAYER_COINS = intPreferencesKey("player_coins")
        val HIGHEST_EPOCH_DAY = longPreferencesKey("highest_seen_epoch_day")
        val HIGHEST_TIMESTAMP_MS = longPreferencesKey("highest_seen_timestamp_ms")
    }

    private fun Preferences.toSettings(): UserSettings =
        UserSettings(
            onboardingDone = this[Keys.ONBOARDING_DONE] ?: false,
            themeMode = enumOr(this[Keys.THEME_MODE], ThemeMode.SYSTEM),
            backgroundStyle = enumOr(this[Keys.BACKGROUND_STYLE], BackgroundStyle.GRADIENT),
            uiDensity = enumOr(this[Keys.UI_DENSITY], UiDensity.COMFORTABLE),
            boardThemeId = this[Keys.BOARD_THEME] ?: "obsidian_violet",
            pieceSetId = this[Keys.PIECE_SET] ?: "neo",
            soundSetId = this[Keys.SOUND_SET] ?: "default",
            showCoordinates = this[Keys.SHOW_COORDS] ?: true,
            highlightLastMove = this[Keys.HIGHLIGHT_LAST] ?: true,
            showEngineArrows = this[Keys.SHOW_ARROWS] ?: true,
            showBoardLabels = this[Keys.SHOW_LABELS] ?: true,
            showMoveTimes = this[Keys.SHOW_MOVE_TIMES] ?: true,
            animationSpeed = this[Keys.ANIM_SPEED] ?: 2,
            reduceMotion = this[Keys.REDUCE_MOTION] ?: false,
            dragAndDrop = this[Keys.DRAG_DROP] ?: true,
            tapToMove = this[Keys.TAP_MOVE] ?: true,
            showLegalHints = this[Keys.LEGAL_HINTS] ?: true,
            moveConfirmation = this[Keys.MOVE_CONFIRM] ?: false,
            boardOrientation = enumOr(this[Keys.BOARD_ORIENTATION], BoardOrientation.AUTO),
            stockfishDepth = this[Keys.SF_DEPTH] ?: 15,
            stockfishTimeMs = this[Keys.SF_TIME] ?: 0,
            stockfishThreads = this[Keys.SF_THREADS] ?: 2,
            stockfishHashMb = this[Keys.SF_HASH] ?: 64,
            multiPvLines = this[Keys.MULTIPV] ?: 3,
            botDelayMs = (this[Keys.BOT_DELAY_MS] ?: 750).coerceIn(300, 1800),
            defaultBotId = this[Keys.DEFAULT_BOT] ?: "phantom",
            defaultTimePresetId = this[Keys.DEFAULT_TIME_PRESET] ?: "rapid_10_0",
            hapticFeedback = this[Keys.HAPTICS] ?: true,
            autoQueen = this[Keys.AUTO_QUEEN] ?: false,
            playSounds = this[Keys.PLAY_SOUNDS] ?: true,
            moveSounds = this[Keys.MOVE_SOUNDS] ?: true,
            captureSounds = this[Keys.CAPTURE_SOUNDS] ?: true,
            checkSounds = this[Keys.CHECK_SOUNDS] ?: true,
            checkmateSounds = this[Keys.CHECKMATE_SOUNDS] ?: true,
            interfaceSounds = this[Keys.UI_SOUNDS] ?: true,
            soundVolume = this[Keys.SOUND_VOLUME] ?: 0.8f,
            highContrast = this[Keys.HIGH_CONTRAST] ?: false,
            largeText = this[Keys.LARGE_TEXT] ?: false,
            colorblindBoard = this[Keys.COLORBLIND_BOARD] ?: false,
            coordinateStyle = enumOr(this[Keys.COORD_STYLE], if (this[Keys.SHOW_COORDS] == false) CoordinateStyle.NONE else CoordinateStyle.INSIDE),
            legalIndicatorStyle = enumOr(this[Keys.LEGAL_STYLE], LegalIndicatorStyle.DOTS),
            victoryAnimation = enumOr(this[Keys.VICTORY_ANIM], VictoryAnimationStyle.VIOLET_BURST),
            animePieceThemeId = this[Keys.ANIME_PIECE_THEME] ?: "none",
            customBoardLightHex = this[Keys.CUSTOM_BOARD_LIGHT] ?: 0L,
            customBoardDarkHex = this[Keys.CUSTOM_BOARD_DARK] ?: 0L,
            accentColorHex = this[Keys.ACCENT_HEX] ?: 0xFF8B5CF6,
            coachEnabled = this[Keys.COACH_ENABLED] ?: true,
            evalBarEnabled = this[Keys.EVAL_BAR_ENABLED] ?: true,
            boardEffectsEnabled = this[Keys.BOARD_EFFECTS] ?: true,
            botReactionsEnabled = this[Keys.BOT_REACTIONS] ?: true,
            favoriteEmojiIdsCsv = sanitizeFavoriteEmojis(this[Keys.FAV_EMOJIS] ?: "gg,brilliant,fire,crown,lumen_bloom,crimson_ember"),
            achievementEmoji = this[Keys.ACH_EMOJI] ?: "🏆",
            customBoardAssetUri = this[Keys.CUSTOM_BOARD_URI] ?: "",
            customPieceAssetUri = this[Keys.CUSTOM_PIECE_URI] ?: "",
            customBotsJson = this[Keys.CUSTOM_BOTS_JSON] ?: "",
            botAvatarOverridesJson = this[Keys.BOT_AVATARS_JSON] ?: "",
            dailyPuzzleSolvedDate = this[Keys.DAILY_SOLVED] ?: "",
            activeProfileId = this[Keys.ACTIVE_PROFILE_ID] ?: "local_player",
            playerCoins = (this[Keys.PLAYER_COINS] ?: 0).coerceAtLeast(0),
            highestSeenEpochDay = this[Keys.HIGHEST_EPOCH_DAY] ?: 0L,
            highestSeenTimestampMs = this[Keys.HIGHEST_TIMESTAMP_MS] ?: 0L,
        )

    private fun androidx.datastore.preferences.core.MutablePreferences.write(next: UserSettings) {
        this[Keys.ONBOARDING_DONE] = next.onboardingDone
        this[Keys.THEME_MODE] = next.themeMode.name
        this[Keys.BACKGROUND_STYLE] = next.backgroundStyle.name
        this[Keys.UI_DENSITY] = next.uiDensity.name
        this[Keys.BOARD_THEME] = next.boardThemeId
        this[Keys.PIECE_SET] = next.pieceSetId
        this[Keys.SOUND_SET] = next.soundSetId
        this[Keys.SHOW_COORDS] = next.showCoordinates
        this[Keys.HIGHLIGHT_LAST] = next.highlightLastMove
        this[Keys.SHOW_ARROWS] = next.showEngineArrows
        this[Keys.SHOW_LABELS] = next.showBoardLabels
        this[Keys.SHOW_MOVE_TIMES] = next.showMoveTimes
        this[Keys.ANIM_SPEED] = next.animationSpeed
        this[Keys.REDUCE_MOTION] = next.reduceMotion
        this[Keys.DRAG_DROP] = next.dragAndDrop
        this[Keys.TAP_MOVE] = next.tapToMove
        this[Keys.LEGAL_HINTS] = next.showLegalHints
        this[Keys.MOVE_CONFIRM] = next.moveConfirmation
        this[Keys.BOARD_ORIENTATION] = next.boardOrientation.name
        this[Keys.SF_DEPTH] = next.stockfishDepth
        this[Keys.SF_TIME] = next.stockfishTimeMs
        this[Keys.SF_THREADS] = next.stockfishThreads
        this[Keys.SF_HASH] = next.stockfishHashMb
        this[Keys.MULTIPV] = next.multiPvLines
        this[Keys.BOT_DELAY_MS] = next.botDelayMs
        this[Keys.DEFAULT_BOT] = next.defaultBotId
        this[Keys.DEFAULT_TIME_PRESET] = next.defaultTimePresetId
        this[Keys.HAPTICS] = next.hapticFeedback
        this[Keys.AUTO_QUEEN] = next.autoQueen
        this[Keys.PLAY_SOUNDS] = next.playSounds
        this[Keys.MOVE_SOUNDS] = next.moveSounds
        this[Keys.CAPTURE_SOUNDS] = next.captureSounds
        this[Keys.CHECK_SOUNDS] = next.checkSounds
        this[Keys.CHECKMATE_SOUNDS] = next.checkmateSounds
        this[Keys.UI_SOUNDS] = next.interfaceSounds
        this[Keys.SOUND_VOLUME] = next.soundVolume
        this[Keys.HIGH_CONTRAST] = next.highContrast
        this[Keys.LARGE_TEXT] = next.largeText
        this[Keys.COLORBLIND_BOARD] = next.colorblindBoard
        this[Keys.COORD_STYLE] = next.coordinateStyle.name
        this[Keys.SHOW_COORDS] = next.coordinateStyle != CoordinateStyle.NONE
        this[Keys.LEGAL_STYLE] = next.legalIndicatorStyle.name
        this[Keys.VICTORY_ANIM] = next.victoryAnimation.name
        this[Keys.ANIME_PIECE_THEME] = next.animePieceThemeId
        this[Keys.CUSTOM_BOARD_LIGHT] = next.customBoardLightHex
        this[Keys.CUSTOM_BOARD_DARK] = next.customBoardDarkHex
        this[Keys.ACCENT_HEX] = next.accentColorHex
        this[Keys.COACH_ENABLED] = next.coachEnabled
        this[Keys.EVAL_BAR_ENABLED] = next.evalBarEnabled
        this[Keys.BOARD_EFFECTS] = next.boardEffectsEnabled
        this[Keys.BOT_REACTIONS] = next.botReactionsEnabled
        this[Keys.FAV_EMOJIS] = next.favoriteEmojiIdsCsv
        this[Keys.ACH_EMOJI] = next.achievementEmoji
        this[Keys.CUSTOM_BOARD_URI] = next.customBoardAssetUri
        this[Keys.CUSTOM_PIECE_URI] = next.customPieceAssetUri
        this[Keys.CUSTOM_BOTS_JSON] = next.customBotsJson
        this[Keys.BOT_AVATARS_JSON] = next.botAvatarOverridesJson
        this[Keys.DAILY_SOLVED] = next.dailyPuzzleSolvedDate
        this[Keys.ACTIVE_PROFILE_ID] = next.activeProfileId
        this[Keys.PLAYER_COINS] = next.playerCoins
        this[Keys.HIGHEST_EPOCH_DAY] = next.highestSeenEpochDay
        this[Keys.HIGHEST_TIMESTAMP_MS] = next.highestSeenTimestampMs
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
}
