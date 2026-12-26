# Release History — NIGHTFALL CHESS

Only verified Git repository commits, tags, published GitHub Releases, and local build outputs are recorded here.

---

## `4.0.0` (`versionCode = 6`) — Current `main` Source Milestone

- **Status**: Source & local release APK verified (`app-release.apk`, `71,325,128` bytes, SHA-256 `d1f42f8d3386be3e3eff2302d3a4183410f964ef694c6c80fd6f7d80c8b8a95f`); **not yet published as a GitHub Release asset**.
- **Highlights**:
  - **Live Game & Visual Overhaul**: Redesigned `LiveGameScreen`, `28+` board themes, `14` complete 12-piece sets (8 XML vector + 6 PNG), `NightfallIcons`, and `NightfallDesignComponents`.
  - **Settings Center**: Categorized, searchable 15-category Settings experience persisted via DataStore.
  - **PHANTOM ASCENSION**: 50-day UTC season, 8 simultaneous offline events, responsive `EventsSidebarScaffold`, 100-tier Free `Nightfall Chess Pass`, daily/weekly UTC challenges, Rewards Vault with preview modal, and local Event Leaderboard (`Room v6 → v7`, 27 total tables).
  - **GitHub Update Center**: Offline-first update checker (`core/update/`, `data/update/`, `work/UpdateWorker.kt`, `UpdateNotificationManager.kt`, `UpdateCenterScreen.kt`) with `docs/update.schema.json`.
  - **QA**: `18` unit test classes, `82/82` passing; `lintDebug` & `lintVitalRelease` passing; in-place physical device upgrade (`adb install -r`) verified on `2310FPCA4G` (`versionCode=6`, `versionName=4.0.0`).

---

## `1.3.0` — Published GitHub Release (`NIGHTFALL CHESS V1.3.0`)

- **Published**: `2026-12-25T21:54:00Z`
- **Tag**: `1.3.0` (commit `4a7fb53`)
- **Asset**: `nightfall-chess.apk` (`70,430,760` bytes)
- **SHA-256**: `d4b8a96b2d114025994da9a393d400ee082e1429cc0af7d7b211a49932cd946d`
- **Download**: `https://github.com/lexxyxyforger/NIGHTFALL-CHESS/releases/download/1.3.0/nightfall-chess.apk`

---

## `3.0.0` (Initial Repository Import)

- **Commit**: `6b1f496` — `Initial release: NIGHTFALL CHESS v3.0.0`
- Consolidated the initial offline-first NIGHTFALL CHESS codebase (Stockfish 17.1 integration, Lichess CC0 puzzles & openings, local profiles, anime/original bot collection, Ranked Arena, and Jetpack Compose UI).
