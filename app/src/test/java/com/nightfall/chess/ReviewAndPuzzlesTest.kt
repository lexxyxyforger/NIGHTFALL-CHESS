package com.nightfall.chess

import com.nightfall.chess.core.chess.Pgn
import com.nightfall.chess.core.review.Classifier
import com.nightfall.chess.core.review.EngineLine
import com.nightfall.chess.core.review.Label
import com.nightfall.chess.core.review.OpeningBook
import com.nightfall.chess.core.review.PositionEval
import com.nightfall.chess.core.review.nextKeyMove
import com.nightfall.chess.core.training.PuzzleBook
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ReviewAndPuzzlesTest {
    @Test
    fun classifierReviewsGameAndDetectsBrilliants() {
        val dir = File("src/test/resources")
        val game = Pgn.parse(File(dir, "player-vs-bot.pgn").readText())
        val txt = File(dir, "player-vs-bot.evals.json").readText()
        val evals =
            Regex("\"lines\": \\[(.*?)\\]\\}")
                .findAll(txt)
                .map { r ->
                    PositionEval(
                        Regex("\\{\"move\": \"(\\w+)\", \"(cp|mate)\": (-?\\d+)\\}")
                            .findAll(r.groupValues[1])
                            .map {
                                val v = it.groupValues[3].toInt()
                                if (it.groupValues[2] == "cp") EngineLine(it.groupValues[1], cp = v)
                                else EngineLine(it.groupValues[1], mate = v)
                            }.toList(),
                    )
                }.toList()

        val book = OpeningBook.parse(File("src/main/assets/openings.tsv").readText())
        assertTrue(book.search("Sicilian").isNotEmpty())

        val r = Classifier.review(game, evals, book)
        assertEquals(78.3, r.accuracyWhite, 5.0)
        assertEquals(72.6, r.accuracyBlack, 5.0)
        assertEquals(2, r.count(true, Label.Brilliant))
        assertEquals("C00", r.eco)
        val firstStop = nextKeyMove(r.moves, -1)
        assertEquals(0, firstStop)
    }

    @Test
    fun puzzleBookFiltersThemesDailyAndRush() {
        val book =
            PuzzleBook.parse(
                "a\t8/p3kppp/4p3/8/P1P5/1P1r4/5PPP/1R4K1 w - - 4 27\tb1b2 d3d1\t400\tbackRankMate mateIn1\n" +
                    "b\tR7/5kpp/1P3p2/1r1pp3/8/4PN2/5PPP/6K1 w - - 2 28\ta8a6 b5b1 f3e1 b1e1\t1500\tmateIn2 fork\n",
            )
        assertEquals(2, book.puzzles.size)
        assertEquals("b", book.pick(1450, emptySet(), "fork")?.id)
        assertNotNull(book.dailyPuzzleForDay(20000L))
        assertEquals(5, book.rushSequence(5).size)
        assertTrue(PuzzleBook.newRating(1200, 1500, true, 30) > 1200)
        assertTrue(PuzzleBook.newRating(1200, 900, false, 30) < 1200)
    }
}
