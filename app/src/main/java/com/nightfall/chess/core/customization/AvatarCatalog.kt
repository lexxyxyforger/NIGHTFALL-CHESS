package com.nightfall.chess.core.customization

enum class AvatarCategory(val label: String) {
    REALISTIC_MALE("Male Portraits"),
    REALISTIC_FEMALE("Female Portraits"),
    PROFESSIONAL("Professional"),
    CASUAL("Casual"),
    ANIME_INSPIRED("Anime"),
    MINIMALIST("Minimalist"),
    CHESS_THEMED("Chess Icons"),
    FANTASY("Fantasy"),
    DARK_LUXURY("Dark Luxury"),
    ARTISTIC("Artistic"),
}

enum class HairStyle {
    SHORT_FADE,
    SIDE_PART,
    BUZZ,
    CURLY_TOP,
    WAVY_LONG,
    BOB_CUT,
    HIGH_BUN,
    BRAIDS,
    HIJAB_DRAPE,
    SPIKED_ANIME,
    SWEEPING_BANGS,
    CROWN_SILHOUETTE,
}

enum class OutfitStyle {
    SUIT_TIE,
    BLAZER_TURTLENECK,
    HOODIE,
    COLLARED_SHIRT,
    KNIT_SWEATER,
    ACADEMY_UNIFORM,
    ARMOR_CLOAK,
    MINIMAL_NECK,
}

enum class EyewearStyle { NONE, ROUND, RECTANGLE, HALF_RIM, VISOR }
enum class FacialFeature { NONE, STUBBLE, FULL_BEARD, GOATEE, FRECKLES, BEAUTY_MARK, SCAR }
enum class ExpressionStyle { CALM, CONFIDENT_SMILE, FOCUSED, SERENE, WARM }

data class AvatarProfileDef(
    val id: String,
    val name: String,
    val category: AvatarCategory,
    val hairStyle: HairStyle,
    val outfitStyle: OutfitStyle,
    val skinHex: Long,
    val hairHex: Long,
    val bgHex1: Long,
    val bgHex2: Long,
    val outfitHex: Long,
    val accentHex: Long,
    val eyewear: EyewearStyle = EyewearStyle.NONE,
    val feature: FacialFeature = FacialFeature.NONE,
    val expression: ExpressionStyle = ExpressionStyle.CALM,
    val wideJaw: Boolean = true,
)

object AvatarCatalog {
    // Natural human skin tones (diverse global range)
    private const val SKIN_PORCELAIN = 0xFFF2D2C4L
    private const val SKIN_WARM_IVORY = 0xFFE8C0A8L
    private const val SKIN_OLIVE = 0xFFD9A98BL
    private const val SKIN_GOLDEN = 0xFFC88F69L
    private const val SKIN_CARAMEL = 0xFFA66E4EL
    private const val SKIN_UMBER = 0xFF7D4B34L
    private const val SKIN_ESPRESSO = 0xFF543020L

    // Hair tones
    private const val HAIR_JET = 0xFF1A1920L
    private const val HAIR_ESPRESSO = 0xFF33231DL
    private const val HAIR_CHESTNUT = 0xFF5E3A28L
    private const val HAIR_AUBURN = 0xFF7A3624L
    private const val HAIR_BLONDE = 0xFFB8925AL
    private const val HAIR_SILVER = 0xFFCBD5E1L
    private const val HAIR_VIOLET = 0xFF7C3AEDL
    private const val HAIR_NAVY = 0xFF1E3A8AL
    private const val HAIR_CRIMSON = 0xFF991B1BL

    private fun a(
        id: String,
        name: String,
        cat: AvatarCategory,
        hair: HairStyle,
        outfit: OutfitStyle,
        skin: Long,
        hairCol: Long,
        bg1: Long,
        bg2: Long,
        outfitCol: Long,
        accent: Long,
        eye: EyewearStyle = EyewearStyle.NONE,
        feat: FacialFeature = FacialFeature.NONE,
        expr: ExpressionStyle = ExpressionStyle.CALM,
        wideJaw: Boolean = true,
    ) = AvatarProfileDef(id, name, cat, hair, outfit, skin, hairCol, bg1, bg2, outfitCol, accent, eye, feat, expr, wideJaw)

    val all: List<AvatarProfileDef> =
        listOf(
            // 1. REALISTIC MALE PORTRAITS (18)
            a("m_alex_v", "Alexander Mercer", AvatarCategory.REALISTIC_MALE, HairStyle.SIDE_PART, OutfitStyle.SUIT_TIE, SKIN_WARM_IVORY, HAIR_ESPRESSO, 0xFF1E293B, 0xFF334155, 0xFF1F2937, 0xFF60A5FA, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CONFIDENT_SMILE, true),
            a("m_marcus_j", "Marcus Jennings", AvatarCategory.REALISTIC_MALE, HairStyle.BUZZ, OutfitStyle.BLAZER_TURTLENECK, SKIN_UMBER, HAIR_JET, 0xFF1B1926, 0xFF2E2942, 0xFF18181B, 0xFFC4B5FD, EyewearStyle.RECTANGLE, FacialFeature.STUBBLE, ExpressionStyle.CALM, true),
            a("m_kenji_t", "Kenji Takahashi", AvatarCategory.REALISTIC_MALE, HairStyle.SHORT_FADE, OutfitStyle.COLLARED_SHIRT, SKIN_WARM_IVORY, HAIR_JET, 0xFF0F172A, 0xFF1E293B, 0xFFE2E8F0, 0xFF38BDF8, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.FOCUSED, true),
            a("m_mateo_r", "Mateo Rivera", AvatarCategory.REALISTIC_MALE, HairStyle.CURLY_TOP, OutfitStyle.KNIT_SWEATER, SKIN_GOLDEN, HAIR_ESPRESSO, 0xFF261C15, 0xFF3D2C20, 0xFF475569, 0xFFF59E0B, EyewearStyle.NONE, FacialFeature.STUBBLE, ExpressionStyle.WARM, true),
            a("m_tariq_h", "Tariq Al-Mansoor", AvatarCategory.REALISTIC_MALE, HairStyle.SHORT_FADE, OutfitStyle.SUIT_TIE, SKIN_OLIVE, HAIR_JET, 0xFF121821, 0xFF1F2D3D, 0xFF0F172A, 0xFF2DD4BF, EyewearStyle.NONE, FacialFeature.FULL_BEARD, ExpressionStyle.CONFIDENT_SMILE, true),
            a("m_henrik_s", "Henrik Solberg", AvatarCategory.REALISTIC_MALE, HairStyle.SIDE_PART, OutfitStyle.KNIT_SWEATER, SKIN_PORCELAIN, HAIR_BLONDE, 0xFF141E24, 0xFF22343D, 0xFF334155, 0xFF94A3B8, EyewearStyle.ROUND, FacialFeature.NONE, ExpressionStyle.SERENE, true),
            a("m_devon_k", "Devon Brooks", AvatarCategory.REALISTIC_MALE, HairStyle.BRAIDS, OutfitStyle.HOODIE, SKIN_ESPRESSO, HAIR_JET, 0xFF1D152B, 0xFF33224A, 0xFF374151, 0xFFA78BFA, EyewearStyle.NONE, FacialFeature.GOATEE, ExpressionStyle.CONFIDENT_SMILE, true),
            a("m_arjun_p", "Arjun Patel", AvatarCategory.REALISTIC_MALE, HairStyle.SHORT_FADE, OutfitStyle.COLLARED_SHIRT, SKIN_CARAMEL, HAIR_JET, 0xFF13211D, 0xFF1E3830, 0xFFF1F5F9, 0xFF10B981, EyewearStyle.HALF_RIM, FacialFeature.STUBBLE, ExpressionStyle.FOCUSED, true),
            a("m_daniel_c", "Daniel Cho", AvatarCategory.REALISTIC_MALE, HairStyle.SWEEPING_BANGS, OutfitStyle.BLAZER_TURTLENECK, SKIN_WARM_IVORY, HAIR_JET, 0xFF161824, 0xFF282B3E, 0xFF1E293B, 0xFF818CF8, EyewearStyle.ROUND, FacialFeature.NONE, ExpressionStyle.CALM, true),
            a("m_lucas_b", "Lucas Bernard", AvatarCategory.REALISTIC_MALE, HairStyle.CURLY_TOP, OutfitStyle.COLLARED_SHIRT, SKIN_PORCELAIN, HAIR_AUBURN, 0xFF241712, 0xFF3B241B, 0xFF1E3A8A, 0xFFFDBA74, EyewearStyle.NONE, FacialFeature.FRECKLES, ExpressionStyle.WARM, true),
            a("m_viktor_n", "Viktor Novak", AvatarCategory.REALISTIC_MALE, HairStyle.BUZZ, OutfitStyle.SUIT_TIE, SKIN_WARM_IVORY, HAIR_SILVER, 0xFF141418, 0xFF26262E, 0xFF111827, 0xFFFDE047, EyewearStyle.NONE, FacialFeature.FULL_BEARD, ExpressionStyle.FOCUSED, true),
            a("m_samuel_o", "Samuel Okafor", AvatarCategory.REALISTIC_MALE, HairStyle.BUZZ, OutfitStyle.BLAZER_TURTLENECK, SKIN_ESPRESSO, HAIR_JET, 0xFF1A1610, 0xFF332A1E, 0xFF1E293B, 0xFFFBBF24, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CONFIDENT_SMILE, true),
            a("m_roman_k", "Roman Kovacs", AvatarCategory.REALISTIC_MALE, HairStyle.SIDE_PART, OutfitStyle.COLLARED_SHIRT, SKIN_OLIVE, HAIR_CHESTNUT, 0xFF17131D, 0xFF2C2238, 0xFF334155, 0xFFFB7185, EyewearStyle.RECTANGLE, FacialFeature.GOATEE, ExpressionStyle.CALM, true),
            a("m_noah_f", "Noah Feldman", AvatarCategory.REALISTIC_MALE, HairStyle.CURLY_TOP, OutfitStyle.HOODIE, SKIN_WARM_IVORY, HAIR_CHESTNUT, 0xFF121C24, 0xFF1F3240, 0xFF1F2937, 0xFF38BDF8, EyewearStyle.NONE, FacialFeature.STUBBLE, ExpressionStyle.WARM, true),
            a("m_omar_z", "Omar Zayed", AvatarCategory.REALISTIC_MALE, HairStyle.SHORT_FADE, OutfitStyle.KNIT_SWEATER, SKIN_GOLDEN, HAIR_JET, 0xFF121B1A, 0xFF1D302D, 0xFF475569, 0xFF34D399, EyewearStyle.NONE, FacialFeature.FULL_BEARD, ExpressionStyle.CALM, true),
            a("m_enzo_l", "Enzo Lombardi", AvatarCategory.REALISTIC_MALE, HairStyle.SIDE_PART, OutfitStyle.BLAZER_TURTLENECK, SKIN_OLIVE, HAIR_ESPRESSO, 0xFF1D1318, 0xFF36212C, 0xFF18181B, 0xFFF43F5E, EyewearStyle.NONE, FacialFeature.STUBBLE, ExpressionStyle.CONFIDENT_SMILE, true),
            a("m_david_w", "David Whitaker", AvatarCategory.REALISTIC_MALE, HairStyle.SHORT_FADE, OutfitStyle.SUIT_TIE, SKIN_PORCELAIN, HAIR_SILVER, 0xFF111622, 0xFF1E2940, 0xFF0F172A, 0xFF94A3B8, EyewearStyle.HALF_RIM, FacialFeature.NONE, ExpressionStyle.SERENE, true),
            a("m_kofi_a", "Kofi Mensah", AvatarCategory.REALISTIC_MALE, HairStyle.CURLY_TOP, OutfitStyle.COLLARED_SHIRT, SKIN_UMBER, HAIR_JET, 0xFF0E1B16, 0xFF173026, 0xFFE2E8F0, 0xFF10B981, EyewearStyle.ROUND, FacialFeature.NONE, ExpressionStyle.WARM, true),

            // 2. REALISTIC FEMALE PORTRAITS (18)
            a("f_claire_d", "Claire Dubois", AvatarCategory.REALISTIC_FEMALE, HairStyle.BOB_CUT, OutfitStyle.BLAZER_TURTLENECK, SKIN_PORCELAIN, HAIR_CHESTNUT, 0xFF1D1526, 0xFF332345, 0xFF1E293B, 0xFFC084FC, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CONFIDENT_SMILE, false),
            a("f_amara_n", "Amara Nwosu", AvatarCategory.REALISTIC_FEMALE, HairStyle.BRAIDS, OutfitStyle.SUIT_TIE, SKIN_ESPRESSO, HAIR_JET, 0xFF19131C, 0xFF2E2036, 0xFF1F2937, 0xFFF59E0B, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CONFIDENT_SMILE, false),
            a("f_yuna_k", "Yuna Kobayashi", AvatarCategory.REALISTIC_FEMALE, HairStyle.WAVY_LONG, OutfitStyle.KNIT_SWEATER, SKIN_WARM_IVORY, HAIR_JET, 0xFF121824, 0xFF1F2A40, 0xFF475569, 0xFF38BDF8, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.SERENE, false),
            a("f_sofia_m", "Sofia Morales", AvatarCategory.REALISTIC_FEMALE, HairStyle.HIGH_BUN, OutfitStyle.COLLARED_SHIRT, SKIN_GOLDEN, HAIR_ESPRESSO, 0xFF211419, 0xFF3D232E, 0xFFF1F5F9, 0xFFF472B6, EyewearStyle.NONE, FacialFeature.BEAUTY_MARK, ExpressionStyle.WARM, false),
            a("f_nadia_s", "Nadia Al-Sayed", AvatarCategory.REALISTIC_FEMALE, HairStyle.HIJAB_DRAPE, OutfitStyle.BLAZER_TURTLENECK, SKIN_OLIVE, 0xFF2A2444, 0xFF101822, 0xFF1B2B3D, 0xFF1E293B, 0xFF2DD4BF, EyewearStyle.ROUND, FacialFeature.NONE, ExpressionStyle.SERENE, false),
            a("f_freya_l", "Freya Lindqvist", AvatarCategory.REALISTIC_FEMALE, HairStyle.WAVY_LONG, OutfitStyle.KNIT_SWEATER, SKIN_PORCELAIN, HAIR_BLONDE, 0xFF11181F, 0xFF1D2C38, 0xFF334155, 0xFF7DD3FC, EyewearStyle.NONE, FacialFeature.FRECKLES, ExpressionStyle.WARM, false),
            a("f_meera_i", "Meera Iyer", AvatarCategory.REALISTIC_FEMALE, HairStyle.BRAIDS, OutfitStyle.COLLARED_SHIRT, SKIN_CARAMEL, HAIR_JET, 0xFF1B1221, 0xFF331F40, 0xFFE2E8F0, 0xFFE879F9, EyewearStyle.HALF_RIM, FacialFeature.NONE, ExpressionStyle.FOCUSED, false),
            a("f_elena_p", "Elena Petrova", AvatarCategory.REALISTIC_FEMALE, HairStyle.HIGH_BUN, OutfitStyle.SUIT_TIE, SKIN_PORCELAIN, HAIR_ESPRESSO, 0xFF17131B, 0xFF2C2336, 0xFF111827, 0xFF818CF8, EyewearStyle.RECTANGLE, FacialFeature.NONE, ExpressionStyle.FOCUSED, false),
            a("f_zara_b", "Zara Bennett", AvatarCategory.REALISTIC_FEMALE, HairStyle.CURLY_TOP, OutfitStyle.HOODIE, SKIN_UMBER, HAIR_CHESTNUT, 0xFF141C19, 0xFF22332C, 0xFF374151, 0xFF34D399, EyewearStyle.NONE, FacialFeature.FRECKLES, ExpressionStyle.CONFIDENT_SMILE, false),
            a("f_hannah_g", "Hannah Gallagher", AvatarCategory.REALISTIC_FEMALE, HairStyle.BOB_CUT, OutfitStyle.KNIT_SWEATER, SKIN_PORCELAIN, HAIR_AUBURN, 0xFF1B1312, 0xFF33221F, 0xFF1E3A8A, 0xFFFDBA74, EyewearStyle.ROUND, FacialFeature.FRECKLES, ExpressionStyle.WARM, false),
            a("f_minji_p", "Min-ji Park", AvatarCategory.REALISTIC_FEMALE, HairStyle.BOB_CUT, OutfitStyle.COLLARED_SHIRT, SKIN_WARM_IVORY, HAIR_JET, 0xFF131521, 0xFF232840, 0xFFF8FAFC, 0xFFA78BFA, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CALM, false),
            a("f_camila_s", "Camila Silva", AvatarCategory.REALISTIC_FEMALE, HairStyle.WAVY_LONG, OutfitStyle.HOODIE, SKIN_GOLDEN, HAIR_ESPRESSO, 0xFF1E1310, 0xFF38221C, 0xFF475569, 0xFFF59E0B, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CONFIDENT_SMILE, false),
            a("f_leila_f", "Leila Farouk", AvatarCategory.REALISTIC_FEMALE, HairStyle.HIJAB_DRAPE, OutfitStyle.COLLARED_SHIRT, SKIN_CARAMEL, 0xFF4C1D3D, 0xFF18111F, 0xFF2D1E3D, 0xFF1E293B, 0xFFF9A8D4, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.WARM, false),
            a("f_ingrid_v", "Ingrid Vestergaard", AvatarCategory.REALISTIC_FEMALE, HairStyle.HIGH_BUN, OutfitStyle.BLAZER_TURTLENECK, SKIN_PORCELAIN, HAIR_SILVER, 0xFF10151C, 0xFF1D2736, 0xFF1F2937, 0xFF94A3B8, EyewearStyle.HALF_RIM, FacialFeature.NONE, ExpressionStyle.SERENE, false),
            a("f_simone_w", "Simone Washington", AvatarCategory.REALISTIC_FEMALE, HairStyle.CURLY_TOP, OutfitStyle.SUIT_TIE, SKIN_ESPRESSO, HAIR_JET, 0xFF1A111D, 0xFF311E38, 0xFF0F172A, 0xFFFBBF24, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CONFIDENT_SMILE, false),
            a("f_valeria_c", "Valeria Conti", AvatarCategory.REALISTIC_FEMALE, HairStyle.WAVY_LONG, OutfitStyle.BLAZER_TURTLENECK, SKIN_OLIVE, HAIR_CHESTNUT, 0xFF1B1016, 0xFF361D2A, 0xFF18181B, 0xFFFB7185, EyewearStyle.NONE, FacialFeature.BEAUTY_MARK, ExpressionStyle.CALM, false),
            a("f_lin_z", "Lin Zhou", AvatarCategory.REALISTIC_FEMALE, HairStyle.HIGH_BUN, OutfitStyle.KNIT_SWEATER, SKIN_WARM_IVORY, HAIR_JET, 0xFF0F181D, 0xFF1A2C36, 0xFF334155, 0xFF22D3EE, EyewearStyle.ROUND, FacialFeature.NONE, ExpressionStyle.FOCUSED, false),
            a("f_maya_t", "Maya Thomas", AvatarCategory.REALISTIC_FEMALE, HairStyle.BRAIDS, OutfitStyle.HOODIE, SKIN_UMBER, HAIR_ESPRESSO, 0xFF15121F, 0xFF26203B, 0xFF374151, 0xFF8B5CF6, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.WARM, false),

            // 3. PROFESSIONAL PORTRAITS (12)
            a("pro_exec_1", "Director Julian Vance", AvatarCategory.PROFESSIONAL, HairStyle.SIDE_PART, OutfitStyle.SUIT_TIE, SKIN_WARM_IVORY, HAIR_SILVER, 0xFF12151C, 0xFF222836, 0xFF0F172A, 0xFFF59E0B, EyewearStyle.HALF_RIM, FacialFeature.NONE, ExpressionStyle.CONFIDENT_SMILE, true),
            a("pro_exec_2", "Dr. Maya Lin", AvatarCategory.PROFESSIONAL, HairStyle.BOB_CUT, OutfitStyle.SUIT_TIE, SKIN_WARM_IVORY, HAIR_JET, 0xFF101720, 0xFF1B2938, 0xFF1E293B, 0xFF38BDF8, EyewearStyle.RECTANGLE, FacialFeature.NONE, ExpressionStyle.CONFIDENT_SMILE, false),
            a("pro_exec_3", "Arbiter Gabriel Cruz", AvatarCategory.PROFESSIONAL, HairStyle.SHORT_FADE, OutfitStyle.SUIT_TIE, SKIN_GOLDEN, HAIR_ESPRESSO, 0xFF14181C, 0xFF232C33, 0xFF111827, 0xFF34D399, EyewearStyle.NONE, FacialFeature.FULL_BEARD, ExpressionStyle.SERENE, true),
            a("pro_exec_4", "Prof. Evelyn Ward", AvatarCategory.PROFESSIONAL, HairStyle.HIGH_BUN, OutfitStyle.BLAZER_TURTLENECK, SKIN_PORCELAIN, HAIR_BLONDE, 0xFF16131E, 0xFF292238, 0xFF1F2937, 0xFFC4B5FD, EyewearStyle.ROUND, FacialFeature.NONE, ExpressionStyle.WARM, false),
            a("pro_exec_5", "Analyst Derek Mensah", AvatarCategory.PROFESSIONAL, HairStyle.BUZZ, OutfitStyle.SUIT_TIE, SKIN_ESPRESSO, HAIR_JET, 0xFF0E151B, 0xFF192633, 0xFF0F172A, 0xFF60A5FA, EyewearStyle.RECTANGLE, FacialFeature.STUBBLE, ExpressionStyle.FOCUSED, true),
            a("pro_exec_6", "Curator Astrid Holm", AvatarCategory.PROFESSIONAL, HairStyle.WAVY_LONG, OutfitStyle.SUIT_TIE, SKIN_PORCELAIN, HAIR_CHESTNUT, 0xFF17161B, 0xFF292730, 0xFF18181B, 0xFFE2E8F0, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CONFIDENT_SMILE, false),
            a("pro_exec_7", "Coach Victor Alverez", AvatarCategory.PROFESSIONAL, HairStyle.SIDE_PART, OutfitStyle.BLAZER_TURTLENECK, SKIN_OLIVE, HAIR_ESPRESSO, 0xFF141219, 0xFF24202E, 0xFF1E293B, 0xFFA78BFA, EyewearStyle.NONE, FacialFeature.GOATEE, ExpressionStyle.CALM, true),
            a("pro_exec_8", "Strategist Hana Sato", AvatarCategory.PROFESSIONAL, HairStyle.HIGH_BUN, OutfitStyle.COLLARED_SHIRT, SKIN_WARM_IVORY, HAIR_JET, 0xFF11181C, 0xFF1E2C33, 0xFFF1F5F9, 0xFF2DD4BF, EyewearStyle.HALF_RIM, FacialFeature.NONE, ExpressionStyle.FOCUSED, false),
            a("pro_exec_9", "Architect Liam Reid", AvatarCategory.PROFESSIONAL, HairStyle.SHORT_FADE, OutfitStyle.BLAZER_TURTLENECK, SKIN_PORCELAIN, HAIR_AUBURN, 0xFF181412, 0xFF2D2420, 0xFF334155, 0xFFFDBA74, EyewearStyle.ROUND, FacialFeature.NONE, ExpressionStyle.SERENE, true),
            a("pro_exec_10", "Journalist Priya Nair", AvatarCategory.PROFESSIONAL, HairStyle.WAVY_LONG, OutfitStyle.BLAZER_TURTLENECK, SKIN_CARAMEL, HAIR_JET, 0xFF19121C, 0xFF2E2036, 0xFF1F2937, 0xFFF472B6, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.WARM, false),
            a("pro_exec_11", "FIDE Arbiter Anton", AvatarCategory.PROFESSIONAL, HairStyle.BUZZ, OutfitStyle.SUIT_TIE, SKIN_OLIVE, HAIR_SILVER, 0xFF111317, 0xFF1F232B, 0xFF0F172A, 0xFFFDE047, EyewearStyle.RECTANGLE, FacialFeature.FULL_BEARD, ExpressionStyle.CALM, true),
            a("pro_exec_12", "Commentator Nora", AvatarCategory.PROFESSIONAL, HairStyle.BOB_CUT, OutfitStyle.SUIT_TIE, SKIN_UMBER, HAIR_JET, 0xFF13191B, 0xFF212D30, 0xFF18181B, 0xFF22D3EE, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CONFIDENT_SMILE, false),

            // 4. CASUAL PORTRAITS (12)
            a("cas_1", "Owen Cooper", AvatarCategory.CASUAL, HairStyle.CURLY_TOP, OutfitStyle.HOODIE, SKIN_PORCELAIN, HAIR_BLONDE, 0xFF11212B, 0xFF1D394A, 0xFF475569, 0xFF38BDF8, EyewearStyle.NONE, FacialFeature.FRECKLES, ExpressionStyle.WARM, true),
            a("cas_2", "Mia Morales", AvatarCategory.CASUAL, HairStyle.HIGH_BUN, OutfitStyle.KNIT_SWEATER, SKIN_GOLDEN, HAIR_ESPRESSO, 0xFF241612, 0xFF422720, 0xFF7C3AED, 0xFFFDE68A, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CONFIDENT_SMILE, false),
            a("cas_3", "Jaden Carter", AvatarCategory.CASUAL, HairStyle.SHORT_FADE, OutfitStyle.HOODIE, SKIN_UMBER, HAIR_JET, 0xFF121824, 0xFF1F2B40, 0xFF1E3A8A, 0xFF60A5FA, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.WARM, true),
            a("cas_4", "Chloe Martin", AvatarCategory.CASUAL, HairStyle.BOB_CUT, OutfitStyle.KNIT_SWEATER, SKIN_WARM_IVORY, HAIR_AUBURN, 0xFF141F1B, 0xFF22362E, 0xFF334155, 0xFF34D399, EyewearStyle.ROUND, FacialFeature.NONE, ExpressionStyle.SERENE, false),
            a("cas_5", "Leo Zhang", AvatarCategory.CASUAL, HairStyle.SWEEPING_BANGS, OutfitStyle.HOODIE, SKIN_WARM_IVORY, HAIR_JET, 0xFF171326, 0xFF2A2047, 0xFF1F2937, 0xFFA78BFA, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CALM, true),
            a("cas_6", "Aisha Bello", AvatarCategory.CASUAL, HairStyle.BRAIDS, OutfitStyle.COLLARED_SHIRT, SKIN_ESPRESSO, HAIR_JET, 0xFF21160F, 0xFF3B2619, 0xFFF1F5F9, 0xFFF59E0B, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CONFIDENT_SMILE, false),
            a("cas_7", "Samir Haddad", AvatarCategory.CASUAL, HairStyle.CURLY_TOP, OutfitStyle.KNIT_SWEATER, SKIN_OLIVE, HAIR_ESPRESSO, 0xFF0E1B1A, 0xFF18302E, 0xFF374151, 0xFF2DD4BF, EyewearStyle.NONE, FacialFeature.STUBBLE, ExpressionStyle.WARM, true),
            a("cas_8", "Zoe Lindner", AvatarCategory.CASUAL, HairStyle.WAVY_LONG, OutfitStyle.HOODIE, SKIN_PORCELAIN, HAIR_CHESTNUT, 0xFF21121B, 0xFF3D1F32, 0xFF475569, 0xFFF472B6, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.WARM, false),
            a("cas_9", "Eliot Grant", AvatarCategory.CASUAL, HairStyle.SIDE_PART, OutfitStyle.COLLARED_SHIRT, SKIN_WARM_IVORY, HAIR_CHESTNUT, 0xFF14181F, 0xFF222A38, 0xFFE2E8F0, 0xFF818CF8, EyewearStyle.RECTANGLE, FacialFeature.NONE, ExpressionStyle.CALM, true),
            a("cas_10", "Tessa Vega", AvatarCategory.CASUAL, HairStyle.HIGH_BUN, OutfitStyle.HOODIE, SKIN_CARAMEL, HAIR_JET, 0xFF1B1218, 0xFF33202D, 0xFF1E293B, 0xFFFB7185, EyewearStyle.NONE, FacialFeature.BEAUTY_MARK, ExpressionStyle.CONFIDENT_SMILE, false),
            a("cas_11", "Benny Kim", AvatarCategory.CASUAL, HairStyle.SHORT_FADE, OutfitStyle.KNIT_SWEATER, SKIN_WARM_IVORY, HAIR_JET, 0xFF121C16, 0xFF1E3024, 0xFF334155, 0xFF4ADE80, EyewearStyle.ROUND, FacialFeature.NONE, ExpressionStyle.WARM, true),
            a("cas_12", "Ruby Foster", AvatarCategory.CASUAL, HairStyle.CURLY_TOP, OutfitStyle.KNIT_SWEATER, SKIN_PORCELAIN, HAIR_BLONDE, 0xFF1B1626, 0xFF302645, 0xFF475569, 0xFFC084FC, EyewearStyle.NONE, FacialFeature.FRECKLES, ExpressionStyle.CONFIDENT_SMILE, false),

            // 5. ANIME-INSPIRED PORTRAITS (14)
            a("ani_ren_k", "Ren Kurosawa", AvatarCategory.ANIME_INSPIRED, HairStyle.SPIKED_ANIME, OutfitStyle.ACADEMY_UNIFORM, SKIN_PORCELAIN, HAIR_JET, 0xFF110D22, 0xFF281954, 0xFF1E1B4B, 0xFF8B5CF6, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.FOCUSED, false),
            a("ani_hikari", "Hikari Aoi", AvatarCategory.ANIME_INSPIRED, HairStyle.SWEEPING_BANGS, OutfitStyle.ACADEMY_UNIFORM, SKIN_PORCELAIN, HAIR_NAVY, 0xFF0A1626, 0xFF143152, 0xFF1E293B, 0xFF38BDF8, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.SERENE, false),
            a("ani_haruto", "Haruto焔 Flame", AvatarCategory.ANIME_INSPIRED, HairStyle.SPIKED_ANIME, OutfitStyle.ARMOR_CLOAK, SKIN_WARM_IVORY, HAIR_CRIMSON, 0xFF210A0E, 0xFF47121C, 0xFF271318, 0xFFF97316, EyewearStyle.NONE, FacialFeature.SCAR, ExpressionStyle.CONFIDENT_SMILE, true),
            a("ani_sayori", "Sayori Tsukimi", AvatarCategory.ANIME_INSPIRED, HairStyle.WAVY_LONG, OutfitStyle.ACADEMY_UNIFORM, SKIN_PORCELAIN, HAIR_SILVER, 0xFF151226, 0xFF2B2252, 0xFF312E81, 0xFFE879F9, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.SERENE, false),
            a("ani_kaito", "Kaito Shiranui", AvatarCategory.ANIME_INSPIRED, HairStyle.SWEEPING_BANGS, OutfitStyle.BLAZER_TURTLENECK, SKIN_WARM_IVORY, HAIR_VIOLET, 0xFF110B1F, 0xFF26154A, 0xFF18181B, 0xFFC084FC, EyewearStyle.RECTANGLE, FacialFeature.NONE, ExpressionStyle.CALM, true),
            a("ani_ayaka", "Ayaka Mizuki", AvatarCategory.ANIME_INSPIRED, HairStyle.BOB_CUT, OutfitStyle.ACADEMY_UNIFORM, SKIN_PORCELAIN, HAIR_NAVY, 0xFF0A1A1E, 0xFF133840, 0xFF0F172A, 0xFF22D3EE, EyewearStyle.NONE, FacialFeature.BEAUTY_MARK, ExpressionStyle.FOCUSED, false),
            a("ani_raiden", "Raiden Volt", AvatarCategory.ANIME_INSPIRED, HairStyle.SPIKED_ANIME, OutfitStyle.HOODIE, SKIN_WARM_IVORY, HAIR_BLONDE, 0xFF121624, 0xFF222A47, 0xFF1E293B, 0xFFFDE047, EyewearStyle.VISOR, FacialFeature.NONE, ExpressionStyle.CONFIDENT_SMILE, true),
            a("ani_komori", "Komori Vesper", AvatarCategory.ANIME_INSPIRED, HairStyle.HIGH_BUN, OutfitStyle.ARMOR_CLOAK, SKIN_PORCELAIN, HAIR_VIOLET, 0xFF170B1E, 0xFF311442, 0xFF1F1633, 0xFFF472B6, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CALM, false),
            a("ani_souta", "Souta Kazama", AvatarCategory.ANIME_INSPIRED, HairStyle.SWEEPING_BANGS, OutfitStyle.ACADEMY_UNIFORM, SKIN_WARM_IVORY, HAIR_CHESTNUT, 0xFF0D1B17, 0xFF16362C, 0xFF1E293B, 0xFF34D399, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.WARM, false),
            a("ani_yume", "Yume Hanabira", AvatarCategory.ANIME_INSPIRED, HairStyle.CURLY_TOP, OutfitStyle.KNIT_SWEATER, SKIN_PORCELAIN, HAIR_CRIMSON, 0xFF210E19, 0xFF421A32, 0xFF475569, 0xFFF9A8D4, EyewearStyle.ROUND, FacialFeature.NONE, ExpressionStyle.WARM, false),
            a("ani_ryota", "Ryota Vanguard", AvatarCategory.ANIME_INSPIRED, HairStyle.SPIKED_ANIME, OutfitStyle.ARMOR_CLOAK, SKIN_OLIVE, HAIR_SILVER, 0xFF10131C, 0xFF1D2436, 0xFF0F172A, 0xFF60A5FA, EyewearStyle.NONE, FacialFeature.SCAR, ExpressionStyle.FOCUSED, true),
            a("ani_mizore", "Mizore Frost", AvatarCategory.ANIME_INSPIRED, HairStyle.WAVY_LONG, OutfitStyle.BLAZER_TURTLENECK, SKIN_PORCELAIN, HAIR_SILVER, 0xFF0B1622, 0xFF152D45, 0xFF1E293B, 0xFFBAE6FD, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.SERENE, false),
            a("ani_shinji", "Shinji Zero", AvatarCategory.ANIME_INSPIRED, HairStyle.SWEEPING_BANGS, OutfitStyle.ACADEMY_UNIFORM, SKIN_WARM_IVORY, HAIR_JET, 0xFF140D14, 0xFF2B172B, 0xFF18181B, 0xFFEF4444, EyewearStyle.HALF_RIM, FacialFeature.NONE, ExpressionStyle.FOCUSED, false),
            a("ani_satsuki", "Satsuki Sol", AvatarCategory.ANIME_INSPIRED, HairStyle.HIGH_BUN, OutfitStyle.ACADEMY_UNIFORM, SKIN_GOLDEN, HAIR_JET, 0xFF1B130B, 0xFF362413, 0xFF1E293B, 0xFFFBBF24, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CONFIDENT_SMILE, false),

            // 6. MINIMALIST ILLUSTRATIONS (10)
            a("min_1", "Mono Circle Study", AvatarCategory.MINIMALIST, HairStyle.BUZZ, OutfitStyle.MINIMAL_NECK, SKIN_WARM_IVORY, HAIR_JET, 0xFF121216, 0xFF1D1D24, 0xFF272730, 0xFF8B5CF6, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CALM, true),
            a("min_2", "Nordic Slate Figure", AvatarCategory.MINIMALIST, HairStyle.BOB_CUT, OutfitStyle.MINIMAL_NECK, SKIN_PORCELAIN, HAIR_CHESTNUT, 0xFF15191E, 0xFF212830, 0xFF334155, 0xFF94A3B8, EyewearStyle.ROUND, FacialFeature.NONE, ExpressionStyle.SERENE, false),
            a("min_3", "Bauhaus Silhouette I", AvatarCategory.MINIMALIST, HairStyle.SIDE_PART, OutfitStyle.MINIMAL_NECK, SKIN_GOLDEN, HAIR_ESPRESSO, 0xFF1A1612, 0xFF2B241C, 0xFF1F2937, 0xFFF59E0B, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CALM, true),
            a("min_4", "Bauhaus Silhouette II", AvatarCategory.MINIMALIST, HairStyle.HIGH_BUN, OutfitStyle.MINIMAL_NECK, SKIN_ESPRESSO, HAIR_JET, 0xFF12181A, 0xFF1D292C, 0xFF18181B, 0xFF2DD4BF, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.SERENE, false),
            a("min_5", "Soft Lavender Bust", AvatarCategory.MINIMALIST, HairStyle.SWEEPING_BANGS, OutfitStyle.MINIMAL_NECK, SKIN_PORCELAIN, HAIR_VIOLET, 0xFF14111F, 0xFF231D38, 0xFF2E2647, 0xFFC4B5FD, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.WARM, false),
            a("min_6", "Linework Scholar", AvatarCategory.MINIMALIST, HairStyle.SHORT_FADE, OutfitStyle.MINIMAL_NECK, SKIN_OLIVE, HAIR_JET, 0xFF101318, 0xFF1A2029, 0xFF1E293B, 0xFF38BDF8, EyewearStyle.RECTANGLE, FacialFeature.NONE, ExpressionStyle.FOCUSED, true),
            a("min_7", "Ebony Ivory Form", AvatarCategory.MINIMALIST, HairStyle.CURLY_TOP, OutfitStyle.MINIMAL_NECK, SKIN_UMBER, HAIR_JET, 0xFF161412, 0xFF26221D, 0xFF1F2937, 0xFFE2E8F0, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CONFIDENT_SMILE, true),
            a("min_8", "Quiet Amber Bust", AvatarCategory.MINIMALIST, HairStyle.WAVY_LONG, OutfitStyle.MINIMAL_NECK, SKIN_CARAMEL, HAIR_ESPRESSO, 0xFF1B1410, 0xFF2E2119, 0xFF334155, 0xFFFDBA74, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.SERENE, false),
            a("min_9", "Slate Prism Profile", AvatarCategory.MINIMALIST, HairStyle.BUZZ, OutfitStyle.MINIMAL_NECK, SKIN_WARM_IVORY, HAIR_SILVER, 0xFF14161A, 0xFF232730, 0xFF374151, 0xFFCBD5E1, EyewearStyle.HALF_RIM, FacialFeature.NONE, ExpressionStyle.CALM, true),
            a("min_10", "Emerald Geometric", AvatarCategory.MINIMALIST, HairStyle.BRAIDS, OutfitStyle.MINIMAL_NECK, SKIN_ESPRESSO, HAIR_JET, 0xFF0D1814, 0xFF162B23, 0xFF1F2937, 0xFF34D399, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.WARM, false),

            // 7. CHESS-THEMED AVATARS (10)
            a("knight_violet", "Obsidian Knight", AvatarCategory.CHESS_THEMED, HairStyle.CROWN_SILHOUETTE, OutfitStyle.ARMOR_CLOAK, 0xFF2D2542, HAIR_VIOLET, 0xFF140E24, 0xFF291B4A, 0xFF1E1B4B, 0xFF8B5CF6, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.FOCUSED, true),
            a("crown_cyan", "Cyan Sovereign", AvatarCategory.CHESS_THEMED, HairStyle.CROWN_SILHOUETTE, OutfitStyle.ARMOR_CLOAK, 0xFF1E3240, HAIR_SILVER, 0xFF081721, 0xFF112F45, 0xFF0F172A, 0xFF22D3EE, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CONFIDENT_SMILE, false),
            a("rook_emerald", "Emerald Rook Warden", AvatarCategory.CHESS_THEMED, HairStyle.CROWN_SILHOUETTE, OutfitStyle.ARMOR_CLOAK, 0xFF1B3328, HAIR_SILVER, 0xFF091A13, 0xFF123626, 0xFF064E3B, 0xFF10B981, EyewearStyle.NONE, FacialFeature.FULL_BEARD, ExpressionStyle.CALM, true),
            a("bishop_amber", "Amber Prelate", AvatarCategory.CHESS_THEMED, HairStyle.CROWN_SILHOUETTE, OutfitStyle.SUIT_TIE, 0xFF3B2A18, 0xFFF59E0BL, 0xFF1D1309, 0xFF38240E, 0xFF451A03, 0xFFFBBF24, EyewearStyle.ROUND, FacialFeature.NONE, ExpressionStyle.SERENE, true),
            a("queen_crimson", "Crimson Queen", AvatarCategory.CHESS_THEMED, HairStyle.CROWN_SILHOUETTE, OutfitStyle.ARMOR_CLOAK, 0xFF421822, HAIR_CRIMSON, 0xFF1F080E, 0xFF420F1C, 0xFF7F1D1D, 0xFFEF4444, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CONFIDENT_SMILE, false),
            a("king_lavender", "Imperial Lavender King", AvatarCategory.CHESS_THEMED, HairStyle.CROWN_SILHOUETTE, OutfitStyle.SUIT_TIE, 0xFF302647, HAIR_SILVER, 0xFF140E24, 0xFF2A1D4D, 0xFF1E1B4B, 0xFFC4B5FD, EyewearStyle.NONE, FacialFeature.FULL_BEARD, ExpressionStyle.SERENE, true),
            a("chess_gambit", "Gambit Sentinel", AvatarCategory.CHESS_THEMED, HairStyle.CROWN_SILHOUETTE, OutfitStyle.BLAZER_TURTLENECK, 0xFF222836, 0xFF60A5FAL, 0xFF0D1422, 0xFF1A2845, 0xFF0F172A, 0xFF60A5FA, EyewearStyle.VISOR, FacialFeature.NONE, ExpressionStyle.FOCUSED, true),
            a("chess_endgame", "Endgame Sphinx", AvatarCategory.CHESS_THEMED, HairStyle.CROWN_SILHOUETTE, OutfitStyle.MINIMAL_NECK, 0xFF2E2A22, 0xFFFDE047L, 0xFF18140B, 0xFF302815, 0xFF272219, 0xFFFDE047, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CALM, false),
            a("chess_blitz", "Blitz Chronomaster", AvatarCategory.CHESS_THEMED, HairStyle.CROWN_SILHOUETTE, OutfitStyle.HOODIE, 0xFF1E242E, 0xFF2DD4BFL, 0xFF081416, 0xFF11292E, 0xFF134E4A, 0xFF2DD4BF, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.FOCUSED, true),
            a("chess_marble", "Carrara Grandmaster", AvatarCategory.CHESS_THEMED, HairStyle.CROWN_SILHOUETTE, OutfitStyle.SUIT_TIE, 0xFFE2E8F0, 0xFF94A3B8L, 0xFF16181C, 0xFF2A2E36, 0xFF1E293B, 0xFFF8FAFC, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.SERENE, true),

            // 8. FANTASY CHARACTERS (10)
            a("fan_elf_tac", "Sylvan Tactician", AvatarCategory.FANTASY, HairStyle.WAVY_LONG, OutfitStyle.ARMOR_CLOAK, SKIN_PORCELAIN, HAIR_SILVER, 0xFF0A1B14, 0xFF143627, 0xFF065F46, 0xFF6EE7B7, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.SERENE, false),
            a("fan_arcane", "Arcane Runecaster", AvatarCategory.FANTASY, HairStyle.SWEEPING_BANGS, OutfitStyle.ARMOR_CLOAK, SKIN_WARM_IVORY, HAIR_VIOLET, 0xFF120B24, 0xFF25154A, 0xFF312E81, 0xFFC084FC, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.FOCUSED, false),
            a("fan_valkyrie", "Obsidian Valkyrie", AvatarCategory.FANTASY, HairStyle.HIGH_BUN, OutfitStyle.ARMOR_CLOAK, SKIN_PORCELAIN, HAIR_BLONDE, 0xFF161321, 0xFF2C2542, 0xFF1E293B, 0xFFFDE047, EyewearStyle.NONE, FacialFeature.SCAR, ExpressionStyle.CONFIDENT_SMILE, false),
            a("fan_ember", "Ember Spellblade", AvatarCategory.FANTASY, HairStyle.SPIKED_ANIME, OutfitStyle.ARMOR_CLOAK, SKIN_GOLDEN, HAIR_CRIMSON, 0xFF210B08, 0xFF471610, 0xFF7F1D1D, 0xFFFB923C, EyewearStyle.NONE, FacialFeature.SCAR, ExpressionStyle.FOCUSED, true),
            a("fan_frost", "Glacier Warden", AvatarCategory.FANTASY, HairStyle.SIDE_PART, OutfitStyle.ARMOR_CLOAK, SKIN_PORCELAIN, HAIR_SILVER, 0xFF091624, 0xFF122C47, 0xFF1E3A8A, 0xFF7DD3FC, EyewearStyle.NONE, FacialFeature.FULL_BEARD, ExpressionStyle.CALM, true),
            a("fan_lunar", "Lunar Oracle", AvatarCategory.FANTASY, HairStyle.BRAIDS, OutfitStyle.ARMOR_CLOAK, SKIN_UMBER, HAIR_SILVER, 0xFF110F24, 0xFF211C47, 0xFF1E1B4B, 0xFF93C5FD, EyewearStyle.NONE, FacialFeature.BEAUTY_MARK, ExpressionStyle.SERENE, false),
            a("fan_alchemist", "Clockwork Alchemist", AvatarCategory.FANTASY, HairStyle.CURLY_TOP, OutfitStyle.BLAZER_TURTLENECK, SKIN_OLIVE, HAIR_CHESTNUT, 0xFF1D160E, 0xFF382A1A, 0xFF451A03, 0xFFFBBF24, EyewearStyle.ROUND, FacialFeature.FRECKLES, ExpressionStyle.WARM, true),
            a("fan_rogue", "Nightblade Scout", AvatarCategory.FANTASY, HairStyle.SHORT_FADE, OutfitStyle.HOODIE, SKIN_CARAMEL, HAIR_JET, 0xFF100E16, 0xFF211C2E, 0xFF18181B, 0xFFFB7185, EyewearStyle.NONE, FacialFeature.SCAR, ExpressionStyle.FOCUSED, true),
            a("fan_paladin", "Suncrest Paladin", AvatarCategory.FANTASY, HairStyle.SIDE_PART, OutfitStyle.ARMOR_CLOAK, SKIN_WARM_IVORY, HAIR_BLONDE, 0xFF1E180B, 0xFF3B2E14, 0xFF334155, 0xFFFDE68A, EyewearStyle.NONE, FacialFeature.STUBBLE, ExpressionStyle.CONFIDENT_SMILE, true),
            a("fan_druid", "Thornwood Sage", AvatarCategory.FANTASY, HairStyle.WAVY_LONG, OutfitStyle.ARMOR_CLOAK, SKIN_GOLDEN, HAIR_CHESTNUT, 0xFF0E1A11, 0xFF1A3321, 0xFF14532D, 0xFFA3E635, EyewearStyle.NONE, FacialFeature.FULL_BEARD, ExpressionStyle.SERENE, true),

            // 9. DARK LUXURY PORTRAITS (8)
            a("dlux_1", "Velvet Strategist", AvatarCategory.DARK_LUXURY, HairStyle.SIDE_PART, OutfitStyle.SUIT_TIE, SKIN_WARM_IVORY, HAIR_JET, 0xFF0B0A0F, 0xFF1C1629, 0xFF09090B, 0xFFF59E0B, EyewearStyle.NONE, FacialFeature.STUBBLE, ExpressionStyle.CONFIDENT_SMILE, true),
            a("dlux_2", "Countess Amethyst", AvatarCategory.DARK_LUXURY, HairStyle.HIGH_BUN, OutfitStyle.BLAZER_TURTLENECK, SKIN_PORCELAIN, HAIR_JET, 0xFF0D0814, 0xFF221336, 0xFF0F172A, 0xFFC084FC, EyewearStyle.NONE, FacialFeature.BEAUTY_MARK, ExpressionStyle.SERENE, false),
            a("dlux_3", "Onyx Sentinel", AvatarCategory.DARK_LUXURY, HairStyle.BUZZ, OutfitStyle.BLAZER_TURTLENECK, SKIN_ESPRESSO, HAIR_JET, 0xFF0A0A0D, 0xFF1B1B22, 0xFF111827, 0xFFE5C17B, EyewearStyle.HALF_RIM, FacialFeature.NONE, ExpressionStyle.CALM, true),
            a("dlux_4", "Noir Envoy", AvatarCategory.DARK_LUXURY, HairStyle.BOB_CUT, OutfitStyle.SUIT_TIE, SKIN_OLIVE, HAIR_ESPRESSO, 0xFF110C10, 0xFF261924, 0xFF09090B, 0xFFF43F5E, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.FOCUSED, false),
            a("dlux_5", "Midnight Sovereign", AvatarCategory.DARK_LUXURY, HairStyle.SHORT_FADE, OutfitStyle.SUIT_TIE, SKIN_GOLDEN, HAIR_JET, 0xFF0B0F17, 0xFF161F30, 0xFF0F172A, 0xFF38BDF8, EyewearStyle.NONE, FacialFeature.GOATEE, ExpressionStyle.CONFIDENT_SMILE, true),
            a("dlux_6", "Champagne Duchess", AvatarCategory.DARK_LUXURY, HairStyle.WAVY_LONG, OutfitStyle.BLAZER_TURTLENECK, SKIN_CARAMEL, HAIR_CHESTNUT, 0xFF14100B, 0xFF292014, 0xFF18181B, 0xFFFDE68A, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.WARM, false),
            a("dlux_7", "Gilded Maestro", AvatarCategory.DARK_LUXURY, HairStyle.SIDE_PART, OutfitStyle.SUIT_TIE, SKIN_PORCELAIN, HAIR_SILVER, 0xFF0D0C0A, 0xFF211E17, 0xFF111827, 0xFFD4AF37, EyewearStyle.ROUND, FacialFeature.FULL_BEARD, ExpressionStyle.SERENE, true),
            a("dlux_8", "Obsidian Muse", AvatarCategory.DARK_LUXURY, HairStyle.BRAIDS, OutfitStyle.BLAZER_TURTLENECK, SKIN_UMBER, HAIR_JET, 0xFF0E0914, 0xFF241636, 0xFF09090B, 0xFFA78BFA, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CALM, false),

            // 10. ARTISTIC PORTRAITS (8)
            a("artp_1", "Gouache Study #1", AvatarCategory.ARTISTIC, HairStyle.CURLY_TOP, OutfitStyle.KNIT_SWEATER, SKIN_WARM_IVORY, HAIR_AUBURN, 0xFF1E1424, 0xFF3E2647, 0xFF1E3A8A, 0xFFFDBA74, EyewearStyle.NONE, FacialFeature.FRECKLES, ExpressionStyle.WARM, false),
            a("artp_2", "Risograph Indigo", AvatarCategory.ARTISTIC, HairStyle.SHORT_FADE, OutfitStyle.COLLARED_SHIRT, SKIN_OLIVE, HAIR_NAVY, 0xFF0E172E, 0xFF1B2D59, 0xFFF8FAFC, 0xFFF472B6, EyewearStyle.RECTANGLE, FacialFeature.NONE, ExpressionStyle.CALM, true),
            a("artp_3", "Charcoal Atelier", AvatarCategory.ARTISTIC, HairStyle.HIGH_BUN, OutfitStyle.MINIMAL_NECK, SKIN_GOLDEN, HAIR_ESPRESSO, 0xFF181818, 0xFF2B2B2B, 0xFF1F1F1F, 0xFFE2E8F0, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.SERENE, false),
            a("artp_4", "Neon Pop Portrait", AvatarCategory.ARTISTIC, HairStyle.BOB_CUT, OutfitStyle.HOODIE, SKIN_PORCELAIN, HAIR_VIOLET, 0xFF1A0826, 0xFF380F52, 0xFF0F172A, 0xFF22D3EE, EyewearStyle.VISOR, FacialFeature.NONE, ExpressionStyle.CONFIDENT_SMILE, false),
            a("artp_5", "Ochre Fresco", AvatarCategory.ARTISTIC, HairStyle.SIDE_PART, OutfitStyle.KNIT_SWEATER, SKIN_CARAMEL, HAIR_CHESTNUT, 0xFF21140B, 0xFF422714, 0xFF78350F, 0xFFFDE047, EyewearStyle.NONE, FacialFeature.STUBBLE, ExpressionStyle.WARM, true),
            a("artp_6", "Stained Mosaic Bust", AvatarCategory.ARTISTIC, HairStyle.BRAIDS, OutfitStyle.BLAZER_TURTLENECK, SKIN_ESPRESSO, HAIR_JET, 0xFF111824, 0xFF21314A, 0xFF1E1B4B, 0xFF34D399, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.FOCUSED, false),
            a("artp_7", "Twilight Pastel", AvatarCategory.ARTISTIC, HairStyle.WAVY_LONG, OutfitStyle.KNIT_SWEATER, SKIN_WARM_IVORY, HAIR_BLONDE, 0xFF1C1324, 0xFF362447, 0xFF475569, 0xFFC4B5FD, EyewearStyle.ROUND, FacialFeature.BEAUTY_MARK, ExpressionStyle.SERENE, false),
            a("artp_8", "Ink Wash Voyager", AvatarCategory.ARTISTIC, HairStyle.SWEEPING_BANGS, OutfitStyle.ARMOR_CLOAK, SKIN_OLIVE, HAIR_SILVER, 0xFF121417, 0xFF22272E, 0xFF1E293B, 0xFFFB7185, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CALM, true),

            // Seasonal Event Exclusive Avatars (Christmas 2026 & New Year 2027)
            a("event_winter_elf", "Holly Frost Sentinel", AvatarCategory.FANTASY, HairStyle.SWEEPING_BANGS, OutfitStyle.ARMOR_CLOAK, SKIN_PORCELAIN, HAIR_SILVER, 0xFF0D2E20, 0xFF7F1D1D, 0xFF14532D, 0xFFFDE047, EyewearStyle.NONE, FacialFeature.FRECKLES, ExpressionStyle.WARM, false),
            a("event_gilded_2027", "Gilded 2027 Champion", AvatarCategory.DARK_LUXURY, HairStyle.SIDE_PART, OutfitStyle.SUIT_TIE, SKIN_WARM_IVORY, HAIR_JET, 0xFF0B0A17, 0xFF2E1E54, 0xFF111827, 0xFFF59E0B, EyewearStyle.NONE, FacialFeature.NONE, ExpressionStyle.CONFIDENT_SMILE, true),
        )

    fun byId(id: String): AvatarProfileDef =
        all.firstOrNull { it.id == id }
            ?: legacyAlias(id)
            ?: all.first { it.id == "knight_violet" }

    fun byCategory(category: AvatarCategory?): List<AvatarProfileDef> =
        if (category == null) all else all.filter { it.category == category }

    fun search(query: String, category: AvatarCategory? = null): List<AvatarProfileDef> {
        val base = byCategory(category)
        val q = query.trim().lowercase()
        if (q.isBlank()) return base
        return base.filter { it.name.lowercase().contains(q) || it.category.label.lowercase().contains(q) }
    }

    private fun legacyAlias(id: String): AvatarProfileDef? =
        when (id) {
            "anime_starlight" -> all.firstOrNull { it.id == "ani_hikari" }
            "anime_crimson" -> all.firstOrNull { it.id == "ani_haruto" }
            "anime_mythos" -> all.firstOrNull { it.id == "ani_souta" }
            "anime_abyss" -> all.firstOrNull { it.id == "ani_ayaka" }
            else -> null
        }
}
