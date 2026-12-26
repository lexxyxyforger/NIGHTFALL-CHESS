# NIGHTFALL CHESS 4.0.0: ASSET SOURCE CATALOG

Every visual, icon, sound, engine, and dataset asset bundled in `com.nightfall.chess` works 100% offline with zero third-party network calls and documented licensing compatible with GPL-3.0.

---

## 1. Piece Set Assets (14 Complete 12-Piece Sets)

| Piece Set ID | Display Name | Format | Count | Source / Attribution | License |
|---|---|---|---|---|---|
| `neo` | Neo (`piece_w*.xml`, `piece_b*.xml`) | Android Vector XML (`72dp`) | 12 | RhosGFX vector contours | CC0 1.0 |
| `nightfall` | Nightfall Signature (`piece_nightfall_*.xml`) | Android Vector XML (`72dp`) | 12 | RhosGFX CC0 base contours + original Nightfall violet stroke/fill palette | CC0 1.0 + GPL-3.0 |
| `staunton` | Staunton (`piece_staunton_*.xml`) | Android Vector XML (`72dp`) | 12 | RhosGFX CC0 base contours + original ivory/walnut vector finish | CC0 1.0 + GPL-3.0 |
| `minimal` | Minimal (`piece_minimal_*.xml`) | Android Vector XML (`72dp`) | 12 | Original Bauhaus geometric silhouettes (`gen_piece_vectors.py`) | GPL-3.0 |
| `glass` | Glass (`piece_glass_*.xml`) | Android Vector XML (`72dp`) | 12 | RhosGFX CC0 base contours + specular cyan/indigo vector treatment | CC0 1.0 + GPL-3.0 |
| `obsidian` | Obsidian (`piece_obsidian_*.xml`) | Android Vector XML (`72dp`) | 12 | RhosGFX CC0 base contours + dark slate/amethyst vector finish | CC0 1.0 + GPL-3.0 |
| `royal` | Royal (`piece_royal_*.xml`) | Android Vector XML (`72dp`) | 12 | RhosGFX CC0 base contours + gilded ivory & charcoal vector finish | CC0 1.0 + GPL-3.0 |
| `pixel` | Pixel (`piece_pixel_*.xml`) | Android Vector XML (`72dp`) | 12 | Original 8-bit grid silhouettes (`gen_piece_vectors.py`) | GPL-3.0 |
| `classic` | Classic (`piece_classic_*.png`) | Raster PNG | 12 | Colin M.L. Burnett | GPL-2.0+ |
| `chessnut` | Tournament (`piece_chessnut_*.png`) | Raster PNG | 12 | Alexis Luengas | Apache 2.0 |
| `spatial` | Modern (`piece_spatial_*.png`) | Raster PNG | 12 | Maurizio Monge | MIT |
| `mono` | Shadow (`piece_mono_*.png`) | Raster PNG | 12 | Benoit Chupin | GPL-3.0+ |
| `merida` | Merida (`piece_merida_*.png`) | Raster PNG | 12 | Armando Hernandez Marroquin | GPL-2.0+ |
| `warm` | Warm Organic (`piece_warm_*.png`) | Raster PNG | 12 | RhosGFX | CC0 1.0 |

## 2. UI Iconography & Classification Badges

- **Icon Family**: Material Symbols Rounded (`androidx.compose.material:material-icons-extended`) via [`NightfallIcons`](app/src/main/java/com/nightfall/chess/ui/theme/NightfallIcons.kt).
  - Source: Google Material Icons
  - License: Apache License 2.0
- **Move Classification Badges**: Vector + badge shapes drawn declaratively in [`MoveClassificationBadge`](app/src/main/java/com/nightfall/chess/ui/theme/NightfallDesignComponents.kt) mapping every `Label` enum value (`Brilliant`, `Great`, `Tricky`, `Best`, `Excellent`, `Good`, `Book`, `Inaccuracy`, `Mistake`, `Miss`, `Blunder`).
  - License: GPL-3.0 (Original NIGHTFALL CHESS Compose code)

## 3. Original Nightfall Branding Artworks

- `app/src/main/assets/art/nf_hero_strategist.webp` (512x512 WebP)
- `app/src/main/assets/art/nf_crest_ultimate.webp` (512x512 WebP)
- `app/src/main/assets/art/nf_emblem_badge.webp` (512x512 WebP)
- Metadata catalog: `app/src/main/assets/asset_manifest.json`
- License: Original NIGHTFALL CHESS project artwork (GPL-3.0)

## 4. Bundled Offline Engine & Datasets

- **Stockfish 17.1 Native Engine** (`app/src/main/jniLibs/arm64-v8a/libstockfish.so`): GPL-3.0
- **Lichess Tactical Puzzle Database** (`app/src/main/assets/puzzles.dat`, 46,345 curated positions): CC0 1.0
- **Lichess Opening ECO Book** (`app/src/main/assets/openings.tsv`, 7,981 lines): CC0 1.0
- **Typography**: Montserrat & Roboto families: SIL Open Font License 1.1
