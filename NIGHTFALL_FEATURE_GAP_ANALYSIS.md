# NIGHTFALL CHESS — Feature Gap Analysis (`4.0.0` Codebase Inspection)

Every verified missing or partially implemented feature from `APK_FEATURE_AUDIT.md` is specified below with concrete Kotlin design, Room impact, offline strategy, testing scope, and complexity.

---

## Summary Counts (Based on Actual Source & Manifest Verification)
- **Verified Reference Feature Areas Evaluated**: `17` core feature areas (`16` offline-adaptable domains + `1` consolidated online-only exclusion group covering Multiplayer, Auth, Social/Clubs, Ads, Billing, ChessTV).
- **Already Implemented at High Parity (`IMPLEMENTED`)**: Clock monotonicity & match recovery, 20-tier Ranked Leagues + Daily Rewards + Seasonal Events, Core 9 Variants, Game History & PGN Export, Customization Studio (110 Banners, 122 Avatars, 27 Boards, 7 Piece Sets), 12 Analytics Charts.
- **Partially Implemented (`PARTIALLY IMPLEMENTED`)**: Move Classification / Brilliant heuristic & PV UI playback, Board custom markup arrows, Coach persona selection, Daily Puzzle calendar archive, Categorized Endgames, Opening Repertoire saving/drilling, Puzzle Rush multi-page/recent review.
- **Missing & Offline-Feasible (`MISSING`)**:
  1. **Live Pre-Move Queueing** (`P0`)
  2. **Coordinate Reflex Trainer** *(Reference: Vision)* (`P1`)
  3. **Solo Chess Capture-Elimination Mode** (`P1`)
  4. **Multi-Factor Brilliant Detection + Interactive PV Follow-Up Stepper** (`P1`)
  5. **User Annotation Arrows & Square Highlights** (`P1`)
  6. **Custom Opening Repertoire Builder (`Room v6`)** (`P1`)
  7. **Selectable Coach Personas + Daily Puzzle Calendar Archive** (`P2`)
  8. **Competitor Stats Comparison + Grouped Endgame Progression** (`P2`)
  9. **Home-Screen Offline Widgets (`AppWidgetProvider`)** (`P3`)

---

## Technical Specifications for Missing / Upgrade Features

### GAP-1: Live Pre-Move Queueing (`P0` · Complexity: `Medium`)
- **What it does**: Queues one intended user move while Stockfish is computing or during its visual delay, immediately playing it once the bot's reply lands if still legal.
- **Interaction & UI**: Player taps/drags own piece during `!isPlayerTurn && gameOverResult == null`; board highlights `premoveFrom` & `premoveTo` in soft amber/violet tint; tapping the queued square or making another click cancels cleanly.
- **Logic & Components**: State variables `queuedPreMove: Triple<Int, Int, Int>?` inside `LiveGameScreen.kt` + render hook `highlightPreMove: Pair<Int, Int>?` in `ChessBoard.kt`. After `applyMove(chosenMove)` for the bot, match `legalMoves` against `(from, to, promo)` and dispatch `applyMove(matched)` + play sound, or clear silently if blocked/king in check.
- **DB & Deps**: None. Zero new dependencies.
- **Testing**: Unit helper `resolvePreMove(pos, from, to, promo)` testing valid recapture execution, invalid blocked pre-move auto-cancel, and pawn promotion preservation.

### GAP-2: Stockfish Crash Recovery & Multi-ABI Resilience (`P0` · Complexity: `Low` runtime guard / `High` multi-ABI build)
- **What it does**: Prevents Stockfish UCI subprocess death from wedging subsequent moves/analysis cleanly (`StockfishEngineManager`), while keeping strict `arm64-v8a` packaging checks until extra ABI binaries are verified.
- **Logic & Components**: Wrap `ensureStarted` + `analyse`/`bestMove` calls inside `try/catch` inside `StockfishEngine.kt`; on `IllegalStateException`/`IOException`, close/nullify `engine = null` and throw or retry cleanly once so the next turn starts a fresh subprocess.
- **Testing**: Unit tests for UCI state & error handling cleanly.

### GAP-3: Coordinate Reflex Trainer (`P1` · Complexity: `Low-Medium`)
- **What it does**: Interactive spatial coordinate reflex sprint (renamed cleanly from "Vision" because it tests algebraic coordinate speed). Player taps queried squares (e.g. `e4`, `f7`) across 4 difficulty tiers (`Visible Coords`, `Hidden Coords`, `Mixed Flip Perspective`, `Blind Pieces`).
- **Interaction & UI**: Minimalist board + prompt pill + streak/accuracy counter + 30s countdown bar (with **Untimed Practice** accessibility switch & `reduceMotion`/High Contrast compatibility) inside `CoordinateReflexScreen.kt`.
- **Logic & Persistence**: `CoordinateReflexEngine.kt` (prompt generator avoiding immediate duplicate squares, tier config, reaction ms tracker); persist `bestReflexScore` in `SettingsDataStore`.
- **Testing**: Deterministic square generation & scoring tests across all 4 tiers.

### GAP-4: Solo Chess (`P1` · Complexity: `High`)
- **What it does**: Classic elimination puzzle where every move must capture an enemy/board piece, each piece has at most `2` moves (`moveCredits` badge `2`/`1`), King cannot be captured, and victory triggers when `1` piece remains.
- **Interaction & UI**: `SoloChessScreen.kt` renders a crisp board with tiny move-credit badges on pieces, capture-only legal destination dots, `Undo`, `Restart Puzzle`, `Hint` (next verified solution move), difficulty filter (`Easy 3-4`, `Medium 5`, `Hard 6`), and win streak tracker.
- **Logic & Verification**: `SoloChessEngine.kt`: deterministic generator (`Random(seed)`) + complete DFS/backtracking `solve(state)` validator guaranteeing EVERY surfaced puzzle has a verified solution down to 1 survivor with zero duplicate trivial boards.
- **DB**: Optional stats counter (`bestSoloChessStreak`) in `SettingsDataStore` (or existing `ProfileEntity` / `challenge_claims`).
- **Testing**: Deterministic fixed-seed unit suite generating 60+ puzzles across all difficulties verifying 100% solver success and capture/max-2-move rule enforcement.

### GAP-5: Multi-Factor Brilliant Detection + Interactive PV Stepper + User Board Arrows (`P1` · Complexity: `Medium`)
- **What it does**:
  1. Replaces simplistic Brilliant threshold in `Review.kt` with 5-factor `BrilliantEvaluator` (material sacrifice + 2-ply recapture check, soundness/forced mate, candidate uniqueness gap `wb - second >= 0.04`, crushing cap `wb < 0.94`, book/endgame exclusion).
  2. Adds an interactive **"Show Follow-Up"** PV step-through control inside `GameReviewScreen` (`AnalysisScreens.kt`) using `Explain.refutation`.
  3. Adds multi-color user arrow (`from -> to`) & square highlight markup inside `ChessBoard.kt` / `AnalysisDashboardScreen`.
- **Testing**: `BrilliantDetectionTest.kt` containing explicit false-positive and false-negative FEN/eval suites!

### GAP-6: Opening Repertoire (`Room v5 → v6`), Coach Personas, Daily Calendar & Competitor Compare (`P1–P2` · Complexity: `Medium-High`)
- **Repertoire (`NightfallDatabase v6`, `MIGRATION_5_6`)**: Add `RepertoireLineEntity` (`tableName = "repertoire_lines"`, FK to `profiles(id)` CASCADE), DAO `RepertoireDao`, and interactive save/drill UI inside `TrainingScreens.kt` & `AnalysisScreens.kt`.
- **Coach Personas (`CoachPersonaCatalog.kt`)**: 5 original coaches modifying `Explain.kt` messaging style & persisted `selectedCoachId` in `SettingsDataStore`.
- **Daily Puzzle Calendar (`PuzzleScreens.kt`)**: Let players pick any date in the past 30 days via a clean calendar grid chip strip using `PuzzleBook.daily(localDate)` cleanly offline.
- **Competitor Compare (`StatsChartsScreen.kt`)**: Side-by-side stat card comparing active player vs any local profile or AI bot using real `GameEntity` & `ProfileEntity` data.
