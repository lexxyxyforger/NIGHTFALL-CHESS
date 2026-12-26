package com.nightfall.chess.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.nightfall.chess.core.chess.Game
import com.nightfall.chess.core.chess.Pgn
import com.nightfall.chess.core.events.ChessPassCatalog
import com.nightfall.chess.core.events.EventMissionProgress
import com.nightfall.chess.core.events.PhantomEventsCatalog
import com.nightfall.chess.core.events.PhantomObjectiveState
import com.nightfall.chess.core.events.RewardCategory
import com.nightfall.chess.core.events.RewardInventoryItem
import com.nightfall.chess.core.events.SeasonChallengeStatus
import com.nightfall.chess.core.events.SeasonManager
import com.nightfall.chess.core.events.SeasonalEventsEngine
import com.nightfall.chess.core.rating.AchievementDef
import com.nightfall.chess.core.rating.AchievementEngine
import com.nightfall.chess.core.rating.ChallengeEngine
import com.nightfall.chess.core.rating.ChallengeStats
import com.nightfall.chess.core.rating.DailyRewardEngine
import com.nightfall.chess.core.rating.DailyTaskStatus
import com.nightfall.chess.core.rating.EloCalculator
import com.nightfall.chess.core.rating.GameActivity
import com.nightfall.chess.core.rating.LeagueDef
import com.nightfall.chess.core.rating.LeagueEngine
import com.nightfall.chess.core.rating.LeagueTransition
import com.nightfall.chess.core.rating.MysteryRewardOutcome
import com.nightfall.chess.core.rating.RatingUpdate
import com.nightfall.chess.core.rating.buildChallengeStats
import com.nightfall.chess.core.rating.LocalTournamentState
import com.nightfall.chess.core.rating.PlayerStatsSnapshot
import com.nightfall.chess.core.rating.RankDef
import com.nightfall.chess.core.rating.RankEngine
import com.nightfall.chess.core.rating.TimeCategory
import com.nightfall.chess.core.rating.TimeControlPreset
import com.nightfall.chess.core.rating.TournamentEngine
import com.nightfall.chess.core.rating.TournamentFormat
import com.nightfall.chess.core.review.Classifier
import com.nightfall.chess.core.review.Label
import com.nightfall.chess.core.review.OpeningBook
import com.nightfall.chess.core.review.Phase
import com.nightfall.chess.core.review.PositionEval
import com.nightfall.chess.core.review.Review
import com.nightfall.chess.core.training.OfflinePuzzle
import com.nightfall.chess.core.training.PuzzleBook
import com.nightfall.chess.data.local.db.AchievementEntity
import com.nightfall.chess.data.local.db.ActiveMatchEntity
import com.nightfall.chess.data.local.db.ChallengeClaimEntity
import com.nightfall.chess.data.local.db.ChessPassEntity
import com.nightfall.chess.data.local.db.CustomPuzzleEntity
import com.nightfall.chess.data.local.db.DailyChallengeEntity
import com.nightfall.chess.data.local.db.EndgameCompletionEntity
import com.nightfall.chess.data.local.db.EventEntity
import com.nightfall.chess.data.local.db.EventLeaderboardEntity
import com.nightfall.chess.data.local.db.EventObjectiveEntity
import com.nightfall.chess.data.local.db.EventProgressEntity
import com.nightfall.chess.data.local.db.EventRewardEntity
import com.nightfall.chess.data.local.db.GameAnalysisEntity
import com.nightfall.chess.data.local.db.GameEntity
import com.nightfall.chess.data.local.db.LessonCompletionEntity
import com.nightfall.chess.data.local.db.NightfallDatabase
import com.nightfall.chess.data.local.db.PassRewardEntity
import com.nightfall.chess.data.local.db.PassTierEntity
import com.nightfall.chess.data.local.db.PlayerRewardEntity
import com.nightfall.chess.data.local.db.ProfileEntity
import com.nightfall.chess.data.local.db.PuzzleAttemptEntity
import com.nightfall.chess.data.local.db.RankHistoryEntity
import com.nightfall.chess.data.local.db.RatingHistoryEntity
import com.nightfall.chess.data.local.db.RepertoireLineEntity
import com.nightfall.chess.data.local.db.RewardTransactionEntity
import com.nightfall.chess.data.local.db.SeasonEntity
import com.nightfall.chess.data.local.db.TournamentEntity
import com.nightfall.chess.data.local.db.WeeklyChallengeEntity
import com.nightfall.chess.data.local.prefs.SettingsDataStore
import com.nightfall.chess.core.customization.VictoryAnimationStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.UUID
import java.util.zip.GZIPInputStream

data class RankTransitionEvent(
    val category: TimeCategory,
    val oldRank: RankDef,
    val newRank: RankDef,
    val isPromotion: Boolean,
    val rating: Int,
)

data class RankedMatchResultSummary(
    val category: TimeCategory,
    val update: RatingUpdate,
    val leagueBefore: LeagueDef,
    val leagueAfter: LeagueDef,
    val transition: LeagueTransition?,
)

@OptIn(ExperimentalCoroutinesApi::class)
class NightfallRepository(
    private val context: Context,
    val db: NightfallDatabase,
    val settings: SettingsDataStore,
) {
    private var cachedOpenings: OpeningBook? = null
    private var cachedPuzzles: PuzzleBook? = null

    private val _unlockedNotifications = MutableSharedFlow<List<AchievementDef>>(extraBufferCapacity = 8)
    val unlockedNotifications = _unlockedNotifications.asSharedFlow()

    private val _rankTransitions = MutableSharedFlow<RankTransitionEvent>(extraBufferCapacity = 4)
    val rankTransitions = _rankTransitions.asSharedFlow()

    private val _rankedMatchResults = MutableSharedFlow<RankedMatchResultSummary>(extraBufferCapacity = 4)
    val rankedMatchResults = _rankedMatchResults.asSharedFlow()

    fun observeAllProfiles(): Flow<List<ProfileEntity>> = db.profileDao().observeAllProfiles()

    fun observeClaimKeys(): Flow<Set<String>> =
        settings.settings.flatMapLatest { s -> db.challengeClaimDao().observeClaimKeys(s.activeProfileId).map { it.toSet() } }

    fun observeProfile(): Flow<ProfileEntity?> =
        settings.settings.flatMapLatest { s -> db.profileDao().observeProfile(s.activeProfileId) }

    fun observeGames(): Flow<List<GameEntity>> =
        settings.settings.flatMapLatest { s -> db.gameDao().observeAllGames(s.activeProfileId) }

    fun observeGame(id: String): Flow<GameEntity?> = db.gameDao().observeGame(id)

    fun observeRatingHistory(): Flow<List<RatingHistoryEntity>> =
        settings.settings.flatMapLatest { s -> db.ratingHistoryDao().observeAll(s.activeProfileId) }

    fun observeRankHistory(): Flow<List<RankHistoryEntity>> =
        settings.settings.flatMapLatest { s -> db.rankHistoryDao().observeForProfile(s.activeProfileId) }

    fun observePuzzleAttempts(): Flow<List<PuzzleAttemptEntity>> =
        settings.settings.flatMapLatest { s -> db.puzzleAttemptDao().observeRecentAttempts(s.activeProfileId) }

    fun observeMissedPuzzles(): Flow<List<PuzzleAttemptEntity>> =
        settings.settings.flatMapLatest { s -> db.puzzleAttemptDao().observeMissedAttempts(s.activeProfileId) }

    fun observeCustomPuzzles(): Flow<List<CustomPuzzleEntity>> =
        settings.settings.flatMapLatest { s -> db.customPuzzleDao().observeForProfile(s.activeProfileId) }

    fun observeAchievements(): Flow<List<AchievementEntity>> =
        settings.settings.flatMapLatest { s -> db.achievementDao().observeUnlocked(s.activeProfileId) }

    fun observeEndgameCompletions(): Flow<List<EndgameCompletionEntity>> =
        settings.settings.flatMapLatest { s -> db.endgameCompletionDao().observeCompletions(s.activeProfileId) }

    fun observeLessonCompletions(): Flow<List<LessonCompletionEntity>> =
        settings.settings.flatMapLatest { s -> db.lessonCompletionDao().observeCompletions(s.activeProfileId) }

    fun observeTournaments(): Flow<List<TournamentEntity>> =
        settings.settings.flatMapLatest { s -> db.tournamentDao().observeForProfile(s.activeProfileId) }

    fun observeActiveMatch(): Flow<ActiveMatchEntity?> =
        settings.settings.flatMapLatest { s -> db.activeMatchDao().observeForProfile(s.activeProfileId) }

    fun observeRewardTransactions(): Flow<List<RewardTransactionEntity>> =
        settings.settings.flatMapLatest { s -> db.rewardTransactionDao().observeForProfile(s.activeProfileId) }

    suspend fun getActiveMatch(): ActiveMatchEntity? = db.activeMatchDao().getForProfile(activeProfileId())

    suspend fun saveActiveMatch(entity: ActiveMatchEntity) {
        db.activeMatchDao().upsert(entity.copy(profileId = activeProfileId(), updatedAt = System.currentTimeMillis()))
    }

    suspend fun clearActiveMatch() {
        db.activeMatchDao().clearForProfile(activeProfileId())
    }

    suspend fun getCachedGameAnalysis(gameId: String): GameAnalysisEntity? = db.gameAnalysisDao().getByGameId(gameId)

    fun observeRepertoire(): Flow<List<RepertoireLineEntity>> =
        settings.settings.flatMapLatest { s -> db.repertoireDao().observeForProfile(s.activeProfileId) }

    fun observeChessPass(): Flow<ChessPassEntity?> =
        settings.settings.flatMapLatest { s ->
            db.seasonPassDao().observeChessPass(s.activeProfileId, SeasonManager.phantomAscension.id)
        }

    fun observePlayerRewards(): Flow<List<PlayerRewardEntity>> =
        settings.settings.flatMapLatest { s -> db.seasonPassDao().observePlayerRewards(s.activeProfileId) }

    fun observeEventProgress(): Flow<List<EventProgressEntity>> =
        settings.settings.flatMapLatest { s -> db.seasonPassDao().observeEventProgress(s.activeProfileId) }

    fun observeSeasonLeaderboard(): Flow<List<EventLeaderboardEntity>> =
        db.seasonPassDao().observeLeaderboard(SeasonManager.phantomAscension.id)

    suspend fun saveRepertoireLine(
        title: String,
        sideIsWhite: Boolean,
        eco: String,
        movesUci: List<String>,
        startFen: String = com.nightfall.chess.core.chess.Position.START_FEN,
    ): Boolean {
        if (movesUci.isEmpty()) return false
        var p = com.nightfall.chess.core.chess.Position.fromFen(startFen)
        for (u in movesUci) {
            val m = runCatching { com.nightfall.chess.core.chess.Move.fromUci(u) }.getOrNull() ?: return false
            if (!p.legalMoves().contains(m)) return false
            p = p.play(m)
        }
        val pid = activeProfileId()
        db.repertoireDao().upsert(
            RepertoireLineEntity(
                id = UUID.randomUUID().toString(),
                profileId = pid,
                title = title.ifBlank { "Custom Line (${movesUci.size} ply)" },
                sideIsWhite = sideIsWhite,
                eco = eco,
                movesUciCsv = movesUci.joinToString(","),
                fen = p.fen(),
            ),
        )
        return true
    }

    suspend fun deleteRepertoireLine(id: String) = db.repertoireDao().deleteById(id)

    suspend fun activeProfileId(): String = settings.settings.map { it.activeProfileId }.first()

    suspend fun ensureDefaultProfile(username: String = "NightfallPlayer"): ProfileEntity {
        val pid = activeProfileId()
        val existing = db.profileDao().getProfile(pid)
        if (existing != null) return existing
        val created = ProfileEntity(id = pid, username = username.ifBlank { "NightfallPlayer" })
        db.profileDao().upsert(created)
        return created
    }

    suspend fun createProfile(username: String, countryCode: String = "US", avatarKey: String = "knight_violet"): ProfileEntity {
        val newId = "local_${UUID.randomUUID().toString().take(8)}"
        val clean = username.trim().ifBlank { "Challenger" }
        val created = ProfileEntity(id = newId, username = clean, displayName = clean, countryCode = countryCode, avatarKey = avatarKey)
        db.profileDao().upsert(created)
        settings.update { it.copy(activeProfileId = newId) }
        return created
    }

    suspend fun switchProfile(profileId: String) {
        if (db.profileDao().getProfile(profileId) != null) {
            settings.update { it.copy(activeProfileId = profileId) }
        }
    }

    suspend fun updateProfile(
        username: String,
        displayName: String,
        title: String,
        bio: String,
        countryCode: String,
        avatarKey: String,
    ) {
        val current = ensureDefaultProfile()
        db.profileDao().upsert(
            current.copy(
                username = username.trim().ifBlank { current.username },
                displayName = displayName.trim().ifBlank { username.trim().ifBlank { current.displayName } },
                title = title.trim().ifBlank { current.title },
                bio = bio.trim(),
                countryCode = countryCode.uppercase().take(2).ifBlank { "US" },
                avatarKey = avatarKey,
            ),
        )
    }

    suspend fun updateProfileAvatar(avatarKey: String) {
        val current = ensureDefaultProfile()
        db.profileDao().upsert(current.copy(avatarKey = avatarKey))
    }

    suspend fun updateProfileCustomization(
        profileBackgroundId: String,
        profileFrameId: String,
        profileBadgeId: String,
        profileAccentHex: Long,
        profileLayout: String,
        profileEmojisCsv: String,
        customAvatarUri: String,
        favoriteTimeMode: String,
    ) {
        val current = ensureDefaultProfile()
        db.profileDao().upsert(
            current.copy(
                profileBackgroundId = profileBackgroundId,
                profileFrameId = profileFrameId,
                profileBadgeId = profileBadgeId,
                profileAccentHex = profileAccentHex,
                profileLayout = profileLayout,
                profileEmojisCsv = profileEmojisCsv,
                customAvatarUri = customAvatarUri,
                favoriteTimeMode = favoriteTimeMode,
            ),
        )
    }

    suspend fun recordOpeningDrillCompleted(eco: String) {
        val profile = touchDailyStreak(ensureDefaultProfile())
        val nextTrain = EloCalculator.calculate(profile.trainingRating, 1380, 1.0, 15)
        db.profileDao().upsert(
            profile.copy(
                openingsStudied = profile.openingsStudied + 1,
                trainingRating = nextTrain,
                bestTraining = maxOf(profile.bestTraining, nextTrain),
                xp = profile.xp + 30,
            ),
        )
        evaluateChallenges()
        evaluateAchievements()
    }

    suspend fun clearGameHistoryForActiveProfile() {
        val pid = activeProfileId()
        db.gameDao().deleteAllForProfile(pid)
    }

    suspend fun clearTrainingHistoryForActiveProfile() {
        val pid = activeProfileId()
        db.puzzleAttemptDao().deleteAllForProfile(pid)
        db.lessonCompletionDao().deleteAllForProfile(pid)
        db.endgameCompletionDao().deleteAllForProfile(pid)
        settings.update {
            it.copy(
                dailyPuzzleSolvedDate = "",
                bestReflexScore = 0,
                bestSoloChessStreak = 0,
            )
        }
    }

    suspend fun resetSettingsOnly() {
        settings.resetPreferencesPreservingAccount()
    }

    suspend fun collectStorageDiagnostics(): Map<String, Long> =
        withContext(Dispatchers.IO) {
            val pid = activeProfileId()
            val dbBase = context.getDatabasePath("nightfall_chess.db")
            val dbBytes =
                listOf(
                    dbBase,
                    java.io.File("${dbBase.absolutePath}-wal"),
                    java.io.File("${dbBase.absolutePath}-shm"),
                ).sumOf { if (it.exists()) it.length() else 0L }
            fun dirBytes(f: java.io.File): Long =
                if (!f.exists()) 0L
                else if (f.isFile) f.length()
                else f.listFiles()?.sumOf { dirBytes(it) } ?: 0L
            val cacheBytes = dirBytes(context.cacheDir) + dirBytes(context.codeCacheDir)
            val gamesCount = db.gameDao().getAllGames(pid).size.toLong()
            val attemptsCount = db.puzzleAttemptDao().getAllAttempts(pid).size.toLong()
            val repertoireCount = db.repertoireDao().getAllForProfile(pid).size.toLong()
            val customPuzzleCount = db.customPuzzleDao().countForProfile(pid).toLong()
            mapOf(
                "dbBytes" to dbBytes,
                "cacheBytes" to cacheBytes,
                "gamesCount" to gamesCount,
                "attemptsCount" to attemptsCount,
                "repertoireCount" to repertoireCount,
                "customPuzzleCount" to customPuzzleCount,
            )
        }

    fun clearTemporaryCacheSafe(): Long {
        fun deleteChildren(dir: java.io.File): Long {
            if (!dir.exists()) return 0L
            var cleared = 0L
            dir.listFiles()?.forEach { child ->
                if (child.isDirectory) cleared += deleteChildren(child)
                val len = if (child.isFile) child.length() else 0L
                if (child.delete()) cleared += len
            }
            return cleared
        }
        return deleteChildren(context.cacheDir)
    }

    suspend fun resetActiveProfile() {
        val pid = activeProfileId()
        val cur = db.profileDao().getProfile(pid)
        db.gameDao().deleteAllForProfile(pid)
        db.puzzleAttemptDao().deleteAllForProfile(pid)
        db.achievementDao().deleteAllForProfile(pid)
        db.ratingHistoryDao().clearForProfile(pid)
        db.rankHistoryDao().clearForProfile(pid)
        db.tournamentDao().deleteAllForProfile(pid)
        db.customPuzzleDao().deleteAllForProfile(pid)
        db.lessonCompletionDao().deleteAllForProfile(pid)
        db.endgameCompletionDao().deleteAllForProfile(pid)
        db.challengeClaimDao().deleteAllForProfile(pid)
        db.profileDao().upsert(
            ProfileEntity(
                id = pid,
                username = cur?.username ?: "NightfallPlayer",
                displayName = cur?.displayName ?: "Nightfall Player",
                title = cur?.title ?: "Initiate",
                bio = cur?.bio ?: "Offline chess competitor.",
                countryCode = cur?.countryCode ?: "US",
                avatarKey = cur?.avatarKey ?: "knight_violet",
                createdAt = cur?.createdAt ?: System.currentTimeMillis(),
            ),
        )
        settings.update { it.copy(dailyPuzzleSolvedDate = "") }
    }

    suspend fun resetAllApplicationData() {
        db.clearAllTables()
        settings.update {
            com.nightfall.chess.data.local.prefs.UserSettings(onboardingDone = false, activeProfileId = "local_player")
        }
        ensureDefaultProfile()
    }

    suspend fun getOpeningBook(): OpeningBook =
        cachedOpenings ?: withContext(Dispatchers.IO) {
            val text = context.assets.open("openings.tsv").bufferedReader().use { it.readText() }
            OpeningBook.parse(text).also { cachedOpenings = it }
        }

    suspend fun getPuzzleBook(): PuzzleBook =
        cachedPuzzles ?: withContext(Dispatchers.IO) {
            val text =
                GZIPInputStream(context.assets.open("puzzles.dat")).bufferedReader().use { it.readText() }
            PuzzleBook.parse(text).also { cachedPuzzles = it }
        }

    suspend fun pickPuzzle(rating: Int, themeFilter: String? = null): OfflinePuzzle? {
        val pid = activeProfileId()
        val book = getPuzzleBook()
        val seen = db.puzzleAttemptDao().getSeenPuzzleIds(pid).toSet()
        return book.pick(rating, seen, themeFilter)
    }

    suspend fun getPuzzleById(id: String): OfflinePuzzle? =
        getPuzzleBook().puzzles.firstOrNull { it.id == id }

    suspend fun getDailyPuzzle(): OfflinePuzzle? {
        val book = getPuzzleBook()
        return book.dailyPuzzleForDay(LocalDate.now().toEpochDay())
    }

    suspend fun getRushBatch(): List<OfflinePuzzle> = getPuzzleBook().rushSequence(60)

    suspend fun saveCustomPuzzle(title: String, fen: String, solutionUci: String) {
        val pid = activeProfileId()
        db.customPuzzleDao().upsert(
            CustomPuzzleEntity(
                id = UUID.randomUUID().toString(),
                profileId = pid,
                title = title.trim().ifBlank { "Custom Tactic" },
                fen = fen.trim(),
                solutionUci = solutionUci.trim(),
            ),
        )
    }

    suspend fun deleteCustomPuzzle(id: String) = db.customPuzzleDao().delete(id)

    private fun touchDailyStreak(p: ProfileEntity): ProfileEntity {
        val today = LocalDate.now()
        val todayStr = today.toString()
        if (p.dailyActivityDate == todayStr) return p
        val yesterdayStr = today.minusDays(1).toString()
        val nextStreak = if (p.dailyActivityDate == yesterdayStr) p.dailyActivityStreak + 1 else 1
        return p.copy(dailyActivityDate = todayStr, dailyActivityStreak = nextStreak)
    }

    suspend fun recordFinishedGame(
        game: Game,
        playerIsWhite: Boolean,
        mode: String,
        variantId: String,
        oddsId: String,
        timeCategory: TimeCategory,
        opponentRating: Int?,
        termination: String,
        durationSeconds: Int,
        rated: Boolean,
    ): GameEntity {
        val profile = ensureDefaultProfile()
        val book = getOpeningBook()
        var eco: String? = null
        var openingName: String? = null
        if (variantId == "standard" && oddsId == "none") {
            for (pos in game.positions().drop(1)) {
                val hit = book.lookup(pos)
                if (hit != null) {
                    eco = hit.first
                    openingName = hit.second
                } else {
                    break
                }
            }
        }
        val entity =
            GameEntity(
                id = UUID.randomUUID().toString(),
                profileId = profile.id,
                whiteName = game.white,
                blackName = game.black,
                whiteElo = game.elo(true),
                blackElo = game.elo(false),
                playerIsWhite = playerIsWhite,
                mode = mode,
                variantId = variantId,
                oddsId = oddsId,
                timeCategory = timeCategory.name,
                timeControlHeader = game.headers["TimeControl"],
                result = game.result,
                termination = termination,
                pgn = game.toPgn(),
                startFen = game.startFen,
                eco = eco,
                openingName = openingName,
                playedAt = System.currentTimeMillis(),
                durationSeconds = durationSeconds.coerceAtLeast(1),
            )
        db.gameDao().upsert(entity)

        val score =
            when (game.result) {
                "1-0" -> if (playerIsWhite) 1.0 else 0.0
                "0-1" -> if (playerIsWhite) 0.0 else 1.0
                "1/2-1/2" -> 0.5
                else -> null
            }

        var updatedProfile = touchDailyStreak(profile)
        var xpGain = 15

        if (score != null) {
            if (score == 1.0) {
                val ws = updatedProfile.currentWinStreak + 1
                updatedProfile = updatedProfile.copy(
                    currentWinStreak = ws,
                    longestWinStreak = maxOf(updatedProfile.longestWinStreak, ws),
                    currentLossStreak = 0,
                )
                xpGain += 35
            } else if (score == 0.0) {
                val ls = updatedProfile.currentLossStreak + 1
                updatedProfile = updatedProfile.copy(
                    currentLossStreak = ls,
                    longestLossStreak = maxOf(updatedProfile.longestLossStreak, ls),
                    currentWinStreak = 0,
                )
            } else {
                updatedProfile = updatedProfile.copy(currentWinStreak = 0, currentLossStreak = 0)
                xpGain += 15
            }
        }

        if (rated && score != null && opponentRating != null) {
            val allGames = db.gameDao().getAllGames(profile.id)
            val gamesCount = allGames.count { it.timeCategory == timeCategory.name && it.mode != "IMPORTED" }
            val oppName = if (playerIsWhite) game.black else game.white
            val todayStart = java.time.LocalDate.now().atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
            val repeatSameBotToday = allGames.count {
                it.id != entity.id &&
                    it.playedAt >= todayStart &&
                    ((it.playerIsWhite && it.blackName == oppName) || (!it.playerIsWhite && it.whiteName == oppName))
            }
            val currentRating =
                when (timeCategory) {
                    TimeCategory.BULLET -> updatedProfile.bulletRating
                    TimeCategory.BLITZ -> updatedProfile.blitzRating
                    TimeCategory.RAPID -> updatedProfile.rapidRating
                    TimeCategory.CLASSICAL -> updatedProfile.classicalRating
                    TimeCategory.VARIANT -> updatedProfile.variantRating
                    TimeCategory.PUZZLE -> updatedProfile.puzzleRating
                    TimeCategory.TRAINING -> updatedProfile.trainingRating
                }
            val eloRes = EloCalculator.update(currentRating, opponentRating, score, gamesCount, repeatSameBotCount = repeatSameBotToday)
            val nextRating = eloRes.newRating
            db.ratingHistoryDao().insert(
                RatingHistoryEntity(
                    profileId = profile.id,
                    category = timeCategory.name,
                    rating = nextRating,
                    delta = eloRes.delta,
                ),
            )
            val oldRank = RankEngine.rankFor(currentRating)
            val newRank = RankEngine.rankFor(nextRating)
            if (oldRank.id != newRank.id) {
                val isPromo = newRank.tier > oldRank.tier
                db.rankHistoryDao().insert(
                    RankHistoryEntity(
                        profileId = profile.id,
                        category = timeCategory.name,
                        rankName = newRank.name,
                        isPromotion = isPromo,
                        ratingAtEvent = nextRating,
                    ),
                )
                _rankTransitions.tryEmit(RankTransitionEvent(timeCategory, oldRank, newRank, isPromo, nextRating))
            }
            val oldLeague = LeagueEngine.leagueFor(currentRating)
            val newLeague = LeagueEngine.leagueFor(nextRating)
            val leagueTrans = LeagueEngine.transitionFor(currentRating, nextRating, timeCategory)
            if (leagueTrans != null) {
                db.rankHistoryDao().insert(
                    RankHistoryEntity(
                        profileId = profile.id,
                        category = "${timeCategory.name}_LEAGUE",
                        rankName = newLeague.name,
                        isPromotion = leagueTrans.promoted,
                        ratingAtEvent = nextRating,
                    ),
                )
                if (leagueTrans.promoted) {
                    grantRewardTransaction(
                        txKey = "league_promo_${timeCategory.name}_${newLeague.id}_${entity.id}",
                        source = "LEAGUE_PROMOTION",
                        xpDelta = newLeague.rewardXp,
                        coinDelta = newLeague.rewardCoins,
                        description = "Promoted to ${newLeague.name} (${timeCategory.label})",
                    )
                }
            }
            _rankedMatchResults.tryEmit(
                RankedMatchResultSummary(
                    category = timeCategory,
                    update = eloRes,
                    leagueBefore = oldLeague,
                    leagueAfter = newLeague,
                    transition = leagueTrans,
                ),
            )

            updatedProfile =
                when (timeCategory) {
                    TimeCategory.BULLET -> updatedProfile.copy(
                        bulletRating = nextRating,
                        bestBullet = maxOf(updatedProfile.bestBullet, nextRating),
                    )
                    TimeCategory.BLITZ -> updatedProfile.copy(
                        blitzRating = nextRating,
                        bestBlitz = maxOf(updatedProfile.bestBlitz, nextRating),
                    )
                    TimeCategory.RAPID -> updatedProfile.copy(
                        rapidRating = nextRating,
                        bestRapid = maxOf(updatedProfile.bestRapid, nextRating),
                    )
                    TimeCategory.CLASSICAL -> updatedProfile.copy(
                        classicalRating = nextRating,
                        bestClassical = maxOf(updatedProfile.bestClassical, nextRating),
                    )
                    TimeCategory.VARIANT -> updatedProfile.copy(
                        variantRating = nextRating,
                        bestVariant = maxOf(updatedProfile.bestVariant, nextRating),
                    )
                    else -> updatedProfile
                }
        }

        val latestAfterPromo = db.profileDao().getProfile(profile.id) ?: updatedProfile
        db.profileDao().upsert(latestAfterPromo.copy(xp = latestAfterPromo.xp + xpGain))
        db.activeMatchDao().clearForProfile(profile.id)
        val passXp = ChessPassCatalog.validatedMatchPassXp(game.moves.size, score == 1.0, score == 0.5)
        if (passXp > 0) {
            grantSeasonPassXpAtomic(
                profileId = profile.id,
                txKey = "pass_game_${entity.id}",
                source = "MATCH_COMPLETION",
                passXpDelta = passXp,
                coinDelta = if (score == 1.0) 15 else 5,
                description = "Completed ${timeCategory.label} match (${game.moves.size} ply)",
            )
        }
        evaluateChallenges()
        evaluateAchievements()
        return entity
    }

    suspend fun saveGameReview(gameId: String, evals: List<PositionEval>, depth: Int): Review? {
        val entity = db.gameDao().getGame(gameId) ?: return null
        val game = Pgn.parse(entity.pgn)
        val book = getOpeningBook()
        val review = Classifier.review(game, evals, book)
        val myBrilliants = review.count(entity.playerIsWhite, Label.Brilliant)
        val myMistakes = review.count(entity.playerIsWhite, Label.Mistake)
        val myBlunders = review.count(entity.playerIsWhite, Label.Blunder)
        val evalJsonStr = EvalSerializer.encode(evals)
        db.gameDao().upsert(
            entity.copy(
                hasReview = true,
                reviewDepth = depth,
                accuracyWhite = review.accuracyWhite,
                accuracyBlack = review.accuracyBlack,
                brilliantCount = myBrilliants,
                mistakeCount = myMistakes,
                blunderCount = myBlunders,
                eco = review.eco ?: entity.eco,
                openingName = review.opening ?: entity.openingName,
                evalJson = evalJsonStr,
            ),
        )
        val wPhases = review.phases(true)
        val bPhases = review.phases(false)
        fun midAcc(map: Map<Phase, Double?>): Double {
            val vals = listOfNotNull(map[Phase.Tactics], map[Phase.Strategy])
            return if (vals.isEmpty()) 0.0 else vals.average()
        }
        val summaryNote =
            "White ${"%.1f".format(review.accuracyWhite)}% · Black ${"%.1f".format(review.accuracyBlack)}% · ${review.opening ?: "Unclassified Opening"}"
        db.gameAnalysisDao().upsert(
            GameAnalysisEntity(
                gameId = gameId,
                engineVersion = "Stockfish 17.1",
                depth = depth,
                openingAccuracyWhite = wPhases[Phase.Opening] ?: 0.0,
                middlegameAccuracyWhite = midAcc(wPhases),
                endgameAccuracyWhite = wPhases[Phase.Endgame] ?: 0.0,
                openingAccuracyBlack = bPhases[Phase.Opening] ?: 0.0,
                middlegameAccuracyBlack = midAcc(bPhases),
                endgameAccuracyBlack = bPhases[Phase.Endgame] ?: 0.0,
                summaryNote = summaryNote,
                evalJson = evalJsonStr,
            ),
        )
        val profile = ensureDefaultProfile()
        db.profileDao().upsert(touchDailyStreak(profile).copy(xp = profile.xp + 25))
        grantSeasonPassXpAtomic(
            profileId = profile.id,
            txKey = "pass_review_$gameId",
            source = "GAME_REVIEW",
            passXpDelta = 25,
            coinDelta = 10,
            description = "Analyzed match with Stockfish 17.1",
        )
        evaluateAchievements()
        return review
    }

    suspend fun loadReview(entity: GameEntity): Review? {
        val json = entity.evalJson ?: return null
        return runCatching {
            val game = Pgn.parse(entity.pgn)
            val evals = EvalSerializer.decode(json)
            Classifier.review(game, evals, getOpeningBook())
        }.getOrNull()
    }

    suspend fun setGameFavorite(id: String, favorite: Boolean) = db.gameDao().setFavorite(id, favorite)
    suspend fun updateGameNotes(id: String, notes: String) = db.gameDao().updateNotes(id, notes)

    suspend fun importPgnGames(pgnText: String): Result<List<GameEntity>> =
        runCatching {
            val parsed = Pgn.parseAll(pgnText)
            require(parsed.isNotEmpty()) { "No valid chess games found in PGN." }
            val profile = ensureDefaultProfile()
            val book = getOpeningBook()
            val saved = ArrayList<GameEntity>(parsed.size)
            for (g in parsed) {
                var eco: String? = null
                var openingName: String? = null
                for (pos in g.positions().drop(1)) {
                    val hit = book.lookup(pos)
                    if (hit != null) {
                        eco = hit.first
                        openingName = hit.second
                    } else {
                        break
                    }
                }
                val isWhite = g.white.equals(profile.username, ignoreCase = true)
                val tc = g.timeControl()?.let { TimeControlPreset.categorize(it.first, it.second) } ?: TimeCategory.RAPID
                val entity =
                    GameEntity(
                        id = UUID.randomUUID().toString(),
                        profileId = profile.id,
                        whiteName = g.white,
                        blackName = g.black,
                        whiteElo = g.elo(true),
                        blackElo = g.elo(false),
                        playerIsWhite = isWhite,
                        mode = "IMPORTED",
                        timeCategory = tc.name,
                        timeControlHeader = g.headers["TimeControl"],
                        result = g.result,
                        termination = Pgn.endingOf(g.headers["Termination"]) ?: g.result,
                        pgn = g.toPgn(),
                        startFen = g.startFen,
                        eco = eco,
                        openingName = openingName,
                        playedAt = System.currentTimeMillis(),
                    )
                db.gameDao().upsert(entity)
                saved.add(entity)
            }
            saved
        }

    suspend fun recordPuzzleAttempt(puzzle: OfflinePuzzle, solvedClean: Boolean, mode: String): Int {
        val profile = touchDailyStreak(ensureDefaultProfile())
        val totalPlayed = db.puzzleAttemptDao().countTotal(profile.id)
        val nextRating = PuzzleBook.newRating(profile.puzzleRating, puzzle.rating, solvedClean, totalPlayed)
        val delta = nextRating - profile.puzzleRating
        val nextStreak = if (solvedClean) profile.puzzleStreak + 1 else 0
        db.puzzleAttemptDao().insert(
            PuzzleAttemptEntity(
                profileId = profile.id,
                puzzleId = puzzle.id,
                puzzleRating = puzzle.rating,
                ratingAfter = nextRating,
                themes = puzzle.themes.joinToString(","),
                solvedClean = solvedClean,
                mode = mode,
            ),
        )
        db.ratingHistoryDao().insert(
            RatingHistoryEntity(
                profileId = profile.id,
                category = TimeCategory.PUZZLE.name,
                rating = nextRating,
                delta = delta,
            ),
        )
        if (mode == "DAILY" && solvedClean) {
            settings.update { it.copy(dailyPuzzleSolvedDate = LocalDate.now().toString()) }
        }
        db.profileDao().upsert(
            profile.copy(
                puzzleRating = nextRating,
                bestPuzzle = maxOf(profile.bestPuzzle, nextRating),
                puzzleStreak = nextStreak,
                bestPuzzleStreak = maxOf(profile.bestPuzzleStreak, nextStreak),
                xp = profile.xp + if (solvedClean) 20 else 5,
            ),
        )
        if (solvedClean) {
            grantSeasonPassXpAtomic(
                profileId = profile.id,
                txKey = "pass_puz_${puzzle.id}_${System.currentTimeMillis() / 1000L}",
                source = "PUZZLE_SOLVE",
                passXpDelta = 18,
                coinDelta = 5,
                description = "Solved tactical puzzle #${puzzle.id}",
            )
        }
        evaluateChallenges()
        evaluateAchievements()
        return delta
    }

    suspend fun recordRushScore(score: Int) {
        val profile = touchDailyStreak(ensureDefaultProfile())
        db.profileDao().upsert(
            profile.copy(
                bestRushScore = maxOf(profile.bestRushScore, score),
                xp = profile.xp + score * 5,
            ),
        )
        evaluateChallenges()
        evaluateAchievements()
    }

    suspend fun markOpeningStudied() {
        val profile = touchDailyStreak(ensureDefaultProfile())
        val nextTrain = EloCalculator.calculate(profile.trainingRating, profile.trainingRating + 40, 1.0, 15)
        db.profileDao().upsert(
            profile.copy(
                openingsStudied = profile.openingsStudied + 1,
                trainingRating = nextTrain,
                bestTraining = maxOf(profile.bestTraining, nextTrain),
                xp = profile.xp + 15,
            ),
        )
        evaluateChallenges()
        evaluateAchievements()
    }

    suspend fun markLessonStepCompleted(courseId: String, stepId: String, solvedClean: Boolean) {
        val profile = touchDailyStreak(ensureDefaultProfile())
        val alreadyCompleted =
            db.lessonCompletionDao().getAll(profile.id).any { it.courseId == courseId && it.stepId == stepId }
        if (alreadyCompleted) return
        db.lessonCompletionDao().upsert(LessonCompletionEntity(profile.id, courseId, stepId))
        val deltaTarget = if (solvedClean) 1.0 else 0.3
        val nextTrain = EloCalculator.calculate(profile.trainingRating, 1300, deltaTarget, 12)
        db.ratingHistoryDao().insert(
            RatingHistoryEntity(profileId = profile.id, category = TimeCategory.TRAINING.name, rating = nextTrain, delta = nextTrain - profile.trainingRating),
        )
        db.profileDao().upsert(
            profile.copy(
                trainingRating = nextTrain,
                bestTraining = maxOf(profile.bestTraining, nextTrain),
                xp = profile.xp + if (solvedClean) 25 else 10,
            ),
        )
        evaluateChallenges()
        evaluateAchievements()
    }

    suspend fun markEndgameCompleted(drillId: String, movesTaken: Int) {
        val profile = touchDailyStreak(ensureDefaultProfile())
        val alreadyCompleted =
            db.endgameCompletionDao().getAll(profile.id).any { it.drillId == drillId }
        if (alreadyCompleted) return
        db.endgameCompletionDao().upsert(EndgameCompletionEntity(profile.id, drillId, movesTaken = movesTaken))
        val count = db.endgameCompletionDao().countCompleted(profile.id)
        val nextTrain = EloCalculator.calculate(profile.trainingRating, 1450, 1.0, 12)
        db.profileDao().upsert(
            profile.copy(
                endgamesCompleted = count,
                trainingRating = nextTrain,
                bestTraining = maxOf(profile.bestTraining, nextTrain),
                xp = profile.xp + 40,
            ),
        )
        evaluateChallenges()
        evaluateAchievements()
    }

    suspend fun createTournament(
        format: TournamentFormat,
        customBotIds: List<String> = emptyList(),
        customTitle: String? = null,
    ): LocalTournamentState {
        val profile = ensureDefaultProfile()
        val id = UUID.randomUUID().toString()
        val state = TournamentEngine.createTournament(id, profile.username, profile.rapidRating, format, customBotIds, customTitle)
        db.tournamentDao().upsert(
            TournamentEntity(
                id = id,
                profileId = profile.id,
                title = state.title,
                format = format.name,
                round = state.round,
                totalRounds = state.totalRounds,
                finished = state.finished,
                stateJson = TournamentSerializer.encode(state),
            ),
        )
        return state
    }

    suspend fun advanceTournamentRound(tournamentId: String, humanResult: String): LocalTournamentState? {
        val entity = db.tournamentDao().getById(tournamentId) ?: return null
        val cur = TournamentSerializer.decode(entity.stateJson)
        val next = TournamentEngine.completeHumanRound(cur, humanResult)
        db.tournamentDao().upsert(
            entity.copy(
                round = next.round,
                finished = next.finished,
                stateJson = TournamentSerializer.encode(next),
                updatedAt = System.currentTimeMillis(),
            ),
        )
        val profile = ensureDefaultProfile()
        if (next.finished) {
            db.profileDao().upsert(profile.copy(xp = profile.xp + 60))
        }
        return next
    }

    private suspend fun challengeStatsFor(profile: ProfileEntity): ChallengeStats {
        val games =
            db.gameDao().getAllGames(profile.id)
                .filter { it.mode != "IMPORTED" }
                .map { g ->
                    GameActivity(
                        playedAt = g.playedAt,
                        won = (g.result == "1-0" && g.playerIsWhite) || (g.result == "0-1" && !g.playerIsWhite),
                    )
                }
        val solvedAt = db.puzzleAttemptDao().getAllAttempts(profile.id).filter { it.solvedClean }.map { it.attemptedAt }
        val lessonsAt =
            db.lessonCompletionDao().getAll(profile.id).map { it.completedAt } +
                db.endgameCompletionDao().getAll(profile.id).map { it.completedAt }
        return buildChallengeStats(
            games = games,
            puzzleSolvedAt = solvedAt,
            lessonOrDrillAt = lessonsAt,
            bestRushScore = profile.bestRushScore,
        )
    }

    private suspend fun evaluateChallenges() {
        val pid = activeProfileId()
        val profile = db.profileDao().getProfile(pid) ?: return
        val stats = challengeStatsFor(profile)
        val daily = ChallengeEngine.daily()
        val weekly = ChallengeEngine.weekly()
        var bonus = 0
        val dailyKey = "${daily.periodKey}:${daily.id}"
        if (ChallengeEngine.progress(daily, stats).complete && db.challengeClaimDao().countClaim(pid, dailyKey) == 0) {
            db.challengeClaimDao().insert(ChallengeClaimEntity(profileId = pid, claimKey = dailyKey))
            bonus += daily.xpReward
        }
        val weeklyKey = "${weekly.periodKey}:${weekly.id}"
        if (ChallengeEngine.progress(weekly, stats).complete && db.challengeClaimDao().countClaim(pid, weeklyKey) == 0) {
            db.challengeClaimDao().insert(ChallengeClaimEntity(profileId = pid, claimKey = weeklyKey))
            bonus += weekly.xpReward
        }
        if (bonus > 0) {
            val latest = db.profileDao().getProfile(pid) ?: profile
            db.profileDao().upsert(latest.copy(xp = latest.xp + bonus))
        }
    }

    suspend fun evaluateAchievements() {
        val pid = activeProfileId()
        val profile = db.profileDao().getProfile(pid) ?: return
        val games = db.gameDao().getAllGames(pid)
        val wins = games.count { g -> (g.result == "1-0" && g.playerIsWhite) || (g.result == "0-1" && !g.playerIsWhite) }
        val reviewed = games.filter { it.hasReview }
        val highestAcc = reviewed.maxOfOrNull { g -> if (g.playerIsWhite) g.accuracyWhite else g.accuracyBlack } ?: 0.0
        val brilliants = reviewed.sumOf { it.brilliantCount }
        val puzzlesSolved = db.puzzleAttemptDao().countCleanSolved(pid)
        val highestRating =
            maxOf(
                profile.bulletRating,
                profile.blitzRating,
                profile.rapidRating,
                profile.classicalRating,
                profile.puzzleRating,
                profile.trainingRating,
                profile.variantRating,
            )
        val animeNames = com.nightfall.chess.engine.AnimeBotPack.all.map { it.name }.toSet()
        val animeWins = games.count { g ->
            val won = (g.result == "1-0" && g.playerIsWhite) || (g.result == "0-1" && !g.playerIsWhite)
            val opp = if (g.playerIsWhite) g.blackName else g.whiteName
            won && opp in animeNames
        }
        val tournamentsWon =
            db.tournamentDao().getAllForProfile(pid).count { entity ->
                entity.finished && runCatching { TournamentSerializer.decode(entity.stateJson).competitors.firstOrNull()?.isHuman == true }.getOrDefault(false)
            }
        val snapshot =
            PlayerStatsSnapshot(
                totalGames = games.size,
                wins = wins,
                puzzlesSolved = puzzlesSolved,
                bestPuzzleStreak = profile.bestPuzzleStreak,
                bestRushScore = profile.bestRushScore,
                brilliantMoves = brilliants,
                highestAccuracy = highestAcc,
                highestRating = highestRating,
                openingsStudied = profile.openingsStudied,
                endgamesCompleted = profile.endgamesCompleted,
                reviewsCompleted = reviewed.size,
                tournamentsWon = tournamentsWon,
                dailyStreak = profile.dailyActivityStreak,
                animeWins = animeWins,
            )
        val already = db.achievementDao().getUnlockedIds(pid).toSet()
        val unlocked = AchievementEngine.evaluateNewUnlocks(snapshot, already)
        if (unlocked.isNotEmpty()) {
            db.achievementDao().insertAll(unlocked.map { AchievementEntity(profileId = pid, id = it.id) })
            val bonusXp = unlocked.sumOf { it.xpReward }
            val latest = db.profileDao().getProfile(pid) ?: profile
            db.profileDao().upsert(latest.copy(xp = latest.xp + bonusXp))
            _unlockedNotifications.tryEmit(unlocked)
        }
    }

    suspend fun syncTrustedClock() {
        val nowMs = System.currentTimeMillis()
        val nowDay = LocalDate.now().toEpochDay()
        settings.update { cur ->
            cur.copy(
                highestSeenTimestampMs = maxOf(cur.highestSeenTimestampMs, nowMs),
                highestSeenEpochDay = maxOf(cur.highestSeenEpochDay, nowDay),
            )
        }
    }

    /**
     * Atomically records a unique reward transaction inside a Room DB transaction.
     * Prevents double-grants across rapid clicks or replayed claims.
     */
    suspend fun grantRewardTransaction(
        txKey: String,
        source: String,
        xpDelta: Int,
        coinDelta: Int,
        description: String,
        bonusBannerId: String? = null,
        bonusAvatarId: String? = null,
    ): Boolean {
        val pid = activeProfileId()
        val inserted =
            db.withTransaction {
                val tx =
                    RewardTransactionEntity(
                        profileId = pid,
                        txKey = txKey,
                        source = source,
                        xpDelta = xpDelta,
                        coinDelta = coinDelta,
                        description = description,
                    )
                val rowId = db.rewardTransactionDao().insertIgnore(tx)
                if (rowId == -1L) return@withTransaction false
                val prof = db.profileDao().getProfile(pid) ?: ProfileEntity(id = pid, username = "NightfallPlayer")
                var nextProf = prof.copy(xp = prof.xp + xpDelta.coerceAtLeast(0))
                if (bonusBannerId != null) nextProf = nextProf.copy(profileBackgroundId = bonusBannerId)
                if (bonusAvatarId != null) nextProf = nextProf.copy(avatarKey = bonusAvatarId)
                db.profileDao().upsert(nextProf)
                true
            }
        if (inserted && coinDelta != 0) {
            settings.update { it.copy(playerCoins = (it.playerCoins + coinDelta).coerceAtLeast(0)) }
        }
        return inserted
    }

    suspend fun claimDailyTask(status: DailyTaskStatus): Boolean {
        if (!status.complete || status.claimed) return false
        syncTrustedClock()
        val s = settings.settings.first()
        val trustedDay = DailyRewardEngine.trustedEpochDay(LocalDate.now().toEpochDay(), s.highestSeenEpochDay)
        val pid = activeProfileId()
        val key = DailyRewardEngine.claimKey(status.task.id, trustedDay)
        if (db.challengeClaimDao().countClaim(pid, key) > 0) return false
        val granted =
            grantRewardTransaction(
                txKey = key,
                source = "DAILY_TASK",
                xpDelta = status.task.xpReward,
                coinDelta = status.task.coinReward,
                description = status.task.title,
            )
        if (granted) {
            db.challengeClaimDao().insert(ChallengeClaimEntity(profileId = pid, claimKey = key))
        }
        return granted
    }

    suspend fun claimDailyMysteryChest(): MysteryRewardOutcome? {
        syncTrustedClock()
        val s = settings.settings.first()
        val trustedDay = DailyRewardEngine.trustedEpochDay(LocalDate.now().toEpochDay(), s.highestSeenEpochDay)
        val pid = activeProfileId()
        val key = DailyRewardEngine.chestClaimKey(trustedDay)
        if (db.challengeClaimDao().countClaim(pid, key) > 0) return null
        val outcome = DailyRewardEngine.rollMysteryReward(System.currentTimeMillis() xor trustedDay)
        val granted =
            grantRewardTransaction(
                txKey = key,
                source = "MYSTERY_CHEST",
                xpDelta = outcome.xpGain,
                coinDelta = outcome.coinGain,
                description = outcome.label,
                bonusBannerId = outcome.bonusBannerId,
                bonusAvatarId = outcome.bonusAvatarId,
            )
        if (!granted) return null
        db.challengeClaimDao().insert(ChallengeClaimEntity(profileId = pid, claimKey = key))
        return outcome
    }

    suspend fun claimEventMission(progress: EventMissionProgress): Boolean {
        if (!progress.claimableNow || progress.claimed) return false
        syncTrustedClock()
        val s = settings.settings.first()
        val ev = SeasonalEventsEngine.allEvents.firstOrNull { it.id == progress.mission.eventId } ?: return false
        val cd = SeasonalEventsEngine.evaluateStatus(ev, highestSeenMs = s.highestSeenTimestampMs)
        if (cd.status != com.nightfall.chess.core.events.EventStatus.ACTIVE) return false
        val pid = activeProfileId()
        val key = SeasonalEventsEngine.missionClaimKey(progress.mission.id)
        if (db.challengeClaimDao().countClaim(pid, key) > 0) return false
        val granted =
            grantRewardTransaction(
                txKey = key,
                source = "EVENT_MISSION",
                xpDelta = progress.mission.xpReward,
                coinDelta = progress.mission.coinReward,
                description = "${ev.title}: ${progress.mission.title}",
            )
        if (granted) {
            db.challengeClaimDao().insert(ChallengeClaimEntity(profileId = pid, claimKey = key))
        }
        return granted
    }

    // ==================== PHANTOM ASCENSION SEASON & CHESS PASS REPOSITORY ====================

    suspend fun ensureSeasonSeeded() {
        val pid = activeProfileId()
        val dao = db.seasonPassDao()
        dao.upsertSeasons(
            SeasonManager.allSeasons.map { s ->
                SeasonEntity(
                    id = s.id,
                    number = s.number,
                    title = s.title,
                    subtitle = s.subtitle,
                    durationDays = s.durationDays,
                    startEpochDay = s.startEpochDay,
                    endEpochDay = s.endEpochDay,
                    archived = s.id != SeasonManager.activeSeason().id,
                )
            },
        )
        dao.upsertEvents(
            PhantomEventsCatalog.events.map { e ->
                EventEntity(
                    id = e.id,
                    seasonId = SeasonManager.phantomAscension.id,
                    kind = e.kind.name,
                    title = e.title,
                    subtitle = e.subtitle,
                    themeName = e.themeName,
                    startDayOffset = e.startDayOffset,
                    endDayOffset = e.endDayOffset,
                )
            },
        )
        dao.upsertEventRewards(
            PhantomEventsCatalog.events.flatMap { ev ->
                ev.objectives.map { obj ->
                    EventRewardEntity(
                        eventId = ev.id,
                        rewardId = obj.rewardId ?: obj.id,
                        title = obj.title,
                        category = if (obj.rewardId != null) "COSMETIC" else "XP_COINS",
                        passXp = obj.passXpReward,
                        coins = obj.coinReward,
                    )
                }
            },
        )
        dao.upsertPassTiers(
            ChessPassCatalog.tiers.map { t ->
                PassTierEntity(
                    seasonId = SeasonManager.phantomAscension.id,
                    tier = t.tier,
                    xpRequiredTotal = t.xpRequiredTotal,
                    rewardId = t.reward.rewardId,
                )
            },
        )
        dao.upsertPassRewards(
            ChessPassCatalog.tiers.map { t ->
                PassRewardEntity(
                    seasonId = SeasonManager.phantomAscension.id,
                    tier = t.tier,
                    rewardId = t.reward.rewardId,
                    title = t.reward.title,
                    category = t.reward.category.name,
                    linkedAssetId = t.reward.linkedAssetId,
                    coinsGranted = t.reward.coinsGranted,
                )
            },
        )
        if (dao.getChessPass(pid, SeasonManager.phantomAscension.id) == null) {
            dao.upsertChessPass(ChessPassEntity(profileId = pid, seasonId = SeasonManager.phantomAscension.id))
        }
    }

    suspend fun grantSeasonPassXpAtomic(
        profileId: String,
        txKey: String,
        source: String,
        passXpDelta: Int,
        coinDelta: Int,
        description: String,
    ): Boolean {
        if (passXpDelta <= 0 && coinDelta <= 0) return false
        val season = SeasonManager.phantomAscension
        val applied =
            db.withTransaction {
                val tx =
                    RewardTransactionEntity(
                        profileId = profileId,
                        txKey = txKey,
                        source = source,
                        xpDelta = passXpDelta.coerceAtLeast(0),
                        coinDelta = coinDelta.coerceAtLeast(0),
                        description = description,
                    )
                if (db.rewardTransactionDao().insertIgnore(tx) == -1L) return@withTransaction false
                val curPass = db.seasonPassDao().getChessPass(profileId, season.id)
                    ?: ChessPassEntity(profileId = profileId, seasonId = season.id)
                val nextXp = (curPass.totalPassXp + passXpDelta.coerceAtLeast(0)).coerceAtLeast(0)
                val prog = ChessPassCatalog.progressForXp(nextXp, emptySet())
                db.seasonPassDao().upsertChessPass(
                    curPass.copy(
                        totalPassXp = nextXp,
                        currentTier = prog.currentTier,
                        seasonCompleted = prog.seasonCompleted,
                        updatedAt = System.currentTimeMillis(),
                    ),
                )
                val prof = db.profileDao().getProfile(profileId) ?: ProfileEntity(id = profileId, username = "NightfallPlayer")
                db.profileDao().upsert(prof.copy(xp = prof.xp + passXpDelta.coerceAtLeast(0)))
                true
            }
        if (applied && coinDelta > 0) {
            settings.update { it.copy(playerCoins = (it.playerCoins + coinDelta).coerceAtLeast(0)) }
        }
        return applied
    }

    suspend fun claimChessPassTier(tier: Int): Boolean {
        val tierDef = ChessPassCatalog.tiers.firstOrNull { it.tier == tier } ?: return false
        val pid = activeProfileId()
        val season = SeasonManager.phantomAscension
        val key = ChessPassCatalog.tierClaimKey(season.id, tier)
        var grantedCoins = 0
        val ok =
            db.withTransaction {
                val pass = db.seasonPassDao().getChessPass(pid, season.id) ?: return@withTransaction false
                if (pass.totalPassXp < tierDef.xpRequiredTotal) return@withTransaction false
                if (db.challengeClaimDao().countClaim(pid, key) > 0) return@withTransaction false
                val rowId = db.rewardTransactionDao().insertIgnore(
                    RewardTransactionEntity(
                        profileId = pid,
                        txKey = key,
                        source = "CHESS_PASS_TIER",
                        xpDelta = 0,
                        coinDelta = tierDef.reward.coinsGranted.coerceAtLeast(0),
                        description = "Chess Pass Tier ${tierDef.tier}: ${tierDef.reward.title}",
                    ),
                )
                if (rowId == -1L) return@withTransaction false
                db.challengeClaimDao().insert(ChallengeClaimEntity(profileId = pid, claimKey = key))
                if (tierDef.reward.category != RewardCategory.CURRENCY) {
                    db.seasonPassDao().insertRewardIgnore(
                        PlayerRewardEntity(
                            profileId = pid,
                            rewardId = tierDef.reward.rewardId,
                            title = tierDef.reward.title,
                            category = tierDef.reward.category.name,
                            linkedAssetId = tierDef.reward.linkedAssetId,
                            sourceLabel = "Chess Pass Tier ${tierDef.tier}",
                        ),
                    )
                }
                grantedCoins = tierDef.reward.coinsGranted.coerceAtLeast(0)
                true
            }
        if (ok && grantedCoins > 0) {
            settings.update { it.copy(playerCoins = (it.playerCoins + grantedCoins).coerceAtLeast(0)) }
        }
        return ok
    }

    suspend fun claimAllUnlockedPassTiers(unlockedTier: Int, claimedTiers: Set<Int>): Int {
        var count = 0
        for (t in 1..unlockedTier) {
            if (t !in claimedTiers && claimChessPassTier(t)) count++
        }
        return count
    }

    suspend fun claimPhantomObjective(state: PhantomObjectiveState): Boolean {
        if (!state.claimableNow || state.claimed) return false
        syncTrustedClock()
        val pid = activeProfileId()
        val obj = state.def
        val key = PhantomEventsCatalog.objectiveClaimKey(obj.id)
        val granted = grantSeasonPassXpAtomic(
            profileId = pid,
            txKey = key,
            source = "PHANTOM_EVENT",
            passXpDelta = obj.passXpReward,
            coinDelta = obj.coinReward,
            description = "Event objective: ${obj.title}",
        )
        if (granted) {
            db.challengeClaimDao().insert(ChallengeClaimEntity(profileId = pid, claimKey = key))
            obj.rewardId?.let { rid ->
                db.seasonPassDao().insertRewardIgnore(
                    PlayerRewardEntity(
                        profileId = pid,
                        rewardId = rid,
                        title = obj.title,
                        category = RewardCategory.BADGE.name,
                        linkedAssetId = rid,
                        sourceLabel = obj.eventId,
                    ),
                )
            }
        }
        return granted
    }

    suspend fun claimSeasonChallenge(challenge: SeasonChallengeStatus, claimKey: String): Boolean {
        if (!challenge.complete || challenge.claimed) return false
        syncTrustedClock()
        val pid = activeProfileId()
        if (db.challengeClaimDao().countClaim(pid, claimKey) > 0) return false
        val granted = grantSeasonPassXpAtomic(
            profileId = pid,
            txKey = claimKey,
            source = if (challenge.def.isWeekly) "SEASON_WEEKLY" else "SEASON_DAILY",
            passXpDelta = challenge.def.passXpReward,
            coinDelta = challenge.def.coinReward,
            description = challenge.def.title,
        )
        if (granted) {
            db.challengeClaimDao().insert(ChallengeClaimEntity(profileId = pid, claimKey = claimKey))
        }
        return granted
    }

    suspend fun equipRewardItem(item: RewardInventoryItem, equip: Boolean) {
        val pid = activeProfileId()
        if (!item.claimed) return
        if (equip) {
            db.seasonPassDao().equipExclusiveInCategory(pid, item.category.name, item.rewardId)
            when (item.category) {
                RewardCategory.CHESSBOARD -> settings.update { it.copy(boardThemeId = item.linkedAssetId) }
                RewardCategory.CHESS_PIECES -> settings.update { it.copy(pieceSetId = item.linkedAssetId, animePieceThemeId = "none") }
                RewardCategory.SOUND -> settings.update { it.copy(soundSetId = item.linkedAssetId) }
                RewardCategory.EFFECT -> {
                    val style = VictoryAnimationStyle.entries.firstOrNull { it.name == item.linkedAssetId } ?: VictoryAnimationStyle.VIOLET_BURST
                    settings.update { it.copy(victoryAnimation = style) }
                }
                RewardCategory.AVATAR -> {
                    val p = ensureDefaultProfile()
                    db.profileDao().upsert(p.copy(avatarKey = item.linkedAssetId))
                }
                RewardCategory.FRAME -> {
                    val p = ensureDefaultProfile()
                    db.profileDao().upsert(p.copy(profileFrameId = item.linkedAssetId))
                }
                RewardCategory.TITLE -> {
                    val p = ensureDefaultProfile()
                    db.profileDao().upsert(p.copy(title = item.linkedAssetId))
                }
                RewardCategory.BADGE -> {
                    val p = ensureDefaultProfile()
                    db.profileDao().upsert(p.copy(profileBadgeId = item.linkedAssetId))
                }
                RewardCategory.EMOJI -> {
                    settings.update { cur ->
                        val parts = cur.favoriteEmojiIdsCsv.split(',').filter { s -> s.isNotBlank() }.toMutableList()
                        if (item.linkedAssetId !in parts) parts.add(0, item.linkedAssetId)
                        cur.copy(favoriteEmojiIdsCsv = parts.take(8).joinToString(","))
                    }
                }
                RewardCategory.CURRENCY -> Unit
            }
        } else {
            db.seasonPassDao().setEquippedState(pid, item.rewardId, false)
        }
    }

    suspend fun syncSeasonProgressSnapshot(
        snapshots: List<com.nightfall.chess.core.events.PhantomEventSnapshot>,
        passXp: Int,
        puzzleBest: Int,
        winStreak: Int,
        dailyStatuses: List<SeasonChallengeStatus> = emptyList(),
        weeklyStatuses: List<SeasonChallengeStatus> = emptyList(),
        utcEpochDay: Long = 0L,
        utcWeek: Long = 0L,
    ) {
        val pid = activeProfileId()
        val prof = ensureDefaultProfile()
        val dao = db.seasonPassDao()
        val bossDefeated = snapshots.firstOrNull { it.def.id == "ev_dragons_gambit" }?.completedObjectives ?: 0
        val totalPts = snapshots.sumOf { it.earnedPoints }
        dao.upsertEventProgress(
            snapshots.map { s ->
                EventProgressEntity(
                    profileId = pid,
                    eventId = s.def.id,
                    pointsEarned = s.earnedPoints,
                    completedObjectives = s.completedObjectives,
                    bossStagesDefeated = if (s.def.id == "ev_dragons_gambit") s.completedObjectives else 0,
                    completed = s.allObjectivesDone,
                )
            },
        )
        dao.upsertObjectives(
            snapshots.flatMap { snap ->
                snap.objectives.map { st ->
                    EventObjectiveEntity(
                        profileId = pid,
                        objectiveId = st.def.id,
                        eventId = snap.def.id,
                        progressValue = st.progress,
                        targetValue = st.def.target,
                        completed = st.completed,
                        claimed = st.claimed,
                    )
                }
            },
        )
        if (dailyStatuses.isNotEmpty() && utcEpochDay > 0L) {
            dao.upsertDailyChallenges(
                dailyStatuses.map { st ->
                    DailyChallengeEntity(
                        profileId = pid,
                        utcEpochDay = utcEpochDay,
                        challengeId = st.def.id,
                        progressValue = st.progress,
                        targetValue = st.def.target,
                        completed = st.complete,
                        claimed = st.claimed,
                    )
                },
            )
        }
        if (weeklyStatuses.isNotEmpty() && utcWeek > 0L) {
            dao.upsertWeeklyChallenges(
                weeklyStatuses.map { st ->
                    WeeklyChallengeEntity(
                        profileId = pid,
                        utcWeek = utcWeek,
                        challengeId = st.def.id,
                        progressValue = st.progress,
                        targetValue = st.def.target,
                        completed = st.complete,
                        claimed = st.claimed,
                    )
                },
            )
        }
        dao.upsertLeaderboardEntry(
            EventLeaderboardEntity(
                profileId = pid,
                seasonId = SeasonManager.phantomAscension.id,
                displayName = prof.displayName,
                eventPoints = totalPts,
                passXp = passXp,
                puzzleBest = puzzleBest,
                bestWinStreak = winStreak,
                bossStages = bossDefeated,
            ),
        )
    }
}
