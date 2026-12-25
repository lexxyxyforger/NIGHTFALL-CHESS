package com.nightfall.chess

import com.nightfall.chess.core.chess.ChessVariant
import com.nightfall.chess.core.chess.MaterialOdds
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Piece
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.chess.VariantRules
import com.nightfall.chess.core.chess.sqParse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VariantsAndOddsTest {
    @Test
    fun chess960GeneratesValidSymmetricSetup() {
        for (seed in 1L..20L) {
            val fen = VariantRules.generateChess960Fen(seed)
            val pos = Position.validateFen(fen).getOrThrow()
            val whiteRank = fen.substringBefore('/')
            assertEquals(8, whiteRank.length)
            val b1 = whiteRank.indexOf('r')
            val k = whiteRank.indexOf('k')
            val b2 = whiteRank.lastIndexOf('r')
            assertTrue("King must sit between rooks in $fen", k in (b1 + 1) until b2)
            assertTrue(pos.legalMoves().isNotEmpty())
        }
    }

    @Test
    fun kingOfTheHillDetectsCenterWin() {
        val pos = Position.fromFen("4k3/8/8/8/4K3/8/8/8 w - - 0 1")
        val outcome = VariantRules.checkOutcome(pos, ChessVariant.KING_OF_THE_HILL, 0, 0, 1)
        assertNotNull(outcome)
        assertEquals("1-0", outcome?.result)
    }

    @Test
    fun threeCheckDetectsThirdCheckWin() {
        val pos = Position.start()
        val outcome = VariantRules.checkOutcome(pos, ChessVariant.THREE_CHECK, 3, 1, 1)
        assertNotNull(outcome)
        assertEquals("1-0", outcome?.result)
    }

    @Test
    fun giveawayEnforcesMandatoryCapturesAndWinsOnZeroPieces() {
        val pos = Position.fromFen("4k3/8/8/3p4/4P3/8/8/4K3 w - - 0 1")
        val legal = VariantRules.legalMoves(pos, ChessVariant.GIVEAWAY)
        assertEquals(1, legal.size)
        assertEquals("e4d5", legal[0].uci)

        val emptyWhite = Position.fromFen("4k3/8/8/8/8/8/8/8 w - - 0 1")
        val outcome = VariantRules.checkOutcome(emptyWhite, ChessVariant.GIVEAWAY, 0, 0, 1)
        assertEquals("1-0", outcome?.result)
    }

    @Test
    fun chess960CastlingSupportsNonStandardRookSquares() {
        val pos = Position.fromFen("4k3/8/8/8/8/8/8/1R2K2R w KQ - 0 1")
        val legal = VariantRules.legalMoves(pos, ChessVariant.CHESS960)
        val kingSide = Move.fromUci("e1h1")
        val queenSide = Move.fromUci("e1b1")
        assertTrue("Kingside Chess960 castling should be legal: $legal", kingSide in legal)
        assertTrue("Queenside Chess960 castling should be legal: $legal", queenSide in legal)

        val afterKingSide = VariantRules.play(pos, kingSide, ChessVariant.CHESS960)
        assertEquals(Piece.KING, afterKingSide[sqParse("g1")])
        assertEquals(Piece.ROOK, afterKingSide[sqParse("f1")])
        assertEquals(Piece.NONE, afterKingSide[sqParse("e1")])
        assertEquals(Piece.NONE, afterKingSide[sqParse("h1")])
        assertEquals(0, afterKingSide.castling and 3)
        assertTrue(pos.isCastle(kingSide))
        assertEquals("O-O", pos.san(kingSide))

        val afterQueenSide = VariantRules.play(pos, queenSide, ChessVariant.CHESS960)
        assertEquals(Piece.KING, afterQueenSide[sqParse("c1")])
        assertEquals(Piece.ROOK, afterQueenSide[sqParse("d1")])
        assertEquals(0, afterQueenSide.castling and 3)
        assertTrue(pos.isCastle(queenSide))
        assertEquals("O-O-O", pos.san(queenSide))
    }

    @Test
    fun atomicPawnCapturerSurvivesExplosion() {
        val pos = Position.fromFen("4k3/8/8/3p4/4P3/8/8/4K3 w - - 0 1")
        val capture = Move.fromUci("e4d5")
        assertTrue(VariantRules.legalMoves(pos, ChessVariant.ATOMIC).contains(capture))
        val after = VariantRules.play(pos, capture, ChessVariant.ATOMIC)
        assertEquals(Piece.PAWN, after[sqParse("d5")])
    }

    @Test
    fun atomicExplosionClearsSurroundingNonPawns() {
        val pos = Position.fromFen("3qk3/3n4/8/8/8/8/8/3QK3 w - - 0 1")
        val capture = Move(sqParse("d1"), sqParse("d7"))
        val after = VariantRules.play(pos, capture, ChessVariant.ATOMIC)
        // d7 capture explodes d8 queen and e8 king!
        assertEquals(Piece.NONE, after[sqParse("d7")])
        assertEquals(Piece.NONE, after[sqParse("d8")])
        assertEquals(-1, after.kingSquare(false))
        val outcome = VariantRules.checkOutcome(after, ChessVariant.ATOMIC, 0, 0, 1)
        assertEquals("1-0", outcome?.result)
    }

    @Test
    fun materialOddsPresetsAreAllValidFens() {
        for (o in MaterialOdds.entries) {
            assertTrue("Invalid odds FEN for ${o.title}", Position.validateFen(o.fen).isSuccess)
        }
    }
}
