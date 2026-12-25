package com.nightfall.chess.core.customization

enum class BannerCategory(val label: String) {
    CHESS_THEMES("Chess Themes"),
    ABSTRACT_GEOMETRIC("Geometric"),
    MINIMALIST("Minimalist"),
    DARK_LUXURY("Dark Luxury"),
    NEON("Neon"),
    NATURE("Nature"),
    SPACE_GALAXY("Space & Galaxy"),
    CYBERPUNK("Cyberpunk"),
    ELEGANT_GRADIENTS("Gradients"),
    CLASSICAL_CHESS("Classical Chess"),
    ARTISTIC("Artistic"),
}

enum class BannerMotif {
    CHECKERED_PERSPECTIVE,
    KING_SILHOUETTE,
    FACETED_SHARDS,
    HEX_TUNNEL,
    ORIGAMI_FOLDS,
    ORBIT_RINGS,
    HORIZON_MINIMAL,
    TOPOGRAPHY_LINES,
    QUILTED_LUXURY,
    ART_DECO_FAN,
    MARBLE_VEINS,
    NEON_SYNTH_GRID,
    AURORA_CURTAINS,
    MOUNTAIN_RIDGE,
    OCEAN_MOONPATH,
    GALAXY_NEBULA,
    CYBER_SKYLINE,
    BRUSH_STAINED_GLASS,
}

enum class BannerRarity(val label: String, val colorHex: Long) {
    COMMON("Common", 0xFF94A3B8),
    RARE("Rare", 0xFF38BDF8),
    EPIC("Epic", 0xFFA855F7),
    LEGENDARY("Legendary", 0xFFF59E0B),
}

data class ProfileBannerDef(
    val id: String,
    val name: String,
    val category: BannerCategory,
    val motif: BannerMotif,
    val startHex: Long,
    val midHex: Long,
    val endHex: Long,
    val accentHex: Long,
    val density: Int = 5,
    val angleDeg: Int = 18,
    val seed: Int = 1,
) {
    val rarity: BannerRarity
        get() =
            when (category) {
                BannerCategory.DARK_LUXURY, BannerCategory.SPACE_GALAXY, BannerCategory.CHESS_THEMES ->
                    if ((seed and 3) == 0) BannerRarity.LEGENDARY else BannerRarity.EPIC
                BannerCategory.CYBERPUNK, BannerCategory.NEON, BannerCategory.ARTISTIC ->
                    if ((seed and 3) == 0) BannerRarity.EPIC else BannerRarity.RARE
                else -> if ((seed and 4) == 0) BannerRarity.RARE else BannerRarity.COMMON
            }
}

object ProfileBannerCatalog {
    private fun b(
        id: String,
        name: String,
        category: BannerCategory,
        motif: BannerMotif,
        start: Long,
        mid: Long,
        end: Long,
        accent: Long,
        density: Int = 5,
        angle: Int = 18,
        seed: Int = id.hashCode(),
    ) = ProfileBannerDef(id, name, category, motif, start, mid, end, accent, density, angle, seed)

    val all: List<ProfileBannerDef> =
        listOf(
            // 1. CHESS THEMES (10)
            b("chess_vault", "Obsidian King Vault", BannerCategory.CHESS_THEMES, BannerMotif.KING_SILHOUETTE, 0xFF0C0C14, 0xFF1E1733, 0xFF2E1E54, 0xFFA78BFA, 6, 15, 101),
            b("chess_gm_board", "Grandmaster Perspective", BannerCategory.CHESS_THEMES, BannerMotif.CHECKERED_PERSPECTIVE, 0xFF0B0E18, 0xFF141D2E, 0xFF1E2D45, 0xFF38BDF8, 8, 0, 102),
            b("chess_queens_gambit", "Queen's Stained Gambit", BannerCategory.CHESS_THEMES, BannerMotif.BRUSH_STAINED_GLASS, 0xFF1A0F1F, 0xFF3B1339, 0xFF5E1747, 0xFFF472B6, 7, 32, 103),
            b("chess_knights_tour", "Knight Tour Orbit", BannerCategory.CHESS_THEMES, BannerMotif.ORBIT_RINGS, 0xFF0F131F, 0xFF1A2438, 0xFF293855, 0xFF22D3EE, 6, 45, 104),
            b("chess_rook_bastion", "Fortress Rook Bastion", BannerCategory.CHESS_THEMES, BannerMotif.FACETED_SHARDS, 0xFF121318, 0xFF222630, 0xFF343B4A, 0xFF94A3B8, 7, 12, 105),
            b("chess_bishop_rays", "Diagonal Bishop Prisms", BannerCategory.CHESS_THEMES, BannerMotif.ORIGAMI_FOLDS, 0xFF121712, 0xFF1E2D20, 0xFF2E4731, 0xFF34D399, 6, 45, 106),
            b("chess_endgame_bridge", "Pawn Promotion Bridge", BannerCategory.CHESS_THEMES, BannerMotif.CHECKERED_PERSPECTIVE, 0xFF1B120C, 0xFF332014, 0xFF4F311D, 0xFFFBBF24, 6, 20, 107),
            b("chess_royal_clock", "Blitz Tempo Vault", BannerCategory.CHESS_THEMES, BannerMotif.ART_DECO_FAN, 0xFF191214, 0xFF311B21, 0xFF4C222D, 0xFFFB7185, 8, 0, 108),
            b("chess_mate_matrix", "Crimson Mate Matrix", BannerCategory.CHESS_THEMES, BannerMotif.HEX_TUNNEL, 0xFF1A0B0E, 0xFF36121A, 0xFF571A27, 0xFFEF4444, 7, 25, 109),
            b("chess_sovereign_crown", "Sovereign Crown Filigree", BannerCategory.CHESS_THEMES, BannerMotif.KING_SILHOUETTE, 0xFF121118, 0xFF24212E, 0xFF3A3448, 0xFFFDE047, 5, -15, 110),

            // 2. ABSTRACT GEOMETRIC (10)
            b("geo_isometric", "Isometric Crystal Vault", BannerCategory.ABSTRACT_GEOMETRIC, BannerMotif.FACETED_SHARDS, 0xFF0E1320, 0xFF1B263F, 0xFF293B62, 0xFF60A5FA, 9, 28, 201),
            b("geo_hex_tunnel", "Nested Hex Paradox", BannerCategory.ABSTRACT_GEOMETRIC, BannerMotif.HEX_TUNNEL, 0xFF140E21, 0xFF241740, 0xFF392363, 0xFFC084FC, 8, 10, 202),
            b("geo_origami", "Origami Ribbon Waves", BannerCategory.ABSTRACT_GEOMETRIC, BannerMotif.ORIGAMI_FOLDS, 0xFF17111A, 0xFF2E1E36, 0xFF4A2E57, 0xFFE879F9, 7, 35, 203),
            b("geo_orbit", "Bauhaus Celestial Orbit", BannerCategory.ABSTRACT_GEOMETRIC, BannerMotif.ORBIT_RINGS, 0xFF12171D, 0xFF1D2936, 0xFF2B3E52, 0xFFF59E0B, 6, -22, 204),
            b("geo_topo", "Parametric Contour Field", BannerCategory.ABSTRACT_GEOMETRIC, BannerMotif.TOPOGRAPHY_LINES, 0xFF0D1B1A, 0xFF13312E, 0xFF1B4A45, 0xFF2DD4BF, 9, 14, 205),
            b("geo_deco_prism", "Deco Radial Geometry", BannerCategory.ABSTRACT_GEOMETRIC, BannerMotif.ART_DECO_FAN, 0xFF16131F, 0xFF271E3E, 0xFF3D2C66, 0xFF818CF8, 7, 5, 206),
            b("geo_fractured", "Fractured Slate Planes", BannerCategory.ABSTRACT_GEOMETRIC, BannerMotif.FACETED_SHARDS, 0xFF141417, 0xFF232329, 0xFF33333D, 0xFFCBD5E1, 8, 52, 207),
            b("geo_kinetic_fold", "Kinetic Chevron Lattice", BannerCategory.ABSTRACT_GEOMETRIC, BannerMotif.ORIGAMI_FOLDS, 0xFF1E110E, 0xFF3A1F18, 0xFF5A2F22, 0xFFFB923C, 8, -30, 208),
            b("geo_voronoi_glass", "Spectral Voronoi Mesh", BannerCategory.ABSTRACT_GEOMETRIC, BannerMotif.BRUSH_STAINED_GLASS, 0xFF0D1821, 0xFF173144, 0xFF214D6B, 0xFF38BDF8, 8, 18, 209),
            b("geo_concentric_pulse", "Harmonic Vector Rings", BannerCategory.ABSTRACT_GEOMETRIC, BannerMotif.ORBIT_RINGS, 0xFF1A1120, 0xFF301C3D, 0xFF47275B, 0xFFF43F5E, 9, 40, 210),

            // 3. MINIMALIST (10)
            b("min_horizon", "Hairline Obsidian Horizon", BannerCategory.MINIMALIST, BannerMotif.HORIZON_MINIMAL, 0xFF0D0D12, 0xFF14141C, 0xFF1C1C28, 0xFF8B5CF6, 3, 0, 301),
            b("min_monolith", "Silent Monolith Cut", BannerCategory.MINIMALIST, BannerMotif.HORIZON_MINIMAL, 0xFF121417, 0xFF1A1E24, 0xFF222831, 0xFFE2E8F0, 4, 90, 302),
            b("min_eclipse_ring", "Minimal Eclipse Halo", BannerCategory.MINIMALIST, BannerMotif.ORBIT_RINGS, 0xFF0F1016, 0xFF181A24, 0xFF212432, 0xFFF8FAFC, 2, 0, 303),
            b("min_nordic_contour", "Nordic Ink Contours", BannerCategory.MINIMALIST, BannerMotif.TOPOGRAPHY_LINES, 0xFF161A1D, 0xFF20262B, 0xFF2A333A, 0xFF94A3B8, 4, 6, 304),
            b("min_diagonal_silk", "Architectural Diagonal", BannerCategory.MINIMALIST, BannerMotif.ORIGAMI_FOLDS, 0xFF151218, 0xFF211C26, 0xFF2D2534, 0xFFC4B5FD, 3, 28, 305),
            b("min_knight_watermark", "Ghost Knight Etching", BannerCategory.MINIMALIST, BannerMotif.KING_SILHOUETTE, 0xFF111216, 0xFF191B21, 0xFF22252E, 0xFF64748B, 2, 8, 306),
            b("min_dune_silence", "Quiet Sand Line", BannerCategory.MINIMALIST, BannerMotif.MOUNTAIN_RIDGE, 0xFF191714, 0xFF26231D, 0xFF342F26, 0xFFD6C7A9, 2, 0, 307),
            b("min_calm_sea", "Still Horizon Ripple", BannerCategory.MINIMALIST, BannerMotif.OCEAN_MOONPATH, 0xFF0E161D, 0xFF15222C, 0xFF1D2E3C, 0xFF7DD3FC, 3, 0, 308),
            b("min_champagne_rule", "Champagne Rule", BannerCategory.MINIMALIST, BannerMotif.HORIZON_MINIMAL, 0xFF161412, 0xFF221E1A, 0xFF2E2822, 0xFFF3D59B, 4, 15, 309),
            b("min_hex_mark", "Single Hex Seal", BannerCategory.MINIMALIST, BannerMotif.HEX_TUNNEL, 0xFF101314, 0xFF171D1F, 0xFF1F272B, 0xFF34D399, 2, 0, 310),

            // 4. DARK LUXURY (10)
            b("lux_obsidian_gold", "Obsidian & 24K Gold", BannerCategory.DARK_LUXURY, BannerMotif.ART_DECO_FAN, 0xFF0B0A09, 0xFF1C1710, 0xFF2E2416, 0xFFF59E0B, 8, 0, 401),
            b("lux_quilted_velvet", "Velvet Diamond Vault", BannerCategory.DARK_LUXURY, BannerMotif.QUILTED_LUXURY, 0xFF0F0B14, 0xFF1E132B, 0xFF2D1C42, 0xFFC084FC, 7, 0, 402),
            b("lux_nero_marble", "Nero Marquina Marble", BannerCategory.DARK_LUXURY, BannerMotif.MARBLE_VEINS, 0xFF0B0B0D, 0xFF17171B, 0xFF232329, 0xFFE5C17B, 7, 25, 403),
            b("lux_onyx_guilloche", "Guilloche Watchmaker", BannerCategory.DARK_LUXURY, BannerMotif.ORBIT_RINGS, 0xFF0E0F12, 0xFF1A1D24, 0xFF282D38, 0xFFD4AF37, 9, 0, 404),
            b("lux_crimson_tuft", "Royal Bordeaux Tuft", BannerCategory.DARK_LUXURY, BannerMotif.QUILTED_LUXURY, 0xFF16080B, 0xFF2E0E15, 0xFF471520, 0xFFFCA5A5, 8, 0, 405),
            b("lux_emerald_vault", "Emerald Sovereign", BannerCategory.DARK_LUXURY, BannerMotif.ART_DECO_FAN, 0xFF081410, 0xFF0E2920, 0xFF154032, 0xFFFBBF24, 7, 0, 406),
            b("lux_obsidian_silk", "Charcoal Sovereign Silk", BannerCategory.DARK_LUXURY, BannerMotif.ORIGAMI_FOLDS, 0xFF09090C, 0xFF15151C, 0xFF22222E, 0xFFE2E8F0, 5, 22, 407),
            b("lux_amethyst_gem", "Faceted Amethyst", BannerCategory.DARK_LUXURY, BannerMotif.FACETED_SHARDS, 0xFF130B1E, 0xFF27143D, 0xFF3E1E61, 0xFFE879F9, 7, -18, 408),
            b("lux_platinum_ridge", "Brushed Platinum Fluting", BannerCategory.DARK_LUXURY, BannerMotif.HORIZON_MINIMAL, 0xFF101114, 0xFF1E2026, 0xFF2E323B, 0xFFF8FAFC, 9, 0, 409),
            b("lux_imperial_crown", "Imperial Noir Crest", BannerCategory.DARK_LUXURY, BannerMotif.KING_SILHOUETTE, 0xFF0E0B0A, 0xFF211815, 0xFF382721, 0xFFFDE68A, 6, 0, 410),

            // 5. NEON (10)
            b("neon_violet_grid", "Electric Violet Laser", BannerCategory.NEON, BannerMotif.NEON_SYNTH_GRID, 0xFF0A0614, 0xFF1B0B38, 0xFF2F1061, 0xFFA855F7, 8, 0, 501),
            b("neon_cyan_pulse", "Hyper Cyan Scanlines", BannerCategory.NEON, BannerMotif.NEON_SYNTH_GRID, 0xFF041219, 0xFF082A3B, 0xFF0C4663, 0xFF22D3EE, 9, 0, 502),
            b("neon_plasma_arcs", "Plasma Waveform Arcs", BannerCategory.NEON, BannerMotif.TOPOGRAPHY_LINES, 0xFF12061A, 0xFF290C3D, 0xFF471269, 0xFFF472B6, 8, 12, 503),
            b("neon_acid_hex", "Acid Lime Circuitry", BannerCategory.NEON, BannerMotif.HEX_TUNNEL, 0xFF09120A, 0xFF112914, 0xFF1B451F, 0xFFA3E635, 8, 15, 504),
            b("neon_sunset_synth", "Synthwave Sunset", BannerCategory.NEON, BannerMotif.NEON_SYNTH_GRID, 0xFF1C0824, 0xFF47113D, 0xFF7D194C, 0xFFF59E0B, 7, 0, 505),
            b("neon_prism_glass", "Holographic Prism Shards", BannerCategory.NEON, BannerMotif.FACETED_SHARDS, 0xFF0B0E24, 0xFF1A174A, 0xFF2F1F75, 0xFF38BDF8, 8, 35, 506),
            b("neon_biolum_wave", "Bioluminescent Tide", BannerCategory.NEON, BannerMotif.AURORA_CURTAINS, 0xFF041418, 0xFF082F38, 0xFF0D525E, 0xFF2DD4BF, 7, 25, 507),
            b("neon_laser_ring", "Orbital Neon Reactor", BannerCategory.NEON, BannerMotif.ORBIT_RINGS, 0xFF11071B, 0xFF240B3B, 0xFF3C1163, 0xFFE879F9, 7, 0, 508),
            b("neon_crimson_spark", "Voltage Red Matrix", BannerCategory.NEON, BannerMotif.CYBER_SKYLINE, 0xFF17050A, 0xFF330A15, 0xFF570F22, 0xFFFB7185, 8, 0, 509),
            b("neon_ultraviolet_fold", "Ultraviolet Pleats", BannerCategory.NEON, BannerMotif.ORIGAMI_FOLDS, 0xFF0D0821, 0xFF211152, 0xFF3A1A8A, 0xFF67E8F9, 7, -25, 510),

            // 6. NATURE (10)
            b("nat_alpine_star", "Alpine Peaks at Midnight", BannerCategory.NATURE, BannerMotif.MOUNTAIN_RIDGE, 0xFF0B1320, 0xFF14243B, 0xFF1F385C, 0xFFBAE6FD, 5, 0, 601),
            b("nat_aurora", "Aurora Borealis Curtains", BannerCategory.NATURE, BannerMotif.AURORA_CURTAINS, 0xFF061614, 0xFF0B3028, 0xFF145242, 0xFF34D399, 8, 18, 602),
            b("nat_ocean_moon", "Ocean Moonpath", BannerCategory.NATURE, BannerMotif.OCEAN_MOONPATH, 0xFF07111E, 0xFF0E233D, 0xFF16385E, 0xFFFDE68A, 7, 0, 603),
            b("nat_sakura_mist", "Sakura Twilight Ridge", BannerCategory.NATURE, BannerMotif.AURORA_CURTAINS, 0xFF1F0F19, 0xFF3D1C31, 0xFF5E2B4B, 0xFFF9A8D4, 6, -15, 604),
            b("nat_desert_dusk", "Copper Desert Dunes", BannerCategory.NATURE, BannerMotif.TOPOGRAPHY_LINES, 0xFF21120B, 0xFF422212, 0xFF69361C, 0xFFFBBF24, 6, 8, 605),
            b("nat_mist_pine", "Misty Pine Valley", BannerCategory.NATURE, BannerMotif.MOUNTAIN_RIDGE, 0xFF0C1713, 0xFF152922, 0xFF203D33, 0xFF86EFAC, 6, 0, 606),
            b("nat_coral_caustics", "Abyssal Coral Reef", BannerCategory.NATURE, BannerMotif.MARBLE_VEINS, 0xFF061921, 0xFF0C3242, 0xFF145169, 0xFF38BDF8, 8, 30, 607),
            b("nat_glacier_crag", "Glacier Blue Crags", BannerCategory.NATURE, BannerMotif.FACETED_SHARDS, 0xFF0A1A26, 0xFF14354D, 0xFF1F5378, 0xFFE0F2FE, 7, 20, 608),
            b("nat_crimson_canyon", "Red Canyon Horizons", BannerCategory.NATURE, BannerMotif.MOUNTAIN_RIDGE, 0xFF1F0E0A, 0xFF401B12, 0xFF63291A, 0xFFFDBA74, 5, 0, 609),
            b("nat_fjord_calm", "Nordic Fjord Reflection", BannerCategory.NATURE, BannerMotif.OCEAN_MOONPATH, 0xFF0D181E, 0xFF182E38, 0xFF244654, 0xFFA7F3D0, 6, 0, 610),

            // 7. SPACE & GALAXY (10)
            b("space_milky_way", "Milky Way Spiral Core", BannerCategory.SPACE_GALAXY, BannerMotif.GALAXY_NEBULA, 0xFF060712, 0xFF131433, 0xFF261E59, 0xFFC4B5FD, 9, 25, 701),
            b("space_saturn_rings", "Saturn Rings & Moons", BannerCategory.SPACE_GALAXY, BannerMotif.ORBIT_RINGS, 0xFF0D0B14, 0xFF1C1729, 0xFF312847, 0xFFFDE047, 7, -22, 702),
            b("space_crab_nebula", "Supernova Nebula Dust", BannerCategory.SPACE_GALAXY, BannerMotif.AURORA_CURTAINS, 0xFF14071A, 0xFF2D0F3D, 0xFF4C1763, 0xFFF472B6, 9, 32, 703),
            b("space_event_horizon", "Event Horizon Singularity", BannerCategory.SPACE_GALAXY, BannerMotif.GALAXY_NEBULA, 0xFF07050A, 0xFF170B1E, 0xFF2E123B, 0xFFFB923C, 8, 0, 704),
            b("space_lunar_horizon", "Lunar Crater Horizon", BannerCategory.SPACE_GALAXY, BannerMotif.MOUNTAIN_RIDGE, 0xFF0B0C10, 0xFF171A21, 0xFF252A36, 0xFFE2E8F0, 5, 0, 705),
            b("space_binary_eclipse", "Binary Star Eclipse", BannerCategory.SPACE_GALAXY, BannerMotif.ORBIT_RINGS, 0xFF140A06, 0xFF2E150B, 0xFF4F2211, 0xFFFBBF24, 6, 15, 706),
            b("space_deep_cosmos", "Deep Cosmos Coordinates", BannerCategory.SPACE_GALAXY, BannerMotif.NEON_SYNTH_GRID, 0xFF050817, 0xFF0C1436, 0xFF142159, 0xFF60A5FA, 7, 10, 707),
            b("space_comet_trail", "Comet Tail Trajectory", BannerCategory.SPACE_GALAXY, BannerMotif.GALAXY_NEBULA, 0xFF07111A, 0xFF0F2538, 0xFF193C59, 0xFF67E8F9, 8, -35, 708),
            b("space_andromeda_veil", "Andromeda Violet Veil", BannerCategory.SPACE_GALAXY, BannerMotif.AURORA_CURTAINS, 0xFF0E081C, 0xFF1F1240, 0xFF351D6E, 0xFFA78BFA, 8, 22, 709),
            b("space_asteroid_belt", "Obsidian Asteroid Field", BannerCategory.SPACE_GALAXY, BannerMotif.FACETED_SHARDS, 0xFF0A0B0F, 0xFF161822, 0xFF232738, 0xFF94A3B8, 9, 42, 710),

            // 8. CYBERPUNK (10)
            b("cyber_night_city", "Nightfall Metro Skyline", BannerCategory.CYBERPUNK, BannerMotif.CYBER_SKYLINE, 0xFF0A0817, 0xFF181136, 0xFF2C1B5E, 0xFF22D3EE, 9, 0, 801),
            b("cyber_rain_alley", "Neon Rain Verticals", BannerCategory.CYBERPUNK, BannerMotif.CYBER_SKYLINE, 0xFF0C0714, 0xFF210F33, 0xFF3B1657, 0xFFF43F5E, 8, 0, 802),
            b("cyber_hud_reticle", "HUD Targeting Overlay", BannerCategory.CYBERPUNK, BannerMotif.ORBIT_RINGS, 0xFF061214, 0xFF0B272B, 0xFF123F45, 0xFF2DD4BF, 8, 0, 803),
            b("cyber_pcb_gold", "Gold Trace Motherboard", BannerCategory.CYBERPUNK, BannerMotif.HEX_TUNNEL, 0xFF0A100D, 0xFF13241B, 0xFF1E3B2B, 0xFFFBBF24, 9, 0, 804),
            b("cyber_quantum_core", "Quantum Lattice Core", BannerCategory.CYBERPUNK, BannerMotif.NEON_SYNTH_GRID, 0xFF0B0A1A, 0xFF1A153D, 0xFF2D2166, 0xFFC084FC, 9, 0, 805),
            b("cyber_glitch_district", "District 09 Glitch", BannerCategory.CYBERPUNK, BannerMotif.HORIZON_MINIMAL, 0xFF120814, 0xFF260F29, 0xFF3E1642, 0xFFFB7185, 8, 0, 806),
            b("cyber_chrome_spire", "Chrome Megastructure", BannerCategory.CYBERPUNK, BannerMotif.CYBER_SKYLINE, 0xFF0E1217, 0xFF1C242E, 0xFF2C394A, 0xFF38BDF8, 8, 0, 807),
            b("cyber_holo_tower", "Hologram Conduit", BannerCategory.CYBERPUNK, BannerMotif.ORIGAMI_FOLDS, 0xFF090F1A, 0xFF13223D, 0xFF1F3866, 0xFF67E8F9, 8, 28, 808),
            b("cyber_mech_seam", "Mech Armor Seam Plate", BannerCategory.CYBERPUNK, BannerMotif.FACETED_SHARDS, 0xFF121214, 0xFF242429, 0xFF383842, 0xFFF97316, 7, -15, 809),
            b("cyber_synth_tower", "Synth Tower Horizon", BannerCategory.CYBERPUNK, BannerMotif.NEON_SYNTH_GRID, 0xFF14071E, 0xFF2E0D47, 0xFF4D1378, 0xFF34D399, 8, 0, 810),

            // 9. ELEGANT GRADIENTS (10)
            b("grad_obsidian_twilight", "Obsidian Twilight Silk", BannerCategory.ELEGANT_GRADIENTS, BannerMotif.TOPOGRAPHY_LINES, 0xFF110F1D, 0xFF241B42, 0xFF3A286B, 0xFFA78BFA, 4, 25, 901),
            b("grad_sapphire_bloom", "Midnight Sapphire Bloom", BannerCategory.ELEGANT_GRADIENTS, BannerMotif.AURORA_CURTAINS, 0xFF0A1224, 0xFF14274E, 0xFF1E3E7D, 0xFF60A5FA, 5, 18, 902),
            b("grad_champagne_dusk", "Champagne Sunset Glow", BannerCategory.ELEGANT_GRADIENTS, BannerMotif.HORIZON_MINIMAL, 0xFF1F1218, 0xFF40202C, 0xFF6B3242, 0xFFFDE68A, 3, 20, 903),
            b("grad_arctic_pearl", "Arctic Pearl Mist", BannerCategory.ELEGANT_GRADIENTS, BannerMotif.MARBLE_VEINS, 0xFF101921, 0xFF1E3040, 0xFF2D4861, 0xFFBAE6FD, 4, 15, 904),
            b("grad_emerald_fade", "Velvet Emerald Fade", BannerCategory.ELEGANT_GRADIENTS, BannerMotif.AURORA_CURTAINS, 0xFF081915, 0xFF0E332B, 0xFF164F42, 0xFF34D399, 4, -18, 905),
            b("grad_rose_quartz", "Rose Quartz Haze", BannerCategory.ELEGANT_GRADIENTS, BannerMotif.MARBLE_VEINS, 0xFF1E1019, 0xFF3B1B30, 0xFF5C264A, 0xFFF9A8D4, 4, 30, 906),
            b("grad_copper_dawn", "Burnished Copper Silk", BannerCategory.ELEGANT_GRADIENTS, BannerMotif.ORIGAMI_FOLDS, 0xFF1C100B, 0xFF381F13, 0xFF59301C, 0xFFFDBA74, 4, 12, 907),
            b("grad_indigo_vignette", "Deep Indigo Vignette", BannerCategory.ELEGANT_GRADIENTS, BannerMotif.ORBIT_RINGS, 0xFF0B0E1D, 0xFF181F42, 0xFF27326B, 0xFF818CF8, 3, 0, 908),
            b("grad_moonstone", "Moonstone Velvet", BannerCategory.ELEGANT_GRADIENTS, BannerMotif.HORIZON_MINIMAL, 0xFF14161D, 0xFF232736, 0xFF343A52, 0xFFCBD5E1, 3, -12, 909),
            b("grad_obsidian_aurora", "Royal Amethyst Silk", BannerCategory.ELEGANT_GRADIENTS, BannerMotif.AURORA_CURTAINS, 0xFF140D1E, 0xFF291840, 0xFF422469, 0xFFE879F9, 5, 22, 910),

            // 10. CLASSICAL CHESS (10)
            b("cls_mahogany_inlay", "Mahogany Board Inlay", BannerCategory.CLASSICAL_CHESS, BannerMotif.CHECKERED_PERSPECTIVE, 0xFF1C100A, 0xFF361E11, 0xFF522D1A, 0xFFD97706, 7, 12, 1001),
            b("cls_carrara_marble", "Carrara & Slate Marble", BannerCategory.CLASSICAL_CHESS, BannerMotif.MARBLE_VEINS, 0xFF181A1C, 0xFF2A2E33, 0xFF3E444D, 0xFFF1F5F9, 7, 22, 1002),
            b("cls_tournament_baize", "Clubroom Green Baize", BannerCategory.CLASSICAL_CHESS, BannerMotif.CHECKERED_PERSPECTIVE, 0xFF0B1C14, 0xFF143324, 0xFF1F4F38, 0xFF86EFAC, 8, 8, 1003),
            b("cls_walnut_library", "Walnut Study Panels", BannerCategory.CLASSICAL_CHESS, BannerMotif.QUILTED_LUXURY, 0xFF17110C, 0xFF2B1F16, 0xFF422F21, 0xFFFDE047, 6, 0, 1004),
            b("cls_staunton_bronze", "Antique Staunton Brass", BannerCategory.CLASSICAL_CHESS, BannerMotif.KING_SILHOUETTE, 0xFF18130D, 0xFF302418, 0xFF4A3724, 0xFFFBBF24, 6, 0, 1005),
            b("cls_ivory_ebony", "Ivory & Ebony Manuscript", BannerCategory.CLASSICAL_CHESS, BannerMotif.HORIZON_MINIMAL, 0xFF121210, 0xFF22221E, 0xFF34342D, 0xFFE7E5E4, 5, 0, 1006),
            b("cls_royal_heraldry", "Imperial Heraldic Stripe", BannerCategory.CLASSICAL_CHESS, BannerMotif.ART_DECO_FAN, 0xFF1A0F12, 0xFF331B22, 0xFF522834, 0xFFFDE68A, 7, 0, 1007),
            b("cls_vintage_brass", "Grandmaster Brass Dial", BannerCategory.CLASSICAL_CHESS, BannerMotif.ORBIT_RINGS, 0xFF17140E, 0xFF2B2418, 0xFF423724, 0xFFD97706, 6, 0, 1008),
            b("cls_slate_notation", "Tournament Ledger Slate", BannerCategory.CLASSICAL_CHESS, BannerMotif.TOPOGRAPHY_LINES, 0xFF121518, 0xFF20252B, 0xFF2F3740, 0xFFCBD5E1, 6, 4, 1009),
            b("cls_emerald_onyx", "Malachite & Onyx Board", BannerCategory.CLASSICAL_CHESS, BannerMotif.MARBLE_VEINS, 0xFF0A1712, 0xFF122E24, 0xFF1C4737, 0xFF6EE7B7, 8, -24, 1010),

            // 11. ARTISTIC (8)
            b("art_zen_ink", "Sumi-e Ink Brushstroke", BannerCategory.ARTISTIC, BannerMotif.BRUSH_STAINED_GLASS, 0xFF121214, 0xFF222228, 0xFF34343E, 0xFFF8FAFC, 6, 15, 1101),
            b("art_rose_cathedral", "Cathedral Stained Glass", BannerCategory.ARTISTIC, BannerMotif.BRUSH_STAINED_GLASS, 0xFF160E24, 0xFF2E1747, 0xFF4E1E6B, 0xFFF59E0B, 9, 0, 1102),
            b("art_cubist_board", "Cubist Chess Collage", BannerCategory.ARTISTIC, BannerMotif.FACETED_SHARDS, 0xFF1A1412, 0xFF36241E, 0xFF573528, 0xFF38BDF8, 8, 35, 1103),
            b("art_watercolor_indigo", "Indigo Wash & Gold Leaf", BannerCategory.ARTISTIC, BannerMotif.MARBLE_VEINS, 0xFF0E1324, 0xFF1B2447, 0xFF2B386E, 0xFFFDE047, 7, -20, 1104),
            b("art_woodblock_wave", "Woodblock Crest Tide", BannerCategory.ARTISTIC, BannerMotif.TOPOGRAPHY_LINES, 0xFF0B1826, 0xFF132D47, 0xFF1E466E, 0xFFBAE6FD, 8, 12, 1105),
            b("art_charcoal_hatch", "Charcoal Etching", BannerCategory.ARTISTIC, BannerMotif.ORIGAMI_FOLDS, 0xFF131313, 0xFF212121, 0xFF303030, 0xFFD4D4D8, 7, 45, 1106),
            b("art_mosaic_tess", "Byzantine Mosaic", BannerCategory.ARTISTIC, BannerMotif.HEX_TUNNEL, 0xFF1C130C, 0xFF382414, 0xFF59381D, 0xFF2DD4BF, 8, 18, 1107),
            b("art_chiaroscuro", "Chiaroscuro Spotlight", BannerCategory.ARTISTIC, BannerMotif.KING_SILHOUETTE, 0xFF0B0A0E, 0xFF1D1824, 0xFF33283D, 0xFFF9A8D4, 6, -12, 1108),

            // 12. SEASONAL EVENTS (Christmas 2026 & New Year 2027)
            b("event_xmas_2026", "Christmas Festival 2026", BannerCategory.CHESS_THEMES, BannerMotif.AURORA_CURTAINS, 0xFF0C2B1E, 0xFF164A34, 0xFF7F1D1D, 0xFFFDE047, 8, 15, 2026),
            b("event_ny_2027", "New Year 2027 Fireworks", BannerCategory.DARK_LUXURY, BannerMotif.ART_DECO_FAN, 0xFF090A1A, 0xFF1F1640, 0xFF3B245C, 0xFFF59E0B, 9, 0, 2027),
        )

    fun byId(id: String): ProfileBannerDef =
        all.firstOrNull { it.id == id }
            ?: legacyAlias(id)
            ?: all.first()

    fun byCategory(category: BannerCategory?): List<ProfileBannerDef> =
        if (category == null) all else all.filter { it.category == category }

    fun search(query: String, category: BannerCategory? = null): List<ProfileBannerDef> {
        val base = byCategory(category)
        val q = query.trim().lowercase()
        if (q.isBlank()) return base
        return base.filter { it.name.lowercase().contains(q) || it.category.label.lowercase().contains(q) }
    }

    private fun legacyAlias(id: String): ProfileBannerDef? =
        when (id) {
            "obsidian_gradient" -> all.firstOrNull { it.id == "chess_vault" }
            "cyber_indigo" -> all.firstOrNull { it.id == "cyber_night_city" }
            "sakura_twilight" -> all.firstOrNull { it.id == "nat_sakura_mist" }
            "emerald_sanctum" -> all.firstOrNull { it.id == "lux_emerald_vault" }
            "crimson_eclipse" -> all.firstOrNull { it.id == "chess_mate_matrix" }
            "clean_slate" -> all.firstOrNull { it.id == "min_horizon" }
            else -> null
        }
}
