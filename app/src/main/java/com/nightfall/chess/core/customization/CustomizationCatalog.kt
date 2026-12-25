package com.nightfall.chess.core.customization

enum class CoordinateStyle(val label: String) {
    INSIDE("Inside Squares"),
    OUTSIDE("Board Frame"),
    NONE("Hidden"),
}

enum class LegalIndicatorStyle(val label: String) {
    DOTS("Classic Dots"),
    RINGS("Crisp Rings"),
    GLOW("Neon Glow"),
}

enum class VictoryAnimationStyle(val label: String) {
    VIOLET_BURST("Nightfall Burst"),
    CONFETTI("Champion Confetti"),
    CROWN("Royal Crown"),
    MINIMAL("Clean Banner"),
}

enum class ProfileLayoutMode(val label: String) {
    SHOWCASE("Showcase Card"),
    COMPACT("Compact Header"),
    ANALYTICAL("Stats-First"),
}

data class ProfileBackgroundDef(
    val id: String,
    val name: String,
    val startHex: Long,
    val endHex: Long,
    val patternLabel: String,
)

data class ProfileFrameDef(
    val id: String,
    val name: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val cornerGlyph: String,
)

data class ProfileBadgeDef(
    val id: String,
    val name: String,
    val emoji: String,
    val accentHex: Long,
)

data class AccentPresetDef(
    val id: String,
    val name: String,
    val primaryHex: Long,
    val secondaryHex: Long,
)

data class AnimePieceStyleDef(
    val id: String,
    val name: String,
    val category: String,
    val whiteTintHex: Long,
    val blackTintHex: Long,
    val auraHex: Long,
    val basePieceSetId: String,
    val badgeSymbol: String,
)

object CustomizationCatalog {
    val backgrounds =
        listOf(
            ProfileBackgroundDef("obsidian_gradient", "Obsidian Dusk", 0xFF151523, 0xFF281B47, "Gradient"),
            ProfileBackgroundDef("cyber_indigo", "Cyber Indigo", 0xFF0E172A, 0xFF1D4ED8, "Grid"),
            ProfileBackgroundDef("sakura_twilight", "Sakura Twilight", 0xFF2A1424, 0xFF831843, "Blossom"),
            ProfileBackgroundDef("emerald_sanctum", "Emerald Sanctum", 0xFF0B221D, 0xFF065F46, "Mist"),
            ProfileBackgroundDef("crimson_eclipse", "Crimson Eclipse", 0xFF260D12, 0xFF991B1B, "Flare"),
            ProfileBackgroundDef("clean_slate", "Clean Slate", 0xFF1E222E, 0xFF2D3345, "Minimal"),
        )

    val frames =
        listOf(
            ProfileFrameDef("obsidian_edge", "Obsidian Edge", 0xFF5B3FA6, 0xFF8B5CF6, "◆"),
            ProfileFrameDef("gold_crown", "Championship Gold", 0xFFF59E0B, 0xFFFDE047, "♔"),
            ProfileFrameDef("violet_halo", "Violet Halo", 0xFFA855F7, 0xFF22D3EE, "✦"),
            ProfileFrameDef("star_cipher", "Starlight Cipher", 0xFF38BDF8, 0xFF0EA5E9, "◈"),
            ProfileFrameDef("crimson_blade", "Crimson Flame", 0xFFEF4444, 0xFFF97316, "✴"),
            ProfileFrameDef("mythic_crest", "Mythic Crest", 0xFF10B981, 0xFFF59E0B, "❖"),
        )

    val badges =
        listOf(
            ProfileBadgeDef("initiate", "Nightfall Player", "♞", 0xFF8B5CF6),
            ProfileBadgeDef("tactician", "Sharp Tactician", "⚡", 0xFFF59E0B),
            ProfileBadgeDef("starlight_envoy", "Starlight Envoy", "🕶️", 0xFF38BDF8),
            ProfileBadgeDef("ember_champion", "Ember Champion", "🔥", 0xFFEF4444),
            ProfileBadgeDef("mythic_wanderer", "Mythic Wanderer", "🌀", 0xFFFB923C),
            ProfileBadgeDef("arcane_eye", "Arcane Eye", "✨", 0xFFA855F7),
            ProfileBadgeDef("endgame", "Endgame Hawk", "♜", 0xFF10B981),
            ProfileBadgeDef("board_scholar", "Board Scholar", "♟️", 0xFFCBD5E1),
        )

    val accents =
        listOf(
            AccentPresetDef("violet", "Electric Violet", 0xFF8B5CF6, 0xFFC4B5FD),
            AccentPresetDef("emerald", "Tournament Emerald", 0xFF10B981, 0xFF6EE7B7),
            AccentPresetDef("cyan", "Neon Cyan", 0xFF06B6D4, 0xFF67E8F9),
            AccentPresetDef("crimson", "Crimson Flame", 0xFFEF4444, 0xFFFCA5A5),
            AccentPresetDef("amber", "Royal Gold", 0xFFF59E0B, 0xFFFDE68A),
            AccentPresetDef("rose", "Sakura Rose", 0xFFEC4899, 0xFFF9A8D4),
        )

    /** Extensible anime-inspired piece appearance overlays that preserve silhouette legibility. */
    val animePieceThemes =
        listOf(
            AnimePieceStyleDef("none", "Standard Piece Palette", "Core", 0x00000000, 0x00000000, 0x00000000, "neo", ""),
            AnimePieceStyleDef("anime_starlight", "Starlight Vanguard", "Starlight", 0xFFF5F3FF, 0xFF1E1B4B, 0xFF8B5CF6, "chessnut", "✦"),
            AnimePieceStyleDef("anime_crimson", "Crimson Blades", "Crimson", 0xFFFFF7ED, 0xFF3B0A0A, 0xFFF97316, "merida", "⚔"),
            AnimePieceStyleDef("anime_crystal", "Crystal Dawn", "Crystal", 0xFFF0F9FF, 0xFF0C2340, 0xFF22D3EE, "spatial", "❖"),
            AnimePieceStyleDef("anime_mythic", "Mythic Echoes", "Mythic", 0xFFF7FEE7, 0xFF1A2E05, 0xFF84CC16, "warm", "♜"),
            AnimePieceStyleDef("anime_abyss", "Abyssal Ink", "Abyss", 0xFFF4F4F5, 0xFF09090B, 0xFFEF4444, "mono", "☽"),
            AnimePieceStyleDef("anime_solar", "Solar Ember", "Solar", 0xFFFFFBEB, 0xFF451A03, 0xFFF59E0B, "classic", "☀"),
        )

    fun backgroundById(id: String): ProfileBackgroundDef = backgrounds.firstOrNull { it.id == id } ?: backgrounds[0]
    fun frameById(id: String): ProfileFrameDef = frames.firstOrNull { it.id == id } ?: frames[0]
    fun badgeById(id: String): ProfileBadgeDef = badges.firstOrNull { it.id == id } ?: badges[0]
    fun accentByHex(hex: Long): AccentPresetDef = accents.firstOrNull { it.primaryHex == hex } ?: accents[0]
    fun animePieceThemeById(id: String): AnimePieceStyleDef = animePieceThemes.firstOrNull { it.id == id } ?: animePieceThemes[0]
}
