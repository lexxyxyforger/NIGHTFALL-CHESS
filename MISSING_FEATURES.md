# NIGHTFALL CHESS 4.0.0 — Detailed Missing & Partially Implemented Features Audit

This document catalogs every verified functional gap between the Reference APK (`com.chess 4.10.20`) and NIGHTFALL CHESS (`com.nightfall.chess 4.0.0`), excluding online-only, ad-tech, paywall, and social-server capabilities incompatible with Nightfall's 100% offline product design.

---

## 1. Truly Missing Offline Features

### 1.1 Solo Chess (Capture-Only Elimination Puzzle Mode)
- **Reference Equivalent**: `SoloChessSetupActivity`, `SoloChessPracticeActivity`, `SoloChessChallengeActivity`.
- **Nightfall Current State**: Not implemented (`0` files).
- **Rules & Mechanics**:
  - Board starts with 3–10 pieces (mix of White & Black, or same-army Solo rule: every move must capture another piece; no piece may move more than twice; a King if present must survive until last!).
  - Victory when exactly **1 piece** remains on the board.
- **Offline Implementation Spec**:
  - `core/training/SoloChessEngine.kt`: Deterministic puzzle generator working backward from a 1-piece end square (reversing captures legally) OR shipping a curated/generated 200-board progression ladder across 4×4, 6×6, and 8×8 difficulty tiers.
  - `ui/screens/puzzles/SoloChessScreen.kt`: Track remaining move-count badges (`2`, `1`) directly on each piece, enforce legal capture-only validation, and record streaks/completions locally.

### 1.2 Vision Speed Trainer (Coordinate & Square-Color Reflex Drill)
- **Reference Equivalent**: `VisionActivity`.
- **Nightfall Current State**: Only multiple-choice conceptual quiz (`VisualizationEngine` in `ExtraTrainers.kt`) exists; there is no interactive 30-second board-tap coordinate reflex trainer.
- **Offline Implementation Spec**:
  - `ui/screens/train/VisionTrainerScreen.kt`: Display an interactive coordinate-free `ChessBoard` (White or Black perspective, optional pieces toggle), prompt target square (`e.g. f6`), run a 30-second monotonic timer, measure hit streak, average response time (ms), accuracy %, and persist Personal Best score via `SettingsDataStore`.

### 1.3 Live Pre-Move Queueing
- **Reference Equivalent**: `RealGameActivity` / `BotGameActivityV2` instant pre-move queuing.
- **Nightfall Current State**: `LiveGameScreen.kt` sets `enabled = !inspectingHistory && isPlayerTurn && ...`, blocking piece selection while `botThinking == true`.
- **Offline Implementation Spec**:
  - Allow highlighting 1 pending `(from, to, promo)` pre-move with a subtle amber/violet tint while the bot is thinking; immediately after `applyMove(chosenMove)` finishes, validate whether the queued pre-move is legal on the resulting board and execute it seamlessly (cancelling silently if illegal).

### 1.4 Selectable Coach Personas & Guided Coach Mode
- **Reference Equivalent**: `SelectCoachActivity`, `CoachSettingsActivity`, `GuidedCoachGameActivity` (`15` selectable coach personas with contextual nudges across game, review, puzzles, and lessons).
- **Nightfall Current State**: Single rule-based `Phantom Coach` voice (`Explain.kt` + live casual `coachBanner` in `LiveGameScreen.kt`).
- **Offline Implementation Spec**:
  - `core/review/CoachPersonaCatalog.kt`: Define 5 original Nightfall Coaches (e.g., *Grandmaster Orion*, *Tactician Nyx*, *Endgame Sage*, *Gambit Spark*, *Calm Mentor*), varying explanation focus, tactical strictness, and encouragement phrases powered cleanly by `Explain` geometry + Stockfish evals.

### 1.5 Custom User Annotation Arrows & Square Highlights
- **Reference Equivalent**: Touch drag / long-press board annotation arrows & colored square highlights.
- **Nightfall Current State**: `ChessBoard.kt` renders `arrows: List<Move>` passed down from engine/hint code, with no user annotation input gesture.
- **Offline Implementation Spec**:
  - Add an **"Annotate"** toggle mode in `AnalysisDashboardScreen` (or long-press drag support) storing `userArrows: List<Pair<Move, Color>>` and `userSquares: Map<Int, Color>` rendered cleanly inside `ChessBoard`'s existing `Canvas`.

### 1.6 Personalized Opening Repertoire Builder & Drill
- **Reference Equivalent**: Custom repertoire saving + spaced review (`GameExplorerActivity` + Practice).
- **Nightfall Current State**: Read-only `OpeningBook` (7,981 ECO lines), read-only `OpeningTrainerCatalog` (fixed lines), and computed Personal Opening Tree from past games. Players cannot build or bookmark custom White/Black opening lines to drill.
- **Offline Implementation Spec**:
  - `RepertoireLineEntity` in Room (`MIGRATION_5_6`), interactive line builder from `AnalysisDashboardScreen` or `OpeningExplorer`, plus "Drill My Repertoire" quiz mode testing deviation handling.

### 1.7 Visual Match Summary Image Share Card
- **Reference Equivalent**: `CustomShareSheetActivity`.
- **Nightfall Current State**: Shares raw PGN text only via `Intent.ACTION_SEND` (`LiveGameScreen.kt`).
- **Offline Implementation Spec**:
  - Render an offscreen final-board + accuracy + rating-delta bitmap (`Bitmap.createBitmap`) using `Canvas`, save to app `cacheDir` via `FileProvider`, and launch `Intent.ACTION_SEND` (`image/png`).

### 1.8 Competitor Comparison Screen
- **Reference Equivalent**: `CompareActivity`.
- **Nightfall Current State**: `StatsChartsScreen.kt` plots solo stats only; no side-by-side comparison exists.
- **Offline Implementation Spec**:
  - Side-by-side visual comparison card comparing active player vs any local profile or built-in bot across ELO categories, expected win probability, archetype profile, and head-to-head record filtered from real `GameEntity` history.

### 1.9 Android Home-Screen Launcher Widgets
- **Reference Equivalent**: `LargePlayWidgetReceiver`, `DailyMoveWidgetReceiver`, `LargeStreakWidgetReceiver`.
- **Nightfall Current State**: Zero widgets in `AndroidManifest.xml`.
- **Offline Implementation Spec**:
  - Lightweight offline `AppWidgetProvider` classes reading streak count & today's `PuzzleBook.daily` FEN summary cleanly to deep-link into `MainActivity`.

---

## 2. Existing Features Requiring Improvement (`NEEDS IMPROVEMENT` / `PARTIALLY IMPLEMENTED`)

| Feature | Current Limitation in Nightfall 4.0.0 | Recommended Concrete Fix |
|---|---|---|
| **Multi-ABI Stockfish Packaging** | `jniLibs/` only contains `arm64-v8a/libstockfish.so`; `x86_64` emulators and `armeabi-v7a` devices fall back to heuristic move selection (`engineMissingNote`). | Compile/bundle official GPL-3.0 Stockfish 17.1 `.so` binaries for `armeabi-v7a` and `x86_64`, and update `abiFilters` cleanly in `app/build.gradle.kts`. |
| **Brilliant Move & PV Follow-Up UI** | `Classifier.review` checks static `after.hanging(me) > took`; Game Review lacks an interactive multi-move "Play out PV Follow-up" stepper inside `MoveReview`. | Refine sacrifice heuristic (check 2-ply tactical recapture compensation + forced checkmate sacrifices) and add a PV forward/back mini-stepper inside `GameReviewScreen`. |
| **Puzzle Path Progression** | All 46,345 puzzles are accessible, but there is no structured milestone path ("Level 1 → Level 50") guiding novices from Mate-in-1 to Deflection & Quiet Moves. | Build a deterministic 40-stage `PuzzlePathCatalog` tracking stage stars cleanly in DataStore/Room without restricting free access to all puzzle modes. |
| **Year-Round Recurring Local Events** | `Christmas Festival 2026` and `New Year 2027` permanently archive after `2027-01-04 23:59:59`, leaving Events empty afterward. | Add recurring offline calendar events (`RecurringEventsEngine`: monthly Thematic Cups, Weekend Blitz Gauntlets) so Events stays populated year-round after January 4, 2027. |
| **Coin Economy Utility (`playerCoins`)** | Players earn `playerCoins` from daily tasks, mystery chests, league promotions, and events, yet coins have no cosmetic/collector showcase utility. | Add optional **Collector Prestige Unlockables** (special frames, collector banners, sound/animation accents) redeemable with earned Coins—keeping 100% of gameplay, puzzles, Stockfish, and existing 100+ cosmetics completely free. |
| **Categorized Endgame Library** | `EndgameDrills` provides 11 fixed drills in a flat list rather than grouped mastery tiers (`Basic Mates`, `Pawn Endings`, `Rook Endings`, `Minor Piece`, `Queen vs Pawn`). | Expand `EndgameDrills` to 25+ verified drills grouped by category with star completion badges and step-by-step hints. |
| **Instrumented UI & Migration Tests** | Only JVM unit tests (`testDebugUnitTest`, 52 tests) run; zero `androidTest` Compose UI or SQLite `MigrationTestHelper` tests exist. | Add `androidx.room:room-testing` migration suite (`v1 → v2 → v3 → v4 → v5`) and Compose UI smoke tests for key flows. |

---

## 3. Features Intentionally Excluded (`NOT SUITABLE FOR OFFLINE`)
The following reference modules cannot and should not be replicated due to Nightfall's offline, privacy-first, ad-free, and zero-paywall architecture:
- Cloud Auth (`AnyFactorLoginActivity`, `SignupActivity`, `AccountDeletionActivity`, Facebook login)
- Live Server Matchmaking & Correspondence (`RealGameActivity`, `LiveGameSeekV6Activity`, `DailyGameActivity`)
- Contacts Sync, Friends Chat, Clubs & Forums (`FriendsActivity`, `SearchContactsActivity`, `MessagesActivity`, `ForumsActivity`, `ClubsReactNativeActivity`)
- Monetization, Ads & Telemetry (`PaywallActivity`, `CheckoutActivity`, `AdActivity`, `Intercom*`, Firebase Messaging, AdServices)
- Live ChessTV Video & News Feeds (`ChessTvActivity`, `VideosActivity`, `NewsActivity`, `ArticlesActivity`)
