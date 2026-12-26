# Feature Reference — NIGHTFALL CHESS 4.0.0

Every feature listed below is verified in the Android source tree under `app/src/main/java/com/nightfall/chess/`. All core gameplay, analysis, training, progression, and seasonal systems run **100% offline** with **zero subscriptions**, **zero ads**, and **zero mandatory accounts**.

---

## 1. Gameplay Modes & Time Controls

- **AI & Anime Bot Matches**: Quick Play, Ranked, and Casual matches against calibrated Stockfish-powered bots.
- **Local Two-Player**: Pass-and-play on a single device.
- **Time Controls**:
  - **Bullet**: `1+0`, `1+1`, `2+1`
  - **Blitz**: `3+0`, `3+2`, `5+0`, `5+3`
  - **Rapid**: `10+0`, `10+5`, `15+10`
  - **Classical**: `30+0`, `30+20`
  - **Custom Time Control**
- **Chess Variants & Odds**: Standard plus variant/handicap modes exposed through the Play Hub (`Variants & Odds`).
- **Live Match Controls**: Board flip, draw offer, resignation (with confirmation options), move list, promotion dialog, premoves, legal-move indicators, last-move/check highlights, captured pieces, material advantage, and clocks.
- **PGN Import / Export & History**: Full local game archive in Room (`games` table) with replay and PGN management.

---

## 2. Chess Engine & AI Opponents

- **Bundled Stockfish 17.1** (`app/src/main/jniLibs/arm64-v8a/libstockfish.so`): Local UCI process managed by `StockfishEngine.kt`.
- **Calibrated Difficulty**: Uses real Stockfish strength scaling and playing-style/opening preferences rather than random bad moves.
- **Extensible Bot Collection** (`BotCatalog.kt`, `AnimeBotPack.kt`, `BotPersonalityEngine.kt`, `BotDialogueEngine.kt`):
  - Nightfall Originals (`31` shown in `Play.jpg`)
  - Style Specialists (`10` shown in `Play.jpg`)
  - Anime-inspired packs (Spy x Family, Demon Slayer, Naruto character rosters)
  - Custom Elo & Mirror opponents

---

## 3. Offline Ranked Ladder & Elo System

- **20-Tier League Progression**: Bronze III through Legendary (`Tier 1/20`–`Tier 20/20`).
- **Elo Rating Calculation**: Standard expected-score formula with persistent rating and rank history tables (`rating_history`, `rank_history`).
- **Dynamic Offline Matchmaking** (`MatchmakingEngine.kt`): Pairs player rating against calibrated AI opponents within controlled Elo bands.
- **Daily Rewards & Chests**: Local reward progression integrated with XP and coins (`reward_transactions`).
- **Offline Leaderboard**: Local comparative standings — never misrepresented as global online rankings.

---

## 4. Puzzles, Training & Learning

- **Offline Puzzle Database**: `46,345` curated Lichess CC0 puzzles bundled at `app/src/main/assets/puzzles.dat`.
- **Puzzle Modes**: Daily Puzzle, Rated Puzzles, Puzzle Rush, Puzzle Streak, tactical themes, custom puzzles (`custom_puzzles`), and history (`puzzle_attempts`).
- **Training Studio**:
  - Opening Explorer & Trainer backed by `app/src/main/assets/openings.tsv` (`7,981` lines, CC0) and `repertoire_lines` table.
  - Endgame Trainer (`endgame_completions`).
  - Coordinate Reflex Trainer, Solo Chess, and tactical drills.
- **Learn Courses & Master Games**: Structured beginner-to-advanced lessons (`lesson_completions`) and public-domain historical games (`MasterGames.kt`).

---

## 5. Analysis & Game Review

- **Local Stockfish Analysis Board**: Live evaluation, best-move suggestions, principal variation, and move-by-move navigation.
- **Automatic Game Review** (`Review.kt`, `Explain.kt`):
  - Move classification (including Brilliant, Great, Best, Inaccuracy, Mistake, Blunder).
  - Accuracy scoring and evaluation graph.
  - Coach-style move explanations persisted in `game_analyses`.

---

## 6. Player Profile, Customization & Statistics

- **Offline Player Profiles**: Editable username, display name, bio, avatar, banner, multiple local profiles (`profiles` table), and badges.
- **Board & Piece Ecosystem**:
  - **14 complete 12-piece sets** (8 XML vector sets + 6 PNG sets; see [`PIECE_SET_CATALOG.md`](../PIECE_SET_CATALOG.md)).
  - **28+ board themes** in `BoardThemes.kt`.
  - Custom profile banners, avatars, and experience presets.
- **Statistics**: Win/Loss/Draw breakdowns, per-time-control ratings, rating history, accuracy, opening performance, and 12-chart analytics hub (`StatsChartsScreen.kt`).

---

## 7. PHANTOM ASCENSION — Seasonal Events & 100-Tier Chess Pass

- **50-Day Offline Season**: Centralized `SeasonManager` using UTC epoch-day calculations (`seasons` table).
- **8 Simultaneous Event Types** (`events`, `event_progress`, `event_objectives`, `event_rewards`):
  - `Phantom Arena`
  - `Puzzle Rush Championship`
  - `Knight's Trial`
  - `Golden Gambit`
  - `Blitz Overdrive`
  - `Frozen Kingdom`
  - `Dragon's Gambit` (three-stage AI boss raid)
  - Additional seasonal milestone/event challenges
- **100-Tier Free Nightfall Chess Pass**: No paid track; every tier is earnable offline (`chess_passes`, `pass_tiers`, `pass_rewards`).
- **Daily & Weekly Challenges**: Deterministic UTC-rotated challenges (`daily_challenges`, `weekly_challenges`).
- **Rewards Vault & Event Leaderboard**: Persistent inventory with preview modal (`player_rewards`) and local event leaderboard (`event_leaderboard`).
- **Dedicated Events Sidebar**: Responsive `EventsSidebarScaffold` navigating between Events, Chess Pass, Rewards Inventory, and Event Leaderboard.

---

## 8. Settings Center (15 Categories) & GitHub Update Center

- **Categorized Settings Center** (`SettingsScreens.kt`, `SettingsDataStore.kt`): Searchable settings across Appearance (Light, Dark, Follow System, AMOLED Black), Board & Pieces, Gameplay, Game Clock, Engine, Analysis, Puzzles & Training, Sound & Haptics, Notifications, Accessibility, Language & Region, Privacy & Data, Storage & Performance, Advanced, and About.
- **Optional GitHub Update Center** (`core/update/`, `data/update/`, `work/UpdateWorker.kt`, `UpdateCenterScreen.kt`):
  - Checks GitHub Releases API (`https://api.github.com/repos/lexxyxyforger/NIGHTFALL-CHESS/releases/latest`) and optional `update.json` schema (`docs/update.schema.json`) only when the user is online.
  - Never blocks offline gameplay; sends update notifications via `UpdateNotificationManager.kt` and supports SHA-256 verification before install handoff.
