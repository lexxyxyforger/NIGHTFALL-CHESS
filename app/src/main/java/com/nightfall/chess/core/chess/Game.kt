package com.nightfall.chess.core.chess

import java.util.Locale

data class Game(
    val headers: Map<String, String>,
    val startFen: String,
    val moves: List<Move>,
    val clocks: List<Double?> = emptyList(),
) {
    val white: String get() = headers["White"] ?: "White"
    val black: String get() = headers["Black"] ?: "Black"
    val result: String get() = headers["Result"] ?: "*"

    fun elo(ofWhite: Boolean): Int? = headers[if (ofWhite) "WhiteElo" else "BlackElo"]?.toIntOrNull()?.takeIf { it > 0 }

    fun positions(): List<Position> {
        val out = ArrayList<Position>(moves.size + 1)
        var p = Position.fromFen(startFen)
        out.add(p)
        for (m in moves) {
            p = p.play(m)
            out.add(p)
        }
        return out
    }

    fun timeControl(): Pair<Int, Int>? {
        val tc = headers["TimeControl"] ?: return null
        val m = Regex("""^(\d+)(?:\+(\d+))?$""").find(tc.trim()) ?: return null
        return m.groupValues[1].toInt() to (m.groupValues[2].toIntOrNull() ?: 0)
    }

    fun spent(): List<Double?> {
        if (clocks.size != moves.size) return List(moves.size) { null }
        val tc = timeControl()
        return moves.indices.map { i ->
            val before = if (i >= 2) clocks[i - 2] else tc?.first?.toDouble()
            val after = clocks[i]
            if (before == null || after == null) null else (before - after + (tc?.second ?: 0)).coerceAtLeast(0.0)
        }
    }

    fun sans(): List<String> {
        val ps = positions()
        return moves.mapIndexed { i, m -> ps[i].san(m) }
    }

    fun toPgn(): String {
        val sb = StringBuilder()
        for ((k, v) in headers) {
            sb.append("[").append(k).append(" \"").append(v.replace("\"", "'")).append("\"]\n")
        }
        sb.append('\n')
        val ps = positions()
        val sans = sans()
        for (i in moves.indices) {
            val p = ps[i]
            if (p.white) {
                sb.append(p.fullmove).append(". ")
            } else if (i == 0 || clocks.getOrNull(i - 1) != null) {
                sb.append(p.fullmove).append("... ")
            }
            sb.append(sans[i]).append(' ')
            clocks.getOrNull(i)?.let { sb.append("{[%clk ").append(Clock.pgn(it)).append("]} ") }
        }
        sb.append(result)
        return sb.toString()
    }
}

object Tcn {
    private const val T = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!?{~}(^)[_]@#\$,./&-*++="

    fun decode(moveList: String, startFen: String = Position.START_FEN): List<Move> {
        var p = Position.fromFen(startFen)
        val out = ArrayList<Move>(moveList.length / 2)
        var i = 0
        while (i + 1 < moveList.length) {
            val from = T.indexOf(moveList[i])
            var to = T.indexOf(moveList[i + 1])
            require(from in 0..63 && to >= 0) { "Bad move code at $i" }
            var promo = Piece.NONE
            if (to > 63) {
                promo =
                    when ((to - 64) / 3) {
                        0 -> Piece.QUEEN
                        1 -> Piece.KNIGHT
                        2 -> Piece.ROOK
                        else -> Piece.BISHOP
                    }
                to = from + (if (from < 16) -8 else 8) + (to - 1) % 3 - 1
            }
            val piece = p[from]
            if (kotlin.math.abs(piece) == Piece.KING && p[to] == (if (piece > 0) Piece.ROOK else -Piece.ROOK)) {
                to = if (to > from) from + 2 else from - 2
            }
            val m = Move(from, to, promo)
            require(p.legalMoves().contains(m)) { "Illegal move ${m.uci} at ply ${out.size + 1}" }
            out.add(m)
            p = p.play(m)
            i += 2
        }
        return out
    }
}

object Pgn {
    private val header = Regex("""\[(\w+)\s+"((?:[^"\\]|\\.)*)"\]""")

    fun parse(text: String): Game {
        val headers = LinkedHashMap<String, String>()
        header.findAll(text).forEach { headers[it.groupValues[1]] = it.groupValues[2] }
        var body = text.replace(header, " ")
        body = stripNested(body.replace(Regex("""\{[^}]*\}"""), " ").replace(Regex(""";[^\n]*"""), " "))
        val startFen = headers["FEN"]?.takeIf { it.isNotBlank() } ?: Position.START_FEN
        var p = Position.fromFen(startFen)
        val moves = ArrayList<Move>()
        for (raw in body.split(Regex("\\s+"))) {
            var tok = raw.trim()
            if (tok.isEmpty()) continue
            if (tok in setOf("1-0", "0-1", "1/2-1/2", "*")) break
            if (tok.startsWith("$")) continue
            tok = tok.replace(Regex("""^\d+\.+"""), "")
            if (tok.isEmpty()) continue
            val m = p.parseSan(tok) ?: throw IllegalArgumentException("Can't read move \"$tok\" (move ${p.fullmove})")
            moves.add(m)
            p = p.play(m)
        }
        require(moves.isNotEmpty()) { "No moves found in PGN" }
        val clk = clocks(text).map { Clock.seconds(it) }
        return Game(headers, startFen, moves, if (clk.size == moves.size && clk.any { it != null }) clk else emptyList())
    }

    /** Parses a multi-game PGN file into individual games, skipping malformed chunks safely. */
    fun parseAll(text: String): List<Game> {
        val normalized = text.replace("\r\n", "\n").trim()
        if (normalized.isEmpty()) return emptyList()
        val chunks = normalized.split(Regex("""(?m)(?=^\[Event\s+")""")).filter { it.isNotBlank() }
        val out = ArrayList<Game>(chunks.size)
        for (chunk in chunks) {
            runCatching { parse(chunk) }.getOrNull()?.let { out.add(it) }
        }
        if (out.isEmpty()) {
            runCatching { parse(normalized) }.getOrNull()?.let { out.add(it) }
        }
        return out
    }

    private fun stripNested(s: String): String {
        val sb = StringBuilder()
        var depth = 0
        for (ch in s) {
            when {
                ch == '(' -> depth++
                ch == ')' -> if (depth > 0) depth--
                depth == 0 -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun clocks(text: String): List<String?> {
        val body = text.replace(header, " ")
        val out = ArrayList<String?>()
        val tok = Regex("""\{[^}]*\}|[^\s{}]+""")
        val clk = Regex("""%clk\s+([0-9:.]+)""")
        var pending = false
        for (m in tok.findAll(body)) {
            val t = m.value
            if (t.startsWith("{")) {
                if (pending) {
                    out[out.size - 1] = clk.find(t)?.groupValues?.get(1)
                    pending = false
                }
                continue
            }
            if (t in setOf("1-0", "0-1", "1/2-1/2", "*") || t.startsWith("$")) continue
            val san = t.replace(Regex("""^\d+\.+"""), "")
            if (san.isEmpty()) continue
            out.add(null)
            pending = true
        }
        return out
    }

    fun endingOf(termination: String?): String? {
        val t = termination ?: return null
        val m = Regex("""\b(by|on)\s+(.+)$""", RegexOption.IGNORE_CASE).find(t.trim()) ?: return null
        val what =
            m.groupValues[2]
                .trim()
                .trimEnd('.')
                .split(' ')
                .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
        return "${m.groupValues[1].lowercase()} $what"
    }

    fun looksLikePgn(text: String): Boolean =
        text.contains(Regex("""\[\s*(Event|White|Black)\s+"""")) ||
            text.contains(Regex("""(^|\s)1\.\s*[a-hNBRQKO]"""))
}

object Clock {
    fun seconds(c: String?): Double? {
        if (c == null) return null
        val parts = c.split(':')
        var t = 0.0
        for (part in parts) t = t * 60 + (part.toDoubleOrNull() ?: return null)
        return t
    }

    fun pgn(s: Double): String {
        val tenths = Math.round(s * 10).toInt()
        val h = tenths / 36000
        val m = tenths / 600 % 60
        val sec = tenths / 10 % 60
        return String.format(Locale.US, "%d:%02d:%02d.%d", h, m, sec, tenths % 10)
    }

    fun show(s: Double): String {
        val safe = s.coerceAtLeast(0.0)
        val whole = safe.toInt()
        val h = whole / 3600
        val m = whole / 60 % 60
        val sec = whole % 60
        return when {
            h > 0 -> String.format(Locale.US, "%d:%02d:%02d", h, m, sec)
            safe < 20 -> String.format(Locale.US, "%d:%02d.%d", m, sec, ((safe - whole) * 10).toInt())
            else -> String.format(Locale.US, "%d:%02d", m, sec)
        }
    }

    fun spent(s: Double): String =
        when {
            s < 10 -> String.format(Locale.US, "%.1fs", s)
            s < 60 -> "${s.toInt()}s"
            else -> String.format(Locale.US, "%dm %02ds", s.toInt() / 60, s.toInt() % 60)
        }
}
