# NIGHTFALL CHESS — Execution Implementation Plan (P0 → P2 Verified Batches)

Following **PHASE 4 & PHASE 5** strict incremental rules, implementation proceeds in **4 small, independently compiled and tested batches**:

---

### Batch 1 (`P0`): Live Pre-Moves & Stockfish Recovery + `CoordinateReflexScreen`
1. `StockfishEngine.kt`: Harden `StockfishEngineManager` against `EOF`/`IllegalStateException`/`IOException` by resetting wedged subprocess handles cleanly on failure.
2. `ChessBoard.kt` & `LiveGameScreen.kt`: Implement `queuedPreMove` highlight + legal auto-execution upon bot turn completion (plus clean `premove` helper extracted into `core/chess/` or `ui/` for unit testing).
3. `CoordinateReflexEngine.kt` & `CoordinateReflexScreen.kt`: Build 4-tier spatial reflex drill + Accessibility options (Untimed Practice, High Contrast, Large Typography, TalkBack content descriptions) + `SettingsDataStore.bestReflexScore`.
4. **Navigation**: Wire Coordinate Reflex cleanly in `NightfallNav.kt`, `TrainHubScreen.kt`, and `HomeDashboardScreen.kt`.
5. **QA Gate 1**: Add JVM tests (`PreMove & CoordinateReflex`), compile, and pass `testDebugUnitTest`.

---

### Batch 2 (`P1`): Verified `Solo Chess` Puzzle Mode
1. `core/training/SoloChessEngine.kt`: Complete capture-only rules (`max 2 moves/piece`, king preservation, `1` remaining piece victory), deterministic `Random(seed)` puzzle builder, and exhaustive backtracking `solve(board)` verifier + deduplication.
2. `ui/screens/puzzles/SoloChessScreen.kt`: Nightfall dark/violet interactive elimination board showing move-credit pips (`2`/`1`), legal capture dots, Undo, Hint (verified solver step), Restart, and Streak tracking (`SettingsDataStore.bestSoloChessSolved`).
3. **Navigation**: Expose cleanly in `PuzzleScreens.kt` (Puzzle Hub), `TrainHubScreen.kt`, and `NightfallNav.kt`.
4. **QA Gate 2**: Deterministic fixed-seed solver tests in `SoloChessTest.kt`, compile, run full `testDebugUnitTest`.

---

### Batch 3 (`P1`): Multi-Factor Brilliant Evaluator, Interactive PV Stepper & User Board Markup
1. `core/review/Review.kt`: Implement 5-factor `BrilliantEvaluator` (material sacrifice + 2-ply tactical recapture compensation check, soundness/forced mate, uniqueness gap, non-crushing position guard `wb < 0.94`, book/trivial exclusion).
2. `ui/board/ChessBoard.kt`: Add optional `annotationArrows: List<Pair<Move, Color>>` & `annotationSquares: Map<Int, Color>` rendering cleanly without breaking existing call sites.
3. `ui/screens/analysis/AnalysisScreens.kt`: Add interactive **"Show Best Line"** PV step-through inside `GameReviewScreen` (`Explain.refutation`), plus **Annotate Arrows/Squares** tool inside `AnalysisDashboardScreen`.
4. **QA Gate 3**: Write `BrilliantDetectionTest.kt` (false-positive + false-negative fixtures) & verify `testDebugUnitTest`.

---

### Batch 4 (`P1–P2`): Coach Personas, Daily Puzzle Calendar, Competitor Compare & Opening Repertoire (`Room v6`)
1. `NightfallEntities.kt`, `NightfallDao.kt`, `NightfallDatabase.kt`: Bump schema `v5 → v6` cleanly with **`MIGRATION_5_6`** creating `repertoire_lines` (`RepertoireLineEntity`), preserving all `v5` tables (`profiles`, `games`, `active_matches`, `reward_transactions`, `game_analyses`, etc.).
2. `core/review/CoachPersonaCatalog.kt` & `SettingsDataStore.kt`: 5 selectable offline Coach personas shaping `Explain.coachAdvice` & casual live hints.
3. `ui/screens/puzzles/PuzzleScreens.kt`: Add 30-day **Daily Puzzle Archive Calendar** strip (`PuzzleBook.daily(date)`).
4. `ui/screens/profile/StatsChartsScreen.kt`: Add **Competitor Compare** section diffing active player against any local profile or AI bot from real `games` + rating data.
5. `ui/screens/training/TrainingScreens.kt` & `AnalysisScreens.kt`: Wire "Save to Repertoire" + interactive **My Repertoire Drill** backed by `repertoire_lines`.
6. **Final QA Gate (Phase 6)**: Run full `gradle --no-daemon --max-workers=2 testDebugUnitTest lintDebug assembleDebug assembleRelease`, update `IMPLEMENTATION_CHANGELOG.md`, verify `aapt2 dump permissions` (0 network permissions), and test in-place install (`adb install -r`) on `JZMFHYPJNBBUEUGQ`.
