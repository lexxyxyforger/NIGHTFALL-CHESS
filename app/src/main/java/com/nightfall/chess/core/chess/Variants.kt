package com.nightfall.chess.core.chess

import kotlin.math.abs
import kotlin.random.Random

enum class ChessVariant(
    val id: String,
    val title: String,
    val subtitle: String,
    val rulesSummary: String,
) {
    STANDARD(
        "standard",
        "Standard Chess",
        "Classic FIDE rules",
        "Standard starting position and standard checkmate/draw rules.",
    ),
    CHESS960(
        "chess960",
        "Chess960",
        "Fischer Random starting setup",
        "Randomized back-rank pieces with opposite-color bishops and king between rooks.",
    ),
    KING_OF_THE_HILL(
        "koth",
        "King of the Hill",
        "Reach center squares to win",
        "Win by checkmating or moving your king safely onto d4, e4, d5, or e5.",
    ),
    THREE_CHECK(
        "three_check",
        "Three-Check",
        "Deliver 3 checks to win",
        "Win by checkmating or delivering three checks to the opponent's king.",
    ),
    ATOMIC(
        "atomic",
        "Atomic Chess",
        "Explosive captures",
        "Every capture explodes all non-pawn pieces in the surrounding 3x3 squares. Kings cannot capture.",
    ),
    GIVEAWAY(
        "giveaway",
        "Giveaway (Antichess)",
        "Captures forced · lose all pieces",
        "Captures are mandatory when available. Kings have no special protection. Win by losing all pieces or stalemate.",
    ),
    CRAZYHOUSE(
        "crazyhouse",
        "Crazyhouse",
        "Drop captured pieces back onto board",
        "Captured pieces enter your pocket (promoted pieces revert to pawns) and can be dropped on any empty square on your turn.",
    ),
    HORDE(
        "horde",
        "Horde Chess",
        "36 White pawns vs full Black army",
        "White plays with 36 pawns and no king. Black wins by capturing every White piece; White wins by checkmating Black.",
    ),
    BLINDFOLD(
        "blindfold",
        "Blindfold Practice",
        "Hidden board pieces · mental visualization",
        "Standard chess rules with board pieces hidden to sharpen visualization, with an optional temporary peek.",
    ),
}

enum class MaterialOdds(
    val id: String,
    val title: String,
    val fen: String,
) {
    NONE("none", "No Odds", Position.START_FEN),
    PAWN_F7("pawn_f7", "Pawn Odds (Black -f7)", "rnbqkbnr/ppppp1pp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"),
    KNIGHT_B8("knight_b8", "Knight Odds (Black -Nb8)", "r1bqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"),
    ROOK_A8("rook_a8", "Rook Odds (Black -Ra8)", "1nbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQk - 0 1"),
    QUEEN_D8("queen_d8", "Queen Odds (Black -Qd8)", "rnb1kbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"),
}

data class VariantOutcome(
    val result: String,
    val reason: String,
)

data class CrazyhouseState(
    val whitePocket: Map<Int, Int> = emptyMap(),
    val blackPocket: Map<Int, Int> = emptyMap(),
    val promotedSquares: Set<Int> = emptySet(),
) {
    fun pocketFor(white: Boolean): Map<Int, Int> = if (white) whitePocket else blackPocket

    fun legalDrops(pos: Position): List<Move> {
        val pocket = pocketFor(pos.white)
        if (pocket.values.none { it > 0 }) return emptyList()
        val out = ArrayList<Move>()
        for ((pieceType, count) in pocket) {
            if (count <= 0 || pieceType !in Piece.PAWN..Piece.QUEEN) continue
            for (s in 0 until 64) {
                if (pos[s] != 0) continue
                val r = rankOf(s)
                if (pieceType == Piece.PAWN && (r == 0 || r == 7)) continue
                val candidate = Move.drop(pieceType, s)
                val next = pos.play(candidate)
                val k = next.kingSquare(pos.white)
                if (k >= 0 && !next.attacked(k, !pos.white)) {
                    out.add(candidate)
                }
            }
        }
        return out
    }

    fun apply(before: Position, move: Move): CrazyhouseState {
        val wp = whitePocket.toMutableMap()
        val bp = blackPocket.toMutableMap()
        val promoted = promotedSquares.toMutableSet()
        if (move.isDrop) {
            val pt = move.dropPieceType
            val pocket = if (before.white) wp else bp
            val nextCount = (pocket[pt] ?: 0) - 1
            if (nextCount > 0) pocket[pt] = nextCount else pocket.remove(pt)
            return CrazyhouseState(wp, bp, promoted)
        }
        if (before.isCapture(move)) {
            val movingPawn = abs(before[move.from]) == Piece.PAWN
            val capSq =
                if (movingPawn && move.to == before.ep) {
                    move.to + if (before.white) -8 else 8
                } else {
                    move.to
                }
            val rawCap = abs(before[capSq])
            val capType = if (capSq in promoted) Piece.PAWN else rawCap
            promoted.remove(capSq)
            if (capType in Piece.PAWN..Piece.QUEEN) {
                val pocket = if (before.white) wp else bp
                pocket[capType] = (pocket[capType] ?: 0) + 1
            }
        }
        val wasPromoted = promoted.remove(move.from)
        if (wasPromoted || move.promo != Piece.NONE) {
            promoted.add(move.to)
        }
        return CrazyhouseState(wp, bp, promoted)
    }
}

object VariantRules {
    const val HORDE_START_FEN = "rnbqkbnr/pppppppp/8/1PP2PP1/PPPPPPPP/PPPPPPPP/PPPPPPPP/PPPPPPPP w kq - 0 1"
    private val hillSquares = setOf(sq(3, 3), sq(4, 3), sq(3, 4), sq(4, 4)) // d4, e4, d5, e5

    fun startFenFor(
        variant: ChessVariant,
        odds: MaterialOdds = MaterialOdds.NONE,
        seed: Long = System.currentTimeMillis(),
    ): String =
        when (variant) {
            ChessVariant.HORDE -> HORDE_START_FEN
            ChessVariant.CHESS960 -> generateChess960Fen(seed)
            ChessVariant.STANDARD -> odds.fen
            else -> Position.START_FEN
        }

    fun generateChess960Fen(seed: Long = System.currentTimeMillis()): String {
        val rng = Random(seed)
        val back = CharArray(8) { ' ' }
        val lightBishops = listOf(1, 3, 5, 7)
        val darkBishops = listOf(0, 2, 4, 6)
        back[lightBishops[rng.nextInt(lightBishops.size)]] = 'B'
        back[darkBishops[rng.nextInt(darkBishops.size)]] = 'B'

        fun emptyIndices() = back.indices.filter { back[it] == ' ' }
        val qIdx = emptyIndices()[rng.nextInt(emptyIndices().size)]
        back[qIdx] = 'Q'

        repeat(2) {
            val idx = emptyIndices()[rng.nextInt(emptyIndices().size)]
            back[idx] = 'N'
        }

        val remaining = emptyIndices() // exactly 3 sorted squares: R, K, R
        back[remaining[0]] = 'R'
        back[remaining[1]] = 'K'
        back[remaining[2]] = 'R'

        val whiteRank = String(back)
        val blackRank = whiteRank.lowercase()
        return "$blackRank/pppppppp/8/8/8/8/PPPPPPPP/$whiteRank w KQkq - 0 1"
    }

    fun legalMoves(pos: Position, variant: ChessVariant): List<Move> =
        legalMovesWithDrops(pos, variant, CrazyhouseState())

    fun legalMovesWithDrops(
        pos: Position,
        variant: ChessVariant,
        crazyhouseState: CrazyhouseState = CrazyhouseState(),
    ): List<Move> =
        when (variant) {
            ChessVariant.STANDARD, ChessVariant.KING_OF_THE_HILL, ChessVariant.THREE_CHECK, ChessVariant.BLINDFOLD ->
                pos.legalMoves()
            ChessVariant.CRAZYHOUSE ->
                pos.legalMoves() + crazyhouseState.legalDrops(pos)
            ChessVariant.HORDE ->
                hordeLegalMoves(pos)
            ChessVariant.CHESS960 -> pos.legalMovesChess960()
            ChessVariant.GIVEAWAY -> {
                val pseudo = giveawayPseudoMoves(pos)
                val captures = pseudo.filter { pos.isCapture(it) }
                captures.ifEmpty { pseudo }
            }
            ChessVariant.ATOMIC -> atomicLegalMoves(pos)
        }

    fun play(pos: Position, move: Move, variant: ChessVariant): Position =
        when (variant) {
            ChessVariant.ATOMIC -> atomicPlay(pos, move)
            ChessVariant.GIVEAWAY -> {
                // Standard play without king check restriction, allowing captures of kings
                pos.play(move)
            }
            else -> pos.play(move)
        }

    fun checkOutcome(
        after: Position,
        variant: ChessVariant,
        whiteChecksDelivered: Int,
        blackChecksDelivered: Int,
        repetitionCount: Int,
        crazyhouseState: CrazyhouseState = CrazyhouseState(),
    ): VariantOutcome? {
        if (repetitionCount >= 3) return VariantOutcome("1/2-1/2", "Threefold repetition")
        if (after.isFiftyMoveDraw()) return VariantOutcome("1/2-1/2", "50-move rule")

        when (variant) {
            ChessVariant.HORDE -> {
                val whitePieces = (0 until 64).count { after[it] > 0 }
                if (whitePieces == 0) return VariantOutcome("0-1", "Black captured the entire Horde")
                val moves = hordeLegalMoves(after)
                if (moves.isEmpty()) {
                    return if (!after.white && after.inCheck()) {
                        VariantOutcome("1-0", "Checkmate")
                    } else {
                        VariantOutcome("1/2-1/2", "Stalemate")
                    }
                }
                return null
            }
            ChessVariant.CRAZYHOUSE -> {
                val moves = legalMovesWithDrops(after, variant, crazyhouseState)
                if (moves.isEmpty()) {
                    return if (after.inCheck()) {
                        VariantOutcome(if (after.white) "0-1" else "1-0", "Checkmate")
                    } else {
                        VariantOutcome("1/2-1/2", "Stalemate")
                    }
                }
                return null
            }
            ChessVariant.KING_OF_THE_HILL -> {
                val wk = after.kingSquare(true)
                val bk = after.kingSquare(false)
                if (wk in hillSquares) return VariantOutcome("1-0", "White reached the Hill")
                if (bk in hillSquares) return VariantOutcome("0-1", "Black reached the Hill")
            }
            ChessVariant.THREE_CHECK -> {
                if (whiteChecksDelivered >= 3) return VariantOutcome("1-0", "White delivered 3 checks")
                if (blackChecksDelivered >= 3) return VariantOutcome("0-1", "Black delivered 3 checks")
            }
            ChessVariant.ATOMIC -> {
                val wk = after.kingSquare(true)
                val bk = after.kingSquare(false)
                if (wk < 0) return VariantOutcome("0-1", "White king exploded")
                if (bk < 0) return VariantOutcome("1-0", "Black king exploded")
                val moves = atomicLegalMoves(after)
                if (moves.isEmpty()) {
                    return if (after.inCheck()) {
                        VariantOutcome(if (after.white) "0-1" else "1-0", "Checkmate")
                    } else {
                        VariantOutcome("1/2-1/2", "Stalemate")
                    }
                }
                return null
            }
            ChessVariant.GIVEAWAY -> {
                val whitePieces = (0 until 64).count { after[it] > 0 }
                val blackPieces = (0 until 64).count { after[it] < 0 }
                if (whitePieces == 0) return VariantOutcome("1-0", "White lost all pieces")
                if (blackPieces == 0) return VariantOutcome("0-1", "Black lost all pieces")
                if (legalMoves(after, variant).isEmpty()) {
                    return VariantOutcome(if (after.white) "1-0" else "0-1", "No legal moves (Giveaway win)")
                }
                return null
            }
            ChessVariant.CHESS960 -> {
                if (after.isInsufficientMaterial()) return VariantOutcome("1/2-1/2", "Insufficient material")
                val moves = legalMoves(after, variant)
                if (moves.isEmpty()) {
                    return if (after.inCheck()) {
                        VariantOutcome(if (after.white) "0-1" else "1-0", "Checkmate")
                    } else {
                        VariantOutcome("1/2-1/2", "Stalemate")
                    }
                }
                return null
            }
            else -> Unit
        }

        return when {
            after.isCheckmate() -> VariantOutcome(if (after.white) "0-1" else "1-0", "Checkmate")
            after.isStalemate() -> VariantOutcome("1/2-1/2", "Stalemate")
            after.isInsufficientMaterial() -> VariantOutcome("1/2-1/2", "Insufficient material")
            else -> null
        }
    }

    private fun hordeLegalMoves(pos: Position): List<Move> {
        if (!pos.white) return pos.legalMoves()
        val out = ArrayList<Move>(48)
        for (s in 0 until 64) {
            val p = pos[s]
            if (p <= 0) continue
            val f = fileOf(s)
            val r = rankOf(s)
            when (p) {
                Piece.PAWN -> {
                    val one = r + 1
                    if (one in 0..7 && pos[sq(f, one)] == 0) {
                        addPawnVariants(out, s, sq(f, one), one == 7, includeKing = false)
                        val two = r + 2
                        if ((r == 0 || r == 1) && two <= 7 && pos[sq(f, two)] == 0) {
                            out.add(Move(s, sq(f, two)))
                        }
                    }
                    for (df in intArrayOf(-1, 1)) {
                        val nf = f + df
                        if (nf !in 0..7 || one !in 0..7) continue
                        val t = sq(nf, one)
                        if (pos[t] < 0 || t == pos.ep) addPawnVariants(out, s, t, one == 7, includeKing = false)
                    }
                }
                Piece.KNIGHT -> stepMoves(pos, out, s, KNIGHT_DELTAS, 1)
                Piece.KING -> stepMoves(pos, out, s, KING_DELTAS, 1)
                Piece.BISHOP -> slideMoves(pos, out, s, BISHOP_DELTAS, 1)
                Piece.ROOK -> slideMoves(pos, out, s, ROOK_DELTAS, 1)
                Piece.QUEEN -> {
                    slideMoves(pos, out, s, BISHOP_DELTAS, 1)
                    slideMoves(pos, out, s, ROOK_DELTAS, 1)
                }
            }
        }
        return out
    }

    private fun atomicLegalMoves(pos: Position): List<Move> {
        val sign = if (pos.white) 1 else -1
        val candidates = ArrayList<Move>()
        for (m in pos.legalMovesUncheckedKingForAtomic()) {
            // Kings cannot capture in Atomic chess
            if (abs(pos[m.from]) == Piece.KING && pos.isCapture(m)) continue
            val next = atomicPlay(pos, m)
            val myKing = next.kingSquare(pos.white)
            if (myKing < 0) continue // Cannot explode own king
            val oppKing = next.kingSquare(!pos.white)
            if (oppKing < 0) {
                // Exploding opponent king wins immediately (even if own king would be in check)
                candidates.add(m)
                continue
            }
            if (!kingsAdjacent(myKing, oppKing) && !next.attacked(myKing, !pos.white)) {
                candidates.add(m)
            } else if (kingsAdjacent(myKing, oppKing)) {
                // Adjacent kings are mutually safe from check in Atomic
                candidates.add(m)
            }
            // Also keep quiet moves when not in check
        }
        return candidates.distinct()
    }

    private fun Position.legalMovesUncheckedKingForAtomic(): List<Move> {
        // Generate pseudo-legal moves by probing square destinations from standard pseudo-moves
        val out = ArrayList<Move>(48)
        val sign = if (white) 1 else -1
        for (s in 0 until 64) {
            val p = this[s] * sign
            if (p <= 0) continue
            val f = fileOf(s)
            val r = rankOf(s)
            when (p) {
                Piece.PAWN -> {
                    val dir = if (white) 1 else -1
                    val start = if (white) 1 else 6
                    val last = if (white) 7 else 0
                    val one = r + dir
                    if (one in 0..7 && this[sq(f, one)] == 0) {
                        addPawnVariants(out, s, sq(f, one), one == last, includeKing = false)
                        val two = r + 2 * dir
                        if (r == start && this[sq(f, two)] == 0) out.add(Move(s, sq(f, two)))
                    }
                    for (df in intArrayOf(-1, 1)) {
                        val nf = f + df
                        if (nf !in 0..7 || one !in 0..7) continue
                        val t = sq(nf, one)
                        if (this[t] * sign < 0 || t == ep) addPawnVariants(out, s, t, one == last, includeKing = false)
                    }
                }
                Piece.KNIGHT -> stepMoves(this, out, s, KNIGHT_DELTAS, sign)
                Piece.KING -> stepMoves(this, out, s, KING_DELTAS, sign)
                Piece.BISHOP -> slideMoves(this, out, s, BISHOP_DELTAS, sign)
                Piece.ROOK -> slideMoves(this, out, s, ROOK_DELTAS, sign)
                Piece.QUEEN -> {
                    slideMoves(this, out, s, BISHOP_DELTAS, sign)
                    slideMoves(this, out, s, ROOK_DELTAS, sign)
                }
            }
        }
        return out
    }

    private fun atomicPlay(pos: Position, m: Move): Position {
        val isCap = pos.isCapture(m)
        val capturerIsPawn = abs(pos[m.from]) == Piece.PAWN
        val after = pos.play(m)
        if (!isCap) return after
        val tf = fileOf(m.to)
        val tr = rankOf(m.to)
        var cleared = if (capturerIsPawn) after else after.withSquare(m.to, 0)
        for (df in -1..1) {
            for (dr in -1..1) {
                if (df == 0 && dr == 0) continue
                val nf = tf + df
                val nr = tr + dr
                if (nf in 0..7 && nr in 0..7) {
                    val s = sq(nf, nr)
                    val piece = cleared[s]
                    if (piece != 0 && abs(piece) != Piece.PAWN) {
                        cleared = cleared.withSquare(s, 0)
                    }
                }
            }
        }
        return cleared
    }

    private fun giveawayPseudoMoves(pos: Position): List<Move> {
        val out = ArrayList<Move>(48)
        val sign = if (pos.white) 1 else -1
        for (s in 0 until 64) {
            val p = pos[s] * sign
            if (p <= 0) continue
            val f = fileOf(s)
            val r = rankOf(s)
            when (p) {
                Piece.PAWN -> {
                    val dir = if (pos.white) 1 else -1
                    val start = if (pos.white) 1 else 6
                    val last = if (pos.white) 7 else 0
                    val one = r + dir
                    if (one in 0..7 && pos[sq(f, one)] == 0) {
                        addPawnVariants(out, s, sq(f, one), one == last, includeKing = false)
                        val two = r + 2 * dir
                        if (r == start && pos[sq(f, two)] == 0) out.add(Move(s, sq(f, two)))
                    }
                    for (df in intArrayOf(-1, 1)) {
                        val nf = f + df
                        if (nf !in 0..7 || one !in 0..7) continue
                        val t = sq(nf, one)
                        if (pos[t] * sign < 0 || t == pos.ep) addPawnVariants(out, s, t, one == last, includeKing = false)
                    }
                }
                Piece.KNIGHT -> stepMoves(pos, out, s, KNIGHT_DELTAS, sign)
                Piece.KING -> stepMoves(pos, out, s, KING_DELTAS, sign)
                Piece.BISHOP -> slideMoves(pos, out, s, BISHOP_DELTAS, sign)
                Piece.ROOK -> slideMoves(pos, out, s, ROOK_DELTAS, sign)
                Piece.QUEEN -> {
                    slideMoves(pos, out, s, BISHOP_DELTAS, sign)
                    slideMoves(pos, out, s, ROOK_DELTAS, sign)
                }
            }
        }
        return out
    }

    private fun kingsAdjacent(a: Int, b: Int): Boolean =
        abs(fileOf(a) - fileOf(b)) <= 1 && abs(rankOf(a) - rankOf(b)) <= 1

    private fun addPawnVariants(out: MutableList<Move>, from: Int, to: Int, promo: Boolean, includeKing: Boolean) {
        if (promo) {
            for (k in intArrayOf(Piece.QUEEN, Piece.ROOK, Piece.BISHOP, Piece.KNIGHT)) out.add(Move(from, to, k))
            if (includeKing) out.add(Move(from, to, Piece.KING))
        } else {
            out.add(Move(from, to))
        }
    }

    private fun stepMoves(pos: Position, out: MutableList<Move>, s: Int, deltas: Array<IntArray>, sign: Int) {
        val f = fileOf(s)
        val r = rankOf(s)
        for ((df, dr) in deltas) {
            val nf = f + df
            val nr = r + dr
            if (nf in 0..7 && nr in 0..7 && pos[sq(nf, nr)] * sign <= 0) out.add(Move(s, sq(nf, nr)))
        }
    }

    private fun slideMoves(pos: Position, out: MutableList<Move>, s: Int, deltas: Array<IntArray>, sign: Int) {
        val f = fileOf(s)
        val r = rankOf(s)
        for ((df, dr) in deltas) {
            var nf = f + df
            var nr = r + dr
            while (nf in 0..7 && nr in 0..7) {
                val p = pos[sq(nf, nr)]
                if (p * sign > 0) break
                out.add(Move(s, sq(nf, nr)))
                if (p != 0) break
                nf += df
                nr += dr
            }
        }
    }

    private val KNIGHT_DELTAS = arrayOf(intArrayOf(1, 2), intArrayOf(2, 1), intArrayOf(2, -1), intArrayOf(1, -2), intArrayOf(-1, -2), intArrayOf(-2, -1), intArrayOf(-2, 1), intArrayOf(-1, 2))
    private val KING_DELTAS = arrayOf(intArrayOf(1, 0), intArrayOf(1, 1), intArrayOf(0, 1), intArrayOf(-1, 1), intArrayOf(-1, 0), intArrayOf(-1, -1), intArrayOf(0, -1), intArrayOf(1, -1))
    private val ROOK_DELTAS = arrayOf(intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1))
    private val BISHOP_DELTAS = arrayOf(intArrayOf(1, 1), intArrayOf(1, -1), intArrayOf(-1, 1), intArrayOf(-1, -1))
}
