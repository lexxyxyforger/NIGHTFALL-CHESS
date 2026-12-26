package com.nightfall.chess

import com.nightfall.chess.core.chess.ChessVariant
import com.nightfall.chess.core.chess.Piece
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.chess.PreMoveResolver
import com.nightfall.chess.core.chess.PreMoveSpec
import com.nightfall.chess.core.chess.sqParse
import com.nightfall.chess.core.training.CoordinateReflexEngine
import com.nightfall.chess.core.training.CoordinateReflexTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class Batch1PreMoveReflexTest {
    @Test
    fun preMoveResolverExecutesLegalRecaptureAndRejectsBlockedMoves() {
        // After 1.e4 d5, White recaptures e4xd5 legally or fails if another piece blocks/moves
        val posAfterD5 = Position.fromFen("rnbqkbnr/ppp1pppp/8/3p4/4P3/8/PPPP1PPP/RNBQKBNR w KQkq d6 0 2")
        val validPre = PreMoveSpec(from = sqParse("e4"), to = sqParse("d5"))
        val resolved = PreMoveResolver.resolve(posAfterD5, ChessVariant.STANDARD, validPre)
        assertNotNull(resolved)
        assertEquals("e4d5", resolved!!.uci)

        // Blocked / illegal pre-move (e4->e6 jumps occupied square / invalid step)
        val invalidPre = PreMoveSpec(from = sqParse("e4"), to = sqParse("e6"))
        assertNull(PreMoveResolver.resolve(posAfterD5, ChessVariant.STANDARD, invalidPre))

        // Pawn promotion pre-move honors Queen default or requested piece
        val promoPos = Position.fromFen("4k3/P7/8/8/8/8/8/4K3 w - - 0 1")
        val promoSpec = PreMoveSpec(from = sqParse("a7"), to = sqParse("a8"), promo = Piece.KNIGHT)
        val promoResolved = PreMoveResolver.resolve(promoPos, ChessVariant.STANDARD, promoSpec)
        assertNotNull(promoResolved)
        assertEquals("a7a8n", promoResolved!!.uci)
    }

    @Test
    fun coordinateReflexEngineProducesDistinctSquaresMetricsAndFourTiers() {
        assertEquals(4, CoordinateReflexTier.entries.size)
        assertTrue(CoordinateReflexTier.FOUNDATION.showCoordinates)
        assertFalse(CoordinateReflexTier.STANDARD.showCoordinates)
        assertTrue(CoordinateReflexTier.FLIP_MASTERY.randomizeFlip)
        assertTrue(CoordinateReflexTier.BLITZ_BLIND.hidePieces)

        val rng = Random(77L)
        var cur = CoordinateReflexEngine.nextSquare(null, rng)
        repeat(40) {
            val next = CoordinateReflexEngine.nextSquare(cur, rng)
            assertNotEquals(cur, next)
            assertTrue(next in 0..63)
            assertEquals(2, CoordinateReflexEngine.squareLabel(next).length)
            cur = next
        }

        assertEquals(75, CoordinateReflexEngine.accuracyPercent(3, 4))
        assertEquals(100, CoordinateReflexEngine.accuracyPercent(0, 0))
        assertEquals(450L, CoordinateReflexEngine.avgReactionMs(900L, 2))
    }
}
