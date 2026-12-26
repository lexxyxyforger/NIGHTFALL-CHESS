# Architecture Overview — NIGHTFALL CHESS 4.0.0

NIGHTFALL CHESS is a modular, single-module Android application written in **Kotlin 2.2.10** with **Jetpack Compose + Material 3**, following an offline-first **MVVM + Repository** architecture.

---

## 1. High-Level Layers

```
UI Layer (Jetpack Compose + Material 3)
  ├── ui/navigation/NightfallNav.kt        (Drawer + bottom bar + route graph)
  ├── ui/NightfallViewModel.kt             (Centralized state & intents)
  ├── ui/screens/*                         (Home, Play, Live, Ranked, Events, Pass, Profile, Puzzles, Learn, Train, Analysis, Settings, UpdateCenter)
  ├── ui/board/ChessBoard.kt               (Interactive board, animations, highlights, drag/tap)
  ├── ui/audio/SoundPlayer.kt              (Move/capture/check sound effects)
  ├── ui/notifications/                    (Update notification manager)
  └── ui/theme/*                           (Adaptive colors, typography, 28+ board themes, 14 piece sets)

Domain / Core Layer (Pure Kotlin where possible)
  ├── core/chess/                          (Rules, FEN, PGN, move validation)
  ├── core/rating/                         (Elo calculation & 20-tier league definitions)
  ├── core/review/                         (Review.kt, Explain.kt — move classification & coaching)
  ├── core/events/                         (SeasonManager, ChessPassCatalog, EventEngine, Inventory, Leaderboard)
  ├── core/training/                       (Solo Chess, Coordinate Reflex, drills)
  ├── core/customization/                  (Banners, avatars, presets)
  ├── core/analytics/                      (Stats aggregation)
  ├── core/settings/                       (Searchable 15-category settings model)
  └── core/update/                         (GitHub release parsing, version comparison, manifest schema)

Engine Layer
  ├── engine/StockfishEngine.kt            (Local UCI process bridge to libstockfish.so)
  ├── engine/BotCatalog.kt                 (Bot definitions & strengths)
  ├── engine/AnimeBotPack.kt               (Anime-inspired opponent packs)
  ├── engine/BotPersonalityEngine.kt       (Opening/style weighting)
  ├── engine/BotDialogueEngine.kt          (Contextual bot lines)
  └── engine/MatchmakingEngine.kt          (Offline calibrated Elo matchmaking)

Data & Persistence Layer
  ├── data/local/db/NightfallDatabase.kt   (Room v7 — 27 tables, migrations 1→7)
  ├── data/local/db/NightfallDao.kt
  ├── data/local/db/NightfallEntities.kt
  ├── data/local/prefs/SettingsDataStore.kt (Preferences DataStore)
  ├── data/repository/NightfallRepository.kt
  └── data/update/                         (Optional GitHub Releases HTTP client & state)

Background & DI
  ├── di/AppContainer.kt                   (Manual constructor dependency container)
  └── work/UpdateWorker.kt                 (WorkManager periodic online update checks)
```

---

## 2. Database Schema (Room `v7`)

Exported schemas live in `app/schemas/com.nightfall.chess.data.local.db.NightfallDatabase/` (`2.json` through `7.json`). Version `7` contains **27 tables**:

- **Core Profile & Ratings**: `profiles`, `rating_history`, `rank_history`, `reward_transactions`, `achievements`
- **Matches & Analysis**: `games`, `active_matches`, `game_analyses`
- **Training & Tournaments**: `puzzle_attempts`, `custom_puzzles`, `endgame_completions`, `lesson_completions`, `repertoire_lines`, `tournaments`, `challenge_claims`
- **PHANTOM ASCENSION Season & Pass (`v7`)**: `seasons`, `events`, `event_progress`, `event_objectives`, `event_rewards`, `chess_passes`, `pass_tiers`, `pass_rewards`, `player_rewards`, `daily_challenges`, `weekly_challenges`, `event_leaderboard`

---

## 3. Native Engine Integration

- **Binary**: `app/src/main/jniLibs/arm64-v8a/libstockfish.so` (Stockfish 17.1, GPL-3.0).
- **Packaging**: `jniLibs.useLegacyPackaging = true` so the executable is extracted cleanly for `ProcessBuilder` UCI communication.
- **Pre-build Guard**: `app/build.gradle.kts` fails early in `preBuild` if `libstockfish.so` is missing.
- **ABI Scope**: Currently restricted to `arm64-v8a` only.

---

## 4. Offline-First & Optional Network Boundary

- **Core App**: Zero network calls required for gameplay, bots, puzzles, lessons, openings, analysis, ranked progression, events, Chess Pass, or settings.
- **Optional Update Check**: Isolated inside `core/update/`, `data/update/`, and `work/UpdateWorker.kt`. Only queries GitHub Releases API when connectivity exists and never blocks or degrades offline operation.

---

## 5. Key Dependencies (`gradle/libs.versions.toml`)

| Library | Version | Purpose |
|---|---|---|
| AGP | `9.0.1` | Android Gradle Plugin |
| Kotlin | `2.2.10` | Language & Compose compiler plugin |
| KSP | `2.2.10-2.0.2` | Room code generation & schema export |
| Compose BOM | `2025.02.00` | UI, Material 3, icons |
| Navigation Compose | `2.8.9` | Screen routing |
| Room | `2.7.1` | Local SQLite persistence (`v7`) |
| DataStore Preferences | `1.1.3` | Settings persistence |
| WorkManager | `2.10.0` | Background update check scheduling |
| Kotlin Coroutines | `1.9.0` | Async engine/DB/UI flows |
| JUnit | `4.13.2` | JVM unit tests |
