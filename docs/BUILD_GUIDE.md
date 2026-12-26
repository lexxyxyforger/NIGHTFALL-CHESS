# Build Guide — NIGHTFALL CHESS

This guide covers building, testing, and signing NIGHTFALL CHESS from source.

---

## 1. Prerequisites

- **JDK**: Java 17
- **Android SDK**: `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`
- **Gradle**: `9.1.0` (configured via wrapper; run `./gradlew`)
- **Required Native Binary**: `app/src/main/jniLibs/arm64-v8a/libstockfish.so` (Stockfish 17.1 for `arm64-v8a`). The `preBuild` task in `app/build.gradle.kts` stops the build with a clear error if this file is absent.
- **Local SDK Config**: Create `local.properties` (ignored by Git) with your `sdk.dir=/path/to/Android/Sdk`.

---

## 2. Standard Commands

Run all commands from the repository root (`nightfall-chess/`):

### Unit Tests & Debug Build

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

- Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`
- Latest verified test run: `18` test classes, `82/82` passed, `0` skipped, `0` failed.
- Lint HTML report: `app/build/reports/lint-results-debug.html`

### Release Build

Run release builds **after** debug builds finish to avoid parallel KSP schema export races on `app/schemas/.../7.json`:

```bash
./gradlew assembleRelease
```

- Release APK output: `app/build/outputs/apk/release/app-release.apk`
- Release builds enable R8 minification (`isMinifyEnabled = true`) and resource shrinking (`isShrinkResources = true`).

---

## 3. Release Signing (Optional Environment Variables)

`app/build.gradle.kts` reads signing credentials strictly from environment variables (never commit keystores or passwords):

```bash
export RELEASE_STORE_FILE="/path/to/release.jks"
export RELEASE_STORE_PASSWORD="..."
export RELEASE_KEY_ALIAS="..."
export RELEASE_KEY_PASSWORD="..."
./gradlew assembleRelease
```

If `RELEASE_STORE_FILE` is not set, Gradle falls back to the local debug signing config for testing convenience.

---

## 4. Device Installation (Developer)

Install or upgrade in place without losing local Room/DataStore data:

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

Verify installed version:

```bash
adb shell dumpsys package com.nightfall.chess | grep -E "versionCode|versionName"
```
