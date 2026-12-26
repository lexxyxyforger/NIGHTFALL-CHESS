# Third-Party Assets & Licensing — NIGHTFALL CHESS

NIGHTFALL CHESS is distributed under the **GNU General Public License v3.0 (GPL-3.0)**. This document summarizes third-party code, native engines, datasets, artwork, and libraries bundled with the project. See also [`../THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md).

---

## 1. Upstream Project & Engine

| Component | Location | License |
|---|---|---|
| SonderChess `v2.1.0` | Upstream project ancestry | **GPL-3.0** |
| Stockfish `17.1` | `app/src/main/jniLibs/arm64-v8a/libstockfish.so` | **GPL-3.0** |

---

## 2. Offline Chess Datasets

| Dataset | Location | License |
|---|---|---|
| Lichess Tactical Puzzle Database (`46,345` puzzles) | `app/src/main/assets/puzzles.dat` | **CC0 1.0 Universal (Public Domain)** |
| Lichess Chess Openings ECO (`7,981` lines) | `app/src/main/assets/openings.tsv` | **CC0 1.0 Universal (Public Domain)** |
| Historical Master Games (`Morphy 1858`, `Anderssen 1851`, `Byrne–Fischer 1956`, `Capablanca 1924`) | `MasterGames.kt` | **Public Domain** |

---

## 3. Piece Sets & Original Artwork

| Asset | Format | License |
|---|---|---|
| `neo` | XML Vector (72dp) | **CC0** |
| `nightfall`, `staunton`, `minimal`, `glass`, `obsidian`, `royal`, `pixel` | XML Vector (72dp) | **GPL-3.0** |
| `classic`, `merida` | PNG | **GPL-2.0+** |
| `chessnut` | PNG | **Apache License 2.0** |
| `spatial` | PNG | **MIT** |
| `mono` | PNG | **GPL-3.0+** |
| `warm` | PNG | **CC0 1.0** |
| Nightfall WebP Artworks (`nf_crest_ultimate.webp`, `nf_emblem_badge.webp`, `nf_hero_strategist.webp`) | WebP | **GPL-3.0** (original Nightfall assets) |
| Event & Update Vector Icons (`ic_update_notification.xml`, `ic_event_phantom.xml`, `ic_event_dragon.xml`, `ic_event_frost.xml`, `ic_reward_chest.xml`) | XML Vector | **GPL-3.0** (original Nightfall assets) |

---

## 4. Android & Kotlin Libraries

- **AndroidX Core, Lifecycle, Activity, Compose BOM, Material 3, Material Icons Extended, Navigation Compose, Room, DataStore Preferences, WorkManager, Kotlin Coroutines** — **Apache License 2.0**.
- **JUnit 4** (unit testing only) — **Eclipse Public License 1.0**.

---

## 5. Branding Note

No proprietary Chess.com source code, logos, copyrighted artwork, or paid assets are included in this repository. All anime-inspired bot names and descriptions use original text metadata and Stockfish-backed offline personalities.
