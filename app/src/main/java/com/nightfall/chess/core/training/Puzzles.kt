package com.nightfall.chess.core.training

import com.nightfall.chess.core.chess.Move
import kotlin.math.abs
import kotlin.math.pow
import kotlin.random.Random

data class OfflinePuzzle(
    val id: String,
    val fen: String,
    val moves: List<Move>,
    val rating: Int,
    val themes: List<String>,
)

class PuzzleBook(
    val puzzles: List<OfflinePuzzle>,
) {
    fun pick(
        rating: Int,
        seen: Set<String>,
        themeFilter: String? = null,
        random: Random = Random.Default,
    ): OfflinePuzzle? {
        val pool =
            if (themeFilter.isNullOrBlank()) {
                puzzles
            } else {
                puzzles.filter { themeFilter in it.themes }
            }
        if (pool.isEmpty()) return null
        for (window in listOf(75, 150, 300, 600, 3000)) {
            val near = pool.filter { abs(it.rating - rating) <= window && it.id !in seen }
            if (near.isNotEmpty()) return near[random.nextInt(near.size)]
        }
        return pool.randomOrNull(random)
    }

    /** Deterministic offline Daily Puzzle keyed by local epoch day. */
    fun dailyPuzzleForDay(epochDay: Long): OfflinePuzzle? {
        if (puzzles.isEmpty()) return null
        val midRange = puzzles.filter { it.rating in 1100..2100 }
        val pool = if (midRange.isNotEmpty()) midRange else puzzles
        val idx = ((epochDay * 2654435761L) ushr 16) % pool.size
        return pool[idx.toInt().coerceIn(0, pool.lastIndex)]
    }

    /** Builds a progressively harder sequence for Puzzle Rush. */
    fun rushSequence(count: Int = 50, random: Random = Random.Default): List<OfflinePuzzle> {
        if (puzzles.isEmpty()) return emptyList()
        val bands = listOf(400..850, 851..1200, 1201..1550, 1551..1950, 1951..2400, 2401..3300)
        val out = ArrayList<OfflinePuzzle>(count)
        val used = HashSet<String>()
        for (i in 0 until count) {
            val bandIdx = (i / 6).coerceAtMost(bands.lastIndex)
            val range = bands[bandIdx]
            val candidates = puzzles.filter { it.rating in range && it.id !in used }
            val picked =
                if (candidates.isNotEmpty()) {
                    candidates[random.nextInt(candidates.size)]
                } else {
                    puzzles[random.nextInt(puzzles.size)]
                }
            used.add(picked.id)
            out.add(picked)
        }
        return out
    }

    fun availableThemes(): List<Pair<String, String>> =
        listOf(
            "" to "All Themes",
            "mateIn1" to "Mate in 1",
            "mateIn2" to "Mate in 2",
            "mateIn3" to "Mate in 3",
            "fork" to "Fork",
            "pin" to "Pin",
            "skewer" to "Skewer",
            "sacrifice" to "Sacrifice",
            "discoveredAttack" to "Discovered Attack",
            "doubleCheck" to "Double Attack / Check",
            "defensiveMove" to "Defensive Tactics",
            "backRankMate" to "Back Rank Mate",
            "deflection" to "Deflection",
            "attraction" to "Attraction",
            "endgame" to "Endgame",
            "promotion" to "Promotion",
        )

    companion object {
        fun parse(text: String): PuzzleBook =
            PuzzleBook(
                text
                    .lineSequence()
                    .mapNotNull { line ->
                        val f = line.split('\t')
                        if (f.size < 4) return@mapNotNull null
                        runCatching {
                            OfflinePuzzle(
                                f[0],
                                f[1],
                                f[2].split(' ').filter { it.isNotBlank() }.map { Move.fromUci(it) },
                                f[3].toInt(),
                                f.getOrNull(4)?.split(' ')?.filter { it.isNotBlank() }.orEmpty(),
                            )
                        }.getOrNull()
                    }.toList(),
            )

        fun newRating(yours: Int, puzzle: Int, solved: Boolean, played: Int): Int {
            val expected = 1.0 / (1.0 + 10.0.pow((puzzle - yours) / 400.0))
            val k = if (played < 20) 48.0 else 24.0
            return (yours + k * ((if (solved) 1.0 else 0.0) - expected)).toInt().coerceIn(100, 3300)
        }

        fun title(themes: List<String>): String {
            val mate = themes.firstOrNull { it.startsWith("mateIn") }?.removePrefix("mateIn")
            if (mate != null) return "Mate in $mate"
            val names =
                linkedMapOf(
                    "fork" to "Fork",
                    "pin" to "Pin",
                    "skewer" to "Skewer",
                    "discoveredAttack" to "Discovered Attack",
                    "doubleCheck" to "Double Check",
                    "sacrifice" to "Sacrifice",
                    "deflection" to "Deflection",
                    "attraction" to "Attraction",
                    "hangingPiece" to "Hanging Piece",
                    "trappedPiece" to "Trapped Piece",
                    "promotion" to "Promotion",
                    "zugzwang" to "Zugzwang",
                    "quietMove" to "Quiet Move",
                    "defensiveMove" to "Defend",
                    "endgame" to "Endgame",
                    "crushing" to "Win Material",
                    "advantage" to "Seize Advantage",
                    "equality" to "Hold Equality",
                )
            return names.entries.firstOrNull { it.key in themes }?.value ?: "Find the Best Move"
        }
    }
}
