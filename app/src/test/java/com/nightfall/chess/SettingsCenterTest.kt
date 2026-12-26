package com.nightfall.chess

import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.sqParse
import com.nightfall.chess.core.customization.CoordinateStyle
import com.nightfall.chess.core.customization.LegalIndicatorStyle
import com.nightfall.chess.core.settings.CustomClockPreset
import com.nightfall.chess.core.settings.DeviceEngineBounds
import com.nightfall.chess.core.settings.EngineLimits
import com.nightfall.chess.core.settings.NotationFormatter
import com.nightfall.chess.core.settings.SettingsCategoryId
import com.nightfall.chess.core.settings.SettingsCodec
import com.nightfall.chess.core.settings.SettingsPresets
import com.nightfall.chess.core.settings.SettingsSearchCatalog
import com.nightfall.chess.data.local.prefs.BackgroundStyle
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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsCenterTest {
    @Test
    fun settingsCodecRoundTripsAllPreferencesAndClampsEngineBounds() {
        val presets = listOf(CustomClockPreset("cp_1", "Armageddon", 5, 0, 2))
        val original =
            UserSettings(
                themeMode = ThemeMode.AMOLED,
                backgroundStyle = BackgroundStyle.ACCENT_WASH,
                accentColorHex = 0xFF10B981,
                uiDensity = UiDensity.COMPACT,
                fontScaleMultiplier = 1.25f,
                boldText = true,
                showNavLabels = false,
                compactNavigation = true,
                roundedCards = false,
                hapticUiFeedback = false,
                boardThemeId = "marble",
                pieceSetId = "chessnut",
                coordinateStyle = CoordinateStyle.OUTSIDE,
                highlightCheckSquare = false,
                showCaptureIndicators = false,
                legalIndicatorStyle = LegalIndicatorStyle.RINGS,
                pieceScale = 0.92f,
                defaultGameMode = DefaultGameModePref.RANKED,
                confirmResignation = false,
                confirmDrawOffer = false,
                allowCasualTakebacks = false,
                enablePremoves = true,
                premoveConfirmation = true,
                autoOpenReview = true,
                customBaseMinutes = 15,
                customIncrementSec = 10,
                customDelaySec = 3,
                customClockPresetsJson = SettingsCodec.encodeClockPresets(presets),
                clockPosition = ClockPosition.LARGE_PROMINENT,
                clockFontScale = 1.2f,
                lowTimeThresholdSec = 30,
                engineEnabled = true,
                stockfishDepth = 18,
                multiPvLines = 4,
                stockfishThreads = 2,
                stockfishHashMb = 128,
                engineRestartMode = EngineRestartMode.CONSERVATIVE,
                reviewAnalysisDepth = 16,
                puzzleDifficultyOffset = 150,
                puzzleAutoAdvance = true,
                soundVolume = 0.65f,
                hapticIntensity = 3,
                notifyDailyPuzzle = true,
                notifyAchievements = false,
                chessNotation = ChessNotationFormat.FIGURINE,
                coordinateFormat = CoordinateFormat.UPPERCASE,
                numberFormat = NumberFormatStyle.SPACE_GROUPED,
                timeFormat = TimeFormatStyle.HOUR_12,
                firstDayOfWeek = FirstDayOfWeekPref.SUNDAY,
                developerDiagnosticsEnabled = true,
            )

        val encoded = SettingsCodec.encodeSettings(original)
        val decoded =
            SettingsCodec.decodeSettings(
                raw = encoded,
                bounds = DeviceEngineBounds(cpuCores = 4, maxSafeThreads = 4, maxSafeHashMb = 256, totalRamMb = 512),
            ).getOrThrow()

        assertEquals(ThemeMode.AMOLED, decoded.themeMode)
        assertEquals(BackgroundStyle.ACCENT_WASH, decoded.backgroundStyle)
        assertEquals(0xFF10B981L, decoded.accentColorHex)
        assertEquals(UiDensity.COMPACT, decoded.uiDensity)
        assertEquals(1.25f, decoded.fontScaleMultiplier, 0.01f)
        assertTrue(decoded.boldText)
        assertFalse(decoded.showNavLabels)
        assertTrue(decoded.compactNavigation)
        assertFalse(decoded.roundedCards)
        assertEquals("marble", decoded.boardThemeId)
        assertEquals(CoordinateStyle.OUTSIDE, decoded.coordinateStyle)
        assertFalse(decoded.highlightCheckSquare)
        assertTrue(decoded.premoveConfirmation)
        assertTrue(decoded.autoOpenReview)
        assertEquals(ClockPosition.LARGE_PROMINENT, decoded.clockPosition)
        assertEquals(EngineRestartMode.CONSERVATIVE, decoded.engineRestartMode)
        assertEquals(16, decoded.reviewAnalysisDepth)
        assertEquals(150, decoded.puzzleDifficultyOffset)
        assertTrue(decoded.puzzleAutoAdvance)
        assertTrue(decoded.notifyDailyPuzzle)
        assertFalse(decoded.notifyAchievements)
        assertEquals(ChessNotationFormat.FIGURINE, decoded.chessNotation)
        assertEquals(CoordinateFormat.UPPERCASE, decoded.coordinateFormat)
        assertEquals(NumberFormatStyle.SPACE_GROUPED, decoded.numberFormat)
        assertEquals(TimeFormatStyle.HOUR_12, decoded.timeFormat)
        assertEquals(FirstDayOfWeekPref.SUNDAY, decoded.firstDayOfWeek)
        assertEquals(1, SettingsCodec.decodeClockPresets(decoded.customClockPresetsJson).size)

        // Reject malformed JSON safely
        assertTrue(SettingsCodec.decodeSettings("{}").isFailure)
    }

    @Test
    fun engineLimitsEnforceHardwareCapsEvenOnLowMemoryDualCoreDevices() {
        val lowDevice = DeviceEngineBounds(cpuCores = 2, maxSafeThreads = 2, maxSafeHashMb = 64, totalRamMb = 128)
        val excessive = UserSettings(stockfishThreads = 8, stockfishHashMb = 512, stockfishDepth = 30, multiPvLines = 9, stockfishTimeMs = 15000)
        val clamped = EngineLimits.clamp(excessive, lowDevice)

        assertEquals(2, clamped.stockfishThreads)
        assertEquals(64, clamped.stockfishHashMb)
        assertEquals(22, clamped.stockfishDepth)
        assertEquals(5, clamped.multiPvLines)
        assertEquals(5000, clamped.stockfishTimeMs)
    }

    @Test
    fun searchCatalogCoversAll15CategoriesAndFindsRealSettings() {
        assertEquals(15, SettingsCategoryId.entries.size)
        val covered = SettingsSearchCatalog.entries.map { it.category }.toSet()
        assertEquals(SettingsCategoryId.entries.toSet(), covered)

        val amoledHits = SettingsSearchCatalog.search("amoled")
        assertTrue(amoledHits.any { it.category == SettingsCategoryId.APPEARANCE })

        val sfHits = SettingsSearchCatalog.search("stockfish threads")
        assertTrue(sfHits.any { it.category == SettingsCategoryId.ENGINE })

        val pgnHits = SettingsSearchCatalog.search("pgn backup")
        assertTrue(pgnHits.any { it.category == SettingsCategoryId.PRIVACY_DATA })

        assertTrue(SettingsSearchCatalog.search("   ").isEmpty())
    }

    @Test
    fun experiencePresetsApplyRealPreferencesAndComputeAccurateDiffs() {
        val base = UserSettings()
        assertEquals(3, SettingsPresets.all.size)

        val tactical = SettingsPresets.all.first { it.id == "tactical" }
        val diffs = SettingsPresets.computeDiff(base, tactical)
        assertTrue(diffs.isNotEmpty())

        val applied = tactical.apply(base)
        assertEquals("tactical", applied.activeExperiencePreset)
        assertEquals(18, applied.stockfishDepth)
        assertEquals(3, applied.multiPvLines)
        assertTrue(applied.highlightBrilliants)

        // Applying again computes zero pending changes
        assertTrue(SettingsPresets.computeDiff(applied, tactical).isEmpty())
    }

    @Test
    fun notationAndRegionalFormatterMatchesSettings() {
        val knightMove = Move(sqParse("g1"), sqParse("f3"))
        assertEquals("Nf3", NotationFormatter.formatMove("Nf3", knightMove, UserSettings(chessNotation = ChessNotationFormat.SAN_LETTER)))
        assertEquals("♘f3", NotationFormatter.formatMove("Nf3", knightMove, UserSettings(chessNotation = ChessNotationFormat.FIGURINE)))
        assertEquals("g1f3", NotationFormatter.formatMove("Nf3", knightMove, UserSettings(chessNotation = ChessNotationFormat.UCI)))
        assertEquals("E4", NotationFormatter.formatSquare("e4", CoordinateFormat.UPPERCASE))
        assertEquals("1 250", NotationFormatter.formatNumber(1250, NumberFormatStyle.SPACE_GROUPED))
        assertEquals("1250", NotationFormatter.formatNumber(1250, NumberFormatStyle.PLAIN))
    }
}
