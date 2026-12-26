# Installation Guide — NIGHTFALL CHESS

## System Requirements

- **Operating System**: Android 8.0 Oreo (`API 26`) or newer
- **CPU Architecture**: `arm64-v8a` (64-bit ARM — required for bundled Stockfish 17.1)
- **Internet Connection**: Not required for core gameplay, bots, puzzles, training, analysis, ranked progression, events, or Chess Pass. Only optional GitHub update checks use the network.
- **Storage**: ~100 MB free space recommended for the APK and local game/analysis database.

---

## 1. Install from GitHub Releases (Recommended)

The latest **published** GitHub Release currently available is **`1.3.0`** (`NIGHTFALL CHESS V1.3.0`):

1. Open the [Releases page](https://github.com/lexxyxyforger/NIGHTFALL-CHESS/releases).
2. Download `nightfall-chess.apk` (`70,430,760` bytes) from release tag `1.3.0`.
3. *(Optional)* Verify the SHA-256 checksum before installing:
   ```bash
   sha256sum nightfall-chess.apk
   # Expected for v1.3.0:
   # d4b8a96b2d114025994da9a393d400ee082e1429cc0af7d7b211a49932cd946d
   ```
4. Tap the APK on your Android device and allow installation from your browser/file manager when prompted.

> Source code on `main` is currently at **`4.0.0` (`versionCode = 6`)**. When a `4.0.0` GitHub Release APK is published, it will appear on the same Releases page and be detected automatically by the in-app Update Center.

---

## 2. Upgrading Without Losing Data

Always install newer releases signed with the same key **over** the existing installation rather than uninstalling first. Room schema migrations (`1→7`) and Preferences DataStore preserve:

- Player profile, avatars, banners, XP, and coins
- Bullet/Blitz/Rapid/Classical/Puzzle ratings and history
- Saved games, PGNs, and Game Review analyses
- Event progress, Chess Pass tiers, and claimed rewards
- All settings preferences

---

## 3. Install via ADB (Developers)

```bash
adb devices
adb install -r nightfall-chess.apk
```
