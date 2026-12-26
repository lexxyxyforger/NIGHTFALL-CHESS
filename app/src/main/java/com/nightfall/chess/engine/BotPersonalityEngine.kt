package com.nightfall.chess.engine

import com.nightfall.chess.core.chess.ChessVariant
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Piece
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.chess.VariantRules
import com.nightfall.chess.core.chess.fileOf
import com.nightfall.chess.core.chess.rankOf
import com.nightfall.chess.core.review.EngineLine
import kotlin.math.abs

/**
 * Controlled personality decision layer operating over Stockfish legal candidate lines.
 * Never invents illegal moves and constrains stylistic deviations within a strict centipawn budget.
 */
object BotPersonalityEngine {
    fun selectCandidate(
        position: Position,
        legalMoves: List<Move>,
        candidates: List<EngineLine>,
        bot: NightfallBot,
        variant: ChessVariant = ChessVariant.STANDARD,
    ): Move? {
        if (legalMoves.isEmpty()) return null
        val scored =
            candidates.mapNotNull { line ->
                val move = runCatching { Move.fromUci(line.move) }.getOrNull() ?: return@mapNotNull null
                if (!legalMoves.contains(move)) return@mapNotNull null
                // Normalize score from the side-to-move perspective
                val sideSign = if (position.white) 1 else -1
                move to (line.score * sideSign)
            }
        if (scored.isEmpty()) return null
        val bestScore = scored.maxOf { it.second }
        // Only deviate among competitive candidates so engine rating fidelity stays intact
        val toleranceCp =
            when {
                bot.rating >= 2300 -> 22
                bot.rating >= 1800 -> 38
                bot.rating >= 1300 -> 58
                else -> 85
            }
        val competitive = scored.filter { bestScore - it.second <= toleranceCp }
        if (competitive.size <= 1) return scored.first().first

        val isEndgame = position.pieceMaterial(true) + position.pieceMaterial(false) <= 26
        val enemyKingSq = position.kingSquare(!position.white)

        return competitive.maxByOrNull { (move, cpScore) ->
            val styleBonus = scoreStyleBias(position, move, variant, bot, isEndgame, enemyKingSq)
            cpScore.toFloat() + styleBonus
        }?.first ?: scored.first().first
    }

    private fun scoreStyleBias(
        pos: Position,
        move: Move,
        variant: ChessVariant,
        bot: NightfallBot,
        isEndgame: Boolean,
        enemyKingSq: Int,
    ): Float {
        val after = VariantRules.play(pos, move, variant)
        val isCapture = pos.isCapture(move)
        val isCheck = after.kingSquare(after.white) >= 0 && after.inCheck()
        val isCastle = pos.isCastle(move)
        val movedPiece = abs(pos[move.from])
        val toRank = rankOf(move.to)
        val toFile = fileOf(move.to)
        val centerBonus = if (toFile in 2..5 && toRank in 2..5) 1f else 0f
        val forwardStep = if (pos.white) (toRank - rankOf(move.from)) else (rankOf(move.from) - toRank)
        val nearEnemyKing =
            if (enemyKingSq >= 0) {
                val dist = abs(toFile - fileOf(enemyKingSq)) + abs(toRank - rankOf(enemyKingSq))
                (6 - dist).coerceAtLeast(0).toFloat()
            } else {
                0f
            }

        var bias = 0f
        when (bot.archetype) {
            BotArchetype.AGGRESSIVE,
            BotArchetype.GAMBIT_PLAYER,
            BotArchetype.SACRIFICIAL_ATTACKER,
            BotArchetype.TRICKY, -> {
                if (isCheck) bias += 18f * (0.6f + bot.riskTolerance)
                if (isCapture) bias += 10f
                bias += forwardStep.coerceAtLeast(0) * 3.5f
                bias += nearEnemyKing * 4.2f
            }
            BotArchetype.TACTICAL,
            BotArchetype.CALCULATING,
            BotArchetype.SPEED_PLAYER, -> {
                if (isCheck) bias += 14f
                if (isCapture) bias += 12f
                bias += centerBonus * 6f
            }
            BotArchetype.DEFENSIVE,
            BotArchetype.POSITIONAL,
            BotArchetype.STRATEGIC, -> {
                if (isCastle) bias += 24f
                if (!isCapture) bias += 7f
                bias += centerBonus * 10f
                if (movedPiece == Piece.KING && !isEndgame && !isCastle) bias -= 16f
            }
            BotArchetype.ENDGAME_SPECIALIST,
            BotArchetype.ENDGAME_MASTER, -> {
                if (isEndgame && movedPiece == Piece.KING) bias += 18f + centerBonus * 8f
                if (isEndgame && movedPiece == Piece.PAWN) bias += forwardStep.coerceAtLeast(0) * 7f
                bias += centerBonus * 6f
            }
            else -> {
                if (isCheck) bias += 8f * bot.riskTolerance
                bias += centerBonus * 5f
            }
        }
        return bias
    }
}
