# NIGHTFALL CHESS 4.0.0 — Complete Project Audit (Phase 1)

**Audited Repository**: `/home/nightfall/Documents/SonderChess/nightfall-chess` (`com.nightfall.chess`)  
**SDK & Stack**: Kotlin + Jetpack Compose + Material 3 + Room v6 + DataStore + Coroutines + Stockfish 17.1 (`arm64-v8a`), `minSdk 26`, `targetSdk 35`, `compileSdk 35`.  
**Versioning Inspection**: Connected test device (`JZMFHYPJNBBUEUGQ`) runs `versionCode = 5` (`4.1.0` from the Settings Center upgrade). Updated target build configuration to `versionCode = 6` with `versionName = "4.0.0"` so in-place upgrades (`adb install -r`) preserve existing Room data and DataStore preferences cleanly.

---

## 1. Existing Component Inventory & Findings

| Area | Current State Observed in Source | Gap vs NIGHTFALL 4.0.0 Overhaul |
|---|---|---|
| **Live Gameplay Screen (`LiveGameScreen.kt`)** | TopBar + scrolling SAN LazyRow + basic `PlayerClockRow` + `InteractiveBoard` + horizontal `GameActionPill` text row + expandable card on completion | Lacks dedicated `PlayerInfoCard` & isolated `ChessClockCard`, lacks match header badges/options menu, move navigation bar inside a collapsible `MoveHistoryPanel`, icon-based toolbar with accessibility descriptions, optional live `EvaluationBar`, Draw confirmation dialog wiring, and rich animated completion summary |
| **ChessBoard (`ChessBoard.kt`)** | Supports 26 boards, 7 piece sets, pre-moves, drag/tap, promotion dialog, `annotationArrows` | `BoardTheme` lacks per-theme coordinate, last-move, selected-square, legal-hint, and check highlight colors; lacks custom annotation circles (`annotationCircles`) and `ChessBoardContainer` responsive frame |
| **Board Themes (`BoardThemes.kt`)** | `26` boards (`light`, `dark` only) | Needs explicit 7-color semantic tokens per theme, full 20+ requested named collection (Oak, Galaxy, Carbon, Minimal Gray, Nightfall Signature, etc.), and a `BoardThemeCard` gallery preview |
| **Piece Sets (`res/drawable*`)** | `7` sets (`neo` XML + `classic`, `warm`, `chessnut`, `merida`, `mono`, `spatial` PNGs) | Short of `12` sets: missing `Staunton`, `Minimal`, `Modern/Sculpted`, `Glass`, `Obsidian`, `Royal`, `Pixel`, `Nightfall Signature` vector piece sets |
| **Icon Ecosystem** | Ad-hoc `Icons.Rounded.*` inline per screen (`PlayCircle`, `Bolt`, `Extension`, etc.) + raw ASCII `←`, `▶`, `★` | Needs unified `NightfallIcons` vector ecosystem across Gameplay, Analysis, Training, Player, and App categories with `ASSET_SOURCE_CATALOG.md` |
| **Move Classification Visuals (`Review.kt`, `AnalysisScreens.kt`)** | Text symbol glyphs (`!!`, `!`, `★`, `✓✓`, `?!`, `?`, `✕`, `??`) on colored squares | Needs crisp bespoke `MoveClassificationBadge` Canvas/Vector icons, colors, accessible descriptions, and explanation hooks synced to `BrilliantEvaluator` & `Explain.kt` |
| **Settings & Persistence** | 15-category Settings Center (`SettingsDataStore.kt`, `SettingsScreens.kt`, `SettingsCategoryScreens.kt`) + `NightfallDatabase` v6 | Preserve all existing Room v6 tables & DataStore keys; add sound mute & new board/piece/gameplay integrations smoothly |

---

## 2. Preserved Prior Audits & Baseline Documents
- Reviewed cleanly prior to editing: [`APK_FEATURE_AUDIT.md`](APK_FEATURE_AUDIT.md), [`APK_BEHAVIOR_NOTES.md`](APK_BEHAVIOR_NOTES.md), [`NIGHTFALL_FEATURE_GAP_ANALYSIS.md`](NIGHTFALL_FEATURE_GAP_ANALYSIS.md), [`NIGHTFALL_IMPLEMENTATION_PLAN.md`](NIGHTFALL_IMPLEMENTATION_PLAN.md), [`IMPLEMENTATION_CHANGELOG.md`](IMPLEMENTATION_CHANGELOG.md), and [`SETTINGS_REDESIGN_REPORT.md`](SETTINGS_REDESIGN_REPORT.md).
- Zero network permissions (`INTERNET` absent) and full offline Stockfish 17.1 operation remain mandatory invariants.
