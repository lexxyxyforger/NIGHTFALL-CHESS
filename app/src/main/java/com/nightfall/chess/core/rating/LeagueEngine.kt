package com.nightfall.chess.core.rating

/**
 * 20-tier offline competitive ranked league progression:
 * Bronze III -> ... -> Grandmaster -> Legendary.
 * Sequential promotion/demotion strictly follows Elo thresholds without skipping.
 */
data class LeagueDef(
    val tier: Int,
    val id: String,
    val name: String,
    val minElo: Int,
    val emblem: String,
    val iconGlyph: String,
    val colorHex: Long,
    val description: String,
    val rewardXp: Int,
    val rewardCoins: Int,
)

data class LeagueProgress(
    val league: LeagueDef,
    val next: LeagueDef?,
    val currentElo: Int,
    val pointsIntoLeague: Int,
    val pointsToNext: Int,
    val progress: Float,
)

data class LeagueTransition(
    val from: LeagueDef,
    val to: LeagueDef,
    val promoted: Boolean,
    val eloAtEvent: Int,
    val category: TimeCategory,
)

object LeagueEngine {
    val leagues: List<LeagueDef> =
        listOf(
            LeagueDef(1, "bronze_3", "Bronze III", 0, "🥉", "♟", 0xFF9A5B32, "Entry division for rising competitors.", 0, 0),
            LeagueDef(2, "bronze_2", "Bronze II", 750, "🥉", "♟", 0xFFB06D3B, "Building solid piece safety and opening habits.", 40, 25),
            LeagueDef(3, "bronze_1", "Bronze I", 900, "🥉", "♟", 0xFFC77D44, "Ready to break into intermediate club play.", 60, 40),
            LeagueDef(4, "silver_3", "Silver III", 1025, "🥈", "♞", 0xFF94A3B8, "Spotting forks, pins, and basic endgames.", 90, 60),
            LeagueDef(5, "silver_2", "Silver II", 1150, "🥈", "♞", 0xFFCBD5E1, "Consistent tactical awareness across phases.", 120, 80),
            LeagueDef(6, "silver_1", "Silver I", 1275, "🥈", "♞", 0xFFE2E8F0, "Competing strongly near intermediate club strength.", 150, 100),
            LeagueDef(7, "gold_3", "Gold III", 1375, "🥇", "♝", 0xFFD97706, "Structured opening plans and sharp calculation.", 180, 120),
            LeagueDef(8, "gold_2", "Gold II", 1475, "🥇", "♝", 0xFFF59E0B, "Relentless tactical pressure in middlegames.", 220, 150),
            LeagueDef(9, "gold_1", "Gold I", 1575, "🥇", "♝", 0xFFFBBF24, "Top contender poised for Platinum.", 260, 180),
            LeagueDef(10, "platinum_3", "Platinum III", 1675, "💠", "♜", 0xFF0891B2, "Accurate positional squeeze and endgame precision.", 320, 220),
            LeagueDef(11, "platinum_2", "Platinum II", 1775, "💠", "♜", 0xFF06B6D4, "Punishing inaccuracies against calibrated engines.", 380, 260),
            LeagueDef(12, "platinum_1", "Platinum I", 1875, "💠", "♜", 0xFF22D3EE, "Refined calculation under serious clock pressure.", 450, 300),
            LeagueDef(13, "diamond_3", "Diamond III", 1975, "💎", "♛", 0xFF2563EB, "Expert-tier strategic execution.", 520, 360),
            LeagueDef(14, "diamond_2", "Diamond II", 2075, "💎", "♛", 0xFF3B82F6, "Cutting-edge opening preparation and resilience.", 600, 420),
            LeagueDef(15, "diamond_1", "Diamond I", 2175, "💎", "♛", 0xFF60A5FA, "At the gates of Master mastery.", 700, 500),
            LeagueDef(16, "master_3", "Master III", 2275, "⚜️", "♚", 0xFF7C3AED, "National Master caliber offline discipline.", 850, 600),
            LeagueDef(17, "master_2", "Master II", 2375, "⚜️", "♚", 0xFF8B5CF6, "Deep multi-move calculation and defensive craft.", 1000, 720),
            LeagueDef(18, "master_1", "Master I", 2475, "⚜️", "♚", 0xFFA855F7, "Dominating elite Stockfish sparring tests.", 1200, 850),
            LeagueDef(19, "grandmaster", "Grandmaster", 2600, "👑", "✦", 0xFFF43F5E, "Grandmaster pinnacle — elite local standing.", 1500, 1200),
            LeagueDef(20, "legendary", "Legendary", 2800, "🌟", "★", 0xFFFDE047, "The highest Nightfall Chess competitive honor.", 2000, 2000),
        )

    fun leagueFor(elo: Int): LeagueDef = leagues.lastOrNull { elo >= it.minElo } ?: leagues.first()

    fun byId(id: String): LeagueDef = leagues.firstOrNull { it.id == id } ?: leagues.first()

    fun progressFor(elo: Int): LeagueProgress {
        val current = leagueFor(elo)
        val idx = leagues.indexOf(current)
        val next = leagues.getOrNull(idx + 1)
        return if (next == null) {
            LeagueProgress(current, null, elo, (elo - current.minElo).coerceAtLeast(0), 0, 1f)
        } else {
            val span = (next.minElo - current.minElo).coerceAtLeast(1)
            val into = (elo - current.minElo).coerceIn(0, span)
            LeagueProgress(current, next, elo, into, span, (into.toFloat() / span).coerceIn(0f, 1f))
        }
    }

    fun transitionFor(
        oldElo: Int,
        newElo: Int,
        category: TimeCategory,
    ): LeagueTransition? {
        val from = leagueFor(oldElo)
        val to = leagueFor(newElo)
        if (from.id == to.id) return null
        return LeagueTransition(from = from, to = to, promoted = to.tier > from.tier, eloAtEvent = newElo, category = category)
    }

    fun ratingForCategory(profile: com.nightfall.chess.data.local.db.ProfileEntity?, category: TimeCategory): Int {
        if (profile == null) return 1200
        return when (category) {
            TimeCategory.BULLET -> profile.bulletRating
            TimeCategory.BLITZ -> profile.blitzRating
            TimeCategory.RAPID -> profile.rapidRating
            TimeCategory.CLASSICAL -> profile.classicalRating
            TimeCategory.PUZZLE -> profile.puzzleRating
            TimeCategory.TRAINING -> profile.trainingRating
            TimeCategory.VARIANT -> profile.variantRating
        }
    }
}
