package com.nightfall.chess.core.rating

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val xpReward: Int,
    val category: String,
    val defaultEmoji: String = "🏆",
)

data class PlayerStatsSnapshot(
    val totalGames: Int,
    val wins: Int,
    val puzzlesSolved: Int,
    val bestPuzzleStreak: Int,
    val bestRushScore: Int,
    val brilliantMoves: Int,
    val highestAccuracy: Double,
    val highestRating: Int,
    val openingsStudied: Int,
    val endgamesCompleted: Int,
    val reviewsCompleted: Int,
    val tournamentsWon: Int = 0,
    val dailyStreak: Int = 0,
    val animeWins: Int = 0,
)

object AchievementEngine {
    val catalog =
        listOf(
            AchievementDef("first_game", "First Nightfall", "Complete your first game in Nightfall Chess.", 50, "Play", "♟️"),
            AchievementDef("ten_games", "Seasoned Tactician", "Play 10 rated or AI games.", 120, "Play", "⚔️"),
            AchievementDef("fifty_games", "Iron Veteran", "Play 50 complete games.", 300, "Play", "🛡️"),
            AchievementDef("first_win", "Checkmate!", "Win your first game.", 75, "Play", "👑"),
            AchievementDef("anime_challenger", "Anime Rival Slain", "Defeat any Anime Collection opponent.", 140, "Play", "🏮"),
            AchievementDef("sharp_accuracy", "Precision Blade", "Finish a reviewed game with 85%+ accuracy.", 180, "Analysis", "🎯"),
            AchievementDef("gm_accuracy", "Grandmaster Touch", "Finish a reviewed game with 92%+ accuracy.", 350, "Analysis", "💎"),
            AchievementDef("first_brilliant", "Spark of Genius", "Play a Brilliant (!!) move.", 200, "Analysis", "✨"),
            AchievementDef("five_brilliants", "Visionary", "Play 5 Brilliant (!!) moves across your games.", 400, "Analysis", "🤯"),
            AchievementDef("first_review", "Post-Mortem", "Complete your first Stockfish Game Review.", 80, "Analysis", "🔍"),
            AchievementDef("puzzle_10", "Tactical Eye", "Solve 10 puzzles cleanly.", 100, "Puzzles", "🧩"),
            AchievementDef("puzzle_50", "Combination Master", "Solve 50 puzzles cleanly.", 250, "Puzzles", "⚡"),
            AchievementDef("streak_5", "Hot Hand", "Reach a 5-puzzle solve streak.", 150, "Puzzles", "🔥"),
            AchievementDef("rush_15", "Lightning Reflex", "Score 15+ in a Puzzle Rush run.", 250, "Puzzles", "🚀"),
            AchievementDef("rating_1500", "Club Contender", "Reach 1500 rating in any category.", 220, "Rating", "⭐"),
            AchievementDef("rating_1800", "Candidate Master", "Reach 1800 rating in any category.", 400, "Rating", "🥇"),
            AchievementDef("scholar", "Opening & Endgame Scholar", "Practice both opening lines and endgame drills.", 150, "Training", "📚"),
            AchievementDef("opening_specialist", "Opening Specialist", "Study at least 3 opening lines.", 160, "Training", "🗺️"),
            AchievementDef("endgame_expert", "Endgame Expert", "Complete at least 3 endgame drills.", 220, "Training", "♜"),
            AchievementDef("daily_training", "Dedicated Competitor", "Reach a 3-day local activity streak.", 175, "Training", "📅"),
            AchievementDef("tournament_champion", "Tournament Champion", "Finish 1st place in a completed local tournament.", 350, "Tournaments", "🏆"),
        )

    fun evaluateNewUnlocks(
        stats: PlayerStatsSnapshot,
        alreadyUnlocked: Set<String>,
    ): List<AchievementDef> {
        val met = HashSet<String>()
        if (stats.totalGames >= 1) met.add("first_game")
        if (stats.totalGames >= 10) met.add("ten_games")
        if (stats.totalGames >= 50) met.add("fifty_games")
        if (stats.wins >= 1) met.add("first_win")
        if (stats.animeWins >= 1) met.add("anime_challenger")
        if (stats.highestAccuracy >= 85.0) met.add("sharp_accuracy")
        if (stats.highestAccuracy >= 92.0) met.add("gm_accuracy")
        if (stats.brilliantMoves >= 1) met.add("first_brilliant")
        if (stats.brilliantMoves >= 5) met.add("five_brilliants")
        if (stats.reviewsCompleted >= 1) met.add("first_review")
        if (stats.puzzlesSolved >= 10) met.add("puzzle_10")
        if (stats.puzzlesSolved >= 50) met.add("puzzle_50")
        if (stats.bestPuzzleStreak >= 5) met.add("streak_5")
        if (stats.bestRushScore >= 15) met.add("rush_15")
        if (stats.highestRating >= 1500) met.add("rating_1500")
        if (stats.highestRating >= 1800) met.add("rating_1800")
        if (stats.openingsStudied >= 1 && stats.endgamesCompleted >= 1) met.add("scholar")
        if (stats.openingsStudied >= 3) met.add("opening_specialist")
        if (stats.endgamesCompleted >= 3) met.add("endgame_expert")
        if (stats.dailyStreak >= 3) met.add("daily_training")
        if (stats.tournamentsWon >= 1) met.add("tournament_champion")
        return catalog.filter { it.id in met && it.id !in alreadyUnlocked }
    }

    fun levelForXp(xp: Int): Int = (xp / 250) + 1

    fun levelProgress(xp: Int): Float = (xp % 250) / 250f

    fun rankTitle(level: Int): String =
        when {
            level >= 25 -> "Nightfall Grandmaster"
            level >= 15 -> "Obsidian Master"
            level >= 10 -> "Violet Tactician"
            level >= 5 -> "Twilight Strategist"
            level >= 2 -> "Dusk Challenger"
            else -> "Apprentice"
        }
}
