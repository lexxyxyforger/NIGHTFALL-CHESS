package com.nightfall.chess.core.customization

enum class EmojiCategory(val label: String) {
    REACTIONS("Reactions"),
    TACTICS("Tactics"),
    VICTORY("Victory"),
    ANIME("Anime Flair"),
    ACHIEVEMENTS("Badges"),
}

data class EmojiDef(
    val id: String,
    val glyph: String,
    val label: String,
    val category: EmojiCategory,
    val pulseHex: Long,
)

object EmojiCatalog {
    val all: List<EmojiDef> =
        listOf(
            // Reactions
            EmojiDef("gg", "🤝", "Good Game", EmojiCategory.REACTIONS, 0xFF10B981),
            EmojiDef("think", "🤔", "Deep Think", EmojiCategory.REACTIONS, 0xFF38BDF8),
            EmojiDef("sweat", "😅", "Close Call", EmojiCategory.REACTIONS, 0xFFF59E0B),
            EmojiDef("mind_blown", "🤯", "Tactic Shock", EmojiCategory.REACTIONS, 0xFFA855F7),
            EmojiDef("salute", "🫡", "Respect", EmojiCategory.REACTIONS, 0xFF60A5FA),
            EmojiDef("clap", "👏", "Well Played", EmojiCategory.REACTIONS, 0xFF34D399),
            // Tactics
            EmojiDef("bolt", "⚡", "Blitz Strike", EmojiCategory.TACTICS, 0xFFF59E0B),
            EmojiDef("brilliant", "💎", "Brilliant!!", EmojiCategory.TACTICS, 0xFF22D3EE),
            EmojiDef("target", "🎯", "Pinpoint", EmojiCategory.TACTICS, 0xFFEF4444),
            EmojiDef("fork", "🍴", "Royal Fork", EmojiCategory.TACTICS, 0xFF8B5CF6),
            EmojiDef("eye", "👁️", "See Ahead", EmojiCategory.TACTICS, 0xFFC084FC),
            EmojiDef("bomb", "💥", "Sacrifice", EmojiCategory.TACTICS, 0xFFF97316),
            // Victory
            EmojiDef("crown", "👑", "Checkmate King", EmojiCategory.VICTORY, 0xFFFDE047),
            EmojiDef("trophy", "🏆", "Champion", EmojiCategory.VICTORY, 0xFFF59E0B),
            EmojiDef("fire", "🔥", "On Fire", EmojiCategory.VICTORY, 0xFFEF4444),
            EmojiDef("rocket", "🚀", "Rating Boost", EmojiCategory.VICTORY, 0xFF38BDF8),
            EmojiDef("sparkles", "✨", "Clean Win", EmojiCategory.VICTORY, 0xFFA855F7),
            EmojiDef("shield", "🛡️", "Fortress", EmojiCategory.VICTORY, 0xFF10B981),
            // Anime Flair
            EmojiDef("lumen_bloom", "✦", "Lumen Bloom", EmojiCategory.ANIME, 0xFFF9A8D4),
            EmojiDef("crimson_ember", "🔥", "Crimson Ember", EmojiCategory.ANIME, 0xFFF97316),
            EmojiDef("astral_vortex", "🌀", "Astral Vortex", EmojiCategory.ANIME, 0xFF3B82F6),
            EmojiDef("blade_duel", "⚔️", "Blade Duel", EmojiCategory.ANIME, 0xFF10B981),
            EmojiDef("rune_tome", "📖", "Rune Tome", EmojiCategory.ANIME, 0xFFE5E7EB),
            EmojiDef("moon_petal", "🦋", "Moon Petal", EmojiCategory.ANIME, 0xFFC084FC),
            // Achievement / Section Badges
            EmojiDef("knight", "♞", "Nightfall", EmojiCategory.ACHIEVEMENTS, 0xFF8B5CF6),
            EmojiDef("rook", "♜", "Endgame", EmojiCategory.ACHIEVEMENTS, 0xFF10B981),
            EmojiDef("star", "⭐", "Milestone", EmojiCategory.ACHIEVEMENTS, 0xFFFDE047),
            EmojiDef("medal", "🥇", "First Place", EmojiCategory.ACHIEVEMENTS, 0xFFF59E0B),
        )

    fun byId(id: String): EmojiDef? = all.firstOrNull { it.id == id }

    fun parseCsvIds(csv: String): List<String> =
        csv.split(',').map { it.trim() }.filter { it.isNotBlank() }

    fun serializeCsv(ids: Collection<String>): String =
        ids.map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString(",")
}
