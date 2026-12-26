# NIGHTFALL CHESS — Original & Open-Licensed Asset Requirements

> **IP & Licensing Policy**:
> All existing and future NIGHTFALL CHESS assets MUST be **100% original**, **CC0 / Public Domain**, or **explicitly GPL-3.0 / Apache-2.0 / MIT / SIL-OFL-1.1 compatible**.
> **Zero assets** (`bots_avatars`, `coaches_avatars`, `.riv` Rive files, Lottie JSONs, sound `.mp3`s, `clubs/`, or piece bitmaps) may ever be copied or extracted from `Chess v4.10.20-googleplay - Premium.apk` or any proprietary chess app.

---

## 1. Currently Bundled Assets Inventory (Verified Offline)

| Category | Current Assets in Nightfall `4.0.0` | Format & Origin | License / Status |
|---|---|---|---|
| **Native Chess Engine** | `jniLibs/arm64-v8a/libstockfish.so` (79,987,928 B) | Official Stockfish 17.1 ELF binary | GPL-3.0 (Verified) |
| **Brand Illustrations** | `nf_hero_strategist.webp`, `nf_crest_ultimate.webp`, `nf_emblem_badge.webp` (`512×512`) | Original NIGHTFALL generated WebP + `asset_manifest.json` | Original (Verified) |
| **Profile Banners** | `110` procedural geometric/aurora/chess/cyber/luxury/event motifs (`ProfileBannerCatalog` + `BannerArtworkCanvas`) | Jetpack Compose vector/shader `Canvas` | Original Code (Zero image bloat) |
| **Profile & Bot Avatars** | `122` procedural human, anime, fantasy, & chess portraits (`AvatarCatalog` + `AvatarPortraitCanvas`) + user `OpenDocument` photo import | Jetpack Compose vector `Canvas` | Original Code (Zero face-dataset IP issues) |
| **Piece Themes (`7` + `6` Overlays)** | `Neo` (XML vectors), `Warm` (PNG), `Classic` (PNG), `Chessnut` (PNG), `Merida` (PNG), `Mono` (PNG), `Spatial` (PNG) + 6 Anime overlay filters | Lichess `lila` open-licensed sets + Kotlin shaders | CC0 / GPL-2.0+ / GPL-3.0+ / Apache 2.0 / MIT (`NOTICE`) |
| **Sound Effects (`35` files)** | 5 packs (`default`, `marble`, `metal`, `nature`, `space`) × 7 events (`move`, `capture`, `castle`, `check`, `promote`, `end`, `brilliant`) | Synthesized `.ogg` audio (`res/raw/snd_*.ogg`) | Original / GPL-3.0 (`NOTICE`) |
| **Opening & Puzzle Datasets** | `openings.tsv` (7,981 lines), `puzzles.dat` (46,345 gzipped rows) | Lichess public database exports | Creative Commons CC0 1.0 |
| **Fonts** | `montserrat_bold`, `montserrat_extrabold`, `roboto_regular`, `roboto_medium`, `roboto_bold` | Google Fonts TTF (`res/font/*.ttf`) | SIL Open Font License 1.1 (`licenses/`) |

---

## 2. Asset Gaps Identified Against Reference Capabilities (Original Assets Needed)

| Asset Needed | Target Feature | Recommended Original Creation Method | Format & Spec | License |
|---|---|---|---|---|
| **Multi-ABI Stockfish Binaries** | Broad device & emulator engine execution (`x86_64`, `armeabi-v7a`) | Cross-compile from official upstream `official-stockfish/Stockfish` `17.1` source via Android NDK | Native `.so` under `jniLibs/armeabi-v7a/` & `jniLibs/x86_64/` | GPL-3.0 (Publish exact source tag + build flags) |
| **5–6 Original Coach Persona Portraits** | Selectable `CoachPersonaCatalog` (`Grandmaster Orion`, `Tactician Nyx`, `Endgame Sage`, etc.) | Extend `AvatarCatalog` with distinct custom coat/crown/visor traits OR draw 5 bespoke Compose/WebP portraits (`512×512`) | Compose `Canvas` (0 KB) or original WebP (`< 30 KB` each) | Original |
| **Brilliant / Great / Critical Micro-Icons** | Visual `!!` Diamond, `!` Star, `!?` Bolt badges & Trophy Room milestones | Vector `Path` / `ImageVector` (`Canvas`) inspired by geometric jewel/crown shapes (not Chess.com's exact turquoise icon bitmap) | Compose Vector / XML `VectorDrawable` | Original |
| **Pre-Move & Annotation Arrow Styling** | Pre-move queue tint + Analysis board multi-color annotation arrows | Pure Compose `Canvas` path geometry (`Path` arrowheads + translucent tint overlays) | Kotlin `Canvas` (0 binary assets needed) | Original |
| **League Division Crest Badges (20 Tiers)** | Upgrade League Showcase & Promotion Celebration popup beyond emoji glyphs (`🥉`..`🌟`) | Procedural vector shields inside `Canvas` per tier family (`Bronze`, `Silver`, `Gold`, `Platinum`, `Diamond`, `Master`, `Grandmaster`, `Legendary`) | Pure Compose `Canvas` | Original |
| **Recurring Seasonal Board & Banner Palettes** | Post-Jan-2027 monthly offline events (`Solstice`, `Spring Equinox`, `Tactical Cup`) | Parametric `BannerMotif` presets in `ProfileBannerCatalog` + `BoardTheme` entries in `BoardThemes.kt` | Declarative Kotlin definitions | Original |
| **App Launcher Widget Previews & Backgrounds** | Home-screen `Streak`, `Daily Puzzle`, `Quick Play` widgets | Vector dark-violet card backgrounds + `RemoteViews` XML drawable resources (`res/drawable/widget_*.xml`) | Android XML VectorDrawable | Original |
| **Localized UI Strings** | Multi-language support (`English`, `Indonesian`, `Spanish`, etc.) | Extract hardcoded composable string literals into `res/values/strings.xml` + `values-<lang>/strings.xml` | Android XML String Resources | Original |
| **Real App Screenshots (Docs)** | Repository `README.md` showcase gallery | Capture real unlocked `JZMFHYPJNBBUEUGQ` / Pixel screens cleanly using `adb exec-out screencap -p` | Compressed WebP/PNG (`docs/screenshots/`) | Original |

---

## 3. Asset Budget & Packaging Guardrails
- Reference APK weighs **`~219 MB`** largely due to `196` bot PNGs, `154` sound files, React Native JS bundles (`courses`, `events`), Rive `.riv` binaries (`~32` native `.so` files), ads, and tracking SDKs.
- NIGHTFALL CHESS currently weighs **`68 MB`** (of which **`77 MB` uncompressed** is the single `arm64-v8a` Stockfish 17.1 NNUE binary!). Keeping avatars, banners, emblems, arrow overlays, and animations in **Compose `Canvas` & compact WebP** keeps APK growth minimal even if `armeabi-v7a` / `x86_64` Stockfish splits (`ABI Splits`) are added later via Android App Bundle or per-ABI builds.

---

## 4. Added Vectors & Verified File Paths (Overhaul + Phantom Ascension)

- **Piece Vectors (`84` files, `72dp` XML)**: `app/src/main/res/drawable/piece_{staunton,minimal,glass,obsidian,royal,pixel,nightfall}_{w,b}{p,n,b,r,q,k}.xml` — Original & CC0-base Nightfall vector assets (GPL-3.0 / CC0 1.0).
- **Update & Seasonal Event Badges (`5` files, `24dp` XML)**:
  - `app/src/main/res/drawable/ic_update_notification.xml` (Original GPL-3.0)
  - `app/src/main/res/drawable/ic_event_phantom.xml` (Original GPL-3.0)
  - `app/src/main/res/drawable/ic_event_dragon.xml` (Original GPL-3.0)
  - `app/src/main/res/drawable/ic_event_frost.xml` (Original GPL-3.0)
  - `app/src/main/res/drawable/ic_reward_chest.xml` (Original GPL-3.0)
