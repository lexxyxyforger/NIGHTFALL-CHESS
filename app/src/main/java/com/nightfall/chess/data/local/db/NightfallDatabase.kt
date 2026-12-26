package com.nightfall.chess.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ProfileEntity::class,
        RatingHistoryEntity::class,
        RankHistoryEntity::class,
        GameEntity::class,
        PuzzleAttemptEntity::class,
        CustomPuzzleEntity::class,
        AchievementEntity::class,
        EndgameCompletionEntity::class,
        LessonCompletionEntity::class,
        TournamentEntity::class,
        ChallengeClaimEntity::class,
        ActiveMatchEntity::class,
        RewardTransactionEntity::class,
        GameAnalysisEntity::class,
        RepertoireLineEntity::class,
        SeasonEntity::class,
        EventEntity::class,
        EventProgressEntity::class,
        EventObjectiveEntity::class,
        EventRewardEntity::class,
        ChessPassEntity::class,
        PassTierEntity::class,
        PassRewardEntity::class,
        PlayerRewardEntity::class,
        DailyChallengeEntity::class,
        WeeklyChallengeEntity::class,
        EventLeaderboardEntity::class,
    ],
    version = 7,
    exportSchema = true,
)
abstract class NightfallDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun ratingHistoryDao(): RatingHistoryDao
    abstract fun rankHistoryDao(): RankHistoryDao
    abstract fun gameDao(): GameDao
    abstract fun puzzleAttemptDao(): PuzzleAttemptDao
    abstract fun customPuzzleDao(): CustomPuzzleDao
    abstract fun achievementDao(): AchievementDao
    abstract fun endgameCompletionDao(): EndgameCompletionDao
    abstract fun lessonCompletionDao(): LessonCompletionDao
    abstract fun tournamentDao(): TournamentDao
    abstract fun challengeClaimDao(): ChallengeClaimDao
    abstract fun activeMatchDao(): ActiveMatchDao
    abstract fun rewardTransactionDao(): RewardTransactionDao
    abstract fun gameAnalysisDao(): GameAnalysisDao
    abstract fun repertoireDao(): RepertoireDao
    abstract fun seasonPassDao(): SeasonPassDao

    companion object {
        @Volatile
        private var instance: NightfallDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE profiles ADD COLUMN displayName TEXT NOT NULL DEFAULT 'NightfallPlayer'")
                db.execSQL("ALTER TABLE profiles ADD COLUMN title TEXT NOT NULL DEFAULT 'Initiate'")
                db.execSQL("ALTER TABLE profiles ADD COLUMN trainingRating INTEGER NOT NULL DEFAULT 1200")
                db.execSQL("ALTER TABLE profiles ADD COLUMN variantRating INTEGER NOT NULL DEFAULT 1200")
                db.execSQL("ALTER TABLE profiles ADD COLUMN bestTraining INTEGER NOT NULL DEFAULT 1200")
                db.execSQL("ALTER TABLE profiles ADD COLUMN bestVariant INTEGER NOT NULL DEFAULT 1200")
                db.execSQL("ALTER TABLE profiles ADD COLUMN currentWinStreak INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE profiles ADD COLUMN longestWinStreak INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE profiles ADD COLUMN currentLossStreak INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE profiles ADD COLUMN longestLossStreak INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE profiles ADD COLUMN dailyActivityDate TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE profiles ADD COLUMN dailyActivityStreak INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE games ADD COLUMN profileId TEXT NOT NULL DEFAULT 'local_player'")
                db.execSQL("ALTER TABLE games ADD COLUMN variantId TEXT NOT NULL DEFAULT 'standard'")
                db.execSQL("ALTER TABLE games ADD COLUMN oddsId TEXT NOT NULL DEFAULT 'none'")
                db.execSQL("ALTER TABLE games ADD COLUMN durationSeconds INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE games ADD COLUMN mistakeCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE games ADD COLUMN blunderCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE games ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE games ADD COLUMN notes TEXT NOT NULL DEFAULT ''")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_games_profileId ON games(profileId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_games_isFavorite ON games(isFavorite)")

                db.execSQL("ALTER TABLE puzzle_attempts ADD COLUMN profileId TEXT NOT NULL DEFAULT 'local_player'")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_puzzle_attempts_profileId ON puzzle_attempts(profileId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_puzzle_attempts_solvedClean ON puzzle_attempts(solvedClean)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS rank_history (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        profileId TEXT NOT NULL,
                        category TEXT NOT NULL,
                        rankName TEXT NOT NULL,
                        isPromotion INTEGER NOT NULL,
                        ratingAtEvent INTEGER NOT NULL,
                        recordedAt INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_rank_history_profileId ON rank_history(profileId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_rank_history_recordedAt ON rank_history(recordedAt)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS custom_puzzles (
                        id TEXT NOT NULL PRIMARY KEY,
                        profileId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        fen TEXT NOT NULL,
                        solutionUci TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_custom_puzzles_profileId ON custom_puzzles(profileId)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS lesson_completions (
                        profileId TEXT NOT NULL,
                        courseId TEXT NOT NULL,
                        stepId TEXT NOT NULL,
                        completedAt INTEGER NOT NULL,
                        PRIMARY KEY(profileId, courseId, stepId)
                    )
                """.trimIndent())

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS tournaments (
                        id TEXT NOT NULL PRIMARY KEY,
                        profileId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        format TEXT NOT NULL,
                        round INTEGER NOT NULL,
                        totalRounds INTEGER NOT NULL,
                        finished INTEGER NOT NULL,
                        stateJson TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_tournaments_profileId ON tournaments(profileId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_tournaments_updatedAt ON tournaments(updatedAt)")

                // Rebuild achievements & endgame_completions with composite keys (profileId, ...)
                db.execSQL("CREATE TABLE IF NOT EXISTS achievements_v2 (profileId TEXT NOT NULL, id TEXT NOT NULL, unlockedAt INTEGER NOT NULL, PRIMARY KEY(profileId, id))")
                db.execSQL("INSERT OR IGNORE INTO achievements_v2 (profileId, id, unlockedAt) SELECT 'local_player', id, unlockedAt FROM achievements")
                db.execSQL("DROP TABLE achievements")
                db.execSQL("ALTER TABLE achievements_v2 RENAME TO achievements")

                db.execSQL("CREATE TABLE IF NOT EXISTS endgame_completions_v2 (profileId TEXT NOT NULL, drillId TEXT NOT NULL, completedAt INTEGER NOT NULL, movesTaken INTEGER NOT NULL, PRIMARY KEY(profileId, drillId))")
                db.execSQL("INSERT OR IGNORE INTO endgame_completions_v2 (profileId, drillId, completedAt, movesTaken) SELECT 'local_player', drillId, completedAt, movesTaken FROM endgame_completions")
                db.execSQL("DROP TABLE endgame_completions")
                db.execSQL("ALTER TABLE endgame_completions_v2 RENAME TO endgame_completions")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS challenge_claims (
                        profileId TEXT NOT NULL,
                        claimKey TEXT NOT NULL,
                        claimedAt INTEGER NOT NULL,
                        PRIMARY KEY(profileId, claimKey)
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_challenge_claims_profileId ON challenge_claims(profileId)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE profiles ADD COLUMN profileBackgroundId TEXT NOT NULL DEFAULT 'obsidian_gradient'")
                db.execSQL("ALTER TABLE profiles ADD COLUMN profileFrameId TEXT NOT NULL DEFAULT 'obsidian_edge'")
                db.execSQL("ALTER TABLE profiles ADD COLUMN profileBadgeId TEXT NOT NULL DEFAULT 'initiate'")
                db.execSQL("ALTER TABLE profiles ADD COLUMN profileAccentHex INTEGER NOT NULL DEFAULT 4287323382")
                db.execSQL("ALTER TABLE profiles ADD COLUMN profileLayout TEXT NOT NULL DEFAULT 'SHOWCASE'")
                db.execSQL("ALTER TABLE profiles ADD COLUMN profileEmojisCsv TEXT NOT NULL DEFAULT '♞,⚡,👑'")
                db.execSQL("ALTER TABLE profiles ADD COLUMN customAvatarUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE profiles ADD COLUMN favoriteTimeMode TEXT NOT NULL DEFAULT 'RAPID'")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS active_matches (
                        profileId TEXT NOT NULL PRIMARY KEY,
                        isTwoPlayer INTEGER NOT NULL,
                        botId TEXT NOT NULL,
                        botRating INTEGER NOT NULL,
                        playerIsWhite INTEGER NOT NULL,
                        timePresetId TEXT NOT NULL,
                        rated INTEGER NOT NULL,
                        variantId TEXT NOT NULL,
                        oddsId TEXT NOT NULL,
                        startFen TEXT NOT NULL,
                        movesUciCsv TEXT NOT NULL,
                        clocksCsv TEXT NOT NULL,
                        whiteClockSec REAL NOT NULL,
                        blackClockSec REAL NOT NULL,
                        turnDelayRemainingSec REAL NOT NULL,
                        whiteChecksDelivered INTEGER NOT NULL,
                        blackChecksDelivered INTEGER NOT NULL,
                        elapsedMatchSeconds INTEGER NOT NULL,
                        paused INTEGER NOT NULL,
                        opponentAvatarId TEXT,
                        opponentBannerId TEXT,
                        tournamentId TEXT,
                        endgameDrillId TEXT,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS reward_transactions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        profileId TEXT NOT NULL,
                        txKey TEXT NOT NULL,
                        source TEXT NOT NULL,
                        xpDelta INTEGER NOT NULL,
                        coinDelta INTEGER NOT NULL,
                        description TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_reward_transactions_profileId_txKey ON reward_transactions(profileId, txKey)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_reward_transactions_profileId ON reward_transactions(profileId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_reward_transactions_createdAt ON reward_transactions(createdAt)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS game_analyses (
                        gameId TEXT NOT NULL PRIMARY KEY,
                        engineVersion TEXT NOT NULL,
                        depth INTEGER NOT NULL,
                        openingAccuracyWhite REAL NOT NULL,
                        middlegameAccuracyWhite REAL NOT NULL,
                        endgameAccuracyWhite REAL NOT NULL,
                        openingAccuracyBlack REAL NOT NULL,
                        middlegameAccuracyBlack REAL NOT NULL,
                        endgameAccuracyBlack REAL NOT NULL,
                        summaryNote TEXT NOT NULL,
                        evalJson TEXT NOT NULL,
                        analyzedAt INTEGER NOT NULL,
                        FOREIGN KEY(gameId) REFERENCES games(id) ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_game_analyses_gameId ON game_analyses(gameId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_game_analyses_analyzedAt ON game_analyses(analyzedAt)")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS repertoire_lines (
                        id TEXT NOT NULL PRIMARY KEY,
                        profileId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        sideIsWhite INTEGER NOT NULL,
                        eco TEXT NOT NULL,
                        movesUciCsv TEXT NOT NULL,
                        fen TEXT NOT NULL,
                        masteredCount INTEGER NOT NULL,
                        lastPracticedAt INTEGER NOT NULL,
                        FOREIGN KEY(profileId) REFERENCES profiles(id) ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_repertoire_lines_profileId ON repertoire_lines(profileId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_repertoire_lines_sideIsWhite ON repertoire_lines(sideIsWhite)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_repertoire_lines_eco ON repertoire_lines(eco)")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS seasons (
                        id TEXT NOT NULL PRIMARY KEY,
                        number INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        subtitle TEXT NOT NULL,
                        durationDays INTEGER NOT NULL,
                        startEpochDay INTEGER NOT NULL,
                        endEpochDay INTEGER NOT NULL,
                        archived INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS events (
                        id TEXT NOT NULL PRIMARY KEY,
                        seasonId TEXT NOT NULL,
                        kind TEXT NOT NULL,
                        title TEXT NOT NULL,
                        subtitle TEXT NOT NULL,
                        themeName TEXT NOT NULL,
                        startDayOffset INTEGER NOT NULL,
                        endDayOffset INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_events_seasonId ON events(seasonId)")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS event_progress (
                        profileId TEXT NOT NULL,
                        eventId TEXT NOT NULL,
                        pointsEarned INTEGER NOT NULL,
                        completedObjectives INTEGER NOT NULL,
                        bossStagesDefeated INTEGER NOT NULL,
                        completed INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        PRIMARY KEY(profileId, eventId)
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_event_progress_profileId ON event_progress(profileId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_event_progress_eventId ON event_progress(eventId)")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS event_objectives (
                        profileId TEXT NOT NULL,
                        objectiveId TEXT NOT NULL,
                        eventId TEXT NOT NULL,
                        progressValue INTEGER NOT NULL,
                        targetValue INTEGER NOT NULL,
                        completed INTEGER NOT NULL,
                        claimed INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        PRIMARY KEY(profileId, objectiveId)
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_event_objectives_profileId ON event_objectives(profileId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_event_objectives_eventId ON event_objectives(eventId)")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS event_rewards (
                        eventId TEXT NOT NULL,
                        rewardId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        category TEXT NOT NULL,
                        passXp INTEGER NOT NULL,
                        coins INTEGER NOT NULL,
                        PRIMARY KEY(eventId, rewardId)
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS chess_passes (
                        profileId TEXT NOT NULL,
                        seasonId TEXT NOT NULL,
                        totalPassXp INTEGER NOT NULL,
                        currentTier INTEGER NOT NULL,
                        seasonCompleted INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        PRIMARY KEY(profileId, seasonId)
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS pass_tiers (
                        seasonId TEXT NOT NULL,
                        tier INTEGER NOT NULL,
                        xpRequiredTotal INTEGER NOT NULL,
                        rewardId TEXT NOT NULL,
                        PRIMARY KEY(seasonId, tier)
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS pass_rewards (
                        seasonId TEXT NOT NULL,
                        tier INTEGER NOT NULL,
                        rewardId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        category TEXT NOT NULL,
                        linkedAssetId TEXT NOT NULL,
                        coinsGranted INTEGER NOT NULL,
                        PRIMARY KEY(seasonId, tier)
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS player_rewards (
                        profileId TEXT NOT NULL,
                        rewardId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        category TEXT NOT NULL,
                        linkedAssetId TEXT NOT NULL,
                        sourceLabel TEXT NOT NULL,
                        equipped INTEGER NOT NULL,
                        claimedAt INTEGER NOT NULL,
                        PRIMARY KEY(profileId, rewardId)
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_player_rewards_profileId ON player_rewards(profileId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_player_rewards_category ON player_rewards(category)")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS daily_challenges (
                        profileId TEXT NOT NULL,
                        utcEpochDay INTEGER NOT NULL,
                        challengeId TEXT NOT NULL,
                        progressValue INTEGER NOT NULL,
                        targetValue INTEGER NOT NULL,
                        completed INTEGER NOT NULL,
                        claimed INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        PRIMARY KEY(profileId, utcEpochDay, challengeId)
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_daily_challenges_profileId ON daily_challenges(profileId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_daily_challenges_utcEpochDay ON daily_challenges(utcEpochDay)")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS weekly_challenges (
                        profileId TEXT NOT NULL,
                        utcWeek INTEGER NOT NULL,
                        challengeId TEXT NOT NULL,
                        progressValue INTEGER NOT NULL,
                        targetValue INTEGER NOT NULL,
                        completed INTEGER NOT NULL,
                        claimed INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        PRIMARY KEY(profileId, utcWeek, challengeId)
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_weekly_challenges_profileId ON weekly_challenges(profileId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_weekly_challenges_utcWeek ON weekly_challenges(utcWeek)")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS event_leaderboard (
                        profileId TEXT NOT NULL,
                        seasonId TEXT NOT NULL,
                        displayName TEXT NOT NULL,
                        eventPoints INTEGER NOT NULL,
                        passXp INTEGER NOT NULL,
                        puzzleBest INTEGER NOT NULL,
                        bestWinStreak INTEGER NOT NULL,
                        bossStages INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        PRIMARY KEY(profileId, seasonId)
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_event_leaderboard_seasonId ON event_leaderboard(seasonId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_event_leaderboard_eventPoints ON event_leaderboard(eventPoints)")
            }
        }

        fun getInstance(context: Context): NightfallDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NightfallDatabase::class.java,
                    "nightfall_chess.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
                    .fallbackToDestructiveMigrationOnDowngrade(true)
                    .build()
                    .also { instance = it }
            }
    }
}
