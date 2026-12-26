package com.nightfall.chess.ui.theme

import androidx.compose.ui.graphics.Color
import com.nightfall.chess.R

data class BoardTheme(
    val id: String,
    val name: String,
    val light: Color,
    val dark: Color,
    val coordinateOnLight: Color = dark,
    val coordinateOnDark: Color = light,
    val lastMoveTint: Color = Color(0x667C5CFF),
    val selectedTint: Color = Color(0x708B5CF6),
    val legalHintColor: Color = Color(0xBF8B5CF6),
    val checkColor: Color = Color(0xFFEF4444),
)

data class PieceSet(
    val id: String,
    val name: String,
    val styleTag: String,
    val white: List<Int>,
    val black: List<Int>,
)

object BoardThemes {
    val colorblindBoard =
        BoardTheme(
            id = "colorblind",
            name = "Colorblind Safe (Blue/Sand)",
            light = Color(0xFFF3EAD8),
            dark = Color(0xFF2B6CB0),
            coordinateOnLight = Color(0xFF1E4E8C),
            coordinateOnDark = Color(0xFFF7F0E3),
            lastMoveTint = Color(0x70F59E0B),
            selectedTint = Color(0x80D97706),
            legalHintColor = Color(0xD9D97706),
            checkColor = Color(0xFFDC2626),
        )

    val boards: List<BoardTheme> =
        listOf(
            BoardTheme(
                id = "tournament",
                name = "Classic Green",
                light = Color(0xFFEEEED2),
                dark = Color(0xFF769656),
                lastMoveTint = Color(0x88BACA44),
                selectedTint = Color(0x90F6F669),
                legalHintColor = Color(0x993E5827),
                checkColor = Color(0xFFE11D48),
            ),
            BoardTheme(
                id = "blue",
                name = "Tournament Blue",
                light = Color(0xFFDEE3E6),
                dark = Color(0xFF4B7399),
                lastMoveTint = Color(0x6E38BDF8),
                selectedTint = Color(0x850284C7),
                legalHintColor = Color(0xBF0369A1),
                checkColor = Color(0xFFEF4444),
            ),
            BoardTheme(
                id = "brown",
                name = "Tournament Brown",
                light = Color(0xFFF0D9B5),
                dark = Color(0xFFB58863),
                lastMoveTint = Color(0x78D97706),
                selectedTint = Color(0x8CEAB308),
                legalHintColor = Color(0xB378350F),
                checkColor = Color(0xFFDC2626),
            ),
            BoardTheme(
                id = "wooden_oak",
                name = "Wooden Oak",
                light = Color(0xFFEAD3AC),
                dark = Color(0xFF9F7143),
                lastMoveTint = Color(0x6CF59E0B),
                selectedTint = Color(0x85D97706),
                legalHintColor = Color(0xBF6B4423),
                checkColor = Color(0xFFDC2626),
            ),
            BoardTheme(
                id = "walnut",
                name = "Walnut",
                light = Color(0xFFDCC3A1),
                dark = Color(0xFF784E32),
                lastMoveTint = Color(0x70EAB308),
                selectedTint = Color(0x82CA8A04),
                legalHintColor = Color(0xBF4A2E1B),
                checkColor = Color(0xFFE11D48),
            ),
            BoardTheme(
                id = "marble",
                name = "Marble White",
                light = Color(0xFFF5F5F7),
                dark = Color(0xFF8B8E9B),
                lastMoveTint = Color(0x606366F1),
                selectedTint = Color(0x754F46E5),
                legalHintColor = Color(0xBA4338CA),
                checkColor = Color(0xFFEF4444),
            ),
            BoardTheme(
                id = "obsidian_violet",
                name = "Obsidian Violet",
                light = Color(0xFFDFDBF2),
                dark = Color(0xFF5D4B9E),
                lastMoveTint = Color(0x6E8B5CF6),
                selectedTint = Color(0x88A855F7),
                legalHintColor = Color(0xCC7C3AED),
                checkColor = Color(0xFFF43F5E),
            ),
            BoardTheme(
                id = "dusk_amethyst",
                name = "Midnight Purple",
                light = Color(0xFFC8BEDE),
                dark = Color(0xFF422C6B),
                lastMoveTint = Color(0x70A855F7),
                selectedTint = Color(0x85C084FC),
                legalHintColor = Color(0xD0A855F7),
                checkColor = Color(0xFFFB7185),
            ),
            BoardTheme(
                id = "neon_cyber",
                name = "Neon Cyber",
                light = Color(0xFF232946),
                dark = Color(0xFF5B21B6),
                coordinateOnLight = Color(0xFF22D3EE),
                coordinateOnDark = Color(0xFFE0E7FF),
                lastMoveTint = Color(0x6E22D3EE),
                selectedTint = Color(0x8006B6D4),
                legalHintColor = Color(0xD922D3EE),
                checkColor = Color(0xFFF43F5E),
            ),
            BoardTheme(
                id = "black_slate",
                name = "Carbon Black",
                light = Color(0xFF6B7280),
                dark = Color(0xFF1F222A),
                coordinateOnLight = Color(0xFFF3F4F6),
                coordinateOnDark = Color(0xFFD1D5DB),
                lastMoveTint = Color(0x6EA78BFA),
                selectedTint = Color(0x808B5CF6),
                legalHintColor = Color(0xD0C4B5FD),
                checkColor = Color(0xFFEF4444),
            ),
            BoardTheme(
                id = "ice",
                name = "Arctic Ice",
                light = Color(0xFFEAF4FB),
                dark = Color(0xFF6D96B8),
                lastMoveTint = Color(0x680EA5E9),
                selectedTint = Color(0x820284C7),
                legalHintColor = Color(0xCC0369A1),
                checkColor = Color(0xFFE11D48),
            ),
            BoardTheme(
                id = "emerald_night",
                name = "Emerald Forest",
                light = Color(0xFFD6E6DA),
                dark = Color(0xFF245B43),
                lastMoveTint = Color(0x7010B981),
                selectedTint = Color(0x85059669),
                legalHintColor = Color(0xD0047857),
                checkColor = Color(0xFFEF4444),
            ),
            BoardTheme(
                id = "crimson_dark",
                name = "Crimson Night",
                light = Color(0xFFEED3CD),
                dark = Color(0xFF8C2D2B),
                lastMoveTint = Color(0x70F59E0B),
                selectedTint = Color(0x85D97706),
                legalHintColor = Color(0xCC7F1D1D),
                checkColor = Color(0xFFFBBF24),
            ),
            BoardTheme(
                id = "sandstone",
                name = "Desert Sand",
                light = Color(0xFFF3E6CE),
                dark = Color(0xFFC29E6E),
                lastMoveTint = Color(0x6ED97706),
                selectedTint = Color(0x85B45309),
                legalHintColor = Color(0xCC92400E),
                checkColor = Color(0xFFDC2626),
            ),
            BoardTheme(
                id = "newyear_gold",
                name = "Royal Gold",
                light = Color(0xFFF4E7C5),
                dark = Color(0xFF3E3156),
                lastMoveTint = Color(0x75F59E0B),
                selectedTint = Color(0x88FBBF24),
                legalHintColor = Color(0xFFD97706),
                checkColor = Color(0xFFEF4444),
            ),
            BoardTheme(
                id = "ocean",
                name = "Ocean Blue",
                light = Color(0xFFDAEBF2),
                dark = Color(0xFF275D7D),
                lastMoveTint = Color(0x7006B6D4),
                selectedTint = Color(0x820891B2),
                legalHintColor = Color(0xCC0E7490),
                checkColor = Color(0xFFEF4444),
            ),
            BoardTheme(
                id = "rose_quartz",
                name = "Sakura",
                light = Color(0xFFFCE7F0),
                dark = Color(0xFFB55D7E),
                lastMoveTint = Color(0x70EC4899),
                selectedTint = Color(0x82DB2777),
                legalHintColor = Color(0xCC9D174D),
                checkColor = Color(0xFFEF4444),
            ),
            BoardTheme(
                id = "galaxy",
                name = "Galaxy",
                light = Color(0xFF3B3363),
                dark = Color(0xFF15122B),
                coordinateOnLight = Color(0xFFC4B5FD),
                coordinateOnDark = Color(0xFFA78BFA),
                lastMoveTint = Color(0x6EC084FC),
                selectedTint = Color(0x828B5CF6),
                legalHintColor = Color(0xD938BDF8),
                checkColor = Color(0xFFF43F5E),
            ),
            BoardTheme(
                id = "minimal_stone",
                name = "Minimal Gray",
                light = Color(0xFFE9EBEF),
                dark = Color(0xFF9EA4B0),
                lastMoveTint = Color(0x60475569),
                selectedTint = Color(0x75334155),
                legalHintColor = Color(0xCC334155),
                checkColor = Color(0xFFEF4444),
            ),
            BoardTheme(
                id = "nightfall_signature",
                name = "Nightfall Signature",
                light = Color(0xFFCEC4E8),
                dark = Color(0xFF281B49),
                coordinateOnLight = Color(0xFF281B49),
                coordinateOnDark = Color(0xFFDCD5F7),
                lastMoveTint = Color(0x758B5CF6),
                selectedTint = Color(0x8CA855F7),
                legalHintColor = Color(0xD9A855F7),
                checkColor = Color(0xFFF43F5E),
            ),
            colorblindBoard,
            BoardTheme("midnight_slate", "Midnight Slate", Color(0xFFBCC6D6), Color(0xFF39445A), lastMoveTint = Color(0x7038BDF8), selectedTint = Color(0x850EA5E9), legalHintColor = Color(0xCC38BDF8)),
            BoardTheme("coral", "Sunset Coral", Color(0xFFF7D6B0), Color(0xFFD4743A), lastMoveTint = Color(0x70EA580C), selectedTint = Color(0x85C2410C), legalHintColor = Color(0xCC9A3412)),
            BoardTheme("cherry", "Cherrywood", Color(0xFFF0C9A0), Color(0xFF8C3524), lastMoveTint = Color(0x70F59E0B), selectedTint = Color(0x85D97706), legalHintColor = Color(0xCC7F1D1D)),
            BoardTheme("cb_blue", "Colorblind Blue", Color(0xFFDCE9F7), Color(0xFF3B78B5), lastMoveTint = Color(0x70F59E0B), selectedTint = Color(0x85D97706), legalHintColor = Color(0xCC1E40AF)),
            BoardTheme("cb_orange", "Colorblind Orange", Color(0xFFFBE8D3), Color(0xFFD2792B), lastMoveTint = Color(0x702563EB), selectedTint = Color(0x851D4ED8), legalHintColor = Color(0xCC1E40AF)),
            BoardTheme("cb_high_contrast", "High Contrast", Color(0xFFFFFFFF), Color(0xFF1F2937), lastMoveTint = Color(0x75F59E0B), selectedTint = Color(0x8C7C3AED), legalHintColor = Color(0xD96D28D9)),
            BoardTheme("christmas_frost", "Christmas Frost", Color(0xFFF2F7F4), Color(0xFF1D5E43), lastMoveTint = Color(0x7010B981), selectedTint = Color(0x85059669), legalHintColor = Color(0xCC065F46)),
        )

    private val themeAliases = mapOf(
        "classic_green" to "tournament",
        "tournament_blue" to "blue",
        "tournament_brown" to "brown",
        "marble_white" to "marble",
        "midnight_purple" to "dusk_amethyst",
        "neon_cyber" to "neon_cyber",
        "carbon_black" to "black_slate",
        "arctic_ice" to "ice",
        "emerald_forest" to "emerald_night",
        "crimson_night" to "crimson_dark",
        "desert_sand" to "sandstone",
        "royal_gold" to "newyear_gold",
        "ocean_blue" to "ocean",
        "sakura" to "rose_quartz",
        "minimal_gray" to "minimal_stone",
    )

    val pieces: List<PieceSet> =
        listOf(
            PieceSet(
                id = "neo",
                name = "Neo",
                styleTag = "Clean Vector · CC0",
                white = listOf(
                    R.drawable.piece_wp, R.drawable.piece_wn, R.drawable.piece_wb,
                    R.drawable.piece_wr, R.drawable.piece_wq, R.drawable.piece_wk,
                ),
                black = listOf(
                    R.drawable.piece_bp, R.drawable.piece_bn, R.drawable.piece_bb,
                    R.drawable.piece_br, R.drawable.piece_bq, R.drawable.piece_bk,
                ),
            ),
            vec("nightfall", "Nightfall Signature", "Signature Amethyst · GPL-3.0"),
            vec("staunton", "Staunton", "Ivory & Walnut · GPL-3.0"),
            vec("minimal", "Minimal", "Bauhaus Geometric · GPL-3.0"),
            vec("glass", "Glass", "Specular Crystal · GPL-3.0"),
            vec("obsidian", "Obsidian", "Faceted Slate · GPL-3.0"),
            vec("royal", "Royal", "Gilded Ivory & Ebony · GPL-3.0"),
            vec("pixel", "Pixel", "8-Bit Grid · GPL-3.0"),
            png("classic", "Classic", "Tournament Outline · GPL-2.0+"),
            png("chessnut", "Tournament", "Woodgrain Carved · Apache 2.0"),
            png("spatial", "Modern", "Sculpted 3D · MIT"),
            png("mono", "Shadow", "High-Contrast Mono · GPL-3.0+"),
            png("merida", "Merida", "Editorial Staunton · GPL-2.0+"),
            png("warm", "Warm Organic", "Soft Contours · CC0 1.0"),
        )

    fun boardById(
        id: String,
        colorblindOverride: Boolean = false,
        customLightHex: Long = 0L,
        customDarkHex: Long = 0L,
    ): BoardTheme {
        val normalized = themeAliases[id] ?: id
        return when {
            colorblindOverride -> colorblindBoard
            id == "custom" && customLightHex != 0L && customDarkHex != 0L ->
                BoardTheme("custom", "Custom Palette", Color(customLightHex), Color(customDarkHex))
            else -> boards.firstOrNull { it.id == normalized } ?: boards.first { it.id == "obsidian_violet" }
        }
    }

    fun pieceSetById(id: String): PieceSet = pieces.firstOrNull { it.id == id } ?: pieces[0]

    private fun vec(id: String, name: String, styleTag: String): PieceSet {
        fun d(k: String): Int =
            when ("${id}_$k") {
                "staunton_wp" -> R.drawable.piece_staunton_wp
                "staunton_wn" -> R.drawable.piece_staunton_wn
                "staunton_wb" -> R.drawable.piece_staunton_wb
                "staunton_wr" -> R.drawable.piece_staunton_wr
                "staunton_wq" -> R.drawable.piece_staunton_wq
                "staunton_wk" -> R.drawable.piece_staunton_wk
                "staunton_bp" -> R.drawable.piece_staunton_bp
                "staunton_bn" -> R.drawable.piece_staunton_bn
                "staunton_bb" -> R.drawable.piece_staunton_bb
                "staunton_br" -> R.drawable.piece_staunton_br
                "staunton_bq" -> R.drawable.piece_staunton_bq
                "staunton_bk" -> R.drawable.piece_staunton_bk
                "minimal_wp" -> R.drawable.piece_minimal_wp
                "minimal_wn" -> R.drawable.piece_minimal_wn
                "minimal_wb" -> R.drawable.piece_minimal_wb
                "minimal_wr" -> R.drawable.piece_minimal_wr
                "minimal_wq" -> R.drawable.piece_minimal_wq
                "minimal_wk" -> R.drawable.piece_minimal_wk
                "minimal_bp" -> R.drawable.piece_minimal_bp
                "minimal_bn" -> R.drawable.piece_minimal_bn
                "minimal_bb" -> R.drawable.piece_minimal_bb
                "minimal_br" -> R.drawable.piece_minimal_br
                "minimal_bq" -> R.drawable.piece_minimal_bq
                "minimal_bk" -> R.drawable.piece_minimal_bk
                "glass_wp" -> R.drawable.piece_glass_wp
                "glass_wn" -> R.drawable.piece_glass_wn
                "glass_wb" -> R.drawable.piece_glass_wb
                "glass_wr" -> R.drawable.piece_glass_wr
                "glass_wq" -> R.drawable.piece_glass_wq
                "glass_wk" -> R.drawable.piece_glass_wk
                "glass_bp" -> R.drawable.piece_glass_bp
                "glass_bn" -> R.drawable.piece_glass_bn
                "glass_bb" -> R.drawable.piece_glass_bb
                "glass_br" -> R.drawable.piece_glass_br
                "glass_bq" -> R.drawable.piece_glass_bq
                "glass_bk" -> R.drawable.piece_glass_bk
                "obsidian_wp" -> R.drawable.piece_obsidian_wp
                "obsidian_wn" -> R.drawable.piece_obsidian_wn
                "obsidian_wb" -> R.drawable.piece_obsidian_wb
                "obsidian_wr" -> R.drawable.piece_obsidian_wr
                "obsidian_wq" -> R.drawable.piece_obsidian_wq
                "obsidian_wk" -> R.drawable.piece_obsidian_wk
                "obsidian_bp" -> R.drawable.piece_obsidian_bp
                "obsidian_bn" -> R.drawable.piece_obsidian_bn
                "obsidian_bb" -> R.drawable.piece_obsidian_bb
                "obsidian_br" -> R.drawable.piece_obsidian_br
                "obsidian_bq" -> R.drawable.piece_obsidian_bq
                "obsidian_bk" -> R.drawable.piece_obsidian_bk
                "royal_wp" -> R.drawable.piece_royal_wp
                "royal_wn" -> R.drawable.piece_royal_wn
                "royal_wb" -> R.drawable.piece_royal_wb
                "royal_wr" -> R.drawable.piece_royal_wr
                "royal_wq" -> R.drawable.piece_royal_wq
                "royal_wk" -> R.drawable.piece_royal_wk
                "royal_bp" -> R.drawable.piece_royal_bp
                "royal_bn" -> R.drawable.piece_royal_bn
                "royal_bb" -> R.drawable.piece_royal_bb
                "royal_br" -> R.drawable.piece_royal_br
                "royal_bq" -> R.drawable.piece_royal_bq
                "royal_bk" -> R.drawable.piece_royal_bk
                "pixel_wp" -> R.drawable.piece_pixel_wp
                "pixel_wn" -> R.drawable.piece_pixel_wn
                "pixel_wb" -> R.drawable.piece_pixel_wb
                "pixel_wr" -> R.drawable.piece_pixel_wr
                "pixel_wq" -> R.drawable.piece_pixel_wq
                "pixel_wk" -> R.drawable.piece_pixel_wk
                "pixel_bp" -> R.drawable.piece_pixel_bp
                "pixel_bn" -> R.drawable.piece_pixel_bn
                "pixel_bb" -> R.drawable.piece_pixel_bb
                "pixel_br" -> R.drawable.piece_pixel_br
                "pixel_bq" -> R.drawable.piece_pixel_bq
                "pixel_bk" -> R.drawable.piece_pixel_bk
                "nightfall_wp" -> R.drawable.piece_nightfall_wp
                "nightfall_wn" -> R.drawable.piece_nightfall_wn
                "nightfall_wb" -> R.drawable.piece_nightfall_wb
                "nightfall_wr" -> R.drawable.piece_nightfall_wr
                "nightfall_wq" -> R.drawable.piece_nightfall_wq
                "nightfall_wk" -> R.drawable.piece_nightfall_wk
                "nightfall_bp" -> R.drawable.piece_nightfall_bp
                "nightfall_bn" -> R.drawable.piece_nightfall_bn
                "nightfall_bb" -> R.drawable.piece_nightfall_bb
                "nightfall_br" -> R.drawable.piece_nightfall_br
                "nightfall_bq" -> R.drawable.piece_nightfall_bq
                else -> R.drawable.piece_nightfall_bk
            }
        return PieceSet(
            id = id,
            name = name,
            styleTag = styleTag,
            white = listOf(d("wp"), d("wn"), d("wb"), d("wr"), d("wq"), d("wk")),
            black = listOf(d("bp"), d("bn"), d("bb"), d("br"), d("bq"), d("bk")),
        )
    }

    private fun png(id: String, name: String, styleTag: String): PieceSet {
        fun r(k: String) =
            when ("${id}_$k") {
                "warm_wp" -> R.drawable.piece_warm_wp
                "warm_wn" -> R.drawable.piece_warm_wn
                "warm_wb" -> R.drawable.piece_warm_wb
                "warm_wr" -> R.drawable.piece_warm_wr
                "warm_wq" -> R.drawable.piece_warm_wq
                "warm_wk" -> R.drawable.piece_warm_wk
                "warm_bp" -> R.drawable.piece_warm_bp
                "warm_bn" -> R.drawable.piece_warm_bn
                "warm_bb" -> R.drawable.piece_warm_bb
                "warm_br" -> R.drawable.piece_warm_br
                "warm_bq" -> R.drawable.piece_warm_bq
                "warm_bk" -> R.drawable.piece_warm_bk
                "classic_wp" -> R.drawable.piece_classic_wp
                "classic_wn" -> R.drawable.piece_classic_wn
                "classic_wb" -> R.drawable.piece_classic_wb
                "classic_wr" -> R.drawable.piece_classic_wr
                "classic_wq" -> R.drawable.piece_classic_wq
                "classic_wk" -> R.drawable.piece_classic_wk
                "classic_bp" -> R.drawable.piece_classic_bp
                "classic_bn" -> R.drawable.piece_classic_bn
                "classic_bb" -> R.drawable.piece_classic_bb
                "classic_br" -> R.drawable.piece_classic_br
                "classic_bq" -> R.drawable.piece_classic_bq
                "classic_bk" -> R.drawable.piece_classic_bk
                "chessnut_wp" -> R.drawable.piece_chessnut_wp
                "chessnut_wn" -> R.drawable.piece_chessnut_wn
                "chessnut_wb" -> R.drawable.piece_chessnut_wb
                "chessnut_wr" -> R.drawable.piece_chessnut_wr
                "chessnut_wq" -> R.drawable.piece_chessnut_wq
                "chessnut_wk" -> R.drawable.piece_chessnut_wk
                "chessnut_bp" -> R.drawable.piece_chessnut_bp
                "chessnut_bn" -> R.drawable.piece_chessnut_bn
                "chessnut_bb" -> R.drawable.piece_chessnut_bb
                "chessnut_br" -> R.drawable.piece_chessnut_br
                "chessnut_bq" -> R.drawable.piece_chessnut_bq
                "chessnut_bk" -> R.drawable.piece_chessnut_bk
                "merida_wp" -> R.drawable.piece_merida_wp
                "merida_wn" -> R.drawable.piece_merida_wn
                "merida_wb" -> R.drawable.piece_merida_wb
                "merida_wr" -> R.drawable.piece_merida_wr
                "merida_wq" -> R.drawable.piece_merida_wq
                "merida_wk" -> R.drawable.piece_merida_wk
                "merida_bp" -> R.drawable.piece_merida_bp
                "merida_bn" -> R.drawable.piece_merida_bn
                "merida_bb" -> R.drawable.piece_merida_bb
                "merida_br" -> R.drawable.piece_merida_br
                "merida_bq" -> R.drawable.piece_merida_bq
                "merida_bk" -> R.drawable.piece_merida_bk
                "mono_wp" -> R.drawable.piece_mono_wp
                "mono_wn" -> R.drawable.piece_mono_wn
                "mono_wb" -> R.drawable.piece_mono_wb
                "mono_wr" -> R.drawable.piece_mono_wr
                "mono_wq" -> R.drawable.piece_mono_wq
                "mono_wk" -> R.drawable.piece_mono_wk
                "mono_bp" -> R.drawable.piece_mono_bp
                "mono_bn" -> R.drawable.piece_mono_bn
                "mono_bb" -> R.drawable.piece_mono_bb
                "mono_br" -> R.drawable.piece_mono_br
                "mono_bq" -> R.drawable.piece_mono_bq
                "mono_bk" -> R.drawable.piece_mono_bk
                "spatial_wp" -> R.drawable.piece_spatial_wp
                "spatial_wn" -> R.drawable.piece_spatial_wn
                "spatial_wb" -> R.drawable.piece_spatial_wb
                "spatial_wr" -> R.drawable.piece_spatial_wr
                "spatial_wq" -> R.drawable.piece_spatial_wq
                "spatial_wk" -> R.drawable.piece_spatial_wk
                "spatial_bp" -> R.drawable.piece_spatial_bp
                "spatial_bn" -> R.drawable.piece_spatial_bn
                "spatial_bb" -> R.drawable.piece_spatial_bb
                "spatial_br" -> R.drawable.piece_spatial_br
                "spatial_bq" -> R.drawable.piece_spatial_bq
                else -> R.drawable.piece_spatial_bk
            }
        return PieceSet(
            id = id,
            name = name,
            styleTag = styleTag,
            white = listOf(r("wp"), r("wn"), r("wb"), r("wr"), r("wq"), r("wk")),
            black = listOf(r("bp"), r("bn"), r("bb"), r("br"), r("bq"), r("bk")),
        )
    }
}
