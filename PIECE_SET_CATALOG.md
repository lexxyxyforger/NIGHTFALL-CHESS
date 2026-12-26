# NIGHTFALL CHESS 4.0.0: PIECE SET CATALOG

Implemented in [`BoardThemes.kt`](app/src/main/java/com/nightfall/chess/ui/theme/BoardThemes.kt), NIGHTFALL CHESS bundles **14 complete 12-piece sets** (6 White + 6 Black pieces: Pawn, Knight, Bishop, Rook, Queen, King). All new 4.0.0 sets are stored as crisp 72dp XML vectors (`app/src/main/res/drawable/piece_<set>_*.xml`) for distortion-free rendering on high-DPI displays.

| # | Set ID | Display Name | Style Tag | Format | Files Pattern |
|---|---|---|---|---|---|
| 1 | `neo` | Neo | Clean Vector · CC0 | XML Vector (72dp) | `piece_{w,b}{p,n,b,r,q,k}.xml` |
| 2 | `nightfall` | Nightfall Signature | Signature Amethyst · GPL-3.0 | XML Vector (72dp) | `piece_nightfall_{w,b}*.xml` |
| 3 | `staunton` | Staunton | Ivory & Walnut · GPL-3.0 | XML Vector (72dp) | `piece_staunton_{w,b}*.xml` |
| 4 | `minimal` | Minimal | Bauhaus Geometric · GPL-3.0 | XML Vector (72dp) | `piece_minimal_{w,b}*.xml` |
| 5 | `glass` | Glass | Specular Crystal · GPL-3.0 | XML Vector (72dp) | `piece_glass_{w,b}*.xml` |
| 6 | `obsidian` | Obsidian | Faceted Slate · GPL-3.0 | XML Vector (72dp) | `piece_obsidian_{w,b}*.xml` |
| 7 | `royal` | Royal | Gilded Ivory & Ebony · GPL-3.0 | XML Vector (72dp) | `piece_royal_{w,b}*.xml` |
| 8 | `pixel` | Pixel | 8-Bit Grid · GPL-3.0 | XML Vector (72dp) | `piece_pixel_{w,b}*.xml` |
| 9 | `classic` | Classic | Tournament Outline · GPL-2.0+ | PNG | `piece_classic_{w,b}*.png` |
| 10 | `chessnut` | Tournament | Woodgrain Carved · Apache 2.0 | PNG | `piece_chessnut_{w,b}*.png` |
| 11 | `spatial` | Modern | Sculpted 3D · MIT | PNG | `piece_spatial_{w,b}*.png` |
| 12 | `mono` | Shadow | High-Contrast Mono · GPL-3.0+ | PNG | `piece_mono_{w,b}*.png` |
| 13 | `merida` | Merida | Editorial Staunton · GPL-2.0+ | PNG | `piece_merida_{w,b}*.png` |
| 14 | `warm` | Warm Organic | Soft Contours · CC0 1.0 | PNG | `piece_warm_{w,b}*.png` |

> In addition, anime-inspired colorized board accents are layered dynamically in `ChessBoard.kt` via `CustomizationCatalog.animePieceThemes` when enabled in the Customization Center.
