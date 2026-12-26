# Changelog — NIGHTFALL CHESS

All notable changes are documented from verified Git commits, GitHub Releases, and local build verification.

---

## [4.0.0] — Source Milestone (`versionCode = 6`)

> Current `main` branch source version. Verified via `./gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease` and in-place `adb install -r` upgrade on `2310FPCA4G`.

### Added
- **PHANTOM ASCENSION Seasonal System**:
  - 50-day deterministic UTC season managed by `SeasonManager`.
  - 8 simultaneous offline event types (including `Dragon's Gambit` 3-stage AI boss raid, `Phantom Arena`, `Puzzle Rush Championship`, `Knight's Trial`, `Golden Gambit`, `Blitz Overdrive`, and `Frozen Kingdom`).
  - 100-tier free `Nightfall Chess Pass` with daily and weekly UTC challenges.
  - Responsive `EventsSidebarScaffold`, `RewardsInventoryScreen` with preview modal, and local `EventLeaderboardScreen`.
  - Room `v6 → v7` migration (`MIGRATION_6_7`) adding 12 tables (27 tables total; schema `7.json` exported).
- **Live Game & Visual Asset Overhaul**:
  - Redesigned `LiveGameScreen` with match header, player cards, captured pieces, material advantage, and bottom action toolbar.
  - Expanded board themes (`28+`) and `14` complete 12-piece sets (8 crisp 72dp XML vector sets + 6 PNG sets).
  - New `NightfallIcons`, `NightfallDesignComponents`, and `Nightfall4OverhaulTest.kt`.
- **Settings Center Redesign**:
  - Categorized, searchable 15-category Settings Center backed by `SettingsDataStore`.
- **GitHub Update Center**:
  - Offline-first release checker (`core/update/`, `data/update/`, `work/UpdateWorker.kt`, `UpdateNotificationManager.kt`, `UpdateCenterScreen.kt`).
  - Canonical manifest schema at `docs/update.schema.json`.
- **GitHub Documentation & Screenshot Showcase**:
  - Added `assets/Chess/` (9 verified `1080 × 2400` captures) and `docs/ASSET_CATALOG.md`, `FEATURES.md`, `ARCHITECTURE.md`, `BUILD_GUIDE.md`, `INSTALLATION.md`, `RELEASE_HISTORY.md`, `SCREENSHOTS.md`, `THIRD_PARTY_ASSETS.md`.

### Verified QA
- `18` JVM unit test classes: **`82/82` passed**, `0` skipped, `0` failed.
- `lintDebug` and `lintVitalRelease` passed.
- Local Release APK: `71,325,128` bytes (SHA-256 `d1f42f8d3386be3e3eff2302d3a4183410f964ef694c6c80fd6f7d80c8b8a95f`).

---

## [1.3.0] — Published GitHub Release (`2026-12-25`)

- Tag: `1.3.0` (`NIGHTFALL CHESS V1.3.0`, commit `4a7fb53`).
- Asset: `nightfall-chess.apk` (`70,430,760` bytes, SHA-256 `d4b8a96b2d114025994da9a393d400ee082e1429cc0af7d7b211a49932cd946d`).

---

## [3.0.0] — Initial Repository Import

- Commit `6b1f496`: Initial offline-first NIGHTFALL CHESS Android release integrating Stockfish 17.1, Lichess CC0 puzzles & openings, local profiles, anime/original bots, Ranked Arena, and Jetpack Compose UI.
