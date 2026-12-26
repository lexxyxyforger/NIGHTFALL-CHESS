package com.nightfall.chess

import com.nightfall.chess.core.chess.ChessVariant
import com.nightfall.chess.core.chess.Game
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.chess.sqParse
import com.nightfall.chess.core.rating.LeagueEngine
import com.nightfall.chess.core.rating.TimeCategory
import com.nightfall.chess.core.review.Classifier
import com.nightfall.chess.core.review.EngineLine
import com.nightfall.chess.core.review.Explain
import com.nightfall.chess.core.review.OpeningBook
import com.nightfall.chess.core.review.PositionEval
import com.nightfall.chess.data.local.db.ActiveMatchEntity
import com.nightfall.chess.data.local.db.GameAnalysisEntity
import com.nightfall.chess.data.local.db.ProfileEntity
import com.nightfall.chess.data.local.db.RewardTransactionEntity
import com.nightfall.chess.engine.BotArchetype
import com.nightfall.chess.engine.BotCatalog
import com.nightfall.chess.engine.BotPersonalityEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Upgrade40Test {
    @Test
    fun botPersonalityEngineSelectsLegalMovesAndReflectsArchetypes() {
        // Position where White can castle short (e1g1 - positional/defensive) or give check/forward jump (f3g5 / b5f7+)
        val pos = Position.fromFen("r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4")
        val legal = pos.legalMoves()
        val castleMove = Move(sqParse("e1"), sqParse("g1"))
        val checkCapture = Move(sqParse("c4"), sqParse("f7"))
        assertTrue(legal.contains(castleMove))
        assertTrue(legal.contains(checkCapture))

        val candidates =
            listOf(
                EngineLine(move = castleMove.uci, cp = 35),
                EngineLine(move = checkCapture.uci, cp = 15), // Within tolerance window for mid-elo bots
            )

        val aggroBot = BotCatalog.bots.first { it.archetype == BotArchetype.AGGRESSIVE }.copy(rating = 1400, riskTolerance = 0.9f)
        val defBot = BotCatalog.bots.first { it.archetype == BotArchetype.POSITIONAL || it.archetype == BotArchetype.DEFENSIVE }.copy(rating = 1400)

        val aggroChoice = BotPersonalityEngine.selectCandidate(pos, legal, candidates, aggroBot, ChessVariant.STANDARD)
        val defChoice = BotPersonalityEngine.selectCandidate(pos, legal, candidates, defBot, ChessVariant.STANDARD)

        assertNotNull(aggroChoice)
        assertNotNull(defChoice)
        assertTrue(legal.contains(aggroChoice))
        assertTrue(legal.contains(defChoice))
        assertEquals(checkCapture, aggroChoice)
        assertEquals(castleMove, defChoice)
    }

    @Test
    fun botPersonalityEngineRejectsBlundersOutsideToleranceAndIllegalMoves() {
        val pos = Position.fromFen(Position.START_FEN)
        val legal = pos.legalMoves()
        val illegalUci = "e1e8"
        val bestMove = "e2e4"
        val hugeBlunder = "g2g4"
        val candidates =
            listOf(
                EngineLine(illegalUci, cp = 9999),
                EngineLine(bestMove, cp = 40),
                EngineLine(hugeBlunder, cp = -450),
            )
        val aggro = BotCatalog.bots.first { it.archetype == BotArchetype.GAMBIT_PLAYER }.copy(rating = 1500)
        val chosen = BotPersonalityEngine.selectCandidate(pos, legal, candidates, aggro)
        assertNotNull(chosen)
        assertEquals(bestMove, chosen!!.uci)
        assertFalse(chosen.uci == illegalUci)
    }

    @Test
    fun phantomCoachDetectsRealForkPatternAndCandidateAlternatives() {
        // Knight moves from c3 to d5? Let's craft a clean real fork position:
        // White Knight on b4 moves to c6 forking Black King on e7 and Black Queen on a5!
        val startFen = "8/4k3/8/q7/1N6/8/8/6K1 w - - 0 1"
        val startPos = Position.fromFen(startFen)
        val forkMove = Move(sqParse("b4"), sqParse("c6"))
        assertTrue(startPos.legalMoves().contains(forkMove))

        val game = Game(linkedMapOf("Result" to "*"), startFen, listOf(forkMove), listOf(null))
        val evals = listOf(
            PositionEval(listOf(EngineLine("b4c6", cp = 900)), depth = 12),
            PositionEval(listOf(EngineLine("e7d6", cp = 950)), depth = 12),
        )
        val review = Classifier.review(game, evals, OpeningBook.EMPTY)

        val advice = Explain.coachAdvice(review, 0)
        assertTrue(advice.isNotEmpty())
        assertTrue("Expected fork detection note, got: $advice", advice.any { it.contains("Fork", ignoreCase = true) })
        assertTrue("Expected check detection note, got: $advice", advice.any { it.contains("Check", ignoreCase = true) })
    }

    @Test
    fun sharedLeagueEngineMatchesAcrossProfileCategoriesAndEntitiesPreserveIntegrity() {
        val profile = ProfileEntity(username = "NightfallTest", rapidRating = 1580, blitzRating = 1160)
        assertEquals(1580, LeagueEngine.ratingForCategory(profile, TimeCategory.RAPID))
        assertEquals(1160, LeagueEngine.ratingForCategory(profile, TimeCategory.BLITZ))
        assertEquals("Gold I", LeagueEngine.leagueFor(1580).name)
        assertEquals("Silver II", LeagueEngine.leagueFor(1160).name)

        // Room v5 entity defaults remain deterministic and offline-safe
        val active = ActiveMatchEntity(botId = "phantom", whiteClockSec = 595.4, blackClockSec = 600.0)
        val tx = RewardTransactionEntity(txKey = "daily_1", source = "DAILY_TASK", xpDelta = 60, coinDelta = 30, description = "Warmup")
        val analysis = GameAnalysisEntity(
            gameId = "g1",
            depth = 14,
            openingAccuracyWhite = 92.5,
            middlegameAccuracyWhite = 84.0,
            endgameAccuracyWhite = 79.0,
            openingAccuracyBlack = 88.0,
            middlegameAccuracyBlack = 80.0,
            endgameAccuracyBlack = 75.0,
            summaryNote = "Tested",
            evalJson = "[]",
        )
        assertEquals("local_player", active.profileId)
        assertEquals("Stockfish 17.1", analysis.engineVersion)
        assertEquals(60, tx.xpDelta)
    }
}
