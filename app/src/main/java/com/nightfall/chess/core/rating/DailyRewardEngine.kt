package com.nightfall.chess.core.rating

import com.nightfall.chess.core.customization.AvatarCatalog
import com.nightfall.chess.core.customization.ProfileBannerCatalog
import java.time.LocalDate
import kotlin.random.Random

enum class DailyTaskType {
    PLAY_1,
    WIN_1,
    PLAY_3,
    SOLVE_PUZZLE,
    WIN_STRONGER,
}

data class DailyRewardTask(
    val id: String,
    val type: DailyTaskType,
    val title: String,
    val description: String,
    val target: Int,
    val xpReward: Int,
    val coinReward: Int,
)

data class DailyTaskStatus(
    val task: DailyRewardTask,
    val progress: Int,
    val complete: Boolean,
    val claimed: Boolean,
)

sealed interface MysteryRewardOutcome {
    val label: String
    val emoji: String
    val xpGain: Int
    val coinGain: Int
    val bonusBannerId: String? get() = null
    val bonusAvatarId: String? get() = null

    data class XpPack(override val xpGain: Int) : MysteryRewardOutcome {
        override val label: String = "+$xpGain Bonus EXP!"
        override val emoji: String = "⚡"
        override val coinGain: Int = 0
    }

    data class CoinPack(override val coinGain: Int) : MysteryRewardOutcome {
        override val label: String = "+$coinGain Nightfall Coins!"
        override val emoji: String = "🪙"
        override val xpGain: Int = 0
    }

    data class BannerUnlock(val bannerId: String, val bannerName: String) : MysteryRewardOutcome {
        override val label: String = "Bonus Banner Feature: $bannerName"
        override val emoji: String = "🖼️"
        override val xpGain: Int = 75
        override val coinGain: Int = 25
        override val bonusBannerId: String = bannerId
    }

    data class AvatarUnlock(val avatarId: String, val avatarName: String) : MysteryRewardOutcome {
        override val label: String = "Bonus Portrait Showcase: $avatarName"
        override val emoji: String = "🎭"
        override val xpGain: Int = 75
        override val coinGain: Int = 25
        override val bonusAvatarId: String = avatarId
    }
}

data class DailyActivitySnapshot(
    val gamesToday: Int,
    val winsToday: Int,
    val puzzlesToday: Int,
    val beatStrongerToday: Boolean,
)

object DailyRewardEngine {
    val dailyTasks: List<DailyRewardTask> =
        listOf(
            DailyRewardTask("dr_play1", DailyTaskType.PLAY_1, "First Warmup", "Play 1 match today", 1, 60, 30),
            DailyRewardTask("dr_win1", DailyTaskType.WIN_1, "Taste of Victory", "Win 1 match today", 1, 100, 50),
            DailyRewardTask("dr_play3", DailyTaskType.PLAY_3, "Daily Grinder", "Play 3 matches today", 3, 140, 75),
            DailyRewardTask("dr_puzzle1", DailyTaskType.SOLVE_PUZZLE, "Daily Sharpness", "Solve 1 tactical puzzle today", 1, 50, 25),
            DailyRewardTask("dr_upset", DailyTaskType.WIN_STRONGER, "Giant Slayer", "Defeat a higher-rated opponent today", 1, 150, 100),
        )

    /** Monotonic epoch-day guard prevents clock rollbacks from re-enabling already claimed daily rewards. */
    fun trustedEpochDay(deviceEpochDay: Long, highestObservedEpochDay: Long): Long =
        maxOf(deviceEpochDay, highestObservedEpochDay)

    fun claimKey(taskId: String, trustedDay: Long): String = "daily_reward_${taskId}_$trustedDay"

    fun chestClaimKey(trustedDay: Long): String = "daily_mystery_chest_$trustedDay"

    fun evaluateTasks(
        snapshot: DailyActivitySnapshot,
        trustedDay: Long,
        claimedKeys: Set<String>,
    ): List<DailyTaskStatus> =
        dailyTasks.map { t ->
            val raw =
                when (t.type) {
                    DailyTaskType.PLAY_1, DailyTaskType.PLAY_3 -> snapshot.gamesToday
                    DailyTaskType.WIN_1 -> snapshot.winsToday
                    DailyTaskType.SOLVE_PUZZLE -> snapshot.puzzlesToday
                    DailyTaskType.WIN_STRONGER -> if (snapshot.beatStrongerToday) 1 else 0
                }
            val prog = raw.coerceAtMost(t.target)
            DailyTaskStatus(
                task = t,
                progress = prog,
                complete = prog >= t.target,
                claimed = claimKey(t.id, trustedDay) in claimedKeys,
            )
        }

    fun rollMysteryReward(seed: Long = System.currentTimeMillis()): MysteryRewardOutcome {
        val rng = Random(seed)
        val roll = rng.nextInt(100)
        return when {
            roll < 28 -> MysteryRewardOutcome.XpPack(50)
            roll < 48 -> MysteryRewardOutcome.XpPack(100)
            roll < 58 -> MysteryRewardOutcome.XpPack(200)
            roll < 78 -> MysteryRewardOutcome.CoinPack(50)
            roll < 90 -> MysteryRewardOutcome.CoinPack(100)
            roll < 95 -> {
                val b = ProfileBannerCatalog.all[rng.nextInt(ProfileBannerCatalog.all.size)]
                MysteryRewardOutcome.BannerUnlock(b.id, b.name)
            }
            else -> {
                val av = AvatarCatalog.all[rng.nextInt(AvatarCatalog.all.size)]
                MysteryRewardOutcome.AvatarUnlock(av.id, av.name)
            }
        }
    }

    const val MAX_PLAYER_LEVEL = 100
}
