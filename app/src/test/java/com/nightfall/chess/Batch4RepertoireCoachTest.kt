package com.nightfall.chess

import com.nightfall.chess.core.chess.Game
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.chess.sqParse
import com.nightfall.chess.core.review.Classifier
import com.nightfall.chess.core.review.CoachPersonaCatalog
import com.nightfall.chess.core.review.EngineLine
import com.nightfall.chess.core.review.Explain
import com.nightfall.chess.core.review.OpeningBook
import com.nightfall.chess.core.review.PositionEval
import com.nightfall.chess.data.local.db.RepertoireLineEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Batch4RepertoireCoachTest {
    @Test
    fun coachPersonasCustomizeGuidanceDistinctlyFromSamePosition() {
        assertEquals(5, CoachPersonaCatalog.all.size)
        val startFen = "8/4k3/8/q7/1N6/8/8/6K1 w - - 0 1"
        val m = Move(sqParse("b4"), sqParse("c6"))
        val game = Game(linkedMapOf("Result" to "*"), startFen, listOf(m), listOf(null))
        val evals = listOf(
            PositionEval(listOf(EngineLine("b4c6", cp = 900)), depth = 12),
            PositionEval(listOf(EngineLine("e7d6", cp = 950)), depth = 12),
        )
        val review = Classifier.review(game, evals, OpeningBook.EMPTY)

        val nyxAdvice = Explain.coachAdviceForPersona(review, 0, "tactician_nyx")
        val calmAdvice = Explain.coachAdviceForPersona(review, 0, "calm_mentor")

        assertTrue(nyxAdvice.isNotEmpty() && calmAdvice.isNotEmpty())
        assertNotEquals(nyxAdvice.first(), calmAdvice.first())
        assertTrue(nyxAdvice.first().contains("Tactician Nyx"))
        assertTrue(calmAdvice.first().contains("Calm Mentor"))
    }

    @Test
    fun repertoireLineEntityStoresValidEcoAndSide() {
        val fen = Position.fromFen(Position.START_FEN).fen()
        val line =
            RepertoireLineEntity(
                id = "rep_1",
                title = "Italian Setup",
                sideIsWhite = true,
                eco = "C50",
                movesUciCsv = "e2e4,e7e5,g1f3",
                fen = fen,
            )
        assertTrue(line.sideIsWhite)
        assertEquals("C50", line.eco)
        assertEquals("local_player", line.profileId)
    }
}
