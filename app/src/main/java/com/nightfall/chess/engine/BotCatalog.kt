package com.nightfall.chess.engine

import com.nightfall.chess.core.rating.TimeCategory

enum class BotCategory(val label: String, val isAnime: Boolean) {
    NIGHTFALL_ORIGINALS("Nightfall Originals", false),
    PRO_STYLES("Style Specialists", false),
    ANIME_STARLIGHT("Starlight Vanguard", true),
    ANIME_CRIMSON("Crimson Blades", true),
    ANIME_MYTHOS("Mythic Echoes", true),
    CUSTOM_IMPORTS("Custom Bots", false),
}

enum class BotArchetype(val label: String) {
    BEGINNER("Beginner"),
    CASUAL("Casual"),
    DEFENSIVE("Defensive"),
    AGGRESSIVE("Aggressive"),
    TACTICAL("Tactical"),
    POSITIONAL("Positional"),
    OPENING_SPECIALIST("Opening Specialist"),
    ENDGAME_SPECIALIST("Endgame Specialist"),
    SPEED_PLAYER("Speed Player"),
    GAMBIT_PLAYER("Gambit Player"),
    MATERIAL_HUNTER("Material Hunter"),
    STRATEGIC("Strategic"),
    CALCULATING("Calculating"),
    TRICKY("Tricky"),
    ENDGAME_MASTER("Endgame Master"),
    TOURNAMENT_PLAYER("Tournament Player"),
    SACRIFICIAL_ATTACKER("Sacrificial Attacker"),
    UNIVERSAL("Universal Player"),
    EXPERT("Expert"),
    MASTER("Master"),
    GRANDMASTER("Grandmaster"),
    ELITE("Elite"),
}

data class NightfallBot(
    val id: String,
    val name: String,
    val title: String,
    val rating: Int,
    val skill: Int,
    val limitElo: Int?,
    val thinkMs: Int,
    val accentHex: Long,
    val tagline: String,
    val isMirror: Boolean = false,
    val isCustomDial: Boolean = false,
    val archetype: BotArchetype = BotArchetype.CASUAL,
    val personality: String = tagline,
    val preferredOpenings: List<String> = emptyList(),
    val playingStyle: String = "Balanced",
    val description: String = tagline,
    val responseMinMs: Int = 350,
    val responseMaxMs: Int = 1100,
    val riskTolerance: Float = 0.5f,
    val reactionFrequency: Float = 0.65f,
    val unlockRating: Int = 0,
    val category: BotCategory = BotCategory.NIGHTFALL_ORIGINALS,
    val animeSeries: String? = null,
    val badgeEmoji: String = "♞",
    val emblemTag: String = name.take(2).uppercase(),
    val introduction: String = tagline,
    val customAvatarUri: String? = null,
) {
    /** Visual response window aliases used by the live game cadence scheduler. */
    val minVisualDelayMs: Int get() = responseMinMs
    val maxVisualDelayMs: Int get() = responseMaxMs

    /** Coarse strength band for catalog filters and bot profile cards. */
    val ratingBand: String get() = when {
        rating < 800 -> "Beginner"
        rating < 1200 -> "Novice"
        rating < 1600 -> "Intermediate"
        rating < 2000 -> "Advanced"
        rating < 2400 -> "Expert"
        rating < 2800 -> "Master"
        else -> "Elite"
    }
}

object BotCatalog {
    val originalBots: List<NightfallBot> =
        listOf(
            NightfallBot(
                id = "wisp", name = "Wisp", title = "Novice", rating = 350,
                skill = 0, limitElo = null, thinkMs = 80, accentHex = 0xFF34D399,
                tagline = "Just learning piece values and simple mates.",
                archetype = BotArchetype.BEGINNER,
                personality = "Curious and forgiving",
                preferredOpenings = listOf("Italian Game"),
                playingStyle = "Loose and friendly",
                description = "Wisp is the gentlest introduction to NIGHTFALL. It hangs pieces occasionally and rarely spots deep tactics, but it will still punish a careless king.",
                responseMinMs = 300, responseMaxMs = 800, unlockRating = 0,
            ),
            NightfallBot(
                id = "drift", name = "Drift", title = "Beginner", rating = 450,
                skill = 1, limitElo = null, thinkMs = 100, accentHex = 0xFF4ADE80,
                tagline = "Plays natural moves and simple attacks.",
                archetype = BotArchetype.BEGINNER,
                personality = "Calm and patient",
                preferredOpenings = listOf("London System"),
                playingStyle = "Simple development",
                description = "Drift develops pieces, castles early and waits for mistakes. Perfect for practicing basic opening principles.",
                responseMinMs = 350, responseMaxMs = 900, unlockRating = 0,
            ),
            NightfallBot(
                id = "pebble", name = "Pebble", title = "Casual", rating = 550,
                skill = 2, limitElo = null, thinkMs = 110, accentHex = 0xFF38BDF8,
                tagline = "Solid casual play with the odd tactical lapse.",
                archetype = BotArchetype.CASUAL,
                personality = "Friendly club-goer",
                preferredOpenings = listOf("Italian Game", "Scotch Game"),
                playingStyle = "Classical",
                description = "Pebble knows how to trade pieces and push passed pawns, but can be tricked in sharp positions.",
                responseMinMs = 400, responseMaxMs = 1000, unlockRating = 0,
            ),
            NightfallBot(
                id = "ember", name = "Ember", title = "Casual", rating = 650,
                skill = 3, limitElo = null, thinkMs = 150, accentHex = 0xFF38BDF8,
                tagline = "Plays active openings, occasionally misses tactics.",
                archetype = BotArchetype.CASUAL,
                personality = "Eager attacker",
                preferredOpenings = listOf("King's Gambit", "Italian Game"),
                playingStyle = "Active",
                description = "Ember likes open lines and early attacks. Defend accurately and the weaknesses will show.",
                responseMinMs = 420, responseMaxMs = 1050, unlockRating = 0,
            ),
            NightfallBot(
                id = "gambit", name = "Gambit", title = "Gambiteer", rating = 750,
                skill = 4, limitElo = null, thinkMs = 180, accentHex = 0xFFF59E0B,
                tagline = "Offers pawns for rapid development.",
                archetype = BotArchetype.GAMBIT_PLAYER,
                personality = "Reckless romantic",
                preferredOpenings = listOf("Danish Gambit", "Evans Gambit", "Smith-Morra"),
                playingStyle = "Sacrificial attack",
                description = "Gambit happily gives material for initiative and open files. Find the refutation and convert.",
                responseMinMs = 420, responseMaxMs = 1100, unlockRating = 0,
            ),
            NightfallBot(
                id = "vesper", name = "Vesper", title = "Defender", rating = 850,
                skill = 5, limitElo = null, thinkMs = 220, accentHex = 0xFFA855F7,
                tagline = "Solid fundamentals and stubborn defense.",
                archetype = BotArchetype.DEFENSIVE,
                personality = "Patient wall",
                preferredOpenings = listOf("Caro-Kann", "Queen's Gambit Declined"),
                playingStyle = "Defensive",
                description = "Vesper avoids weaknesses and waits for overextension. You will need patient build-up to break through.",
                responseMinMs = 450, responseMaxMs = 1150, unlockRating = 0,
            ),
            NightfallBot(
                id = "sentinel", name = "Sentinel", title = "Guardian", rating = 950,
                skill = 6, limitElo = null, thinkMs = 260, accentHex = 0xFF14B8A6,
                tagline = "Fortress first, counterattack second.",
                archetype = BotArchetype.DEFENSIVE,
                personality = "Disciplined",
                preferredOpenings = listOf("Berlin Defense", "Slav Defense"),
                playingStyle = "Defensive counterplay",
                description = "Sentinel trades into safe structures and punishes reckless sacrifices.",
                responseMinMs = 480, responseMaxMs = 1200, unlockRating = 0,
            ),
            NightfallBot(
                id = "vanguard", name = "Vanguard", title = "Charger", rating = 1050,
                skill = 7, limitElo = null, thinkMs = 280, accentHex = 0xFFEF4444,
                tagline = "Forward, always forward.",
                archetype = BotArchetype.AGGRESSIVE,
                personality = "Bold",
                preferredOpenings = listOf("Vienna Game", "King's Indian"),
                playingStyle = "Aggressive",
                description = "Vanguard launches pawn storms and piece sacs early. Keep your king safe and strike back.",
                responseMinMs = 500, responseMaxMs = 1250, unlockRating = 0,
            ),
            NightfallBot(
                id = "thorn", name = "Thorn", title = "Hunter", rating = 1150,
                skill = 8, limitElo = null, thinkMs = 320, accentHex = 0xFFFB923C,
                tagline = "Sniffs out loose pieces and trinkets.",
                archetype = BotArchetype.MATERIAL_HUNTER,
                personality = "Greedy pragmatist",
                preferredOpenings = listOf("Four Knights", "Petroff"),
                playingStyle = "Materialistic",
                description = "Thorn grabs every pawn that is not bolted down. Use this to lure it into tactical traps.",
                responseMinMs = 520, responseMaxMs = 1300, unlockRating = 0,
            ),
            NightfallBot(
                id = "quill", name = "Quill", title = "Scholar", rating = 1250,
                skill = 9, limitElo = null, thinkMs = 360, accentHex = 0xFF818CF8,
                tagline = "Harmonious pieces and quiet improvements.",
                archetype = BotArchetype.POSITIONAL,
                personality = "Composed",
                preferredOpenings = listOf("Ruy Lopez", "Queen's Gambit"),
                playingStyle = "Positional",
                description = "Quill prefers small edges over fireworks, improving every piece before acting.",
                responseMinMs = 550, responseMaxMs = 1350, unlockRating = 0,
            ),
            NightfallBot(
                id = "phantom", name = "Phantom", title = "Tactician", rating = 1350,
                skill = 12, limitElo = 1350, thinkMs = 420, accentHex = 0xFF8B5CF6,
                tagline = "Sharp tactical vision with relentless counterplay.",
                archetype = BotArchetype.TACTICAL,
                personality = "Energetic",
                preferredOpenings = listOf("Sicilian Najdorf", "King's Indian"),
                playingStyle = "Tactical",
                description = "Phantom thrives in unbalanced positions and calculates short forcing lines well.",
                responseMinMs = 580, responseMaxMs = 1400, unlockRating = 1100,
            ),
            NightfallBot(
                id = "warlock", name = "Warlock", title = "Trickster", rating = 1450,
                skill = 13, limitElo = 1450, thinkMs = 450, accentHex = 0xFFC084FC,
                tagline = "Sets sneaky traps and unexpected sacrifices.",
                archetype = BotArchetype.TRICKY,
                personality = "Mischievous",
                preferredOpenings = listOf("Budapest Gambit", "Englund Gambit"),
                playingStyle = "Tricky",
                description = "Warlock loves offbeat gambits and poisoned pawns. Stay principled and avoid greed.",
                responseMinMs = 600, responseMaxMs = 1450, unlockRating = 1200,
            ),
            NightfallBot(
                id = "bramble", name = "Bramble", title = "Strategist", rating = 1550,
                skill = 14, limitElo = 1550, thinkMs = 480, accentHex = 0xFF84CC16,
                tagline = "Long-term plans and slow squeezes.",
                archetype = BotArchetype.STRATEGIC,
                personality = "Methodical",
                preferredOpenings = listOf("Catalan", "Nimzo-Indian"),
                playingStyle = "Strategic",
                description = "Bramble rarely rushes. It builds a bind and converts small advantages methodically.",
                responseMinMs = 620, responseMaxMs = 1500, unlockRating = 1300,
            ),
            NightfallBot(
                id = "mirage", name = "Mirage", title = "Illusionist", rating = 1650,
                skill = 15, limitElo = 1650, thinkMs = 520, accentHex = 0xFFF472B6,
                tagline = "Quiet moves that hide venom.",
                archetype = BotArchetype.TRICKY,
                personality = "Cryptic",
                preferredOpenings = listOf("English Opening", "Pirc Defense"),
                playingStyle = "Tricky positional",
                description = "Mirage excels at unexpected reversals and zwischenzugs. Always check forcing replies.",
                responseMinMs = 650, responseMaxMs = 1550, unlockRating = 1400,
            ),
            NightfallBot(
                id = "cinder", name = "Cinder", title = "Raider", rating = 1750,
                skill = 16, limitElo = 1750, thinkMs = 560, accentHex = 0xFFF97316,
                tagline = "Open files, open king, no mercy.",
                archetype = BotArchetype.AGGRESSIVE,
                personality = "Fierce",
                preferredOpenings = listOf("Sicilian Dragon", "Giuoco Piano"),
                playingStyle = "Aggressive",
                description = "Cinder throws everything at your king. Accurate defense will leave it overextended.",
                responseMinMs = 680, responseMaxMs = 1600, unlockRating = 1500,
            ),
            NightfallBot(
                id = "forge", name = "Forge", title = "Opening Specialist", rating = 1850,
                skill = 17, limitElo = 1850, thinkMs = 600, accentHex = 0xFFEAB308,
                tagline = "Book lines sharpened to a point.",
                archetype = BotArchetype.OPENING_SPECIALIST,
                personality = "Prepared",
                preferredOpenings = listOf("Ruy Lopez", "Sicilian Najdorf", "Grunfeld"),
                playingStyle = "Theoretical",
                description = "Forge follows main-line theory deep and punishes inaccuracies in the opening.",
                responseMinMs = 700, responseMaxMs = 1650, unlockRating = 1600,
            ),
            NightfallBot(
                id = "ronin", name = "Ronin", title = "Calculator", rating = 1950,
                skill = 18, limitElo = 1950, thinkMs = 650, accentHex = 0xFF06B6D4,
                tagline = "Sees three moves ahead, always.",
                archetype = BotArchetype.CALCULATING,
                personality = "Focused",
                preferredOpenings = listOf("Queen's Gambit", "Slav Defense"),
                playingStyle = "Calculating",
                description = "Ronin loves forcing variations and precise endgame technique.",
                responseMinMs = 720, responseMaxMs = 1700, unlockRating = 1700,
            ),
            NightfallBot(
                id = "tempest", name = "Tempest", title = "Storm", rating = 2050,
                skill = 19, limitElo = 2050, thinkMs = 700, accentHex = 0xFF3B82F6,
                tagline = "Relentless initiative from move one.",
                archetype = BotArchetype.AGGRESSIVE,
                personality = "Dynamic",
                preferredOpenings = listOf("King's Indian", "Sicilian Sveshnikov"),
                playingStyle = "Dynamic",
                description = "Tempest generates threats on every move, forcing you to find only moves.",
                responseMinMs = 740, responseMaxMs = 1750, unlockRating = 1800,
            ),
            NightfallBot(
                id = "umbra", name = "Umbra", title = "Endgame Specialist", rating = 2150,
                skill = 20, limitElo = 2150, thinkMs = 760, accentHex = 0xFFEC4899,
                tagline = "Positional squeeze meets endgame precision.",
                archetype = BotArchetype.ENDGAME_SPECIALIST,
                personality = "Cold technician",
                preferredOpenings = listOf("Queen's Gambit Declined", "Caro-Kann"),
                playingStyle = "Endgame technique",
                description = "Umbra happily trades into technical endings and squeezes every tempo.",
                responseMinMs = 760, responseMaxMs = 1800, unlockRating = 1900,
            ),
            NightfallBot(
                id = "quartz", name = "Quartz", title = "Positional Master", rating = 2250,
                skill = 20, limitElo = 2250, thinkMs = 800, accentHex = 0xFFA78BFA,
                tagline = "Every piece on its ideal square.",
                archetype = BotArchetype.POSITIONAL,
                personality = "Refined",
                preferredOpenings = listOf("Catalan", "Queen's Indian"),
                playingStyle = "Positional",
                description = "Quartz outplays opponents structurally without offering tactical chances.",
                responseMinMs = 780, responseMaxMs = 1850, unlockRating = 2000,
            ),
            NightfallBot(
                id = "nocturne", name = "Nocturne", title = "Tactical Assassin", rating = 2350,
                skill = 20, limitElo = 2350, thinkMs = 840, accentHex = 0xFF6366F1,
                tagline = "One loose piece is all it needs.",
                archetype = BotArchetype.TACTICAL,
                personality = "Merciless",
                preferredOpenings = listOf("Sicilian Najdorf", "King's Indian"),
                playingStyle = "Tactical",
                description = "Nocturne punishes the slightest tactical slip with decisive combinations.",
                responseMinMs = 800, responseMaxMs = 1900, unlockRating = 2100,
            ),
            NightfallBot(
                id = "eclipse", name = "Eclipse", title = "Master", rating = 2450,
                skill = 20, limitElo = 2450, thinkMs = 880, accentHex = 0xFFF59E0B,
                tagline = "Master-tier calculation with razor-sharp defense.",
                archetype = BotArchetype.MASTER,
                personality = "Steely",
                preferredOpenings = listOf("Grunfeld", "Ruy Lopez"),
                playingStyle = "All-round master",
                description = "Eclipse combines opening preparation with world-class tactics and stubborn defense.",
                responseMinMs = 820, responseMaxMs = 1950, unlockRating = 2200,
            ),
            NightfallBot(
                id = "sable", name = "Sable", title = "Tournament Player", rating = 2550,
                skill = 20, limitElo = 2550, thinkMs = 920, accentHex = 0xFF94A3B8,
                tagline = "Tournament-tested and practical.",
                archetype = BotArchetype.TOURNAMENT_PLAYER,
                personality = "Practical",
                preferredOpenings = listOf("Ruy Lopez", "Nimzo-Indian"),
                playingStyle = "Tournament all-rounder",
                description = "Sable plays for practical problems, choosing moves that are hard to meet over the board.",
                responseMinMs = 840, responseMaxMs = 2000, unlockRating = 2300,
            ),
            NightfallBot(
                id = "sovereign", name = "Sovereign", title = "Grandmaster", rating = 2650,
                skill = 20, limitElo = 2650, thinkMs = 980, accentHex = 0xFF22D3EE,
                tagline = "Grandmaster strength. Zero room for inaccuracy.",
                archetype = BotArchetype.GRANDMASTER,
                personality = "Regal",
                preferredOpenings = listOf("Sicilian Najdorf", "Queen's Gambit"),
                playingStyle = "Grandmaster",
                description = "Sovereign punishes tiny inaccuracies and converts with flawless technique.",
                responseMinMs = 880, responseMaxMs = 2100, unlockRating = 2400,
            ),
            NightfallBot(
                id = "oracle", name = "Oracle", title = "Endgame Master", rating = 2750,
                skill = 20, limitElo = 2750, thinkMs = 1040, accentHex = 0xFFE879F9,
                tagline = "Sees the endgame from the opening.",
                archetype = BotArchetype.ENDGAME_MASTER,
                personality = "Far-sighted",
                preferredOpenings = listOf("Endgame openings", "Ruy Lopez"),
                playingStyle = "Endgame mastery",
                description = "Oracle steers toward positions where its flawless technique grinds you down.",
                responseMinMs = 900, responseMaxMs = 2150, unlockRating = 2500,
            ),
            NightfallBot(
                id = "abyss", name = "Abyss", title = "Expert", rating = 2850,
                skill = 20, limitElo = 2850, thinkMs = 1100, accentHex = 0xFF7C3AED,
                tagline = "Deep calculation from the dark.",
                archetype = BotArchetype.EXPERT,
                personality = "Profound",
                preferredOpenings = listOf("Sicilian", "King's Indian"),
                playingStyle = "Expert",
                description = "Abyss calculates deeply and finds resources in the most cramped positions.",
                responseMinMs = 920, responseMaxMs = 2200, unlockRating = 2600,
            ),
            NightfallBot(
                id = "zenith", name = "Zenith", title = "Master", rating = 2950,
                skill = 20, limitElo = 2950, thinkMs = 1160, accentHex = 0xFFFBBF24,
                tagline = "Peak practical strength.",
                archetype = BotArchetype.MASTER,
                personality = "Composed",
                preferredOpenings = listOf("Ruy Lopez", "Sicilian"),
                playingStyle = "Master",
                description = "Zenith punishes nearly every mistake and defends with precision.",
                responseMinMs = 940, responseMaxMs = 2250, unlockRating = 2700,
            ),
            NightfallBot(
                id = "valkyrie", name = "Valkyrie", title = "Grandmaster", rating = 3050,
                skill = 20, limitElo = 3050, thinkMs = 1220, accentHex = 0xFFF87171,
                tagline = "Relentless grandmaster force.",
                archetype = BotArchetype.GRANDMASTER,
                personality = "Fearless",
                preferredOpenings = listOf("Sicilian Najdorf", "King's Indian"),
                playingStyle = "Grandmaster tactical",
                description = "Valkyrie attacks with grandmaster precision and never lets go of the initiative.",
                responseMinMs = 960, responseMaxMs = 2300, unlockRating = 2800,
            ),
            NightfallBot(
                id = "obsidian", name = "Obsidian", title = "Elite", rating = 3120,
                skill = 20, limitElo = 3120, thinkMs = 1280, accentHex = 0xFF0EA5E9,
                tagline = "Elite engine-calibrated strength.",
                archetype = BotArchetype.ELITE,
                personality = "Unshakeable",
                preferredOpenings = listOf("Sicilian", "Grunfeld"),
                playingStyle = "Elite",
                description = "Obsidian is calibrated for elite players. Every inaccuracy is punished.",
                responseMinMs = 980, responseMaxMs = 2350, unlockRating = 2900,
            ),
            NightfallBot(
                id = "halcyon", name = "Halcyon", title = "Elite", rating = 3170,
                skill = 20, limitElo = 3170, thinkMs = 1320, accentHex = 0xFF34D399,
                tagline = "Near-perfect positional and tactical play.",
                archetype = BotArchetype.ELITE,
                personality = "Serene",
                preferredOpenings = listOf("Queen's Gambit", "Ruy Lopez"),
                playingStyle = "Elite positional",
                description = "Halcyon blends elite positional understanding with relentless calculation.",
                responseMinMs = 1000, responseMaxMs = 2400, unlockRating = 3000,
            ),
            NightfallBot(
                id = "stockfish_max", name = "Stockfish 17.1", title = "Unleashed", rating = 3200,
                skill = 20, limitElo = null, thinkMs = 1400, accentHex = 0xFFC084FC,
                tagline = "Unrestricted Stockfish engine at maximum strength.",
                archetype = BotArchetype.ELITE,
                personality = "Pure engine",
                preferredOpenings = listOf("Any"),
                playingStyle = "Full engine strength",
                description = "The unrestricted local Stockfish 17.1 engine. No rating limit, no mercy, no internet required.",
                responseMinMs = 1050, responseMaxMs = 2500, unlockRating = 3100,
            ),
        )

    val proStyleBots: List<NightfallBot> =
        listOf(
            NightfallBot(
                id = "pro_blitz_flash", name = "Renzo Blitz", title = "Style Specialist · Speed", rating = 2450,
                skill = 20, limitElo = 2450, thinkMs = 550, accentHex = 0xFF38BDF8,
                tagline = "Instant intuition and relentless time-trouble tactics.",
                archetype = BotArchetype.SPEED_PLAYER,
                personality = "Rapid-fire speed specialist inspired by intuitive blitz play",
                preferredOpenings = listOf("King's Indian Attack", "Accelerated Dragon"),
                playingStyle = "Fast practical pressure",
                description = "Plays incisive tactical shots rapidly to test defenders under clock pressure. Local rating estimate.",
                responseMinMs = 180, responseMaxMs = 520, riskTolerance = 0.72f, reactionFrequency = 0.8f,
                unlockRating = 1500, category = BotCategory.PRO_STYLES, badgeEmoji = "⚡", emblemTag = "KB",
                introduction = "Keep up with the clock if you can!",
            ),
            NightfallBot(
                id = "pro_endgame_nord", name = "Bjorn Fjeld", title = "Style Specialist · Positional", rating = 2680,
                skill = 20, limitElo = 2680, thinkMs = 950, accentHex = 0xFF818CF8,
                tagline = "Clinical endgame squeeze from seemingly equal positions.",
                archetype = BotArchetype.ENDGAME_MASTER,
                personality = "Patient positional grinder who never settles for an easy draw",
                preferredOpenings = listOf("Ruy Lopez Berlin", "English Opening"),
                playingStyle = "Endgame pressure & micro-edges",
                description = "Excels at converting 0.3 pawn structural edges into decisive endgame victories. Local rating estimate.",
                responseMinMs = 650, responseMaxMs = 1450, riskTolerance = 0.35f, reactionFrequency = 0.55f,
                unlockRating = 1700, category = BotCategory.PRO_STYLES, badgeEmoji = "♟️", emblemTag = "SF",
                introduction = "Every pawn weakness matters in move forty.",
            ),
            NightfallBot(
                id = "pro_fire_tal", name = "Miro Spark", title = "Style Specialist · Sacrifice", rating = 2520,
                skill = 20, limitElo = 2520, thinkMs = 820, accentHex = 0xFFF97316,
                tagline = "Romantic king hunts and speculative piece sacrifices.",
                archetype = BotArchetype.SACRIFICIAL_ATTACKER,
                personality = "Fearless tactician who trades safety for dazzling complications",
                preferredOpenings = listOf("King's Gambit", "Sicilian Najdorf"),
                playingStyle = "Sacrificial king attack",
                description = "Constantly looks to open files toward your king at the cost of a pawn or exchange. Local rating estimate.",
                responseMinMs = 420, responseMaxMs = 1150, riskTolerance = 0.92f, reactionFrequency = 0.85f,
                unlockRating = 1600, category = BotCategory.PRO_STYLES, badgeEmoji = "🔥", emblemTag = "MS",
                introduction = "Into the complications we go!",
            ),
            NightfallBot(
                id = "pro_boa_python", name = "Alden Vane", title = "Style Specialist · Prophylaxis", rating = 2560,
                skill = 20, limitElo = 2560, thinkMs = 880, accentHex = 0xFF14B8A6,
                tagline = "Suffocating prophylaxis that neutralizes counterplay.",
                archetype = BotArchetype.POSITIONAL,
                personality = "Cool, methodical strategist focused on stopping your plans first",
                preferredOpenings = listOf("Queen's Gambit Declined", "Caro-Kann"),
                playingStyle = "Boa-constrictor restriction",
                description = "Slowly improves every piece while locking down every tactical break on the board.",
                responseMinMs = 600, responseMaxMs = 1350, riskTolerance = 0.25f, reactionFrequency = 0.5f,
                unlockRating = 1600, category = BotCategory.PRO_STYLES, badgeEmoji = "🛡️", emblemTag = "AV",
                introduction = "Let us restrain that bishop before attacking.",
            ),
            NightfallBot(
                id = "pro_dynamic_volcano", name = "Galen Tempest", title = "Style Specialist · Dynamic", rating = 2740,
                skill = 20, limitElo = 2740, thinkMs = 1020, accentHex = 0xFFEF4444,
                tagline = "Explosive opening preparation and central domination.",
                archetype = BotArchetype.AGGRESSIVE,
                personality = "Intense dynamic competitor fighting for every tempo",
                preferredOpenings = listOf("Sicilian Scheveningen", "Grunfeld Defense"),
                playingStyle = "High-energy initiative",
                description = "Seizes central space early and converts piece activity into ferocious middlegame blows.",
                responseMinMs = 580, responseMaxMs = 1400, riskTolerance = 0.78f, reactionFrequency = 0.75f,
                unlockRating = 1800, category = BotCategory.PRO_STYLES, badgeEmoji = "🌋", emblemTag = "GT",
                introduction = "Every move is a fight for the initiative!",
            ),
            NightfallBot(
                id = "pro_universal_edge", name = "Vance Horizon", title = "Style Specialist · Universal", rating = 2640,
                skill = 20, limitElo = 2640, thinkMs = 860, accentHex = 0xFF06B6D4,
                tagline = "Razor-sharp versatility in both quiet and wild positions.",
                archetype = BotArchetype.UNIVERSAL,
                personality = "Adaptive fast-calculating all-rounder",
                preferredOpenings = listOf("Ruy Lopez", "Semi-Slav"),
                playingStyle = "Universal mastery",
                description = "Equally deadly in razor-sharp tactical melees and subtle technical endgames.",
                responseMinMs = 450, responseMaxMs = 1100, riskTolerance = 0.55f, reactionFrequency = 0.65f,
                unlockRating = 1700, category = BotCategory.PRO_STYLES, badgeEmoji = "🧭", emblemTag = "VH",
                introduction = "Sharp structure or calm endgame—your call.",
            ),
            NightfallBot(
                id = "pro_theory_monolith", name = "Lena Doctrine", title = "Style Specialist · Opening", rating = 2380,
                skill = 19, limitElo = 2380, thinkMs = 740, accentHex = 0xFFA78BFA,
                tagline = "Deep opening theory and razor-sharp novelties.",
                archetype = BotArchetype.OPENING_SPECIALIST,
                personality = "Book-sharp opening specialist testing critical theoretical lines",
                preferredOpenings = listOf("Catalan", "Scotch Gambit"),
                playingStyle = "Theoretical precision",
                description = "Navigates the first 15 moves with crystal clarity before steering into favorable endgames.",
                responseMinMs = 360, responseMaxMs = 950, riskTolerance = 0.48f, reactionFrequency = 0.6f,
                unlockRating = 1400, category = BotCategory.PRO_STYLES, badgeEmoji = "📖", emblemTag = "ED",
                introduction = "Test your opening preparation right from move one.",
            ),
            NightfallBot(
                id = "pro_tactic_prism", name = "Mateo Prism", title = "Style Specialist · Calculation", rating = 2490,
                skill = 20, limitElo = 2490, thinkMs = 850, accentHex = 0xFFF59E0B,
                tagline = "Deep concrete move-order calculation and geometric motifs.",
                archetype = BotArchetype.CALCULATING,
                personality = "Laser-focused tactician hunting pins, skewers, and overloaded defenders",
                preferredOpenings = listOf("Vienna Gambit", "Benoni"),
                playingStyle = "Concrete tactical calculation",
                description = "Finds tactical refutations to seemingly natural developing moves.",
                responseMinMs = 520, responseMaxMs = 1280, riskTolerance = 0.65f, reactionFrequency = 0.7f,
                unlockRating = 1550, category = BotCategory.PRO_STYLES, badgeEmoji = "🎯", emblemTag = "MP",
                introduction = "Let us check whether every defender is really safe.",
            ),
            NightfallBot(
                id = "pro_fortress_warden", name = "Tarek Citadel", title = "Style Specialist · Fortress", rating = 2420,
                skill = 19, limitElo = 2420, thinkMs = 800, accentHex = 0xFF10B981,
                tagline = "Iron defensive exchange sacrifices and impenetrable setups.",
                archetype = BotArchetype.DEFENSIVE,
                personality = "Steadfast defender who welcomes overextended attacks and counters calmly",
                preferredOpenings = listOf("French Winawer", "Petroff Defense"),
                playingStyle = "Dynamic defense & counterpunch",
                description = "Absorbs heavy kingside storms and flips the script when attackers overreach.",
                responseMinMs = 550, responseMaxMs = 1250, riskTolerance = 0.28f, reactionFrequency = 0.55f,
                unlockRating = 1450, category = BotCategory.PRO_STYLES, badgeEmoji = "🏰", emblemTag = "TC",
                introduction = "Attack if you dare—every square behind the pawns is guarded.",
            ),
            NightfallBot(
                id = "pro_gambit_fox", name = "Clara Trickster", title = "Style Specialist · Gambit", rating = 2120,
                skill = 16, limitElo = 2120, thinkMs = 640, accentHex = 0xFFEC4899,
                tagline = "Sharp gambits, cheeky traps, and double-edged sidelines.",
                archetype = BotArchetype.GAMBIT_PLAYER,
                personality = "Playful, daring club-crusher who loves tricky sidelines",
                preferredOpenings = listOf("Stafford Gambit", "Evans Gambit"),
                playingStyle = "Tricky gambit fireworks",
                description = "Tests opening discipline with provocative flank pawns and fast piece activity.",
                responseMinMs = 340, responseMaxMs = 920, riskTolerance = 0.85f, reactionFrequency = 0.9f,
                unlockRating = 1200, category = BotCategory.PRO_STYLES, badgeEmoji = "🦊", emblemTag = "CT",
                introduction = "Sure you want to grab that free pawn?",
            ),
        )

    private val importedBots = mutableListOf<NightfallBot>()

    val bots: List<NightfallBot>
        get() = originalBots + proStyleBots + AnimeBotPack.all + importedBots

    fun botById(id: String): NightfallBot {
        bots.firstOrNull { it.id == id }?.let { return it }
        val boss = com.nightfall.chess.core.events.PhantomEventsCatalog.events
            .flatMap { it.bossPhases }
            .firstOrNull { it.botId == id }
        if (boss != null) {
            return customBot(boss.rating).copy(
                id = boss.botId,
                name = boss.bossName,
                title = boss.title,
                archetype = BotArchetype.AGGRESSIVE,
                accentHex = 0xFFFB923CL,
                badgeEmoji = "🐉",
                tagline = "Dragon's Gambit Phase ${boss.stage} Boss Guardian",
                description = "Seasonal raid boss guardian calibrated to ${boss.rating} Elo.",
            )
        }
        return bots[2]
    }

    fun botsByCategory(category: BotCategory): List<NightfallBot> =
        bots.filter { it.category == category }

    fun importLocalBots(list: List<NightfallBot>) {
        importedBots.clear()
        importedBots.addAll(list)
    }

    fun applyAvatarOverride(bot: NightfallBot, overrides: Map<String, String>): NightfallBot {
        val custom = overrides[bot.id]?.takeIf { it.isNotBlank() } ?: return bot
        return bot.copy(customAvatarUri = custom)
    }

    fun parseImportedBotsJson(jsonText: String): List<NightfallBot> {
        if (jsonText.isBlank()) return emptyList()
        val objRegex = Regex("""\{([^}]*)\}""")
        val strFieldRegex = Regex(""""([^"]+)"\s*:\s*"((?:[^"\\]|\\.)*)"""")
        val intFieldRegex = Regex(""""([^"]+)"\s*:\s*(\d+)""")
        return objRegex.findAll(jsonText).mapIndexedNotNull { i, match ->
            val body = match.groupValues[1]
            val strings = HashMap<String, String>()
            strFieldRegex.findAll(body).forEach { m ->
                strings[m.groupValues[1]] = m.groupValues[2].replace("\\\"", "\"")
            }
            val ints = HashMap<String, Int>()
            intFieldRegex.findAll(body).forEach { m ->
                m.groupValues[2].toIntOrNull()?.let { ints[m.groupValues[1]] = it }
            }
            val name = strings["name"]?.trim().orEmpty().ifBlank { return@mapIndexedNotNull null }
            val rating = (ints["rating"] ?: 1200).coerceIn(300, 3200)
            val base = customBot(rating)
            base.copy(
                id = strings["id"].orEmpty().ifBlank { "import_${name.lowercase().replace(' ', '_')}_$i" },
                name = name,
                title = strings["title"].orEmpty().ifBlank { "Imported" },
                tagline = strings["tagline"].orEmpty().ifBlank { "Locally imported custom opponent." },
                personality = strings["personality"].orEmpty().ifBlank { "Custom profile" },
                playingStyle = strings["playingStyle"].orEmpty().ifBlank { "Balanced" },
                preferredOpenings = strings["preferredOpenings"].orEmpty().split(',').map { it.trim() }.filter { it.isNotBlank() },
                introduction = strings["introduction"].orEmpty().ifBlank { "Ready to play." },
                badgeEmoji = strings["badgeEmoji"].orEmpty().ifBlank { "🎴" },
                emblemTag = name.take(2).uppercase(),
                category = BotCategory.CUSTOM_IMPORTS,
                animeSeries = strings["animeSeries"]?.ifBlank { null },
                customAvatarUri = strings["customAvatarUri"]?.ifBlank { null },
            )
        }.toList()
    }

    fun customBot(elo: Int): NightfallBot {
        val clamped = elo.coerceIn(300, 3200)
        val lower = clamped < 1320
        val skill = if (lower) ((clamped - 300) * 9 / 1020).coerceIn(0, 9) else 20
        return NightfallBot(
            id = "custom_$clamped",
            name = "Custom ($clamped)",
            title = "Calibrated",
            rating = clamped,
            skill = skill,
            limitElo = if (lower) null else clamped.coerceIn(1320, 3190),
            thinkMs = 80 + (clamped - 300) / 3,
            accentHex = 0xFF8B5CF6,
            tagline = "Engine calibrated directly to $clamped Elo.",
            isCustomDial = true,
            archetype = BotArchetype.CASUAL,
            description = "A custom-calibrated Stockfish opponent targeting $clamped Elo. Intended strength band, not a guaranteed human rating.",
            responseMinMs = 300 + (clamped - 300) / 4,
            responseMaxMs = 900 + (clamped - 300) / 2,
            unlockRating = 0,
        )
    }

    fun mirrorBot(playerRating: Int): NightfallBot =
        customBot(playerRating).copy(
            id = "mirror",
            name = "Shadow Mirror",
            title = "Your Twin",
            tagline = "Matches your personal $playerRating rating dynamically.",
            isMirror = true,
            isCustomDial = false,
            archetype = BotArchetype.CALCULATING,
            description = "Shadow Mirror mirrors your own local rating with calibrated engine strength.",
        )

    /** Unlock stronger opponents through rating progress or by already defeating them. */
    fun isUnlocked(bot: NightfallBot, peakRating: Int, defeatedBotIds: Set<String>): Boolean =
        bot.isMirror || bot.isCustomDial || bot.unlockRating <= 0 || peakRating >= bot.unlockRating || bot.id in defeatedBotIds

    fun unlockedBots(peakRating: Int, defeatedBotIds: Set<String>): List<NightfallBot> =
        bots.filter { isUnlocked(it, peakRating, defeatedBotIds) }

    fun archetypes(): List<BotArchetype> = BotArchetype.entries
}

/**
 * Natural bot response timing. Engine search is decoupled from the visual
 * response, and the bot never "thinks" instantly. The bot's own clock runs
 * during this delay, so the opponent's clock is never unfairly consumed.
 */
object BotTiming {
    fun targetDelayMs(
        bot: NightfallBot,
        category: TimeCategory,
        legalMoveCount: Int = 30,
        isCapture: Boolean = false,
        isCheck: Boolean = false,
        isCheckmate: Boolean = false,
        configuredDelayMs: Int = 750,
    ): Long {
        val base =
            when (category) {
                TimeCategory.BULLET -> 0.45f
                TimeCategory.BLITZ -> 0.72f
                TimeCategory.TRAINING -> 0.85f
                TimeCategory.PUZZLE -> 1f
                TimeCategory.RAPID -> 1f
                TimeCategory.CLASSICAL -> 1.18f
                TimeCategory.VARIANT -> 0.9f
            }
        val complexity =
            (legalMoveCount.coerceIn(1, 45) / 30f).coerceIn(0.65f, 1.25f) *
                (if (isCapture || isCheck || isCheckmate) 1.12f else 1f)
        val userScale = (configuredDelayMs.coerceIn(300, 1800) / 750f)
        val min = bot.responseMinMs.toFloat() * userScale
        val max = bot.responseMaxMs.toFloat().coerceAtLeast(bot.responseMinMs.toFloat()) * userScale
        val jitter = ((bot.id.hashCode() and 0x7fffffff) % 100) / 100f
        val span = min + (max - min) * (0.35f + 0.3f * jitter)
        val raw = span * base * complexity
        return raw.toLong().coerceIn(220L, 2800L)
    }
}
