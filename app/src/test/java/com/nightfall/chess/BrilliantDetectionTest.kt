package com.nightfall.chess

import com.nightfall.chess.core.chess.Game
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Piece
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.chess.sqParse
import com.nightfall.chess.core.review.BrilliantEvaluator
import com.nightfall.chess.core.review.Classifier
import com.nightfall.chess.core.review.EngineLine
import com.nightfall.chess.core.review.Label
import com.nightfall.chess.core.review.OpeningBook
import com.nightfall.chess.core.review.PositionEval
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BrilliantDetectionTest {
    @Test
    fun rejectsFalsePositiveInAlreadyCrushingPositionOrLowDepth() {
        // Already +800 cp crushing before the move (wb >= 0.94): must NEVER award Brilliant
        val fen = "4k3/8/8/3q4/2N5/8/8/4K2Q w - - 0 1"
        val pos = Position.fromFen(fen)
        val m = Move(sqParse("c4"), sqParse("d6"))
        val after = pos.play(m)
        assertFalse(
            BrilliantEvaluator.isBrilliant(
                before = pos,
                after = after,
                m = m,
                bestUci = m.uci,
                took = 0,
                hangAfter = 3,
                hangBefore = 0,
                hangPrev = 0,
                evalBefore = PositionEval(listOf(EngineLine(m.uci, cp = 950)), depth = 12),
                evalAfter = PositionEval(listOf(EngineLine("e8d8", cp = 920)), depth = 12),
                winBefore = 0.97,
                winAfter = 0.96,
                secondWin = 0.90,
                inBook = false,
            ),
        )

        // Low unstable search depth (depth 4) must be rejected
        assertFalse(
            BrilliantEvaluator.isBrilliant(
                before = pos,
                after = after,
                m = m,
                bestUci = m.uci,
                took = 0,
                hangAfter = 3,
                hangBefore = 0,
                hangPrev = 0,
                evalBefore = PositionEval(listOf(EngineLine(m.uci, cp = 120)), depth = 4),
                evalAfter = PositionEval(listOf(EngineLine("e8d8", cp = 150)), depth = 4),
                winBefore = 0.60,
                winAfter = 0.64,
                secondWin = 0.50,
                inBook = false,
            ),
        )
    }

    @Test
    fun detectsTrueTacticalSacrificeAndPopulatesBestPv() {
        // Greek Gift sacrifice motif: White Bxh7+!! onto h7 defended by Black King on g8
        val startFen = "rnbq1rk1/ppp2ppp/4pn2/3p4/1bPP4/2N1PN2/PP3PPP/R1BQKB1R w KQ - 2 6"
        val pos = Position.fromFen(startFen)
        val sac = Move(sqParse("f1"), sqParse("d3")) // Let's construct an exact Bd3-> Bxh7+ setup on explicit square
        val sacFen = "r1bq1rk1/ppp2ppp/2n1pn2/3p4/2PP4/3BPN2/PP3PPP/R1BQK2R w KQ - 0 8"
        val bPos = Position.fromFen(sacFen)
        val bxh7 = Move(sqParse("d3"), sqParse("h7"))
        assertTrue(bPos.legalMoves().contains(bxh7))

        val game = Game(linkedMapOf("Result" to "*"), sacFen, listOf(bxh7), listOf(null))
        val evals =
            listOf(
                PositionEval(
                    listOf(
                        EngineLine(bxh7.uci, cp = 220, pv = listOf("d3h7", "g8h7", "f3g5", "h7g8")),
                        EngineLine("e1g1", cp = 25),
                    ),
                    depth = 14,
                ),
                PositionEval(listOf(EngineLine("g8h7", cp = 210)), depth = 14),
            )
        val review = Classifier.review(game, evals, OpeningBook.EMPTY)
        assertEquals(Label.Brilliant, review.moves.first().label)
        assertTrue(review.moves.first().bestPv.contains("f3g5"))
    }
}
