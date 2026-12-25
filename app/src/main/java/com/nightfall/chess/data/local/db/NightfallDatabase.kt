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
    ],
    version = 4,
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

        fun getInstance(context: Context): NightfallDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NightfallDatabase::class.java,
                    "nightfall_chess.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigrationOnDowngrade(true)
                    .build()
                    .also { instance = it }
            }
    }
}
