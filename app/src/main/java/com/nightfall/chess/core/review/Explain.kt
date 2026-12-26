package com.nightfall.chess.core.review

import com.nightfall.chess.core.chess.Clock
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Piece
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.chess.fileOf
import com.nightfall.chess.core.chess.rankOf
import com.nightfall.chess.core.chess.sqName
import kotlin.math.abs

object Explain {
    data class Words(
        val headline: String,
        val line: String,
    )

    fun move(
        review: Review,
        index: Int,
        mine: Boolean,
        spent: Double? = null,
    ): Words {
        val mr = review.moves[index]
        val ps = review.game.positions()
        val before = ps[index]
        val after = ps[index + 1]
        val m = review.game.moves[index]
        val headline = "${mr.san} ${mr.label.phrase}"
        val you = if (mine) "You" else "Opponent"
        val your = if (mine) "your" else "their"
        val piece = Piece.name(abs(before[m.from]))
        val captured =
            when {
                before[m.to] != 0 -> Piece.name(abs(before[m.to]))
                before.isCapture(m) -> "pawn"
                else -> null
            }
        val line =
            when (mr.label) {
                Label.Book -> mr.opening?.let { "Book theory: $it." } ?: "Standard opening theory."
                Label.Brilliant ->
                    if (captured != null) {
                        "$you offered a genuine sacrifice, and the tactics back it up."
                    } else {
                        "$you left a piece en prise intentionally—Stockfish confirms it holds."
                    }
                Label.Great -> "The only move that preserves the advantage. Every alternative falters."
                Label.Tricky -> "Sets a practical trap with a tactical threat that is easy to misplay."
                Label.Best, Label.Excellent, Label.Good -> goodLine(mr, before, after, m, you, your, piece, captured)
                Label.Inaccuracy, Label.Mistake, Label.Blunder -> badLine(mr, after, your)
                Label.Miss -> "${mr.bestSan ?: "Another move"} would have punished the opponent's error."
            }
        return Words(headline, line + timeNote(mr, spent, you))
    }

    private fun goodLine(
        mr: MoveReview,
        before: Position,
        after: Position,
        m: Move,
        you: String,
        your: String,
        piece: String,
        captured: String?,
    ): String {
        val close = if (mr.label == Label.Best) "" else " Very close to the engine's top choice."
        return when {
            after.isCheckmate() -> "Checkmate. Game concluded."
            before.isCastle(m) -> "Castling tucks the king to safety and activates the rook.$close"
            m.promo != Piece.NONE -> "The pawn promotes to a ${Piece.name(m.promo)}.$close"
            captured != null && after.inCheck() -> "$you ${verb(you, "capture")} the $captured with check.$close"
            captured != null -> "$you ${verb(you, "capture")} the $captured.$close"
            after.inCheck() -> "Check! Forces an immediate king response.$close"
            isDevelopment(before, m) -> "Develops the $piece toward active central squares.$close"
            abs(before[m.from]) == Piece.PAWN && fileOf(m.to) in 2..5 && before.fullmove <= 12 ->
                "Claims central pawn presence.$close"
            mr.label == Label.Best -> "Stockfish's top recommendation in this position."
            else -> "A solid move keeping $your position balanced."
        }
    }

    private fun badLine(mr: MoveReview, after: Position, your: String): String {
        val better = mr.bestSan?.let { "$it was stronger." } ?: "A stronger continuation existed."
        val hang = if (after.isCheckmate()) 0 else after.hanging(mr.white)
        return when {
            mr.evalAfter.score.let { (if (mr.white) -it else it) >= 9000 } -> "Walks into a forced checkmate. $better"
            hang >= 3 -> "Leaves $your ${hangingName(after, mr.white)} undefended. $better"
            mr.label == Label.Inaccuracy -> "Lets a small slice of the advantage slip. $better"
            else -> "Cedes a major swing in evaluation. $better"
        }
    }

    /** Evidence-grounded Phantom Coach notes combining Stockfish PV + tactical geometry. */
    fun coachAdvice(review: Review, index: Int): List<String> {
        val mr = review.moves.getOrNull(index) ?: return emptyList()
        val ps = review.game.positions()
        val before = ps.getOrNull(index) ?: return emptyList()
        val after = ps.getOrNull(index + 1) ?: return emptyList()
        val m = review.game.moves.getOrNull(index) ?: return emptyList()
        val notes = mutableListOf<String>()

        mr.bestSan?.takeIf { it != mr.san }?.let { best ->
            notes.add("Best candidate move: $best (evaluated against ${mr.san}).")
        }

        // Fork detection on destination square
        val movedType = abs(after[m.to])
        if (movedType != Piece.NONE && movedType != Piece.KING) {
            val highTargets =
                (0 until 64).filter { q ->
                    val v = after[q]
                    v != 0 && (v > 0) != mr.white && abs(v) >= Piece.KNIGHT && after.attackers(q, mr.white).contains(m.to)
                }
            if (highTargets.size >= 2) {
                notes.add("Tactical Fork: ${Piece.name(movedType)} on ${sqName(m.to)} simultaneously targets ${highTargets.joinToString(" & ") { Piece.name(abs(after[it])) + " on " + sqName(it) }}.")
            }
        }

        if (after.inCheck()) {
            notes.add("Forcing Check: Restricts the enemy king's immediate responses.")
        }

        val hangVal = if (after.isCheckmate()) 0 else after.hanging(mr.white)
        if (hangVal >= 3) {
            notes.add("Tactical Threat: Your ${hangingName(after, mr.white)} lacks sufficient defense (SEE ≥ $hangVal).")
        }

        if (notes.isEmpty()) {
            notes.add("Positional balance: Control central squares and coordinate pieces toward the king zone.")
        }
        return notes
    }

    fun coachAdviceForPersona(review: Review, index: Int, coachId: String): List<String> {
        val persona = CoachPersonaCatalog.byId(coachId)
        val base = coachAdvice(review, index)
        val mr = review.moves.getOrNull(index) ?: return base
        val personaLead =
            when (persona.id) {
                "tactician_nyx" ->
                    if (mr.label in setOf(Label.Brilliant, Label.Great, Label.Miss, Label.Blunder)) {
                        "${persona.glyph} ${persona.name}: Critical tactical junction — verify every forcing check or loose piece before committing."
                    } else {
                        "${persona.glyph} ${persona.name}: Scan candidate checks, captures, and double attacks (${mr.san})."
                    }
                "endgame_sage" ->
                    "${persona.glyph} ${persona.name}: Prioritize unguarded pieces and clean structural king safety."
                "gambit_spark" ->
                    "${persona.glyph} ${persona.name}: Look for tempo, open files, and piece activity over passive defense."
                "calm_mentor" ->
                    "${persona.glyph} ${persona.name}: Solid discipline — double-check if all pieces remain defended after each move."
                else -> "${persona.glyph} ${persona.name}: ${persona.greeting}"
            }
        return listOf(personaLead) + base
    }

    private fun timeNote(mr: MoveReview, spent: Double?, you: String): String {
        if (spent == null) return ""
        val took = Clock.spent(spent)
        return when {
            mr.label in setOf(Label.Mistake, Label.Miss, Label.Blunder) && spent < 5.0 ->
                " Played in $took—worth slowing down here."
            mr.label in setOf(Label.Brilliant, Label.Great) && spent >= 20.0 ->
                " $you invested $took to find it."
            else -> ""
        }
    }

    private fun verb(subject: String, base: String) = if (subject == "You") base else "${base}s"

    private fun hangingName(p: Position, owner: Boolean): String {
        var best = 0
        var name = "piece"
        for (s in 0 until 64) {
            val v = p[s]
            if (v == 0 || (v > 0) != owner) continue
            val t = abs(v)
            if (t == Piece.PAWN || t == Piece.KING) continue
            val g = p.see(s)
            if (g > best) {
                best = g
                name = "${Piece.name(t)} on ${sqName(s)}"
            }
        }
        return name
    }

    private fun isDevelopment(before: Position, m: Move): Boolean {
        val t = abs(before[m.from])
        if (t != Piece.KNIGHT && t != Piece.BISHOP) return false
        val home = if (before.white) 0 else 7
        return rankOf(m.from) == home && before.fullmove <= 15
    }

    data class Refutation(
        val moves: List<Move>,
        val summary: String,
        val steps: List<String>,
    )

    fun refutation(start: Position, uci: List<String>): Refutation? {
        val all = ArrayList<Move>()
        val ps = arrayListOf(start)
        for (u in uci.take(8)) {
            val m = runCatching { Move.fromUci(u) }.getOrNull() ?: break
            val p = ps.last()
            if (!p.legalMoves().contains(m)) break
            all.add(m)
            ps.add(p.play(m))
            if (ps.last().isCheckmate()) break
        }
        if (all.isEmpty()) return null
        var keep = 0
        for (i in all.indices) {
            val p = ps[i]
            val m = all[i]
            if (p.isCapture(m) || ps[i + 1].inCheck() || m.promo != Piece.NONE) keep = i + 1
        }
        val n = keep.coerceAtLeast(minOf(2, all.size))
        val moves = all.take(n)
        val gainer = start.white
        val end = ps[n]
        val side = { w: Boolean -> if (w) "White" else "Black" }
        val steps = moves.indices.map { i -> stepLine(ps[i], moves[i], ps[i + 1], side(ps[i].white)) }
        val net = (end.material(gainer) - end.material(!gainer)) - (start.material(gainer) - start.material(!gainer))
        val took = IntArray(7)
        for (i in moves.indices) {
            val p = ps[i]
            val m = moves[i]
            if (!p.isCapture(m)) continue
            val t = if (p[m.to] == 0) Piece.PAWN else abs(p[m.to])
            if (p.white == gainer) took[t]++ else took[t]--
        }
        val g = side(gainer)
        val summary =
            when {
                end.isCheckmate() -> "$g forces checkmate."
                took[Piece.QUEEN] > 0 && net >= 5 -> "$g wins the queen."
                took[Piece.ROOK] > 0 && net >= 4 -> "$g wins a rook."
                net >= 3 -> "$g wins a piece."
                net == 2 -> "$g wins two pawns."
                net == 1 -> "$g wins a pawn."
                else -> "$g seizes a decisive advantage."
            }
        return Refutation(moves, summary, steps)
    }

    private fun stepLine(p: Position, m: Move, after: Position, side: String): String {
        val san = p.san(m)
        val t = abs(p[m.from])
        val piece = Piece.name(t)
        val check = if (after.inCheck()) ", with check" else ""
        return when {
            after.isCheckmate() -> "$side plays $san. Checkmate."
            m.promo != Piece.NONE -> "$side plays $san, promoting to a ${Piece.name(m.promo)}$check."
            p.isCapture(m) -> {
                val taken = if (p[m.to] == 0) "pawn" else Piece.name(abs(p[m.to]))
                "$side plays $san, capturing the $taken on ${sqName(m.to)}$check."
            }
            after.inCheck() -> "$side plays $san, check."
            else -> {
                val target = attackedTarget(after, m.to, p.white)
                if (target != null) "$side plays $san, attacking the $target." else "$side plays $san."
            }
        }
    }

    private fun attackedTarget(after: Position, s: Int, moverWhite: Boolean): String? {
        val own = Piece.value(abs(after[s]).let { if (it == Piece.KING) Piece.QUEEN else it })
        var best = 0
        var name: String? = null
        for (q in 0 until 64) {
            val v = after[q]
            if (v == 0 || (v > 0) == moverWhite) continue
            val t = abs(v)
            if (t == Piece.KING) continue
            if (!after.attackers(q, moverWhite).contains(s)) continue
            val worth = Piece.value(t)
            val loose = after.attackers(q, !moverWhite).isEmpty()
            if ((worth > own || loose) && worth > best) {
                best = worth
                name = "${Piece.name(t)} on ${sqName(q)}"
            }
        }
        return name
    }

    fun summary(review: Review, meWhite: Boolean): String {
        val mine = review.moves.filter { it.white == meWhite }
        val brilliant = mine.count { it.label == Label.Brilliant }
        val blunders = mine.count { it.label == Label.Blunder }
        val acc = if (meWhite) review.accuracyWhite else review.accuracyBlack
        val result = review.game.result
        val won = (result == "1-0" && meWhite) || (result == "0-1" && !meWhite)
        return when {
            brilliant > 0 && won -> "A brilliant sacrifice sealed the victory. Explore the key moments."
            brilliant > 0 -> "You uncovered a brilliant move in this battle."
            won && blunders == 0 && acc >= 80 -> "Clinical precision and zero blunders. Well played."
            won && blunders > 0 -> "Victory secured despite a few sharp turns. Review the swings."
            won -> "Win logged. Inspect where the edge could have been sharper."
            result == "1/2-1/2" -> "A hard-fought draw. Check where winning chances appeared."
            blunders > 0 -> "A tough battle turned on tactical slips. Let's break down why."
            else -> "A balanced duel decided by subtle positional edges."
        }
    }
}
