package com.nightfall.chess.core.training

import com.nightfall.chess.core.chess.sqName
import kotlin.random.Random

enum class CoordinateReflexTier(
    val level: Int,
    val title: String,
    val description: String,
    val showCoordinates: Boolean,
    val randomizeFlip: Boolean,
    val hidePieces: Boolean,
    val durationSec: Int,
) {
    FOUNDATION(1, "Foundation", "White view with visible file/rank coordinates.", true, false, false, 45),
    STANDARD(2, "Standard", "White view with hidden coordinates.", false, false, false, 30),
    FLIP_MASTERY(3, "Flip Mastery", "Mixed White & Black orientations with hidden coordinates.", false, true, false, 30),
    BLITZ_BLIND(4, "Blitz Blind", "Pieces hidden — pure board spatial memory under clock.", false, true, true, 30),
}

object CoordinateReflexEngine {
    /** Picks a random square index 0..63 distinct from [previousSquare]. */
    fun nextSquare(
        previousSquare: Int? = null,
        random: Random = Random.Default,
    ): Int {
        var candidate = random.nextInt(64)
        if (previousSquare != null && candidate == previousSquare) {
            candidate = (candidate + 1 + random.nextInt(63)) % 64
        }
        return candidate
    }

    fun squareLabel(square: Int): String = sqName(square)

    fun accuracyPercent(hits: Int, attempts: Int): Int {
        if (attempts <= 0) return 100
        return ((hits * 100.0) / attempts).toInt().coerceIn(0, 100)
    }

    fun avgReactionMs(totalReactionMs: Long, hits: Int): Long {
        if (hits <= 0) return 0L
        return totalReactionMs / hits
    }
}
