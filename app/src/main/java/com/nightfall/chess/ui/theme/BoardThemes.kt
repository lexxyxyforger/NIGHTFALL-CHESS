package com.nightfall.chess.ui.theme

import androidx.compose.ui.graphics.Color
import com.nightfall.chess.R

data class BoardTheme(
    val id: String,
    val name: String,
    val light: Color,
    val dark: Color,
)

data class PieceSet(
    val id: String,
    val name: String,
    val white: List<Int>,
    val black: List<Int>,
)

object BoardThemes {
    val colorblindBoard = BoardTheme("colorblind", "Colorblind Safe (Blue/Sand)", Color(0xFFF3EAD8), Color(0xFF2B6CB0))

    val boards =
        listOf(
            BoardTheme("obsidian_violet", "Purple Dusk", Color(0xFFDFDBF2), Color(0xFF5D4B9E)),
            BoardTheme("tournament", "Classic Green", Color(0xFFEBECD0), Color(0xFF739552)),
            BoardTheme("walnut", "Wood / Brown", Color(0xFFE8C99B), Color(0xFF9C6A3E)),
            BoardTheme("blue", "Tournament Blue", Color(0xFFDEE3E6), Color(0xFF4B7399)),
            BoardTheme("black_slate", "Black & Obsidian", Color(0xFFD1D5DB), Color(0xFF27272A)),
            BoardTheme("neon_cyber", "Neon Grid", Color(0xFF1F2437), Color(0xFF7C3AED)),
            BoardTheme("marble", "Royal Marble", Color(0xFFF3F4F6), Color(0xFF7E7B8C)),
            BoardTheme("minimal_stone", "Minimal Stone", Color(0xFFEEEEEE), Color(0xFFB5B5B5)),
            BoardTheme("dusk_amethyst", "Dusk Amethyst", Color(0xFFC8BEDE), Color(0xFF4A3673)),
            BoardTheme("midnight_slate", "Midnight Slate", Color(0xFFBCC6D6), Color(0xFF39445A)),
            colorblindBoard,
            BoardTheme("emerald_night", "Emerald Night", Color(0xFFDAE6DC), Color(0xFF2E6B52)),
            BoardTheme("brown", "Warm Oak", Color(0xFFEDD5AF), Color(0xFFB88662)),
            BoardTheme("ice", "Arctic Ice", Color(0xFFE6EEF5), Color(0xFF7B9FC2)),
            BoardTheme("rose_quartz", "Rose Quartz", Color(0xFFF2DCE3), Color(0xFF9E5A74)),
            BoardTheme("crimson_dark", "Crimson Dusk", Color(0xFFECD5CE), Color(0xFF9C4740)),
            BoardTheme("sandstone", "Sandstone", Color(0xFFE2DAC5), Color(0xFF8C8472)),
            BoardTheme("steel", "Brushed Steel", Color(0xFFCFCFCF), Color(0xFF6E7178)),
            BoardTheme("ocean", "Deep Ocean", Color(0xFFDFEBEE), Color(0xFF3D6889)),
            BoardTheme("coral", "Sunset Coral", Color(0xFFF7D6B0), Color(0xFFD4743A)),
            BoardTheme("cherry", "Cherrywood", Color(0xFFF0C9A0), Color(0xFF8C3524)),
            BoardTheme("cb_blue", "Colorblind Blue", Color(0xFFDCE9F7), Color(0xFF3B78B5)),
            BoardTheme("cb_orange", "Colorblind Orange", Color(0xFFFBE8D3), Color(0xFFD2792B)),
            BoardTheme("cb_high_contrast", "High Contrast", Color(0xFFFFFFFF), Color(0xFF1F2937)),
            BoardTheme("christmas_frost", "Christmas Frost 2026", Color(0xFFF2F7F4), Color(0xFF1D5E43)),
            BoardTheme("newyear_gold", "New Year 2027 Gold", Color(0xFFEBE4D2), Color(0xFF2B243D)),
        )

    val pieces =
        listOf(
            PieceSet(
                "neo",
                "Neo Vector",
                listOf(
                    R.drawable.piece_wp, R.drawable.piece_wn, R.drawable.piece_wb,
                    R.drawable.piece_wr, R.drawable.piece_wq, R.drawable.piece_wk,
                ),
                listOf(
                    R.drawable.piece_bp, R.drawable.piece_bn, R.drawable.piece_bb,
                    R.drawable.piece_br, R.drawable.piece_bq, R.drawable.piece_bk,
                ),
            ),
            png("warm", "Warm"),
            png("classic", "Classic"),
            png("chessnut", "Chessnut"),
            png("merida", "Merida"),
            png("mono", "Mono"),
            png("spatial", "Spatial"),
        )

    fun boardById(
        id: String,
        colorblindOverride: Boolean = false,
        customLightHex: Long = 0L,
        customDarkHex: Long = 0L,
    ): BoardTheme =
        when {
            colorblindOverride -> colorblindBoard
            id == "custom" && customLightHex != 0L && customDarkHex != 0L ->
                BoardTheme("custom", "Custom Palette", Color(customLightHex), Color(customDarkHex))
            else -> boards.firstOrNull { it.id == id } ?: boards[0]
        }

    fun pieceSetById(id: String): PieceSet = pieces.firstOrNull { it.id == id } ?: pieces[0]

    private fun png(id: String, name: String): PieceSet {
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
            id,
            name,
            listOf(r("wp"), r("wn"), r("wb"), r("wr"), r("wq"), r("wk")),
            listOf(r("bp"), r("bn"), r("bb"), r("br"), r("bq"), r("bk")),
        )
    }
}
