package com.nightfall.chess.data.local.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: String = "local_player",
    val username: String,
    val displayName: String = username,
    val title: String = "Initiate",
    val bio: String = "Offline chess competitor.",
    val countryCode: String = "US",
    val avatarKey: String = "knight_violet",
    val xp: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val bulletRating: Int = 1200,
    val blitzRating: Int = 1200,
    val rapidRating: Int = 1200,
    val classicalRating: Int = 1200,
    val puzzleRating: Int = 1200,
    val trainingRating: Int = 1200,
    val variantRating: Int = 1200,
    val bestBullet: Int = 1200,
    val bestBlitz: Int = 1200,
    val bestRapid: Int = 1200,
    val bestClassical: Int = 1200,
    val bestPuzzle: Int = 1200,
    val bestTraining: Int = 1200,
    val bestVariant: Int = 1200,
    val puzzleStreak: Int = 0,
    val bestPuzzleStreak: Int = 0,
    val bestRushScore: Int = 0,
    val openingsStudied: Int = 0,
    val endgamesCompleted: Int = 0,
    val currentWinStreak: Int = 0,
    val longestWinStreak: Int = 0,
    val currentLossStreak: Int = 0,
    val longestLossStreak: Int = 0,
    val dailyActivityDate: String = "",
    val dailyActivityStreak: Int = 0,
    val profileBackgroundId: String = "obsidian_gradient",
    val profileFrameId: String = "obsidian_edge",
    val profileBadgeId: String = "initiate",
    val profileAccentHex: Long = 0xFF8B5CF6,
    val profileLayout: String = "SHOWCASE",
    val profileEmojisCsv: String = "♞,⚡,👑",
    val customAvatarUri: String = "",
    val favoriteTimeMode: String = "RAPID",
)

@Entity(
    tableName = "rating_history",
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("profileId"), Index("category"), Index("recordedAt")],
)
data class RatingHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String = "local_player",
    val category: String,
    val rating: Int,
    val delta: Int,
    val recordedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "rank_history",
    indices = [Index("profileId"), Index("recordedAt")],
)
data class RankHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String = "local_player",
    val category: String,
    val rankName: String,
    val isPromotion: Boolean,
    val ratingAtEvent: Int,
    val recordedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "games",
    indices = [Index("profileId"), Index("playedAt"), Index("timeCategory"), Index("hasReview"), Index("isFavorite")],
)
data class GameEntity(
    @PrimaryKey val id: String,
    val profileId: String = "local_player",
    val whiteName: String,
    val blackName: String,
    val whiteElo: Int?,
    val blackElo: Int?,
    val playerIsWhite: Boolean,
    val mode: String, // BOT_RANKED, BOT_CASUAL, LOCAL_2P, IMPORTED, ENDGAME, VARIANT, TOURNAMENT
    val variantId: String = "standard",
    val oddsId: String = "none",
    val timeCategory: String, // BULLET, BLITZ, RAPID, CLASSICAL, VARIANT
    val timeControlHeader: String?,
    val result: String,
    val termination: String,
    val pgn: String,
    val startFen: String,
    val eco: String?,
    val openingName: String?,
    val playedAt: Long,
    val durationSeconds: Int = 0,
    val hasReview: Boolean = false,
    val reviewDepth: Int = 0,
    val accuracyWhite: Double = 0.0,
    val accuracyBlack: Double = 0.0,
    val brilliantCount: Int = 0,
    val mistakeCount: Int = 0,
    val blunderCount: Int = 0,
    val evalJson: String? = null,
    val isFavorite: Boolean = false,
    val notes: String = "",
)

@Entity(
    tableName = "puzzle_attempts",
    indices = [Index("profileId"), Index("puzzleId"), Index("attemptedAt"), Index("mode"), Index("solvedClean")],
)
data class PuzzleAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String = "local_player",
    val puzzleId: String,
    val puzzleRating: Int,
    val ratingAfter: Int,
    val themes: String,
    val solvedClean: Boolean,
    val mode: String, // STANDARD, DAILY, RUSH, SURVIVAL, STREAK, CUSTOM
    val attemptedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "custom_puzzles",
    indices = [Index("profileId")],
)
data class CustomPuzzleEntity(
    @PrimaryKey val id: String,
    val profileId: String = "local_player",
    val title: String,
    val fen: String,
    val solutionUci: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "achievements",
    primaryKeys = ["profileId", "id"],
)
data class AchievementEntity(
    val profileId: String = "local_player",
    val id: String,
    val unlockedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "endgame_completions",
    primaryKeys = ["profileId", "drillId"],
)
data class EndgameCompletionEntity(
    val profileId: String = "local_player",
    val drillId: String,
    val completedAt: Long = System.currentTimeMillis(),
    val movesTaken: Int,
)

@Entity(
    tableName = "lesson_completions",
    primaryKeys = ["profileId", "courseId", "stepId"],
)
data class LessonCompletionEntity(
    val profileId: String = "local_player",
    val courseId: String,
    val stepId: String,
    val completedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "tournaments",
    indices = [Index("profileId"), Index("updatedAt")],
)
data class TournamentEntity(
    @PrimaryKey val id: String,
    val profileId: String = "local_player",
    val title: String,
    val format: String,
    val round: Int,
    val totalRounds: Int,
    val finished: Boolean,
    val stateJson: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "challenge_claims",
    primaryKeys = ["profileId", "claimKey"],
    indices = [Index("profileId")],
)
data class ChallengeClaimEntity(
    val profileId: String = "local_player",
    val claimKey: String,
    val claimedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "active_matches")
data class ActiveMatchEntity(
    @PrimaryKey val profileId: String = "local_player",
    val isTwoPlayer: Boolean = false,
    val botId: String = "phantom",
    val botRating: Int = 1200,
    val playerIsWhite: Boolean = true,
    val timePresetId: String = "rapid_10_0",
    val rated: Boolean = true,
    val variantId: String = "standard",
    val oddsId: String = "none",
    val startFen: String = "",
    val movesUciCsv: String = "",
    val clocksCsv: String = "",
    val whiteClockSec: Double = 600.0,
    val blackClockSec: Double = 600.0,
    val turnDelayRemainingSec: Double = 0.0,
    val whiteChecksDelivered: Int = 0,
    val blackChecksDelivered: Int = 0,
    val elapsedMatchSeconds: Int = 0,
    val paused: Boolean = false,
    val opponentAvatarId: String? = null,
    val opponentBannerId: String? = null,
    val tournamentId: String? = null,
    val endgameDrillId: String? = null,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "reward_transactions",
    indices = [
        Index(value = ["profileId", "txKey"], unique = true),
        Index("profileId"),
        Index("createdAt"),
    ],
)
data class RewardTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String = "local_player",
    val txKey: String,
    val source: String,
    val xpDelta: Int,
    val coinDelta: Int,
    val description: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "game_analyses",
    foreignKeys = [
        ForeignKey(
            entity = GameEntity::class,
            parentColumns = ["id"],
            childColumns = ["gameId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("gameId", unique = true), Index("analyzedAt")],
)
data class GameAnalysisEntity(
    @PrimaryKey val gameId: String,
    val engineVersion: String = "Stockfish 17.1",
    val depth: Int,
    val openingAccuracyWhite: Double,
    val middlegameAccuracyWhite: Double,
    val endgameAccuracyWhite: Double,
    val openingAccuracyBlack: Double,
    val middlegameAccuracyBlack: Double,
    val endgameAccuracyBlack: Double,
    val summaryNote: String,
    val evalJson: String,
    val analyzedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "repertoire_lines",
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("profileId"), Index("sideIsWhite"), Index("eco")],
)
data class RepertoireLineEntity(
    @PrimaryKey val id: String,
    val profileId: String = "local_player",
    val title: String,
    val sideIsWhite: Boolean,
    val eco: String = "",
    val movesUciCsv: String,
    val fen: String,
    val masteredCount: Int = 0,
    val lastPracticedAt: Long = System.currentTimeMillis(),
)

// ==================== PHANTOM ASCENSION SEASON, EVENTS & CHESS PASS (Room v7) ====================

@Entity(tableName = "seasons")
data class SeasonEntity(
    @PrimaryKey val id: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val durationDays: Int,
    val startEpochDay: Long,
    val endEpochDay: Long,
    val archived: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "events",
    indices = [Index("seasonId")],
)
data class EventEntity(
    @PrimaryKey val id: String,
    val seasonId: String,
    val kind: String,
    val title: String,
    val subtitle: String,
    val themeName: String,
    val startDayOffset: Int,
    val endDayOffset: Int,
)

@Entity(
    tableName = "event_progress",
    primaryKeys = ["profileId", "eventId"],
    indices = [Index("profileId"), Index("eventId")],
)
data class EventProgressEntity(
    val profileId: String = "local_player",
    val eventId: String,
    val pointsEarned: Int = 0,
    val completedObjectives: Int = 0,
    val bossStagesDefeated: Int = 0,
    val completed: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "event_objectives",
    primaryKeys = ["profileId", "objectiveId"],
    indices = [Index("profileId"), Index("eventId")],
)
data class EventObjectiveEntity(
    val profileId: String = "local_player",
    val objectiveId: String,
    val eventId: String,
    val progressValue: Int = 0,
    val targetValue: Int,
    val completed: Boolean = false,
    val claimed: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "event_rewards",
    primaryKeys = ["eventId", "rewardId"],
)
data class EventRewardEntity(
    val eventId: String,
    val rewardId: String,
    val title: String,
    val category: String,
    val passXp: Int,
    val coins: Int,
)

@Entity(
    tableName = "chess_passes",
    primaryKeys = ["profileId", "seasonId"],
)
data class ChessPassEntity(
    val profileId: String = "local_player",
    val seasonId: String,
    val totalPassXp: Int = 0,
    val currentTier: Int = 0,
    val seasonCompleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "pass_tiers",
    primaryKeys = ["seasonId", "tier"],
)
data class PassTierEntity(
    val seasonId: String,
    val tier: Int,
    val xpRequiredTotal: Int,
    val rewardId: String,
)

@Entity(
    tableName = "pass_rewards",
    primaryKeys = ["seasonId", "tier"],
)
data class PassRewardEntity(
    val seasonId: String,
    val tier: Int,
    val rewardId: String,
    val title: String,
    val category: String,
    val linkedAssetId: String,
    val coinsGranted: Int = 0,
)

@Entity(
    tableName = "player_rewards",
    primaryKeys = ["profileId", "rewardId"],
    indices = [Index("profileId"), Index("category")],
)
data class PlayerRewardEntity(
    val profileId: String = "local_player",
    val rewardId: String,
    val title: String,
    val category: String,
    val linkedAssetId: String,
    val sourceLabel: String,
    val equipped: Boolean = false,
    val claimedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "daily_challenges",
    primaryKeys = ["profileId", "utcEpochDay", "challengeId"],
    indices = [Index("profileId"), Index("utcEpochDay")],
)
data class DailyChallengeEntity(
    val profileId: String = "local_player",
    val utcEpochDay: Long,
    val challengeId: String,
    val progressValue: Int = 0,
    val targetValue: Int,
    val completed: Boolean = false,
    val claimed: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "weekly_challenges",
    primaryKeys = ["profileId", "utcWeek", "challengeId"],
    indices = [Index("profileId"), Index("utcWeek")],
)
data class WeeklyChallengeEntity(
    val profileId: String = "local_player",
    val utcWeek: Long,
    val challengeId: String,
    val progressValue: Int = 0,
    val targetValue: Int,
    val completed: Boolean = false,
    val claimed: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "event_leaderboard",
    primaryKeys = ["profileId", "seasonId"],
    indices = [Index("seasonId"), Index("eventPoints")],
)
data class EventLeaderboardEntity(
    val profileId: String = "local_player",
    val seasonId: String,
    val displayName: String,
    val eventPoints: Int = 0,
    val passXp: Int = 0,
    val puzzleBest: Int = 0,
    val bestWinStreak: Int = 0,
    val bossStages: Int = 0,
    val updatedAt: Long = System.currentTimeMillis(),
)
