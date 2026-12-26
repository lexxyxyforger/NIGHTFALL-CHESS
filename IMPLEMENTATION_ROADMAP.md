# NIGHTFALL CHESS 4.x — Refined Engineering Implementation Roadmap

> **Verified Baseline (`4.0.0`, `versionCode = 4`)**:
> - **Room Schema**: `@Database(version = 5)` in `NightfallDatabase.kt`, with `MIGRATION_1_2`, `MIGRATION_2_3`, `MIGRATION_3_4`, `MIGRATION_4_5` and exported schemas `2.json`, `3.json`, `4.json`, `5.json` under `app/schemas/com.nightfall.chess.data.local.db.NightfallDatabase/` *(note: `1.json` is not present on disk)*.
> - **Stockfish Engine**: Bundled GPL-3.0 `app/src/main/jniLibs/arm64-v8a/libstockfish.so` (`79,987,928` bytes, fetched via `tools/fetch_stockfish.sh` targeting `official-stockfish/Stockfish` tag `sf_17.1`), gated by `abiFilters += "arm64-v8a"` and `preBuild` existence check in `app/build.gradle.kts`.
> - **Automated Tests**: `52/52` JVM unit tests passing across `10` test suites (`testDebugUnitTest`); zero instrumented `androidTest` or `room-testing` migration suites currently configured.
> - **Constraint**: **100% offline**, zero `INTERNET`/network permissions, zero telemetry, zero paywalls, zero proprietary third-party asset reuse.

---

## Executive Summary & Sprint Matrix

| Sprint | Priority | Focus Area | Estimated Complexity | Key Dependencies |
|---|---|---|---|---|
| **Sprint 1** | `P0` | Multi-ABI Stockfish Gate, Live Pre-Moves, **Solo Chess**, **Coordinate Reflex Trainer** | **High** | Official Stockfish `sf_17.1` ABI binaries & GPL-3.0 source audit, `Chess.kt`, `LiveGameScreen.kt` |
| **Sprint 2** | `P1` | Multi-Factor **Brilliant Detection**, Interactive PV Follow-Up, Board Annotations, **Coach Personas** | **Medium-High** | `Review.kt`, `Explain.kt`, `ChessBoard.kt`, `AnalysisScreens.kt`, `SettingsDataStore.kt` |
| **Sprint 3** | `P1` | Verified Room **`v5 → v6`** Schema & Migration Suite, **Opening Repertoire**, Categorized Endgames, **Puzzle Path** | **High** | Schema `5.json` audit, `room-testing` dependency, `EndgameDrills.kt`, `Puzzles.kt` |
| **Sprint 4** | `P2` | Year-Round Offline Events (Tamper-Aware), **Coin Prestige Showcase**, **Competitor Compare**, PNG Share Card | **Medium** | `SeasonalEventsEngine.kt`, `RewardTransactionEntity`, `StatsAnalytics.kt`, `FileProvider` |
| **Sprint 5** | `P3` | Home Widgets, `strings.xml` i18n Extraction, Gradle Wrapper, **Full Regression & Instrumentation Suite** | **Medium** | Completed Sprints 1–4, `res/values/strings.xml`, Espresso/Compose UI test deps |

---

## Global Cross-Sprint Stability & Regression Policy

Before **any** sprint is marked complete:
1. All existing `4.0.0` functionality (`9` variants, `109+` bots + `BotPersonalityEngine`, monotonic `elapsedRealtime()` clocks, `ActiveMatchEntity` crash/interrupt restoration, `20`-tier `LeagueEngine`, Daily Tasks, Events, and PGN/FEN round-trips) must remain intact.
2. The full Gradle verification gate must exit `0`:
   ```bash
   JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 gradle --no-daemon --max-workers=2 testDebugUnitTest lintDebug assembleDebug assembleRelease
   ```
3. Regression coverage must explicitly test: core gameplay legality, Stockfish UCI parsing & subprocess error recovery, multi-game PGN parsing, invalid FEN rejection, analysis non-mutation of `games`, and Room persistence / transaction idempotency.

---

## Sprint 1 (`P0`): Multi-ABI Engine, Live Pre-Moves, Solo Chess & Coordinate Reflex Trainer

**Estimated Complexity**: **High** *(driven by cross-ABI native binary verification, APK size/split engineering, and deterministic backtracking puzzle verification)*

### Dependencies
- Verified official `official-stockfish/Stockfish` `sf_17.1` upstream release / source repository and Android NDK (only if missing prebuilts require reproducible compilation).
- Existing `StockfishEngine.kt`, `LiveGameScreen.kt`, `ChessBoard.kt`, `Chess.kt`, `SettingsDataStore.kt`.

### Scope & Engineering Requirements
1. **Multi-ABI Stockfish Packaging & Verification (`app/build.gradle.kts`, `jniLibs/`, `StockfishEngine.kt`)**
   - Verify upstream `official-stockfish/Stockfish` `sf_17.1` artifact availability and GPL-3.0 compliance (notice + source offer/tag + exact compile flags recorded in `THIRD_PARTY_NOTICES.md` & `NOTICE`) for each target ABI (`arm64-v8a`, `armeabi-v7a`, `x86_64`).
   - Update `tools/fetch_stockfish.sh` (or reproducible build docs) to verify SHA-256 digests per binary and measure binary sizes (~`77 MB` per NNUE-embedded ELF). Evaluate `splits { abi { isEnable = true ... } }` to avoid tripling universal APK size (`>210 MB`) on single-ABI installs.
   - **Hard Guard**: Do **not** loosen `ndk { abiFilters += "arm64-v8a" }` or alter the `preBuild` existence check in `app/build.gradle.kts` until every declared ABI `.so` binary is physically packaged, ELF-verified (`readelf -h`), SHA-256 recorded, and smoke-tested (`uciok` + `readyok` + `bestmove`).
   - Add subprocess crash recovery in `StockfishEngineManager` (nullify dead `engine` reference on `EOF`/`IOException` so subsequent requests cleanly restart Stockfish rather than stalling).
2. **Live Pre-Move Queueing (`LiveGameScreen.kt`, `ChessBoard.kt`)**
   - Permit selecting 1 tentative pre-move `(from, to, promo)` while `botThinking == true` in timed `STANDARD` matches; render distinct pre-move highlight rings.
   - On bot move completion, validate the queued pre-move against `VariantRules.legalMoves(...)`; execute immediately if legal, or clear silently if the position invalidated it. Never allow pre-moves when game is paused, over, or inspecting history.
3. **Solo Chess (`core/training/SoloChessEngine.kt`, `SoloChessScreen.kt`)**
   - Rules: Start with 3–8 pieces on board; every move **must capture** another piece; each piece may move at most **2 times** (tracked via per-piece counter badge `2`→`1`→`0`); if a King is present, it cannot be captured and should survive to the end.
   - **Mandatory Solver Verification**: Run a complete DFS/backtracking solver (`solveAll(board)` up to goal state `pieceCount == 1`) during puzzle generation; discard any unsolvable board, isolated-piece board, or duplicate/trivial 1-capture layout (deduplicated via canonical board+move-budget signature).
   - Add **deterministic JVM unit tests with fixed random seeds (`Random(seed)`)** asserting 100% solvability, constraint enforcement, and non-duplication across multi-difficulty generations.
4. **Coordinate Reflex Trainer (`core/training/CoordinateReflexEngine.kt`, `CoordinateReflexScreen.kt`)**
   - **Strict Naming Scope**: Explicitly named **`Coordinate Reflex Trainer`** (not "Vision Trainer", since it trains square-coordinate spatial reflex rather than board pattern recognition).
   - **Progression Tiers**:
     - *Tier 1 (Foundation)*: White orientation, board coordinates visible, 45s or untimed Practice mode.
     - *Tier 2 (Standard)*: Coordinates hidden, White orientation, 30s sprint.
     - *Tier 3 (Flip Mastery)*: Mixed random White/Black orientation per prompt, coordinates hidden, 30s.
     - *Tier 4 (Blitz Blind)*: Pieces hidden (`hidePieces`), dark/light square & coordinate sprint under strict latency tracking.
   - **Accessibility**: Explicit **Untimed Practice Toggle**, High-Contrast square option, Large Prompt Typography toggle, `reduceMotion` static progress indicator, and `contentDescription` square labels for TalkBack. Persist best scores per tier in `SettingsDataStore`.

### Risks & Mitigations
| Risk | Impact | Mitigation |
|---|---|---|
| Missing official upstream `x86_64` / `armeabi-v7a` Android Stockfish tarball in `sf_17.1` | Build blocks or emulator lacks Stockfish | Keep strict `abiFilters` gate active until reproducible NDK cross-compile or verified binary lands; document exact NDK steps |
| Tripled APK size (~230 MB universal) if bundling 3 full-NNUE `.so` binaries | Store/install failures on low-storage devices | Configure Gradle ABI splits (`armeabi-v7a`, `arm64-v8a`, `x86_64`) for separate output APKs and check disk footprint |
| Slow backtracking in 8-piece Solo Chess generation on main thread | UI frame drops | Run generator on `Dispatchers.Default` bounded to max nodes / pre-verified seed pool + cache |

### Acceptance Criteria
- [ ] All packaged ABI `.so` files exist on disk, pass ELF header + GPL-3.0 notice verification, and return legal UCI `bestmove` responses on matching device/emulator ABIs.
- [ ] Unit tests confirm `StockfishEngineManager` recovers cleanly from simulated stream termination (`EOF`).
- [ ] Live pre-move executes legal queued recaptures immediately after bot turn and safely discards illegal pre-moves.
- [ ] Fixed-seed `SoloChessEngine` JVM tests verify 100/100 generated boards across difficulties solve to 1 survivor with zero unsolvable or duplicate trivial seeds.
- [ ] `CoordinateReflexScreen` exposes all 4 progression tiers + Untimed Accessibility mode, records latency/accuracy, and persists high scores in DataStore without affecting existing trainers.

---

## Sprint 2 (`P1`): Multi-Factor Brilliant Detection, PV Playback, Board Annotations & Coach Personas

**Estimated Complexity**: **Medium-High** *(requires subtle multi-ply chess heuristic tuning and comprehensive false-positive/false-negative test suites)*

### Dependencies
- Stable Sprint 1 Stockfish lifecycle & `BoardThemes` / `ChessBoard.kt` / `Review.kt` / `Explain.kt`.

### Scope & Engineering Requirements
1. **Multi-Factor Brilliant Move Detection (`core/review/Review.kt`)**
   - **Replace single `loss <= 0.08` win-probability check** with a documented **5-factor `BrilliantEvaluator`**:
     1. *Material Sacrifice Verification*: Compare static capture gain `took` against multi-ply opponent recapture compensation (verify opponent has a legal capture or heavy attack on the sacrificed piece over a 2–4 ply horizon so defended moves and equal trades do NOT register as sacrifices).
     2. *Tactical Justification*: Post-move evaluation must remain sound (`winAfter >= 0.48`) or lead to a forced checkmate (`mate in 1..6`), proving compensation exists rather than an accidental blunder.
     3. *Forced Continuation & Position Difficulty*: Check move-gap uniqueness (`winBefore - secondBestWin >= 0.04` or exact best/near-best move in sharp tactical tension), and require `winBefore < 0.94` so trivial recaptures in already completely winning `+8.0` positions cannot farm Brilliant labels.
     4. *Evaluation Stability Check*: Exclude positions with unstable shallow flip spikes by checking PV continuation consistency (`evalAfter` vs `pv` horizon score within stability margin) and minimum search depth (`depth >= 10` for standard Brilliant eligibility).
     5. *Book & Endgame Triviality Exclusion*: Never award `Brilliant` to `Label.Book` moves or routine king-and-pawn promotion recaptures.
   - **Dedicated Regression Test Suite (`BrilliantDetectionTest.kt`)**:
     - Include **False-Positive Fixtures**: routine recapture in `+9.0` winning position; equal piece trade; hanging queen with zero tactical return; opening book theory move.
     - Include **False-Negative Fixtures**: classic Greek Gift (`Bxh7+`); sound deflection rook sacrifice forcing mate; quiet positional exchange sacrifice maintaining strong compensation.
2. **Interactive "Show Best Follow-Up" Playback (`AnalysisScreens.kt`, `Explain.kt`)**
   - Inside `MoveReview` detail card, add a **"Show Follow-Up"** stepper allowing users to step forward/backward through `Explain.refutation(pos, bestLine.pv)` moves directly on the review board, clearly badged as hypothetical engine PV without mutating `GameEntity` or saved move history.
3. **User Board Markup Arrows & Highlights (`ChessBoard.kt`, `AnalysisScreens.kt`)**
   - Add an optional `"Annotate"` toggle in Analysis Board & Game Review allowing users to draw multi-colored arrows (`from -> to`) and tap-highlight squares (`Violet`, `Green`, `Amber`, `Crimson`), cleared cleanly with one tap or move advance.
4. **Selectable Coach Personas & Guided Alerts (`CoachPersonaCatalog.kt`, `Explain.kt`, `SettingsDataStore.kt`)**
   - Define 5 original Coach Personas (*Tactician Nyx*, *Professor Orion*, *Endgame Sage*, *Gambit Spark*, *Calm Beginner Guide*) shaping `Explain` feedback focus and optional casual `coachBanner` nudges, persisted via `selectedCoachId` in DataStore.

### Risks & Mitigations
| Risk | Impact | Mitigation |
|---|---|---|
| Over-strict Brilliant criteria causing zero detections across normal club games | Unrewarding review UX | Calibrate thresholds against real multi-game PGN test corpus containing verified club & master sacrifices |
| Hypothetical PV playback state leaking into active game/review cursor | Corrupted replay ply index | Isolate `pvPreviewMoves` state cleanly inside `MoveReview` tab and auto-reset on ply or tab change |

### Acceptance Criteria
- [ ] `BrilliantEvaluator` combines material sacrifice verification, tactical justification, forced/uniqueness gap, position difficulty cap (`wb < 0.94`), and depth/stability guard.
- [ ] `BrilliantDetectionTest` passes 100% of false-positive and false-negative FEN/eval test fixtures.
- [ ] Game Review supports non-destructive step-by-step **"Show Follow-Up"** PV playback and custom user annotation arrows without altering persisted `games` or `game_analyses`.
- [ ] Selected Coach Persona persists across restarts and customizes `Explain` guidance cleanly.

---

## Sprint 3 (`P1`): Verified Room `v5 → v6` Migrations, Opening Repertoire, Endgames & Puzzle Path

**Estimated Complexity**: **High** *(database schema change with destructive-data risk; requires automated multi-version SQLite migration testing)*

### Dependencies
- Verified live database baseline: **`NightfallDatabase` `version = 5`**, existing `app/schemas/.../5.json`, completed Sprint 1–2 stabilization.

### Scope & Engineering Requirements
1. **Verified Room `v5 → v6` Schema Upgrade & Migration Testing (`NightfallDatabase.kt`, `NightfallEntities.kt`, `NightfallDao.kt`)**
   - Audit `app/schemas/...NightfallDatabase/5.json` before drafting DDL.
   - Define `RepertoireLineEntity` (`tableName = "repertoire_lines"`, FK to `profiles(id)` on `DELETE CASCADE`, indices on `profileId`, `sideIsWhite`, `eco`) and implement **`MIGRATION_5_6`**.
   - **Mandatory Migration & Failure-Scenario Testing**:
     - Add `androidx.room:room-testing` (`androidTestImplementation`) with `MigrationTestHelper` validating **`2 → 3 → 4 → 5 → 6`** (note: baseline repo schemas begin at `2.json`, so cover `2 → 6` explicitly plus clean `v5 → v6` seeded data checks, asserting 0 lost rows in `profiles`, `games`, `active_matches`, `reward_transactions`, `game_analyses`, and `challenge_claims`).
     - Test edge/failure cases: duplicate `reward_transactions` txKey rollback inside `@Transaction`, foreign key `CASCADE` cleanup when deleting a game (`games` -> `game_analyses`), malformed backup JSON fallback (safe `Result.failure` returning without wiping existing tables), and keeping `fallbackToDestructiveMigrationOnDowngrade(true)` strictly isolated to downgrades (never upgrades!).
2. **Custom Opening Repertoire Builder & Spaced Review (`TrainingScreens.kt`, `RepertoireEngine.kt`)**
   - Allow saving White/Black opening branches directly from `AnalysisDashboardScreen` or `OpeningBook` into `repertoire_lines` + PGN validation (`Pgn.parse` legality check), plus an interactive **Repertoire Drill** quizzing deviations.
3. **Categorized Endgame Challenge Progression (`EndgameDrills.kt`, `TrainingScreens.kt`)**
   - Expand `EndgameDrills` to **25+ legally validated positions** grouped cleanly (`Basic Checkmates`, `Pawn & Opposition`, `Rook Endings`, `Minor Piece Endings`, `Defense & Stalemate Tricks`) with guided hint toggle and mastery counters.
4. **Visual Offline Puzzle Path (`PuzzlePathEngine.kt`, `PuzzleScreens.kt`)**
   - Add a 40-milestone sequential tactical roadmap (`Mate in 1` → `Forks` → `Pins` → `Discovered Attacks` → `Deflection` → `Endgame Tactics`) unlocked automatically from clean offline puzzle solves, keeping all 46,345 Lichess puzzles freely playable outside the path.

### Risks & Mitigations
| Risk | Impact | Mitigation |
|---|---|---|
| Schema index or column default mismatch in `MIGRATION_5_6` | Crash on existing user upgrades (`adb install -r`) | Assert exported `6.json` matches SQLite DDL in `MigrationTestHelper` before building release APK |
| Corrupted PGN stored in custom repertoire crashes drill replay | Training crash | Validate every move sequence via `Chess.kt` `legalMoves()` before persisting to `repertoire_lines` |

### Acceptance Criteria
- [ ] Room exports `6.json`; `MigrationTestHelper` passes `2 → 3 → 4 → 5 → 6` upgrades preserving existing profile, match, analysis, and ledger rows.
- [ ] Negative DB tests verify atomic rollback on invalid transactions and non-destructive rejection of malformed backup restores.
- [ ] Opening Repertoire allows adding/editing/drilling legal White & Black lines offline.
- [ ] All 25+ Endgame Drills & 40-stage Puzzle Path stages validate legal starting FENs and record persistent completion state.

---

## Sprint 4 (`P2`): Offline Recurring Events (Tamper-Aware), Coin Prestige Showcase, Compare & Share Card

**Estimated Complexity**: **Medium** *(uses existing `RewardTransactionEntity`, `StatsAnalytics`, and Compose `Canvas`)*

### Dependencies
- Stable Sprint 3 Room `v6` transaction ledger & Sprint 2 visual components.

### Scope & Engineering Requirements
1. **Recurring Offline Events Engine (`RecurringEventsEngine.kt`, `EventsScreen.kt`)**
   - Keep `Christmas Festival 2026` and `New Year 2027` strictly archived past `Jan 4, 2027 23:59:59`, while scheduling deterministic local monthly/weekly offline challenges (e.g., *Tactical Gauntlet*, *Endgame Marathon*, *Opening Mastery Cup*) tied to local calendar months so the Events tab stays active year-round.
   - **Honest Anti-Tamper Scope**: Treat `highestSeenEpochDay` and `highestSeenTimestampMs` strictly as **local clock-rollback tamper detection**, explicitly avoiding any claim of cryptographic/server-proof anti-cheat (since cleared app data or OS root cannot be prevented offline). Preserve deterministic event progress and deduplicate every claim atomically via `RewardTransactionEntity` `(profileId, txKey)` + `ChallengeClaimEntity`.
2. **Coin Collector Prestige Showcase (`CustomizationCenterScreen.kt`)**
   - Provide an optional **Collector Prestige** tab where earned `playerCoins` unlock special collector borders, banners, and titles—with a non-negotiable rule that gameplay, Stockfish analysis, puzzles, lessons, and existing 100+ customization sets remain 100% free.
3. **Competitor Comparison & PNG Match Summary Share Card (`StatsChartsScreen.kt`, `LiveGameScreen.kt`)**
   - Build `CompetitorCompareScreen` diffing active player vs any local profile or AI bot (ratings, win rate, phase accuracy, top openings, real head-to-head count from `GameEntity`).
   - Render a clean offscreen final-board + players + accuracy/result summary PNG into `cacheDir` shared safely via `FileProvider` (`Intent.ACTION_SEND`).

### Risks & Mitigations
| Risk | Impact | Mitigation |
|---|---|---|
| Sharing generated PNG fails due to missing `FileProvider` XML path | `FileUriExposedException` crash | Declare `FileProvider` in `AndroidManifest.xml` scoped strictly to `<cache-path name="share" path="shares/"/>` |
| Event state drift if user switches local timezones mid-event | Early/late expiration | Consistently resolve boundaries via system `ZoneId` paired with monotonic `highestSeenTimestampMs` |

### Acceptance Criteria
- [ ] Recurring offline events transition cleanly into active/archived states, reject duplicate claims via unique `RewardTransactionEntity` keys, and block simple backward clock shifts via `highestSeenTimestampMs`.
- [ ] Earned `playerCoins` unlock Collector Prestige cosmetics persistently without affecting any free feature.
- [ ] PNG match share sheet launches cleanly on physical Android hardware (`FileProvider` verified) and Competitor Compare accurately reflects real `games` statistics.

---

## Sprint 5 (`P3`): AppWidgets, Localization Readiness, Gradle Wrapper & Full Regression Hardening

**Estimated Complexity**: **Medium** *(focused on tooling, XML widgets, string extraction, and end-to-end QA)*

### Dependencies
- All Sprints 1–4 features frozen before release candidate stabilization.

### Scope & Engineering Requirements
1. **Gradle Wrapper Tooling (`gradlew`, `gradle/wrapper/gradle-wrapper.properties`)**
   - Commit verified Gradle `9.1.0` wrapper scripts in `nightfall-chess/` so CI and contributors build identically without requiring a global Gradle binary.
2. **Offline Launcher Widgets (`widget/`, `AndroidManifest.xml`)**
   - Add `StreakWidgetProvider` and `DailyPuzzleWidgetProvider` reading local Room/DataStore values to show current streak & open Today's Puzzle or Quick Play offline cleanly.
3. **String Resource Extraction for Localization (`res/values/strings.xml`)**
   - Audit primary UI screens (`Home`, `Play`, `Ranked`, `Events`, `Profile`, `LiveGame`, `Settings`) and externalize user-facing labels into `strings.xml` for clean translation support.
4. **Comprehensive Regression & Instrumentation Test Suite (`app/src/test/` & `app/src/androidTest/`)**
   - Expand JVM regression coverage for: core chess & all 9 variants (`Perft`, Zobrist draws, stalemate/checkmate), Stockfish UCI parsing & error recovery, PGN multi-game round-trip, malformed FEN guards, `BrilliantEvaluator` precision fixtures, deterministic `SoloChessEngine` seeds, clock-rollback detection, and atomic `RewardTransaction` idempotency.
   - Add Android instrumentation tests (`createAndroidComposeRule<MainActivity>()`) covering Airplane Mode cold launch, live board legal-move enforcement, pause/restore lifecycle, Ranked Queue launch, and Review screen rendering.
   - Verify clean Release APK build + in-place `adb install -r` across `arm64-v8a` device + available ABI emulators.

### Risks & Mitigations
| Risk | Impact | Mitigation |
|---|---|---|
| Large string extraction across 15+ Compose screens introduces missing-context bugs | Compile/runtime crashes | Migrate screen-by-screen using `stringResource(...)` and keep `testDebugUnitTest` + `lintDebug` green per batch |
| Widget background updates wake Room heavily | Battery/anr warnings | Update widgets strictly on app launch / game completion / midnight alarm trigger rather than polling |

### Acceptance Criteria
- [ ] `./gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease` succeeds in clean checkout environments.
- [ ] Full JVM regression suite (`65+` tests) and instrumented Room Migration + Compose UI smoke tests pass with zero failures or skipped assertions.
- [ ] Airplane-mode manual & automated QA passes across gameplay, clock recovery, Stockfish analysis, PGN/FEN, rewards, themes, and in-place database upgrade (`v5 → v6`).
