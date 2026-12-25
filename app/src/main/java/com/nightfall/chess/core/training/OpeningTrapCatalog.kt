package com.nightfall.chess.core.training

import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Position

data class OpeningTrap(
    val id: String,
    val name: String,
    val opening: String,
    val eco: String,
    val fen: String,
    val keyMovesUci: List<String>,
    val hint: String,
    val explanation: String,
) {
    fun keyMoves(): List<Move> = keyMovesUci.map { Move.fromUci(it) }
}

object OpeningTrapCatalog {
    val traps: List<OpeningTrap> =
        listOf(
            OpeningTrap(
                id = "legals_mate",
                name = "Legal's Trap (Knight Sacrifice)",
                opening = "Philidor Defense",
                eco = "C41",
                fen = "rn1qkbnr/ppp2ppp/3p4/4p3/2B1P1b1/2N2N2/PPPP1PPP/R1BQK2R w KQkq - 2 5",
                keyMovesUci = listOf("f3e5", "g4d1", "c4f7", "e8e7", "c3d5"),
                hint = "Sacrifice the pinned knight on e5!",
                explanation = "White plays Nxe5! Ignoring the pin on d1: if Black captures Bxd1, Bxf7+ Ke7 Nd5# delivers classic checkmate.",
            ),
            OpeningTrap(
                id = "blackburne_shilling",
                name = "Blackburne Shilling Mate",
                opening = "Italian Game",
                eco = "C50",
                fen = "r1bqkbnr/pppp1ppp/8/4p3/2BnP3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
                keyMovesUci = listOf("f3e5", "d8g5", "e5f7", "g5g2", "h1f1", "g2e4", "c4e2", "d4f3"),
                hint = "Follow 4...Qg5! after a greedy pawn capture on e5.",
                explanation = "After 4.Nxe5? Qg5! forks g2 and e5; 5.Nxf7?? Qxg2 6.Rf1 Qxe4+ 7.Be2 Nf3# delivers smothered mate.",
            ),
            OpeningTrap(
                id = "lasker_trap",
                name = "Lasker's Underpromotion Trap",
                opening = "Albin Countergambit",
                eco = "D08",
                fen = "rnbqk1nr/ppp2ppp/8/4P3/1bPp4/4P3/PP1B1PPP/RN1QKBNR b KQkq - 0 5",
                keyMovesUci = listOf("d4e3", "d2b4", "e3f2", "e1e2", "f2g1n"),
                hint = "Ignore the b4 bishop and push the e3 pawn straight into White's king!",
                explanation = "5...dxe3! 6.Bxb4?? exf2+ 7.Ke2 fxg1=N+! wins White's queen via knight underpromotion with check.",
            ),
            OpeningTrap(
                id = "noahs_ark",
                name = "Noah's Ark Bishop Trap",
                opening = "Ruy Lopez",
                eco = "C71",
                fen = "r1bqkbnr/2p2ppp/p1np4/1p2p3/3PP3/1B3N2/PPP2PPP/RNBQK2R b KQkq - 1 6",
                keyMovesUci = listOf("c6d4", "f3d4", "e5d4", "d1d4", "c7c5"),
                hint = "Trade on d4 and hit the exposed queen with ...c5!",
                explanation = "By inducing 8.Qxd4? c5!, Black forces the queen aside and follows up with ...c4 to trap White's b3 bishop.",
            ),
            OpeningTrap(
                id = "elephant_check",
                name = "Central File Discovery Trap",
                opening = "Scotch Gambit Sideline",
                eco = "C44",
                fen = "r1bqkb1r/pppp1ppp/2n5/4p3/3PP3/5N2/PPP2PPP/RNBQKB1R b KQkq d3 0 3",
                keyMovesUci = listOf("e5d4", "f3d4", "f8c5"),
                hint = "Strike the center and develop with tempo on d4!",
                explanation = "Accurate capture on d4 followed by Bc5 immediately puts pressure on White's knight and central control.",
            ),
            OpeningTrap(
                id = "fried_liver_setup",
                name = "Fried Liver Attack",
                opening = "Two Knights Defense",
                eco = "C57",
                fen = "r1bqkb1r/ppp2ppp/2n5/3np1N1/2B5/8/PPPP1PPP/RNBQK2R w KQkq - 0 6",
                keyMovesUci = listOf("g5f7", "e8f7", "d1f3"),
                hint = "Sacrifice on f7 to lure the Black king out into the center!",
                explanation = "6.Nxf7 Kxf7 7.Qf3+ drags the Black king onto e6 or back while piling pressure onto the pinned knight on d5.",
            ),
        )

    fun verifyTrapPositions(trap: OpeningTrap): Boolean {
        var pos = Position.validateFen(trap.fen).getOrNull() ?: return false
        for (m in trap.keyMoves()) {
            if (!pos.legalMoves().contains(m)) return false
            pos = pos.play(m)
        }
        return true
    }
}
