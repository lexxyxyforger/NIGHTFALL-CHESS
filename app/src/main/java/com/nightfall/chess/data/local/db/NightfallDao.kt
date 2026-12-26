package com.nightfall.chess.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles ORDER BY createdAt ASC")
    fun observeAllProfiles(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles WHERE id = :id LIMIT 1")
    fun observeProfile(id: String = "local_player"): Flow<ProfileEntity?>

    @Query("SELECT * FROM profiles WHERE id = :id LIMIT 1")
    suspend fun getProfile(id: String = "local_player"): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: ProfileEntity)

    @Update
    suspend fun update(profile: ProfileEntity)

    @Query("DELETE FROM profiles WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface RatingHistoryDao {
    @Query("SELECT * FROM rating_history WHERE profileId = :profileId ORDER BY recordedAt ASC")
    fun observeAll(profileId: String = "local_player"): Flow<List<RatingHistoryEntity>>

    @Insert
    suspend fun insert(entry: RatingHistoryEntity)

    @Query("DELETE FROM rating_history WHERE profileId = :profileId")
    suspend fun clearForProfile(profileId: String = "local_player")
}

@Dao
interface RankHistoryDao {
    @Query("SELECT * FROM rank_history WHERE profileId = :profileId ORDER BY recordedAt DESC LIMIT 40")
    fun observeForProfile(profileId: String): Flow<List<RankHistoryEntity>>

    @Insert
    suspend fun insert(entry: RankHistoryEntity)

    @Query("DELETE FROM rank_history WHERE profileId = :profileId")
    suspend fun clearForProfile(profileId: String)
}

@Dao
interface GameDao {
    @Query("SELECT * FROM games WHERE profileId = :profileId ORDER BY playedAt DESC")
    fun observeAllGames(profileId: String): Flow<List<GameEntity>>

    @Query("SELECT * FROM games WHERE profileId = :profileId ORDER BY playedAt DESC")
    suspend fun getAllGames(profileId: String): List<GameEntity>

    @Query("SELECT * FROM games WHERE id = :id LIMIT 1")
    suspend fun getGame(id: String): GameEntity?

    @Query("SELECT * FROM games WHERE id = :id LIMIT 1")
    fun observeGame(id: String): Flow<GameEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(game: GameEntity)

    @Query("UPDATE games SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean)

    @Query("UPDATE games SET notes = :notes WHERE id = :id")
    suspend fun updateNotes(id: String, notes: String)

    @Query("DELETE FROM games WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM games WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}

@Dao
interface PuzzleAttemptDao {
    @Query("SELECT * FROM puzzle_attempts WHERE profileId = :profileId ORDER BY attemptedAt DESC LIMIT 200")
    fun observeRecentAttempts(profileId: String): Flow<List<PuzzleAttemptEntity>>

    @Query("SELECT * FROM puzzle_attempts WHERE profileId = :profileId AND solvedClean = 0 ORDER BY attemptedAt DESC LIMIT 100")
    fun observeMissedAttempts(profileId: String): Flow<List<PuzzleAttemptEntity>>

    @Query("SELECT * FROM puzzle_attempts WHERE profileId = :profileId ORDER BY attemptedAt DESC")
    suspend fun getAllAttempts(profileId: String): List<PuzzleAttemptEntity>

    @Query("SELECT DISTINCT puzzleId FROM puzzle_attempts WHERE profileId = :profileId")
    suspend fun getSeenPuzzleIds(profileId: String): List<String>

    @Query("SELECT COUNT(*) FROM puzzle_attempts WHERE profileId = :profileId AND solvedClean = 1")
    suspend fun countCleanSolved(profileId: String): Int

    @Query("SELECT COUNT(*) FROM puzzle_attempts WHERE profileId = :profileId")
    suspend fun countTotal(profileId: String): Int

    @Insert
    suspend fun insert(attempt: PuzzleAttemptEntity)

    @Query("DELETE FROM puzzle_attempts WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}

@Dao
interface CustomPuzzleDao {
    @Query("SELECT * FROM custom_puzzles WHERE profileId = :profileId ORDER BY createdAt DESC")
    fun observeForProfile(profileId: String): Flow<List<CustomPuzzleEntity>>

    @Query("SELECT COUNT(*) FROM custom_puzzles WHERE profileId = :profileId")
    suspend fun countForProfile(profileId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CustomPuzzleEntity)

    @Query("DELETE FROM custom_puzzles WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM custom_puzzles WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements WHERE profileId = :profileId ORDER BY unlockedAt DESC")
    fun observeUnlocked(profileId: String): Flow<List<AchievementEntity>>

    @Query("SELECT id FROM achievements WHERE profileId = :profileId")
    suspend fun getUnlockedIds(profileId: String): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<AchievementEntity>)

    @Query("DELETE FROM achievements WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}

@Dao
interface EndgameCompletionDao {
    @Query("SELECT * FROM endgame_completions WHERE profileId = :profileId")
    fun observeCompletions(profileId: String): Flow<List<EndgameCompletionEntity>>

    @Query("SELECT * FROM endgame_completions WHERE profileId = :profileId")
    suspend fun getAll(profileId: String): List<EndgameCompletionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: EndgameCompletionEntity)

    @Query("SELECT COUNT(*) FROM endgame_completions WHERE profileId = :profileId")
    suspend fun countCompleted(profileId: String): Int

    @Query("DELETE FROM endgame_completions WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}

@Dao
interface LessonCompletionDao {
    @Query("SELECT * FROM lesson_completions WHERE profileId = :profileId")
    fun observeCompletions(profileId: String): Flow<List<LessonCompletionEntity>>

    @Query("SELECT * FROM lesson_completions WHERE profileId = :profileId")
    suspend fun getAll(profileId: String): List<LessonCompletionEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun upsert(item: LessonCompletionEntity)

    @Query("SELECT COUNT(*) FROM lesson_completions WHERE profileId = :profileId")
    suspend fun countCompleted(profileId: String): Int

    @Query("DELETE FROM lesson_completions WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}

@Dao
interface TournamentDao {
    @Query("SELECT * FROM tournaments WHERE profileId = :profileId ORDER BY updatedAt DESC")
    fun observeForProfile(profileId: String): Flow<List<TournamentEntity>>

    @Query("SELECT * FROM tournaments WHERE profileId = :profileId ORDER BY updatedAt DESC")
    suspend fun getAllForProfile(profileId: String): List<TournamentEntity>

    @Query("SELECT * FROM tournaments WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): TournamentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: TournamentEntity)

    @Query("DELETE FROM tournaments WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}

@Dao
interface ChallengeClaimDao {
    @Query("SELECT claimKey FROM challenge_claims WHERE profileId = :profileId")
    fun observeClaimKeys(profileId: String): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM challenge_claims WHERE profileId = :profileId AND claimKey = :claimKey")
    suspend fun countClaim(profileId: String, claimKey: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(claim: ChallengeClaimEntity)

    @Query("DELETE FROM challenge_claims WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}

@Dao
interface ActiveMatchDao {
    @Query("SELECT * FROM active_matches WHERE profileId = :profileId LIMIT 1")
    fun observeForProfile(profileId: String): Flow<ActiveMatchEntity?>

    @Query("SELECT * FROM active_matches WHERE profileId = :profileId LIMIT 1")
    suspend fun getForProfile(profileId: String): ActiveMatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(match: ActiveMatchEntity)

    @Query("DELETE FROM active_matches WHERE profileId = :profileId")
    suspend fun clearForProfile(profileId: String)
}

@Dao
interface RewardTransactionDao {
    @Query("SELECT * FROM reward_transactions WHERE profileId = :profileId ORDER BY createdAt DESC LIMIT 100")
    fun observeForProfile(profileId: String): Flow<List<RewardTransactionEntity>>

    @Query("SELECT COUNT(*) FROM reward_transactions WHERE profileId = :profileId AND txKey = :txKey")
    suspend fun countByKey(profileId: String, txKey: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(tx: RewardTransactionEntity): Long

    @Query("DELETE FROM reward_transactions WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}

@Dao
interface GameAnalysisDao {
    @Query("SELECT * FROM game_analyses WHERE gameId = :gameId LIMIT 1")
    suspend fun getByGameId(gameId: String): GameAnalysisEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(analysis: GameAnalysisEntity)

    @Query("DELETE FROM game_analyses WHERE gameId = :gameId")
    suspend fun deleteByGameId(gameId: String)
}

@Dao
interface RepertoireDao {
    @Query("SELECT * FROM repertoire_lines WHERE profileId = :profileId ORDER BY lastPracticedAt DESC")
    fun observeForProfile(profileId: String): Flow<List<RepertoireLineEntity>>

    @Query("SELECT * FROM repertoire_lines WHERE profileId = :profileId ORDER BY lastPracticedAt DESC")
    suspend fun getAllForProfile(profileId: String): List<RepertoireLineEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: RepertoireLineEntity)

    @Query("DELETE FROM repertoire_lines WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM repertoire_lines WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}

@Dao
interface SeasonPassDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSeasons(seasons: List<SeasonEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEvents(events: List<EventEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEventRewards(rewards: List<EventRewardEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPassTiers(tiers: List<PassTierEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPassRewards(rewards: List<PassRewardEntity>)

    @Query("SELECT * FROM chess_passes WHERE profileId = :profileId AND seasonId = :seasonId LIMIT 1")
    fun observeChessPass(profileId: String, seasonId: String): Flow<ChessPassEntity?>

    @Query("SELECT * FROM chess_passes WHERE profileId = :profileId AND seasonId = :seasonId LIMIT 1")
    suspend fun getChessPass(profileId: String, seasonId: String): ChessPassEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChessPass(pass: ChessPassEntity)

    @Query("SELECT * FROM event_progress WHERE profileId = :profileId")
    fun observeEventProgress(profileId: String): Flow<List<EventProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEventProgress(list: List<EventProgressEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertObjectives(list: List<EventObjectiveEntity>)

    @Query("SELECT * FROM player_rewards WHERE profileId = :profileId ORDER BY claimedAt DESC")
    fun observePlayerRewards(profileId: String): Flow<List<PlayerRewardEntity>>

    @Query("SELECT * FROM player_rewards WHERE profileId = :profileId")
    suspend fun getPlayerRewards(profileId: String): List<PlayerRewardEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRewardIgnore(reward: PlayerRewardEntity): Long

    @Query("UPDATE player_rewards SET equipped = (rewardId = :rewardId) WHERE profileId = :profileId AND category = :category")
    suspend fun equipExclusiveInCategory(profileId: String, category: String, rewardId: String)

    @Query("UPDATE player_rewards SET equipped = :equipped WHERE profileId = :profileId AND rewardId = :rewardId")
    suspend fun setEquippedState(profileId: String, rewardId: String, equipped: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyChallenges(items: List<DailyChallengeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeeklyChallenges(items: List<WeeklyChallengeEntity>)

    @Query("SELECT * FROM event_leaderboard WHERE seasonId = :seasonId")
    fun observeLeaderboard(seasonId: String): Flow<List<EventLeaderboardEntity>>

    @Query("SELECT * FROM event_leaderboard WHERE seasonId = :seasonId")
    suspend fun getLeaderboard(seasonId: String): List<EventLeaderboardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLeaderboardEntry(entry: EventLeaderboardEntity)

    @Query("DELETE FROM event_progress WHERE profileId = :profileId")
    suspend fun deleteEventProgressForProfile(profileId: String)

    @Query("DELETE FROM event_objectives WHERE profileId = :profileId")
    suspend fun deleteObjectivesForProfile(profileId: String)

    @Query("DELETE FROM chess_passes WHERE profileId = :profileId")
    suspend fun deletePassForProfile(profileId: String)

    @Query("DELETE FROM player_rewards WHERE profileId = :profileId")
    suspend fun deleteRewardsForProfile(profileId: String)
}
