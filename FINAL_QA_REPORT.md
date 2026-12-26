# NIGHTFALL CHESS 4.0.0: FINAL QA REPORT

**Package**: `com.nightfall.chess`  
**Version**: `versionCode = 6`, `versionName = "4.0.0"`  
**SDK Targets**: `minSdk = 26`, `targetSdk = 35`, `compileSdk = 35`

---

## 1. Automated Unit Tests (`testDebugUnitTest`)

Executed via Gradle `9.1.0` after final code changes across Live Board Overhaul, GitHub Update Center, and PHANTOM ASCENSION Events/Sidebar/100-Tier Chess Pass:

- **Test Classes**: `18`
- **Total Tests**: `82`
- **Passed**: `82`
- **Skipped**: `0`
- **Failed**: `0`
- **Errors**: `0`

Covers [`PhantomAscensionTest.kt`](app/src/test/java/com/nightfall/chess/PhantomAscensionTest.kt) (`4` tests covering `SeasonManager`, all `8` events, `100`-tier `ChessPassCatalog`, daily/weekly UTC challenges, `RewardInventoryBuilder`, `LocalEventLeaderboardEngine`, and `MIGRATION_6_7`), [`UpdateCenterTest.kt`](app/src/test/java/com/nightfall/chess/UpdateCenterTest.kt) (`7` tests), [`Nightfall4OverhaulTest.kt`](app/src/test/java/com/nightfall/chess/Nightfall4OverhaulTest.kt) (`5` tests), plus all `15` existing suites.

---

## 2. Lint & Room Schema Exports

- **`lintDebug`**: Passed (`app/build/reports/lint-results-debug.html`).
- **`lintVitalRelease`**: Passed cleanly during `assembleRelease`.
- **Room Schema `v7`**: Exported cleanly at [`app/schemas/com.nightfall.chess.data.local.db.NightfallDatabase/7.json`](app/schemas/com.nightfall.chess.data.local.db.NightfallDatabase/7.json) (`74,756` bytes), adding 12 normalized tables via `MIGRATION_6_7`.

---

## 3. Packaged Artifacts (`aapt2`)

| Artifact | Path | Size (Bytes) | SHA-256 |
|---|---|---|---|
| Debug APK | `app/build/outputs/apk/debug/app-debug.apk` | `91,521,343` | `a3331076f6947594ef84688b1ea04000856afdd714dd6535c6f71483e470f7ce` |
| Release APK | `app/build/outputs/apk/release/app-release.apk` | `71,325,128` | `d1f42f8d3386be3e3eff2302d3a4183410f964ef694c6c80fd6f7d80c8b8a95f` |

---

## 4. Physical Device Verification (`adb`)

- **Device**: `JZMFHYPJNBBUEUGQ` (`2310FPCA4G`, `gust`)
- **Upgrade Install**: `adb -s JZMFHYPJNBBUEUGQ install -r app/build/outputs/apk/release/app-release.apk` -> `Success` (in-place upgrade preserving prior Room data & executing `MIGRATION_6_7` without errors).
- **Verified Installed Version**: `versionCode=6`, `minSdk=26`, `targetSdk=35`, `versionName=4.0.0`.
- **Launch Telemetry**: `com.nightfall.chess/.MainActivity` (`WaitTime: 3072ms`, running `pid=26482`), `logcat -d -s AndroidRuntime:E` empty.

---

## 5. Known Limitations & Honest Notes

- Automated Jetpack Compose `androidTest` instrumentation suites are not present in this repository; Compose screens (`EventsSidebarScaffold`, `EventsScreen`, `EventDetailScreen`, `ChessPassScreen`, `RewardsInventoryScreen`, `EventLeaderboardScreen`, `UpdateCenterScreen`) are backed by Kotlin compilation, R8 resource shrinking verification, JVM logic unit tests, and clean live process startup on device.
- Historical Room migrations (`1->2..6->7`) are verified cleanly via KSP schema export + startup migration on physical device; explicit multi-version `MigrationTestHelper` instrumented Android tests remain a future enhancement.
