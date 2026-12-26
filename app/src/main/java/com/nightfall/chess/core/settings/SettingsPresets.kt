package com.nightfall.chess.core.settings

import com.nightfall.chess.data.local.prefs.BackgroundStyle
import com.nightfall.chess.data.local.prefs.DefaultGameModePref
import com.nightfall.chess.data.local.prefs.ThemeMode
import com.nightfall.chess.data.local.prefs.UiDensity
import com.nightfall.chess.data.local.prefs.UserSettings

data class ExperienceConfigPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val highlights: List<String>,
    val apply: (UserSettings) -> UserSettings,
)

data class SettingDiffEntry(
    val label: String,
    val currentValue: String,
    val nextValue: String,
)

object SettingsPresets {
    val all: List<ExperienceConfigPreset> =
        listOf(
            ExperienceConfigPreset(
                id = "competitive",
                title = "Competitive Preset",
                subtitle = "Optimized for rated-style offline play & speed",
                description = "Fast piece motion, pre-moves enabled, clean high-legibility dark styling, and crisp low-time warnings.",
                highlights = listOf(
                    "AMOLED Black theme + Solid background",
                    "Fast animation (speed 3) with Premoves active",
                    "Tournament Green board + Neo pieces",
                    "Engine depth 15, Multi-PV 2, Low-time warning 20s",
                ),
                apply = { cur ->
                    EngineLimits.clamp(
                        cur.copy(
                            activeExperiencePreset = "competitive",
                            themeMode = ThemeMode.AMOLED,
                            backgroundStyle = BackgroundStyle.SOLID,
                            uiDensity = UiDensity.COMPACT,
                            boardThemeId = "tournament",
                            pieceSetId = "neo",
                            animationSpeed = 3,
                            enablePremoves = true,
                            premoveConfirmation = false,
                            moveConfirmation = false,
                            coachEnabled = false,
                            defaultGameMode = DefaultGameModePref.RANKED,
                            lowTimeWarningEnabled = true,
                            lowTimeThresholdSec = 20,
                            stockfishDepth = 15,
                            multiPvLines = 2,
                        ),
                    )
                },
            ),
            ExperienceConfigPreset(
                id = "tactical",
                title = "Tactical Preset",
                subtitle = "Optimized for deep analysis & sharp calculation",
                description = "Higher Stockfish depth, 3 engine variations, evaluation bar, best-move arrows, and harder puzzle selection.",
                highlights = listOf(
                    "Obsidian Dark theme + Nightfall Gradient",
                    "Obsidian Violet board + Chessnut pieces",
                    "Stockfish depth 18, Multi-PV 3, Review depth 16",
                    "Eval Bar, Engine Lines & Brilliants highlighted",
                ),
                apply = { cur ->
                    EngineLimits.clamp(
                        cur.copy(
                            activeExperiencePreset = "tactical",
                            themeMode = ThemeMode.DARK,
                            backgroundStyle = BackgroundStyle.GRADIENT,
                            uiDensity = UiDensity.STANDARD,
                            boardThemeId = "obsidian_violet",
                            pieceSetId = "chessnut",
                            showEngineArrows = true,
                            evalBarEnabled = true,
                            showPvLines = true,
                            showEngineLines = true,
                            stockfishDepth = 18,
                            reviewAnalysisDepth = 16,
                            multiPvLines = 3,
                            highlightBrilliants = true,
                            highlightBlunders = true,
                            puzzleDifficultyOffset = 100,
                        ),
                    )
                },
            ),
            ExperienceConfigPreset(
                id = "learning",
                title = "Learning Preset",
                subtitle = "Optimized for guided coaching, lessons & puzzles",
                description = "Clear move hints, capture rings, Calm Mentor explanations, casual takebacks, and full puzzle solution notes.",
                highlights = listOf(
                    "Follow System theme + Comfortable density",
                    "Coach Explanations ON (Calm Mentor) + Auto-Open Review",
                    "Move hints, Legal Dots & Capture Indicators ON",
                    "Puzzle hints & solution explanations enabled",
                ),
                apply = { cur ->
                    EngineLimits.clamp(
                        cur.copy(
                            activeExperiencePreset = "learning",
                            themeMode = ThemeMode.SYSTEM,
                            backgroundStyle = BackgroundStyle.GRADIENT,
                            uiDensity = UiDensity.COMFORTABLE,
                            boardThemeId = "walnut",
                            pieceSetId = "classic",
                            showLegalHints = true,
                            showCaptureIndicators = true,
                            allowCasualTakebacks = true,
                            coachEnabled = true,
                            selectedCoachId = "calm_mentor",
                            autoOpenReview = true,
                            puzzleHintsEnabled = true,
                            showSolutionExplanation = true,
                            puzzleDifficultyOffset = -50,
                        ),
                    )
                },
            ),
        )

    fun computeDiff(current: UserSettings, preset: ExperienceConfigPreset): List<SettingDiffEntry> {
        val next = preset.apply(current)
        val diffs = ArrayList<SettingDiffEntry>()
        fun <T> check(label: String, oldVal: T, newVal: T, format: (T) -> String = { it.toString() }) {
            if (oldVal != newVal) diffs.add(SettingDiffEntry(label, format(oldVal), format(newVal)))
        }
        check("Theme Mode", current.themeMode, next.themeMode) { it.label }
        check("Background Style", current.backgroundStyle, next.backgroundStyle) { it.label }
        check("Layout Density", current.uiDensity, next.uiDensity) { it.label }
        check("Board Theme", current.boardThemeId, next.boardThemeId)
        check("Piece Set", current.pieceSetId, next.pieceSetId)
        check("Animation Speed", current.animationSpeed, next.animationSpeed)
        check("Enable Premoves", current.enablePremoves, next.enablePremoves) { if (it) "On" else "Off" }
        check("Move Confirmation", current.moveConfirmation, next.moveConfirmation) { if (it) "On" else "Off" }
        check("Default Game Mode", current.defaultGameMode, next.defaultGameMode) { it.label }
        check("Casual Takebacks", current.allowCasualTakebacks, next.allowCasualTakebacks) { if (it) "On" else "Off" }
        check("Coach Explanations", current.coachEnabled, next.coachEnabled) { if (it) "On" else "Off" }
        check("Coach Persona", current.selectedCoachId, next.selectedCoachId)
        check("Auto-Open Review", current.autoOpenReview, next.autoOpenReview) { if (it) "On" else "Off" }
        check("Stockfish Depth", current.stockfishDepth, next.stockfishDepth) { "Depth $it" }
        check("Review Depth", current.reviewAnalysisDepth, next.reviewAnalysisDepth) { "Depth $it" }
        check("Multi-PV Lines", current.multiPvLines, next.multiPvLines) { "$it lines" }
        check("Evaluation Bar", current.evalBarEnabled, next.evalBarEnabled) { if (it) "Shown" else "Hidden" }
        check("Engine Arrows", current.showEngineArrows, next.showEngineArrows) { if (it) "Shown" else "Hidden" }
        check("Puzzle Difficulty", current.puzzleDifficultyOffset, next.puzzleDifficultyOffset) { if (it >= 0) "+$it" else "$it" }
        check("Puzzle Hints", current.puzzleHintsEnabled, next.puzzleHintsEnabled) { if (it) "On" else "Off" }
        return diffs
    }
}
