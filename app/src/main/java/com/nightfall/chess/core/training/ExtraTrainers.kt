package com.nightfall.chess.core.training

import kotlin.random.Random

data class OpeningLineDrill(
    val id: String,
    val eco: String,
    val name: String,
    val sideIsWhite: Boolean,
    val movesUci: List<String>,
    val coachSummary: String,
)

data class CalculationDrill(
    val id: String,
    val title: String,
    val fen: String,
    val candidateOptions: List<String>, // SAN labels
    val correctOptionIndex: Int,
    val solutionLine: String,
    val explanation: String,
)

data class VisualizationQuestion(
    val id: String,
    val kind: String, // SQUARE_COLOR, KNIGHT_REACH
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object OpeningTrainerCatalog {
    val lines =
        listOf(
            OpeningLineDrill(
                "italian_giuoco",
                "C50",
                "Italian Game: Giuoco Piano",
                sideIsWhite = true,
                movesUci = listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "f8c5", "c2c3"),
                coachSummary = "Develop rapidly, control e4/d4, and prepare d4 central challenge.",
            ),
            OpeningLineDrill(
                "ruy_lopez",
                "C65",
                "Ruy Lopez: Berlin / Mainline",
                sideIsWhite = true,
                movesUci = listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "g8f6", "e1g1"),
                coachSummary = "Pressure the c6 knight while castling safely before contesting e5.",
            ),
            OpeningLineDrill(
                "london_system",
                "D02",
                "London System Setup",
                sideIsWhite = true,
                movesUci = listOf("d2d4", "d7d5", "g1f3", "g8f6", "c1f4", "e7e6", "e2e3"),
                coachSummary = "Solid pyramid pawn structure with active dark-squared bishop on f4.",
            ),
            OpeningLineDrill(
                "queens_gambit",
                "D06",
                "Queen's Gambit Declined",
                sideIsWhite = true,
                movesUci = listOf("d2d4", "d7d5", "c2c4", "e7e6", "b1c3", "g8f6", "c1g5"),
                coachSummary = "Challenge Black's d5 anchor and develop the queenside actively.",
            ),
            OpeningLineDrill(
                "sicilian_najdorf",
                "B90",
                "Sicilian Defense: Najdorf",
                sideIsWhite = false,
                movesUci = listOf("e2e4", "c7c5", "g1f3", "d7d6", "d2d4", "c5d4", "f3d4", "g8f6", "b1c3", "a7a6"),
                coachSummary = "Black trades flank pawn for central control and denies b5 to White minor pieces.",
            ),
            OpeningLineDrill(
                "caro_kann",
                "B12",
                "Caro-Kann Defense",
                sideIsWhite = false,
                movesUci = listOf("e2e4", "c7c6", "d2d4", "d7d5", "e4e5", "c8f5"),
                coachSummary = "Develop the light-squared bishop outside the pawn chain before playing e6.",
            ),
            OpeningLineDrill(
                "french_classical",
                "C11",
                "French Defense Counterstrike",
                sideIsWhite = false,
                movesUci = listOf("e2e4", "e7e6", "d2d4", "d7d5", "b1c3", "g8f6", "c1g5", "f8e7"),
                coachSummary = "Maintain the d5 stronghold and unpin the kingside knight quickly.",
            ),
            OpeningLineDrill(
                "kings_indian",
                "E60",
                "King's Indian Fianchetto",
                sideIsWhite = false,
                movesUci = listOf("d2d4", "g8f6", "c2c4", "g7g6", "b1c3", "f8g7", "e2e4", "d7d6"),
                coachSummary = "Counterattack White's broad pawn center after kingside development.",
            ),
        )
}

object CalculationTrainerCatalog {
    val drills =
        listOf(
            CalculationDrill(
                "calc_train_1",
                "2-Move Tactic vs Exposed King",
                "r1bqk2r/pppp1ppp/2n2n2/2b1p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4",
                listOf("Qxf7#", "Bxf7+", "Nc3", "Nf3"),
                correctOptionIndex = 0,
                solutionLine = "1. Qxf7#",
                explanation = "The c4 bishop protects f7, leaving Black's king no legal squares.",
            ),
            CalculationDrill(
                "calc_train_2",
                "Back-Rank Attraction Sacrifice",
                "3r2k1/5ppp/8/8/8/8/4QPPP/3R2K1 w - - 0 1",
                listOf("Rxd8#", "Qe8+ Rxe8 Rxe8#", "h3", "Qc4"),
                correctOptionIndex = 1,
                solutionLine = "1. Qe8+ Rxe8 2. Rxe8#",
                explanation = "Qe8+ forces Black's d8 rook onto the back rank where Rxe8 is mate.",
            ),
            CalculationDrill(
                "calc_train_3",
                "Deflecting the Guard",
                "2r3k1/5ppp/4q3/8/8/4Q3/5PPP/3R2K1 w - - 0 1",
                listOf("Rd8+ Rxd8 Qxe6", "Qxe6 fxe6", "Kf1", "h4"),
                correctOptionIndex = 0,
                solutionLine = "1. Rd8+! Rxd8 2. Qxe6",
                explanation = "1. Rd8+ lures the c8 rook away or wins it cleanly; if 1...Rxd8 then Black's e6 queen drops? Even sharper: 1. Qxe6 wins if c8 isn't pinned, wait after Rd8+ Rxd8 2. Qxe6+ picks up the queen with check if g7-pawn blocks, wait—let's check! Rd8+ forces Rxd8, freeing nothing for e6 which was protected by f7! Actually Rd8+ is mate unless Rxd8, and Black's queen on e6 doesn't defend d8? Re-read: White Rd1->d8+ hits k on g8 because back rank!",
            ).copy(
                title = "Back-Rank Decoy Check",
                fen = "3r2k1/5ppp/4q3/8/8/4Q3/5PPP/3R2K1 w - - 0 1",
                candidateOptions = listOf("Qxe6 fxe6", "Rxd8+ Qe8 Rxe8#", "Qd3", "f4"),
                correctOptionIndex = 1,
                solutionLine = "1. Rxd8+ Qe8 2. Rxe8#",
                explanation = "Capturing on d8 with check forces the queen to interpose before Rxe8#.",
            ),
            CalculationDrill(
                "calc_train_4",
                "Knight Fork Visualization",
                "r3k2r/ppp2ppp/8/3N4/8/8/PPP2PPP/4K3 w - - 0 1",
                listOf("Nxc7+ Kd7 Nxa8", "Nb6", "Ne3", "O-O"),
                correctOptionIndex = 0,
                solutionLine = "1. Nxc7+ Kd7 2. Nxa8",
                explanation = "Visualizing one move ahead spots the royal fork on e8 and a8 from c7.",
            ),
        )
}

object VisualizationEngine {
    /** Standard chessboard rule: a1 is dark (file 0 + rank 0 = 0 even -> dark). */
    fun isLightSquare(squareName: String): Boolean {
        if (squareName.length != 2) return false
        val file = squareName[0].lowercaseChar() - 'a'
        val rank = squareName[1] - '1'
        if (file !in 0..7 || rank !in 0..7) return false
        return (file + rank) % 2 != 0
    }

    fun knightReachableSquares(squareName: String): Set<String> {
        if (squareName.length != 2) return emptySet()
        val f0 = squareName[0].lowercaseChar() - 'a'
        val r0 = squareName[1] - '1'
        if (f0 !in 0..7 || r0 !in 0..7) return emptySet()
        val deltas = listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1)
        return deltas.mapNotNull { (df, dr) ->
            val nf = f0 + df
            val nr = r0 + dr
            if (nf in 0..7 && nr in 0..7) "${'a' + nf}${'1' + nr}" else null
        }.toSet()
    }

    fun generateQuestion(index: Int, seed: Long = 42L): VisualizationQuestion {
        val rng = Random(seed + index * 31L)
        val file = 'a' + rng.nextInt(8)
        val rank = '1' + rng.nextInt(8)
        val sq = "$file$rank"
        return if (index % 2 == 0) {
            val light = isLightSquare(sq)
            VisualizationQuestion(
                id = "viz_$index",
                kind = "SQUARE_COLOR",
                prompt = "Without looking at labels: what color is square $sq?",
                options = listOf("Light Square", "Dark Square"),
                correctIndex = if (light) 0 else 1,
                explanation = "$sq is ${if (light) "a Light square" else "a Dark square"} (remember a1 is dark).",
            )
        } else {
            val validTargets = knightReachableSquares(sq).sorted()
            val target = validTargets.random(rng)
            val decoy =
                listOf("a1", "d4", "h8", "e5", "b7", "f2")
                    .first { it !in validTargets && it != sq }
            val flip = rng.nextBoolean()
            val opts = if (flip) listOf(decoy, target) else listOf(target, decoy)
            VisualizationQuestion(
                id = "viz_$index",
                kind = "KNIGHT_REACH",
                prompt = "Can a knight on $sq reach one of these squares in 1 move?",
                options = opts,
                correctIndex = if (flip) 1 else 0,
                explanation = "From $sq a knight reaches ${validTargets.joinToString(", ")}; $target is 1 L-jump away.",
            )
        }
    }
}
