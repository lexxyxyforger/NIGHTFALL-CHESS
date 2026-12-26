package com.nightfall.chess.ui.screens.train

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.chess.fileOf
import com.nightfall.chess.core.chess.rankOf
import com.nightfall.chess.core.chess.sq
import com.nightfall.chess.core.customization.CoordinateStyle
import com.nightfall.chess.core.training.CoordinateReflexEngine
import com.nightfall.chess.core.training.CoordinateReflexTier
import com.nightfall.chess.data.local.prefs.UserSettings
import com.nightfall.chess.ui.board.ChessBoard
import com.nightfall.chess.ui.theme.BoardThemes
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallPill
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallProgressBar
import com.nightfall.chess.ui.theme.NightfallTag
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun CoordinateReflexScreen(
    settings: UserSettings,
    onUpdateBestScore: (Int) -> Unit,
    onBack: () -> Unit,
) {
    val initialTier = remember(settings.defaultReflexTier) {
        CoordinateReflexTier.entries.firstOrNull { it.name == settings.defaultReflexTier } ?: CoordinateReflexTier.FOUNDATION
    }
    var tier by remember(initialTier) { mutableStateOf(initialTier) }
    var untimedPractice by remember(settings.trainingTimerEnabled) { mutableStateOf(!settings.trainingTimerEnabled) }
    var largePromptText by remember { mutableStateOf(settings.largeText) }
    var highContrastBoard by remember { mutableStateOf(settings.highContrast || settings.colorblindBoard) }

    var running by remember { mutableStateOf(false) }
    var sessionFinished by remember { mutableStateOf(false) }
    var timeLeftSec by remember(tier) { mutableIntStateOf(tier.durationSec) }

    var targetSq by remember { mutableIntStateOf(CoordinateReflexEngine.nextSquare()) }
    var flipped by remember(settings.trainingOrientation) {
        mutableStateOf(settings.trainingOrientation == com.nightfall.chess.data.local.prefs.BoardOrientation.BLACK)
    }
    var hits by remember { mutableIntStateOf(0) }
    var attempts by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var totalReactionMs by remember { mutableLongStateOf(0L) }
    var promptShownAtMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var feedbackMarkSq by remember { mutableStateOf<Pair<Int, Boolean>?>(null) }

    val startPos = remember { Position.start() }

    LaunchedEffect(running, untimedPractice, tier) {
        if (!running || untimedPractice) return@LaunchedEffect
        while (running && timeLeftSec > 0) {
            delay(1000L)
            timeLeftSec--
        }
        if (running && timeLeftSec <= 0) {
            running = false
            sessionFinished = true
            if (settings.saveTrainingProgress && hits > settings.bestReflexScore) {
                onUpdateBestScore(hits)
            }
        }
    }

    LaunchedEffect(feedbackMarkSq) {
        if (feedbackMarkSq != null) {
            delay(320L)
            feedbackMarkSq = null
        }
    }

    fun startNewSession() {
        hits = 0
        attempts = 0
        streak = 0
        totalReactionMs = 0L
        timeLeftSec = tier.durationSec
        flipped = if (tier.randomizeFlip) Random.nextBoolean() else false
        targetSq = CoordinateReflexEngine.nextSquare()
        promptShownAtMs = System.currentTimeMillis()
        feedbackMarkSq = null
        sessionFinished = false
        running = true
    }

    fun onTapSquare(sqIdx: Int) {
        if (!running) return
        attempts++
        val now = System.currentTimeMillis()
        if (sqIdx == targetSq) {
            hits++
            streak++
            totalReactionMs += (now - promptShownAtMs).coerceAtMost(10_000L)
            feedbackMarkSq = sqIdx to true
            if (untimedPractice && hits > settings.bestReflexScore) {
                onUpdateBestScore(hits)
            }
        } else {
            streak = 0
            feedbackMarkSq = sqIdx to false
        }
        flipped = if (tier.randomizeFlip) Random.nextBoolean() else false
        targetSq = CoordinateReflexEngine.nextSquare(targetSq)
        promptShownAtMs = System.currentTimeMillis()
    }

    val marks =
        remember(feedbackMarkSq) {
            val pair = feedbackMarkSq
            if (pair == null) {
                emptyMap()
            } else {
                mapOf(pair.first to (if (pair.second) NfColors.Emerald else NfColors.Crimson).copy(alpha = 0.55f))
            }
        }

    val targetLabel = CoordinateReflexEngine.squareLabel(targetSq)
    val accPct = CoordinateReflexEngine.accuracyPercent(hits, attempts)
    val avgMs = CoordinateReflexEngine.avgReactionMs(totalReactionMs, hits)

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Coordinate Reflex Trainer",
            subtitle = "Tier ${tier.level}: ${tier.title} · Best ${settings.bestReflexScore}",
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Tier progression selector
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (t in CoordinateReflexTier.entries) {
                    NightfallPill(
                        text = "T${t.level} ${t.title}",
                        selected = tier == t,
                        onClick = {
                            if (!running) {
                                tier = t
                                timeLeftSec = t.durationSec
                                sessionFinished = false
                            }
                        },
                    )
                }
            }

            // Prompt & Timer HUD
            NightfallCard(highlighted = running) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(
                            if (running) "Tap Square" else if (sessionFinished) "Sprint Complete!" else "Ready",
                            style = nfBody(12, color = NfColors.TextSecondary),
                        )
                        Text(
                            text = if (running) targetLabel.uppercase() else "${hits} Hits",
                            style = nfDisplay(if (largePromptText) 38 else 30, if (running) NfColors.ElectricPurple else NfColors.Emerald),
                            modifier = Modifier.semantics { contentDescription = "Target square $targetLabel" },
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        NightfallTag(
                            text = if (untimedPractice) "UNTIMED PRACTICE" else "${timeLeftSec}s LEFT",
                            color = if (!untimedPractice && timeLeftSec <= 5 && running) NfColors.Crimson else NfColors.Amber,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${if (flipped) "Black Bottom" else "White Bottom"} · Acc $accPct% · ${avgMs}ms",
                            style = nfBody(11, color = NfColors.TextSecondary),
                        )
                    }
                }
                if (running && !untimedPractice) {
                    Spacer(Modifier.height(8.dp))
                    NightfallProgressBar(
                        progress = timeLeftSec.toFloat() / tier.durationSec.coerceAtLeast(1),
                        color = if (timeLeftSec <= 5) NfColors.Crimson else NfColors.ElectricPurple,
                    )
                }
            }

            // Interactive Tap Board
            val boardTheme =
                if (highContrastBoard) {
                    BoardThemes.colorblindBoard
                } else {
                    BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard, settings.customBoardLightHex, settings.customBoardDarkHex)
                }
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .semantics { contentDescription = "Chessboard for tapping coordinate $targetLabel" },
            ) {
                ChessBoard(
                    position = startPos,
                    last = null,
                    label = null,
                    arrows = emptyList(),
                    flipped = flipped,
                    theme = boardTheme,
                    pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
                    modifier = Modifier.fillMaxSize(),
                    showCoordinates = tier.showCoordinates,
                    coordinateStyle = if (tier.showCoordinates) CoordinateStyle.INSIDE else CoordinateStyle.NONE,
                    highlightLast = false,
                    animate = false,
                    reducedMotion = settings.reduceMotion,
                    marks = marks,
                    hidePieces = tier.hidePieces,
                )
                Canvas(
                    Modifier
                        .fillMaxSize()
                        .pointerInput(running, flipped) {
                            detectTapGestures { offset ->
                                if (!running) return@detectTapGestures
                                val sqLen = size.width / 8f
                                val x = (offset.x / sqLen).toInt().coerceIn(0, 7)
                                val y = (offset.y / sqLen).toInt().coerceIn(0, 7)
                                val f = if (flipped) 7 - x else x
                                val r = if (flipped) y else 7 - y
                                onTapSquare(sq(f, r))
                            }
                        },
                ) {}
            }

            if (running) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NightfallPrimaryButton(
                        text = if (untimedPractice) "Finish Practice ($hits Hits)" else "Stop Early",
                        onClick = {
                            running = false
                            sessionFinished = true
                            if (hits > settings.bestReflexScore) onUpdateBestScore(hits)
                        },
                    )
                }
            } else {
                NightfallPrimaryButton(
                    text = if (sessionFinished) "Play Again (${tier.title})" else "Start ${tier.title} (${if (untimedPractice) "Untimed" else "${tier.durationSec}s"})",
                    onClick = { startNewSession() },
                )
            }

            // Accessibility & Drill Settings Card
            NightfallCard {
                Text("Accessibility & Drill Options", style = nfDisplay(14))
                Spacer(Modifier.height(6.dp))
                Text(tier.description, style = nfBody(12, color = NfColors.TextSecondary))
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Untimed Accessibility Practice", style = nfBody(13))
                    Switch(
                        checked = untimedPractice,
                        onCheckedChange = { if (!running) untimedPractice = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = NfColors.ElectricPurple),
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Large Prompt Typography", style = nfBody(13))
                    Switch(
                        checked = largePromptText,
                        onCheckedChange = { largePromptText = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = NfColors.ElectricPurple),
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("High-Contrast Colorblind Squares", style = nfBody(13))
                    Switch(
                        checked = highContrastBoard,
                        onCheckedChange = { highContrastBoard = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = NfColors.ElectricPurple),
                    )
                }
            }
        }
    }
}
