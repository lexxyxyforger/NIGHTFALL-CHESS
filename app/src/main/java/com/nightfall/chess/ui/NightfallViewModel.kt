package com.nightfall.chess.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nightfall.chess.core.chess.ChessVariant
import com.nightfall.chess.core.chess.MaterialOdds
import com.nightfall.chess.core.events.EventMissionProgress
import com.nightfall.chess.core.rating.DailyTaskStatus
import com.nightfall.chess.core.rating.MysteryRewardOutcome
import com.nightfall.chess.core.rating.TimeControlPreset
import com.nightfall.chess.data.local.db.AchievementEntity
import com.nightfall.chess.data.local.db.CustomPuzzleEntity
import com.nightfall.chess.data.local.db.EndgameCompletionEntity
import com.nightfall.chess.data.local.db.GameEntity
import com.nightfall.chess.data.local.db.LessonCompletionEntity
import com.nightfall.chess.data.local.db.ProfileEntity
import com.nightfall.chess.data.local.db.PuzzleAttemptEntity
import com.nightfall.chess.data.local.db.RankHistoryEntity
import com.nightfall.chess.data.local.db.RatingHistoryEntity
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
)

class NightfallViewModel(
    val container: AppContainer,
) : ViewModel() {
    val repo: NightfallRepository = container.repository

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

    private val _toast = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toast = _toast.asSharedFlow()

    var pendingMatchConfig: MatchLaunchConfig = MatchLaunchConfig()
    var pendingMatchmakingPreset: TimeControlPreset = TimeControlPreset.presets[7]
    var pendingAnalysisFen: String? = null

    init {
        viewModelScope.launch {
            repo.ensureDefaultProfile()
            repo.syncTrustedClock()
            launch {
                repo.unlockedNotifications.collect { list ->
                    for (a in list) {
                        _toast.tryEmit("Achievement unlocked: ${a.title} (+${a.xpReward} XP)")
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

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = NightfallViewModel(container) as T
    }
}
