package com.nightfall.chess.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nightfall.chess.core.chess.ChessVariant
import com.nightfall.chess.core.chess.MaterialOdds
import com.nightfall.chess.core.events.ChessPassCatalog
import com.nightfall.chess.core.events.EventMissionProgress
import com.nightfall.chess.core.events.PhantomEventSnapshot
import com.nightfall.chess.core.events.PhantomEventsCatalog
import com.nightfall.chess.core.events.PhantomObjectiveState
import com.nightfall.chess.core.events.RewardInventoryItem
import com.nightfall.chess.core.events.SeasonActivityMetrics
import com.nightfall.chess.core.events.SeasonChallengeStatus
import com.nightfall.chess.core.events.SeasonManager
import com.nightfall.chess.core.rating.DailyTaskStatus
import com.nightfall.chess.core.rating.MysteryRewardOutcome
import com.nightfall.chess.core.rating.TimeControlPreset
import com.nightfall.chess.core.settings.SettingsCodec
import com.nightfall.chess.core.update.UpdateUiState
import com.nightfall.chess.data.update.UpdateRepository
import com.nightfall.chess.ui.notifications.LocalNotificationHelper
import com.nightfall.chess.data.local.db.AchievementEntity
import com.nightfall.chess.data.local.db.ActiveMatchEntity
import com.nightfall.chess.data.local.db.ChessPassEntity
import com.nightfall.chess.data.local.db.CustomPuzzleEntity
import com.nightfall.chess.data.local.db.EndgameCompletionEntity
import com.nightfall.chess.data.local.db.EventLeaderboardEntity
import com.nightfall.chess.data.local.db.EventProgressEntity
import com.nightfall.chess.data.local.db.GameEntity
import com.nightfall.chess.data.local.db.LessonCompletionEntity
import com.nightfall.chess.data.local.db.PlayerRewardEntity
import com.nightfall.chess.data.local.db.ProfileEntity
import com.nightfall.chess.data.local.db.PuzzleAttemptEntity
import com.nightfall.chess.data.local.db.RankHistoryEntity
import com.nightfall.chess.data.local.db.RatingHistoryEntity
import com.nightfall.chess.data.local.db.RewardTransactionEntity
import com.nightfall.chess.data.local.db.TournamentEntity
import com.nightfall.chess.data.local.prefs.UserSettings
import com.nightfall.chess.data.repository.NightfallRepository
import com.nightfall.chess.di.AppContainer
import com.nightfall.chess.engine.BotCatalog
import com.nightfall.chess.engine.NightfallBot
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MatchLaunchConfig(
    val isTwoPlayer: Boolean = false,
    val bot: NightfallBot = BotCatalog.bots[8], // Bastion 1150
    val playerIsWhite: Boolean = true,
    val timePreset: TimeControlPreset = TimeControlPreset.presets[7], // Rapid 10+0
    val rated: Boolean = true,
    val variant: ChessVariant = ChessVariant.STANDARD,
    val odds: MaterialOdds = MaterialOdds.NONE,
    val customStartFen: String? = null,
    val endgameDrillId: String? = null,
    val tournamentId: String? = null,
    val opponentAvatarId: String? = null,
    val opponentBannerId: String? = null,
    val resumeMatch: ActiveMatchEntity? = null,
)

class NightfallViewModel(
    val container: AppContainer,
) : ViewModel() {
    val repo: NightfallRepository = container.repository
    val updateRepo: UpdateRepository = container.updateRepository

    val updateState: StateFlow<UpdateUiState> = updateRepo.state

    val settings: StateFlow<UserSettings> =
        repo.settings.settings.stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    val profile: StateFlow<ProfileEntity?> =
        repo.observeProfile().stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val allProfiles: StateFlow<List<ProfileEntity>> =
        repo.observeAllProfiles().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val games: StateFlow<List<GameEntity>> =
        repo.observeGames().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val ratingHistory: StateFlow<List<RatingHistoryEntity>> =
        repo.observeRatingHistory().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val rankHistory: StateFlow<List<RankHistoryEntity>> =
        repo.observeRankHistory().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val puzzleAttempts: StateFlow<List<PuzzleAttemptEntity>> =
        repo.observePuzzleAttempts().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val missedPuzzles: StateFlow<List<PuzzleAttemptEntity>> =
        repo.observeMissedPuzzles().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val customPuzzles: StateFlow<List<CustomPuzzleEntity>> =
        repo.observeCustomPuzzles().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val achievements: StateFlow<List<AchievementEntity>> =
        repo.observeAchievements().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val endgameCompletions: StateFlow<List<EndgameCompletionEntity>> =
        repo.observeEndgameCompletions().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val lessonCompletions: StateFlow<List<LessonCompletionEntity>> =
        repo.observeLessonCompletions().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val tournaments: StateFlow<List<TournamentEntity>> =
        repo.observeTournaments().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val claimKeys: StateFlow<Set<String>> =
        repo.observeClaimKeys().stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val activeMatch: StateFlow<ActiveMatchEntity?> =
        repo.observeActiveMatch().stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val rewardTransactions: StateFlow<List<RewardTransactionEntity>> =
        repo.observeRewardTransactions().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val chessPass: StateFlow<ChessPassEntity?> =
        repo.observeChessPass().stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val playerRewards: StateFlow<List<PlayerRewardEntity>> =
        repo.observePlayerRewards().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val eventProgressList: StateFlow<List<EventProgressEntity>> =
        repo.observeEventProgress().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val seasonLeaderboard: StateFlow<List<EventLeaderboardEntity>> =
        repo.observeSeasonLeaderboard().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _toast = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toast = _toast.asSharedFlow()

    var pendingMatchConfig: MatchLaunchConfig = MatchLaunchConfig()
    var pendingMatchmakingPreset: TimeControlPreset = TimeControlPreset.presets[7]
    var pendingAnalysisFen: String? = null

    init {
        viewModelScope.launch {
            repo.ensureDefaultProfile()
            repo.ensureSeasonSeeded()
            repo.syncTrustedClock()
            launch {
                repo.unlockedNotifications.collect { list ->
                    val s = settings.value
                    for (a in list) {
                        if (s.notifyAchievements) {
                            _toast.tryEmit("Achievement unlocked: ${a.title} (+${a.xpReward} XP)")
                            LocalNotificationHelper.postOfflineAlert(
                                context = container.appContext,
                                settings = s,
                                categoryEnabled = s.notifyAchievements,
                                notificationId = a.id.hashCode(),
                                title = "Achievement Unlocked: ${a.title}",
                                body = "+${a.xpReward} XP earned in offline play.",
                            )
                        }
                    }
                }
            }
            launch {
                repo.rankTransitions.collect { ev ->
                    val verb = if (ev.isPromotion) "Promoted to" else "Moved to"
                    _toast.tryEmit("${ev.category.label}: $verb ${ev.newRank.name} (${ev.rating})")
                }
            }
            launch {
                repo.rankedMatchResults.collect { res ->
                    val msg =
                        if (res.transition != null) {
                            val dir = if (res.transition.promoted) "LEAGUE PROMOTION" else "League Update"
                            "$dir: ${res.leagueAfter.emblem} ${res.leagueAfter.name} (${res.update.newRating} Elo)"
                        } else {
                            "${res.category.label}: ${res.update.reason}"
                        }
                    _toast.tryEmit(msg)
                }
            }
        }
    }

    fun showMessage(msg: String) {
        _toast.tryEmit(msg)
    }

    fun updateSettings(transform: (UserSettings) -> UserSettings) {
        viewModelScope.launch { repo.settings.update(transform) }
    }

    fun exportSettingsJson(): String = SettingsCodec.encodeSettings(settings.value)

    fun importSettingsJson(raw: String): Result<UserSettings> {
        val parsed = SettingsCodec.decodeSettings(raw, settings.value)
        parsed.onSuccess { next ->
            viewModelScope.launch { repo.settings.update { next } }
        }
        return parsed
    }

    fun completeOnboarding(username: String, avatarKey: String, countryCode: String) {
        viewModelScope.launch {
            repo.ensureDefaultProfile(username)
            repo.updateProfile(username, username, "Initiate", "Offline chess competitor.", countryCode, avatarKey)
            repo.settings.update { it.copy(onboardingDone = true) }
        }
    }

    fun saveProfile(
        username: String,
        displayName: String,
        title: String,
        bio: String,
        countryCode: String,
        avatarKey: String,
    ) {
        viewModelScope.launch {
            repo.updateProfile(username, displayName, title, bio, countryCode, avatarKey)
            showMessage("Profile saved")
        }
    }

    fun saveAvatar(avatarKey: String) {
        viewModelScope.launch {
            repo.updateProfileAvatar(avatarKey)
            showMessage("Avatar updated")
        }
    }

    fun saveProfileCustomization(
        profileBackgroundId: String,
        profileFrameId: String,
        profileBadgeId: String,
        profileAccentHex: Long,
        profileLayout: String,
        profileEmojisCsv: String,
        customAvatarUri: String,
        favoriteTimeMode: String,
    ) {
        viewModelScope.launch {
            repo.updateProfileCustomization(
                profileBackgroundId,
                profileFrameId,
                profileBadgeId,
                profileAccentHex,
                profileLayout,
                profileEmojisCsv,
                customAvatarUri,
                favoriteTimeMode,
            )
            showMessage("Profile customization saved")
        }
    }

    fun createProfile(username: String, countryCode: String, avatarKey: String) {
        viewModelScope.launch {
            repo.createProfile(username, countryCode, avatarKey)
            showMessage("Switched to new local profile")
        }
    }

    fun switchProfile(profileId: String) {
        viewModelScope.launch {
            repo.switchProfile(profileId)
            showMessage("Active profile switched")
        }
    }

    fun claimDailyTask(status: DailyTaskStatus) {
        viewModelScope.launch {
            val ok = repo.claimDailyTask(status)
            if (ok) {
                showMessage("Claimed +${status.task.xpReward} XP & +${status.task.coinReward} Coins!")
            } else {
                showMessage("Task reward already claimed or incomplete")
            }
        }
    }

    fun claimDailyMysteryChest(onResult: (MysteryRewardOutcome?) -> Unit) {
        viewModelScope.launch {
            val outcome = repo.claimDailyMysteryChest()
            if (outcome != null) {
                showMessage("Mystery Chest: ${outcome.label}")
            } else {
                showMessage("Daily Mystery Chest already claimed today")
            }
            onResult(outcome)
        }
    }

    fun claimEventMission(progress: EventMissionProgress) {
        viewModelScope.launch {
            val ok = repo.claimEventMission(progress)
            if (ok) {
                showMessage("Event Reward: +${progress.mission.xpReward} XP & +${progress.mission.coinReward} Coins!")
            } else {
                showMessage("Event mission cannot be claimed")
            }
        }
    }

    fun prepareResumeMatch(saved: ActiveMatchEntity): MatchLaunchConfig {
        val baseBot = BotCatalog.botById(saved.botId).let {
            if (saved.botId.startsWith("rot_") || saved.botRating != it.rating) {
                BotCatalog.customBot(saved.botRating).copy(id = saved.botId)
            } else {
                it
            }
        }
        val preset = TimeControlPreset.byId(saved.timePresetId)
        val variant = ChessVariant.entries.firstOrNull { it.id == saved.variantId } ?: ChessVariant.STANDARD
        val odds = MaterialOdds.entries.firstOrNull { it.id == saved.oddsId } ?: MaterialOdds.NONE
        val cfg =
            MatchLaunchConfig(
                isTwoPlayer = saved.isTwoPlayer,
                bot = baseBot,
                playerIsWhite = saved.playerIsWhite,
                timePreset = preset,
                rated = saved.rated,
                variant = variant,
                odds = odds,
                customStartFen = saved.startFen.takeIf { it.isNotBlank() && it != com.nightfall.chess.core.chess.Position.START_FEN },
                endgameDrillId = saved.endgameDrillId,
                tournamentId = saved.tournamentId,
                opponentAvatarId = saved.opponentAvatarId,
                opponentBannerId = saved.opponentBannerId,
                resumeMatch = saved,
            )
        pendingMatchConfig = cfg
        return cfg
    }

    fun discardInterruptedMatch() {
        viewModelScope.launch {
            repo.clearActiveMatch()
            showMessage("Saved match discarded")
        }
    }

    fun checkUpdatesOnForeground() {
        if (!settings.value.autoUpdateCheckEnabled) return
        viewModelScope.launch { updateRepo.checkForUpdates(forceManual = false) }
    }

    fun checkForUpdatesManual() {
        viewModelScope.launch {
            val res = updateRepo.checkForUpdates(forceManual = true)
            res.uiState.lastErrorMessage?.let { showMessage(it) }
                ?: if (res.uiState.hasNewerVersion) {
                    showMessage("Update available: NIGHTFALL CHESS ${res.uiState.availableUpdate?.manifest?.versionName}")
                } else {
                    showMessage("NIGHTFALL CHESS is up to date")
                }
        }
    }

    fun loadReleaseHistory() {
        viewModelScope.launch { updateRepo.loadReleaseHistory() }
    }

    fun downloadUpdateApk() {
        viewModelScope.launch {
            updateRepo.downloadAvailableApk()
                .onSuccess { showMessage("Verified official APK ready to install") }
                .onFailure { err -> showMessage(err.message ?: "APK download/verification failed") }
        }
    }

    fun installDownloadedApk() {
        if (!updateRepo.downloadManager.canRequestPackageInstalls()) {
            showMessage("Allow install unknown apps for NIGHTFALL CHESS to continue")
            container.appContext.startActivity(updateRepo.downloadManager.openInstallUnknownAppsSettings())
            return
        }
        updateRepo.installVerifiedApk()
            .onFailure { err -> showMessage(err.message ?: "Unable to launch package installer") }
    }

    fun remindUpdateLater(versionCode: Long) {
        viewModelScope.launch { updateRepo.remindLater(versionCode) }
    }

    fun setUpdateWorkerConfig(enabled: Boolean, intervalHours: Int) {
        updateRepo.rescheduleBackgroundWorker(enabled, intervalHours)
    }

    fun buildSeasonActivityMetrics(): SeasonActivityMetrics {
        val season = SeasonManager.phantomAscension
        val startMs = SeasonManager.dayMillisUtc(season.startDateUtc)
        val endMs = SeasonManager.endOfDayMillisUtc(season.endDateUtc)
        val allGames = games.value
        val sGames = allGames.filter { it.playedAt in startMs..endMs && it.mode != "IMPORTED" }
        val winsList = sGames.filter { (it.playerIsWhite && it.result == "1-0") || (!it.playerIsWhite && it.result == "0-1") }
        val drawsList = sGames.filter { it.result == "1/2-1/2" }
        val rankedWins = winsList.count { it.mode == "BOT_RANKED" }
        val blitzWins = winsList.count { it.timeCategory == "BLITZ" }
        val rapidCount = sGames.count { it.timeCategory == "RAPID" }
        val bulletCount = sGames.count { it.timeCategory == "BULLET" }

        val sPuzzles = puzzleAttempts.value.filter { it.attemptedAt in startMs..endMs && it.solvedClean }
        val themeSet = sPuzzles.flatMap { it.themes.split(',') }.map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        val highAcc = sGames.count { g ->
            g.hasReview && (if (g.playerIsWhite) g.accuracyWhite else g.accuracyBlack) >= 70.0
        }

        val defeatedBossIds =
            PhantomEventsCatalog.events
                .flatMap { it.bossPhases }
                .filter { phase ->
                    winsList.any { g ->
                        val opp = if (g.playerIsWhite) g.blackName else g.whiteName
                        opp.equals(phase.bossName, ignoreCase = true)
                    }
                }
                .map { it.botId }
                .toSet()

        return SeasonActivityMetrics(
            matchesInSeason = sGames.size,
            winsInSeason = winsList.size,
            rankedWinsInSeason = rankedWins,
            drawsOrWinsInSeason = winsList.size + drawsList.size,
            rapidGamesInSeason = rapidCount,
            blitzWinsInSeason = blitzWins,
            bulletGamesInSeason = bulletCount,
            maxWinStreak = profile.value?.longestWinStreak ?: 0,
            puzzlesSolvedInSeason = sPuzzles.size,
            distinctTacticalThemesSolved = themeSet.size,
            bestRushScore = profile.value?.bestRushScore ?: 0,
            analyzedGamesWithHighAccuracy = highAcc,
            defeatedBotIds = defeatedBossIds,
        )
    }

    fun syncSeasonMetricsToDb(
        snapshots: List<PhantomEventSnapshot>,
        dailyStatuses: List<SeasonChallengeStatus> = emptyList(),
        weeklyStatuses: List<SeasonChallengeStatus> = emptyList(),
        utcEpochDay: Long = 0L,
        utcWeek: Long = 0L,
    ) {
        viewModelScope.launch {
            repo.syncSeasonProgressSnapshot(
                snapshots = snapshots,
                passXp = chessPass.value?.totalPassXp ?: 0,
                puzzleBest = profile.value?.bestRushScore ?: 0,
                winStreak = profile.value?.longestWinStreak ?: 0,
                dailyStatuses = dailyStatuses,
                weeklyStatuses = weeklyStatuses,
                utcEpochDay = utcEpochDay,
                utcWeek = utcWeek,
            )
        }
    }

    fun claimPhantomObjective(state: PhantomObjectiveState) {
        viewModelScope.launch {
            val ok = repo.claimPhantomObjective(state)
            if (ok) showMessage("Claimed +${state.def.passXpReward} Pass XP & +${state.def.coinReward} Coins")
        }
    }

    fun claimChessPassTier(tier: Int) {
        viewModelScope.launch {
            val ok = repo.claimChessPassTier(tier)
            if (ok) showMessage("Chess Pass Tier $tier unlocked and added to Inventory!")
        }
    }

    fun claimAllUnlockedPassTiers(unlockedTier: Int, claimedTiers: Set<Int>) {
        viewModelScope.launch {
            val n = repo.claimAllUnlockedPassTiers(unlockedTier, claimedTiers)
            if (n > 0) showMessage("Claimed $n Chess Pass tier reward(s)!")
            else showMessage("All unlocked tiers already claimed")
        }
    }

    fun claimSeasonChallenge(challenge: SeasonChallengeStatus, key: String) {
        viewModelScope.launch {
            val ok = repo.claimSeasonChallenge(challenge, key)
            if (ok) showMessage("Challenge complete: +${challenge.def.passXpReward} Pass XP & +${challenge.def.coinReward} Coins!")
        }
    }

    fun equipRewardItem(item: RewardInventoryItem, equip: Boolean) {
        viewModelScope.launch {
            repo.equipRewardItem(item, equip)
            showMessage(if (equip) "Equipped ${item.title}" else "Unequipped ${item.title}")
        }
    }

    fun launchBossMatch(bossBotId: String) {
        val bossBot = BotCatalog.botById(bossBotId)
        pendingMatchConfig =
            MatchLaunchConfig(
                isTwoPlayer = false,
                bot = bossBot,
                playerIsWhite = true,
                timePreset = TimeControlPreset.presets[7],
                rated = false,
            )
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = NightfallViewModel(container) as T
    }
}
