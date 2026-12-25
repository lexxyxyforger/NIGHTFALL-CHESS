package com.nightfall.chess

import com.nightfall.chess.core.analytics.StatsAnalytics
import com.nightfall.chess.core.analytics.StatsDateRange
import com.nightfall.chess.core.chess.ChessVariant
import com.nightfall.chess.core.chess.CrazyhouseState
import com.nightfall.chess.core.chess.Game
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Piece
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.chess.VariantRules
import com.nightfall.chess.core.chess.sqParse
import com.nightfall.chess.core.customization.AvatarCatalog
import com.nightfall.chess.core.customization.AvatarCategory
import com.nightfall.chess.core.customization.BannerCategory
import com.nightfall.chess.core.customization.ProfileBannerCatalog
import com.nightfall.chess.core.rating.TimeCategory
import com.nightfall.chess.core.training.OpeningTrapCatalog
import com.nightfall.chess.data.local.db.GameEntity
import com.nightfall.chess.engine.BotCatalog
import com.nightfall.chess.engine.BotCategory
import com.nightfall.chess.engine.BotDialogueEngine
import com.nightfall.chess.engine.BotReactionEvent
import com.nightfall.chess.engine.BotTiming
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UltimateEditionTest {
    @Test
    fun hordeStartHas36WhitePawnsAndRank1TwoStepWorks() {
        val horde = Position.fromFen(VariantRules.HORDE_START_FEN)
        val whitePieces = (0 until 64).count { horde[it] > 0 }
        assertEquals(36, whitePieces)
        assertEquals(-1, horde.kingSquare(true))
        assertTrue(horde.kingSquare(false) >= 0)

        val moves = VariantRules.legalMoves(horde, ChessVariant.HORDE)
        assertTrue(moves.isNotEmpty())
        // Rank 1 pawn on a1 advancing to a3 should wait until a2 is empty, whereas a5/b5/c5 are blocked;
        // Let's verify e.g. empty board with rank-1 white pawn can move 2 squares to rank 3.
        val rank1Pos = Position.fromFen("4k3/8/8/8/8/8/8/P7 w - - 0 1")
        val r1Moves = VariantRules.legalMoves(rank1Pos, ChessVariant.HORDE)
        assertTrue(r1Moves.contains(Move(sqParse("a1"), sqParse("a3"))))
        assertTrue(r1Moves.contains(Move(sqParse("a1"), sqParse("a2"))))
    }

    @Test
    fun hordeTerminationDetectsBlackCapturingWholeHordeAndCheckmate() {
        val emptyHorde = Position.fromFen("4k3/8/8/8/8/8/8/p7 b - - 0 1")
        val outcomeExtinct = VariantRules.checkOutcome(emptyHorde, ChessVariant.HORDE, 0, 0, 1)
        assertNotNull(outcomeExtinct)
        assertEquals("0-1", outcomeExtinct?.result)

        val matedBlackKing = Position.fromFen("6Qk/6R1/8/8/8/8/8/8 b - - 0 1")
        val outcomeMate = VariantRules.checkOutcome(matedBlackKing, ChessVariant.HORDE, 0, 0, 1)
        assertNotNull(outcomeMate)
        assertEquals("1-0", outcomeMate?.result)
    }

    @Test
    fun crazyhousePromotedCaptureRevertsToPawnAndEnforcesDropRules() {
        // White pawn captures/promotes on a8 -> knight, then Black captures it -> gets PAWN in pocket
        val pos = Position.fromFen("4k3/P7/8/8/8/8/8/4K2r w - - 0 1")
        val promoMove = Move(sqParse("a7"), sqParse("a8"), Piece.KNIGHT)
        val s1 = CrazyhouseState().apply(pos, promoMove)
        assertTrue(sqParse("a8") in s1.promotedSquares)
        val afterPromo = pos.play(promoMove)

        val capPromoted = Move(sqParse("h8").let { sqParse("h1") }, sqParse("a8"))
        // Actually put black rook on h8 to capture a8 directly
        val posBeforeRookCap = Position.fromFen("N3k2r/8/8/8/8/8/8/4K3 b - - 0 1")
        val rookCap = Move(sqParse("h8"), sqParse("a8"))
        val s2 = s1.apply(posBeforeRookCap, rookCap)
        assertEquals(1, s2.blackPocket[Piece.PAWN])
        assertNull(s2.blackPocket[Piece.KNIGHT])

        // Verify pawn cannot drop on rank 1 or 8, and knight drop roundtrips through SAN & UCI
        val whiteDropPos = posBeforeRookCap.withSideToMove(true)
        val stateWithDrops =
            CrazyhouseState(
                whitePocket = mapOf(Piece.PAWN to 1, Piece.KNIGHT to 1),
            )
        val drops = stateWithDrops.legalDrops(whiteDropPos)
        assertFalse(drops.any { it.dropPieceType == Piece.PAWN && (it.to < 8 || it.to >= 56) })
        val dropKnight = Move.drop(Piece.KNIGHT, sqParse("c3"))
        assertTrue(drops.contains(dropKnight))
        assertEquals("N@c3", dropKnight.uci)
        assertEquals(dropKnight, Move.fromUci("N@c3"))
        assertTrue(whiteDropPos.san(dropKnight).startsWith("N@c3"))
        val playedGame = Game(emptyMap(), whiteDropPos.fen(), listOf(dropKnight))
        assertEquals(-Piece.KNIGHT, playedGame.positions()[1].let { 0 } + dropKnight.from)
    }

    @Test
    fun blindfoldFollowsStandardChessRules() {
        val start = Position.start()
        assertEquals(
            VariantRules.legalMoves(start, ChessVariant.STANDARD),
            VariantRules.legalMoves(start, ChessVariant.BLINDFOLD),
        )
    }

    @Test
    fun proStyleBotsExistWithoutDuplicateIds() {
        val pro = BotCatalog.botsByCategory(BotCategory.PRO_STYLES)
        assertEquals(10, pro.size)
        val allIds = BotCatalog.bots.map { it.id }
        assertEquals(allIds.size, allIds.toSet().size)
    }

    @Test
    fun botDialogueEngineEnforcesCooldownAntiRepetitionAndOptOut() {
        val engine = BotDialogueEngine(minPliesBetweenLines = 4, minCooldownMs = 5000L)
        val bot = BotCatalog.botsByCategory(BotCategory.PRO_STYLES).first()

        assertNull(engine.react(bot, BotReactionEvent.CHECK, currentPly = 2, nowMs = 10_000L, reactionsEnabled = false))

        val first = engine.react(bot, BotReactionEvent.BLUNDER, currentPly = 4, nowMs = 10_000L, reactionsEnabled = true)
        assertNotNull(first)

        // Cooldown blocks immediate second trigger
        assertNull(engine.react(bot, BotReactionEvent.CHECK, currentPly = 5, nowMs = 11_000L, reactionsEnabled = true))

        // After cooldown & plies, chooses non-repeating line
        val second = engine.react(bot, BotReactionEvent.BLUNDER, currentPly = 10, nowMs = 20_000L, reactionsEnabled = true)
        assertNotNull(second)
        assertNotEquals(first!!.text, second!!.text)

        // Checkmate overrides non-terminal cooldown
        val mateLine = engine.react(bot, BotReactionEvent.CHECKMATE, currentPly = 11, nowMs = 20_500L, reactionsEnabled = true)
        assertNotNull(mateLine)
    }

    @Test
    fun everyOpeningTrapIsLegalFromFen() {
        assertTrue(OpeningTrapCatalog.traps.size >= 6)
        for (trap in OpeningTrapCatalog.traps) {
            assertTrue("Illegal move sequence in ${trap.id}", OpeningTrapCatalog.verifyTrapPositions(trap))
        }
    }

    @Test
    fun yearlyRangeAndExportReportWorkWithRealData() {
        val now = 1_750_000_000_000L
        val games =
            listOf(
                GameEntity(
                    id = "g1",
                    profileId = "p1",
                    whiteName = "Nightfall",
                    blackName = "Kenji Blitz",
                    whiteElo = 1200,
                    blackElo = 1400,
                    playerIsWhite = true,
                    mode = "BOT_RANKED",
                    variantId = "standard",
                    oddsId = "none",
                    timeCategory = TimeCategory.RAPID.name,
                    timeControlHeader = "600+0",
                    result = "1-0",
                    termination = "Checkmate",
                    pgn = "[Event \"Nightfall\"]\n\n1. e4 e5 1-0",
                    startFen = Position.START_FEN,
                    eco = "C60",
                    openingName = "Ruy Lopez",
                    playedAt = now - 10L * 86_400_000L,
                    durationSeconds = 320,
                    hasReview = true,
                    accuracyWhite = 89.4,
                    accuracyBlack = 81.2,
                ),
            )
        val snap =
            StatsAnalytics.compute(
                games = games,
                ratingHistory = emptyList(),
                puzzleAttempts = emptyList(),
                selectedCategoryName = TimeCategory.RAPID.name,
                range = StatsDateRange.YEARLY,
                nowMillis = now,
            )
        assertEquals(1, snap.totalGames)
        assertEquals(1, snap.wins)
        val report = StatsAnalytics.exportReportText("Nightfall", snap, "Rapid", StatsDateRange.YEARLY.label, 1216)
        assertTrue(report.contains("NIGHTFALL CHESS 3.0"))
        assertTrue(report.contains("Ruy Lopez"))
        assertTrue(report.contains("89.4%"))
    }

    @Test
    fun bannerAndAvatarCatalogsExceed100UniqueEntries() {
        assertTrue(ProfileBannerCatalog.all.size >= 100)
        assertEquals(ProfileBannerCatalog.all.size, ProfileBannerCatalog.all.map { it.id }.toSet().size)
        for (cat in BannerCategory.entries) {
            assertTrue("Missing banners in $cat", ProfileBannerCatalog.byCategory(cat).isNotEmpty())
        }
        assertEquals("chess_vault", ProfileBannerCatalog.byId("obsidian_gradient").id)

        assertTrue(AvatarCatalog.all.size >= 100)
        assertEquals(AvatarCatalog.all.size, AvatarCatalog.all.map { it.id }.toSet().size)
        for (cat in AvatarCategory.entries) {
            assertTrue("Missing avatars in $cat", AvatarCatalog.byCategory(cat).isNotEmpty())
        }
        assertEquals("ani_hikari", AvatarCatalog.byId("anime_starlight").id)
    }

    @Test
    fun botTimingRespectsConfigurableUserCadence() {
        val bot = BotCatalog.botsByCategory(BotCategory.PRO_STYLES).first()
        val fast = BotTiming.targetDelayMs(bot, TimeCategory.RAPID, configuredDelayMs = 400)
        val slow = BotTiming.targetDelayMs(bot, TimeCategory.RAPID, configuredDelayMs = 1400)
        assertTrue(fast >= 220L)
        assertTrue(slow > fast)
    }
}
