# NIGHTFALL CHESS 4.0.0: PHANTOM ASCENSION EVENT SYSTEM

## 1. 50-Day Season Architecture (`SeasonManager`)

- **Season**: `PHANTOM ASCENSION` (`season_phantom_ascension`, Season `1`)
- **Subtitle**: `50 DAYS OF CHESS`
- **Schedule**: Deterministic UTC epoch-day calendar (`2026-12-01` UTC through `2027-01-19` UTC, inclusive `50` days).
- **Tamper Resilience vs Security**: Monotonic `highestSeenTimestampMs` prevents casual device-clock rollback from reopening expired/archived windows; documented honestly as local tamper detection rather than cryptographic server enforcement.
- **Archived Seasons**: Pre-season `OBSIDIAN PROLOGUE` (`2026-11-01` to `2026-11-30`) is preserved cleanly as read-only season history.

## 2. Eight Simultaneous Events (`PhantomEventsCatalog`)

1. **Phantom Arena (`ev_phantom_arena`)**: Rated bot wins & streak ladder.
2. **Puzzle Rush Championship (`ev_puzzle_rush_champ`)**: Clean tactical solves & Puzzle Rush best thresholds.
3. **Knight's Trial (`ev_knights_trial`)**: Diverse tactical motifs (forks, pins, skewers, discovered attacks, mates).
4. **Golden Gambit (`ev_golden_gambit`)**: Rapid, Blitz, Bullet circuit completions + wins/draws.
5. **Blitz Overdrive (`ev_blitz_overdrive`)**: High-tempo Blitz wins & Bullet speed runs.
6. **Frozen Kingdom (`ev_frozen_kingdom`)**: Winter Frost board & frame objectives (Days 1-40).
7. **Dragon's Gambit (`ev_dragons_gambit`)**: 3-stage AI Boss Raid (`Ignis Whelp 1050`, `Obsidian Wyrm 1450`, `Vaelgor the Eternal 1900`) with shared Boss HP bar & direct battle launchers.
8. **Nightfall Grand Finale (`ev_grand_finale`)**: Late-season combined milestone capstone (Days 20-50).

## 3. Daily & Weekly UTC Challenges + Local Leaderboard

- **Daily Challenges (`SeasonChallengeEngine.dailyPool`)**: 6 rotating/daily goals anchored to UTC epoch day (`00:00 UTC` reset; never resets on app restart).
- **Weekly Challenges (`SeasonChallengeEngine.weeklyPool`)**: 6 weekly endurance milestones anchored to UTC week number (`SeasonManager.weekNumberUtc`).
- **Offline Leaderboard (`LocalEventLeaderboardEngine`)**: Ranks on-device profiles alongside deterministic Phantom Ascension rivals across Event Points, Pass XP, Puzzle Best, Win Streak, and Boss Stages, with `FutureOnlineLeaderboardProvider` reserved cleanly as a zero-dependency interface.

## 4. Responsive Events Sidebar (`EventsSidebarScaffold`)

- Persistent docked left navigation rail on expanded screens (`>= 840dp`) and full Material 3 modal drawer on phones, featuring live indicator pulse, active event count badge, unclaimed rewards dot, and live season countdown.
