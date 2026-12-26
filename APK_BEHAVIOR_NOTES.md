# APK Behavior Notes — Static & Structural Observations (`Chess v4.10.20`)

> **Safety & Legal Boundary**:
> All observations below were obtained strictly through **read-only static inspection** (`aapt2 dump badging`, `aapt2 dump xmltree AndroidManifest.xml`, `unzip -l`, `apksigner verify`) of `Chess v4.10.20-googleplay - Premium.apk`. The APK was **not** installed, **not** executed, **not** patched, and no assets, code, or private tokens were extracted or reused.

---

## 1. Metadata & Packaging Summary
- **Package ID**: `com.chess`
- **Version**: `4.10.20-googleplay` (`versionCode = 280085`)
- **SDK Levels**: `minSdk = 28`, `compileSdk = 36`, `targetSdk = 36`
- **Signature Observation**: Signed with a third-party certificate (`CN=Hemant Singh Raghuvanshi, OU=ELA, O=ELA OFFICIAL`) rather than an original vendor release key, confirming untrusted repackaging—reinforcing the decision never to execute it on target devices.
- **Native Libraries (`lib/arm64-v8a/` & 3 sibling ABIs)**: `32` `.so` files per ABI, including `libhermesvm.so`, `libreactnative.so`, `librive-android.so`, `libcee.so` / `libcee_driver.so` (native C++ chess/engine layer), `libmmkv.so`, Firebase Crashlytics, and Approov integrity hooks.

## 2. Observable Navigation & Interaction Flows (From Manifest Activities & Layout Resources)
- **Play Hub (`fragment_home_play.xml`, `NewGameActivity`, `BotGameSetupActivity`, `CustomGameActivity`)**:
  - Splits quick game entry clearly into tiles (`item_home_play_tile.xml`, `item_home_play_challenge_tile.xml`, `item_home_play_puzzle_path_tile.xml`), separates Bot Groups (`bot_groups.pb`) from Pass & Play (`PassAndPlayActivity`), Custom Position Setup (`CustomPositionActivity`), and Material Odds (`OddsActivity`).
- **Live Gameplay UX (`content_chessboard.xml`, `BotGameActivityV2`, `PassAndPlayActivity`)**:
  - Supports instant tap/drag interactions, pre-moves during opponent think time, interactive animated emoji badges (`item_player_animated_emoji.xml`), conditional moves UI for daily turns (`item_conditional_moves_move_history_row.xml`), and clean landscape layouts (`content_*_landscape_side.xml`).
- **Coach Integration (`layout_chessboard_coach.xml`, `view_coach_top.xml`, `SelectCoachActivity`, `GuidedCoachGameActivity`)**:
  - Mounts a dedicated coach strip directly above the board with selectable coach avatars (`15` in `assets/coaches_avatars/`), per-context nudges (`res/raw/coach_nudge_presentation_*.pb` for puzzles, lessons, play coach, and review), and coach preference settings.
- **Game Review & Post-Game Counter (`GameReviewActivity`, `view_quick_analysis_progress.xml`, `view_analysis_move_details.xml`, `dialog_game_review_settings.xml`)**:
  - Immediately displays a quick post-game evaluation counter before entering full review; Review displays score progress dots, move classification badges, accuracy breakdown, retry mistakes, and interactive analysis continuation views.
- **Training Ecosystem**:
  - **Puzzles**: Dedicated entry points for Rated, Learning/Themed, Rush (`RushPuzzlesGameActivity` + multi-page summary `view_rushover_page_1/2.xml` + `RecentRushReviewActivity` + strikes HUD), Puzzle Battle, Daily Puzzle + Calendar selector (`dialog_daily_puzzle_calendar.xml`), Streak (`StreakActivity`), and Puzzle Path progression tiles.
  - **Solo Chess**: Self-contained elimination mode (`SoloChessSetupActivity`, `SoloChessPracticeActivity`, `SoloChessChallengeActivity`).
  - **Vision / Coordinate Speed**: Dedicated `VisionActivity` separate from conceptual lessons.
  - **Endgames & Lessons**: Thematic categories (`item_endgame_theme.xml`, `item_endgame_category.xml`), separate Practice vs Challenge modes, Lesson search & filter chips (`item_lesson_search.xml`, `item_lesson_filters.xml`), and "Next Recommended Lesson" card.
- **Comparison & Share Sheet (`CompareActivity`, `CustomShareSheetActivity`, `image_share_filepaths.xml`)**:
  - Allows comparing stats side-by-side in structured rows (`row_compare_header.xml`, `row_compare_item.xml`) and sharing rich visual outputs via `FileProvider`.
- **Android Widgets (`res/xml/*_widget_info.xml`)**:
  - Provides small & large home-screen widgets for Play, Daily Puzzle, and Streak continuity.

## 3. Online-Dependent vs Local Capabilities
- **Online-Required Modules (Excluded from Nightfall Parity)**:
  - Live PvP sockets (`RealGameActivity`, `LiveGameSeekV6Activity`), Server Correspondence (`DailyGameActivity`), Auth (`AnyFactorLoginActivity`, `SignupActivity`), Friends/Contacts/Facebook, Messaging/Forums, Ads/Billing/Paywalls (`monetization_*.riv`, `AdActivity`, `PaywallActivity`), React Native Clubs/Events/Courses micro-frontends (`assets/events/`, `assets/courses/`), and Video streaming (`ExoPlayer` / `ChessTvActivity`).
- **Offline-Compatible Mechanics Adapted for Nightfall**:
  - Pre-moves, Solo Chess elimination rules, Coordinate Reflex timed sprints, multi-factor Brilliant checks + interactive PV continuation playback, user board markup arrows, Daily Puzzle calendar picker, Coach persona presets, Categorized Endgame Practice vs Challenge, Custom Repertoire saving/drilling, and Side-by-Side Stat Comparison.
