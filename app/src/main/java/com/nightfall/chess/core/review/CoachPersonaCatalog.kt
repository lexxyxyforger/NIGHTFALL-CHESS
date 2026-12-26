package com.nightfall.chess.core.review

data class CoachPersonaDef(
    val id: String,
    val name: String,
    val title: String,
    val focusTag: String,
    val glyph: String,
    val accentHex: Long,
    val greeting: String,
)

object CoachPersonaCatalog {
    val all: List<CoachPersonaDef> =
        listOf(
            CoachPersonaDef(
                id = "phantom_default",
                name = "Phantom Coach",
                title = "Balanced Tactical & Positional Analyst",
                focusTag = "Balanced",
                glyph = "♞",
                accentHex = 0xFF8B5CF6,
                greeting = "Evaluating concrete threats alongside candidate engine continuations.",
            ),
            CoachPersonaDef(
                id = "tactician_nyx",
                name = "Tactician Nyx",
                title = "Sharp Combinatorial & Fork Specialist",
                focusTag = "Tactics First",
                glyph = "⚡",
                accentHex = 0xFFEC4899,
                greeting = "Scanning forcing checks, double attacks, and undefended pieces first.",
            ),
            CoachPersonaDef(
                id = "endgame_sage",
                name = "Endgame Sage",
                title = "Conversion & Piece Safety Mentor",
                focusTag = "Precision",
                glyph = "♔",
                accentHex = 0xFF10B981,
                greeting = "Prioritizing loose piece defense, structure stability, and endgame technique.",
            ),
            CoachPersonaDef(
                id = "gambit_spark",
                name = "Gambit Spark",
                title = "Initiative & Activity Evangelist",
                focusTag = "Initiative",
                glyph = "🔥",
                accentHex = 0xFFF59E0B,
                greeting = "Highlighting active counterplay and daring attacking continuations.",
            ),
            CoachPersonaDef(
                id = "calm_mentor",
                name = "Calm Mentor",
                title = "Step-by-Step Foundation Guide",
                focusTag = "Beginner Friendly",
                glyph = "🛡️",
                accentHex = 0xFF38BDF8,
                greeting = "Focusing on simple piece safety checks and clear fundamental habits.",
            ),
        )

    fun byId(id: String): CoachPersonaDef = all.firstOrNull { it.id == id } ?: all.first()
}
