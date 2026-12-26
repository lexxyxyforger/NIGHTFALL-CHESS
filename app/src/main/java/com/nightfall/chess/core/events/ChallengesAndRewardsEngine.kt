package com.nightfall.chess.core.events

import com.nightfall.chess.core.rating.DailyActivitySnapshot

data class SeasonChallengeDef(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val passXpReward: Int,
    val coinReward: Int,
    val isWeekly: Boolean,
)

data class SeasonChallengeStatus(
    val def: SeasonChallengeDef,
    val progress: Int,
    val complete: Boolean,
    val claimed: Boolean,
    val resetLabel: String,
)

data class WeeklyActivitySnapshot(
    val gamesThisWeek: Int,
    val winsThisWeek: Int,
    val puzzlesThisWeek: Int,
    val distinctThemesThisWeek: Int,
    val bestWinStreakThisWeek: Int,
    val bossStagesDefeated: Int,
    val seasonXpTotal: Int,
)

data class RewardInventoryItem(
    val rewardId: String,
    val title: String,
    val description: String,
    val category: RewardCategory,
    val linkedAssetId: String,
    val sourceLabel: String,
    val unlocked: Boolean,
    val claimed: Boolean,
    val equipped: Boolean,
)

data class LocalLeaderboardRow(
    val rank: Int,
    val id: String,
    val displayName: String,
    val subtitle: String,
    val isHumanPlayer: Boolean,
    val eventPoints: Int,
    val passXp: Int,
    val puzzleBest: Int,
    val bestWinStreak: Int,
    val bossStages: Int,
)

/** Extension contract reserved cleanly for optional future online sync without requiring a backend today. */
interface FutureOnlineLeaderboardProvider {
    suspend fun fetchSeasonRankings(seasonId: String): List<LocalLeaderboardRow>
}

object SeasonChallengeEngine {
    val dailyPool: List<SeasonChallengeDef> = listOf(
        SeasonChallengeDef("sc_d_rapid", "Win 1 Rapid Match", "Complete and win a Rapid game today", 1, 80, 40, false),
        SeasonChallengeDef("sc_d_puzzles5", "Solve 5 Puzzles", "Solve 5 clean tactics today", 5, 75, 35, false),
        SeasonChallengeDef("sc_d_analysis1", "Complete 1 Game Analysis", "Run Stockfish review on any finished game", 1, 70, 30, false),
        SeasonChallengeDef("sc_d_play3", "Play 3 Games", "Finish 3 genuine chess matches (4+ ply)", 3, 90, 45, false),
        SeasonChallengeDef("sc_d_bot1", "Defeat an AI Bot", "Win against any Stockfish personality today", 1, 65, 35, false),
        SeasonChallengeDef("sc_d_coord", "Complete Coordinate Training", "Improve board sight score in Reflex Trainer", 1, 60, 30, false),
    )

    val weeklyPool: List<SeasonChallengeDef> = listOf(
        SeasonChallengeDef("sc_w_win10", "Win 10 Games", "Accumulate 10 offline victories this week", 10, 320, 180, true),
        SeasonChallengeDef("sc_w_puz40", "Solve 40 Puzzles", "Solve 40 tactical puzzles cleanly this week", 40, 350, 200, true),
        SeasonChallengeDef("sc_w_themes3", "Master 3 Tactical Motifs", "Solve puzzles from 3 different tactical categories", 3, 280, 150, true),
        SeasonChallengeDef("sc_w_streak3", "Blitz / Match Streak (3)", "Reach a 3-win streak this week", 3, 300, 170, true),
        SeasonChallengeDef("sc_w_boss1", "Challenge Dragon Boss", "Defeat a Dragon's Gambit boss guardian", 1, 340, 200, true),
        SeasonChallengeDef("sc_w_xp500", "Reach 500 Season XP", "Progress your PHANTOM ASCENSION Chess Pass", 500, 400, 250, true),
    )

    fun dailyClaimKey(challengeId: String, utcEpochDay: Long): String = "season_daily_${utcEpochDay}_$challengeId"
    fun weeklyClaimKey(challengeId: String, utcWeek: Long): String = "season_weekly_${utcWeek}_$challengeId"

    fun evaluateDaily(
        snapshot: DailyActivitySnapshot,
        rapidWinsToday: Int,
        reviewsToday: Int,
        reflexSessionsDone: Int,
        utcEpochDay: Long,
        claimedKeys: Set<String>,
    ): List<SeasonChallengeStatus> =
        dailyPool.map { def ->
            val raw = when (def.id) {
                "sc_d_rapid" -> rapidWinsToday
                "sc_d_puzzles5" -> snapshot.puzzlesToday
                "sc_d_analysis1" -> reviewsToday
                "sc_d_play3" -> snapshot.gamesToday
                "sc_d_bot1" -> snapshot.winsToday
                "sc_d_coord" -> reflexSessionsDone
                else -> 0
            }
            val prog = raw.coerceAtMost(def.target)
            SeasonChallengeStatus(
                def = def,
                progress = prog,
                complete = prog >= def.target,
                claimed = dailyClaimKey(def.id, utcEpochDay) in claimedKeys,
                resetLabel = "Resets 00:00 UTC",
            )
        }

    fun evaluateWeekly(
        weekly: WeeklyActivitySnapshot,
        utcWeek: Long,
        claimedKeys: Set<String>,
    ): List<SeasonChallengeStatus> =
        weeklyPool.map { def ->
            val raw = when (def.id) {
                "sc_w_win10" -> weekly.winsThisWeek
                "sc_w_puz40" -> weekly.puzzlesThisWeek
                "sc_w_themes3" -> weekly.distinctThemesThisWeek
                "sc_w_streak3" -> weekly.bestWinStreakThisWeek
                "sc_w_boss1" -> weekly.bossStagesDefeated
                "sc_w_xp500" -> weekly.seasonXpTotal
                else -> 0
            }
            val prog = raw.coerceAtMost(def.target)
            SeasonChallengeStatus(
                def = def,
                progress = prog,
                complete = prog >= def.target,
                claimed = weeklyClaimKey(def.id, utcWeek) in claimedKeys,
                resetLabel = "Weekly UTC Reset",
            )
        }
}

object RewardInventoryBuilder {
    fun buildCatalog(
        ownedRewardIds: Set<String>,
        unlockedPassTiers: Int,
        completedEventObjectiveIds: Set<String>,
        equippedBoardId: String,
        equippedPieceSetId: String,
        equippedFrameId: String,
        equippedAvatarId: String,
        equippedSoundId: String,
        equippedVictoryStyle: String,
        equippedTitle: String,
        equippedBadgeId: String,
        equippedEmojiCsv: String,
    ): List<RewardInventoryItem> {
        val items = mutableListOf<RewardInventoryItem>()

        // Pass rewards (non-currency/non-duplicate IDs)
        for (tierDef in ChessPassCatalog.tiers) {
            val r = tierDef.reward
            if (r.category == RewardCategory.CURRENCY) continue
            val isUnlocked = unlockedPassTiers >= tierDef.tier
            val isClaimed = r.rewardId in ownedRewardIds
            items.add(
                RewardInventoryItem(
                    rewardId = r.rewardId,
                    title = r.title,
                    description = "Tier ${tierDef.tier} · ${r.description}",
                    category = r.category,
                    linkedAssetId = r.linkedAssetId,
                    sourceLabel = "Chess Pass Tier ${tierDef.tier}",
                    unlocked = isUnlocked,
                    claimed = isClaimed,
                    equipped = isEquipped(
                        r.category, r.linkedAssetId,
                        equippedBoardId, equippedPieceSetId, equippedFrameId,
                        equippedAvatarId, equippedSoundId, equippedVictoryStyle,
                        equippedTitle, equippedBadgeId, equippedEmojiCsv,
                    ),
                ),
            )
        }

        // Event objective exclusive rewards
        for (ev in PhantomEventsCatalog.events) {
            for (obj in ev.objectives) {
                val rid = obj.rewardId ?: continue
                val cat = when {
                    rid.startsWith("board_") -> RewardCategory.CHESSBOARD
                    rid.startsWith("pieces_") -> RewardCategory.CHESS_PIECES
                    rid.startsWith("frame_") -> RewardCategory.FRAME
                    rid.startsWith("avatar_") -> RewardCategory.AVATAR
                    rid.startsWith("effect_") -> RewardCategory.EFFECT
                    rid.startsWith("emoji_") -> RewardCategory.EMOJI
                    rid.startsWith("title_") -> RewardCategory.TITLE
                    else -> RewardCategory.BADGE
                }
                val assetId = when {
                    rid == "board_newyear_gold" -> "newyear_gold"
                    rid == "board_christmas_frost" -> "christmas_frost"
                    rid == "pieces_obsidian" -> "obsidian"
                    rid == "frame_phantom_crest" -> "mythic_crest"
                    rid == "frame_frost_crown" -> "violet_halo"
                    rid == "avatar_rush_ace" -> "av_019"
                    rid == "avatar_dragon_slayer" -> "av_088"
                    rid == "effect_blitz_surge" -> "VIOLET_BURST"
                    rid == "emoji_knight_salute" -> "crown"
                    rid == "title_grand_finalist" -> "Grand Finalist"
                    else -> "tactician"
                }
                items.add(
                    RewardInventoryItem(
                        rewardId = rid,
                        title = "${ev.title} Reward",
                        description = obj.title,
                        category = cat,
                        linkedAssetId = assetId,
                        sourceLabel = ev.title,
                        unlocked = obj.id in completedEventObjectiveIds,
                        claimed = rid in ownedRewardIds,
                        equipped = isEquipped(
                            cat, assetId,
                            equippedBoardId, equippedPieceSetId, equippedFrameId,
                            equippedAvatarId, equippedSoundId, equippedVictoryStyle,
                            equippedTitle, equippedBadgeId, equippedEmojiCsv,
                        ),
                    ),
                )
            }
        }
        return items.distinctBy { it.rewardId }
    }

    private fun isEquipped(
        cat: RewardCategory,
        assetId: String,
        boardId: String,
        pieceId: String,
        frameId: String,
        avatarId: String,
        soundId: String,
        victoryStyle: String,
        title: String,
        badgeId: String,
        emojiCsv: String,
    ): Boolean =
        when (cat) {
            RewardCategory.CHESSBOARD -> boardId == assetId
            RewardCategory.CHESS_PIECES -> pieceId == assetId
            RewardCategory.FRAME -> frameId == assetId
            RewardCategory.AVATAR -> avatarId == assetId
            RewardCategory.SOUND -> soundId == assetId
            RewardCategory.EFFECT -> victoryStyle == assetId
            RewardCategory.TITLE -> title == assetId
            RewardCategory.BADGE -> badgeId == assetId
            RewardCategory.EMOJI -> assetId in emojiCsv.split(',')
            RewardCategory.CURRENCY -> false
        }
}

object LocalEventLeaderboardEngine {
    enum class LeaderboardSortMetric(val label: String) {
        EVENT_POINTS("Event Points"),
        PASS_XP("Pass XP"),
        PUZZLE_SCORE("Puzzle Best"),
        WIN_STREAK("Win Streak"),
        BOSS_STAGES("Boss Stages"),
    }

    fun rankEntries(
        humanProfileId: String,
        humanName: String,
        humanEventPoints: Int,
        humanPassXp: Int,
        humanPuzzleBest: Int,
        humanWinStreak: Int,
        humanBossStages: Int,
        otherLocalProfiles: List<LocalLeaderboardRow>,
        sortBy: LeaderboardSortMetric,
    ): List<LocalLeaderboardRow> {
        val syntheticRivals = listOf(
            LocalLeaderboardRow(0, "rival_vesper", "Vesper (Local Rival)", "Phantom Arena Sparring", false, 1850, 4200, 19, 5, 2),
            LocalLeaderboardRow(0, "rival_kael", "Kaelen (Local Rival)", "Tactical Rush Challenger", false, 1420, 3150, 16, 4, 2),
            LocalLeaderboardRow(0, "rival_nyx", "Nyx (Local Rival)", "Endgame Specialist", false, 2350, 6400, 24, 7, 3),
            LocalLeaderboardRow(0, "rival_torin", "Torin (Local Rival)", "Blitz Circuit Contender", false, 920, 1750, 12, 3, 1),
        )
        val humanRow = LocalLeaderboardRow(
            rank = 0,
            id = humanProfileId,
            displayName = humanName,
            subtitle = "You (On-Device)",
            isHumanPlayer = true,
            eventPoints = humanEventPoints,
            passXp = humanPassXp,
            puzzleBest = humanPuzzleBest,
            bestWinStreak = humanWinStreak,
            bossStages = humanBossStages,
        )
        val all = listOf(humanRow) + otherLocalProfiles + syntheticRivals
        val sorted = when (sortBy) {
            LeaderboardSortMetric.EVENT_POINTS -> all.sortedByDescending { it.eventPoints }
            LeaderboardSortMetric.PASS_XP -> all.sortedByDescending { it.passXp }
            LeaderboardSortMetric.PUZZLE_SCORE -> all.sortedByDescending { it.puzzleBest }
            LeaderboardSortMetric.WIN_STREAK -> all.sortedByDescending { it.bestWinStreak }
            LeaderboardSortMetric.BOSS_STAGES -> all.sortedByDescending { it.bossStages }
        }
        return sorted.mapIndexed { i, row -> row.copy(rank = i + 1) }
    }
}
