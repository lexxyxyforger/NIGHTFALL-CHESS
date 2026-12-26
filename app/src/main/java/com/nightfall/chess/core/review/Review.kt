package com.nightfall.chess.core.review

import com.nightfall.chess.core.chess.Game
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Piece
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.chess.rankOf
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt

/** Move classification labels, best to worst, with Nightfall badge colors and symbols. */
enum class Label(
    val title: String,
    val color: Long,
    val symbol: String,
) {
    Brilliant("Brilliant", 0xFF22D3EE, "!!"),
    Great("Great", 0xFF38BDF8, "!"),
    Tricky("Tricky", 0xFFA855F7, "!?"),
    Best("Best", 0xFF8B5CF6, "★"),
    Excellent("Excellent", 0xFF10B981, "✓✓"),
    Good("Good", 0xFF34D399, "✓"),
    Book("Book", 0xFFC084FC, "B"),
    Inaccuracy("Inaccuracy", 0xFFFACC15, "?!"),
    Mistake("Mistake", 0xFFFB923C, "?"),
    Miss("Miss", 0xFFF472B6, "✕"),
    Blunder("Blunder", 0xFFEF4444, "??"),
    ;

    val phrase: String
        get() =
            when (this) {
                Book -> "is a book move"
                Inaccuracy -> "is an inaccuracy"
                Mistake -> "is a mistake"
                Miss -> "is a miss"
                Blunder -> "is a blunder"
                Tricky -> "is tricky"
                else -> "is ${title.lowercase()}"
            }

    val good: Boolean get() = ordinal <= Book.ordinal
}

data class EngineLine(
    val move: String,
    val cp: Int? = null,
    val mate: Int? = null,
    val pv: List<String> = emptyList(),
) {
    val score: Int
        get() =
            when {
                mate != null && mate > 0 -> 10000 - mate * 10
                mate != null -> -10000 - mate * 10
                else -> cp ?: 0
            }
}

data class PositionEval(
    val lines: List<EngineLine>,
    val depth: Int = 0,
)

fun nextKeyMove(
    moves: List<MoveReview>,
    ply: Int,
    onlyWhite: Boolean? = null,
): Int {
    fun key(l: Label) =
        l in setOf(Label.Brilliant, Label.Great, Label.Tricky, Label.Inaccuracy, Label.Mistake, Label.Miss, Label.Blunder)
    for (i in (ply + 1)..moves.lastIndex) {
        if (onlyWhite != null) {
            if (moves[i].white == onlyWhite && (i == 0 || key(moves[i].label))) return i
            continue
        }
        if (i == 0 || key(moves[i].label)) return i
        val prev = moves[i - 1].label
        if (key(prev)) return i
        if (prev == Label.Book && moves[i].label != Label.Book) return i
    }
    return moves.lastIndex
}

data class MoveReview(
    val ply: Int,
    val white: Boolean,
    val san: String,
    val uci: String,
    val label: Label,
    val bestUci: String?,
    val bestSan: String?,
    val evalAfter: EngineLine,
    val loss: Double,
    val winBefore: Double,
    val winAfter: Double,
    val accuracy: Double,
    val sacrificed: Int,
    val opening: String? = null,
    val bestPv: List<String> = emptyList(),
)

data class Review(
    val game: Game,
    val moves: List<MoveReview>,
    val evals: List<EngineLine>,
    val accuracyWhite: Double,
    val accuracyBlack: Double,
    val opening: String?,
    val eco: String?,
) {
    fun count(white: Boolean, label: Label): Int = moves.count { it.white == white && it.label == label }

    fun rating(white: Boolean): Int = ratingFor(if (white) accuracyWhite else accuracyBlack, game.elo(white))

    fun phases(white: Boolean): Map<Phase, Double?> {
        val ps = game.positions()
        val acc = HashMap<Phase, MutableList<Double>>()
        for (mr in moves) {
            if (mr.white != white) continue
            val p = ps[mr.ply]
            val m = game.moves[mr.ply]
            val phase =
                when {
                    mr.label == Label.Book || p.fullmove <= 10 -> Phase.Opening
                    p.pieceMaterial(true) + p.pieceMaterial(false) <= 26 -> Phase.Endgame
                    p.isCapture(m) ||
                        ps[mr.ply + 1].inCheck() ||
                        mr.label in setOf(Label.Brilliant, Label.Great, Label.Tricky, Label.Miss, Label.Blunder) ||
                        mr.loss >= 0.10 -> Phase.Tactics
                    else -> Phase.Strategy
                }
            acc.getOrPut(phase) { ArrayList() }.add(mr.accuracy)
        }
        return Phase.entries.associateWith { acc[it]?.average() }
    }

    fun highlights(white: Boolean): List<Highlight> {
        val out = ArrayList<Highlight>()
        val mine = moves.filter { it.white == white }
        listOf(Label.Brilliant, Label.Great, Label.Tricky)
            .firstNotNullOfOrNull { l -> mine.firstOrNull { it.label == l } }
            ?.let { out.add(Highlight(it.ply, "Peak Moment", it.label)) }
        val swing =
            moves.maxByOrNull { m ->
                val before = if (m.white == white) m.winBefore else 1.0 - m.winBefore
                val after = if (m.white == white) m.winAfter else 1.0 - m.winAfter
                abs(after - before)
            }
        if (swing != null && swing.loss >= 0.10) out.add(Highlight(swing.ply, "Turning Point", swing.label))
        mine
            .filter { it.loss >= 0.10 }
            .maxByOrNull { it.loss }
            ?.let { out.add(Highlight(it.ply, "Biggest Slip", it.label)) }
        mine.firstOrNull { it.label == Label.Miss }?.let { out.add(Highlight(it.ply, "Missed Chance", it.label)) }
        return out.distinctBy { it.ply }.sortedBy { it.ply }
    }

    companion object {
        fun ratingFor(accuracy: Double, elo: Int? = null): Int {
            val r =
                if (elo == null) {
                    28.5 * accuracy - 1270.0
                } else {
                    34.6 * accuracy + 0.687 * elo.coerceIn(100, 3200) - 2120.0
                }
            return (r / 50.0).roundToInt().times(50).coerceIn(100, 3200)
        }
    }
}

data class Highlight(
    val ply: Int,
    val title: String,
    val label: Label,
)

enum class Phase(val title: String) {
    Opening("Opening"),
    Tactics("Tactics"),
    Strategy("Strategy"),
    Endgame("Endgame"),
}

data class OpeningEntry(
    val bookKey: String,
    val eco: String,
    val name: String,
)

class OpeningBook(
    private val map: Map<String, Pair<String, String>>,
) {
    fun lookup(p: Position): Pair<String, String>? = map[p.bookKey()]

    fun allEntries(): List<OpeningEntry> =
        map.entries.map { OpeningEntry(it.key, it.value.first, it.value.second) }

    fun search(query: String, limit: Int = 80): List<OpeningEntry> {
        val q = query.trim().lowercase()
        return if (q.isEmpty()) {
            map.entries.asSequence().take(limit).map { OpeningEntry(it.key, it.value.first, it.value.second) }.toList()
        } else {
            map.entries
                .asSequence()
                .filter { it.value.second.lowercase().contains(q) || it.value.first.lowercase().contains(q) }
                .take(limit)
                .map { OpeningEntry(it.key, it.value.first, it.value.second) }
                .toList()
        }
    }

    companion object {
        fun parse(tsv: String): OpeningBook {
            val m = LinkedHashMap<String, Pair<String, String>>(9000)
            for (line in tsv.lineSequence()) {
                val parts = line.split('\t')
                if (parts.size >= 3) m[parts[0]] = parts[1] to parts[2]
            }
            return OpeningBook(m)
        }

        val EMPTY = OpeningBook(emptyMap())
    }
}

object BrilliantEvaluator {
    fun hasForcedMate(eval: PositionEval, forWhite: Boolean, maxMate: Int = 6): Boolean {
        val m = eval.lines.firstOrNull()?.mate ?: return false
        return if (forWhite) m in 1..maxMate else m in -maxMate..-1
    }

    /**
     * Multi-factor Brilliant move evaluation:
     * 1. Book moves and trivial recaptures/promotions are excluded.
     * 2. Genuine material sacrifice (net hung value OR piece landing into negative-SEE recapture).
     * 3. Tactical justification (sound post-eval win >= 0.48 or forced checkmate <= 6 moves).
     * 4. Difficulty / crushing guard (not already +8 crushing wb >= 0.94, and uniquely strong).
     * 5. Search depth / evaluation stability guard when depth metadata is present.
     */
    fun isBrilliant(
        before: Position,
        after: Position,
        m: Move,
        bestUci: String?,
        took: Int,
        hangAfter: Int,
        hangBefore: Int,
        hangPrev: Int,
        evalBefore: PositionEval,
        evalAfter: PositionEval,
        winBefore: Double,
        winAfter: Double,
        secondWin: Double?,
        inBook: Boolean,
    ): Boolean {
        if (inBook || after.isCheckmate()) return false
        if (m.promo != Piece.NONE && hangAfter < 3) return false
        if (evalBefore.depth > 0 && evalAfter.depth > 0 && evalBefore.depth < 8) return false

        val me = before.white
        val netHungSacrifice = hangAfter > took && hangAfter >= 2 && (hangAfter > hangBefore || hangAfter > hangPrev)
        val movedPiece = abs(before[m.from])
        val tacticalPlunge =
            movedPiece >= Piece.BISHOP &&
                Piece.value(movedPiece) > took + 1 &&
                after.attackers(m.to, !me).isNotEmpty() &&
                after.see(m.to) < 0
        if (!netHungSacrifice && !tacticalPlunge) return false

        val loss = (winBefore - winAfter).coerceAtLeast(0.0)
        if (loss > 0.08) return false
        val justified = winAfter >= 0.48 || hasForcedMate(evalAfter, me)
        if (!justified) return false

        if (winBefore >= 0.94) return false
        val clearUniqueness = secondWin == null || (winBefore - secondWin) >= 0.025 || m.uci == bestUci
        return clearUniqueness
    }
}

object Classifier {
    const val K = 0.0035
    const val A = 0.16

    fun win(cp: Int): Double = 1.0 / (1.0 + exp(-K * cp.coerceIn(-2000, 2000)))

    fun win(cp: Int, elo: Int?): Double =
        1.0 / (1.0 + exp(-K * (1 + 0.25 * (eloOf(elo) - 600) / 1000.0) * cp.coerceIn(-2000, 2000)))

    private fun eloOf(elo: Int?) = (elo ?: 600).coerceIn(100, 3000)

    fun moveAccuracy(loss: Double, elo: Int? = null): Double {
        val a = A * (1 - 0.2 * (eloOf(elo) - 600) / 1000.0)
        return (103.1668 * exp(-a * loss * 100.0) - 3.1669).coerceIn(0.0, 100.0)
    }

    private fun scoreOf(p: Position, e: PositionEval): EngineLine =
        when {
            e.lines.isNotEmpty() -> e.lines[0]
            p.isCheckmate() -> EngineLine("", cp = if (p.white) -10000 else 10000)
            else -> EngineLine("", cp = 0)
        }

    fun review(
        game: Game,
        evals: List<PositionEval>,
        book: OpeningBook = OpeningBook.EMPTY,
    ): Review {
        val ps = game.positions()
        require(evals.size == ps.size) { "Need one evaluation per position" }
        val scores = ps.indices.map { scoreOf(ps[it], evals[it]) }
        val out = ArrayList<MoveReview>(game.moves.size)
        var inBook = true
        var opening: Pair<String, String>? = null
        for (i in game.moves.indices) {
            val before = ps[i]
            val after = ps[i + 1]
            val m = game.moves[i]
            val me = before.white
            val sg = if (me) 1 else -1
            val elo = game.elo(me)
            val wb = win(sg * scores[i].score, elo)
            val wa = win(sg * scores[i + 1].score, elo)
            val loss = (wb - wa).coerceAtLeast(0.0)
            val plainLoss = (win(sg * scores[i].score) - win(sg * scores[i + 1].score)).coerceAtLeast(0.0)
            val lines = evals[i].lines
            val bestUci = lines.firstOrNull()?.move
            val bestMove = bestUci?.let { runCatching { Move.fromUci(it) }.getOrNull() }
            val bestSan = bestMove?.let { bm -> if (before.legalMoves().contains(bm)) before.san(bm) else null }
            val second = lines.getOrNull(1)?.let { win(sg * it.score, elo) }

            val bookHit = if (inBook) book.lookup(after) else null
            if (bookHit != null) opening = bookHit else inBook = false

            val took =
                if (before.isCapture(m)) {
                    Piece.value(abs(before[m.to]).let { if (it == 0) Piece.PAWN else it })
                } else {
                    0
                }
            val hangAfter = if (after.isCheckmate()) 0 else after.hanging(me)
            val hangBefore = before.passTurn().hanging(me)
            val hangPrev = if (i >= 1) ps[i - 1].hanging(me) else 0
            val sac = hangAfter > took && hangAfter >= 2 && (hangAfter > hangBefore || hangAfter > hangPrev)

            var label =
                when {
                    bookHit != null -> Label.Book
                    m.uci == bestUci || after.isCheckmate() -> Label.Best
                    loss <= 0.03 -> Label.Excellent
                    loss <= 0.05 -> Label.Good
                    loss <= 0.10 -> Label.Inaccuracy
                    loss <= 0.15 + 0.04 * (eloOf(elo) - 600) / 1000.0 -> Label.Mistake
                    else -> Label.Blunder
                }
            if (label != Label.Book) {
                if (BrilliantEvaluator.isBrilliant(
                        before = before,
                        after = after,
                        m = m,
                        bestUci = bestUci,
                        took = took,
                        hangAfter = hangAfter,
                        hangBefore = hangBefore,
                        hangPrev = hangPrev,
                        evalBefore = evals[i],
                        evalAfter = evals[i + 1],
                        winBefore = wb,
                        winAfter = wa,
                        secondWin = second,
                        inBook = bookHit != null,
                    )
                ) {
                    label = Label.Brilliant
                } else if ((label == Label.Good || label == Label.Inaccuracy) &&
                    trickyMove(before, after, m, sac, bestMove, game.moves.getOrNull(i - 1))
                ) {
                    label = Label.Tricky
                } else if (label == Label.Best &&
                    i >= 1 &&
                    out.last().loss >= 0.10 &&
                    second != null &&
                    wb - second >= 0.03
                ) {
                    label = Label.Great
                } else if (loss >= 0.09 && i >= 1 && out.last().loss >= 0.10 && wb >= 0.5) {
                    label = Label.Miss
                }
            }
            out.add(
                MoveReview(
                    ply = i,
                    white = me,
                    san = before.san(m),
                    uci = m.uci,
                    label = label,
                    bestUci = bestUci,
                    bestSan = bestSan,
                    evalAfter = scores[i + 1],
                    loss = loss,
                    winBefore = wb,
                    winAfter = wa,
                    accuracy = moveAccuracy(plainLoss, elo),
                    sacrificed = if (label == Label.Brilliant) hangAfter else 0,
                    opening = bookHit?.second,
                    bestPv = lines.firstOrNull()?.pv.orEmpty(),
                ),
            )
        }

        fun acc(white: Boolean): Double {
            val list = out.filter { it.white == white }.map { it.accuracy }
            return if (list.isEmpty()) 100.0 else list.average()
        }
        return Review(game, out, scores, acc(true), acc(false), opening?.second, opening?.first)
    }
}

internal fun trapKinds(before: Position, after: Position, m: Move, sac: Boolean): Int {
    val me = before.white
    var k = if (sac) 1 else 0
    val mover = abs(after[m.to])
    if (mover != 0 && mover != Piece.KING) {
        val mv = Piece.value(mover)
        var hits = 0
        for (t in 0 until 64) {
            val p = after[t]
            if (p == 0 || (p > 0) == me) continue
            val a = abs(p)
            if (a == Piece.PAWN || !after.attackers(t, me).contains(m.to)) continue
            if (a == Piece.KING || Piece.value(a) > mv || after.attackers(t, !me).isEmpty()) hits++
        }
        if (hits >= 2 && !after.attacked(m.to, !me)) k = k or 2
    }
    if (!after.inCheck() && !after.isCheckmate()) {
        val t = after.passTurn()
        if (t.legalMoves().any { t.play(it).isCheckmate() } && before.legalMoves().none { before.play(it).isCheckmate() }) {
            k = k or 4
        }
    }
    return k
}

internal fun trickyMove(
    before: Position,
    after: Position,
    m: Move,
    sac: Boolean,
    best: Move?,
    last: Move?,
): Boolean {
    val me = before.white
    val type = abs(before[m.from])
    if (type == Piece.KING || after.isCheckmate()) return false
    val capture = before.isCapture(m)
    if (capture && last != null && last.to == m.to) return false
    if (!capture && type != Piece.PAWN && (if (me) rankOf(m.to) < rankOf(m.from) else rankOf(m.to) > rankOf(m.from))) {
        return false
    }
    val kinds = trapKinds(before, after, m, sac)
    if (kinds == 0) return false
    if (best == null || !before.legalMoves().contains(best)) return true
    val ba = before.play(best)
    val bestSac = !ba.isCheckmate() && ba.hanging(me) >= 2 && ba.hanging(me) > before.passTurn().hanging(me)
    return trapKinds(before, ba, best, bestSac) and kinds == 0
}
