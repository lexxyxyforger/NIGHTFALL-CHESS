# NIGHTFALL CHESS 4.0.0: DESIGN SYSTEM

## 1. Visual Identity & Theme Tokens

- **Core Color Tokens**: Defined in [`Theme.kt`](app/src/main/java/com/nightfall/chess/ui/theme/Theme.kt) (`NfColors`), supporting Dark, Light, Follow System, and AMOLED Black modes, plus selectable accent themes (`Nightfall Purple`, `Electric Violet`, `Cobalt Blue`, `Emerald`, `Crimson`, custom hex).
- **Layout & Component Tokens**: Centralized in [`NightfallDesignTokens`](app/src/main/java/com/nightfall/chess/ui/theme/NightfallDesignComponents.kt):
  - Spacing: `SpaceXs = 4.dp`, `SpaceSm = 8.dp`, `SpaceMd = 12.dp`, `SpaceLg = 16.dp`, `SpaceXl = 24.dp`
  - Corner radii: `RadiusSm = 8.dp`, `RadiusMd = 12.dp`, `RadiusLg = 16.dp`, `RadiusPill = 24.dp`
  - Icon sizing: `IconSm = 16.dp`, `IconMd = 20.dp`, `IconLg = 24.dp`
  - Interactive touch minimum: `ActionButtonSize = 44.dp`

## 2. Reusable Chess & UI Components

Implemented in [`NightfallDesignComponents.kt`](app/src/main/java/com/nightfall/chess/ui/theme/NightfallDesignComponents.kt) and [`Components.kt`](app/src/main/java/com/nightfall/chess/ui/theme/Components.kt):

- **`PlayerInfoCard`**: Renders player avatar/emblem, name, rating, post-match ELO delta, check badge, captured material row (`CapturedPiecesRow`), active turn dot, and integrated `ChessClockCard`.
- **`ChessClockCard`**: Live remaining clock with active border pulse and low-time warning state.
- **`ChessBoardContainer`**: Framed surface around `InteractiveBoard` with rounded corners, hairline border, and clean elevation.
- **`EvaluationBar`**: Live centipawn/mate bar wrapping `EvalBarHorizontal`.
- **`MoveHistoryPanel`**: Expandable horizontal/vertical move strip with `|<`, `<`, `>`, `>|` navigation buttons, opening name pill, and move ply highlighting.
- **`IconActionButton` / `GameActionButton`**: 44dp accessible toolbar buttons with semantic content descriptions and disabled-state alpha feedback.
- **`MoveClassificationBadge`**: Color-coded icon badge for every `Label` enum state (`Brilliant`, `Great`, `Tricky`, `Best`, `Excellent`, `Good`, `Book`, `Inaccuracy`, `Mistake`, `Miss`, `Blunder`).
- **`BoardThemeCard` & `PieceSetCard`**: Interactive visual swatch/preview cards used across the Customization Center and Settings Board & Pieces studio.

## 3. Unified Icon Architecture (`NightfallIcons`)

All icons resolve through [`NightfallIcons.kt`](app/src/main/java/com/nightfall/chess/ui/theme/NightfallIcons.kt) using Material Symbols Rounded (`Icons.Rounded.*` and `Icons.AutoMirrored.Rounded.*`):

- `NightfallIcons.Gameplay` (FlipBoard, Takeback, Draw, Resign, First/Prev/Next/Last move, Rematch, Timer, Check, Checkmate)
- `NightfallIcons.Analysis` (Brilliant, Great, Best, Excellent, Good, BookMove, Inaccuracy, Mistake, Blunder, Miss, Evaluation, Engine, Variation)
- `NightfallIcons.Training` (Puzzle, PuzzleStreak, PuzzleRush, Opening, Endgame, Coordinates, Vision, Coach, Progress, Lessons)
- `NightfallIcons.Player` (Rating, League, Achievement, Xp, Streak, Trophy, Statistics, Profile, Play)
- `NightfallIcons.App` (Settings, SoundOn/Off, Accessibility, Notifications, Theme, Board, Pieces, Storage, Import, Export, Share, Copy)
