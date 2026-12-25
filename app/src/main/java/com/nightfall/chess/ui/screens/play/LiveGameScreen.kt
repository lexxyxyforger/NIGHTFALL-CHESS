package com.nightfall.chess.ui.screens.play

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.chess.ChessVariant
import com.nightfall.chess.core.chess.Clock
import com.nightfall.chess.core.chess.CrazyhouseState
import com.nightfall.chess.core.chess.Game
import com.nightfall.chess.core.chess.MaterialOdds
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Piece
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.chess.VariantRules
import com.nightfall.chess.core.customization.EmojiCatalog
import com.nightfall.chess.core.customization.VictoryAnimationStyle
import com.nightfall.chess.core.rating.TimeCategory
import com.nightfall.chess.core.training.EndgameDrills
import com.nightfall.chess.data.local.db.ProfileEntity
import com.nightfall.chess.data.local.prefs.BoardOrientation
import com.nightfall.chess.data.local.prefs.UserSettings
import com.nightfall.chess.data.repository.NightfallRepository
import com.nightfall.chess.engine.BotDialogueEngine
import com.nightfall.chess.engine.BotDialogueLine
import com.nightfall.chess.engine.BotReactionEvent
import com.nightfall.chess.engine.BotTiming
import com.nightfall.chess.engine.StockfishEngineManager
import com.nightfall.chess.ui.MatchLaunchConfig
import com.nightfall.chess.ui.audio.SoundEvent
import com.nightfall.chess.ui.audio.SoundPlayer
import com.nightfall.chess.ui.board.InteractiveBoard
import com.nightfall.chess.ui.theme.BoardThemes
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

private fun materialBalanceWhite(pos: Position): Int {
    var score = 0
    for (s in 0 until 64) {
        val p = pos[s]
        if (p == 0) continue
        val v =
            when (abs(p)) {
                Piece.PAWN -> 1
                Piece.KNIGHT, Piece.BISHOP -> 3
                Piece.ROOK -> 5
                Piece.QUEEN -> 9
                else -> 0
            }
        score += if (p > 0) v else -v
    }
    return score
}

private fun capturedSummary(counts: Map<Int, Int>): String {
    val glyphs = mapOf(Piece.QUEEN to "♛", Piece.ROOK to "♜", Piece.BISHOP to "♝", Piece.KNIGHT to "♞", Piece.PAWN to "♟")
    val order = listOf(Piece.QUEEN, Piece.ROOK, Piece.BISHOP, Piece.KNIGHT, Piece.PAWN)
    return order.mapNotNull { pt ->
        val c = counts[pt] ?: 0
        if (c <= 0) null else if (c == 1) glyphs[pt] else "${glyphs[pt]}×$c"
    }.joinToString(" ")
}

@Composable
fun LiveGameScreen(
    config: MatchLaunchConfig,
    profile: ProfileEntity?,
    settings: UserSettings,
    repo: NightfallRepository,
    stockfish: StockfishEngineManager,
    soundPlayer: SoundPlayer,
    onBack: () -> Unit,
    onReviewGame: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val startFen = config.customStartFen ?: Position.START_FEN
    val startPos = remember(startFen) { Position.fromFen(startFen) }

    var positions by remember(startFen) { mutableStateOf(listOf(startPos)) }
    var moves by remember(startFen) { mutableStateOf(listOf<Move>()) }
    var clocksHistory by remember(startFen) { mutableStateOf(listOf<Double?>()) }

    var whiteClock by remember(config) { mutableDoubleStateOf(config.timePreset.baseSeconds.toDouble()) }
    var blackClock by remember(config) { mutableDoubleStateOf(config.timePreset.baseSeconds.toDouble()) }
    var turnDelayRemaining by remember(config) { mutableDoubleStateOf(config.timePreset.delaySeconds.toDouble()) }
    var flipped by remember(config, settings.boardOrientation) {
        mutableStateOf(
            when (settings.boardOrientation) {
                BoardOrientation.WHITE -> false
                BoardOrientation.BLACK -> true
                BoardOrientation.AUTO -> !config.playerIsWhite
            },
        )
    }
    var paused by remember { mutableStateOf(false) }

    var whiteChecksDelivered by remember(startFen) { mutableIntStateOf(0) }
    var blackChecksDelivered by remember(startFen) { mutableIntStateOf(0) }
    var crazyhouseHistory by remember(startFen) { mutableStateOf(listOf(CrazyhouseState())) }
    var selectedDropPiece by remember(startFen) { mutableStateOf<Int?>(null) }
    var blindfoldPeek by remember(startFen) { mutableStateOf(false) }
    var elapsedMatchSeconds by remember(startFen) { mutableIntStateOf(0) }

    LaunchedEffect(blindfoldPeek) {
        if (blindfoldPeek) {
            delay(2000)
            blindfoldPeek = false
        }
    }

    var gameOverResult by remember { mutableStateOf<String?>(null) }
    var gameOverReason by remember { mutableStateOf<String?>(null) }
    var savedGameId by remember { mutableStateOf<String?>(null) }
    var rankedSummary by remember { mutableStateOf<com.nightfall.chess.data.repository.RankedMatchResultSummary?>(null) }
    var finishedPgn by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        repo.rankedMatchResults.collect { summary ->
            if (gameOverResult != null) {
                rankedSummary = summary
            }
        }
    }
    var showPgnSheet by remember { mutableStateOf(false) }
    var hintMove by remember { mutableStateOf<Move?>(null) }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var botThinking by remember { mutableStateOf(false) }
    var confirmResign by remember { mutableStateOf(false) }
    var engineMissingNote by remember { mutableStateOf<String?>(null) }

    var coachBanner by remember { mutableStateOf<String?>(null) }
    var botDialogue by remember { mutableStateOf<BotDialogueLine?>(null) }
    val dialogueEngine = remember(config.bot.id, startFen) { BotDialogueEngine() }
    var lastPlayerEvalCp by remember(startFen) { mutableStateOf<Int?>(null) }
    var showEmojiTray by remember { mutableStateOf(false) }
    var activeReactionGlyph by remember { mutableStateOf<String?>(null) }
    val reactionScale = remember { Animatable(0.5f) }

    LaunchedEffect(botDialogue) {
        if (botDialogue != null) {
            delay(3600)
            botDialogue = null
        }
    }

    val favoriteEmojis = remember(settings.favoriteEmojiIdsCsv) {
        EmojiCatalog.parseCsvIds(settings.favoriteEmojiIdsCsv).mapNotNull { EmojiCatalog.byId(it) }.ifEmpty { EmojiCatalog.all.take(6) }
    }

    LaunchedEffect(activeReactionGlyph) {
        if (activeReactionGlyph != null) {
            reactionScale.snapTo(0.4f)
            reactionScale.animateTo(1.3f, spring(dampingRatio = 0.45f, stiffness = 450f))
            delay(1400)
            activeReactionGlyph = null
        }
    }

    val currentPos = positions.last()
    val isPlayerTurn = config.isTwoPlayer || currentPos.white == config.playerIsWhite
    val playerElo =
        when (config.timePreset.category) {
            TimeCategory.BULLET -> profile?.bulletRating ?: 1200
            TimeCategory.BLITZ -> profile?.blitzRating ?: 1200
            TimeCategory.RAPID -> profile?.rapidRating ?: 1200
            TimeCategory.CLASSICAL -> profile?.classicalRating ?: 1200
            TimeCategory.VARIANT -> profile?.variantRating ?: 1200
            else -> profile?.rapidRating ?: 1200
        }
    val whiteName = if (config.isTwoPlayer) "Player White" else if (config.playerIsWhite) (profile?.username ?: "You") else config.bot.name
    val blackName = if (config.isTwoPlayer) "Player Black" else if (!config.playerIsWhite) (profile?.username ?: "You") else config.bot.name
    val whiteElo = if (config.isTwoPlayer) null else if (config.playerIsWhite) playerElo else config.bot.rating
    val blackElo = if (config.isTwoPlayer) null else if (!config.playerIsWhite) playerElo else config.bot.rating
    val balanceWhite = remember(currentPos.fen()) { materialBalanceWhite(currentPos) }

    fun finalizeGame(result: String, reason: String) {
        if (gameOverResult != null) return
        gameOverResult = result
        gameOverReason = reason
        soundPlayer.play(SoundEvent.End, settings)
        if (!config.isTwoPlayer && settings.botReactionsEnabled) {
            val playerWon = (result == "1-0" && config.playerIsWhite) || (result == "0-1" && !config.playerIsWhite)
            val endEvent =
                when {
                    result == "1/2-1/2" -> BotReactionEvent.DRAW
                    playerWon -> BotReactionEvent.DEFEAT
                    reason.contains("Checkmate", ignoreCase = true) -> BotReactionEvent.CHECKMATE
                    else -> BotReactionEvent.VICTORY
                }
            botDialogue = dialogueEngine.react(config.bot, endEvent, moves.size, reactionsEnabled = settings.botReactionsEnabled)
        }
        if (moves.isEmpty()) return
        val headers = LinkedHashMap<String, String>()
        headers["Event"] =
            when {
                config.tournamentId != null -> "Nightfall Local AI Tournament"
                config.isTwoPlayer -> "Nightfall Local 2P"
                config.rated -> "Nightfall Ranked Bot Match"
                else -> "Nightfall Casual Match"
            }
        headers["White"] = whiteName
        headers["Black"] = blackName
        whiteElo?.let { headers["WhiteElo"] = it.toString() }
        blackElo?.let { headers["BlackElo"] = it.toString() }
        headers["TimeControl"] = config.timePreset.headerValue
        headers["Result"] = result
        headers["Termination"] = reason
        if (config.variant != ChessVariant.STANDARD) headers["Variant"] = config.variant.title
        if (startFen != Position.START_FEN) {
            headers["SetUp"] = "1"
            headers["FEN"] = startFen
        }
        val g = Game(headers, startFen, moves, clocksHistory)
        finishedPgn = g.toPgn()
        val modeTag =
            when {
                config.tournamentId != null -> "TOURNAMENT"
                config.endgameDrillId != null -> "ENDGAME"
                config.variant != ChessVariant.STANDARD -> "VARIANT"
                config.isTwoPlayer -> "LOCAL_2P"
                config.rated -> "BOT_RANKED"
                else -> "BOT_CASUAL"
            }
        scope.launch {
            val saved =
                repo.recordFinishedGame(
                    game = g,
                    playerIsWhite = config.playerIsWhite,
                    mode = modeTag,
                    variantId = config.variant.id,
                    oddsId = config.odds.id,
                    timeCategory = config.timePreset.category,
                    opponentRating = if (config.isTwoPlayer) null else config.bot.rating,
                    termination = reason,
                    durationSeconds = elapsedMatchSeconds,
                    rated = config.rated && config.endgameDrillId == null,
                )
            savedGameId = saved.id
            config.tournamentId?.let { tid ->
                repo.advanceTournamentRound(tid, result)
            }
            val drillId = config.endgameDrillId
            if (drillId != null) {
                val playerWon = (result == "1-0" && config.playerIsWhite) || (result == "0-1" && !config.playerIsWhite)
                val drill = EndgameDrills.drills.firstOrNull { it.id == drillId }
                val drawGoal = drill?.objective?.contains("draw", ignoreCase = true) == true && result == "1/2-1/2"
                if (playerWon || drawGoal) {
                    repo.markEndgameCompleted(drillId, (moves.size + 1) / 2)
                }
            }
        }
    }

    fun applyMove(m: Move) {
        if (gameOverResult != null) return
        val before = positions.last()
        val after = VariantRules.play(before, m, config.variant)
        val nextCrazyhouse =
            if (config.variant == ChessVariant.CRAZYHOUSE) {
                crazyhouseHistory.last().apply(before, m)
            } else {
                CrazyhouseState()
            }
        soundPlayer.play(if (m.isDrop) SoundEvent.Move else soundPlayer.eventFor(before, m), settings)
        hintMove = null
        selectedDropPiece = null

        if (config.variant == ChessVariant.THREE_CHECK && after.kingSquare(after.white) >= 0 && after.inCheck()) {
            if (before.white) whiteChecksDelivered++ else blackChecksDelivered++
        }

        val inc = config.timePreset.incrementSeconds.toDouble()
        val postClock =
            if (before.white) {
                whiteClock = (whiteClock + inc).coerceAtLeast(0.0)
                whiteClock
            } else {
                blackClock = (blackClock + inc).coerceAtLeast(0.0)
                blackClock
            }
        turnDelayRemaining = config.timePreset.delaySeconds.toDouble()

        val nextPositions = positions + after
        positions = nextPositions
        moves = moves + m
        clocksHistory = clocksHistory + postClock
        crazyhouseHistory = crazyhouseHistory + nextCrazyhouse

        val repCount = nextPositions.count { it.zobristKey == after.zobristKey }
        val outcome = VariantRules.checkOutcome(after, config.variant, whiteChecksDelivered, blackChecksDelivered, repCount, nextCrazyhouse)
        if (outcome != null) {
            finalizeGame(outcome.result, outcome.reason)
            return
        }

        val playerJustMoved = before.white == config.playerIsWhite
        if (!config.isTwoPlayer && settings.botReactionsEnabled) {
            val immediateEvent =
                dialogueEngine.detectMoveEvent(
                    before = before,
                    after = after,
                    move = m,
                    materialBeforeWhite = materialBalanceWhite(before),
                    materialAfterWhite = materialBalanceWhite(after),
                    prevPlayerEvalCp = null,
                    newPlayerEvalCp = null,
                    playerMoved = playerJustMoved,
                )
            if (immediateEvent != null) {
                dialogueEngine.react(config.bot, immediateEvent, nextPositions.size - 1, reactionsEnabled = settings.botReactionsEnabled)?.let {
                    botDialogue = it
                }
            }
        }

        // Live Play Coach + eval-aware bot reactions when engine available
        val standardCoachEligible = !config.rated && settings.coachEnabled && playerJustMoved && config.variant == ChessVariant.STANDARD
        val standardEvalReaction = !config.isTwoPlayer && settings.botReactionsEnabled && config.variant == ChessVariant.STANDARD
        if ((standardCoachEligible || standardEvalReaction) && stockfish.isAvailable()) {
            val playedSan = if (!m.isDrop) before.san(m) else m.uci
            scope.launch {
                val analysis = runCatching { stockfish.analyseOnce(after.fen(), depth = 9, lines = 1) }.getOrNull()
                val cpWhite = analysis?.lines?.firstOrNull()?.cp
                val cpFromPlayer = cpWhite?.let { if (config.playerIsWhite) it else -it }
                if (cpFromPlayer != null) {
                    if (standardCoachEligible) {
                        coachBanner =
                            when {
                                cpFromPlayer <= -220 -> "Coach Warning ($playedSan): Heavy tactical vulnerability (%.2f pawns). Check loose pieces or king safety.".format(cpFromPlayer / 100.0)
                                cpFromPlayer >= 180 -> "Coach Praise ($playedSan): Strong advantage (+%.2f pawns). Keep piece pressure active!".format(cpFromPlayer / 100.0)
                                after.inCheck() -> "Coach Note ($playedSan): Clean forcing check keeps initiative."
                                else -> null
                            }
                    }
                    if (standardEvalReaction) {
                        val ev =
                            dialogueEngine.detectMoveEvent(
                                before = before,
                                after = after,
                                move = m,
                                materialBeforeWhite = materialBalanceWhite(before),
                                materialAfterWhite = materialBalanceWhite(after),
                                prevPlayerEvalCp = lastPlayerEvalCp,
                                newPlayerEvalCp = cpFromPlayer,
                                playerMoved = playerJustMoved,
                            )
                        if (ev != null && ev != BotReactionEvent.CHECK) {
                            dialogueEngine.react(config.bot, ev, nextPositions.size - 1, reactionsEnabled = settings.botReactionsEnabled)?.let {
                                botDialogue = it
                            }
                        }
                    }
                    lastPlayerEvalCp = cpFromPlayer
                }
            }
        }
    }

    // Authoritative local clock loop
    LaunchedEffect(positions.size, gameOverResult, paused) {
        if (moves.isEmpty() || gameOverResult != null || paused) return@LaunchedEffect
        var tickMs = 0
        while (gameOverResult == null && !paused) {
            delay(100)
            tickMs += 100
            if (tickMs % 1000 == 0) elapsedMatchSeconds++
            if (turnDelayRemaining > 0.0) {
                turnDelayRemaining = (turnDelayRemaining - 0.1).coerceAtLeast(0.0)
                continue
            }
            if (positions.last().white) {
                whiteClock = (whiteClock - 0.1).coerceAtLeast(0.0)
                if (whiteClock <= 0.0) {
                    finalizeGame("0-1", "White flagged on time")
                    break
                }
            } else {
                blackClock = (blackClock - 0.1).coerceAtLeast(0.0)
                if (blackClock <= 0.0) {
                    finalizeGame("1-0", "Black flagged on time")
                    break
                }
            }
        }
    }

    // Natural Bot Move Calculation & Timing
    LaunchedEffect(positions.size, gameOverResult, paused) {
        val expectedPly = positions.size
        if (config.isTwoPlayer || gameOverResult != null || paused) return@LaunchedEffect
        val pos = positions.last()
        if (pos.white == config.playerIsWhite) return@LaunchedEffect
        val chState = crazyhouseHistory.lastOrNull() ?: CrazyhouseState()
        val legal = VariantRules.legalMovesWithDrops(pos, config.variant, chState)
        if (legal.isEmpty()) return@LaunchedEffect

        botThinking = true
        val startWall = System.currentTimeMillis()
        val standardLike = config.variant == ChessVariant.STANDARD || config.variant == ChessVariant.BLINDFOLD
        val chosenMove: Move? =
            if (!standardLike || !stockfish.isAvailable()) {
                if (!stockfish.isAvailable() && standardLike) {
                    engineMissingNote = "Stockfish binary missing — fallback legal move heuristic active."
                }
                legal.maxByOrNull { m ->
                    var score = 0
                    val next = VariantRules.play(pos, m, config.variant)
                    if (next.kingSquare(next.white) >= 0 && next.inCheck()) score += 45
                    if (pos.isCapture(m)) score += 60
                    if (m.isDrop) score += 25 + m.dropPieceType * 6
                    score
                }
            } else {
                val botClock = if (pos.white) whiteClock else blackClock
                val cappedThink = config.bot.thinkMs.coerceAtMost(((botClock * 1000.0) / 4.0).toInt().coerceAtLeast(80))
                val uci = runCatching {
                    stockfish.botMove(pos.fen(), config.bot.skill, config.bot.limitElo, cappedThink)
                }.getOrNull()
                uci?.let { runCatching { Move.fromUci(it) }.getOrNull() }?.takeIf { legal.contains(it) } ?: legal.randomOrNull()
            }

        if (positions.size != expectedPly || gameOverResult != null || paused) {
            botThinking = false
            return@LaunchedEffect
        }

        val elapsed = System.currentTimeMillis() - startWall
        val botClockSec = if (pos.white) whiteClock else blackClock
        val afterPreview = chosenMove?.let { VariantRules.play(pos, it, config.variant) }
        val targetMs =
            BotTiming.targetDelayMs(
                bot = config.bot,
                category = config.timePreset.category,
                legalMoveCount = legal.size,
                isCapture = chosenMove?.let { pos.isCapture(it) } == true,
                isCheck = afterPreview?.let { it.kingSquare(it.white) >= 0 && it.inCheck() } == true,
                configuredDelayMs = settings.botDelayMs,
            ).coerceAtMost((botClockSec * 250).toLong().coerceAtLeast(180L))
        val extraWait = (targetMs - elapsed).coerceAtLeast(0L)
        if (extraWait > 0) delay(extraWait)

        botThinking = false
        if (chosenMove != null && positions.size == expectedPly && gameOverResult == null && !paused) {
            applyMove(chosenMove)
        }
    }

    val topIsWhite = flipped
    val topName = if (topIsWhite) whiteName else blackName
    val bottomName = if (topIsWhite) blackName else whiteName
    val topElo = if (topIsWhite) whiteElo else blackElo
    val bottomElo = if (topIsWhite) blackElo else whiteElo
    val topClock = if (topIsWhite) whiteClock else blackClock
    val bottomClock = if (topIsWhite) blackClock else whiteClock
    val topTurn = currentPos.white == topIsWhite && gameOverResult == null
    val bottomTurn = currentPos.white != topIsWhite && gameOverResult == null
    val topLead = if (topIsWhite) balanceWhite else -balanceWhite
    val bottomLead = if (topIsWhite) -balanceWhite else balanceWhite
    val capCounts = remember(currentPos.fen()) { currentPos.capturedCounts() }
    val topCapturedText = remember(capCounts, topIsWhite) {
        capturedSummary(if (topIsWhite) capCounts.first else capCounts.second)
    }
    val bottomCapturedText = remember(capCounts, topIsWhite) {
        capturedSummary(if (topIsWhite) capCounts.second else capCounts.first)
    }

    val listState = rememberLazyListState()
    val sans = remember(moves) { moves.mapIndexed { i, m -> positions[i].san(m) } }
    val moveTimes =
        remember(moves, clocksHistory, config.timePreset) {
            moves.indices.map { i ->
                val before = if (i >= 2) clocksHistory.getOrNull(i - 2) else config.timePreset.baseSeconds.toDouble()
                val after = clocksHistory.getOrNull(i)
                if (before != null && after != null) {
                    (before - after + config.timePreset.incrementSeconds).coerceAtLeast(0.0)
                } else {
                    null
                }
            }
        }
    LaunchedEffect(sans.size) { if (sans.isNotEmpty()) listState.animateScrollToItem(sans.lastIndex) }

    val subtitleParts = buildList {
        add(config.timePreset.label)
        if (config.variant != ChessVariant.STANDARD) add(config.variant.title)
        if (config.odds != MaterialOdds.NONE) add(config.odds.title)
        if (config.rated) add("Ranked") else if (!config.isTwoPlayer) add("Casual")
    }.joinToString(" · ")

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = if (config.isTwoPlayer) "Pass & Play" else "vs ${config.bot.name}",
            subtitle = subtitleParts,
            onBack = onBack,
        )

        LazyRow(
            state = listState,
            modifier = Modifier.fillMaxWidth().background(NfColors.Charcoal).padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (sans.isEmpty()) {
                item { Text("White to move · \"${config.bot.introduction}\"", style = nfBody(12, color = NfColors.TextMuted), maxLines = 1, overflow = TextOverflow.Ellipsis) }
            } else {
                itemsIndexed(sans) { idx, san ->
                    val prefix = if (idx % 2 == 0) "${idx / 2 + 1}." else ""
                    val isLast = idx == sans.lastIndex
                    Column(
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isLast) NfColors.ElectricPurple.copy(alpha = 0.18f) else Color.Transparent)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = "$prefix$san",
                            style = nfBody(13, if (isLast) FontWeight.Bold else FontWeight.Normal, if (isLast) NfColors.ElectricPurple else NfColors.TextSecondary),
                        )
                        if (settings.showMoveTimes) {
                            moveTimes.getOrNull(idx)?.let { spent ->
                                Text(Clock.spent(spent), style = nfBody(9, color = NfColors.TextMuted))
                            }
                        }
                    }
                }
            }
        }

        coachBanner?.let { note ->
            Text(
                note,
                style = nfBody(11, FontWeight.Bold, NfColors.Cyan),
                modifier = Modifier.fillMaxWidth().background(NfColors.SurfaceHigh).padding(horizontal = 14.dp, vertical = 5.dp),
            )
        }

        val currentCrazyhouse = crazyhouseHistory.lastOrNull() ?: CrazyhouseState()
        val activePocket = currentCrazyhouse.pocketFor(currentPos.white)
        val legalDropMoves = remember(currentPos.fen(), currentCrazyhouse, config.variant) {
            if (config.variant == ChessVariant.CRAZYHOUSE) currentCrazyhouse.legalDrops(currentPos) else emptyList()
        }

        if (config.variant == ChessVariant.THREE_CHECK) {
            Text(
                "Checks delivered — White: $whiteChecksDelivered/3 · Black: $blackChecksDelivered/3",
                style = nfBody(12, FontWeight.Bold, NfColors.Cyan),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        } else if (config.variant == ChessVariant.CRAZYHOUSE) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Pocket:", style = nfBody(11, FontWeight.Bold, NfColors.Lavender))
                val pocketTypes = listOf(Piece.QUEEN, Piece.ROOK, Piece.BISHOP, Piece.KNIGHT, Piece.PAWN)
                for (pt in pocketTypes) {
                    val count = activePocket[pt] ?: 0
                    if (count > 0) {
                        val isSel = selectedDropPiece == pt
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) NfColors.ElectricPurple.copy(alpha = 0.3f) else NfColors.SurfaceHigh)
                                .border(1.dp, if (isSel) NfColors.ElectricPurple else NfColors.Border, RoundedCornerShape(8.dp))
                                .clickable(enabled = isPlayerTurn && gameOverResult == null) {
                                    selectedDropPiece = if (isSel) null else pt
                                }
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                        ) {
                            Text("${Piece.letter(pt)}×$count", style = nfBody(12, FontWeight.Bold, if (isSel) NfColors.ElectricPurple else NfColors.TextPrimary))
                        }
                    }
                }
                if (activePocket.values.none { it > 0 }) {
                    Text("Capture pieces to drop them", style = nfBody(11, color = NfColors.TextMuted))
                }
            }
        }

        engineMissingNote?.let {
            Text(it, style = nfBody(11, color = NfColors.Amber), modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
        }

        Box(Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 6.dp)) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
                PlayerClockRow(
                    name = topName,
                    elo = topElo,
                    materialLead = topLead,
                    capturedGlyphs = topCapturedText,
                    seconds = topClock,
                    active = topTurn,
                    thinking = botThinking && !config.isTwoPlayer && topTurn,
                    avatarId = if (!config.isTwoPlayer && config.playerIsWhite) config.opponentAvatarId else null,
                )

                botDialogue?.let { line ->
                    if (!config.isTwoPlayer && settings.botReactionsEnabled) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(NfColors.SurfaceHigh)
                                .border(1.dp, Color(config.bot.accentHex).copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("${line.emoji} ${config.bot.name}: ", style = nfBody(11, FontWeight.Bold, Color(config.bot.accentHex)))
                            Text(line.text, style = nfBody(12, color = NfColors.TextPrimary), maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                InteractiveBoard(
                    position = currentPos,
                    flipped = flipped,
                    last = moves.lastOrNull(),
                    arrows = hintMove?.let { listOf(it) } ?: emptyList(),
                    theme = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard, settings.customBoardLightHex, settings.customBoardDarkHex),
                    pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
                    variant = config.variant,
                    enabled = isPlayerTurn && gameOverResult == null && !botThinking && !paused,
                    showCoordinates = settings.showCoordinates,
                    coordinateStyle = settings.coordinateStyle,
                    legalIndicatorStyle = settings.legalIndicatorStyle,
                    animePieceThemeId = settings.animePieceThemeId,
                    highlightLast = settings.highlightLastMove,
                    animationSpeed = settings.animationSpeed,
                    reducedMotion = settings.reduceMotion,
                    dragAndDropEnabled = settings.dragAndDrop,
                    tapToMoveEnabled = settings.tapToMove,
                    legalHintsEnabled = settings.showLegalHints,
                    moveConfirmation = settings.moveConfirmation,
                    hapticFeedback = settings.hapticFeedback,
                    autoQueen = settings.autoQueen,
                    showLabels = settings.showBoardLabels,
                    hidePieces = config.variant == ChessVariant.BLINDFOLD && !blindfoldPeek && gameOverResult == null,
                    extraDropMoves = legalDropMoves,
                    selectedDropPiece = selectedDropPiece,
                    onClearDrop = { selectedDropPiece = null },
                    onMove = { applyMove(it) },
                )

                PlayerClockRow(bottomName, bottomElo, bottomLead, bottomCapturedText, bottomClock, bottomTurn, false)
            }

            activeReactionGlyph?.let { glyph ->
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .scale(reactionScale.value)
                        .clip(RoundedCornerShape(24.dp))
                        .background(NfColors.Charcoal.copy(alpha = 0.88f))
                        .border(1.5.dp, NfColors.ElectricPurple, RoundedCornerShape(24.dp))
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    Text(glyph, style = nfDisplay(36))
                }
            }
        }

        if (showEmojiTray && gameOverResult == null) {
            LazyRow(
                Modifier.fillMaxWidth().background(NfColors.Surface).padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(favoriteEmojis, key = { it.id }) { em ->
                    Text(
                        em.glyph,
                        style = nfDisplay(22),
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable {
                            activeReactionGlyph = em.glyph
                            showEmojiTray = false
                        }.padding(4.dp),
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = gameOverResult != null,
            enter = fadeIn() + scaleIn(initialScale = 0.94f),
        ) {
            val victoryGlyph =
                when (settings.victoryAnimation) {
                    VictoryAnimationStyle.CROWN -> "👑"
                    VictoryAnimationStyle.CONFETTI -> "🎉"
                    VictoryAnimationStyle.VIOLET_BURST -> "✨"
                    VictoryAnimationStyle.MINIMAL -> ""
                }
            NightfallCard(Modifier.padding(horizontal = 12.dp), highlighted = true) {
                Text("$victoryGlyph ${gameOverResult ?: ""} · ${gameOverReason ?: ""}".trim(), style = nfDisplay(17))
                Spacer(Modifier.height(4.dp))
                Text(
                    "$whiteName vs $blackName · ${(moves.size + 1) / 2} moves · ${elapsedMatchSeconds / 60}m ${elapsedMatchSeconds % 60}s",
                    style = nfBody(12, color = NfColors.TextSecondary),
                )
                rankedSummary?.let { rs ->
                    Spacer(Modifier.height(8.dp))
                    val deltaSign = if (rs.update.delta >= 0) "+${rs.update.delta}" else "${rs.update.delta}"
                    val deltaCol = if (rs.update.delta >= 0) NfColors.Emerald else NfColors.Crimson
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(NfColors.SurfaceHigh)
                            .border(1.dp, deltaCol.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${rs.category.label} Ranked ELO", style = nfBody(12, FontWeight.Bold, NfColors.Lavender))
                            Text("${rs.update.oldRating} → ${rs.update.newRating} ($deltaSign)", style = nfDisplay(14, deltaCol))
                        }
                        Text(rs.update.reason, style = nfBody(11, color = NfColors.TextSecondary))
                        rs.transition?.let { tr ->
                            val trCol = if (tr.promoted) NfColors.Amber else NfColors.Crimson
                            Text(
                                "${if (tr.promoted) "LEAGUE PROMOTION!" else "League Demotion"} ${tr.from.emblem} ${tr.from.name} → ${tr.to.emblem} ${tr.to.name}",
                                style = nfDisplay(13, trCol),
                            )
                        } ?: run {
                            Text("Standing: ${rs.leagueAfter.emblem} ${rs.leagueAfter.name}", style = nfBody(11, FontWeight.Bold, Color(rs.leagueAfter.colorHex)))
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    savedGameId?.let { gid ->
                        if (config.variant == ChessVariant.STANDARD) {
                            NightfallPrimaryButton(
                                text = "Game Review",
                                onClick = { onReviewGame(gid) },
                                modifier = Modifier.weight(1f),
                                height = 44.dp,
                            )
                        }
                    }
                    NightfallSecondaryButton(
                        text = "Rematch",
                        onClick = {
                            positions = listOf(startPos)
                            moves = emptyList()
                            clocksHistory = emptyList()
                            whiteClock = config.timePreset.baseSeconds.toDouble()
                            blackClock = config.timePreset.baseSeconds.toDouble()
                            turnDelayRemaining = config.timePreset.delaySeconds.toDouble()
                            whiteChecksDelivered = 0
                            blackChecksDelivered = 0
                            crazyhouseHistory = listOf(CrazyhouseState())
                            selectedDropPiece = null
                            blindfoldPeek = false
                            elapsedMatchSeconds = 0
                            gameOverResult = null
                            gameOverReason = null
                            savedGameId = null
                            rankedSummary = null
                            finishedPgn = null
                            showPgnSheet = false
                            hintMove = null
                            coachBanner = null
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                finishedPgn?.let { pgnText ->
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NightfallSecondaryButton(
                            text = if (showPgnSheet) "Hide PGN" else "View PGN",
                            onClick = { showPgnSheet = !showPgnSheet },
                            modifier = Modifier.weight(1f),
                            height = 38.dp,
                        )
                        NightfallSecondaryButton(
                            text = "Copy PGN",
                            onClick = { clipboard.setText(AnnotatedString(pgnText)) },
                            modifier = Modifier.weight(1f),
                            height = 38.dp,
                        )
                        NightfallSecondaryButton(
                            text = "Share PGN",
                            onClick = {
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Nightfall Chess Game ($whiteName vs $blackName)")
                                    putExtra(Intent.EXTRA_TEXT, pgnText)
                                }
                                context.startActivity(Intent.createChooser(send, "Share PGN"))
                            },
                            modifier = Modifier.weight(1f),
                            height = 38.dp,
                        )
                    }
                    if (showPgnSheet) {
                        Spacer(Modifier.height(8.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(NfColors.Obsidian)
                                .border(1.dp, NfColors.Border, RoundedCornerShape(10.dp))
                                .verticalScroll(rememberScrollState())
                                .padding(10.dp),
                        ) {
                            Text(pgnText, style = nfBody(11, color = NfColors.Lavender))
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        if (gameOverResult == null) {
            Row(
                Modifier.fillMaxWidth().background(NfColors.Charcoal).horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GameActionPill("Flip") { flipped = !flipped }
                GameActionPill("😊") { showEmojiTray = !showEmojiTray }
                if (config.variant == ChessVariant.BLINDFOLD) {
                    GameActionPill(if (blindfoldPeek) "Peeking…" else "Peek") { blindfoldPeek = true }
                }
                if (!config.rated) {
                    GameActionPill(if (paused) "Resume" else "Pause") { paused = !paused }
                }
                if (!config.rated && config.variant == ChessVariant.STANDARD) {
                    GameActionPill("Coach Hint") {
                        if (isPlayerTurn && stockfish.isAvailable()) {
                            scope.launch {
                                val hintTime = if (settings.stockfishTimeMs > 0) settings.stockfishTimeMs.coerceIn(100, 3000) else 350
                                val uci = runCatching { stockfish.botMove(currentPos.fen(), 20, null, hintTime) }.getOrNull()
                                val m = uci?.let { runCatching { Move.fromUci(it) }.getOrNull() }
                                hintMove = m
                                if (m != null) coachBanner = "Coach Suggests: ${currentPos.san(m)}"
                            }
                        }
                    }
                }
                if (config.isTwoPlayer) {
                    GameActionPill("Draw") { finalizeGame("1/2-1/2", "Draw by agreement") }
                } else if (!config.rated) {
                    GameActionPill("Undo") {
                        if (moves.size >= 2 && !botThinking) {
                            positions = positions.dropLast(2)
                            moves = moves.dropLast(2)
                            clocksHistory = clocksHistory.dropLast(2)
                            if (crazyhouseHistory.size > 2) crazyhouseHistory = crazyhouseHistory.dropLast(2)
                            selectedDropPiece = null
                        }
                    }
                }
                GameActionPill("Resign") { confirmResign = true }
            }
        }
    }

    if (confirmResign) {
        AlertDialog(
            onDismissRequest = { confirmResign = false },
            containerColor = NfColors.Charcoal,
            title = { Text("Resign Match?", style = nfDisplay(18)) },
            text = { Text("Forfeit this match and record the outcome?", style = nfBody(14, color = NfColors.TextSecondary)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmResign = false
                    val loserWhite = if (config.isTwoPlayer) currentPos.white else config.playerIsWhite
                    finalizeGame(if (loserWhite) "0-1" else "1-0", "Resignation")
                }) {
                    Text("Resign", style = nfBody(14, FontWeight.Bold, NfColors.Crimson))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmResign = false }) {
                    Text("Continue", style = nfBody(14, FontWeight.Bold, NfColors.ElectricPurple))
                }
            },
        )
    }
}

@Composable
private fun PlayerClockRow(
    name: String,
    elo: Int?,
    materialLead: Int,
    capturedGlyphs: String,
    seconds: Double,
    active: Boolean,
    thinking: Boolean,
    avatarId: String? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) NfColors.SurfaceHigh else NfColors.Charcoal)
            .border(1.dp, if (active) NfColors.ElectricPurple else NfColors.Border, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        avatarId?.let { id ->
            val av = com.nightfall.chess.core.customization.AvatarCatalog.byId(id)
            Box(
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, NfColors.ElectricPurple, CircleShape),
            ) {
                com.nightfall.chess.ui.theme.AvatarPortraitCanvas(av, Modifier.fillMaxSize())
            }
            Spacer(Modifier.width(10.dp))
        }
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(name, style = nfDisplay(15), maxLines = 1, overflow = TextOverflow.Ellipsis)
                elo?.let {
                    Spacer(Modifier.width(6.dp))
                    Text("($it)", style = nfBody(12, FontWeight.Bold, NfColors.Lavender))
                }
                if (materialLead > 0) {
                    Spacer(Modifier.width(6.dp))
                    Text("+$materialLead", style = nfBody(12, FontWeight.Bold, NfColors.Emerald))
                }
            }
            if (thinking) {
                Text("Thinking…", style = nfBody(11, FontWeight.Bold, NfColors.Cyan))
            } else if (capturedGlyphs.isNotBlank()) {
                Text(capturedGlyphs, style = nfBody(11, color = NfColors.TextSecondary), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Box(
            Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (active) NfColors.ElectricPurple.copy(alpha = 0.22f) else NfColors.Obsidian)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(
                Clock.show(seconds),
                style = nfDisplay(17, if (seconds < 15.0 && active) NfColors.Crimson else NfColors.TextPrimary),
            )
        }
    }
}

@Composable
private fun GameActionPill(label: String, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(NfColors.SurfaceHigh)
            .border(1.dp, NfColors.Border, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 9.dp),
    ) {
        Text(label, style = nfBody(12, FontWeight.Bold, NfColors.TextPrimary))
    }
}
