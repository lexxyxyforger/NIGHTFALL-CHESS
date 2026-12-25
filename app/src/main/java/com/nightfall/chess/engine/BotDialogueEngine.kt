package com.nightfall.chess.engine

import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Piece
import com.nightfall.chess.core.chess.Position
import kotlin.math.abs

enum class BotReactionEvent {
    OPENING,
    BRILLIANT_MOVE,
    GREAT_MOVE,
    MISTAKE,
    BLUNDER,
    CHECK,
    CHECKMATE,
    SACRIFICE,
    PROMOTION,
    COMEBACK,
    WINNING_POSITION,
    LOSING_POSITION,
    DRAW,
    VICTORY,
    DEFEAT,
}

data class BotDialogueLine(
    val text: String,
    val emoji: String,
    val event: BotReactionEvent,
)

/**
 * Event-driven bot reaction and dialogue engine with per-bot cooldowns,
 * anti-repetition tracking, and accessibility opt-out support.
 */
class BotDialogueEngine(
    private val minPliesBetweenLines: Int = 4,
    private val minCooldownMs: Long = 5000L,
) {
    private var lastSpokenPly = -100
    private var lastSpokenAtMs = 0L
    private val recentLines = ArrayDeque<String>()

    fun reset() {
        lastSpokenPly = -100
        lastSpokenAtMs = 0L
        recentLines.clear()
    }

    fun react(
        bot: NightfallBot,
        event: BotReactionEvent,
        currentPly: Int,
        nowMs: Long = System.currentTimeMillis(),
        reactionsEnabled: Boolean = true,
    ): BotDialogueLine? {
        if (!reactionsEnabled) return null
        val isTerminal = event in setOf(BotReactionEvent.CHECKMATE, BotReactionEvent.VICTORY, BotReactionEvent.DEFEAT, BotReactionEvent.DRAW)
        if (!isTerminal) {
            if (currentPly - lastSpokenPly < minPliesBetweenLines) return null
            if (nowMs - lastSpokenAtMs < minCooldownMs) return null
            val gate = ((bot.id.hashCode() and 0x7fffffff) + currentPly * 17) % 100
            val threshold = (bot.reactionFrequency.coerceIn(0f, 1f) * 100f).toInt()
            if (event !in setOf(BotReactionEvent.BRILLIANT_MOVE, BotReactionEvent.BLUNDER, BotReactionEvent.SACRIFICE) && gate > threshold) {
                return null
            }
        }

        val candidates = poolFor(bot, event)
        val chosen = candidates.firstOrNull { it.first !in recentLines } ?: candidates.first()

        lastSpokenPly = currentPly
        lastSpokenAtMs = nowMs
        recentLines.addLast(chosen.first)
        if (recentLines.size > 6) recentLines.removeFirst()

        return BotDialogueLine(chosen.first, chosen.second, event)
    }

    fun detectMoveEvent(
        before: Position,
        after: Position,
        move: Move,
        materialBeforeWhite: Int,
        materialAfterWhite: Int,
        prevPlayerEvalCp: Int?,
        newPlayerEvalCp: Int?,
        playerMoved: Boolean,
    ): BotReactionEvent? {
        if (after.kingSquare(after.white) >= 0 && after.isCheckmate()) return BotReactionEvent.CHECKMATE
        if (move.promo != Piece.NONE) return BotReactionEvent.PROMOTION

        if (prevPlayerEvalCp != null && newPlayerEvalCp != null) {
            val swing = if (playerMoved) newPlayerEvalCp - prevPlayerEvalCp else prevPlayerEvalCp - newPlayerEvalCp
            if (playerMoved && swing <= -250) return BotReactionEvent.BLUNDER
            if (playerMoved && swing <= -130) return BotReactionEvent.MISTAKE
            if (prevPlayerEvalCp <= -200 && newPlayerEvalCp >= 50) return BotReactionEvent.COMEBACK
            if (newPlayerEvalCp >= 350 && prevPlayerEvalCp < 350) return BotReactionEvent.WINNING_POSITION
            if (newPlayerEvalCp <= -350 && prevPlayerEvalCp > -350) return BotReactionEvent.LOSING_POSITION
        }

        val movingType = if (move.isDrop) move.dropPieceType else abs(before[move.from])
        val capVal = if (!move.isDrop && before.isCapture(move)) Piece.value(abs(before[move.to])) else 0
        val movedVal = Piece.value(movingType)
        if (!move.isDrop && movingType != Piece.PAWN && movedVal - capVal >= 2 && after.attacked(move.to, !before.white)) {
            return BotReactionEvent.SACRIFICE
        }
        if (after.kingSquare(after.white) >= 0 && after.inCheck()) return BotReactionEvent.CHECK
        if (abs(materialAfterWhite - materialBeforeWhite) >= 5 && capVal >= 5) return BotReactionEvent.GREAT_MOVE
        return null
    }

    private fun poolFor(bot: NightfallBot, event: BotReactionEvent): List<Pair<String, String>> {
        val styleSpecific =
            when (bot.archetype) {
                BotArchetype.AGGRESSIVE, BotArchetype.GAMBIT_PLAYER, BotArchetype.SACRIFICIAL_ATTACKER ->
                    when (event) {
                        BotReactionEvent.SACRIFICE -> listOf("A bold sacrifice — straight into the fire!" to "🔥", "Giving up material for the initiative!" to "⚡")
                        BotReactionEvent.CHECK -> listOf("Nowhere for the king to hide!" to "🔥", "Pressure stays on." to "⚔️")
                        else -> emptyList()
                    }
                BotArchetype.POSITIONAL, BotArchetype.ENDGAME_MASTER, BotArchetype.DEFENSIVE ->
                    when (event) {
                        BotReactionEvent.BRILLIANT_MOVE -> listOf("I have to respect that deep nuance." to "🧠", "Quiet squares, razor-sharp execution." to "✨")
                        BotReactionEvent.COMEBACK -> listOf("Precision patience always pays off." to "⚖️", "Holding the fortress and turning the tide." to "🛡️")
                        else -> emptyList()
                    }
                BotArchetype.SPEED_PLAYER, BotArchetype.TACTICAL ->
                    when (event) {
                        BotReactionEvent.BLUNDER -> listOf("Wait — what just happened?!" to "💀", "Too fast there, clock or calculation slip!" to "⚡")
                        BotReactionEvent.GREAT_MOVE -> listOf("Locked onto the tactic immediately!" to "🎯", "Clean calculation!" to "⚡")
                        else -> emptyList()
                    }
                else -> emptyList()
            }

        val defaults =
            when (event) {
                BotReactionEvent.OPENING -> listOf(bot.introduction to bot.badgeEmoji)
                BotReactionEvent.BRILLIANT_MOVE -> listOf("Okay... that was unexpected." to "😎", "A genuinely brilliant find!" to "✨")
                BotReactionEvent.GREAT_MOVE -> listOf("Sharp and accurate!" to "🎯", "Found the strongest continuation." to "💎")
                BotReactionEvent.MISTAKE -> listOf("That leaves an opening on the board." to "🤔", "Not quite accurate—let's test it." to "⚡")
                BotReactionEvent.BLUNDER -> listOf("Wait. WHAT JUST HAPPENED?" to "💀", "Huge swing in the evaluation!" to "💥")
                BotReactionEvent.CHECK -> listOf("Check! Keeping the king busy." to "⚔️", "Tempo with check." to "🎯")
                BotReactionEvent.CHECKMATE -> listOf("Well played. Checkmate." to "👑", "Clean finish to the match." to "🏁")
                BotReactionEvent.SACRIFICE -> listOf("Bold exchange on the board!" to "🔥", "Putting piece activity over material." to "⚡")
                BotReactionEvent.PROMOTION -> listOf("Passed pawn marches all the way!" to "👑", "New queen changes the board!" to "🌟")
                BotReactionEvent.COMEBACK -> listOf("Not over yet!" to "🔥", "Huge defensive turnaround!" to "⚡")
                BotReactionEvent.WINNING_POSITION -> listOf("Tough position to hold here." to "📊", "Commanding advantage on the board." to "✨")
                BotReactionEvent.LOSING_POSITION -> listOf("Searching for counterplay..." to "🛡️", "One resource left to test." to "🤔")
                BotReactionEvent.DRAW -> listOf("Fair game. Balanced battle." to "🤝", "Honors even—well fought." to "⚖️")
                BotReactionEvent.VICTORY -> listOf("GG! Thanks for the game." to "🏆", "Good match—ready for a rematch?" to "♟️")
                BotReactionEvent.DEFEAT -> listOf("Strong game! You outplayed me." to "🤝", "Impressive calculation—well earned." to "👑")
            }

        return styleSpecific + defaults
    }
}
