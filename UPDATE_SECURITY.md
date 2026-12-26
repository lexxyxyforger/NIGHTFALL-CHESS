# NIGHTFALL CHESS: UPDATE SECURITY & TRUST MODEL

## 1. Threat Boundaries & Transport Controls

All remote GitHub JSON and APK download URLs are treated as untrusted external input:
- **HTTPS Only**: Plaintext `http://` URLs and URI userInfo injections are rejected by `UpdateSecurity.isAllowedUrl()`.
- **Strict Repository Allowlist**:
  - Release JSON endpoints must start with `https://api.github.com/repos/lexxyxyforger/NIGHTFALL-CHESS/`
  - Canonical manifest must start with `https://raw.githubusercontent.com/lexxyxyforger/NIGHTFALL-CHESS/`
  - APK downloads and release links must originate from `https://github.com/lexxyxyforger/NIGHTFALL-CHESS/releases/...`
- **Strict Schema Validation**: Rejects missing/unsupported `schemaVersion`, wrong `applicationId`, non-positive `versionCode`, malformed URLs, or placeholder checksums (`REPLACE_WITH_REAL_SHA256`).

## 2. Integrity vs. Publisher Authenticity (Critical Distinction)

> **Important Security Note**: Comparing an APK's SHA-256 digest against a `sha256` value fetched from the same GitHub origin detects **accidental download corruption** or CDN truncation, **not** compromise of the upstream metadata source itself.

Publisher authenticity for NIGHTFALL CHESS updates is anchored by two complementary layers:
1. **Android Signing Certificate Continuity (Hardware-Enforced at OS Level)**: Before invoking Android's Package Installer, `UpdateDownloadManager.verifyDownloadedApkFile()` extracts the candidate APK's `GET_SIGNING_CERTIFICATES` SHA-256 fingerprint via `PackageManager.getPackageArchiveInfo()` and verifies it matches the **currently installed** `com.nightfall.chess` signing certificate (`verifyApkPackageCompatibility`). Even a modified APK from a compromised URL is refused before installation begins, and Android itself enforces signature equality to preserve local Room SQLite & DataStore data.
2. **Optional Asymmetric Manifest Signature**: `UpdateSecurity.verifyManifestSignature()` supports ECDSA P-256 (`SHA256withECDSA`) verification over canonical manifest fields when `pinnedManifestPublicKeyBase64` is configured (`signatureBase64` in `update.json`).

## 3. Downgrade & Installation Safeguards

- `versionCode <= BuildConfig.VERSION_CODE` is rejected prior to downloading and again upon APK inspection.
- No silent installation or background binary execution occurs; users must explicitly confirm via Android's `ACTION_VIEW` Package Installer (with `FileProvider` scoped URI grant and Android `canRequestPackageInstalls()` permission handling).
- No keystore files, keystore passwords, or private signing keys are ever committed inside the source tree.
