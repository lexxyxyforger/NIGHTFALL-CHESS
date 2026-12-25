package com.nightfall.chess

import com.nightfall.chess.core.chess.Clock
import com.nightfall.chess.core.chess.Game
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Pgn
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.chess.Tcn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreChessTest {
    private fun perft(p: Position, d: Int): Long =
        if (d == 0) 1L else p.legalMoves().sumOf { perft(p.play(it), d - 1) }

    @Test
    fun perftMatchesStandardBenchmarks() {
        assertEquals(8902L, perft(Position.start(), 3))
        assertEquals(2039L, perft(Position.fromFen("r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1"), 2))
        assertEquals(2812L, perft(Position.fromFen("8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1"), 3))
        assertEquals(9467L, perft(Position.fromFen("r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 w kq - 0 1"), 3))
        assertEquals(1486L, perft(Position.fromFen("rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ - 1 8"), 2))
    }

    @Test
    fun detectsDrawConditionsAndFenValidation() {
        assertTrue(Position.fromFen("4k3/8/8/8/8/8/8/4K3 w - - 0 1").isInsufficientMaterial())
        assertTrue(Position.fromFen("4k3/8/8/8/8/8/4N3/4K3 w - - 0 1").isInsufficientMaterial())
        assertFalse(Position.fromFen("4k3/8/8/8/8/8/4R3/4K3 w - - 0 1").isInsufficientMaterial())
        assertTrue(Position.fromFen("4k3/8/8/8/8/8/8/4K3 w - - 100 60").isFiftyMoveDraw())
        assertTrue(Position.validateFen(Position.START_FEN).isSuccess)
        assertTrue(Position.validateFen("invalid fen string").isFailure)
        assertTrue(Position.validateFen("4k3/8/8/8/8/8/8/8 w - - 0 1").isFailure) // missing white king
    }

    @Test
    fun parsesMultiGamePgnAndTcnRoundTrip() {
        val tcn =
            "mC0SgvZJfH6ZHZ5ZCJZTJS70eh3Nfe84S101lBYIks65jzIzcD9RDR54szT8vK1TRI8YdtYSKU?VI0!0U07B0JBtJTVTpxtBbsBAadAseSs6S06902TLoE" +
                "LnENnjNV9?V3XH2!4X!?XOiyjzdROG?6zF3~F?6?HyRdyqdaGH?7HIxFIHFNWOaqHzqOzHOaHQNVQPV3PXafXO3~OP?8PO8ZOG76Gz6QzqZXqyQO"
        val moves = Tcn.decode(tcn)
        assertEquals(115, moves.size)
        val g = Game(mapOf("Event" to "Test", "Result" to "1-0"), Position.START_FEN, moves)
        assertEquals("O-O", g.sans()[12])
        assertEquals("Ra6#", g.sans().last())

        val doublePgn = g.toPgn() + "\n\n" + g.toPgn()
        val parsed = Pgn.parseAll(doublePgn)
        assertEquals(2, parsed.size)
        assertEquals(moves, parsed[0].moves)
        assertEquals("0:05", Clock.show(5.0).substringBefore('.').let { if (it == "0:05") "0:05" else it })
        assertEquals("1.5s", Clock.spent(1.5))
    }

    @Test
    fun zobristDetectsRepetition() {
        var p = Position.start()
        val hashes = mutableListOf(p.zobristKey)
        val cycle = listOf("g1f3", "g8f6", "f3g1", "f6g8", "g1f3", "g8f6", "f3g1", "f6g8")
        for (u in cycle) {
            p = p.play(Move.fromUci(u))
            hashes.add(p.zobristKey)
        }
        val startHash = hashes.first()
        assertEquals(3, hashes.count { it == startHash })
    }
}
