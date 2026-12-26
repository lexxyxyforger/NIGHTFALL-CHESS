package com.nightfall.chess

import com.nightfall.chess.core.chess.Piece
import com.nightfall.chess.core.chess.sqParse
import com.nightfall.chess.core.training.SoloChessBoard
import com.nightfall.chess.core.training.SoloChessEngine
import com.nightfall.chess.core.training.SoloMove
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SoloChessTest {
    @Test
    fun soloChessRejectsUnsolvableBoardsAndRespectsMoveCreditCap() {
        // Rook with 0 credits left cannot capture anything
        val b = IntArray(64)
        val c = IntArray(64)
        b[sqParse("a1")] = Piece.ROOK
        c[sqParse("a1")] = 0
        b[sqParse("a8")] = Piece.PAWN
        c[sqParse("a8")] = 0
        val unsolvable = SoloChessBoard(b, c)
        assertTrue(SoloChessEngine.legalCaptureMoves(unsolvable).isEmpty())
        assertNull(SoloChessEngine.solve(unsolvable))
    }

    @Test
    fun soloChessGeneratesDeterministicVerifiedSolvableNonDuplicateBoards() {
        val seeds = listOf(1001L, 20270104L)
        for (s in seeds) {
            val easy = SoloChessEngine.generateBatch("Easy", 8, seed = s)
            val medium = SoloChessEngine.generateBatch("Medium", 8, seed = s)
            assertTrue("Expected non-empty easy batch", easy.isNotEmpty())
            assertTrue("Expected non-empty medium batch", medium.isNotEmpty())

            // Signatures inside a batch must all be unique (no trivial duplicates)
            assertEquals(easy.size, easy.map { it.initialBoard.signature() }.distinct().size)
            assertEquals(medium.size, medium.map { it.initialBoard.signature() }.distinct().size)

            // Every puzzle's verified solution must replay legally down to 1 surviving piece
            for (puzzle in easy + medium) {
                var state = puzzle.initialBoard
                assertTrue(state.pieceCount >= 3)
                assertEquals(state.pieceCount - 1, puzzle.verifiedSolution.size)
                for (m in puzzle.verifiedSolution) {
                    val legals = SoloChessEngine.legalCaptureMoves(state)
                    assertTrue("Move ${m.label} not legal in ${puzzle.id}", legals.contains(m))
                    state = SoloChessEngine.applyCapture(state, m)
                }
                assertEquals(1, state.pieceCount)
            }
        }
    }

    @Test
    fun soloChessForbidsCapturingKings() {
        val b = IntArray(64)
        val c = IntArray(64)
        b[sqParse("e1")] = Piece.ROOK
        c[sqParse("e1")] = 2
        b[sqParse("e8")] = Piece.KING
        c[sqParse("e8")] = 2
        val board = SoloChessBoard(b, c)
        assertTrue(SoloChessEngine.legalCaptureMoves(board).none { it.to == sqParse("e8") })
        assertNull(SoloChessEngine.solve(board))
    }
}
