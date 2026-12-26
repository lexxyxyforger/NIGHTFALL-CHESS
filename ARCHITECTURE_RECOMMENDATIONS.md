# NIGHTFALL CHESS — Architecture & Technical Recommendations

Based on full source inspection of NIGHTFALL CHESS `4.0.0` alongside structural inspection of `Chess v4.10.20`, here are concrete, high-impact architectural recommendations tailored to NIGHTFALL's pure-Kotlin / Compose / Room / Stockfish stack.

---

## 1. Architectural Strengths Observed in NIGHTFALL `4.0.0`
- **No WebView / React Native Hybrid Bloat**: Unlike `com.chess` (which ships Hermes + React Native chunk bundles `assets/events/`, `assets/courses/` alongside legacy XML Views, Ad SDKs, and Rive C++ bindings), NIGHTFALL uses 100% single-engine **Jetpack Compose + Material 3**, keeping startup crisp (`~1.6s` cold launch) and rendering deterministic.
- **Pure-Kotlin Chess Rules (`Chess.kt`, `Variants.kt`)**: Zero native JNI coupling for legal move validation, Chess960 castling, Crazyhouse pockets, or Horde pawn rules—making every rule variant testable in ~15s on the JVM (`52/52` unit tests).
- **Authoritative Offline Persistence**: Room `v5` cleanly isolates per-profile data, protects interrupted matches (`ActiveMatchEntity`), enforces idempotent reward claims (`RewardTransactionEntity` unique `(profileId, txKey)`), and caches analysis without corrupting original match PGNs (`GameAnalysisEntity`).

---

## 2. High-Impact Architectural Recommendations

### 2.1 Avoid Screen God-Composables — Extract Screen-Level UI State Holders
- **Current Observation**: Screens like `LiveGameScreen.kt` (~1,150+ lines), `ProfileStatsScreens.kt` (~850 lines), and `CustomizationCenterScreen.kt` (~800 lines) hold large numbers of local `remember { mutableStateOf(...) }` variables inline alongside Canvas drawing, engine coroutines, and UI scaffold code.
- **Recommendation**: Split complex screens cleanly into:
  1. Immutable UI State + Screen-scoped `ViewModel` or `StateHolder` class (e.g., `LiveGameStateHolder`, `GameReviewViewModel`) owning the coroutine jobs, monotonic clock calculations, and `StockfishEngineManager` calls cleanly outside `@Composable` bodies.
  2. Smaller stateless `@Composable` subcomponents (Board Header, Move Strip, Coach Banner, Action Controls) so recompositions when `whiteClock`/`blackClock` ticks every 100ms only invalidate the `PlayerClockRow` text node—NOT the entire `ChessBoard` or move list!

### 2.2 Isolate Clock Ticks from Heavy Compose Trees
- **Current Observation**: `LiveGameScreen` currently passes `whiteClock` / `blackClock` updating every `100ms` at the top composable scope, which can trigger unnecessary scope checks up to 10×/sec.
- **Recommendation**: Wrap `whiteClock` and `blackClock` in a dedicated `State<Double>` / `StateFlow<Double>` collected *exclusively* inside `PlayerClockRow` (or read via lambda `() -> Double`) so ticking clocks cause **zero recompositions** on `InteractiveBoard` during bot turns or drag gestures.

### 2.3 Stockfish UCI Lifecycle & Crash Recovery Hardening
- **Current Observation**: `StockfishProcess.readUntil` throws `IllegalStateException` if Stockfish exits unexpectedly (`EOF`), which `runCatching` catches silently; however `StockfishEngineManager.engine` retains the dead `StockfishProcess` reference until settings change (`startedThreads == safeThreads`).
- **Recommendation**:
  - Catch `IOException` / `IllegalStateException` inside `StockfishEngineManager` methods (`analyseOnce`, `botMove`, `botMoveCandidates`, `streamAnalysis`) and automatically nullify/restart `engine = null` if `readUntil` fails so Stockfish recovers cleanly on the very next move instead of staying wedged!
  - Bundle multi-ABI `libstockfish.so` builds (`arm64-v8a`, `armeabi-v7a`, `x86_64`) using Android APK ABI splits (`splits { abi { isEnable = true ... } }`) so APK size stays ~68 MB per device while supporting every emulator & Android device cleanly.

### 2.4 Upgrade `EvalGraph` & Move Analysis Concurrency
- **Current Observation**: `GameReviewScreen` evaluates positions sequentially one ply at a time (`for (pos in positions)`). Calling `stockfish.analyseOnce` without `ucinewgame` between distant games works cleanly, while depth 14 across an 80-ply game takes noticeable wait time.
- **Recommendation**:
  - Skip full Stockfish search on known **Opening Book (`OpeningBook.lookup`) plies** when exact transposition depth matches (instant book classification) or evaluate deeper only after book exit—cutting average review time by 20–30%!
  - Wire a structured `CoroutineDispatcher` job cancellation (`ReviewJob`) inside a dedicated `GameReviewViewModel` so navigating away or tapping Cancel aborts `analyseOnce` instantaneously via `stockfish.stopCurrent()`.

### 2.5 True SQLite Migration & End-to-End Integration Testing
- **Current Observation**: Currently all `52` tests run purely on the JVM with `isReturnDefaultValues = true`. None execute real Android `SQLiteOpenHelper` upgrades (`v1 → v2 → v3 → v4 → v5`) or Compose semantics tests.
- **Recommendation**:
  - Add `androidx.room:room-testing` to `androidTestImplementation` + `MigrationTestHelper` asserting zero schema mismatches across `1..5` (and future `5..6` for `RepertoireLineEntity`).
  - Add focused Compose UI instrumentation tests (`createComposeRule()`) verifying: illegal move rejection on board tap, Clock tick accuracy without crash, Ranked Queue launch, Reward double-claim lock, and Airplane Mode offline launch.

### 2.6 Add Gradle Wrapper & Modular Domain Boundaries
- **Build Hygiene**: Generate standard `gradlew` / `gradle-wrapper.jar` (`Gradle 9.1.0`) in `nightfall-chess/` so CI workflows (GitHub Actions JVM test + lint + APK build checks) run reproducibly without global Gradle setup.
- **Domain Purity**: Keep `core/` completely free of `android.*` imports (currently `core/` is nearly pure Kotlin!) so chess rules, `Classifier`, `Explain`, `EloCalculator`, `LeagueEngine`, `MatchmakingEngine`, `DailyRewardEngine`, and `SeasonalEventsEngine` remain fast to test on any JVM.
