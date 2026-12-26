# NIGHTFALL CHESS 4.0.0: 100-TIER CHESS PASS DESIGN

## 1. Free-to-Play Offline Progression Philosophy

- **Track**: 100 tiers (`1..100`), 100% Free Track open to every player.
- **No Pay-to-Win**: Zero paid tiers, zero microtransactions, zero gameplay stat boosts.
- **Progression Formula (`ChessPassCatalog`)**:
  - Tiers `1–10`: `100` XP per tier
  - Tiers `11–30`: `150` XP per tier
  - Tiers `31–60`: `200` XP per tier
  - Tiers `61–90`: `260` XP per tier
  - Tiers `91–100`: `320` XP per tier (Total cumulative for Tier `100`: `21,000` Pass XP)

## 2. Signature Milestones

| Tier | Unlock | Category | Linked Cosmetic / Reward |
|---|---|---|---|
| **1** | Starter Pouch & Spark Emoji | Emoji + Currency | `spark` emote + `100` Coins |
| **5** | Phantom Apprentice Avatar | Avatar | `av_005` portrait |
| **10** | Violet Halo Frame | Frame | `violet_halo` frame |
| **20** | Obsidian Violet Board | Chessboard | `obsidian_violet` theme |
| **30** | Staunton Sculpted Pieces | Chess Pieces | `staunton` 12-piece vector set |
| **40** | Marble Acoustic Pack | Sound Pack | `marble` sound profile |
| **50** | Mid-Season Phantom Tactician | Avatar + Currency | `av_050` + `250` Coins |
| **60** | Champion Confetti Victory | Effect | `CONFETTI` victory banner |
| **70** | Phantom Tactician Title | Profile Title | `"Phantom Tactician"` |
| **80** | Galaxy Nebula Board | Chessboard | `galaxy` cosmic board |
| **90** | Championship Crown Frame | Frame + Currency | `gold_crown` + `300` Coins |
| **100** | **PHANTOM ASCENDANT Collection** | Master Bundle | `nightfall` signature set + `1,000` Coins |

## 3. Anti-Exploit & Atomic Room Transaction Protections

- **Minimum Meaningful Completion**: Games under `4` plies earn `0` Pass XP (`ChessPassCatalog.validatedMatchPassXp`).
- **Duplicate Claim Immunity**: Every Pass tier claim, Event objective claim, and Daily/Weekly challenge claim writes an atomic transaction (`db.withTransaction`) inserting a unique `(profileId, txKey)` row in `reward_transactions` (`OnConflictStrategy.IGNORE`), a `challenge_claims` record, and a `player_rewards` ownership row so rapid multi-taps or retries can never duplicate XP, Coins, or items.
- **Rewards Vault Synchronization**: Equipping a board, piece set, sound, effect, avatar, frame, emoji, or title in `RewardsInventoryScreen` immediately writes to `PlayerRewardEntity` plus `SettingsDataStore` / `ProfileEntity`.
