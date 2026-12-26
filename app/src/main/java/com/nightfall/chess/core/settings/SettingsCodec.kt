package com.nightfall.chess.core.settings

import com.nightfall.chess.core.customization.CoordinateStyle
import com.nightfall.chess.core.customization.LegalIndicatorStyle
import com.nightfall.chess.core.customization.VictoryAnimationStyle
import com.nightfall.chess.data.local.prefs.BackgroundStyle
import com.nightfall.chess.data.local.prefs.BoardOrientation
import com.nightfall.chess.data.local.prefs.ChessNotationFormat
import com.nightfall.chess.data.local.prefs.ClockPosition
import com.nightfall.chess.data.local.prefs.CoordinateFormat
import com.nightfall.chess.data.local.prefs.DefaultGameModePref
import com.nightfall.chess.data.local.prefs.EngineRestartMode
import com.nightfall.chess.data.local.prefs.FirstDayOfWeekPref
import com.nightfall.chess.data.local.prefs.NumberFormatStyle
import com.nightfall.chess.data.local.prefs.ThemeMode
import com.nightfall.chess.data.local.prefs.TimeFormatStyle
import com.nightfall.chess.data.local.prefs.UiDensity
import com.nightfall.chess.data.local.prefs.UserSettings

data class CustomClockPreset(
    val id: String,
    val name: String,
    val baseMinutes: Int,
    val incrementSec: Int,
    val delaySec: Int,
) {
    val label: String
        get() =
            if (delaySec > 0) "${baseMinutes}m+${incrementSec}s (d${delaySec}s)"
            else "$baseMinutes+$incrementSec"
}

/** Pure Kotlin JSON serializer/deserializer so settings import/export works offline and in pure JVM tests. */
object SettingsCodec {
    internal fun parseJson(raw: String): Any? = JsonReader(raw).readValue()

    internal fun escapeJson(s: String): String = esc(s)
    fun encodeClockPresets(list: List<CustomClockPreset>): String =
        list.joinToString(prefix = "[", postfix = "]", separator = ",") { p ->
            """{"id":"${esc(p.id)}","name":"${esc(p.name)}","baseMinutes":${p.baseMinutes},"incrementSec":${p.incrementSec},"delaySec":${p.delaySec}}"""
        }

    fun decodeClockPresets(raw: String): List<CustomClockPreset> =
        runCatching {
            val trimmed = raw.trim()
            if (trimmed.isEmpty() || trimmed == "[]") return emptyList()
            val arr = JsonReader(trimmed).readValue() as? List<*> ?: return emptyList()
            arr.mapIndexedNotNull { i, item ->
                val obj = item as? Map<*, *> ?: return@mapIndexedNotNull null
                CustomClockPreset(
                    id = (obj["id"] as? String)?.ifBlank { "custom_$i" } ?: "custom_$i",
                    name = (obj["name"] as? String)?.ifBlank { "Custom ${i + 1}" } ?: "Custom ${i + 1}",
                    baseMinutes = numInt(obj["baseMinutes"], 10).coerceIn(1, 90),
                    incrementSec = numInt(obj["incrementSec"], 0).coerceIn(0, 60),
                    delaySec = numInt(obj["delaySec"], 0).coerceIn(0, 30),
                )
            }
        }.getOrDefault(emptyList())

    fun encodeSettings(s: UserSettings): String {
        val fields = linkedMapOf<String, Any>(
            "app" to "NightfallChessSettings",
            "version" to 410,
            "themeMode" to s.themeMode.name,
            "backgroundStyle" to s.backgroundStyle.name,
            "accentColorHex" to s.accentColorHex,
            "uiDensity" to s.uiDensity.name,
            "fontScaleMultiplier" to s.fontScaleMultiplier.toDouble(),
            "boldText" to s.boldText,
            "showNavLabels" to s.showNavLabels,
            "compactNavigation" to s.compactNavigation,
            "roundedCards" to s.roundedCards,
            "hapticUiFeedback" to s.hapticUiFeedback,
            "activeExperiencePreset" to s.activeExperiencePreset,
            "boardThemeId" to s.boardThemeId,
            "pieceSetId" to s.pieceSetId,
            "animePieceThemeId" to s.animePieceThemeId,
            "customBoardLightHex" to s.customBoardLightHex,
            "customBoardDarkHex" to s.customBoardDarkHex,
            "coordinateStyle" to s.coordinateStyle.name,
            "highlightLastMove" to s.highlightLastMove,
            "highlightCheckSquare" to s.highlightCheckSquare,
            "showLegalHints" to s.showLegalHints,
            "showCaptureIndicators" to s.showCaptureIndicators,
            "legalIndicatorStyle" to s.legalIndicatorStyle.name,
            "showEngineArrows" to s.showEngineArrows,
            "showBoardLabels" to s.showBoardLabels,
            "boardOrientation" to s.boardOrientation.name,
            "pieceScale" to s.pieceScale.toDouble(),
            "animationSpeed" to s.animationSpeed,
            "reduceMotion" to s.reduceMotion,
            "dragAndDrop" to s.dragAndDrop,
            "tapToMove" to s.tapToMove,
            "moveConfirmation" to s.moveConfirmation,
            "defaultBotId" to s.defaultBotId,
            "defaultTimePresetId" to s.defaultTimePresetId,
            "defaultGameMode" to s.defaultGameMode.name,
            "confirmResignation" to s.confirmResignation,
            "confirmDrawOffer" to s.confirmDrawOffer,
            "autoQueen" to s.autoQueen,
            "allowCasualTakebacks" to s.allowCasualTakebacks,
            "enablePremoves" to s.enablePremoves,
            "premoveConfirmation" to s.premoveConfirmation,
            "showMoveHistory" to s.showMoveHistory,
            "showCapturedPieces" to s.showCapturedPieces,
            "showMaterialAdvantage" to s.showMaterialAdvantage,
            "boardEffectsEnabled" to s.boardEffectsEnabled,
            "victoryAnimation" to s.victoryAnimation.name,
            "autoOpenReview" to s.autoOpenReview,
            "autoSaveGames" to s.autoSaveGames,
            "botReactionsEnabled" to s.botReactionsEnabled,
            "botDelayMs" to s.botDelayMs,
            "customBaseMinutes" to s.customBaseMinutes,
            "customIncrementSec" to s.customIncrementSec,
            "customDelaySec" to s.customDelaySec,
            "customClockPresetsJson" to s.customClockPresetsJson,
            "clockPosition" to s.clockPosition.name,
            "clockFontScale" to s.clockFontScale.toDouble(),
            "lowTimeWarningEnabled" to s.lowTimeWarningEnabled,
            "lowTimeThresholdSec" to s.lowTimeThresholdSec,
            "clockSoundEnabled" to s.clockSoundEnabled,
            "clockVibrationEnabled" to s.clockVibrationEnabled,
            "showOpponentClock" to s.showOpponentClock,
            "showMoveTimes" to s.showMoveTimes,
            "engineEnabled" to s.engineEnabled,
            "defaultEngineId" to s.defaultEngineId,
            "stockfishDepth" to s.stockfishDepth,
            "multiPvLines" to s.multiPvLines,
            "stockfishThreads" to s.stockfishThreads,
            "stockfishHashMb" to s.stockfishHashMb,
            "stockfishTimeMs" to s.stockfishTimeMs,
            "evalBarEnabled" to s.evalBarEnabled,
            "showPvLines" to s.showPvLines,
            "showEngineLines" to s.showEngineLines,
            "autoAnalyzeCompleted" to s.autoAnalyzeCompleted,
            "engineRestartMode" to s.engineRestartMode.name,
            "reviewAnalysisDepth" to s.reviewAnalysisDepth,
            "showEvalGraph" to s.showEvalGraph,
            "showMoveClassifications" to s.showMoveClassifications,
            "highlightMistakes" to s.highlightMistakes,
            "highlightBlunders" to s.highlightBlunders,
            "highlightBrilliants" to s.highlightBrilliants,
            "showOpeningInfo" to s.showOpeningInfo,
            "showAccuracyScore" to s.showAccuracyScore,
            "reviewAnimationEnabled" to s.reviewAnimationEnabled,
            "coachEnabled" to s.coachEnabled,
            "selectedCoachId" to s.selectedCoachId,
            "puzzleDifficultyOffset" to s.puzzleDifficultyOffset,
            "preferredPuzzleTheme" to s.preferredPuzzleTheme,
            "puzzleSoundEnabled" to s.puzzleSoundEnabled,
            "puzzleHintsEnabled" to s.puzzleHintsEnabled,
            "showSolutionExplanation" to s.showSolutionExplanation,
            "puzzleAutoAdvance" to s.puzzleAutoAdvance,
            "trainingTimerEnabled" to s.trainingTimerEnabled,
            "defaultReflexTier" to s.defaultReflexTier,
            "trainingOrientation" to s.trainingOrientation.name,
            "saveTrainingProgress" to s.saveTrainingProgress,
            "soundSetId" to s.soundSetId,
            "soundVolume" to s.soundVolume.toDouble(),
            "playSounds" to s.playSounds,
            "moveSounds" to s.moveSounds,
            "captureSounds" to s.captureSounds,
            "checkSounds" to s.checkSounds,
            "checkmateSounds" to s.checkmateSounds,
            "gameStartSounds" to s.gameStartSounds,
            "gameEndSounds" to s.gameEndSounds,
            "interfaceSounds" to s.interfaceSounds,
            "notificationSounds" to s.notificationSounds,
            "hapticFeedback" to s.hapticFeedback,
            "hapticIntensity" to s.hapticIntensity,
            "notifyDailyPuzzle" to s.notifyDailyPuzzle,
            "notifyDailyTraining" to s.notifyDailyTraining,
            "notifyDailyStreak" to s.notifyDailyStreak,
            "notifyEvents" to s.notifyEvents,
            "notifyAchievements" to s.notifyAchievements,
            "notifyGameCompletion" to s.notifyGameCompletion,
            "highContrast" to s.highContrast,
            "largeText" to s.largeText,
            "screenReaderHints" to s.screenReaderHints,
            "talkBackSquareLabels" to s.talkBackSquareLabels,
            "colorblindBoard" to s.colorblindBoard,
            "largerBoardCoordinates" to s.largerBoardCoordinates,
            "hapticMoveConfirm" to s.hapticMoveConfirm,
            "appLanguageTag" to s.appLanguageTag,
            "chessNotation" to s.chessNotation.name,
            "coordinateFormat" to s.coordinateFormat.name,
            "numberFormat" to s.numberFormat.name,
            "timeFormat" to s.timeFormat.name,
            "firstDayOfWeek" to s.firstDayOfWeek.name,
            "developerDiagnosticsEnabled" to s.developerDiagnosticsEnabled,
            "debugLoggingEnabled" to s.debugLoggingEnabled,
        )
        return fields.entries.joinToString(prefix = "{\n", postfix = "\n}", separator = ",\n") { (k, v) ->
            val encoded =
                when (v) {
                    is String -> "\"${esc(v)}\""
                    is Boolean, is Int, is Long, is Double -> v.toString()
                    else -> "\"${esc(v.toString())}\""
                }
            "  \"${esc(k)}\": $encoded"
        }
    }

    fun decodeSettings(
        raw: String,
        base: UserSettings = UserSettings(),
        bounds: DeviceEngineBounds = EngineLimits.detect(),
    ): Result<UserSettings> =
        runCatching {
            val map = JsonReader(raw).readValue() as? Map<*, *>
                ?: throw IllegalArgumentException("Expected JSON object.")
            require(map["app"] == "NightfallChessSettings") { "Invalid Nightfall Settings JSON header." }

            fun str(k: String, d: String) = (map[k] as? String) ?: d
            fun bool(k: String, d: Boolean) = (map[k] as? Boolean) ?: d
            fun int(k: String, d: Int) = numInt(map[k], d)
            fun long(k: String, d: Long) = numLong(map[k], d)
            fun dbl(k: String, d: Double) = numDouble(map[k], d)

            val coord = enumByName(str("coordinateStyle", base.coordinateStyle.name), base.coordinateStyle)
            val parsed =
                base.copy(
                    themeMode = enumByName(str("themeMode", base.themeMode.name), base.themeMode),
                    backgroundStyle = enumByName(str("backgroundStyle", base.backgroundStyle.name), base.backgroundStyle),
                    accentColorHex = long("accentColorHex", base.accentColorHex),
                    uiDensity = enumByName(str("uiDensity", base.uiDensity.name), base.uiDensity),
                    fontScaleMultiplier = dbl("fontScaleMultiplier", base.fontScaleMultiplier.toDouble()).toFloat().coerceIn(0.85f, 1.35f),
                    boldText = bool("boldText", base.boldText),
                    showNavLabels = bool("showNavLabels", base.showNavLabels),
                    compactNavigation = bool("compactNavigation", base.compactNavigation),
                    roundedCards = bool("roundedCards", base.roundedCards),
                    hapticUiFeedback = bool("hapticUiFeedback", base.hapticUiFeedback),
                    activeExperiencePreset = str("activeExperiencePreset", base.activeExperiencePreset),
                    boardThemeId = str("boardThemeId", base.boardThemeId),
                    pieceSetId = str("pieceSetId", base.pieceSetId),
                    animePieceThemeId = str("animePieceThemeId", base.animePieceThemeId),
                    customBoardLightHex = long("customBoardLightHex", base.customBoardLightHex),
                    customBoardDarkHex = long("customBoardDarkHex", base.customBoardDarkHex),
                    coordinateStyle = coord,
                    showCoordinates = coord != CoordinateStyle.NONE,
                    highlightLastMove = bool("highlightLastMove", base.highlightLastMove),
                    highlightCheckSquare = bool("highlightCheckSquare", base.highlightCheckSquare),
                    showLegalHints = bool("showLegalHints", base.showLegalHints),
                    showCaptureIndicators = bool("showCaptureIndicators", base.showCaptureIndicators),
                    legalIndicatorStyle = enumByName(str("legalIndicatorStyle", base.legalIndicatorStyle.name), base.legalIndicatorStyle),
                    showEngineArrows = bool("showEngineArrows", base.showEngineArrows),
                    showBoardLabels = bool("showBoardLabels", base.showBoardLabels),
                    boardOrientation = enumByName(str("boardOrientation", base.boardOrientation.name), base.boardOrientation),
                    pieceScale = dbl("pieceScale", base.pieceScale.toDouble()).toFloat().coerceIn(0.72f, 0.98f),
                    animationSpeed = int("animationSpeed", base.animationSpeed).coerceIn(0, 3),
                    reduceMotion = bool("reduceMotion", base.reduceMotion),
                    dragAndDrop = bool("dragAndDrop", base.dragAndDrop),
                    tapToMove = bool("tapToMove", base.tapToMove),
                    moveConfirmation = bool("moveConfirmation", base.moveConfirmation),
                    defaultBotId = str("defaultBotId", base.defaultBotId),
                    defaultTimePresetId = str("defaultTimePresetId", base.defaultTimePresetId),
                    defaultGameMode = enumByName(str("defaultGameMode", base.defaultGameMode.name), base.defaultGameMode),
                    confirmResignation = bool("confirmResignation", base.confirmResignation),
                    confirmDrawOffer = bool("confirmDrawOffer", base.confirmDrawOffer),
                    autoQueen = bool("autoQueen", base.autoQueen),
                    allowCasualTakebacks = bool("allowCasualTakebacks", base.allowCasualTakebacks),
                    enablePremoves = bool("enablePremoves", base.enablePremoves),
                    premoveConfirmation = bool("premoveConfirmation", base.premoveConfirmation),
                    showMoveHistory = bool("showMoveHistory", base.showMoveHistory),
                    showCapturedPieces = bool("showCapturedPieces", base.showCapturedPieces),
                    showMaterialAdvantage = bool("showMaterialAdvantage", base.showMaterialAdvantage),
                    boardEffectsEnabled = bool("boardEffectsEnabled", base.boardEffectsEnabled),
                    victoryAnimation = enumByName(str("victoryAnimation", base.victoryAnimation.name), base.victoryAnimation),
                    autoOpenReview = bool("autoOpenReview", base.autoOpenReview),
                    autoSaveGames = bool("autoSaveGames", base.autoSaveGames),
                    botReactionsEnabled = bool("botReactionsEnabled", base.botReactionsEnabled),
                    botDelayMs = int("botDelayMs", base.botDelayMs).coerceIn(300, 1800),
                    customBaseMinutes = int("customBaseMinutes", base.customBaseMinutes).coerceIn(1, 90),
                    customIncrementSec = int("customIncrementSec", base.customIncrementSec).coerceIn(0, 60),
                    customDelaySec = int("customDelaySec", base.customDelaySec).coerceIn(0, 30),
                    customClockPresetsJson = str("customClockPresetsJson", base.customClockPresetsJson),
                    clockPosition = enumByName(str("clockPosition", base.clockPosition.name), base.clockPosition),
                    clockFontScale = dbl("clockFontScale", base.clockFontScale.toDouble()).toFloat().coerceIn(0.85f, 1.4f),
                    lowTimeWarningEnabled = bool("lowTimeWarningEnabled", base.lowTimeWarningEnabled),
                    lowTimeThresholdSec = int("lowTimeThresholdSec", base.lowTimeThresholdSec).coerceIn(5, 60),
                    clockSoundEnabled = bool("clockSoundEnabled", base.clockSoundEnabled),
                    clockVibrationEnabled = bool("clockVibrationEnabled", base.clockVibrationEnabled),
                    showOpponentClock = bool("showOpponentClock", base.showOpponentClock),
                    showMoveTimes = bool("showMoveTimes", base.showMoveTimes),
                    engineEnabled = bool("engineEnabled", base.engineEnabled),
                    defaultEngineId = str("defaultEngineId", base.defaultEngineId),
                    stockfishDepth = int("stockfishDepth", base.stockfishDepth),
                    multiPvLines = int("multiPvLines", base.multiPvLines),
                    stockfishThreads = int("stockfishThreads", base.stockfishThreads),
                    stockfishHashMb = int("stockfishHashMb", base.stockfishHashMb),
                    stockfishTimeMs = int("stockfishTimeMs", base.stockfishTimeMs),
                    evalBarEnabled = bool("evalBarEnabled", base.evalBarEnabled),
                    showPvLines = bool("showPvLines", base.showPvLines),
                    showEngineLines = bool("showEngineLines", base.showEngineLines),
                    autoAnalyzeCompleted = bool("autoAnalyzeCompleted", base.autoAnalyzeCompleted),
                    engineRestartMode = enumByName(str("engineRestartMode", base.engineRestartMode.name), base.engineRestartMode),
                    reviewAnalysisDepth = int("reviewAnalysisDepth", base.reviewAnalysisDepth),
                    showEvalGraph = bool("showEvalGraph", base.showEvalGraph),
                    showMoveClassifications = bool("showMoveClassifications", base.showMoveClassifications),
                    highlightMistakes = bool("highlightMistakes", base.highlightMistakes),
                    highlightBlunders = bool("highlightBlunders", base.highlightBlunders),
                    highlightBrilliants = bool("highlightBrilliants", base.highlightBrilliants),
                    showOpeningInfo = bool("showOpeningInfo", base.showOpeningInfo),
                    showAccuracyScore = bool("showAccuracyScore", base.showAccuracyScore),
                    reviewAnimationEnabled = bool("reviewAnimationEnabled", base.reviewAnimationEnabled),
                    coachEnabled = bool("coachEnabled", base.coachEnabled),
                    selectedCoachId = str("selectedCoachId", base.selectedCoachId),
                    puzzleDifficultyOffset = int("puzzleDifficultyOffset", base.puzzleDifficultyOffset).coerceIn(-250, 250),
                    preferredPuzzleTheme = str("preferredPuzzleTheme", base.preferredPuzzleTheme),
                    puzzleSoundEnabled = bool("puzzleSoundEnabled", base.puzzleSoundEnabled),
                    puzzleHintsEnabled = bool("puzzleHintsEnabled", base.puzzleHintsEnabled),
                    showSolutionExplanation = bool("showSolutionExplanation", base.showSolutionExplanation),
                    puzzleAutoAdvance = bool("puzzleAutoAdvance", base.puzzleAutoAdvance),
                    trainingTimerEnabled = bool("trainingTimerEnabled", base.trainingTimerEnabled),
                    defaultReflexTier = str("defaultReflexTier", base.defaultReflexTier),
                    trainingOrientation = enumByName(str("trainingOrientation", base.trainingOrientation.name), base.trainingOrientation),
                    saveTrainingProgress = bool("saveTrainingProgress", base.saveTrainingProgress),
                    soundSetId = str("soundSetId", base.soundSetId),
                    soundVolume = dbl("soundVolume", base.soundVolume.toDouble()).toFloat().coerceIn(0f, 1f),
                    playSounds = bool("playSounds", base.playSounds),
                    moveSounds = bool("moveSounds", base.moveSounds),
                    captureSounds = bool("captureSounds", base.captureSounds),
                    checkSounds = bool("checkSounds", base.checkSounds),
                    checkmateSounds = bool("checkmateSounds", base.checkmateSounds),
                    gameStartSounds = bool("gameStartSounds", base.gameStartSounds),
                    gameEndSounds = bool("gameEndSounds", base.gameEndSounds),
                    interfaceSounds = bool("interfaceSounds", base.interfaceSounds),
                    notificationSounds = bool("notificationSounds", base.notificationSounds),
                    hapticFeedback = bool("hapticFeedback", base.hapticFeedback),
                    hapticIntensity = int("hapticIntensity", base.hapticIntensity).coerceIn(1, 3),
                    notifyDailyPuzzle = bool("notifyDailyPuzzle", base.notifyDailyPuzzle),
                    notifyDailyTraining = bool("notifyDailyTraining", base.notifyDailyTraining),
                    notifyDailyStreak = bool("notifyDailyStreak", base.notifyDailyStreak),
                    notifyEvents = bool("notifyEvents", base.notifyEvents),
                    notifyAchievements = bool("notifyAchievements", base.notifyAchievements),
                    notifyGameCompletion = bool("notifyGameCompletion", base.notifyGameCompletion),
                    highContrast = bool("highContrast", base.highContrast),
                    largeText = bool("largeText", base.largeText),
                    screenReaderHints = bool("screenReaderHints", base.screenReaderHints),
                    talkBackSquareLabels = bool("talkBackSquareLabels", base.talkBackSquareLabels),
                    colorblindBoard = bool("colorblindBoard", base.colorblindBoard),
                    largerBoardCoordinates = bool("largerBoardCoordinates", base.largerBoardCoordinates),
                    hapticMoveConfirm = bool("hapticMoveConfirm", base.hapticMoveConfirm),
                    appLanguageTag = "en-US",
                    chessNotation = enumByName(str("chessNotation", base.chessNotation.name), base.chessNotation),
                    coordinateFormat = enumByName(str("coordinateFormat", base.coordinateFormat.name), base.coordinateFormat),
                    numberFormat = enumByName(str("numberFormat", base.numberFormat.name), base.numberFormat),
                    timeFormat = enumByName(str("timeFormat", base.timeFormat.name), base.timeFormat),
                    firstDayOfWeek = enumByName(str("firstDayOfWeek", base.firstDayOfWeek.name), base.firstDayOfWeek),
                    developerDiagnosticsEnabled = bool("developerDiagnosticsEnabled", base.developerDiagnosticsEnabled),
                    debugLoggingEnabled = bool("debugLoggingEnabled", base.debugLoggingEnabled),
                )
            EngineLimits.clamp(parsed, bounds)
        }

    private fun esc(s: String): String =
        buildString(s.length) {
            for (ch in s) {
                when (ch) {
                    '\\' -> append("\\\\")
                    '"' -> append("\\\"")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    else -> append(ch)
                }
            }
        }

    private fun numInt(v: Any?, d: Int): Int = (v as? Number)?.toInt() ?: d
    private fun numLong(v: Any?, d: Long): Long = (v as? Number)?.toLong() ?: d
    private fun numDouble(v: Any?, d: Double): Double = (v as? Number)?.toDouble() ?: d

    private inline fun <reified T : Enum<T>> enumByName(raw: String?, fallback: T): T =
        enumValues<T>().firstOrNull { it.name == raw } ?: fallback

    private class JsonReader(private val s: String) {
        private var pos = 0

        fun readValue(): Any? {
            skipWs()
            if (pos >= s.length) throw IllegalArgumentException("Unexpected end of JSON")
            return when (s[pos]) {
                '{' -> readObject()
                '[' -> readArray()
                '"' -> readString()
                't', 'f' -> readBool()
                'n' -> readNull()
                else -> readNumber()
            }
        }

        private fun readObject(): Map<String, Any?> {
            pos++ // '{'
            val map = linkedMapOf<String, Any?>()
            skipWs()
            if (pos < s.length && s[pos] == '}') {
                pos++
                return map
            }
            while (true) {
                skipWs()
                val k = readString()
                skipWs()
                require(pos < s.length && s[pos] == ':') { "Expected ':'" }
                pos++
                map[k] = readValue()
                skipWs()
                require(pos < s.length) { "Unterminated object" }
                when (s[pos++]) {
                    ',' -> continue
                    '}' -> return map
                    else -> throw IllegalArgumentException("Expected ',' or '}'")
                }
            }
        }

        private fun readArray(): List<Any?> {
            pos++ // '['
            val list = arrayListOf<Any?>()
            skipWs()
            if (pos < s.length && s[pos] == ']') {
                pos++
                return list
            }
            while (true) {
                list.add(readValue())
                skipWs()
                require(pos < s.length) { "Unterminated array" }
                when (s[pos++]) {
                    ',' -> continue
                    ']' -> return list
                    else -> throw IllegalArgumentException("Expected ',' or ']'")
                }
            }
        }

        private fun readString(): String {
            require(s[pos] == '"') { "Expected '\"'" }
            pos++
            val sb = StringBuilder()
            while (pos < s.length) {
                val c = s[pos++]
                if (c == '"') return sb.toString()
                if (c == '\\') {
                    val esc = s[pos++]
                    sb.append(
                        when (esc) {
                            '"' -> '"'
                            '\\' -> '\\'
                            '/' -> '/'
                            'n' -> '\n'
                            'r' -> '\r'
                            't' -> '\t'
                            'u' -> {
                                val code = s.substring(pos, pos + 4).toInt(16)
                                pos += 4
                                code.toChar()
                            }
                            else -> esc
                        },
                    )
                } else {
                    sb.append(c)
                }
            }
            throw IllegalArgumentException("Unterminated string")
        }

        private fun readBool(): Boolean =
            if (s.startsWith("true", pos)) {
                pos += 4
                true
            } else if (s.startsWith("false", pos)) {
                pos += 5
                false
            } else {
                throw IllegalArgumentException("Invalid boolean")
            }

        private fun readNull(): Any? {
            require(s.startsWith("null", pos)) { "Invalid null" }
            pos += 4
            return null
        }

        private fun readNumber(): Number {
            val start = pos
            while (pos < s.length && (s[pos].isDigit() || s[pos] in "-+.eE")) pos++
            val raw = s.substring(start, pos)
            return if ('.' in raw || 'e' in raw || 'E' in raw) raw.toDouble() else raw.toLong()
        }

        private fun skipWs() {
            while (pos < s.length && s[pos].isWhitespace()) pos++
        }
    }
}
