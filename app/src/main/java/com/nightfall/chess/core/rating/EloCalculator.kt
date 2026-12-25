package com.nightfall.chess.core.rating

import kotlin.math.pow
import kotlin.math.roundToInt

enum class TimeCategory(val label: String) {
    BULLET("Bullet"),
    BLITZ("Blitz"),
    RAPID("Rapid"),
    CLASSICAL("Classical"),
    PUZZLE("Puzzles"),
    TRAINING("Training"),
    VARIANT("Variant"),
}

data class TimeControlPreset(
    val id: String,
    val label: String,
    val baseSeconds: Int,
    val incrementSeconds: Int,
    val category: TimeCategory,
    val delaySeconds: Int = 0,
) {
    val headerValue: String
        get() = if (delaySeconds > 0) "$baseSeconds+$incrementSeconds/$delaySeconds" else "$baseSeconds+$incrementSeconds"

    companion object {
        val presets =
            listOf(
                TimeControlPreset("bullet_1_0", "1+0", 60, 0, TimeCategory.BULLET),
                TimeControlPreset("bullet_1_1", "1+1", 60, 1, TimeCategory.BULLET),
                TimeControlPreset("bullet_2_1", "2+1", 120, 1, TimeCategory.BULLET),
                TimeControlPreset("blitz_3_0", "3+0", 180, 0, TimeCategory.BLITZ),
                TimeControlPreset("blitz_3_2", "3+2", 180, 2, TimeCategory.BLITZ),
                TimeControlPreset("blitz_5_0", "5+0", 300, 0, TimeCategory.BLITZ),
                TimeControlPreset("blitz_5_3", "5+3", 300, 3, TimeCategory.BLITZ),
                TimeControlPreset("rapid_10_0", "10+0", 600, 0, TimeCategory.RAPID),
                TimeControlPreset("rapid_10_5", "10+5", 600, 5, TimeCategory.RAPID),
                TimeControlPreset("rapid_15_10", "15+10", 900, 10, TimeCategory.RAPID),
                TimeControlPreset("classical_30_0", "30+0", 1800, 0, TimeCategory.CLASSICAL),
                TimeControlPreset("classical_30_20", "30+20", 1800, 20, TimeCategory.CLASSICAL),
            )

        fun byId(id: String): TimeControlPreset = presets.firstOrNull { it.id == id } ?: presets[7]

        fun categorize(baseSeconds: Int, incrementSeconds: Int): TimeCategory {
            val estimatedSeconds = baseSeconds + 40 * incrementSeconds
            return when {
                estimatedSeconds < 180 -> TimeCategory.BULLET
                estimatedSeconds < 600 -> TimeCategory.BLITZ
                estimatedSeconds < 1800 -> TimeCategory.RAPID
                else -> TimeCategory.CLASSICAL
            }
        }
    }
}

data class RatingUpdate(
    val oldRating: Int,
    val newRating: Int,
    val delta: Int,
    val expected: Double,
    val kFactor: Double,
    val provisional: Boolean,
    val reason: String = "",
)

object EloCalculator {
    const val PROVISIONAL_GAMES = 20
    const val MIN_RATING = 100
    const val MAX_RATING = 3400

    /** Standard Elo expected score for player A against player B. */
    fun expectedScore(playerRating: Int, opponentRating: Int): Double =
        1.0 / (1.0 + 10.0.pow((opponentRating - playerRating) / 400.0))

    /**
     * K-factor: provisional players are more volatile (40), established players
     * use 24 below 2100 and 16 above. Configurable by callers via [customK].
     */
    fun kFactor(playerRating: Int, gamesPlayed: Int, customK: Double? = null): Double {
        if (customK != null) return customK.coerceIn(1.0, 64.0)
        return when {
            gamesPlayed < PROVISIONAL_GAMES -> 40.0
            playerRating < 2100 -> 24.0
            else -> 16.0
        }
    }

    fun isProvisional(gamesPlayed: Int): Boolean = gamesPlayed < PROVISIONAL_GAMES

    /** Full Elo update with expected score, K-factor, anti-farming damping, and reason explanation. */
    fun update(
        playerRating: Int,
        opponentRating: Int,
        score: Double,
        gamesPlayed: Int,
        customK: Double? = null,
        repeatSameBotCount: Int = 0,
    ): RatingUpdate {
        val expected = expectedScore(playerRating, opponentRating)
        val baseK = kFactor(playerRating, gamesPlayed, customK)
        val repeatMultiplier =
            if (score > 0.5 && repeatSameBotCount >= 2) {
                when (repeatSameBotCount) {
                    2 -> 0.65
                    3 -> 0.45
                    else -> 0.30
                }
            } else {
                1.0
            }
        val k = baseK * repeatMultiplier
        val raw = playerRating + k * (score - expected)
        // Never protect a player from a loss: negative deltas are always applied.
        val newRating = raw.roundToInt().coerceIn(MIN_RATING, MAX_RATING)
        val delta = newRating - playerRating
        val diff = opponentRating - playerRating
        val relText =
            when {
                diff >= 100 -> "higher-rated ($opponentRating)"
                diff <= -100 -> "lower-rated ($opponentRating)"
                else -> "even-rated ($opponentRating)"
            }
        val baseReason =
            when {
                score == 1.0 -> "Victory vs $relText opponent (${if (delta >= 0) "+$delta" else delta} Elo)"
                score == 0.0 -> "Defeat vs $relText opponent ($delta Elo)"
                else -> "Draw vs $relText opponent (${if (delta >= 0) "+$delta" else delta} Elo)"
            }
        val fullReason =
            if (repeatMultiplier < 1.0) "$baseReason · Repeat-match damping applied" else baseReason
        return RatingUpdate(
            oldRating = playerRating,
            newRating = newRating,
            delta = delta,
            expected = expected,
            kFactor = k,
            provisional = isProvisional(gamesPlayed),
            reason = fullReason,
        )
    }

    /**
     * Standard Elo update. Score: 1.0 = win, 0.5 = draw, 0.0 = loss.
     * Kept for backwards compatibility with existing call sites/tests.
     */
    fun calculate(
        playerRating: Int,
        opponentRating: Int,
        score: Double,
        gamesPlayed: Int,
    ): Int = update(playerRating, opponentRating, score, gamesPlayed).newRating
}
