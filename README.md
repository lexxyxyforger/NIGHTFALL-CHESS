<div align="center">

<img src="app/src/main/res/drawable-nodpi/nf_crest_ultimate.webp" alt="NIGHTFALL CHESS Crest" width="120" />

# NIGHTFALL CHESS

### *"Your Chess. Your Rules."*

**A complete, 100% offline Android chess platform powered by Stockfish 17.1, Jetpack Compose, and Material 3.**

[![Platform](https://img.shields.io/badge/Android-API%2026%2B%20(Target%2035)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](#technology-stack)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](#technology-stack)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202025.02-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](#technology-stack)
[![Engine](https://img.shields.io/badge/Stockfish-17.1%20arm64--v8a-8B5CF6?style=for-the-badge)](#chess-engine)
[![Offline](https://img.shields.io/badge/Offline-Zero%20Network%20Permissions-10B981?style=for-the-badge)](#about-the-project)
[![License](https://img.shields.io/badge/License-GPL--3.0-F59E0B?style=for-the-badge)](LICENSE)

*Version `3.0.0` (`versionCode = 3`) · Package ID: `com.nightfall.chess`*

[About](#about-the-project) · [Features](#features) · [Architecture](#project-architecture) · [Build & Install](#installation) · [Roadmap](#development-roadmap) · [Known Limitations](#known-issues-and-limitations) · [License](#license)

</div>

---

## Visual Identity & Screenshots

### Brand Artwork Assets (Bundled Offline)

The assets below are committed `512×512` WebP illustrations stored directly in `app/src/main/res/drawable-nodpi/` and indexed in [`app/src/main/assets/asset_manifest.json`](app/src/main/assets/asset_manifest.json):

<table>
  <tr>
    <td align="center" width="33%">
      <img src="app/src/main/res/drawable-nodpi/nf_hero_strategist.webp" alt="Nightfall Strategist Hero Portrait" width="180" /><br />
      <sub><b>Nightfall Strategist</b><br /><code>nf_hero_strategist.webp</code></sub>
    </td>
    <td align="center" width="33%">
      <img src="app/src/main/res/drawable-nodpi/nf_crest_ultimate.webp" alt="Nightfall Ultimate Edition Crest" width="180" /><br />
      <sub><b>Ultimate Edition Crest</b><br /><code>nf_crest_ultimate.webp</code></sub>
    </td>
    <td align="center" width="33%">
      <img src="app/src/main/res/drawable-nodpi/nf_emblem_badge.webp" alt="Nightfall Geometric Knight Emblem" width="180" /><br />
      <sub><b>Geometric Knight Emblem</b><br /><code>nf_emblem_badge.webp</code></sub>
    </td>
  </tr>
</table>

### Device Screenshots *(Capture Needed)*

No runtime device screenshots are currently committed to the repository. Contributors capturing UI screenshots on an unlocked Android device can place them under `docs/screenshots/` for the following primary views:

| Target Screen | Route / File Reference | Status |
|---|---|---|
| Home Dashboard & Quick Play | `HomeDashboardScreen.kt` | Needs capture |
| Live Chessboard (Clock, Eval, Dialogue) | `LiveGameScreen.kt` | Needs capture |
| Ranked Arena (20-Tier League & 24h Pool) | `RankedHubScreen.kt` | Needs capture |
| Animated Offline Matchmaking | `MatchmakingScreen.kt` | Needs capture |
| Seasonal Events (Christmas 2026 / NY 2027) | `EventsScreen.kt` | Needs capture |
| Post-Match Game Review & Multi-PV Analysis | `AnalysisScreens.kt` | Needs capture |
| 5-Section Player Profile & Offline Leaderboard | `ProfileStatsScreens.kt` | Needs capture |

---

## About the Project

**NIGHTFALL CHESS** is an independent, **offline-first** Android chess platform derived conceptually and under GPL-3.0 open-source compliance from [SonderChess](https://github.com/Verisonder/SonderChess).

Every feature—from Stockfish 17.1 game review, 46,345 tactical puzzles, 9 chess variants, and 109 AI personalities to the 20-tier Ranked League, 24-hour opponent rotation, and Seasonal Events—is free and runs **entirely on the user's device**:

- **Zero Network Permissions**: Declares only `com.nightfall.chess.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` in [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml) (`INTERNET` is absent).
- **Zero Accounts or Paywalls**: No external logins, no Chess.com API dependency, no cloud backend, no ads, and no locked tiers.
- **Persistent Local Data**: All profiles, ELO histories, saved PGNs, puzzle attempts, achievements, coins, and customization presets live locally in **Room SQLite v4** (`MIGRATION_1_2` → `MIGRATION_3_4`) and **Preferences DataStore**.

---

## Features

> **Status Legend**: `Implemented` (present & wired in source) · `In Progress` (actively expanding/polishing) · `Planned` (on future roadmap) · `Out of Scope` (intentionally excluded by offline design)

<details>
<summary><b>♟️ Chess Gameplay, Variants & Board UX — Implemented</b></summary>

| Feature | Status | Details |
|---|---|---|
| **Standard Chess Rules** | Implemented | Legal move validation, castling, en passant, promotion (auto-queen option), threefold/Zobrist repetition, 50-move rule, insufficient material, resignation, rematch (`Chess.kt`) |
| **9 Playable Chess Variants** | Implemented | Standard, **Chess960** (full non-standard rook castling), **King of the Hill**, **Three-Check**, **Atomic Chess**, **Giveaway (Antichess)**, **Crazyhouse** (live capture pockets, pawn drop rules, promoted-piece reversion, `X@sq` notation), **Horde** (36-pawn kingless White setup + extinction rules), **Blindfold Practice** (hidden pieces + 2s peek) (`Variants.kt`) |
| **4 Material Odds Presets** | Implemented | Pawn, Knight, Rook, Queen odds + Custom FEN position launch (`Chess.kt`, `FenEditorDialog.kt`) |
| **Time Controls & Chess Clocks** | Implemented | Bullet (`1+0`, `1+1`, `2+1`), Blitz (`3+0`, `3+2`, `5+0`, `5+3`), Rapid (`10+0`, `10+5`, `15+10`), Classical (`30+0`, `30+20`), custom base/increment/delay + Pass & Play (`EloCalculator.kt`, `Game.kt`) |
| **Tactile Board UX** | Implemented | Immediate legal move execution (no confirmation prompt by default), drag-and-drop & tap-to-move, smooth `190ms` piece animation (`Configurable`), last-move & check highlights, post-match PGN viewer & auto-replay (`ChessBoard.kt`, `LiveGameScreen.kt`) |

</details>

<details>
<summary><b>🤖 Chess Engine & AI Bot Opponents — Implemented</b></summary>

| Feature | Status | Details |
|---|---|---|
| **Bundled Stockfish 17.1 UCI Engine** | Implemented | Pre-packaged native executable (`app/src/main/jniLibs/arm64-v8a/libstockfish.so`, 79,987,928 bytes), serialized non-blocking coroutine UCI communication, Multi-PV analysis, configurable threads/hash/depth (`StockfishEngine.kt`) |
| **109 Built-In AI Opponents** | Implemented | **27 Nightfall Originals**, **10 Pro-Style Archetypes** (`Kenji Blitz`, `Anatoly Vane`, `Clara Trickster`, etc.), **72 Original Anime Pack Opponents** (`Starlight Vanguard`, `Crimson Blades`, `Mythic Echoes`), plus **Shadow Mirror**, Custom Elo dial (`300–3200`), and Local JSON bot import (`BotCatalog.kt`, `AnimeBotPack.kt`) |
| **Natural Move Cadence & Dialogue** | Implemented | Configurable `botDelayMs` (default `750ms`) separated from engine calculation via `BotTiming`, plus event-driven `BotDialogueEngine` (blunders, sacrifices, checks, comebacks) with anti-repeat memory & settings opt-out toggle |
| **Live Play Coach & Eval Bar** | Implemented | Optional real-time move hints, blunder alerts, threat arrows, and animated vertical evaluation bar (`LiveGameScreen.kt`, `EvalBar.kt`) |

</details>

<details>
<summary><b>🏆 Ranked Progression, Matchmaking, Challenges & Seasonal Events — Implemented</b></summary>

| Feature | Status | Details |
|---|---|---|
| **20-Tier Competitive League Ladder** | Implemented | Sequential divisions from **Bronze III** (`0` Elo) through **Grandmaster** (`2600` Elo) to **Legendary** (`2800` Elo), with non-skipping promotion/demotion detection, post-match celebration overlays, XP & Coin milestone rewards (`LeagueEngine.kt`, `RankedHubScreen.kt`) |
| **Real Elo Rating Engine** | Implemented | Expected-score formula per time category (`Bullet`, `Blitz`, `Rapid`, `Classical`, `Puzzle`, `Training`, `Variant`), provisional K=40 / K=24 / K=16 scaling, no silent loss protection, plus anti-repeat match damping (`EloCalculator.kt`) |
| **Offline Matchmaking & 24h Rotation** | Implemented | Animated full-screen matchmaking search (`MatchmakingScreen.kt`) scanning a deterministic 6-opponent daily pool calibrated around player Elo (`MatchmakingEngine.kt`) with local-midnight reset countdown |
| **Separate Offline Leaderboard** | Implemented | Dedicated `LocalLeaderboardScreen` comparing on-device profiles and local/rotated AI challengers across `Global Offline`, `Rapid`, `Blitz`, `Bullet`, `Classical`, `Win Rate`, `Player Level`, and `Most Wins`, with Rank #1 crown card |
| **Daily Tasks, Coins & Mystery Chest** | Implemented | 5 daily activity tasks driven by real game/puzzle counts, daily randomized Mystery Reward chest (EXP, Coins, Banner/Avatar showcases), Player Level progression separated from Elo, and monotonic `trustedEpochDay` anti-clock-rollback guard (`DailyRewardEngine.kt`) |
| **Christmas 2026 & New Year 2027 Events** | Implemented | Dual seasonal tabs with custom particle visuals, mission trackers, seasonal cosmetics (`christmas_frost`, `newyear_gold`, `event_xmas_2026`, `event_ny_2027`, `event_winter_elf`, `event_gilded_2027`), live countdown strictly expiring **Jan 4, 2027 23:59:59 local time**, and read-only archived post-deadline state (`SeasonalEventsEngine.kt`, `EventsScreen.kt`) |

</details>

<details>
<summary><b>📊 Game Review, Puzzles, Training & 12-Chart Analytics — Implemented</b></summary>

| Feature | Status | Details |
|---|---|---|
| **Automatic Stockfish Game Review** | Implemented | Accuracy score calculation, 11 move classifications (`Brilliant`, `Great`, `Best`, `Excellent`, `Good`, `Book`, `Inaccuracy`, `Mistake`, `Blunder`, `Missed Win`, `Forced`), evaluation graph, critical moments, natural-language explanations (`Review.kt`, `Explain.kt`) |
| **46,345 Offline Tactics Puzzles** | Implemented | Gzipped Lichess CC0 dataset (`puzzles.dat`) with Rated Elo, Daily Puzzle, Rush, Survival, Streak, **Puzzle Battle vs Bot**, **Puzzle Marathon**, 15 theme filters, Missed Puzzle review, Custom Puzzle creator, and Performance Report (`Puzzles.kt`, `PuzzleScreens.kt`) |
| **Learn, Openings & Training Studios** | Implemented | 10 structured lessons, **7,981** CC0 ECO opening lines (`openings.tsv`), Personal Opening Move Tree, interactive **Opening Trap Trainer** (`OpeningTrapCatalog`), 11 Endgame Drills, Calculation & Visualization trainers, Master Games **Guess the Move** (`TrainingScreens.kt`, `LearnHubScreens.kt`) |
| **12 Interactive Analytics Charts** | Implemented | `StatsAnalytics` across `7d`, `30d`, `90d`, `1 Year`, `All Time`, and `Custom` ranges with 1-tap plain-text clipboard report export (`StatsChartsScreen.kt`) |
| **6-Format Local AI Tournaments** | Implemented | Swiss, Round-Robin, Knockout, Arena, Bot Championship, and Custom AI Lineup (`TournamentEngine.kt`, `TournamentScreen.kt`) |

</details>

<details>
<summary><b>🎨 Player Profile, PGN History & Customization — Implemented</b></summary>

| Feature | Status | Details |
|---|---|---|
| **Clean 5-Section Profile** | Implemented | Player Header, Competitive Status (20-tier League & category Elo), Player Statistics, Achievements Showcase (`21` badges), and Customization shortcut + multi-profile device switching (`ProfileStatsScreens.kt`) |
| **110 Banners & 122 Avatars + Custom Art** | Implemented | `110` procedural Canvas banners (`ProfileBannerCatalog` across 11 themes + seasonal exclusives), `122` procedural portraits (`AvatarCatalog`), custom local photo picker with `LruCache` sampling, frames, badges, and animated emoji reactions (`CustomizationCenterScreen.kt`) |
| **Boards, Themes & Accessibility** | Implemented | `27` board presets + custom hex pickers, `7` piece sets (`Neo`, `Warm`, `Classic`, `Chessnut`, `Merida`, `Mono`, `Spatial`) + `6` anime piece overlays, `5` synthesized OGG sound packs, Light/Dark/System themes, High Contrast, Colorblind Board, Large Text, Reduced Motion (`BoardThemes.kt`, `SettingsScreens.kt`) |
| **Nightfall Experience Center (Free)** | Implemented | One-tap **Nightfall Plus**, **Nightfall Pro**, and **Nightfall Elite** board/engine/theme configuration presets unlocked locally at zero cost (`ExperienceCenterScreen.kt`) |
| **PGN Import/Export & Backup** | Implemented | Android `SEND`/`VIEW` PGN intake intents, searchable game archive, multi-game PGN import/export, FEN editor, and versioned JSON backup/restore (`HistoryPgnScreens.kt`, `BackupManager.kt`) |

</details>

| Future / Non-Goals | Status | Scope Clarification |
|---|---|---|
| **Online Human Multiplayer / Cloud Accounts** | Out of Scope | Permanently excluded; all matchmaking, leaderboards, and profiles operate offline on-device |
| **Gradle Wrapper (`gradlew`) Scripts** | Planned | Project currently builds with local Gradle `9.1.0`; adding wrapper scripts will simplify CI/CLI onboarding |
| **Instrumented Compose UI Tests (`androidTest`)** | Planned | Automated coverage currently consists of 48 JVM unit tests + manual cold-launch ADB verification |
| **Multi-ABI Stockfish Packaging (`x86_64` / `armeabi-v7a`)** | Planned | Currently bundles `arm64-v8a` native binary only |

---

## Technology Stack

Verified directly against [`gradle/libs.versions.toml`](gradle/libs.versions.toml) and [`app/build.gradle.kts`](app/build.gradle.kts):

| Layer | Technology | Verified Version / Details |
|---|---|---|
| **Language** | Kotlin | `2.2.10` (`kotlin-compose` plugin + KSP `2.2.10-2.0.2`) |
| **Android SDK & Build** | Android Gradle Plugin / Gradle | AGP `9.0.1`, Gradle `9.1.0`, `compileSdk = 35`, `minSdk = 26`, `targetSdk = 35`, Java `17` |
| **UI Toolkit** | Jetpack Compose + Material 3 | Compose BOM `2025.02.00`, `material-icons-extended`, custom `Canvas` board & artwork |
| **Navigation** | Navigation Compose | `2.8.9` (`NightfallNav.kt`) |
| **Architecture & Async** | MVVM + StateFlow + Coroutines | `NightfallViewModel`, `AppContainer` manual DI, `kotlinx-coroutines-android` `1.9.0` |
| **Local Database** | Room SQLite | `2.7.1` (`NightfallDatabase` schema `v4` with exported JSON schemas `2.json`–`4.json`) |
| **Preferences** | Preferences DataStore | `1.1.3` (`SettingsDataStore`) |
| **Chess Engine** | Stockfish (Native Binary) | Stockfish `17.1` for `arm64-v8a` (`libstockfish.so`, UCI over `ProcessBuilder`) |
| **Testing** | JUnit 4 | `4.13.2` (9 JVM test suites, 48 unit test cases) |

---

## Project Architecture

NIGHTFALL CHESS uses an offline-first layered architecture centered around `AppContainer`, `NightfallRepository`, and Room v4 persistence:

```mermaid
flowchart TD
    UI["Jetpack Compose Screens & Custom Canvas UI"] --> VM["NightfallViewModel (StateFlow + SharedFlow Events)"]
    VM --> REPO["NightfallRepository (Single Source of Truth)"]
    REPO --> DB["Room SQLite v4 (NightfallDatabase + 11 Entities)"]
    REPO --> DS["Preferences DataStore (Settings & Monotonic Clock Guard)"]
    REPO --> CORES["Core Domain Engines (Chess/Variants, EloCalculator, LeagueEngine, MatchmakingEngine, DailyRewardEngine, SeasonalEventsEngine)"]
    VM --> SF["StockfishEngine (UCI Process / arm64-v8a libstockfish.so)"]
    REPO --> ANALYZER["Review / Explain / StatsAnalytics / Puzzles / OpeningBook"]
```

### Directory Structure

```text
nightfall-chess/
├── app/
│   ├── build.gradle.kts                       # Android app config (com.nightfall.chess, v3.0.0, code 3, R8 release)
│   ├── schemas/...NightfallDatabase/          # Room exported schemas: 2.json, 3.json, 4.json
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml            # Zero network permissions; PGN VIEW/SEND intent filters
│       │   ├── assets/
│       │   │   ├── asset_manifest.json        # Bundled WebP artwork index
│       │   │   ├── openings.tsv               # 7,981 Lichess CC0 ECO opening lines
│       │   │   └── puzzles.dat                # 46,345 Lichess CC0 gzipped tactical puzzles
│       │   ├── jniLibs/arm64-v8a/
│       │   │   └── libstockfish.so            # Native Stockfish 17.1 executable (79,987,928 bytes)
│       │   ├── res/
│       │   │   ├── drawable/ & drawable-nodpi/ # Neo XML vectors, 6 PNG piece sets, 3 original WebP artworks
│       │   │   ├── font/                      # Montserrat & Roboto TTF families (SIL OFL 1.1)
│       │   │   └── raw/                       # 35 synthesized OGG sound effects across 5 themes
│       │   └── java/com/nightfall/chess/
│       │       ├── MainActivity.kt & NightfallApp.kt
│       │       ├── di/AppContainer.kt
│       │       ├── core/chess/                # Chess.kt, Game.kt, Variants.kt
│       │       ├── core/customization/        # AvatarCatalog, ProfileBannerCatalog, CustomizationCatalog, EmojiCatalog
│       │       ├── core/events/               # SeasonalEventsEngine.kt (Christmas 2026 & NY 2027)
│       │       ├── core/rating/               # EloCalculator, LeagueEngine, RankEngine, AchievementEngine, DailyRewardEngine, TournamentEngine
│       │       ├── core/review/               # Review.kt, Explain.kt
│       │       ├── core/training/             # Puzzles, OpeningTrapCatalog, LessonCatalog, EndgameDrills, MasterGames, ExtraTrainers
│       │       ├── core/analytics/            # StatsAnalytics.kt
│       │       ├── data/local/                # Room database, DAOs, Entities, SettingsDataStore, BackupManager
│       │       ├── data/repository/           # NightfallRepository, EvalSerializer, TournamentSerializer
│       │       ├── engine/                    # StockfishEngine, BotCatalog, AnimeBotPack, BotDialogueEngine, MatchmakingEngine
│       │       └── ui/                        # Theme/Canvas art, Board, Navigation, & 16 modular Screen packages
│       └── test/java/com/nightfall/chess/     # 9 JVM test suites (48 unit tests)
├── gradle/libs.versions.toml                  # Version catalog (AGP 9.0.1, Kotlin 2.2.10, Compose 2025.02.00, Room 2.7.1)
├── licenses/                                  # CC0-chess-openings.txt, OFL-Montserrat.txt, OFL-Roboto.txt
├── LICENSE                                    # GNU GPL-3.0 full text
├── NOTICE                                     # Copyright & component provenance notice
└── THIRD_PARTY_NOTICES.md                     # Bundled library, engine & dataset licensing inventory
```

---

## Installation

### Prerequisites
- **JDK**: Java 17 (required for `compileOptions` / Kotlin Gradle toolchain)
- **Android SDK**: Android SDK Platform 35 (`compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`)
- **Gradle**: Gradle `9.1.0` on `PATH` *(Note: `gradlew` wrapper scripts are not currently committed in `nightfall-chess/`)*
- **Target Device**: Physical `arm64-v8a` Android device (Android 8.0+ / API 26+) or emulator with ARM64 ABI support for Stockfish 17.1

### Setup Steps
1. Clone the repository and open the `nightfall-chess/` module directory:
   ```bash
   git clone https://github.com/lexxxyyforger/NIGHTFALL-CHESS.git
   cd NIGHTFALL-CHESS
   ```
   *(If working from the combined workspace, open `/home/nightfall/Documents/SonderChess/nightfall-chess` in Android Studio.)*
2. Configure `local.properties` inside the project root so Gradle locates your Android SDK:
   ```properties
   sdk.dir=/path/to/Android/Sdk
   ```
3. Confirm Stockfish 17.1 is present at `app/src/main/jniLibs/arm64-v8a/libstockfish.so` (verified by `app/build.gradle.kts` `preBuild` check).

---

## Build Instructions

Run all Gradle commands from the Android project root (`nightfall-chess/`) with `--max-workers=2` to fit within `org.gradle.jvmargs=-Xmx2048m`:

### Run JVM Unit Tests (48 Tests Across 9 Suites)
```bash
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 gradle --no-daemon --max-workers=2 testDebugUnitTest
```

### Run Lint & Build Debug APK
```bash
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 gradle --no-daemon --max-workers=2 lintDebug assembleDebug
```
- **Debug APK Output**: `app/build/outputs/apk/debug/app-debug.apk`

### Build Minified Release APK
```bash
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 gradle --no-daemon --max-workers=2 assembleRelease
```
- **Release APK Output**: `app/build/outputs/apk/release/app-release.apk`
  - Latest verified v3.0.0 build: `68 MB`, R8 + resource shrinking enabled
  - SHA-256: `394c42547207495f254bcc20409fe6643fb44c48c807fd07d156e5d415ae6133`

#### Optional Production Signing
When keystore environment variables are unset, `app/build.gradle.kts` falls back to the Android debug keystore for local device builds. For signed distribution releases, export:
```bash
export RELEASE_STORE_FILE=/path/to/nightfall-release.jks
export RELEASE_STORE_PASSWORD=your_store_password
export RELEASE_KEY_ALIAS=nightfall_release
export RELEASE_KEY_PASSWORD=your_key_password
```

### Install / Upgrade on Device via ADB (Preserves User Data)
Always use `-r` to perform an in-place upgrade without clearing existing Room v4 profiles and match history:
```bash
adb install -r app/build/outputs/apk/release/app-release.apk
adb shell dumpsys package com.nightfall.chess | grep -E "versionCode|versionName"
adb shell am start -W -S -n com.nightfall.chess/.MainActivity
```

### Latest Verified QA Snapshot
- **Unit Tests**: `48/48` passed (`ChessPlatformSuiteTest`, `CoreChessTest`, `CorePlatformLogicTest`, `MasterPlatformTest`, `RankedEcosystemTest`, `RatingAndAchievementsTest`, `ReviewAndPuzzlesTest`, `UltimateEditionTest`, `VariantsAndOddsTest`)
- **Static Checks**: `lintDebug` and `lintVitalRelease` exited `0`
- **Device Verification (`JZMFHYPJNBBUEUGQ`, `arm64-v8a`)**: In-place install succeeded (`versionCode=3`, `versionName=3.0.0`), cold launch succeeded (`Status: ok`, `TotalTime: 2698 ms`, PID `12088`), zero `AndroidRuntime:E` crash entries, and `aapt2 dump permissions` confirmed zero `INTERNET` permissions.

---

## Development Roadmap

### Completed (`v1.0.0` → `v3.0.0 Ultimate Edition`)
- **Core Engine & Persistence**: Complete offline decoupling from external accounts/backends, Room v4 schema (`MIGRATION_1_2`–`MIGRATION_3_4`), DataStore settings, and Stockfish 17.1 UCI management.
- **Chess Rules & 9 Variants**: Standard, Chess960, KotH, Three-Check, Atomic, Giveaway, Crazyhouse (live pocket & drops), Horde (36-pawn asymmetric board), Blindfold Practice, plus 4 Material Odds presets.
- **109 Offline Bots & AI Personality**: Nightfall Originals, Pro Archetypes, Original Anime Collection, Shadow Mirror, Custom Elo dial, JSON bot import, configurable `BotTiming`, and `BotDialogueEngine`.
- **Ranked Ecosystem & Live Events**: 20-tier `LeagueEngine`, calibrated `MatchmakingEngine` with 24h opponent pool rotation, separate multi-category `LocalLeaderboardScreen`, Daily Activity Tasks + Mystery Chest with clock-rollback guard, and Christmas Festival 2026 / New Year 2027 events (`Jan 4, 2027 23:59:59` cutoff).
- **Training, Review & Visual Identity**: Automatic Stockfish Game Review, 46,345 Lichess puzzles (+ Battle vs Bot & Marathon), 7,981 ECO openings + Trap Trainer, 12 Analytics Charts + export, 110 procedural banners, 122 procedural portraits, custom local photo picker, and Free Experience Center.

### Currently In Progress
- Capturing and committing real unlocked device screenshots under `docs/screenshots/`.
- Adding standard Gradle Wrapper (`gradlew`, `gradle-wrapper.jar`) scripts directly into the repository root.

### Planned
- Expanded `connectedDebugAndroidTest` Compose UI instrumentation suite covering board gestures, screen navigation, and theme toggling.
- Optional `x86_64` and `armeabi-v7a` Stockfish 17.1 native binaries for broader emulator and legacy device compatibility.

---

## Known Issues and Limitations

- **`arm64-v8a` ABI Only**: `app/build.gradle.kts` filters `abiFilters += "arm64-v8a"` because only `libstockfish.so` (`arm64-v8a`) is bundled. Running Stockfish on `x86_64` emulators or 32-bit `armeabi-v7a` phones requires adding matching Stockfish builds (though pure-Kotlin legal move generation remains functional).
- **No Committed `gradlew` Wrapper**: Build commands currently require a local installation of Gradle `9.1.0`.
- **Release Fallback Signing**: Without `RELEASE_STORE_FILE` environment variables configured, `assembleRelease` signs APKs using the debug certificate for local testing only.
- **No Instrumented UI Tests Run Yet**: Automated testing covers `48` JVM unit tests (`testDebugUnitTest`) plus real-device `adb install -r` and cold-launch verification; full `connectedDebugAndroidTest` UI test coverage is not yet implemented.
- **No Committed Device Screenshots**: Only bundled WebP branding illustrations are present in the repository so far.
- **Offline Scope by Design**: Matchmaking, leaderboards, ELO ratings, coins, and seasonal events run strictly on-device against local profiles and Stockfish AI opponents—they do not represent online FIDE ratings or human multiplayer queues.

---

## Contributing

Contributions consistent with NIGHTFALL CHESS's offline, free, and open-source principles are welcome:

1. Fork the repository and create a topic branch (e.g., `git checkout -b feat/new-endgame-drills`).
2. Keep all additions **100% offline**—never add `INTERNET` permissions, telemetry SDKs, ads, or external auth dependencies.
3. Preserve non-destructive Room migrations (`NightfallDatabase` + schema exports in `app/schemas/`) and original/properly licensed assets only.
4. Add or update JVM unit tests in `app/src/test/java/com/nightfall/chess/`.
5. Verify everything builds cleanly before opening a pull request:
   ```bash
   JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 gradle --no-daemon --max-workers=2 testDebugUnitTest lintDebug assembleRelease
   ```

---

## Credits and Attribution

NIGHTFALL CHESS preserves full attribution for upstream inspiration, engines, datasets, and typography:

- **[SonderChess (v2.1.0)](https://github.com/Verisonder/SonderChess)** *(GPL-3.0)* — Original chess codebase and conceptual reference.
- **[Stockfish 17.1](https://stockfishchess.org/)** *(GPL-3.0)* — Official Android `arm64-v8a` UCI chess engine binary.
- **Lichess Open Data & Artworks**:
  - Tactical Puzzles (`puzzles.dat`) & Chess Openings (`openings.tsv`) — **Creative Commons CC0 1.0**.
  - Chess piece themes via `lichess-org/lila`: RhosGFX / Warm / Neo (`CC0 1.0`), Classic by Colin M.L. Burnett (`GPL-2.0+`), Merida by Armando Hernandez Marroquin (`GPL-2.0+`), Chessnut by Alexis Luengas (`Apache 2.0`), Mono by Maxime Chupin (`GPL-3.0+`), Spatial by Maurizio Monge (`MIT`).
- **Fonts**: Montserrat & Roboto families (`SIL OFL 1.1`).
- **Original NIGHTFALL CHESS Contributions**: Standalone offline UI/UX redesign, 20-tier Ranked Ecosystem, Seasonal Events, AI Bot Roster & Dialogue Engine, procedural 110-Banner / 122-Avatar Canvas painters, and synthesized audio packs.

---

## License

NIGHTFALL CHESS is free software licensed under the **GNU General Public License v3.0 (GPL-3.0)**.

All legal texts, copyright notices, and third-party license dedications are preserved intact in:
- [`LICENSE`](LICENSE) — Full GNU GPL-3.0 text
- [`NOTICE`](NOTICE) — Project copyright & component provenance notice
- [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) — Engine, dataset, and library license inventory
- [`licenses/`](licenses/) — Bundled `CC0-chess-openings.txt`, `OFL-Montserrat.txt`, and `OFL-Roboto.txt`
