package com.nightfall.chess.core.training

import com.nightfall.chess.core.chess.Piece
import com.nightfall.chess.core.chess.fileOf
import com.nightfall.chess.core.chess.rankOf
import com.nightfall.chess.core.chess.sq
import com.nightfall.chess.core.chess.sqName
import kotlin.math.abs
import kotlin.random.Random

data class SoloMove(
    val from: Int,
    val to: Int,
) {
    val label: String get() = "${sqName(from)}×${sqName(to)}"
}

data class SoloChessBoard(
    val board: IntArray, // Piece.NONE..Piece.KING (positive White ids)
    val credits: IntArray, // remaining moves (0..2) on each occupied square
) {
    val pieceCount: Int get() = board.count { it != Piece.NONE }

    fun copy(): SoloChessBoard = SoloChessBoard(board.copyOf(), credits.copyOf())

    fun signature(): String =
        buildString {
            for (s in 0 until 64) {
                if (board[s] != Piece.NONE) {
                    append(s).append(':').append(board[s]).append(':').append(credits[s]).append(';')
                }
            }
        }
}

data class SoloPuzzle(
    val id: String,
    val difficulty: String,
    val initialBoard: SoloChessBoard,
    val verifiedSolution: List<SoloMove>,
)

object SoloChessEngine {
    fun legalCaptureMoves(state: SoloChessBoard): List<SoloMove> {
        val out = ArrayList<SoloMove>()
        for (from in 0 until 64) {
            val pt = state.board[from]
            if (pt == Piece.NONE || state.credits[from] <= 0) continue
            for (to in 0 until 64) {
                if (from == to) continue
                val target = state.board[to]
                if (target == Piece.NONE || target == Piece.KING) continue
                if (canCapture(state.board, pt, from, to)) {
                    out.add(SoloMove(from, to))
                }
            }
        }
        return out
    }

    fun applyCapture(state: SoloChessBoard, move: SoloMove): SoloChessBoard {
        val next = state.copy()
        next.board[move.to] = next.board[move.from]
        next.credits[move.to] = (next.credits[move.from] - 1).coerceAtLeast(0)
        next.board[move.from] = Piece.NONE
        next.credits[move.from] = 0
        return next
    }

    /** Exhaustive solver with state memoization verifying solvability down to 1 remaining piece. */
    fun solve(initial: SoloChessBoard, maxExploredStates: Int = 6000): List<SoloMove>? {
        val visited = HashSet<String>()
        var explored = 0

        fun dfs(cur: SoloChessBoard, path: ArrayList<SoloMove>): List<SoloMove>? {
            if (cur.pieceCount == 1) return path.toList()
            if (explored >= maxExploredStates) return null
            val sig = cur.signature()
            if (!visited.add(sig)) return null
            explored++

            val moves = legalCaptureMoves(cur)
            for (m in moves) {
                path.add(m)
                val res = dfs(applyCapture(cur, m), path)
                if (res != null) return res
                path.removeAt(path.lastIndex)
            }
            return null
        }

        return dfs(initial, ArrayList())
    }

    fun generateBatch(
        difficulty: String,
        count: Int,
        seed: Long = 20270104L,
    ): List<SoloPuzzle> {
        val rng = Random(seed)
        val (minPieces, maxPieces) =
            when (difficulty.lowercase()) {
                "easy" -> 3 to 4
                "medium" -> 5 to 6
                else -> 6 to 7
            }
        val pool = ArrayList<SoloPuzzle>(count)
        val seenSignatures = HashSet<String>()
        var attempts = 0
        val maxAttempts = count * 120

        while (pool.size < count && attempts < maxAttempts) {
            attempts++
            val targetPieces = rng.nextInt(minPieces, maxPieces + 1)
            val candidate = buildReverseCandidate(targetPieces, rng) ?: continue
            val sig = candidate.signature()
            if (sig in seenSignatures) continue
            val solution = solve(candidate) ?: continue
            if (solution.size != targetPieces - 1) continue
            seenSignatures.add(sig)
            pool.add(
                SoloPuzzle(
                    id = "solo_${difficulty.lowercase()}_${pool.size + 1}_$seed",
                    difficulty = difficulty,
                    initialBoard = candidate,
                    verifiedSolution = solution,
                ),
            )
        }
        return pool
    }

    private fun buildReverseCandidate(targetPieces: Int, rng: Random): SoloChessBoard? {
        // Place pieces on distinct squares ensuring a connected capture chain exists
        val board = IntArray(64)
        val credits = IntArray(64)
        val used = ArrayList<Int>(targetPieces)

        // Start with 1 survivor (can be Rook, Bishop, Knight, or Queen for rich capture geometry)
        val survivorSq = rng.nextInt(64)
        val movableTypes = listOf(Piece.ROOK, Piece.BISHOP, Piece.KNIGHT, Piece.QUEEN)
        board[survivorSq] = movableTypes[rng.nextInt(movableTypes.size)]
        credits[survivorSq] = 2
        used.add(survivorSq)

        var safety = 0
        while (used.size < targetPieces && safety < 80) {
            safety++
            // Pick an existing square that can host an incoming capture step
            val anchor = used[rng.nextInt(used.size)]
            val newSq = rng.nextInt(64)
            if (board[newSq] != Piece.NONE) continue
            val anchorPt = board[anchor]
            if (canCapture(board, anchorPt, anchor, newSq)) {
                // Place another capturable piece on newSq
                val candidateType =
                    when (rng.nextInt(10)) {
                        0, 1 -> Piece.PAWN
                        2, 3 -> Piece.KNIGHT
                        4, 5 -> Piece.BISHOP
                        6, 7 -> Piece.ROOK
                        else -> Piece.QUEEN
                    }
                board[newSq] = candidateType
                credits[newSq] = 2
                used.add(newSq)
            }
        }
        if (used.size < targetPieces) return null
        return SoloChessBoard(board, credits)
    }

    private fun canCapture(board: IntArray, pt: Int, from: Int, to: Int): Boolean {
        val df = fileOf(to) - fileOf(from)
        val dr = rankOf(to) - rankOf(from)
        val adf = abs(df)
        val adr = abs(dr)
        return when (pt) {
            Piece.PAWN -> adr == 1 && adf == 1 && dr == 1
            Piece.KNIGHT -> (adf == 1 && adr == 2) || (adf == 2 && adr == 1)
            Piece.KING -> adf <= 1 && adr <= 1
            Piece.BISHOP -> adf == adr && adf > 0 && clearRay(board, from, to)
            Piece.ROOK -> (adf == 0 || adr == 0) && (adf + adr > 0) && clearRay(board, from, to)
            Piece.QUEEN -> ((adf == adr && adf > 0) || (adf == 0 || adr == 0)) && (adf + adr > 0) && clearRay(board, from, to)
            else -> false
        }
    }

    private fun clearRay(board: IntArray, from: Int, to: Int): Boolean {
        val sf = (fileOf(to) - fileOf(from)).coerceIn(-1, 1)
        val sr = (rankOf(to) - rankOf(from)).coerceIn(-1, 1)
        var f = fileOf(from) + sf
        var r = rankOf(from) + sr
        while (f != fileOf(to) || r != rankOf(to)) {
            if (board[sq(f, r)] != Piece.NONE) return false
            f += sf
            r += sr
        }
        return true
    }
}
