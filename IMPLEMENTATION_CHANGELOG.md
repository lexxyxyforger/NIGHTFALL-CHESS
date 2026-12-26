# NIGHTFALL CHESS 4.0.0 — APK Reverse Engineering & Feature Expansion Changelog

**Target Application**: `com.nightfall.chess` (`versionName 4.0.0`, `versionCode 4`, `minSdk 26`, `targetSdk 35`)  
**Workspace Root**: `/home/nightfall/Documents/SonderChess/nightfall-chess`  
**Reference Audited**: `Chess v4.10.20-googleplay - Premium.apk` (`com.chess`, `versionCode 280085`, `230,108,232` B, static read-only forensic inspection — zero source/asset/branding copied).

---

## 1. Phase 1–3 Deliverables Completed

- [`APK_FEATURE_AUDIT.md`](APK_FEATURE_AUDIT.md): Side-by-side feature matrix comparing `com.chess 4.10.20` (observed via `aapt2`, manifest, layout XML names, and APK structure) vs `com.nightfall.chess 4.0.0`, covering offline feasibility and priority tiers.
- [`APK_BEHAVIOR_NOTES.md`](APK_BEHAVIOR_NOTES.md): Behavioral notes on static capabilities, launcher/widget declarations, native libraries, offline asset packs, and online-only exclusions.
- [`NIGHTFALL_FEATURE_GAP_ANALYSIS.md`](NIGHTFALL_FEATURE_GAP_ANALYSIS.md): Deep technical gap breakdown across gameplay, training, analysis, coaching, stats, and database schema.
- [`NIGHTFALL_IMPLEMENTATION_PLAN.md`](NIGHTFALL_IMPLEMENTATION_PLAN.md): Phased offline-first implementation blueprint covering Batches 1–4 plus `MIGRATION_5_6`.

---

## 2. Code & Architecture Changes (Batches 1–4)

### Batch 1 — Live Pre-Moves, Stockfish Auto-Recovery & Coordinate Reflex Trainer
- **Offline Pre-Move Queuing**:
  - Added [`PreMove.kt`](app/src/main/java/com/nightfall/chess/core/chess/PreMove.kt) (`PreMoveSpec`, `PreMoveResolver.resolve`) validating queued player intents against `VariantRules.legalMovesWithDrops` once an opponent/bot reply lands (including Crazyhouse drops and promotions).
  - Updated [`ChessBoard.kt`](app/src/main/java/com/nightfall/chess/ui/board/ChessBoard.kt) with `allowPreMove`, `preMove`, `onSetPreMove`, and distinct square highlighting plus `annotationArrows: List<Pair<Move, Color>>` rendering.
  - Updated [`LiveGameScreen.kt`](app/src/main/java/com/nightfall/chess/ui/screens/play/LiveGameScreen.kt) so tapping/moving during `botThinking` queues `queuedPreMove`, executes it if legal immediately after the bot replies, and cancels cleanly if the position makes it illegal or the game ends/resets.
- **Stockfish Subprocess Recovery**:
  - Updated [`StockfishEngine.kt`](app/src/main/java/com/nightfall/chess/engine/StockfishEngine.kt) with `withRecoveredEngine` auto-restarting dead native Stockfish processes on exception instead of failing subsequent analysis or bot turns.
- **Coordinate Reflex Trainer**:
  - Added [`CoordinateReflexEngine.kt`](app/src/main/java/com/nightfall/chess/core/training/CoordinateReflexEngine.kt) defining 4 tiers (`CoordinateReflexTier`: `FOUNDATION`, `STANDARD`, `FLIP_MASTERY`, `BLITZ_BLIND`) plus deterministic square generation (`nextSquare`), accuracy (`accuracyPercent`), and average reaction ms (`avgReactionMs`).
  - Added [`CoordinateReflexScreen.kt`](app/src/main/java/com/nightfall/chess/ui/screens/train/CoordinateReflexScreen.kt) featuring untimed practice mode, large-text / high-contrast accessibility toggles, live timer, and persistent `bestReflexScore` in [`SettingsDataStore.kt`](app/src/main/java/com/nightfall/chess/data/local/prefs/SettingsDataStore.kt).
  - Added route [`Routes.COORDINATE_REFLEX`](app/src/main/java/com/nightfall/chess/ui/navigation/NightfallNav.kt) wired from [`TrainHubScreen.kt`](app/src/main/java/com/nightfall/chess/ui/screens/train/TrainHubScreen.kt).

### Batch 2 — Verified Solo Chess (Capture-Only Elimination)
- **Solver & Deterministic Puzzle Generator**:
  - Added [`SoloChessEngine.kt`](app/src/main/java/com/nightfall/chess/core/training/SoloChessEngine.kt) (`SoloChessBoard`, `SoloMove`, `SoloPuzzle`) with memoized backtracking DFS `solve()`, deterministic `generateBatch()` with signature deduplication, king-capture prohibition, and 2-move-per-piece credit enforcement.
- **Interactive UI & Navigation**:
  - Added [`SoloChessScreen.kt`](app/src/main/java/com/nightfall/chess/ui/screens/puzzles/SoloChessScreen.kt) with difficulty switching, remaining capture-credit pills, undo/reset, verified-solution step hint, and persistent `bestSoloChessStreak` in [`SettingsDataStore.kt`](app/src/main/java/com/nightfall/chess/data/local/prefs/SettingsDataStore.kt).
  - Wired [`Routes.SOLO_CHESS`](app/src/main/java/com/nightfall/chess/ui/navigation/NightfallNav.kt) in `NightfallNav.kt` and [`TrainHubScreen.kt`](app/src/main/java/com/nightfall/chess/ui/screens/train/TrainHubScreen.kt).

### Batch 3 — Multi-Factor Brilliant Detection, Interactive PV Stepper & User Board Arrows
- **Multi-Factor Brilliant Evaluator (`!!`)**:
  - Added `BrilliantEvaluator` and `MoveReview.bestPv` in [`Review.kt`](app/src/main/java/com/nightfall/chess/core/review/Review.kt), gating `Label.Brilliant` on sacrifice verification (`hangAfter` / net sacrifice), minimum Stockfish depth, uniqueness/margin against second-best alternatives, non-book check, and non-trivial `winBefore` bounds.
- **Analysis & Review UX**:
  - Updated [`AnalysisScreens.kt`](app/src/main/java/com/nightfall/chess/ui/screens/analysis/AnalysisScreens.kt) with an interactive **"Show Follow-up"** PV stepper (step forward/back through `bestPv` on the review board) and a **"Draw Arrows"** annotation mode with multi-color user arrows rendered via `ChessBoard.annotationArrows`.

### Batch 4 — Selectable Coach Personas, Room `v6` Opening Repertoire, Daily Calendar Archive & Competitor Compare
- **Coach Personas (`selectedCoachId`)**:
  - Added [`CoachPersonaCatalog.kt`](app/src/main/java/com/nightfall/chess/core/review/CoachPersonaCatalog.kt) with 5 distinct personas (`phantom_default`, `tactician_nyx`, `endgame_sage`, `gambit_spark`, `calm_mentor`).
  - Added `Explain.coachAdviceForPersona()` in [`Explain.kt`](app/src/main/java/com/nightfall/chess/core/review/Explain.kt) and persona selector UI in [`AnalysisScreens.kt`](app/src/main/java/com/nightfall/chess/ui/screens/analysis/AnalysisScreens.kt), persisted in [`SettingsDataStore.kt`](app/src/main/java/com/nightfall/chess/data/local/prefs/SettingsDataStore.kt).
- **Room Database Upgrade (`v5 -> v6`) & Opening Repertoire**:
  - Added `RepertoireLineEntity` in [`NightfallEntities.kt`](app/src/main/java/com/nightfall/chess/data/local/db/NightfallEntities.kt), `RepertoireDao` in [`NightfallDao.kt`](app/src/main/java/com/nightfall/chess/data/local/db/NightfallDao.kt), and `MIGRATION_5_6` (`CREATE TABLE IF NOT EXISTS repertoire_lines ...` + indexes) in [`NightfallDatabase.kt`](app/src/main/java/com/nightfall/chess/data/local/db/NightfallDatabase.kt), exporting Room schema [`6.json`](app/schemas/com.nightfall.chess.data.local.db.NightfallDatabase/6.json) (`49,261` bytes).
  - Exposed `observeRepertoire()`, `saveRepertoireLine()`, and `deleteRepertoireLine()` in [`NightfallRepository.kt`](app/src/main/java/com/nightfall/chess/data/repository/NightfallRepository.kt) and wired the **Repertoire** tab into `OpeningExplorerScreen` in [`TrainingScreens.kt`](app/src/main/java/com/nightfall/chess/ui/screens/training/TrainingScreens.kt).
- **Daily Puzzle Archive Strip & Competitor Compare**:
  - Added the 14-day Daily Puzzle Archive selector strip in [`PuzzleScreens.kt`](app/src/main/java/com/nightfall/chess/ui/screens/puzzles/PuzzleScreens.kt) using `PuzzleBook.dailyPuzzleForDay()`.
  - Added a local Competitor Compare card in [`StatsChartsScreen.kt`](app/src/main/java/com/nightfall/chess/ui/screens/profile/StatsChartsScreen.kt) comparing player stats against local bots/profiles using `LeagueEngine.leagueFor()`.

---

## 3. Verification Summary

- **Unit Tests**: `testDebugUnitTest` — **14 test classes, 61 tests total: 61 PASSED, 0 skipped, 0 failed, 0 errors**, including newly added:
  - [`Batch1PreMoveReflexTest.kt`](app/src/test/java/com/nightfall/chess/Batch1PreMoveReflexTest.kt) (`2` tests)
  - [`SoloChessTest.kt`](app/src/test/java/com/nightfall/chess/SoloChessTest.kt) (`3` tests)
  - [`BrilliantDetectionTest.kt`](app/src/test/java/com/nightfall/chess/BrilliantDetectionTest.kt) (`2` tests)
  - [`Batch4RepertoireCoachTest.kt`](app/src/test/java/com/nightfall/chess/Batch4RepertoireCoachTest.kt) (`2` tests)
- **Lint & Packaging**:
  - `lintDebug` and `lintVitalRelease` completed cleanly.
  - `assembleDebug` (`app/build/outputs/apk/debug/app-debug.apk`, `89,907,387` B, `SHA-256: 4283f3216ef8826c9d6ce965201413c7dc340506eb0c11cb04ea40b720e5d1ca`).
  - `assembleRelease` (`app/build/outputs/apk/release/app-release.apk`, `70,853,111` B, `SHA-256: 735d69cbbb5c63d89eca971fc29358dd18e2cee25be3161011187e98ebe8ff84`).
- **Offline Permission Verification (`aapt2 dump permissions`)**:
  - Release APK declares only `com.nightfall.chess.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` — **0 network/internet permissions**.
- **On-Device Upgrade Install (`adb install -r`)**:
  - Installed in-place on attached device `JZMFHYPJNBBUEUGQ` (`2310FPCA4G`, preserving app data) and cold-launched `com.nightfall.chess/.MainActivity` cleanly (`pid=3332`, `LaunchState: COLD`, `TotalTime: 2554ms`, empty `AndroidRuntime:E` logcat).
- **Deferred Scope (Honest Gaps Remaining)**:
  - Multi-ABI Stockfish packaging (`armeabi-v7a`, `x86_64` currently not bundled alongside `arm64-v8a`).
  - Home-screen `AppWidgetProvider` widgets (`P3`).
  - Expanded categorized Endgame Practice vs Challenge split & visual PNG Share Card renderer.

---

## 4. NIGHTFALL 4.0.0 Complete Chess Experience Overhaul (versionCode 6 / versionName 4.0.0)

- **Versioning**: Updated [`app/build.gradle.kts`](app/build.gradle.kts) to `versionCode = 6`, `versionName = "4.0.0"` so upgrades install directly over `versionCode = 5` (`4.1.0`) without uninstalling user data.
- **28-Board Palette & Semantic Color Tokens**: Updated [`BoardThemes.kt`](app/src/main/java/com/nightfall/chess/ui/theme/BoardThemes.kt) so every `BoardTheme` exposes `coordinateOnLight`, `coordinateOnDark`, `lastMoveTint`, `selectedTint`, `legalHintColor`, and `checkColor`, expanded to `28` themes + `themeAliases` + custom palette slot.
- **14 Complete 12-Piece Sets**: Generated `84` `72dp` XML vector drawables (`piece_staunton_*`, `piece_minimal_*`, `piece_glass_*`, `piece_obsidian_*`, `piece_royal_*`, `piece_pixel_*`, `piece_nightfall_*`) alongside the `7` existing sets (`14` total), each tagged with `PieceSet.styleTag`.
- **Unified Icon & Design Component Library**:
  - Created [`NightfallIcons.kt`](app/src/main/java/com/nightfall/chess/ui/theme/NightfallIcons.kt) mapping Material Symbols Rounded / AutoMirrored icons across `Gameplay`, `Analysis`, `Training`, `Player`, `App`, and `forClassification(Label)`.
  - Created [`NightfallDesignComponents.kt`](app/src/main/java/com/nightfall/chess/ui/theme/NightfallDesignComponents.kt) providing `NightfallDesignTokens`, `PlayerInfoCard`, `ChessClockCard`, `CapturedPiecesRow`, `ChessBoardContainer`, `EvaluationBar`, `MoveHistoryPanel`, `IconActionButton`, `GameActionButton`, `MoveClassificationBadge`, `BoardThemeCard`, `PieceSetCard`, and `AssetPreviewCard`.
- **ChessBoard & Live Gameplay UX Overhaul**:
  - Updated [`ChessBoard.kt`](app/src/main/java/com/nightfall/chess/ui/board/ChessBoard.kt) to consume all per-theme highlight/coordinate tokens and draw custom `annotationCircles`.
  - Redesigned [`LiveGameScreen.kt`](app/src/main/java/com/nightfall/chess/ui/screens/play/LiveGameScreen.kt) & [`NightfallNav.kt`](app/src/main/java/com/nightfall/chess/ui/navigation/NightfallNav.kt) with Match Header + options menu, `PlayerInfoCard` + `ChessClockCard`, optional casual `EvaluationBar`, collapsible `MoveHistoryPanel` with Opening Book & `|< < > >|` controls, icon toolbar, Draw/Resign confirmations, and animated Game Completion card.
- **Sibling Screen Integration**:
  - Updated [`CustomizationCenterScreen.kt`](app/src/main/java/com/nightfall/chess/ui/screens/customization/CustomizationCenterScreen.kt) & [`SettingsCategoryScreens.kt`](app/src/main/java/com/nightfall/chess/ui/screens/settings/SettingsCategoryScreens.kt) to render `BoardThemeCard` and `PieceSetCard` studios cleanly across all `28` boards and `14` piece sets.
  - Updated [`AnalysisScreens.kt`](app/src/main/java/com/nightfall/chess/ui/screens/analysis/AnalysisScreens.kt) to use `MoveClassificationBadge` across Game Review summaries/move cards and added circular square annotation toggling (`Circle Sq`) alongside arrows.
- **Verification**: [`Nightfall4OverhaulTest.kt`](app/src/test/java/com/nightfall/chess/Nightfall4OverhaulTest.kt) added; `71/71` unit tests pass (`16` test classes), `lintDebug` + `lintVitalRelease` clean, release APK installed via `adb install -r` on `JZMFHYPJNBBUEUGQ`.

---

## 5. GitHub Update Center & PHANTOM ASCENSION Seasonal Overhaul

- **GitHub Update Center**: Integrated offline-first GitHub Releases (`releases/latest`, `/releases`) + `update.json` validation (`core/update/`, `data/update/`, `work/UpdateWorker.kt`, `UpdateNotificationManager.kt`, `UpdateCenterScreen.kt`, and `UpdateCenterTest.kt`) supporting SHA-256 + signing certificate verification and `Settings` integration.
- **PHANTOM ASCENSION 50-Day Season & 8 Events**:
  - Added [`SeasonManager.kt`](app/src/main/java/com/nightfall/chess/core/events/SeasonManager.kt), [`PhantomEventsCatalog.kt`](app/src/main/java/com/nightfall/chess/core/events/PhantomEventsCatalog.kt), [`ChessPassCatalog.kt`](app/src/main/java/com/nightfall/chess/core/events/ChessPassCatalog.kt), and [`ChallengesAndRewardsEngine.kt`](app/src/main/java/com/nightfall/chess/core/events/ChallengesAndRewardsEngine.kt).
  - Implemented 8 interactive offline events (`Phantom Arena`, `Puzzle Rush Championship`, `Knight's Trial`, `Golden Gambit`, `Blitz Overdrive`, `Frozen Kingdom`, `Dragon's Gambit` 3-phase boss raid, `Nightfall Grand Finale`), 100-tier free `Nightfall Chess Pass`, Daily/Weekly UTC challenges, unified `Rewards Vault` (`PlayerRewardEntity` synced with `UserSettings` & `ProfileEntity`), and `Event Leaderboard`.
- **Events Sidebar & Screens**:
  - Added [`EventsSidebarScaffold.kt`](app/src/main/java/com/nightfall/chess/ui/screens/events/EventsSidebarScaffold.kt), upgraded [`EventsScreen.kt`](app/src/main/java/com/nightfall/chess/ui/screens/events/EventsScreen.kt) (`EventsHub` + `EventDetailScreen`), and added [`ChessPassScreen.kt`](app/src/main/java/com/nightfall/chess/ui/screens/events/ChessPassScreen.kt), [`RewardsInventoryScreen.kt`](app/src/main/java/com/nightfall/chess/ui/screens/events/RewardsInventoryScreen.kt), and [`EventLeaderboardScreen.kt`](app/src/main/java/com/nightfall/chess/ui/screens/events/EventLeaderboardScreen.kt).
- **Room Database Migration (`v6 -> v7`)**:
  - Added 12 normalized tables (`seasons`, `events`, `event_progress`, `event_objectives`, `event_rewards`, `chess_passes`, `pass_tiers`, `pass_rewards`, `player_rewards`, `daily_challenges`, `weekly_challenges`, `event_leaderboard`) via `MIGRATION_6_7` in [`NightfallDatabase.kt`](app/src/main/java/com/nightfall/chess/data/local/db/NightfallDatabase.kt) (`version = 7`).
- **Verification**: [`PhantomAscensionTest.kt`](app/src/test/java/com/nightfall/chess/PhantomAscensionTest.kt) added; see [`FINAL_QA_REPORT.md`](FINAL_QA_REPORT.md) for final test and APK build telemetry.
