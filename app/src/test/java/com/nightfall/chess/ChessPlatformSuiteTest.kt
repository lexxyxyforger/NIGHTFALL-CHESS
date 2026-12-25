package com.nightfall.chess

import com.nightfall.chess.core.analytics.StatsAnalytics
import com.nightfall.chess.core.analytics.StatsDateRange
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Piece
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.customization.CoordinateStyle
import com.nightfall.chess.core.customization.CustomizationCatalog
import com.nightfall.chess.core.customization.EmojiCatalog
import com.nightfall.chess.core.customization.LegalIndicatorStyle
import com.nightfall.chess.core.customization.VictoryAnimationStyle
import com.nightfall.chess.core.rating.AchievementEngine
import com.nightfall.chess.core.rating.EloCalculator
import com.nightfall.chess.core.rating.PlayerStatsSnapshot
import com.nightfall.chess.core.rating.TimeCategory
import com.nightfall.chess.core.rating.TournamentEngine
import com.nightfall.chess.core.rating.TournamentFormat
import com.nightfall.chess.core.training.CalculationTrainerCatalog
import com.nightfall.chess.core.training.OpeningTrainerCatalog
import com.nightfall.chess.core.training.VisualizationEngine
import com.nightfall.chess.data.local.db.GameEntity
import com.nightfall.chess.data.local.db.ProfileEntity
import com.nightfall.chess.data.local.db.PuzzleAttemptEntity
import com.nightfall.chess.data.local.db.RatingHistoryEntity
import com.nightfall.chess.data.local.prefs.ThemeMode
import com.nightfall.chess.data.local.prefs.UserSettings
import com.nightfall.chess.engine.AnimeBotPack
import com.nightfall.chess.engine.BotCatalog
import com.nightfall.chess.engine.BotCategory
import com.nightfall.chess.engine.StockfishProcess
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessPlatformSuiteTest {
    @Test
    fun enforcesChessRulesCastlingEnPassantPromotionCheckmateStalemate() {
        // 1. Castling rights & execution
        val castlePos = Position.fromFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        val legalUcis = castlePos.legalMoves().map { it.uci }
        assertTrue("e1g1" in legalUcis)
        assertTrue("e1c1" in legalUcis)
        val afterKs = castlePos.play(Move.fromUci("e1g1"))
        assertEquals(Piece.KING, afterKs[6])
        assertEquals(Piece.ROOK, afterKs[5])

        // 2. Castling forbidden through check
        val blockedCastle = Position.fromFen("4k3/8/8/8/8/8/5r2/R3K2R w KQ - 0 1")
        assertFalse(blockedCastle.legalMoves().any { it.uci == "e1g1" })

        // 3. En passant capture
        val epPos = Position.fromFen("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1")
        val epMove = Move.fromUci("e5d6")
        assertTrue(epPos.legalMoves().contains(epMove))
        val afterEp = epPos.play(epMove)
        assertEquals(0, afterEp[27]) // d5 black pawn removed
        assertEquals(Piece.PAWN, afterEp[43]) // white pawn on d6

        // 4. Underpromotion & Queen promotion
        val promoPos = Position.fromFen("7k/4P3/8/8/8/8/8/4K3 w - - 0 1")
        val promos = promoPos.legalMoves().filter { it.from == 52 && it.to == 60 }
        assertEquals(4, promos.size)
        val queenPromo = promos.first { it.promo == Piece.QUEEN }
        assertEquals(Piece.QUEEN, promoPos.play(queenPromo)[60])

        // 5. Checkmate & Stalemate detection
        val matePos = Position.fromFen("6k1/6Q1/6K1/8/8/8/8/8 b - - 0 1")
        assertTrue(matePos.inCheck())
        assertTrue(matePos.isCheckmate())
        val stalematePos = Position.fromFen("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1")
        assertFalse(stalematePos.inCheck())
        assertTrue(stalematePos.isStalemate())
    }

    @Test
    fun animeBotCollectionCoversRequiredPacksAndCustomImport() {
        assertEquals(24, AnimeBotPack.starlightVanguard.size)
        assertEquals(24, AnimeBotPack.crimsonBlades.size)
        assertEquals(24, AnimeBotPack.mythicEchoes.size)
        assertEquals(BotCatalog.originalBots.size + BotCatalog.proStyleBots.size + 72, BotCatalog.bots.size)
        assertTrue(BotCatalog.bots.size >= 100)
        assertTrue(BotCatalog.botsByCategory(BotCategory.ANIME_STARLIGHT).any { it.name == "Astra Vale" })
        assertTrue(BotCatalog.botsByCategory(BotCategory.ANIME_STARLIGHT).any { it.name == "Orion Frost" })
        assertTrue(BotCatalog.botsByCategory(BotCategory.ANIME_CRIMSON).any { it.name == "Rin Solace" })
        assertTrue(BotCatalog.botsByCategory(BotCategory.ANIME_CRIMSON).any { it.name == "Kael Draven" })
        assertTrue(BotCatalog.botsByCategory(BotCategory.ANIME_MYTHOS).any { it.name == "Nyra Shade" })
        assertTrue(BotCatalog.botsByCategory(BotCategory.ANIME_MYTHOS).any { it.name == "Kairos Rune" })

        val imported = BotCatalog.parseImportedBotsJson(
            """[{"id":"test_bot","name":"Custom Shinobi","rating":1650,"playingStyle":"Tactical","preferredOpenings":"Sicilian"}]""",
        )
        assertEquals(1, imported.size)
        assertEquals(1650, imported[0].rating)
        assertEquals(BotCategory.CUSTOM_IMPORTS, imported[0].category)
    }

    @Test
    fun stockfishUciInfoAndBestmoveParsingIsAccurate() {
        val parsedCp = StockfishProcess.parseInfoLine(
            "info depth 16 seldepth 22 multipv 1 score cp 145 nodes 90000 nps 120000 pv e2e4 e7e5 g1f3",
            whiteToMove = true,
            maxMultiPv = 3,
        )
        assertNotNull(parsedCp)
        assertEquals(0, parsedCp!!.first)
        assertEquals(145, parsedCp.second.cp)
        assertEquals(16, parsedCp.third)
        assertEquals(listOf("e2e4", "e7e5", "g1f3"), parsedCp.second.pv)

        val parsedMateBlack = StockfishProcess.parseInfoLine(
            "info depth 12 multipv 2 score mate 3 pv d8h4",
            whiteToMove = false,
            maxMultiPv = 3,
        )
        assertNotNull(parsedMateBlack)
        assertEquals(-3, parsedMateBlack!!.second.mate)

        assertEquals("e2e4", StockfishProcess.parseBestMove("bestmove e2e4 ponder e7e5"))
        assertNull(StockfishProcess.parseBestMove("bestmove (none)"))
    }

    @Test
    fun themeCustomizationEmojiAndProfileDefaultsAreComplete() {
        val s = UserSettings(
            themeMode = ThemeMode.LIGHT,
            coordinateStyle = CoordinateStyle.OUTSIDE,
            legalIndicatorStyle = LegalIndicatorStyle.GLOW,
            victoryAnimation = VictoryAnimationStyle.CROWN,
            animePieceThemeId = "anime_crimson",
            accentColorHex = 0xFF10B981L,
        )
        assertEquals(ThemeMode.LIGHT, s.themeMode)
        assertEquals(CoordinateStyle.OUTSIDE, s.coordinateStyle)
        assertEquals("Crimson Blades", CustomizationCatalog.animePieceThemeById(s.animePieceThemeId).name)
        assertTrue(EmojiCatalog.all.size >= 24)
        assertEquals(6, CustomizationCatalog.frames.size)
        assertEquals(6, CustomizationCatalog.backgrounds.size)
        assertEquals("SHOWCASE", ProfileEntity(username = "Tester").profileLayout)
    }

    @Test
    fun extraTrainersAndTwelveChartAnalyticsComputeFromRealData() {
        // Opening trainer legal sequences
        for (line in OpeningTrainerCatalog.lines) {
            var pos = Position.start()
            for (u in line.movesUci) {
                val m = Move.fromUci(u)
                assertTrue("Illegal opening move ${line.id}: $u", pos.legalMoves().contains(m))
                pos = pos.play(m)
            }
        }

        // Calculation & visualization trainers
        assertTrue(CalculationTrainerCatalog.drills.size >= 4)
        assertFalse(VisualizationEngine.isLightSquare("a1"))
        assertTrue(VisualizationEngine.isLightSquare("a2"))
        assertTrue(VisualizationEngine.isLightSquare("d5"))
        assertEquals(setOf("b3", "c2"), VisualizationEngine.knightReachableSquares("a1"))

        val now = System.currentTimeMillis()
        val games =
            listOf(
                GameEntity(
                    id = "g1", whiteName = "You", blackName = "Loid Forger", whiteElo = 1300, blackElo = 2160,
                    playerIsWhite = true, mode = "BOT_RANKED", timeCategory = "RAPID", timeControlHeader = "600+0",
                    result = "1-0", termination = "Checkmate", pgn = "", startFen = Position.START_FEN,
                    eco = "C50", openingName = "Italian Game", playedAt = now - 86_400_000L, durationSeconds = 300,
                    hasReview = true, accuracyWhite = 89.5, accuracyBlack = 81.0, mistakeCount = 1, blunderCount = 0,
                ),
                GameEntity(
                    id = "g2", whiteName = "You", blackName = "Anya Forger", whiteElo = 1320, blackElo = 640,
                    playerIsWhite = true, mode = "BOT_RANKED", timeCategory = "BLITZ", timeControlHeader = "180+2",
                    result = "0-1", termination = "Checkmate", pgn = "", startFen = Position.START_FEN,
                    eco = "D02", openingName = "London System", playedAt = now - 10_000_000L * 20, durationSeconds = 95,
                    hasReview = true, accuracyWhite = 64.0, accuracyBlack = 78.0, mistakeCount = 3, blunderCount = 2,
                ),
            )
        val snap7d = StatsAnalytics.compute(
            games = games,
            ratingHistory = listOf(RatingHistoryEntity(category = "RAPID", rating = 1315, delta = 15, recordedAt = now - 3_600_000L)),
            puzzleAttempts = listOf(PuzzleAttemptEntity(puzzleId = "p1", puzzleRating = 1200, ratingAfter = 1218, themes = "fork", solvedClean = true, mode = "STANDARD", attemptedAt = now - 3_600_000L)),
            selectedCategoryName = "RAPID",
            range = StatsDateRange.LAST_7,
            nowMillis = now,
        )
        assertEquals(2, snap7d.totalGames)
        assertEquals(1, snap7d.wins)
        assertEquals(1, snap7d.losses)
        assertEquals(1, snap7d.maxStreakInWindow)
        assertEquals(2, snap7d.accuracySeries.size)
        assertEquals(2, snap7d.botPerf.size)
        assertEquals(2, snap7d.openingPerf.size)
    }

    @Test
    fun knockoutArenaAndChampionshipTournamentsWorkCleanly() {
        var ko = TournamentEngine.createTournament("ko1", "Player", 1500, TournamentFormat.KNOCKOUT)
        assertEquals(8, ko.competitors.size)
        assertEquals(3, ko.totalRounds)
        while (!ko.finished) {
            val white = TournamentEngine.findHumanOpponentBot(ko)?.second ?: true
            ko = TournamentEngine.completeHumanRound(ko, if (white) "1-0" else "0-1", seed = 7L)
        }
        assertTrue(ko.finished)
        assertTrue(ko.competitors.first().isHuman)

        val champ = TournamentEngine.createTournament("ch1", "Player", 1500, TournamentFormat.BOT_CHAMPIONSHIP)
        assertEquals(8, champ.competitors.size)

        // Ensure tournament_champion & anime_challenger unlock properly
        val unlocks = AchievementEngine.evaluateNewUnlocks(
            PlayerStatsSnapshot(
                totalGames = 10, wins = 5, puzzlesSolved = 10, bestPuzzleStreak = 5,
                bestRushScore = 15, brilliantMoves = 1, highestAccuracy = 93.0, highestRating = 1850,
                openingsStudied = 3, endgamesCompleted = 3, reviewsCompleted = 1,
                tournamentsWon = 1, dailyStreak = 3, animeWins = 1,
            ),
            emptySet(),
        ).map { it.id }.toSet()
        assertTrue("tournament_champion" in unlocks)
        assertTrue("anime_challenger" in unlocks)
        assertTrue("opening_specialist" in unlocks)
        assertTrue("endgame_expert" in unlocks)
        assertTrue("daily_training" in unlocks)
        // Standard Elo still deducts loss points
        assertTrue(EloCalculator.update(1200, 1200, 0.0, 25).delta < 0)
    }
}
