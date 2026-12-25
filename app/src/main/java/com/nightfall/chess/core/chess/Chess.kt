package com.nightfall.chess.core.chess

import kotlin.math.abs

/**
 * Pure Kotlin chess rules engine: board representation, legal move generation,
 * SAN/FEN parsing & validation, Static Exchange Evaluation (SEE), Zobrist hashing,
 * and draw detection (stalemate, insufficient material, 50-move rule, threefold repetition).
 *
 * Squares are 0..63 (a1 = 0 .. h8 = 63). Pieces: 0 empty, +1..+6 White P N B R Q K, -1..-6 Black.
 */
object Piece {
    const val NONE = 0
    const val PAWN = 1
    const val KNIGHT = 2
    const val BISHOP = 3
    const val ROOK = 4
    const val QUEEN = 5
    const val KING = 6

    fun value(type: Int): Int =
        when (type) {
            PAWN -> 1
            KNIGHT, BISHOP -> 3
            ROOK -> 5
            QUEEN -> 9
            KING -> 100
            else -> 0
        }

    fun letter(type: Int): Char = " PNBRQK"[type]

    fun name(type: Int): String =
        when (type) {
            PAWN -> "pawn"
            KNIGHT -> "knight"
            BISHOP -> "bishop"
            ROOK -> "rook"
            QUEEN -> "queen"
            KING -> "king"
            else -> ""
        }
}

fun sq(file: Int, rank: Int): Int = rank * 8 + file

fun fileOf(s: Int): Int = s and 7

fun rankOf(s: Int): Int = s shr 3

fun sqName(s: Int): String = "${'a' + fileOf(s)}${'1' + rankOf(s)}"

fun sqParse(t: String): Int = sq(t[0] - 'a', t[1] - '1')

data class Move(
    val from: Int,
    val to: Int,
    val promo: Int = Piece.NONE,
) {
    val isDrop: Boolean get() = from < 0
    val dropPieceType: Int get() = if (from < 0) -from else Piece.NONE

    val uci: String
        get() =
            if (isDrop) {
                val letter = Piece.letter(dropPieceType)
                "$letter@${sqName(to)}"
            } else {
                sqName(from) + sqName(to) + if (promo != Piece.NONE) "nbrq"[promo - 2].toString() else ""
            }

    companion object {
        fun drop(pieceType: Int, to: Int): Move {
            require(pieceType in Piece.PAWN..Piece.QUEEN) { "Invalid drop piece type: $pieceType" }
            return Move(-pieceType, to, Piece.NONE)
        }

        fun fromUci(u: String): Move {
            require(u.length >= 4) { "Invalid UCI move: $u" }
            if (u[1] == '@') {
                val pt =
                    when (u[0].uppercaseChar()) {
                        'P' -> Piece.PAWN
                        'N' -> Piece.KNIGHT
                        'B' -> Piece.BISHOP
                        'R' -> Piece.ROOK
                        'Q' -> Piece.QUEEN
                        else -> throw IllegalArgumentException("Invalid drop piece in UCI: $u")
                    }
                return drop(pt, sqParse(u.substring(2, 4)))
            }
            val promo =
                if (u.length > 4) {
                    when (u[4].lowercaseChar()) {
                        'n' -> Piece.KNIGHT
                        'b' -> Piece.BISHOP
                        'r' -> Piece.ROOK
                        else -> Piece.QUEEN
                    }
                } else {
                    Piece.NONE
                }
            return Move(sqParse(u.substring(0, 2)), sqParse(u.substring(2, 4)), promo)
        }
    }
}

/** Deterministic Zobrist keys for threefold repetition detection. */
object Zobrist {
    private val pieceKeys = LongArray(64 * 13)
    private val castlingKeys = LongArray(16)
    private val epKeys = LongArray(8)
    private val sideKey: Long

    init {
        var seed = 0x9E3779B97F4A7C15UL.toLong()
        fun next(): Long {
            seed = seed xor (seed shl 13)
            seed = seed xor (seed ushr 7)
            seed = seed xor (seed shl 17)
            return seed
        }
        for (i in pieceKeys.indices) pieceKeys[i] = next()
        for (i in castlingKeys.indices) castlingKeys[i] = next()
        for (i in epKeys.indices) epKeys[i] = next()
        sideKey = next()
    }

    fun hash(p: Position): Long {
        var h = 0L
        for (s in 0 until 64) {
            val v = p.board[s]
            if (v != 0) h = h xor pieceKeys[s * 13 + (v + 6)]
        }
        if (!p.white) h = h xor sideKey
        h = h xor castlingKeys[p.castling and 15]
        if (p.ep >= 0) h = h xor epKeys[fileOf(p.ep)]
        return h
    }
}

class Position private constructor(
    val board: IntArray,
    val white: Boolean,
    val castling: Int,
    val ep: Int,
    val halfmove: Int,
    val fullmove: Int,
    // Original rook squares for each castling right (Chess960 compatible).
    val castleWK: Int = -1,
    val castleWQ: Int = -1,
    val castleBK: Int = -1,
    val castleBQ: Int = -1,
) {
    operator fun get(s: Int): Int = board[s]

    val zobristKey: Long by lazy { Zobrist.hash(this) }

    fun kingSquare(whiteKing: Boolean): Int {
        val k = if (whiteKing) Piece.KING else -Piece.KING
        for (s in 0 until 64) if (board[s] == k) return s
        return -1
    }

    fun attacked(s: Int, byWhite: Boolean): Boolean = attackers(s, byWhite).isNotEmpty()

    fun attackers(s: Int, byWhite: Boolean): List<Int> {
        val out = ArrayList<Int>(4)
        val sign = if (byWhite) 1 else -1
        val f = fileOf(s)
        val r = rankOf(s)
        val pr = if (byWhite) r - 1 else r + 1
        if (pr in 0..7) {
            for (df in intArrayOf(-1, 1)) {
                val pf = f + df
                if (pf in 0..7 && board[sq(pf, pr)] == sign * Piece.PAWN) out.add(sq(pf, pr))
            }
        }
        for ((df, dr) in KNIGHT_D) {
            val nf = f + df
            val nr = r + dr
            if (nf in 0..7 && nr in 0..7 && board[sq(nf, nr)] == sign * Piece.KNIGHT) out.add(sq(nf, nr))
        }
        for ((df, dr) in KING_D) {
            val nf = f + df
            val nr = r + dr
            if (nf in 0..7 && nr in 0..7 && board[sq(nf, nr)] == sign * Piece.KING) out.add(sq(nf, nr))
        }
        for ((df, dr) in ROOK_D) slideAttacker(f, r, df, dr, sign, Piece.ROOK)?.let { out.add(it) }
        for ((df, dr) in BISHOP_D) slideAttacker(f, r, df, dr, sign, Piece.BISHOP)?.let { out.add(it) }
        return out
    }

    private fun slideAttacker(f: Int, r: Int, df: Int, dr: Int, sign: Int, kind: Int): Int? {
        var nf = f + df
        var nr = r + dr
        while (nf in 0..7 && nr in 0..7) {
            val p = board[sq(nf, nr)]
            if (p != 0) {
                return if (p == sign * kind || p == sign * Piece.QUEEN) sq(nf, nr) else null
            }
            nf += df
            nr += dr
        }
        return null
    }

    fun inCheck(): Boolean {
        val k = kingSquare(white)
        return k >= 0 && attacked(k, !white)
    }

    fun legalMoves(): List<Move> =
        pseudoMoves().filter { m ->
            val n = play(m)
            val k = n.kingSquare(white)
            k >= 0 && !n.attacked(k, !white)
        }

    /**
     * Chess960 legal moves: standard piece moves plus castling where the king
     * lands on c/g and the rook lands on d/f, encoded as king -> own rook.
     */
    fun legalMovesChess960(): List<Move> {
        val out = ArrayList<Move>(48)
        for (m in pseudoMoves()) {
            val isOldCastle =
                abs(board[m.from]) == Piece.KING &&
                    abs(m.to - m.from) == 2 &&
                    board[m.to] != (if (white) Piece.ROOK else -Piece.ROOK)
            if (!isOldCastle) out.add(m)
        }
        chess960Castles(out)
        return out.filter { m ->
            val n = play(m)
            val k = n.kingSquare(white)
            k >= 0 && !n.attacked(k, !white)
        }
    }

    private fun chess960Castles(out: MutableList<Move>) {
        val homeRank = if (white) 0 else 7
        val kingSq = kingSquare(white)
        if (kingSq < 0 || rankOf(kingSq) != homeRank || inCheck()) return
        val rookVal = if (white) Piece.ROOK else -Piece.ROOK
        val kRook = if (white) castleWK else castleBK
        val qRook = if (white) castleWQ else castleBQ

        fun pathClear(from: Int, to: Int, king: Int, rook: Int): Boolean {
            val lo = minOf(fileOf(from), fileOf(to))
            val hi = maxOf(fileOf(from), fileOf(to))
            for (f in lo..hi) {
                val s = sq(f, homeRank)
                if (s == king || s == rook) continue
                if (board[s] != 0) return false
            }
            return true
        }

        fun canCastle(rookSq: Int, kingside: Boolean): Boolean {
            if (rookSq < 0 || rankOf(rookSq) != homeRank || board[rookSq] != rookVal) return false
            val kingTo = sq(if (kingside) 6 else 2, homeRank)
            val rookTo = sq(if (kingside) 5 else 3, homeRank)
            if (!pathClear(kingSq, kingTo, kingSq, rookSq)) return false
            if (!pathClear(rookSq, rookTo, kingSq, rookSq)) return false
            // King may not start on, pass through, or finish on an attacked square.
            val fromFile = fileOf(kingSq)
            val toFile = fileOf(kingTo)
            val step = if (toFile >= fromFile) 1 else -1
            var f = fromFile
            while (true) {
                if (attacked(sq(f, homeRank), !white)) return false
                if (f == toFile) break
                f += step
            }
            return true
        }

        if ((castling and (if (white) 1 else 4)) != 0 && canCastle(kRook, true)) {
            out.add(Move(kingSq, kRook))
        }
        if ((castling and (if (white) 2 else 8)) != 0 && canCastle(qRook, false)) {
            out.add(Move(kingSq, qRook))
        }
    }

    fun isCheckmate(): Boolean = inCheck() && legalMoves().isEmpty()

    fun isStalemate(): Boolean = !inCheck() && legalMoves().isEmpty()

    fun isFiftyMoveDraw(): Boolean = halfmove >= 100

    fun isInsufficientMaterial(): Boolean {
        val minors = ArrayList<Pair<Int, Int>>() // (pieceType, squareColor)
        for (s in 0 until 64) {
            val p = board[s]
            if (p == 0) continue
            val t = abs(p)
            if (t == Piece.PAWN || t == Piece.ROOK || t == Piece.QUEEN) return false
            if (t == Piece.KNIGHT || t == Piece.BISHOP) {
                val sqColor = (fileOf(s) + rankOf(s)) and 1
                minors.add(p to sqColor)
            }
        }
        if (minors.size <= 1) return true
        if (minors.size == 2) {
            val (a, b) = minors
            // K+B vs K+B on same-colored squares
            if (abs(a.first) == Piece.BISHOP && abs(b.first) == Piece.BISHOP &&
                (a.first > 0) != (b.first > 0) && a.second == b.second
            ) {
                return true
            }
        }
        return false
    }

    private fun pseudoMoves(): List<Move> {
        val out = ArrayList<Move>(48)
        val sign = if (white) 1 else -1
        for (s in 0 until 64) {
            val p = board[s] * sign
            if (p <= 0) continue
            val f = fileOf(s)
            val r = rankOf(s)
            when (p) {
                Piece.PAWN -> {
                    val dir = if (white) 1 else -1
                    val start = if (white) 1 else 6
                    val last = if (white) 7 else 0
                    val one = r + dir
                    if (one in 0..7 && board[sq(f, one)] == 0) {
                        addPawn(out, s, sq(f, one), one == last)
                        val two = r + 2 * dir
                        if (r == start && board[sq(f, two)] == 0) out.add(Move(s, sq(f, two)))
                    }
                    for (df in intArrayOf(-1, 1)) {
                        val nf = f + df
                        if (nf !in 0..7 || one !in 0..7) continue
                        val t = sq(nf, one)
                        if (board[t] * sign < 0 || t == ep) addPawn(out, s, t, one == last)
                    }
                }
                Piece.KNIGHT -> steps(out, s, KNIGHT_D, sign)
                Piece.KING -> {
                    steps(out, s, KING_D, sign)
                    castles(out, s)
                }
                Piece.BISHOP -> slides(out, s, BISHOP_D, sign)
                Piece.ROOK -> slides(out, s, ROOK_D, sign)
                Piece.QUEEN -> {
                    slides(out, s, BISHOP_D, sign)
                    slides(out, s, ROOK_D, sign)
                }
            }
        }
        return out
    }

    private fun addPawn(out: MutableList<Move>, from: Int, to: Int, promo: Boolean) {
        if (promo) {
            for (k in intArrayOf(Piece.QUEEN, Piece.ROOK, Piece.BISHOP, Piece.KNIGHT)) out.add(Move(from, to, k))
        } else {
            out.add(Move(from, to))
        }
    }

    private fun steps(out: MutableList<Move>, s: Int, d: Array<IntArray>, sign: Int) {
        val f = fileOf(s)
        val r = rankOf(s)
        for ((df, dr) in d) {
            val nf = f + df
            val nr = r + dr
            if (nf in 0..7 && nr in 0..7 && board[sq(nf, nr)] * sign <= 0) out.add(Move(s, sq(nf, nr)))
        }
    }

    private fun slides(out: MutableList<Move>, s: Int, d: Array<IntArray>, sign: Int) {
        val f = fileOf(s)
        val r = rankOf(s)
        for ((df, dr) in d) {
            var nf = f + df
            var nr = r + dr
            while (nf in 0..7 && nr in 0..7) {
                val p = board[sq(nf, nr)]
                if (p * sign > 0) break
                out.add(Move(s, sq(nf, nr)))
                if (p != 0) break
                nf += df
                nr += dr
            }
        }
    }

    private fun castles(out: MutableList<Move>, s: Int) {
        val home = if (white) 4 else 60
        if (s != home || inCheck()) return
        val (kBit, qBit) = if (white) 1 to 2 else 4 to 8
        val rook = if (white) Piece.ROOK else -Piece.ROOK
        if (castling and kBit != 0 &&
            board[home + 3] == rook &&
            board[home + 1] == 0 &&
            board[home + 2] == 0 &&
            !attacked(home + 1, !white) &&
            !attacked(home + 2, !white)
        ) {
            out.add(Move(home, home + 2))
        }
        if (castling and qBit != 0 &&
            board[home - 4] == rook &&
            board[home - 1] == 0 &&
            board[home - 2] == 0 &&
            board[home - 3] == 0 &&
            !attacked(home - 1, !white) &&
            !attacked(home - 2, !white)
        ) {
            out.add(Move(home, home - 2))
        }
    }

    fun isCapture(m: Move): Boolean {
        if (m.isDrop) return false
        val moving = board[m.from]
        val ownRook = if (moving > 0) Piece.ROOK else -Piece.ROOK
        if (abs(moving) == Piece.KING && board[m.to] == ownRook) return false
        return board[m.to] != 0 || (abs(moving) == Piece.PAWN && m.to == ep)
    }

    fun isCastle(m: Move): Boolean {
        if (m.isDrop) return false
        val moving = board[m.from]
        if (abs(moving) != Piece.KING) return false
        val ownRook = if (moving > 0) Piece.ROOK else -Piece.ROOK
        return abs(m.to - m.from) == 2 || board[m.to] == ownRook
    }

    fun play(m: Move): Position {
        if (m.isDrop) {
            val b = board.copyOf()
            val pt = m.dropPieceType
            b[m.to] = if (white) pt else -pt
            return Position(
                b,
                !white,
                castling,
                -1,
                halfmove + 1,
                if (white) fullmove else fullmove + 1,
                castleWK,
                castleWQ,
                castleBK,
                castleBQ,
            )
        }
        val b = board.copyOf()
        val p = b[m.from]
        val type = abs(p)
        val ownRook = if (p > 0) Piece.ROOK else -Piece.ROOK
        val specialCastle = type == Piece.KING && b[m.to] == ownRook
        val standardCastle = type == Piece.KING && !specialCastle && abs(m.to - m.from) == 2
        val captured = if (specialCastle) 0 else b[m.to]

        if (specialCastle) {
            val kingside = fileOf(m.to) > fileOf(m.from)
            val homeRank = if (white) 0 else 7
            val kingTo = sq(if (kingside) 6 else 2, homeRank)
            val rookTo = sq(if (kingside) 5 else 3, homeRank)
            b[m.from] = 0
            b[m.to] = 0
            b[kingTo] = if (white) Piece.KING else -Piece.KING
            b[rookTo] = if (white) Piece.ROOK else -Piece.ROOK
        } else {
            b[m.to] = if (m.promo != Piece.NONE) (if (white) m.promo else -m.promo) else p
            b[m.from] = 0
            if (type == Piece.PAWN && m.to == ep) b[m.to + if (white) -8 else 8] = 0
            if (standardCastle) {
                if (m.to > m.from) {
                    b[m.from + 1] = b[m.from + 3]
                    b[m.from + 3] = 0
                } else {
                    b[m.from - 1] = b[m.from - 4]
                    b[m.from - 4] = 0
                }
            }
        }

        var c = castling
        if (type == Piece.KING) {
            c = if (white) c and 3.inv() else c and 12.inv()
        }
        for (x in intArrayOf(m.from, m.to)) {
            if (x == castleWK) c = c and 1.inv()
            if (x == castleWQ) c = c and 2.inv()
            if (x == castleBK) c = c and 4.inv()
            if (x == castleBQ) c = c and 8.inv()
        }
        val newEp = if (type == Piece.PAWN && abs(m.to - m.from) == 16) (m.from + m.to) / 2 else -1
        val half = if (type == Piece.PAWN || captured != 0) 0 else halfmove + 1
        return Position(
            b,
            !white,
            c,
            newEp,
            half,
            if (white) fullmove else fullmove + 1,
            castleWK,
            castleWQ,
            castleBK,
            castleBQ,
        )
    }

    fun withSquare(square: Int, piece: Int): Position {
        val b = board.copyOf()
        b[square] = piece
        val c = sanitize(b, castling)
        val rs = rookSquares(b, c)
        return Position(b, white, c, ep, halfmove, fullmove, rs[0], rs[1], rs[2], rs[3])
    }

    fun withSideToMove(whiteToMove: Boolean): Position =
        Position(board.copyOf(), whiteToMove, castling, -1, halfmove, fullmove, castleWK, castleWQ, castleBK, castleBQ)

    fun withCastling(newCastling: Int): Position {
        val c = sanitize(board, newCastling)
        val rs = rookSquares(board, c)
        return Position(board.copyOf(), white, c, ep, halfmove, fullmove, rs[0], rs[1], rs[2], rs[3])
    }

    fun san(m: Move): String {
        if (m.isDrop) {
            val pt = m.dropPieceType
            val head = if (pt == Piece.PAWN) "@" else "${Piece.letter(pt)}@"
            val n = play(m)
            val suffix =
                if (n.kingSquare(n.white) >= 0 && n.inCheck()) {
                    if (n.legalMoves().isEmpty()) "#" else "+"
                } else {
                    ""
                }
            return head + sqName(m.to) + suffix
        }
        val p = abs(board[m.from])
        val sb = StringBuilder()
        if (isCastle(m)) {
            val kingside =
                if (abs(m.to - m.from) == 2) m.to > m.from else fileOf(m.to) > fileOf(m.from)
            sb.append(if (kingside) "O-O" else "O-O-O")
        } else {
            val cap = isCapture(m)
            if (p == Piece.PAWN) {
                if (cap) sb.append('a' + fileOf(m.from)).append('x')
                sb.append(sqName(m.to))
                if (m.promo != Piece.NONE) sb.append('=').append(Piece.letter(m.promo))
            } else {
                sb.append(Piece.letter(p))
                val candidateMoves = if (kingSquare(white) >= 0) legalMoves() else pseudoMoves()
                val others = candidateMoves.filter { !it.isDrop && it.to == m.to && it.from != m.from && abs(board[it.from]) == p }
                if (others.isNotEmpty()) {
                    val sameFile = others.any { fileOf(it.from) == fileOf(m.from) }
                    val sameRank = others.any { rankOf(it.from) == rankOf(m.from) }
                    when {
                        !sameFile -> sb.append('a' + fileOf(m.from))
                        !sameRank -> sb.append('1' + rankOf(m.from))
                        else -> sb.append(sqName(m.from))
                    }
                }
                if (cap) sb.append('x')
                sb.append(sqName(m.to))
            }
        }
        val n = play(m)
        if (n.kingSquare(n.white) >= 0 && n.inCheck()) {
            val emptyReplies = n.legalMoves().isEmpty()
            sb.append(if (emptyReplies) '#' else '+')
        }
        return sb.toString()
    }

    fun parseSan(text: String): Move? {
        val clean = text.trim().replace("0", "O").trimEnd('+', '#', '!', '?')
        if ('@' in clean) {
            val idx = clean.indexOf('@')
            val pt =
                if (idx == 0) {
                    Piece.PAWN
                } else {
                    when (clean[idx - 1].uppercaseChar()) {
                        'P' -> Piece.PAWN
                        'N' -> Piece.KNIGHT
                        'B' -> Piece.BISHOP
                        'R' -> Piece.ROOK
                        'Q' -> Piece.QUEEN
                        else -> return null
                    }
                }
            val sqStr = clean.substring(idx + 1)
            if (sqStr.length != 2 || sqStr[0] !in 'a'..'h' || sqStr[1] !in '1'..'8') return null
            val target = sqParse(sqStr)
            return if (board[target] == 0) Move.drop(pt, target) else null
        }
        return legalMoves().firstOrNull { san(it).trimEnd('+', '#') == clean }
    }

    fun fen(): String {
        val sb = StringBuilder()
        for (r in 7 downTo 0) {
            var empty = 0
            for (f in 0..7) {
                val p = board[sq(f, r)]
                if (p == 0) {
                    empty++
                } else {
                    if (empty > 0) sb.append(empty).also { empty = 0 }
                    val ch = Piece.letter(abs(p))
                    sb.append(if (p > 0) ch else ch.lowercaseChar())
                }
            }
            if (empty > 0) sb.append(empty)
            if (r > 0) sb.append('/')
        }
        sb.append(if (white) " w " else " b ")
        val cs =
            buildString {
                if (castling and 1 != 0) append('K')
                if (castling and 2 != 0) append('Q')
                if (castling and 4 != 0) append('k')
                if (castling and 8 != 0) append('q')
            }
        sb.append(cs.ifEmpty { "-" })
        sb.append(' ').append(if (ep >= 0) sqName(ep) else "-")
        sb.append(' ').append(halfmove).append(' ').append(fullmove)
        return sb.toString()
    }

    fun bookKey(): String = fen().split(' ').take(3).joinToString(" ")

    fun passTurn(): Position =
        Position(board, !white, castling, -1, halfmove, fullmove, castleWK, castleWQ, castleBK, castleBQ)

    fun capturesOn(s: Int): List<Move> {
        if (board[s] == 0) return emptyList()
        return legalMoves().filter { it.to == s }
    }

    fun see(s: Int): Int {
        val caps = capturesOn(s)
        if (caps.isEmpty()) return 0
        val m =
            caps.minBy {
                val t = abs(board[it.from])
                if (t == Piece.KING) 100 else Piece.value(t)
            }
        val gain = Piece.value(abs(board[s])) - play(m).see(s)
        return if (gain > 0) gain else 0
    }

    fun hanging(owner: Boolean): Int {
        if (white == owner) return 0
        var best = 0
        for (s in 0 until 64) {
            val p = board[s]
            if (p == 0 || (p > 0) != owner) continue
            val t = abs(p)
            if (t == Piece.PAWN || t == Piece.KING) continue
            best = maxOf(best, see(s))
        }
        return best
    }

    fun pieceMaterial(ofWhite: Boolean): Int {
        var t = 0
        for (p in board) {
            val a = abs(p)
            if (p != 0 && (p > 0) == ofWhite && a != Piece.KING && a != Piece.PAWN) t += Piece.value(a)
        }
        return t
    }

    fun material(ofWhite: Boolean): Int {
        var t = 0
        for (p in board) if (p != 0 && (p > 0) == ofWhite && abs(p) != Piece.KING) t += Piece.value(abs(p))
        return t
    }

    fun capturedCounts(): Pair<Map<Int, Int>, Map<Int, Int>> {
        val start = mapOf(Piece.PAWN to 8, Piece.KNIGHT to 2, Piece.BISHOP to 2, Piece.ROOK to 2, Piece.QUEEN to 1)
        val wLeft = HashMap<Int, Int>()
        val bLeft = HashMap<Int, Int>()
        for (p in board) {
            if (p > 0) wLeft[p] = (wLeft[p] ?: 0) + 1
            if (p < 0) bLeft[-p] = (bLeft[-p] ?: 0) + 1
        }
        val whiteCaptured = start.mapValues { (t, c) -> (c - (bLeft[t] ?: 0)).coerceAtLeast(0) }
        val blackCaptured = start.mapValues { (t, c) -> (c - (wLeft[t] ?: 0)).coerceAtLeast(0) }
        return whiteCaptured to blackCaptured
    }

    fun isValidBoardPosition(): String? {
        var wk = 0
        var bk = 0
        for (s in 0 until 64) {
            when (board[s]) {
                Piece.KING -> wk++
                -Piece.KING -> bk++
                Piece.PAWN, -Piece.PAWN -> {
                    val r = rankOf(s)
                    if (r == 0 || r == 7) return "Pawns cannot sit on the 1st or 8th rank."
                }
            }
        }
        if (wk != 1 || bk != 1) return "Position must contain exactly one White king and one Black king."
        val oppKing = kingSquare(!white)
        if (oppKing >= 0 && attacked(oppKing, white)) return "The side not to move cannot already be in check."
        return null
    }

    companion object {
        const val START_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

        private val KNIGHT_D =
            arrayOf(
                intArrayOf(1, 2), intArrayOf(2, 1), intArrayOf(2, -1), intArrayOf(1, -2),
                intArrayOf(-1, -2), intArrayOf(-2, -1), intArrayOf(-2, 1), intArrayOf(-1, 2),
            )
        private val KING_D =
            arrayOf(
                intArrayOf(1, 0), intArrayOf(1, 1), intArrayOf(0, 1), intArrayOf(-1, 1),
                intArrayOf(-1, 0), intArrayOf(-1, -1), intArrayOf(0, -1), intArrayOf(1, -1),
            )
        private val ROOK_D = arrayOf(intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1))
        private val BISHOP_D = arrayOf(intArrayOf(1, 1), intArrayOf(1, -1), intArrayOf(-1, 1), intArrayOf(-1, -1))

        fun start(): Position = fromFen(START_FEN)

        fun empty(): Position = Position(IntArray(64), true, 0, -1, 0, 1)

        fun kingsOnly(): Position =
            Position(IntArray(64).also { it[4] = Piece.KING; it[60] = -Piece.KING }, true, 0, -1, 0, 1)

        private fun sanitize(b: IntArray, c: Int): Int {
            var out = c
            if (out and 1 != 0 && rookFor(b, true, true) < 0) out = out and 1.inv()
            if (out and 2 != 0 && rookFor(b, true, false) < 0) out = out and 2.inv()
            if (out and 4 != 0 && rookFor(b, false, true) < 0) out = out and 4.inv()
            if (out and 8 != 0 && rookFor(b, false, false) < 0) out = out and 8.inv()
            return out
        }

        /** Finds the castling rook relative to its king (standard or Chess960). */
        private fun rookFor(b: IntArray, whiteKing: Boolean, kingside: Boolean): Int {
            val kingVal = if (whiteKing) Piece.KING else -Piece.KING
            val rookVal = if (whiteKing) Piece.ROOK else -Piece.ROOK
            val rank = if (whiteKing) 0 else 7
            var kingSq = -1
            for (f in 0..7) {
                val s = sq(f, rank)
                if (b[s] == kingVal) {
                    kingSq = s
                    break
                }
            }
            if (kingSq < 0) return -1
            val candidates =
                (0..7).map { sq(it, rank) }.filter { s ->
                    b[s] == rookVal &&
                        if (kingside) fileOf(s) > fileOf(kingSq) else fileOf(s) < fileOf(kingSq)
                }
            return candidates.minByOrNull { abs(fileOf(it) - fileOf(kingSq)) } ?: -1
        }

        private fun rookSquares(b: IntArray, c: Int): IntArray =
            intArrayOf(
                if (c and 1 != 0) rookFor(b, true, true) else -1,
                if (c and 2 != 0) rookFor(b, true, false) else -1,
                if (c and 4 != 0) rookFor(b, false, true) else -1,
                if (c and 8 != 0) rookFor(b, false, false) else -1,
            )

        fun validateFen(fen: String): Result<Position> =
            runCatching {
                val p = fromFen(fen)
                p.isValidBoardPosition()?.let { throw IllegalArgumentException(it) }
                p
            }

        fun fromFen(fen: String): Position {
            val parts = fen.trim().split(Regex("\\s+"))
            require(parts.isNotEmpty() && parts[0].isNotEmpty()) { "Empty FEN" }
            val ranks = parts[0].split('/')
            require(ranks.size == 8) { "FEN must have 8 ranks" }
            val b = IntArray(64)
            var r = 7
            for (rankStr in ranks) {
                var f = 0
                for (ch in rankStr) {
                    when {
                        ch.isDigit() -> f += ch - '0'
                        else -> {
                            require(f in 0..7) { "Rank too wide in FEN" }
                            val type = " PNBRQK".indexOf(ch.uppercaseChar())
                            require(type > 0) { "Bad FEN piece '$ch'" }
                            b[sq(f, r)] = if (ch.isUpperCase()) type else -type
                            f++
                        }
                    }
                }
                require(f == 8) { "Rank incomplete in FEN" }
                r--
            }
            val sideStr = parts.getOrElse(1) { "w" }
            require(sideStr == "w" || sideStr == "b") { "Invalid side to move '$sideStr'" }
            val white = sideStr == "w"
            var c = 0
            parts.getOrElse(2) { "-" }.forEach {
                c = c or
                    when (it) {
                        'K' -> 1
                        'Q' -> 2
                        'k' -> 4
                        'q' -> 8
                        '-' -> 0
                        else -> throw IllegalArgumentException("Bad castling flag '$it'")
                    }
            }
            val epTxt = parts.getOrElse(3) { "-" }
            val ep =
                if (epTxt == "-") {
                    -1
                } else {
                    require(epTxt.length == 2 && epTxt[0] in 'a'..'h' && epTxt[1] in '1'..'8') { "Invalid en-passant square '$epTxt'" }
                    sqParse(epTxt)
                }
            val cleanCastling = sanitize(b, c)
            val rs = rookSquares(b, cleanCastling)
            return Position(
                b,
                white,
                cleanCastling,
                ep,
                (parts.getOrElse(4) { "0" }.toIntOrNull() ?: 0).coerceAtLeast(0),
                (parts.getOrElse(5) { "1" }.toIntOrNull() ?: 1).coerceAtLeast(1),
                rs[0],
                rs[1],
                rs[2],
                rs[3],
            )
        }
    }
}
