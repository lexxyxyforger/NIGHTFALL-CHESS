# NIGHTFALL CHESS: GITHUB UPDATE SYSTEM ARCHITECTURE

**Application**: `NIGHTFALL CHESS` (`com.nightfall.chess`)  
**Repository**: `https://github.com/lexxyxyforger/NIGHTFALL-CHESS`  
**Minimum SDK**: API `26` | **Target SDK**: API `35`

---

## 1. Offline-First Design Philosophy

NIGHTFALL CHESS remains completely playable without internet access. Stockfish 17.1, 109 bots, 46,345 tactical puzzles, 9 variants, Room SQLite game history, and DataStore preferences have zero network dependency.  
Networking for the GitHub Update Center is strictly isolated in:
- `core/update/`: Pure Kotlin models, URL/schema validation, cross-verification, throttling, and exponential backoff (`UpdateModels.kt`, `UpdateSecurity.kt`, `UpdateChecker.kt`).
- `data/update/`: `GitHubReleaseApi.kt`, `UpdateDownloadManager.kt`, `UpdateConnectivityMonitor.kt`, and `UpdateRepository.kt`.
- `work/`: `UpdateWorker.kt` (WorkManager periodic task).
- `ui/notifications/`: `UpdateNotificationManager.kt` (`nightfall_updates` channel + `UpdateActionReceiver`).
- `ui/screens/update/`: `UpdateCenterScreen.kt`.

## 2. Two-Source GitHub Distribution Model

1. **Latest GitHub Release API**:
   `https://api.github.com/repos/lexxyxyforger/NIGHTFALL-CHESS/releases/latest`
2. **Canonical Update Manifest**:
   `https://raw.githubusercontent.com/lexxyxyforger/NIGHTFALL-CHESS/main/update.json`

Comparison ALWAYS relies strictly on numeric `versionCode` (`BuildConfig.VERSION_CODE`), never alphabetical `versionName`. Both payloads are cross-verified (`apkUrl`, `releaseUrl`, `tagName`, and optional `digest`) before advertising an update.

## 3. Update Triggers & Lifecycle

- **App Launch / Foreground Resume**: `MainActivity` observes `Lifecycle.Event.ON_START` and calls `vm.checkUpdatesOnForeground()` (throttled to `updateCheckIntervalHours`, default `12h`).
- **Connectivity Restoration**: `UpdateConnectivityMonitor` listens for both `NET_CAPABILITY_INTERNET` and `NET_CAPABILITY_VALIDATED` so offline Wi-Fi or captive portals do not produce false errors.
- **Periodic Background Check**: `UpdateWorker` schedules a WorkManager task every 12h (or 24h / 48h per user setting) constrained to `NetworkType.CONNECTED` and healthy battery.
- **Manual Check**: Users can force an immediate refresh inside `Nightfall Update Center` or `Settings > Notifications & Updates`.

## 4. Non-Intrusive UX & Notifications

- Active matches (`Routes.LIVE_GAME`) are never interrupted by modal update dialogs; instead a slim dismissible top strip indicates an available update until the match ends.
- Notification channel `nightfall_updates` (`Nightfall Updates`) respects Android 13+ `POST_NOTIFICATIONS`, user mute/opt-out toggles, and persists `lastNotifiedVersionCode` in DataStore so duplicate alerts never re-fire for the same build.
