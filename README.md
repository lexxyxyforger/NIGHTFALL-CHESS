<div align="center">
  <img src="app/src/main/res/drawable-nodpi/nf_crest_ultimate.webp" alt="NIGHTFALL CHESS Crest" width="128" />
  <h1>NIGHTFALL CHESS</h1>
  <p><strong>Your Chess. Your Rules.</strong></p>
  <p>An offline-first Android chess platform built with Kotlin, Jetpack Compose, Material 3, Room, DataStore, and Stockfish 17.1. No subscriptions. No ads. No mandatory accounts.</p>

  <p>
    <img alt="Version" src="https://img.shields.io/badge/source-v4.0.0%20(code%206)-8B5CF6?style=flat-square" />
    <img alt="Published Release" src="https://img.shields.io/badge/github%20release-v1.3.0-34D399?style=flat-square" />
    <img alt="Platform" src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-15131D?style=flat-square" />
    <img alt="ABI" src="https://img.shields.io/badge/ABI-arm64--v8a-15131D?style=flat-square" />
    <img alt="License" src="https://img.shields.io/badge/license-GPL--3.0-A78BFA?style=flat-square" />
  </p>
</div>

---

## Application Screenshots

All screenshots below are real `1080 × 2400` captures stored in [`assets/Chess/`](assets/Chess/). See [`docs/ASSET_CATALOG.md`](docs/ASSET_CATALOG.md) for full metadata and [`docs/SCREENSHOTS.md`](docs/SCREENSHOTS.md) for the complete gallery.

| Home Dashboard | Play Chess Hub | Live Ranked Match |
| :---: | :---: | :---: |
| ![Home Dashboard](assets/Chess/Lobby.jpg) | ![Play Hub](assets/Chess/Play.jpg) | ![Live Gameplay](assets/Chess/gameplay.jpg) |

| Ranked Arena | Offline Matchmaking | Player Profile |
| :---: | :---: | :---: |
| ![Ranked Arena](assets/Chess/ranked.jpg) | ![Matchmaking](assets/Chess/matchmaking.jpg) | ![Player Profile](assets/Chess/profile.jpg) |

| Events (`PHANTOM ASCENSION`) | Navigation Drawer (Top) | Navigation Drawer (Lower) |
| :---: | :---: | :---: |
| ![Events Hub](assets/Chess/Events.jpg) | ![Navigation Drawer Top](assets/Chess/Sidebar2.jpg) | ![Navigation Drawer Lower](assets/Chess/Screenshot_2026-12-27-00-17-30-298_com.nightfall.chess.jpg) |

---

## Key Features

- **100% Offline Core** — Gameplay, AI bots, analysis, puzzles, training, ranked progression, seasonal events, Chess Pass, profiles, and settings all work without internet access.
- **Zero Paywalls** — Every feature, board theme, piece set, puzzle mode, and all 100 tiers of the Chess Pass are free locally.
- **Bundled Stockfish 17.1** — Real local UCI engine (`arm64-v8a`) powering calibrated opponents and game review.
- **Adaptive Design** — Light, Dark, Follow System, and AMOLED Black themes with Material 3 components.
- **Optional GitHub Update Center** — Checks GitHub Releases only when online without blocking offline play.

Full verified breakdown: [`docs/FEATURES.md`](docs/FEATURES.md).

---

## Gameplay Modes

- **Play vs AI & Anime Bots** (Ranked or Casual)
- **Local Two-Player** (pass-and-play)
- **Time Controls**: Bullet (`1+0`, `1+1`, `2+1`), Blitz (`3+0`, `3+2`, `5+0`, `5+3`), Rapid (`10+0`, `10+5`, `15+10`), Classical (`30+0`, `30+20`), and Custom
- **Variants & Odds** via the Play Hub
- **PGN Import / Export** and local game history replay

---

## AI Opponents

- Calibrated Stockfish-backed opponents with distinct opening preferences, styles, and dialogue (`BotCatalog.kt`, `AnimeBotPack.kt`, `BotPersonalityEngine.kt`, `BotDialogueEngine.kt`).
- Includes Nightfall Originals, Style Specialists, Anime-inspired opponent packs, Mirror matches, and Custom Elo opponents.

---

## Chess Engine

- Bundles **Stockfish 17.1** at `app/src/main/jniLibs/arm64-v8a/libstockfish.so` (GPL-3.0).
- Managed via `StockfishEngine.kt` using `ProcessBuilder` UCI communication (`jniLibs.useLegacyPackaging = true`).
- `preBuild` fails fast if the native binary is missing.

---

## Ranked & Elo

- **20-Tier Local League**: Bronze III through Legendary (`Tier 1/20`–`Tier 20/20`).
- **Elo Rating Progression** persisted in `rating_history` and `rank_history` across Bullet, Blitz, Rapid, and Classical.
- **Dynamic Offline Matchmaking** (`MatchmakingEngine.kt`) pairs your rating against calibrated AI opponents.
- **Daily Rewards & Chests** and a clearly labeled **Offline Leaderboard** (never presented as global online rankings).

---

## Puzzles & Training

- **46,345 Offline Puzzles** from the Lichess CC0 database (`app/src/main/assets/puzzles.dat`).
- Daily Puzzle, Rated Puzzles, Puzzle Rush, Puzzle Streak, tactical themes, custom puzzles, and puzzle history.
- **Opening Explorer & Trainer** backed by `app/src/main/assets/openings.tsv` (`7,981` lines, CC0).
- Endgame Trainer, Coordinate Reflex Trainer, Solo Chess, structured Lessons, and public-domain Master Games.

---

## Game Analysis & Review

- Live Stockfish analysis board with evaluation, best move, and principal variation.
- Automatic **Game Review** (`Review.kt`, `Explain.kt`) with move classification (Brilliant, Great, Best, Inaccuracy, Mistake, Blunder), accuracy scores, evaluation graph, and move explanations stored in `game_analyses`.

---

## Player Profiles & Customization

- Multiple offline local profiles with custom usernames, bios, avatars, banners, XP, coins, titles, and achievements.
- **14 complete 12-piece sets** (8 XML vector sets + 6 PNG sets; see [`PIECE_SET_CATALOG.md`](PIECE_SET_CATALOG.md)).
- **28+ board themes** in `BoardThemes.kt`.
- Dedicated **Statistics** hub with W/L/D splits, rating history, accuracy, opening stats, and charts.

---

## Events & Chess Pass (`PHANTOM ASCENSION`)

- **50-Day Deterministic Offline Season** (`SeasonManager`, UTC epoch-day tracking).
- **8 Simultaneous Event Types** including `Phantom Arena`, `Puzzle Rush Championship`, `Knight's Trial`, `Golden Gambit`, `Blitz Overdrive`, `Frozen Kingdom`, and `Dragon's Gambit` (three-stage AI boss raid).
- **100-Tier Free Nightfall Chess Pass** with daily/weekly UTC challenges.
- **Rewards Vault & Inventory** with item preview and a local **Event Leaderboard**.
- Dedicated responsive Events sidebar (`EventsSidebarScaffold`).

---

## Offline-First Architecture

- Local **Room `v7` database** (**27 tables**, migrations `1 → 7`) + **Preferences DataStore**.
- Core gameplay and progression never require network permissions or cloud accounts.
- Optional **GitHub Update Center** (`core/update/`, `data/update/`, `work/UpdateWorker.kt`) queries GitHub Releases API (`docs/update.schema.json`) only when online.

Detailed layer diagram: [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

---

## Technology Stack

| Layer | Technology |
|---|---|
| Language | Kotlin `2.2.10` |
| UI | Jetpack Compose (`BOM 2025.02.00`) + Material 3 |
| Navigation | Navigation Compose `2.8.9` |
| Database | Room `2.7.1` (KSP `2.2.10-2.0.2`, schema `v7`) |
| Preferences | DataStore Preferences `1.1.3` |
| Async & Background | Kotlin Coroutines `1.9.0`, WorkManager `2.10.0` |
| Chess Engine | Stockfish `17.1` (`arm64-v8a`) |
| Build | AGP `9.0.1`, Gradle `9.1.0`, Java 17 |
| Testing | JUnit `4.13.2` (`18` classes, `82/82` passing) |

---

## Project Structure

```text
nightfall-chess/
├── app/
│   ├── schemas/                  # Exported Room schemas (2.json – 7.json)
│   └── src/main/
│       ├── assets/               # puzzles.dat (CC0), openings.tsv (CC0)
│       ├── java/com/nightfall/chess/
│       │   ├── core/             # chess, rating, review, events, training, analytics, customization, settings, update
│       │   ├── data/             # Room DB (v7), DataStore, repositories, update client
│       │   ├── di/               # AppContainer
│       │   ├── engine/           # StockfishEngine, BotCatalog, AnimeBotPack, MatchmakingEngine
│       │   ├── ui/               # Compose screens, ChessBoard, navigation, themes, audio, notifications
│       │   └── work/             # UpdateWorker
│       ├── jniLibs/arm64-v8a/    # libstockfish.so (Stockfish 17.1)
│       └── res/                  # WebP brand art, 14 piece sets, event/update XML vectors
├── assets/Chess/                 # Verified 1080×2400 app screenshots
├── docs/                         # Feature, architecture, build, install, asset, release & licensing docs
├── CHANGELOG.md
└── THIRD_PARTY_NOTICES.md
```

---

## Installation

- **Requirements**: Android 8.0+ (`API 26`), `arm64-v8a` device.
- **Published Release**: Download `nightfall-chess.apk` from [GitHub Releases](https://github.com/lexxyxyforger/NIGHTFALL-CHESS/releases) (latest published tag: **`1.3.0`**; SHA-256 `d4b8a96b2d114025994da9a393d400ee082e1429cc0af7d7b211a49932cd946d`).
- **In-Place Upgrades**: Installing newer APKs signed with the same key preserves all local Room & DataStore data.

Step-by-step instructions: [`docs/INSTALLATION.md`](docs/INSTALLATION.md).

---

## Build from Source

```bash
# 1. Run unit tests, lint, and build debug APK
./gradlew testDebugUnitTest lintDebug assembleDebug

# 2. Build release APK (run sequentially after debug build)
./gradlew assembleRelease
```

Signing environment variables and troubleshooting: [`docs/BUILD_GUIDE.md`](docs/BUILD_GUIDE.md).

---

## Version Information

| Item | Value |
|---|---|
| Application ID | `com.nightfall.chess` |
| Source Version | `4.0.0` (`versionCode = 6`) |
| Published GitHub Release | `1.3.0` (`NIGHTFALL CHESS V1.3.0`) |
| Room Database Schema | `v7` (`27` tables) |
| Target / Compile / Min SDK | `35` / `35` / `26` |

See [`CHANGELOG.md`](CHANGELOG.md) and [`docs/RELEASE_HISTORY.md`](docs/RELEASE_HISTORY.md).

---

## License

NIGHTFALL CHESS is distributed under the **GNU General Public License v3.0 (GPL-3.0)** in compliance with its upstream SonderChess (`v2.1.0`) ancestry and bundled Stockfish `17.1` engine.

---

## Third-Party Acknowledgments

- **SonderChess `v2.1.0`** — GPL-3.0 upstream base.
- **Stockfish `17.1`** — GPL-3.0 chess engine (`https://stockfishchess.org/`).
- **Lichess** — CC0 1.0 tactical puzzle database & ECO openings dataset.
- **AndroidX / Jetpack Compose / Kotlin / Room / WorkManager** — Apache License 2.0.

Full breakdown: [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) and [`docs/THIRD_PARTY_ASSETS.md`](docs/THIRD_PARTY_ASSETS.md).

---

## Roadmap

- Publish official `v4.0.0` GitHub Release APK and live `update.json` manifest.
- Expand instrumented Compose UI and Room `MigrationTestHelper` tests.
- Capture missing screenshots for Settings Center, Game Review, Puzzle modes, Chess Pass, and Update Center.
- Evaluate multi-ABI Stockfish packaging once each target ABI binary is verified and tested.
- Refine narrow-screen header truncation on `EventsScreen` and `PlayHubScreen`.

---

## Contributing

1. Keep core gameplay and progression **100% offline** with zero mandatory accounts or paywalls.
2. Never commit APKs, AABs, archives (`*.zip`), keystores, `local.properties`, or secrets.
3. Preserve GPL-3.0 notices and third-party license attribution.
4. Run `./gradlew testDebugUnitTest lintDebug assembleDebug` before opening a pull request.
