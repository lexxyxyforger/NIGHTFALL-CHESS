# NIGHTFALL CHESS: DEVELOPER RELEASE PUBLISHING GUIDE

**Target Repository**: `https://github.com/lexxyxyforger/NIGHTFALL-CHESS`  
**Gradle Configuration**: [`app/build.gradle.kts`](app/build.gradle.kts)

> **Strict Publishing Order**: Never publish `update.json` before creating the GitHub Release and verifying its uploaded `nightfall-chess.apk` asset and SHA-256 digest.

---

## Step-by-Step Release Checklist

### 1. Increment Authoritative Version in Gradle
Edit [`app/build.gradle.kts`](app/build.gradle.kts):
- Increment `versionCode` by `1` (currently `6`). Never reuse or lower `versionCode`.
- Set `versionName` cleanly (for example `"4.1.0"`).

### 2. Run Automated Tests, Lint & Signed Release Build
```bash
cd ~/Documents/SonderChess/nightfall-chess
export RELEASE_STORE_FILE=/secure/path/to/nightfall-release.jks
export RELEASE_STORE_PASSWORD="..."
export RELEASE_KEY_ALIAS="..."
export RELEASE_KEY_PASSWORD="..."

JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 \
/home/nightfall/.gradle/wrapper/dists/gradle-9.1.0-all/7wzd0jkjit61aq2p43wpjgij9/gradle-9.1.0/bin/gradle \
--no-daemon --max-workers=2 testDebugUnitTest lintDebug assembleRelease
```
> Always reuse the exact same production release keystore so existing players keep their saved Room database, achievements, games, and ratings on update.

### 3. Prepare & Hash Official APK Asset
```bash
cp app/build/outputs/apk/release/app-release.apk nightfall-chess.apk
sha256sum nightfall-chess.apk
wc -c nightfall-chess.apk
```
Confirm package identity and version metadata with `aapt2`:
```bash
~/Android/Sdk/build-tools/36.0.0/aapt2 dump badging nightfall-chess.apk | head -n 5
```

### 4. Publish GitHub Release
1. Tag and create a Release on `lexxyxyforger/NIGHTFALL-CHESS` (e.g., `v4.1.0`).
2. Upload `nightfall-chess.apk` (exact filename required by default preference matching).
3. Enter concise markdown release notes (`- ...` bullets are rendered directly inside the in-app Update Center).
4. Publish the Release (not Draft / Prerelease for stable rollout).

### 5. Update `update.json` in `main` Branch
Populate `update.json` at repository root matching exact release numbers, URLs, and observed `sha256sum`:
```json
{
  "schemaVersion": 1,
  "applicationId": "com.nightfall.chess",
  "versionName": "4.1.0",
  "versionCode": 7,
  "mandatory": false,
  "minimumSupportedVersion": 6,
  "title": "NIGHTFALL CHESS 4.1.0",
  "releaseNotes": [
    "Release highlight 1",
    "Release highlight 2"
  ],
  "apkUrl": "https://github.com/lexxyxyforger/NIGHTFALL-CHESS/releases/download/v4.1.0/nightfall-chess.apk",
  "releaseUrl": "https://github.com/lexxyxyforger/NIGHTFALL-CHESS/releases/tag/v4.1.0",
  "apkSha256": "<64-char lowercase sha256 from step 3>",
  "apkSizeBytes": 71094191,
  "publishedAt": "2026-12-27T00:00:00Z"
}
```

### 6. End-to-End Post-Publish Verification
```bash
curl -sSfL https://api.github.com/repos/lexxyxyforger/NIGHTFALL-CHESS/releases/latest | head -n 25
curl -sSfL https://raw.githubusercontent.com/lexxyxyforger/NIGHTFALL-CHESS/main/update.json
```
Confirm `tag_name`, `browser_download_url`, `html_url`, `versionCode`, and `apkSha256` match completely.
