# NIGHTFALL CHESS 4.0.0: BOARD THEME CATALOG

Implemented in [`BoardThemes.kt`](app/src/main/java/com/nightfall/chess/ui/theme/BoardThemes.kt), every board theme provides seven semantic color properties (`light`, `dark`, `coordinateOnLight`, `coordinateOnDark`, `lastMoveTint`, `selectedTint`, `legalHintColor`, `checkColor`) consumed by [`ChessBoard.kt`](app/src/main/java/com/nightfall/chess/ui/board/ChessBoard.kt) and [`BoardThemeCard`](app/src/main/java/com/nightfall/chess/ui/theme/NightfallDesignComponents.kt).

## Registered Board Themes (28 Distinct Presets + Custom Slot)

| # | Theme ID | Display Name | Light Hex | Dark Hex | Aliases Supported |
|---|---|---|---|---|---|
| 1 | `tournament` | Classic Green | `#EEEED2` | `#769656` | `classic_green` |
| 2 | `blue` | Tournament Blue | `#DEE3E6` | `#4B7399` | `tournament_blue` |
| 3 | `brown` | Tournament Brown | `#F0D9B5` | `#B58863` | `tournament_brown` |
| 4 | `wooden_oak` | Wooden Oak | `#EAD3AC` | `#9F7143` | - |
| 5 | `walnut` | Walnut | `#DCC3A1` | `#784E32` | - |
| 6 | `marble` | Marble White | `#F5F5F7` | `#8B8E9B` | `marble_white` |
| 7 | `obsidian_violet` | Obsidian Violet | `#DFDBF2` | `#5D4B9E` | Default fallback |
| 8 | `dusk_amethyst` | Midnight Purple | `#C8BEDE` | `#422C6B` | `midnight_purple` |
| 9 | `neon_cyber` | Neon Cyber | `#232946` | `#5B21B6` | `neon_cyber` |
| 10 | `black_slate` | Carbon Black | `#6B7280` | `#1F222A` | `carbon_black` |
| 11 | `ice` | Arctic Ice | `#EAF4FB` | `#6D96B8` | `arctic_ice` |
| 12 | `emerald_night` | Emerald Forest | `#D6E6DA` | `#245B43` | `emerald_forest` |
| 13 | `crimson_dark` | Crimson Night | `#EED3CD` | `#8C2D2B` | `crimson_night` |
| 14 | `sandstone` | Desert Sand | `#F3E6CE` | `#C29E6E` | `desert_sand` |
| 15 | `newyear_gold` | Royal Gold | `#F4E7C5` | `#3E3156` | `royal_gold` |
| 16 | `ocean` | Ocean Blue | `#DAEBF2` | `#275D7D` | `ocean_blue` |
| 17 | `rose_quartz` | Sakura | `#FCE7F0` | `#B55D7E` | `sakura` |
| 18 | `galaxy` | Galaxy | `#3B3363` | `#15122B` | - |
| 19 | `minimal_stone` | Minimal Gray | `#E9EBEF` | `#9EA4B0` | `minimal_gray` |
| 20 | `nightfall_signature` | Nightfall Signature | `#CEC4E8` | `#281B49` | - |
| 21 | `colorblind` | Colorblind Safe (Blue/Sand) | `#F3EAD8` | `#2B6CB0` | Colorblind override |
| 22 | `midnight_slate` | Midnight Slate | `#BCC6D6` | `#39445A` | - |
| 23 | `coral` | Sunset Coral | `#F7D6B0` | `#D4743A` | - |
| 24 | `cherry` | Cherrywood | `#F0C9A0` | `#8C3524` | - |
| 25 | `cb_blue` | Colorblind Blue | `#DCE9F7` | `#3B78B5` | - |
| 26 | `cb_orange` | Colorblind Orange | `#FBE8D3` | `#D2792B` | - |
| 27 | `cb_high_contrast` | High Contrast | `#FFFFFF` | `#1F2937` | - |
| 28 | `christmas_frost` | Christmas Frost | `#F2F7F4` | `#1D5E43` | - |
| Custom | `custom` | Custom Palette | User Hex | User Hex | Stored in DataStore |
