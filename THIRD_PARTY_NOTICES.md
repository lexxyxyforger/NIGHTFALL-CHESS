# Third-Party Notices & Open-Source Licenses — NIGHTFALL CHESS 3.0.0

NIGHTFALL CHESS is distributed in compliance with **GNU General Public License v3.0 (GPL-3.0)**.

---

## Core Project Ancestry
- **SonderChess (v2.1.0)** — Licensed under **GPL-3.0**.
  Required copyright notices and source compliance are preserved under [`../LICENSE`](../LICENSE), [`../NOTICE`](../NOTICE), and `../licenses/`.

---

## Bundled Native Engine
- **Stockfish 17.1** (`app/src/main/jniLibs/arm64-v8a/libstockfish.so`)
  - Website: https://stockfishchess.org/
  - License: **GPL-3.0** (`../licenses/stockfish-LICENSE.txt` where present in project root notices).

---

## Offline Datasets & Assets
- **Lichess Tactical Puzzle Database** (`app/src/main/assets/puzzles.dat`, 46,345 curated puzzles)
  - License: **Creative Commons CC0 1.0 Universal (Public Domain Dedication)**.
- **Lichess Chess Openings Dataset (ECO)** (`app/src/main/assets/openings.tsv`, 7,981 lines)
  - License: **Creative Commons CC0 1.0 Universal (Public Domain Dedication)**.
- **Master Games Archive** (`MasterGames.kt`)
  - Public-domain historical tournament games (Morphy 1858, Anderssen 1851, Byrne–Fischer 1956, Capablanca 1924).
- **Piece Vectors, Sound Packs, Event Vectors & Nightfall WebP Artworks** (`nf_hero_strategist.webp`, `nf_crest_ultimate.webp`, `nf_emblem_badge.webp`, `ic_update_notification.xml`, `ic_event_phantom.xml`, `ic_event_dragon.xml`, `ic_event_frost.xml`, `ic_reward_chest.xml`)
  - Original assets bundled offline for NIGHTFALL CHESS (GPL-3.0).

---

## AndroidX / Kotlin Libraries
- AndroidX Core, Compose UI / Material 3, Navigation Compose, Room, Preferences DataStore, WorkManager, Kotlin Coroutines — **Apache License 2.0**.
- Material Icons Extended — **Apache License 2.0**.
