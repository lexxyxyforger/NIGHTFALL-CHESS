package com.nightfall.chess

import com.nightfall.chess.core.chess.ChessVariant
import com.nightfall.chess.core.chess.Game
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Pgn
import com.nightfall.chess.core.chess.Piece
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.chess.PreMoveResolver
import com.nightfall.chess.core.chess.PreMoveSpec
import com.nightfall.chess.core.chess.sqParse
import com.nightfall.chess.core.review.Label
import com.nightfall.chess.ui.navigation.Routes
import com.nightfall.chess.ui.theme.BoardThemes
import com.nightfall.chess.ui.theme.NightfallDesignTokens
import com.nightfall.chess.ui.theme.NightfallIcons
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Nightfall4OverhaulTest {
    @Test
    fun boardThemesProvideAtLeast20DistinctThemesWithSemanticTokensAndAliases() {
        val boards = BoardThemes.boards
        assertTrue("Expected at least 20 board themes, found ${boards.size}", boards.size >= 20)
        assertEquals("Duplicate board theme IDs found", boards.size, boards.map { it.id }.toSet().size)
        assertEquals("Duplicate board light/dark palettes found", boards.size, boards.map { it.light to it.dark }.toSet().size)

        for (board in boards) {
            assertTrue("Board name blank for ${board.id}", board.name.isNotBlank())
            assertNotEquals("Light and dark squares identical for ${board.id}", board.light, board.dark)
            assertNotEquals("Coordinate on light matches light square for ${board.id}", board.coordinateOnLight, board.light)
            assertNotEquals("Coordinate on dark matches dark square for ${board.id}", board.coordinateOnDark, board.dark)
            assertTrue("Last-move highlight transparent on ${board.id}", board.lastMoveTint.alpha > 0f)
            assertTrue("Selected tint transparent on ${board.id}", board.selectedTint.alpha > 0f)
            assertTrue("Legal hint color transparent on ${board.id}", board.legalHintColor.alpha > 0f)
            assertTrue("Check highlight transparent on ${board.id}", board.checkColor.alpha > 0f)
        }

        // Alias compatibility and special palettes
        assertEquals("tournament", BoardThemes.boardById("classic_green").id)
        assertEquals("obsidian_violet", BoardThemes.boardById("unknown_theme_fallback").id)
        assertEquals("nightfall_signature", BoardThemes.boardById("nightfall_signature").id)
        assertEquals(BoardThemes.colorblindBoard.id, BoardThemes.boardById("tournament", colorblindOverride = true).id)

        val custom = BoardThemes.boardById("custom", customLightHex = 0xFFEFECE6L, customDarkHex = 0xFF4A3B75L)
        assertEquals("custom", custom.id)
        assertNotEquals(custom.light, custom.dark)
    }

    @Test
    fun pieceSetsProvideAtLeast12CompleteSetsWithAll12ValidResources() {
        val sets = BoardThemes.pieces
        assertTrue("Expected at least 12 piece sets, found ${sets.size}", sets.size >= 12)
        assertEquals("Duplicate piece set IDs found", sets.size, sets.map { it.id }.toSet().size)

        for (set in sets) {
            assertTrue("Piece set name blank for ${set.id}", set.name.isNotBlank())
            assertTrue("Piece set styleTag blank for ${set.id}", set.styleTag.isNotBlank())
            assertEquals("White set must have 6 piece resources (${set.id})", 6, set.white.size)
            assertEquals("Black set must have 6 piece resources (${set.id})", 6, set.black.size)
            assertTrue("White resources must be non-zero (${set.id})", set.white.all { it != 0 })
            assertTrue("Black resources must be non-zero (${set.id})", set.black.all { it != 0 })
            val combined = (set.white + set.black).toSet()
            assertEquals("All 12 piece drawables in ${set.id} should map to distinct resources", 12, combined.size)
        }

        assertEquals("nightfall", BoardThemes.pieceSetById("nightfall").id)
        assertEquals("neo", BoardThemes.pieceSetById("nonexistent_piece_set").id)
    }

    @Test
    fun nightfallIconsCoverEveryMoveClassificationAndCategory() {
        val mappedIcons = Label.entries.map { NightfallIcons.forClassification(it) }
        assertEquals(Label.entries.size, mappedIcons.size)

        // Ensure core icon groups expose distinct non-null vectors cleanly
        assertNotEquals(NightfallIcons.Gameplay.Resign, NightfallIcons.Gameplay.Draw)
        assertNotEquals(NightfallIcons.Gameplay.FlipBoard, NightfallIcons.Gameplay.Takeback)
        assertNotEquals(NightfallIcons.App.SoundOn, NightfallIcons.App.SoundOff)
        assertTrue(NightfallDesignTokens.RadiusMd.value >= 8f)
        assertTrue(NightfallDesignTokens.ActionButtonSize.value >= 44f)
    }

    @Test
    fun gameplayMoveValidationPremovePromotionAndPgnRoundTripWork() {
        // Fool's mate checkmate check
        val f3 = Move(sqParse("f2"), sqParse("f3"))
        val e5 = Move(sqParse("e7"), sqParse("e5"))
        val g4 = Move(sqParse("g2"), sqParse("g4"))
        val qh4 = Move(sqParse("d8"), sqParse("h4"))

        var pos = Position.fromFen(Position.START_FEN)
        for (move in listOf(f3, e5, g4, qh4)) {
            assertTrue("Expected legal move ${move.uci}", pos.legalMoves().contains(move))
            pos = pos.play(move)
        }
        assertTrue(pos.inCheck())
        assertTrue(pos.legalMoves().isEmpty())

        val game =
            Game(
                headers = linkedMapOf(
                    "Event" to "Nightfall Overhaul Test",
                    "White" to "Player",
                    "Black" to "Loid",
                    "Result" to "0-1",
                ),
                startFen = Position.START_FEN,
                moves = listOf(f3, e5, g4, qh4),
            )
        val pgnText = game.toPgn()
        assertTrue(Pgn.looksLikePgn(pgnText))
        val parsed = Pgn.parse(pgnText)
        assertEquals("0-1", parsed.result)
        assertEquals(4, parsed.moves.size)
        assertEquals("d8h4", parsed.moves.last().uci)

        // Verify promotion pre-move resolution defaults cleanly
        val promoPos = Position.fromFen("k7/4P3/8/8/8/8/8/4K3 w - - 0 1")
        val resolved = PreMoveResolver.resolve(promoPos, ChessVariant.STANDARD, PreMoveSpec(sqParse("e7"), sqParse("e8"), Piece.QUEEN))
        assertNotNull(resolved)
        assertEquals("e7e8q", resolved!!.uci)
    }

    @Test
    fun navigationRoutesFormatParametersCleanly() {
        assertEquals("game_review/42", Routes.gameReview("42"))
        assertEquals("settings_category/BOARD_PIECES", Routes.settingsCategory("BOARD_PIECES"))
        assertEquals("live_game", Routes.LIVE_GAME)
    }
}
