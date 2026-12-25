package com.nightfall.chess.engine

/**
 * NIGHTFALL CHESS 3.0.0 — Original Anime-Inspired Collection.
 *
 * Every identity, title, faction and line here is original work created for
 * NIGHTFALL CHESS. None of these characters are affiliated with, based on, or
 * derived from any existing anime, manga, game or franchise.
 */
object AnimeBotPack {
    private data class AnimeSeed(
        val id: String,
        val name: String,
        val title: String,
        val rating: Int,
        val archetype: BotArchetype,
        val style: String,
        val opening: String,
        val emoji: String,
        val accent: Long,
    )

    private fun buildFaction(
        category: BotCategory,
        faction: String,
        seeds: List<AnimeSeed>,
    ): List<NightfallBot> = seeds.map { s ->
        val lower = s.rating < 1320
        val skill = if (lower) ((s.rating - 300) * 9 / 1020).coerceIn(0, 9) else 20
        val thinkMs = 80 + (s.rating - 300) / 3
        val tagline = when (s.archetype) {
            BotArchetype.BEGINNER -> "Friendly original rival who focuses on piece safety and simple plans."
            BotArchetype.CASUAL -> "Approachable original opponent with a natural, active style."
            BotArchetype.DEFENSIVE -> "Solid original defender who waits for overextension."
            BotArchetype.AGGRESSIVE -> "Direct original attacker who seeks open lines and king pressure."
            BotArchetype.TACTICAL -> "Sharp original tactician alert to forks, pins and loose pieces."
            BotArchetype.POSITIONAL -> "Patient original strategist who improves every piece."
            BotArchetype.OPENING_SPECIALIST -> "Opening-focused original rival with a clear repertoire."
            BotArchetype.ENDGAME_SPECIALIST -> "Technical original player who steers toward winning endgames."
            BotArchetype.SPEED_PLAYER -> "Fast-paced original opponent tuned for blitz and bullet rhythm."
            BotArchetype.GAMBIT_PLAYER -> "Romantic original gambiteer who trades material for initiative."
            BotArchetype.MATERIAL_HUNTER -> "Opportunistic original opponent who punishes loose material."
            BotArchetype.STRATEGIC -> "Deep original thinker who balances structure and initiative."
            BotArchetype.CALCULATING -> "Cold original calculator who verifies every line."
            BotArchetype.TRICKY -> "Unpredictable original trickster who thrives in chaos."
            BotArchetype.ENDGAME_MASTER -> "Endgame expert with precise technique in simplified positions."
            BotArchetype.TOURNAMENT_PLAYER -> "Consistent original competitor with a practical tournament style."
            BotArchetype.SACRIFICIAL_ATTACKER -> "Fearless original attacker who invests material for the king hunt."
            BotArchetype.UNIVERSAL -> "Well-rounded original player with no obvious weakness."
            BotArchetype.EXPERT -> "Strong original expert with accurate tactical vision."
            BotArchetype.MASTER -> "Master-strength original rival with polished technique."
            BotArchetype.GRANDMASTER -> "Grandmaster-calibrated original rival with deep strategic understanding."
            BotArchetype.ELITE -> "Elite original rival pushing Stockfish to its strongest calibration."
        }
        NightfallBot(
            id = s.id,
            name = s.name,
            title = s.title,
            rating = s.rating,
            skill = skill,
            limitElo = if (lower) null else s.rating.coerceIn(1320, 3190),
            thinkMs = thinkMs,
            accentHex = s.accent,
            tagline = tagline,
            archetype = s.archetype,
            personality = "${s.style} — original $faction character",
            preferredOpenings = listOf(s.opening),
            playingStyle = s.style,
            description = "${s.name}, the ${s.title} of $faction, is an original NIGHTFALL opponent calibrated near ${s.rating} Elo. Playing style: ${s.style}, built around ${s.opening}.",
            responseMinMs = (300 + (s.rating - 300) / 4).coerceIn(220, 900),
            responseMaxMs = (850 + (s.rating - 300) / 2).coerceIn(700, 1800),
            reactionFrequency = ((s.rating.coerceIn(500, 2800) - 500) / 2300f * 0.55f + 0.4f).coerceIn(0f, 0.95f),
            unlockRating = 0,
            category = category,
            animeSeries = faction,
            badgeEmoji = s.emoji,
            emblemTag = s.name.split(' ').filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() },
            introduction = "${s.title} ${s.name}: \"${s.style}. Let's test your ${s.opening}.\"",
        )
    }

    private fun row(
        id: String, name: String, title: String, rating: Int,
        archetype: BotArchetype, style: String, opening: String, emoji: String, accent: Long,
    ) = AnimeSeed(id, name, title, rating, archetype, style, opening, emoji, accent)

    val starlightVanguard: List<NightfallBot> = buildFaction(
        BotCategory.ANIME_STARLIGHT, "Starlight Vanguard",
        listOf(
            row("astra_vale", "Astra Vale", "Star Cartographer", 2180, BotArchetype.STRATEGIC, "Strategic", "Queen's Gambit", "✦", 0xFF7C3AEDL),
            row("orion_frost", "Orion Frost", "Polar Sentinel", 1640, BotArchetype.DEFENSIVE, "Defensive", "Caro-Kann", "❄", 0xFF38BDF8L),
            row("lyra_vesper", "Lyra Vesper", "Moonlit Analyst", 1320, BotArchetype.POSITIONAL, "Positional", "London System", "☾", 0xFFA78BFAL),
            row("cassian_quill", "Cassian Quill", "Astral Archivist", 2460, BotArchetype.CALCULATING, "Calculating", "Ruy Lopez", "✒", 0xFF818CF8L),
            row("selene_marrow", "Selene Marrow", "Eclipse Tactician", 1890, BotArchetype.TACTICAL, "Tactical", "Sicilian Defense", "◑", 0xFF6366F1L),
            row("jove_halcyon", "Jove Halcyon", "Comet Rider", 1520, BotArchetype.AGGRESSIVE, "Aggressive", "King's Indian", "☄", 0xFF22D3EEL),
            row("elara_voss", "Elara Voss", "Nebula Architect", 2090, BotArchetype.STRATEGIC, "Strategic", "Catalan Opening", "✧", 0xFF8B5CF6L),
            row("taro_lumen", "Taro Lumen", "Dawn Courier", 720, BotArchetype.BEGINNER, "Beginner", "Italian Game", "☼", 0xFFFBBF24L),
            row("mirelle_sol", "Mirelle Sol", "Sunforge Duelist", 1180, BotArchetype.OPENING_SPECIALIST, "Opening Specialist", "Scotch Game", "✹", 0xFFF59E0BL),
            row("corvin_aster", "Corvin Aster", "Starfall Knight", 1780, BotArchetype.TACTICAL, "Tactical", "Pirc Defense", "✶", 0xFF60A5FAL),
            row("halcyon_wren", "Halcyon Wren", "Orbit Weaver", 940, BotArchetype.CASUAL, "Casual", "Four Knights", "◎", 0xFF34D399L),
            row("sora_quasar", "Sora Quasar", "Nova Striker", 1430, BotArchetype.AGGRESSIVE, "Aggressive", "Grand Prix Attack", "✷", 0xFF06B6D4L),
            row("ilya_meridian", "Ilya Meridian", "Zodiac Scholar", 1050, BotArchetype.POSITIONAL, "Positional", "English Opening", "⊕", 0xFFA3E635L),
            row("rowan_polaris", "Rowan Polaris", "Northstar Guard", 1980, BotArchetype.DEFENSIVE, "Defensive", "Slav Defense", "✵", 0xFF2DD4BFL),
            row("vespera_nyx", "Vespera Nyx", "Void Navigator", 2600, BotArchetype.GRANDMASTER, "Grandmaster", "Nimzo-Indian", "◈", 0xFFC084FCL),
            row("caelum_bard", "Caelum Bard", "Constellation Poet", 630, BotArchetype.BEGINNER, "Beginner", "Vienna Game", "♪", 0xFFF472B6L),
            row("noctis_vane", "Noctis Vane", "Midnight Envoy", 2300, BotArchetype.CALCULATING, "Calculating", "Queen's Indian", "☽", 0xFF4F46E5L),
            row("ariadne_loom", "Ariadne Loom", "Star Thread Diplomat", 1710, BotArchetype.POSITIONAL, "Positional", "Colle System", "❖", 0xFFEC4899L),
            row("zephyr_vale", "Zephyr Vale", "Solar Wind Scout", 840, BotArchetype.CASUAL, "Casual", "Danish Gambit", "➤", 0xFF14B8A6L),
            row("lyric_halo", "Lyric Halo", "Radiant Herald", 1260, BotArchetype.SPEED_PLAYER, "Speed Player", "Bishop's Opening", "✺", 0xFFFACC15L),
            row("dorian_atlas", "Dorian Atlas", "Celestial Warden", 2730, BotArchetype.ELITE, "Elite", "Grunfeld Defense", "♜", 0xFF7C3AEDL),
            row("fiora_prism", "Fiora Prism", "Prism Dancer", 1560, BotArchetype.TRICKY, "Tricky", "Alekhine Defense", "◈", 0xFFE879F9L),
            row("kestrel_dawn", "Kestrel Dawn", "Horizon Ace", 1100, BotArchetype.TACTICAL, "Tactical", "Center Game", "△", 0xFF38BDF8L),
            row("neptune_rook", "Neptune Rook", "Tidal Grandmaster", 2380, BotArchetype.ENDGAME_MASTER, "Endgame Master", "Petrov Defense", "♛", 0xFF0EA5E9L),
        ),
    )

    val crimsonBlades: List<NightfallBot> = buildFaction(
        BotCategory.ANIME_CRIMSON, "Crimson Blades",
        listOf(
            row("rin_solace", "Rin Solace", "Ember Prodigy", 920, BotArchetype.SPEED_PLAYER, "Speed Player", "King's Gambit", "⚡", 0xFFF97316L),
            row("kael_draven", "Kael Draven", "Iron Vanguard", 2050, BotArchetype.DEFENSIVE, "Defensive", "Sicilian Najdorf", "🛡", 0xFFEF4444L),
            row("sylas_ember", "Sylas Ember", "Cinder Duelist", 1850, BotArchetype.AGGRESSIVE, "Aggressive", "Evans Gambit", "🔥", 0xFFF43F5EL),
            row("akane_rook", "Akane Rook", "Crimson Blade", 2210, BotArchetype.TACTICAL, "Tactical", "Sicilian Dragon", "✴", 0xFFDC2626L),
            row("dax_ironheart", "Dax Ironheart", "Scarlet Berserker", 1380, BotArchetype.SACRIFICIAL_ATTACKER, "Sacrificial Attacker", "Smith-Morra", "⚔", 0xFFEA580CL),
            row("mireya_blaze", "Mireya Blaze", "Ash Dancer", 1680, BotArchetype.TRICKY, "Tricky", "Latvian Gambit", "✸", 0xFFFB7185L),
            row("torin_cinder", "Torin Cinder", "Forge Master", 1210, BotArchetype.GAMBIT_PLAYER, "Gambit Player", "Blackmar-Diemer", "⚒", 0xFFD97706L),
            row("yuki_scarlet", "Yuki Scarlet", "Crimson Petal", 1950, BotArchetype.POSITIONAL, "Positional", "French Defense", "❀", 0xFFE11D48L),
            row("garrick_vane", "Garrick Vane", "Red Banner Captain", 1470, BotArchetype.TOURNAMENT_PLAYER, "Tournament Player", "Sicilian Moscow", "⚑", 0xFFB91C1CL),
            row("shiro_kiba", "Shiro Kiba", "Fang of Dusk", 2140, BotArchetype.AGGRESSIVE, "Aggressive", "King's Indian Attack", "◆", 0xFFF97316L),
            row("emberly_vex", "Emberly Vex", "Wildfire Spark", 760, BotArchetype.BEGINNER, "Beginner", "Wayward Queen", "✦", 0xFFFDA4AFL),
            row("ronin_ashford", "Ronin Ashford", "Blade Tutor", 1010, BotArchetype.OPENING_SPECIALIST, "Opening Specialist", "Italian Game", "刀", 0xFFF59E0BL),
            row("kaida_pyre", "Kaida Pyre", "Flamecaller", 1740, BotArchetype.AGGRESSIVE, "Aggressive", "Scotch Gambit", "♨", 0xFFEF4444L),
            row("marcus_emberlyn", "Marcus Emberlyn", "Gladiator King", 2490, BotArchetype.ELITE, "Elite", "King's Gambit Accepted", "♚", 0xFFDC2626L),
            row("nyla_scorch", "Nyla Scorch", "Desert Striker", 1300, BotArchetype.SPEED_PLAYER, "Speed Player", "Center Counter", "◉", 0xFFFB923CL),
            row("jax_ironwood", "Jax Ironwood", "Duelist Prodigy", 580, BotArchetype.BEGINNER, "Beginner", "Scholar's Mate", "✕", 0xFFF87171L),
            row("sayuri_crimson", "Sayuri Crimson", "Crimson Dancer", 1580, BotArchetype.TACTICAL, "Tactical", "Two Knights Defense", "✿", 0xFFF43F5EL),
            row("brannoc_pyre", "Brannoc Pyre", "Molten Fist", 2330, BotArchetype.MATERIAL_HUNTER, "Material Hunter", "Scotch Game", "♣", 0xFFC2410CL),
            row("fia_spark", "Fia Spark", "Trickster Rogue", 870, BotArchetype.TRICKY, "Tricky", "Englund Gambit", "✧", 0xFFF472B6L),
            row("akira_vulcan", "Akira Vulcan", "Blazing Tactician", 2640, BotArchetype.GRANDMASTER, "Grandmaster", "Sicilian Sveshnikov", "☄", 0xFFEA580CL),
            row("sable_marrow", "Sable Marrow", "Night Raider", 1120, BotArchetype.GAMBIT_PLAYER, "Gambit Player", "Budapest Gambit", "☾", 0xFF9F1239L),
            row("enzo_ember", "Enzo Ember", "Rival Ace", 1410, BotArchetype.AGGRESSIVE, "Aggressive", "King's Indian", "⚡", 0xFFF97316L),
            row("kira_bladewing", "Kira Bladewing", "Sky Cleaver", 1820, BotArchetype.TACTICAL, "Tactical", "Benko Gambit", "✦", 0xFFE11D48L),
            row("ragnar_cinder", "Ragnar Cinder", "Warlord of Embers", 2800, BotArchetype.ENDGAME_MASTER, "Endgame Master", "Pirc Defense", "♞", 0xFFB91C1CL),
        ),
    )

    val mythicEchoes: List<NightfallBot> = buildFaction(
        BotCategory.ANIME_MYTHOS, "Mythic Echoes",
        listOf(
            row("nyra_shade", "Nyra Shade", "Oracle of Echoes", 1720, BotArchetype.CALCULATING, "Calculating", "English Opening", "☽", 0xFF14B8A6L),
            row("elowen_thorne", "Elowen Thorne", "Briar Strategist", 1360, BotArchetype.POSITIONAL, "Positional", "Hedgehog System", "❀", 0xFF10B981L),
            row("fenris_moon", "Fenris Moon", "Wolf King", 2230, BotArchetype.AGGRESSIVE, "Aggressive", "Scandinavian Defense", "♜", 0xFF64748BL),
            row("aveline_dawn", "Aveline Dawn", "Fey Envoy", 980, BotArchetype.CASUAL, "Casual", "Italian Game", "✧", 0xFF86EFACL),
            row("kairos_rune", "Kairos Rune", "Timeweaver", 2560, BotArchetype.GRANDMASTER, "Grandmaster", "Ruy Lopez", "⧗", 0xFF8B5CF6L),
            row("morgana_veil", "Morgana Veil", "Mist Sorceress", 2020, BotArchetype.TRICKY, "Tricky", "Caro-Kann", "☁", 0xFFA855F7L),
            row("bramble_fenn", "Bramble Fenn", "Forest Trickster", 670, BotArchetype.TRICKY, "Tricky", "Fried Fox Gambit", "♣", 0xFF84CC16L),
            row("seraphine_lyre", "Seraphine Lyre", "Siren Song", 1650, BotArchetype.OPENING_SPECIALIST, "Opening Specialist", "Four Knights", "♪", 0xFFEC4899L),
            row("oren_grimoire", "Oren Grimoire", "Tome Keeper", 1230, BotArchetype.POSITIONAL, "Positional", "London System", "✒", 0xFFF59E0BL),
            row("thalia_moth", "Thalia Moth", "Dreamwalker", 810, BotArchetype.CASUAL, "Casual", "Bird Opening", "✺", 0xFFC084FCL),
            row("vesper_lore", "Vesper Lore", "Lorekeeper", 1910, BotArchetype.CALCULATING, "Calculating", "Queen's Gambit Declined", "◈", 0xFF6366F1L),
            row("cinder_wisp", "Cinder Wisp", "Sprite Prankster", 520, BotArchetype.BEGINNER, "Beginner", "Van't Kruijs Opening", "✦", 0xFFFACC15L),
            row("alaric_storm", "Alaric Storm", "Tempest Knight", 2420, BotArchetype.AGGRESSIVE, "Aggressive", "Sicilian Dragon", "⚡", 0xFF0EA5E9L),
            row("isolde_frost", "Isolde Frost", "Winter Sovereign", 2680, BotArchetype.ENDGAME_MASTER, "Endgame Master", "Caro-Kann", "❄", 0xFF67E8F9L),
            row("puck_thistle", "Puck Thistle", "Meadow Mischief", 740, BotArchetype.BEGINNER, "Beginner", "Grob Opening", "✿", 0xFF4ADE80L),
            row("morrigan_raven", "Morrigan Raven", "Battle Crow", 2110, BotArchetype.TACTICAL, "Tactical", "Königsgambit", "♞", 0xFF312E81L),
            row("sylvan_rook", "Sylvan Rook", "Grove Guardian", 1150, BotArchetype.DEFENSIVE, "Defensive", "Modern Defense", "♜", 0xFF15803DL),
            row("ophelia_tide", "Ophelia Tide", "Abyss Chanteur", 1500, BotArchetype.POSITIONAL, "Positional", "Scandinavian Defense", "≈", 0xFF06B6D4L),
            row("drystan_ember", "Drystan Ember", "Wyrm Slayer", 1800, BotArchetype.AGGRESSIVE, "Aggressive", "French Defense", "⚔", 0xFFF97316L),
            row("lirael_moon", "Lirael Moon", "Lunar Oracle", 2280, BotArchetype.CALCULATING, "Calculating", "Nimzo-Indian", "☾", 0xFF818CF8L),
            row("tobias_quill", "Tobias Quill", "Myth Scribe", 890, BotArchetype.OPENING_SPECIALIST, "Opening Specialist", "Ponziani Opening", "✎", 0xFFD97706L),
            row("calypso_vane", "Calypso Vane", "Isle Enchanter", 1600, BotArchetype.TOURNAMENT_PLAYER, "Tournament Player", "Queen's Indian", "◉", 0xFF14B8A6L),
            row("zephira_gale", "Zephira Gale", "Wind Oracle", 1960, BotArchetype.SPEED_PLAYER, "Speed Player", "Vienna Game", "〰", 0xFF22D3EEL),
            row("malachar_dusk", "Malachar Dusk", "Shadow Sovereign", 2850, BotArchetype.ELITE, "Elite", "Grunfeld Defense", "♛", 0xFF4C1D95L),
        ),
    )

    val all: List<NightfallBot> = starlightVanguard + crimsonBlades + mythicEchoes

    val featured: List<NightfallBot> = listOf(
        starlightVanguard.first(),
        crimsonBlades[1],
        crimsonBlades.first(),
        mythicEchoes.first(),
    )
}
