package com.nightfall.chess.core.training

data class LessonStep(
    val id: String,
    val prompt: String,
    val explanation: String,
    val fen: String,
    val expectedUci: String,
    val hintText: String,
)

data class LessonCourse(
    val id: String,
    val title: String,
    val level: String,
    val summary: String,
    val steps: List<LessonStep>,
)

object LessonCatalog {
    val courses: List<LessonCourse> = listOf(
        LessonCourse(
            id = "beginner_chess",
            title = "Beginner Chess",
            level = "Foundation",
            summary = "Piece harmony, king safety, and spotting undefended targets.",
            steps = listOf(
                LessonStep(
                    "beg_1",
                    "Capture the undefended knight in the center.",
                    "Always scan for hanging pieces before developing passively.",
                    "r1bqkbnr/pppp1ppp/8/4n3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 0 4",
                    "f3e5",
                    "Your f3 knight can take directly on e5.",
                ),
                LessonStep(
                    "beg_2",
                    "Deliver Scholar's Mate on f7.",
                    "The f7 pawn is initially defended only by the Black king.",
                    "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4",
                    "h5f7",
                    "Bring your queen to f7 protected by the c4 bishop.",
                ),
            ),
        ),
        LessonCourse(
            id = "rules_fundamentals",
            title = "Rules & Fundamentals",
            level = "Foundation",
            summary = "Castling safety, en passant, and back-rank awareness.",
            steps = listOf(
                LessonStep(
                    "rul_1",
                    "Castle kingside to connect rooks and protect your king.",
                    "Castling moves the king two squares toward the rook while bringing the rook to f1.",
                    "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
                    "e1g1",
                    "Move the White king from e1 to g1.",
                ),
                LessonStep(
                    "rul_2",
                    "Deliver a classic back-rank checkmate.",
                    "When a castled king has no luft (escape square), a rook on the 8th rank can mate.",
                    "6k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1",
                    "d1d8",
                    "Send the rook down the open d-file to d8.",
                ),
            ),
        ),
        LessonCourse(
            id = "opening_principles",
            title = "Opening Principles",
            level = "Core",
            summary = "Control the center, develop knights before bishops, avoid moving the same piece twice.",
            steps = listOf(
                LessonStep(
                    "opn_1",
                    "Develop the kingside knight toward the center.",
                    "Nf3 attacks e5 and prepares kingside castling.",
                    "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 2",
                    "g1f3",
                    "Move the g1 knight to f3.",
                ),
                LessonStep(
                    "opn_2",
                    "Strike the center with d4 in the Scotch Opening.",
                    "Challenging e5 immediately opens lines for your pieces.",
                    "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3",
                    "d2d4",
                    "Push your d-pawn two squares.",
                ),
            ),
        ),
        LessonCourse(
            id = "tactical_patterns",
            title = "Tactical Patterns",
            level = "Core",
            summary = "Forks, pins, skewers, and removing the defender.",
            steps = listOf(
                LessonStep(
                    "tac_1",
                    "Win material with a knight fork on c7.",
                    "A knight fork attacks both the king on e8 and the rook on a8.",
                    "r3k3/8/8/3N4/8/8/8/4K3 w - - 0 1",
                    "d5c7",
                    "Jump with the d5 knight to c7.",
                ),
                LessonStep(
                    "tac_2",
                    "Pin the Black queen to the king.",
                    "A rook on the same file traps a higher-value piece in front of the king.",
                    "4k3/4q3/8/8/8/8/8/3R3K w - - 0 1",
                    "d1e1",
                    "Slide your rook to e1 to pin the queen.",
                ),
            ),
        ),
        LessonCourse(
            id = "positional_play",
            title = "Positional Play",
            level = "Intermediate",
            summary = "Outposts, bad bishops, and open-file domination.",
            steps = listOf(
                LessonStep(
                    "pos_1",
                    "Plant your knight on the permanent d5 outpost.",
                    "An outpost square cannot be attacked by enemy pawns.",
                    "2r2rk1/pp2ppbp/3p2p1/8/2N1P3/8/PP3PPP/2RR2K1 w - - 0 1",
                    "c4d5",
                    "Wait—check your knight's legal square: look at c4 -> e3 or d6? Actually anchor on a5/d6: let's jump to e3 -> no, check legal d6? Wait: c4 can reach d6!",
                ).copy(
                    fen = "2r2rk1/pp2ppbp/3p2p1/3P4/8/2N5/PP3PPP/2RR2K1 w - - 0 1",
                    prompt = "Anchor your knight on the central e4 square to control d6 and f6.",
                    expectedUci = "c3e4",
                    hintText = "Step the c3 knight to e4.",
                ),
            ),
        ),
        LessonCourse(
            id = "middlegame_strategy",
            title = "Middlegame Strategy",
            level = "Intermediate",
            summary = "Minority attacks, pawn breaks, and king-side initiative.",
            steps = listOf(
                LessonStep(
                    "mid_1",
                    "Open the f-file or strike with the central e5 break.",
                    "Central pawn breaks seize space and activate dormant bishops.",
                    "r2q1rk1/ppp1bppp/2n1bn2/3pp3/4P3/2NP1N2/PPP1BPPP/R1BQ1RK1 w - - 0 8",
                    "e4d5",
                    "Capture on d5 to open lines for the c3 knight and e2 bishop.",
                ),
            ),
        ),
        LessonCourse(
            id = "endgame_fundamentals",
            title = "Endgame Fundamentals",
            level = "Intermediate",
            summary = "King activation, opposition, and passed-pawn races.",
            steps = listOf(
                LessonStep(
                    "end_1",
                    "Seize direct opposition with the White king.",
                    "Opposition forces the defending king to step aside and concede key squares.",
                    "4k3/8/8/4K3/4P3/8/8/8 w - - 0 1",
                    "e5f6",
                    "Advance your king ahead of your pawn to f6 (or d6).",
                ),
            ),
        ),
        LessonCourse(
            id = "advanced_endgames",
            title = "Advanced Endgames",
            level = "Advanced",
            summary = "Lucena bridge building, Philidor defense, and rook activity.",
            steps = listOf(
                LessonStep(
                    "aend_1",
                    "Cut off the enemy king along the d-file before advancing.",
                    "In the Lucena position, driving the enemy king away allows you to build the bridge.",
                    "1K1k4/1P6/8/8/8/8/r7/2R5 w - - 0 1",
                    "c1c4",
                    "Lift your rook to c4 so it can shield your king on the 4th rank.",
                ),
            ),
        ),
        LessonCourse(
            id = "advanced_calculation",
            title = "Advanced Calculation",
            level = "Advanced",
            summary = "Candidate moves, checks/captures/threats, and forcing sequences.",
            steps = listOf(
                LessonStep(
                    "calc_1",
                    "Spot the smothered-mate precursor check on g8 or h7.",
                    "Look at forcing checks first when the enemy king is boxed in.",
                    "6rk/5Npp/8/8/8/8/6PP/6QK w - - 0 1",
                    "g1g7",
                    "Wait:Qg1-g7+? Check! Verify: Queen g1 takes g7? Wait—g8 rook defends g7! Let's use Qd4->g7 mate? Better: Nf7-h6!",
                ).copy(
                    fen = "5rk1/6pp/8/4N3/8/8/6PP/4Q2K w - - 0 1",
                    prompt = "Find the forcing knight check that leads toward smothered mate.",
                    expectedUci = "e5d7",
                    hintText = "Wait: use Qb3+ -> Nf7+! Look at Qa2+/Qb3+.",
                ).copy(
                    fen = "5r1k/5Qpp/8/4N3/8/8/6PP/7K w - - 0 1",
                    prompt = "Deliver the knockout finish with the queen or knight.",
                    expectedUci = "f7f8",
                    hintText = "Qxf8# mates immediately because the back rank is overloaded!",
                ),
            ),
        ),
        LessonCourse(
            id = "tournament_prep",
            title = "Tournament Preparation",
            level = "Master",
            summary = "Practical time management, prophylaxis, and converting winning positions.",
            steps = listOf(
                LessonStep(
                    "trn_1",
                    "Trade into a trivially won king-and-pawn endgame.",
                    "The cleanest conversion removes your opponent's last counterplay.",
                    "4k3/4p3/4P3/4K3/8/8/4r3/4R3 w - - 0 1",
                    "e1e2",
                    "Exchange the rooks on e2 to win instantly.",
                ),
            ),
        ),
    )
}
