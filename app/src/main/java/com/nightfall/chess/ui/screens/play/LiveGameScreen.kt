package com.nightfall.chess.ui.screens.play

import android.content.Intent
import android.os.SystemClock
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nightfall.chess.core.chess.ChessVariant
import com.nightfall.chess.core.chess.Clock
import com.nightfall.chess.core.chess.CrazyhouseState
import com.nightfall.chess.core.chess.Game
import com.nightfall.chess.core.chess.MaterialOdds
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Piece
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.chess.PreMoveResolver
import com.nightfall.chess.core.chess.PreMoveSpec
import com.nightfall.chess.core.chess.VariantRules
import com.nightfall.chess.core.customization.EmojiCatalog
import com.nightfall.chess.core.customization.VictoryAnimationStyle
import com.nightfall.chess.core.rating.TimeCategory
import com.nightfall.chess.core.review.EngineLine
import com.nightfall.chess.core.review.OpeningBook
import com.nightfall.chess.core.settings.NotationFormatter
import com.nightfall.chess.core.training.EndgameDrills
import com.nightfall.chess.data.local.db.ActiveMatchEntity
import com.nightfall.chess.data.local.db.ProfileEntity
import com.nightfall.chess.data.local.prefs.BoardOrientation
import com.nightfall.chess.data.local.prefs.ClockPosition
import com.nightfall.chess.data.local.prefs.CoordinateFormat
import com.nightfall.chess.data.local.prefs.UserSettings
import com.nightfall.chess.data.repository.NightfallRepository
import com.nightfall.chess.engine.BotDialogueEngine
import com.nightfall.chess.engine.BotDialogueLine
import com.nightfall.chess.engine.BotPersonalityEngine
import com.nightfall.chess.engine.BotReactionEvent
import com.nightfall.chess.engine.BotTiming
import com.nightfall.chess.engine.StockfishEngineManager
import com.nightfall.chess.ui.MatchLaunchConfig
import com.nightfall.chess.ui.audio.NightfallHaptics
import com.nightfall.chess.ui.audio.SoundEvent
import com.nightfall.chess.ui.audio.SoundPlayer
import com.nightfall.chess.ui.board.InteractiveBoard
import com.nightfall.chess.ui.notifications.LocalNotificationHelper
import com.nightfall.chess.ui.theme.BoardThemes
import com.nightfall.chess.ui.theme.ChessBoardContainer
import com.nightfall.chess.ui.theme.EvaluationBar
import com.nightfall.chess.ui.theme.GameActionButton
import com.nightfall.chess.ui.theme.IconActionButton
import com.nightfall.chess.ui.theme.MoveHistoryPanel
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallIcons
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTag
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.PlayerInfoCard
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
    onOpenAnalysis: (String) -> Unit = {},
    onToggleSound: (Boolean) -> Unit = {},
    onReturnHome: () -> Unit = onBack,
) {
    val scope = rememberCoroutineScope()
    val resumed = config.resumeMatch
    val startFen = resumed?.startFen?.takeIf { it.isNotBlank() } ?: config.customStartFen ?: Position.START_FEN
    val startPos = remember(startFen) { Position.fromFen(startFen) }

    val restoredData =
        remember(config) {
            if (resumed == null || resumed.movesUciCsv.isBlank()) {
                Triple(listOf(startPos), emptyList<Move>(), listOf(CrazyhouseState()))
            } else {
                val ucis = resumed.movesUciCsv.split(',').filter { it.isNotBlank() }
                val posAcc = ArrayList<Position>(ucis.size + 1).apply { add(startPos) }
                val moveAcc = ArrayList<Move>(ucis.size)
                val chAcc = ArrayList<CrazyhouseState>(ucis.size + 1).apply { add(CrazyhouseState()) }
                for (u in ucis) {
                    val m = runCatching { Move.fromUci(u) }.getOrNull() ?: break
                    val prev = posAcc.last()
                    posAcc.add(VariantRules.play(prev, m, config.variant))
                    chAcc.add(if (config.variant == ChessVariant.CRAZYHOUSE) chAcc.last().apply(prev, m) else CrazyhouseState())
                    moveAcc.add(m)
                }
                Triple(posAcc.toList(), moveAcc.toList(), chAcc.toList())
            }
        }
    val restoredClocks =
        remember(config) {
            if (resumed == null || resumed.clocksCsv.isBlank()) {
                emptyList()
            } else {
                resumed.clocksCsv.split(',').map { it.toDoubleOrNull() }
            }
        }

    var positions by remember(config) { mutableStateOf(restoredData.first) }
    var moves by remember(config) { mutableStateOf(restoredData.second) }
    var clocksHistory by remember(config) { mutableStateOf(restoredClocks) }
    var viewPlyIndex by remember(config) { mutableStateOf<Int?>(null) }
    var queuedPreMove by remember(config) { mutableStateOf<PreMoveSpec?>(null) }

    var whiteClock by remember(config) { mutableDoubleStateOf(resumed?.whiteClockSec ?: config.timePreset.baseSeconds.toDouble()) }
    var blackClock by remember(config) { mutableDoubleStateOf(resumed?.blackClockSec ?: config.timePreset.baseSeconds.toDouble()) }
    var turnDelayRemaining by remember(config) { mutableDoubleStateOf(resumed?.turnDelayRemainingSec ?: config.timePreset.delaySeconds.toDouble()) }
    var flipped by remember(config, settings.boardOrientation) {
        mutableStateOf(
            when (settings.boardOrientation) {
                BoardOrientation.WHITE -> false
                BoardOrientation.BLACK -> true
                BoardOrientation.AUTO -> !config.playerIsWhite
            },
        )
    }
    var paused by remember(config) { mutableStateOf(resumed?.paused ?: false) }

    var whiteChecksDelivered by remember(config) { mutableIntStateOf(resumed?.whiteChecksDelivered ?: 0) }
    var blackChecksDelivered by remember(config) { mutableIntStateOf(resumed?.blackChecksDelivered ?: 0) }
    var crazyhouseHistory by remember(config) { mutableStateOf(restoredData.third) }
    var selectedDropPiece by remember(startFen) { mutableStateOf<Int?>(null) }
    var blindfoldPeek by remember(startFen) { mutableStateOf(false) }
    var elapsedMatchSeconds by remember(config) { mutableIntStateOf(resumed?.elapsedMatchSeconds ?: 0) }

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
    var confirmDraw by remember { mutableStateOf(false) }
    var lowTimeAlertedWhite by remember(config) { mutableStateOf(false) }
    var lowTimeAlertedBlack by remember(config) { mutableStateOf(false) }
    var engineMissingNote by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(config) {
        soundPlayer.playGameStart(settings)
    }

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
            val shouldSave = config.rated || config.tournamentId != null || config.endgameDrillId != null || settings.autoSaveGames
            if (shouldSave) {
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
                if (settings.autoOpenReview && config.variant == ChessVariant.STANDARD) {
                    onReviewGame(saved.id)
                    return@launch
                }
            }
            if (settings.notifyGameCompletion) {
                LocalNotificationHelper.postOfflineAlert(
                    context = context,
                    settings = settings,
                    categoryEnabled = settings.notifyGameCompletion,
                    notificationId = (whiteName + blackName + moves.size).hashCode(),
                    title = "Match Finished: $result",
                    body = "$whiteName vs $blackName · $reason",
                )
            }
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
        if (settings.hapticMoveConfirm) NightfallHaptics.pulseMoveConfirm(context, settings)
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
        viewPlyIndex = null
        val outcome = VariantRules.checkOutcome(after, config.variant, whiteChecksDelivered, blackChecksDelivered, repCount, nextCrazyhouse)
        if (outcome != null) {
            finalizeGame(outcome.result, outcome.reason)
            return
        }

        // Persist interrupted match snapshot after every live move
        scope.launch {
            repo.saveActiveMatch(
                ActiveMatchEntity(
                    isTwoPlayer = config.isTwoPlayer,
                    botId = config.bot.id,
                    botRating = config.bot.rating,
                    playerIsWhite = config.playerIsWhite,
                    timePresetId = config.timePreset.id,
                    rated = config.rated,
                    variantId = config.variant.id,
                    oddsId = config.odds.id,
                    startFen = startFen,
                    movesUciCsv = moves.joinToString(",") { it.uci },
                    clocksCsv = clocksHistory.joinToString(",") { it?.let { d -> "%.2f".format(d) } ?: "" },
                    whiteClockSec = whiteClock,
                    blackClockSec = blackClock,
                    turnDelayRemainingSec = turnDelayRemaining,
                    whiteChecksDelivered = whiteChecksDelivered,
                    blackChecksDelivered = blackChecksDelivered,
                    elapsedMatchSeconds = elapsedMatchSeconds,
                    paused = paused,
                    opponentAvatarId = config.opponentAvatarId,
                    opponentBannerId = config.opponentBannerId,
                    tournamentId = config.tournamentId,
                    endgameDrillId = config.endgameDrillId,
                ),
            )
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

    // Authoritative monotonic local clock loop + lifecycle persistence
    val lifecycleOwner = LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if ((event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) && gameOverResult == null && moves.isNotEmpty()) {
                if (!config.rated) paused = true
                scope.launch {
                    repo.saveActiveMatch(
                        ActiveMatchEntity(
                            isTwoPlayer = config.isTwoPlayer,
                            botId = config.bot.id,
                            botRating = config.bot.rating,
                            playerIsWhite = config.playerIsWhite,
                            timePresetId = config.timePreset.id,
                            rated = config.rated,
                            variantId = config.variant.id,
                            oddsId = config.odds.id,
                            startFen = startFen,
                            movesUciCsv = moves.joinToString(",") { it.uci },
                            clocksCsv = clocksHistory.joinToString(",") { it?.let { d -> "%.2f".format(d) } ?: "" },
                            whiteClockSec = whiteClock,
                            blackClockSec = blackClock,
                            turnDelayRemainingSec = turnDelayRemaining,
                            whiteChecksDelivered = whiteChecksDelivered,
                            blackChecksDelivered = blackChecksDelivered,
                            elapsedMatchSeconds = elapsedMatchSeconds,
                            paused = paused,
                            opponentAvatarId = config.opponentAvatarId,
                            opponentBannerId = config.opponentBannerId,
                            tournamentId = config.tournamentId,
                            endgameDrillId = config.endgameDrillId,
                        ),
                    )
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            stockfish.stopCurrent()
        }
    }

    LaunchedEffect(positions.size, gameOverResult, paused) {
        if (moves.isEmpty() || gameOverResult != null || paused) return@LaunchedEffect
        var lastElapsedMs = SystemClock.elapsedRealtime()
        var subSecCarry = 0.0
        while (gameOverResult == null && !paused) {
            delay(100)
            val nowMs = SystemClock.elapsedRealtime()
            val dtSec = ((nowMs - lastElapsedMs).coerceIn(0L, 2000L)) / 1000.0
            lastElapsedMs = nowMs
            subSecCarry += dtSec
            if (subSecCarry >= 1.0) {
                val whole = subSecCarry.toInt()
                elapsedMatchSeconds += whole
                subSecCarry -= whole
            }
            var remainingDt = dtSec
            if (turnDelayRemaining > 0.0) {
                val consumed = minOf(turnDelayRemaining, remainingDt)
                turnDelayRemaining = (turnDelayRemaining - consumed).coerceAtLeast(0.0)
                remainingDt -= consumed
                if (remainingDt <= 0.0) continue
            }
            if (positions.last().white) {
                whiteClock = (whiteClock - remainingDt).coerceAtLeast(0.0)
                if (settings.lowTimeWarningEnabled && !lowTimeAlertedWhite && whiteClock > 0.0 && whiteClock <= settings.lowTimeThresholdSec) {
                    lowTimeAlertedWhite = true
                    if (config.isTwoPlayer || config.playerIsWhite) {
                        soundPlayer.playLowTimeWarning(settings)
                        NightfallHaptics.pulseLowTime(context, settings)
                    }
                }
                if (whiteClock <= 0.0) {
                    finalizeGame("0-1", "White flagged on time")
                    break
                }
            } else {
                blackClock = (blackClock - remainingDt).coerceAtLeast(0.0)
                if (settings.lowTimeWarningEnabled && !lowTimeAlertedBlack && blackClock > 0.0 && blackClock <= settings.lowTimeThresholdSec) {
                    lowTimeAlertedBlack = true
                    if (config.isTwoPlayer || !config.playerIsWhite) {
                        soundPlayer.playLowTimeWarning(settings)
                        NightfallHaptics.pulseLowTime(context, settings)
                    }
                }
                if (blackClock <= 0.0) {
                    finalizeGame("1-0", "Black flagged on time")
                    break
                }
            }
        }
    }

    // Natural Bot Move Calculation & Personality Candidate Layer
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
                    engineMissingNote = "Stockfish binary unavailable: fallback legal move heuristic active."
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
                val candidates = runCatching {
                    stockfish.botMoveCandidates(pos.fen(), config.bot.skill, config.bot.limitElo, cappedThink, multiPv = 3)
                }.getOrDefault(emptyList())
                BotPersonalityEngine.selectCandidate(pos, legal, candidates, config.bot, config.variant)
                    ?: candidates.firstOrNull()?.move?.let { runCatching { Move.fromUci(it) }.getOrNull() }?.takeIf { legal.contains(it) }
                    ?: legal.randomOrNull()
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
            val pending = queuedPreMove
            if (pending != null && gameOverResult == null && !settings.premoveConfirmation) {
                queuedPreMove = null
                val postBotPos = positions.last()
                val ch = crazyhouseHistory.lastOrNull() ?: CrazyhouseState()
                val legalPre = PreMoveResolver.resolve(postBotPos, config.variant, pending, ch)
                if (legalPre != null) {
                    applyMove(legalPre)
                }
            }
        } else {
            queuedPreMove = null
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

    var openingBook by remember { mutableStateOf(OpeningBook.EMPTY) }
    LaunchedEffect(Unit) { openingBook = repo.getOpeningBook() }
    val currentOpeningLabel = remember(positions.size, openingBook) {
        var hitLabel: String? = null
        for (p in positions.drop(1)) {
            val h = openingBook.lookup(p)
            if (h != null) hitLabel = "${h.first} · ${h.second}" else break
        }
        hitLabel
    }

    var moveHistoryExpanded by remember { mutableStateOf(false) }
    var showHeaderMenu by remember { mutableStateOf(false) }
    var showActionMoreMenu by remember { mutableStateOf(false) }
    var liveEvalLine by remember(config) { mutableStateOf<EngineLine?>(null) }

    LaunchedEffect(currentPos.fen(), gameOverResult, config.rated, settings.evalBarEnabled) {
        if (!config.rated && settings.evalBarEnabled && settings.engineEnabled && config.variant == ChessVariant.STANDARD && stockfish.isAvailable() && gameOverResult == null) {
            val ev = runCatching { stockfish.analyseOnce(currentPos.fen(), depth = 8, lines = 1) }.getOrNull()
            liveEvalLine = ev?.lines?.firstOrNull()
        }
    }

    val sans = remember(moves, settings.chessNotation) {
        moves.mapIndexed { i, m -> NotationFormatter.formatMove(positions[i].san(m), m, settings) }
    }
    val moveTimeLabels =
        remember(moves, clocksHistory, config.timePreset) {
            moves.indices.map { i ->
                val before = if (i >= 2) clocksHistory.getOrNull(i - 2) else config.timePreset.baseSeconds.toDouble()
                val after = clocksHistory.getOrNull(i)
                if (before != null && after != null) {
                    Clock.spent((before - after + config.timePreset.incrementSeconds).coerceAtLeast(0.0))
                } else {
                    null
                }
            }
        }

    val activeViewPly = viewPlyIndex?.coerceIn(0, positions.lastIndex) ?: positions.lastIndex
    val inspectingHistory = activeViewPly != positions.lastIndex
    val displayedPos = positions[activeViewPly]
    val displayedLastMove = if (activeViewPly == 0) null else moves.getOrNull(activeViewPly - 1)

    val whiteInCheck = currentPos.kingSquare(true) >= 0 && currentPos.white && currentPos.inCheck()
    val blackInCheck = currentPos.kingSquare(false) >= 0 && !currentPos.white && currentPos.inCheck()
    val playerEloDelta = rankedSummary?.update?.delta
    val topDelta = if (topIsWhite == config.playerIsWhite && !config.isTwoPlayer) playerEloDelta else null
    val bottomDelta = if (topIsWhite != config.playerIsWhite && !config.isTwoPlayer) playerEloDelta else null
    val topAvatar = when {
        config.isTwoPlayer -> profile?.avatarKey ?: "knight_violet"
        topIsWhite == config.playerIsWhite -> profile?.avatarKey ?: "knight_violet"
        else -> config.opponentAvatarId ?: "tactician_emerald"
    }
    val bottomAvatar = when {
        config.isTwoPlayer -> profile?.avatarKey ?: "knight_violet"
        topIsWhite != config.playerIsWhite -> profile?.avatarKey ?: "knight_violet"
        else -> config.opponentAvatarId ?: "tactician_emerald"
    }

    val statusText = when {
        gameOverResult != null -> "$gameOverResult · ${gameOverReason ?: "Complete"}"
        paused -> "Paused"
        currentPos.inCheck() -> if (currentPos.white) "White in Check" else "Black in Check"
        botThinking -> "${config.bot.name} Thinking…"
        currentPos.white -> "White to Move"
        else -> "Black to Move"
    }
    val subtitleParts = buildList {
        add(config.timePreset.label)
        add(if (config.isTwoPlayer) "Pass & Play" else if (config.rated) "Ranked" else "Casual")
        if (config.variant != ChessVariant.STANDARD) add(config.variant.title)
        add(statusText)
    }.joinToString(" · ")

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = if (config.isTwoPlayer) "Pass & Play Match" else "vs ${config.bot.name}",
            subtitle = subtitleParts,
            onBack = onBack,
            actions = {
                NightfallTag(
                    text = if (config.rated) "RANKED" else if (config.isTwoPlayer) "2P LOCAL" else "CASUAL",
                    color = if (config.rated) NfColors.Amber else NfColors.Emerald,
                )
                IconButton(onClick = { onToggleSound(settings.playSounds) }) {
                    Icon(
                        imageVector = if (settings.playSounds) NightfallIcons.App.SoundOn else NightfallIcons.App.SoundOff,
                        contentDescription = if (settings.playSounds) "Mute sound" else "Enable sound",
                        tint = if (settings.playSounds) NfColors.TextPrimary else NfColors.TextMuted,
                    )
                }
                Box {
                    IconButton(onClick = { showHeaderMenu = true }) {
                        Icon(NightfallIcons.Gameplay.More, contentDescription = "Match options", tint = NfColors.TextPrimary)
                    }
                    DropdownMenu(expanded = showHeaderMenu, onDismissRequest = { showHeaderMenu = false }, containerColor = NfColors.Charcoal) {
                        DropdownMenuItem(
                            text = { Text(if (moveHistoryExpanded) "Compact Move List" else "Expand Move List", style = nfBody(13)) },
                            onClick = { moveHistoryExpanded = !moveHistoryExpanded; showHeaderMenu = false },
                        )
                        DropdownMenuItem(
                            text = { Text("Copy Current FEN", style = nfBody(13)) },
                            onClick = {
                                clipboard.setText(AnnotatedString(displayedPos.fen()))
                                coachBanner = "FEN copied to clipboard."
                                showHeaderMenu = false
                            },
                        )
                        if (!config.rated || gameOverResult != null) {
                            DropdownMenuItem(
                                text = { Text("Open Analysis Board", style = nfBody(13)) },
                                onClick = { showHeaderMenu = false; onOpenAnalysis(displayedPos.fen()) },
                            )
                        }
                        finishedPgn?.let { pgnText ->
                            DropdownMenuItem(
                                text = { Text("Copy Game PGN", style = nfBody(13)) },
                                onClick = { clipboard.setText(AnnotatedString(pgnText)); showHeaderMenu = false },
                            )
                        }
                    }
                }
            },
        )

        if (settings.showMoveHistory) {
            MoveHistoryPanel(
                sans = sans,
                moveTimes = moveTimeLabels,
                activePly = activeViewPly,
                openingLabel = currentOpeningLabel,
                expanded = moveHistoryExpanded,
                showMoveTimes = settings.showMoveTimes,
                onSelectPly = { targetPly -> viewPlyIndex = if (targetPly >= positions.lastIndex) null else targetPly },
                onFirst = { viewPlyIndex = 0 },
                onPrev = { viewPlyIndex = (activeViewPly - 1).coerceAtLeast(0) },
                onNext = {
                    val next = (activeViewPly + 1).coerceAtMost(positions.lastIndex)
                    viewPlyIndex = if (next >= positions.lastIndex) null else next
                },
                onLast = { viewPlyIndex = null },
                onToggleExpanded = { moveHistoryExpanded = !moveHistoryExpanded },
            )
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
                "Checks delivered: White $whiteChecksDelivered/3 · Black $blackChecksDelivered/3",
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
                PlayerInfoCard(
                    name = topName,
                    rating = topElo,
                    ratingDelta = topDelta,
                    materialLead = if (settings.showMaterialAdvantage) topLead else 0,
                    capturedGlyphs = if (settings.showCapturedPieces) topCapturedText else "",
                    seconds = topClock,
                    active = topTurn,
                    thinking = botThinking && !config.isTwoPlayer && topTurn,
                    inCheck = gameOverResult == null && if (topIsWhite) whiteInCheck else blackInCheck,
                    avatarId = topAvatar,
                    showClock = settings.showOpponentClock,
                    clockFontScale = settings.clockFontScale,
                    lowTimeThreshold = if (settings.lowTimeWarningEnabled) settings.lowTimeThresholdSec.toDouble() else -1.0,
                    compactRow = settings.clockPosition == ClockPosition.COMPACT_STRIP,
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

                if (inspectingHistory) {
                    Text(
                        "Inspecting ply $activeViewPly/${positions.lastIndex} · Tap ▶| above to return live",
                        style = nfBody(11, FontWeight.Bold, NfColors.Amber),
                        modifier = Modifier.fillMaxWidth().clickable { viewPlyIndex = null }.padding(vertical = 2.dp),
                    )
                } else if (queuedPreMove != null) {
                    val pm = queuedPreMove!!
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            if (settings.premoveConfirmation) "Pre-move staged · Confirm or tap to cancel"
                            else "Pre-move queued · Tap highlighted square to cancel",
                            style = nfBody(11, FontWeight.Bold, NfColors.Amber),
                        )
                        if (settings.premoveConfirmation && !botThinking && isPlayerTurn && gameOverResult == null) {
                            GameActionButton(
                                icon = NightfallIcons.Analysis.ForcedMove,
                                label = "Confirm",
                                onClick = {
                                    val ch = crazyhouseHistory.lastOrNull() ?: CrazyhouseState()
                                    val legalPre = PreMoveResolver.resolve(currentPos, config.variant, pm, ch)
                                    queuedPreMove = null
                                    if (legalPre != null) applyMove(legalPre)
                                },
                            )
                        }
                    }
                }

                ChessBoardContainer(
                    topBar = if (!config.rated && settings.evalBarEnabled && config.variant == ChessVariant.STANDARD && liveEvalLine != null) {
                        { EvaluationBar(eval = liveEvalLine, flipped = flipped) }
                    } else null,
                ) {
                    InteractiveBoard(
                        position = displayedPos,
                        flipped = flipped,
                        last = displayedLastMove,
                        arrows = if (!inspectingHistory && settings.showEngineArrows) (hintMove?.let { listOf(it) } ?: emptyList()) else emptyList(),
                        theme = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard, settings.customBoardLightHex, settings.customBoardDarkHex),
                        pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
                        variant = config.variant,
                        enabled = !inspectingHistory && isPlayerTurn && gameOverResult == null && !botThinking && !paused,
                        showCoordinates = settings.showCoordinates,
                        coordinateStyle = settings.coordinateStyle,
                        legalIndicatorStyle = settings.legalIndicatorStyle,
                        animePieceThemeId = settings.animePieceThemeId,
                        highlightLast = settings.highlightLastMove,
                        highlightCheckSquare = settings.highlightCheckSquare,
                        showCaptureIndicators = settings.showCaptureIndicators,
                        pieceScale = settings.pieceScale,
                        largerCoordinates = settings.largerBoardCoordinates,
                        uppercaseCoordinates = settings.coordinateFormat == CoordinateFormat.UPPERCASE,
                        talkBackEnabled = settings.talkBackSquareLabels && settings.screenReaderHints,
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
                        allowPreMove = settings.enablePremoves && !config.isTwoPlayer && gameOverResult == null && !paused && !inspectingHistory && config.variant == ChessVariant.STANDARD,
                        preMoveIsWhite = config.playerIsWhite,
                        preMove = queuedPreMove,
                        onSetPreMove = { queuedPreMove = it },
                        onMove = {
                            queuedPreMove = null
                            applyMove(it)
                        },
                    )
                }

                PlayerInfoCard(
                    name = bottomName,
                    rating = bottomElo,
                    ratingDelta = bottomDelta,
                    materialLead = if (settings.showMaterialAdvantage) bottomLead else 0,
                    capturedGlyphs = if (settings.showCapturedPieces) bottomCapturedText else "",
                    seconds = bottomClock,
                    active = bottomTurn,
                    thinking = false,
                    inCheck = gameOverResult == null && if (topIsWhite) blackInCheck else whiteInCheck,
                    avatarId = bottomAvatar,
                    showClock = true,
                    clockFontScale = if (settings.clockPosition == ClockPosition.LARGE_PROMINENT) (settings.clockFontScale * 1.15f) else settings.clockFontScale,
                    lowTimeThreshold = if (settings.lowTimeWarningEnabled) settings.lowTimeThresholdSec.toDouble() else -1.0,
                    compactRow = settings.clockPosition == ClockPosition.COMPACT_STRIP,
                )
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
            enter = if (settings.boardEffectsEnabled && !settings.reduceMotion) (fadeIn() + scaleIn(initialScale = 0.94f)) else fadeIn(),
        ) {
            val outcomeHeadline = when {
                gameOverResult == "1/2-1/2" -> "Match Drawn"
                config.isTwoPlayer -> if (gameOverResult == "1-0") "White Wins" else "Black Wins"
                (gameOverResult == "1-0" && config.playerIsWhite) || (gameOverResult == "0-1" && !config.playerIsWhite) -> "Victory"
                else -> "Defeat"
            }
            val headlineColor = when (outcomeHeadline) {
                "Victory", "White Wins", "Black Wins" -> NfColors.Emerald
                "Match Drawn" -> NfColors.Amber
                else -> NfColors.Crimson
            }
            val victoryGlyph =
                if (!settings.boardEffectsEnabled) ""
                else when (settings.victoryAnimation) {
                    VictoryAnimationStyle.CROWN -> "👑"
                    VictoryAnimationStyle.CONFETTI -> "🎉"
                    VictoryAnimationStyle.VIOLET_BURST -> "✨"
                    VictoryAnimationStyle.MINIMAL -> ""
                }
            NightfallCard(Modifier.padding(horizontal = 12.dp), highlighted = true) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("$victoryGlyph $outcomeHeadline (${gameOverResult ?: ""})".trim(), style = nfDisplay(18, headlineColor))
                        Text(gameOverReason ?: "", style = nfBody(12, FontWeight.Bold, NfColors.TextSecondary))
                    }
                    NightfallTag("${(moves.size + 1) / 2} moves · ${elapsedMatchSeconds / 60}m ${elapsedMatchSeconds % 60}s", NfColors.Lavender)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "$whiteName (${whiteElo ?: "Unrated"}) vs $blackName (${blackElo ?: "Unrated"})",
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
                            Text("${rs.update.oldRating} -> ${rs.update.newRating} ($deltaSign)", style = nfDisplay(14, deltaCol))
                        }
                        Text(rs.update.reason, style = nfBody(11, color = NfColors.TextSecondary))
                        rs.transition?.let { tr ->
                            val trCol = if (tr.promoted) NfColors.Amber else NfColors.Crimson
                            Text(
                                "${if (tr.promoted) "LEAGUE PROMOTION!" else "League Demotion"} ${tr.from.emblem} ${tr.from.name} -> ${tr.to.emblem} ${tr.to.name}",
                                style = nfDisplay(13, trCol),
                            )
                        } ?: run {
                            Text("Standing: ${rs.leagueAfter.emblem} ${rs.leagueAfter.name}", style = nfBody(11, FontWeight.Bold, Color(rs.leagueAfter.colorHex)))
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    savedGameId?.let { gid ->
                        if (config.variant == ChessVariant.STANDARD) {
                            GameActionButton(
                                icon = NightfallIcons.Analysis.Evaluation,
                                label = "Review",
                                onClick = { onReviewGame(gid) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    GameActionButton(
                        icon = NightfallIcons.Gameplay.Rematch,
                        label = "Rematch",
                        accent = NfColors.SurfaceHigh,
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
                            viewPlyIndex = null
                            scope.launch { repo.clearActiveMatch() }
                        },
                        modifier = Modifier.weight(1f),
                    )
                    NightfallSecondaryButton(
                        text = "Home",
                        onClick = onReturnHome,
                        modifier = Modifier.weight(0.75f),
                        height = 44.dp,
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
                                .height(100.dp)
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
            val repCount = positions.count { it.zobristKey == currentPos.zobristKey }
            val canClaimDraw = !config.isTwoPlayer && (repCount >= 3 || currentPos.halfmove >= 100)
            val canTakeback = !config.isTwoPlayer && !config.rated && settings.allowCasualTakebacks && moves.size >= 2 && !botThinking
            Row(
                Modifier.fillMaxWidth().background(NfColors.Charcoal).horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconActionButton(
                    icon = NightfallIcons.Gameplay.FlipBoard,
                    contentDescription = "Flip board",
                    label = "Flip",
                    onClick = { flipped = !flipped },
                )
                if (!config.rated && !config.isTwoPlayer && settings.allowCasualTakebacks) {
                    IconActionButton(
                        icon = NightfallIcons.Gameplay.Takeback,
                        contentDescription = "Takeback last move",
                        label = "Undo",
                        enabled = canTakeback,
                        onClick = {
                            positions = positions.dropLast(2)
                            moves = moves.dropLast(2)
                            clocksHistory = clocksHistory.dropLast(2)
                            if (crazyhouseHistory.size > 2) crazyhouseHistory = crazyhouseHistory.dropLast(2)
                            selectedDropPiece = null
                            viewPlyIndex = null
                        },
                    )
                }
                IconActionButton(
                    icon = NightfallIcons.Gameplay.Draw,
                    contentDescription = if (canClaimDraw) "Claim draw" else "Offer draw",
                    label = if (canClaimDraw) "Claim" else "Draw",
                    onClick = {
                        if (config.isTwoPlayer) {
                            if (settings.confirmDrawOffer) confirmDraw = true
                            else finalizeGame("1/2-1/2", "Draw by agreement")
                        } else if (canClaimDraw) {
                            val why = if (repCount >= 3) "Draw claimed (threefold repetition)" else "Draw claimed (50-move rule)"
                            finalizeGame("1/2-1/2", why)
                        } else if (moves.size < 20) {
                            coachBanner = "Draw offer unavailable before move 10."
                        } else if (settings.confirmDrawOffer) {
                            confirmDraw = true
                        } else if (stockfish.isAvailable()) {
                            scope.launch {
                                val eval = runCatching { stockfish.analyseOnce(currentPos.fen(), depth = 8, lines = 1) }.getOrNull()
                                val cpWhite = eval?.lines?.firstOrNull()?.cp ?: 0
                                val botEval = if (config.playerIsWhite) -cpWhite else cpWhite
                                if (botEval <= 25) finalizeGame("1/2-1/2", "Draw agreed by ${config.bot.name}")
                                else coachBanner = "${config.bot.name} declined the draw offer."
                            }
                        }
                    },
                )
                IconActionButton(
                    icon = NightfallIcons.Gameplay.Resign,
                    contentDescription = "Resign match",
                    label = "Resign",
                    tint = NfColors.Crimson,
                    onClick = {
                        if (settings.confirmResignation) confirmResign = true
                        else {
                            val loserWhite = if (config.isTwoPlayer) currentPos.white else config.playerIsWhite
                            finalizeGame(if (loserWhite) "0-1" else "1-0", "Resignation")
                        }
                    },
                )
                IconActionButton(
                    icon = NightfallIcons.Gameplay.MoveHistory,
                    contentDescription = "Toggle expanded move list",
                    label = "Moves",
                    active = moveHistoryExpanded,
                    onClick = { moveHistoryExpanded = !moveHistoryExpanded },
                )
                if (!config.rated) {
                    IconActionButton(
                        icon = NightfallIcons.Analysis.Evaluation,
                        contentDescription = "Open analysis board",
                        label = "Analysis",
                        onClick = { onOpenAnalysis(displayedPos.fen()) },
                    )
                }
                Box {
                    IconActionButton(
                        icon = NightfallIcons.Gameplay.More,
                        contentDescription = "Additional match actions",
                        label = "More",
                        onClick = { showActionMoreMenu = true },
                    )
                    DropdownMenu(expanded = showActionMoreMenu, onDismissRequest = { showActionMoreMenu = false }, containerColor = NfColors.Charcoal) {
                        DropdownMenuItem(
                            text = { Text("Copy FEN", style = nfBody(13)) },
                            onClick = {
                                clipboard.setText(AnnotatedString(displayedPos.fen()))
                                coachBanner = "FEN copied to clipboard."
                                showActionMoreMenu = false
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Copy Live PGN", style = nfBody(13)) },
                            onClick = {
                                val gLive = Game(linkedMapOf("White" to whiteName, "Black" to blackName), startFen, moves, clocksHistory)
                                clipboard.setText(AnnotatedString(gLive.toPgn()))
                                coachBanner = "PGN copied to clipboard."
                                showActionMoreMenu = false
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Share Live PGN", style = nfBody(13)) },
                            onClick = {
                                val gLive = Game(linkedMapOf("White" to whiteName, "Black" to blackName), startFen, moves, clocksHistory)
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Nightfall Chess ($whiteName vs $blackName)")
                                    putExtra(Intent.EXTRA_TEXT, gLive.toPgn())
                                }
                                context.startActivity(Intent.createChooser(send, "Share PGN"))
                                showActionMoreMenu = false
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Emote Reactions", style = nfBody(13)) },
                            onClick = { showEmojiTray = !showEmojiTray; showActionMoreMenu = false },
                        )
                        if (config.variant == ChessVariant.BLINDFOLD) {
                            DropdownMenuItem(
                                text = { Text("Peek Blindfold Pieces", style = nfBody(13)) },
                                onClick = { blindfoldPeek = true; showActionMoreMenu = false },
                            )
                        }
                        if (!config.rated) {
                            DropdownMenuItem(
                                text = { Text(if (paused) "Resume Match" else "Pause Clock", style = nfBody(13)) },
                                onClick = { paused = !paused; showActionMoreMenu = false },
                            )
                            if (config.variant == ChessVariant.STANDARD && stockfish.isAvailable()) {
                                DropdownMenuItem(
                                    text = { Text("Coach Hint", style = nfBody(13)) },
                                    onClick = {
                                        showActionMoreMenu = false
                                        if (isPlayerTurn) {
                                            scope.launch {
                                                val hintTime = if (settings.stockfishTimeMs > 0) settings.stockfishTimeMs.coerceIn(100, 3000) else 350
                                                val uci = runCatching { stockfish.botMove(currentPos.fen(), 20, null, hintTime) }.getOrNull()
                                                val m = uci?.let { runCatching { Move.fromUci(it) }.getOrNull() }
                                                hintMove = m
                                                if (m != null) coachBanner = "Coach Suggests: ${currentPos.san(m)}"
                                            }
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmDraw) {
        AlertDialog(
            onDismissRequest = { confirmDraw = false },
            containerColor = NfColors.Charcoal,
            title = { Text("Offer Draw?", style = nfDisplay(18)) },
            text = {
                Text(
                    if (config.isTwoPlayer) "End this match as a draw by mutual agreement?"
                    else "Send a draw offer to ${config.bot.name}?",
                    style = nfBody(14, color = NfColors.TextSecondary),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmDraw = false
                    if (config.isTwoPlayer) {
                        finalizeGame("1/2-1/2", "Draw by agreement")
                    } else if (stockfish.isAvailable()) {
                        scope.launch {
                            val eval = runCatching { stockfish.analyseOnce(currentPos.fen(), depth = 8, lines = 1) }.getOrNull()
                            val cpWhite = eval?.lines?.firstOrNull()?.cp ?: 0
                            val botEval = if (config.playerIsWhite) -cpWhite else cpWhite
                            if (botEval <= 25) {
                                finalizeGame("1/2-1/2", "Draw agreed by ${config.bot.name}")
                            } else {
                                coachBanner = "${config.bot.name} declined the draw offer."
                            }
                        }
                    }
                }) {
                    Text("Confirm", style = nfBody(14, FontWeight.Bold, NfColors.ElectricPurple))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDraw = false }) {
                    Text("Cancel", style = nfBody(14, FontWeight.Bold, NfColors.TextSecondary))
                }
            },
        )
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
