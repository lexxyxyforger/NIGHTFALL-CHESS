package com.nightfall.chess.ui.screens.puzzles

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Piece
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.chess.sq
import com.nightfall.chess.core.training.SoloChessBoard
import com.nightfall.chess.core.training.SoloChessEngine
import com.nightfall.chess.data.local.prefs.UserSettings
import com.nightfall.chess.ui.audio.SoundEvent
import com.nightfall.chess.ui.audio.SoundPlayer
import com.nightfall.chess.ui.board.ChessBoard
import com.nightfall.chess.ui.theme.BoardThemes
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallPill
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTag
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground

private fun soloBoardToPosition(board: SoloChessBoard): Position {
    val sb = StringBuilder()
    for (r in 7 downTo 0) {
        var empty = 0
        for (f in 0..7) {
            val pt = board.board[sq(f, r)]
            if (pt == Piece.NONE) {
                empty++
            } else {
                if (empty > 0) {
                    sb.append(empty)
                    empty = 0
                }
                sb.append(Piece.letter(pt))
            }
        }
        if (empty > 0) sb.append(empty)
        if (r > 0) sb.append('/')
    }
    sb.append(" w - - 0 1")
    return Position.fromFen(sb.toString())
}

@Composable
fun SoloChessScreen(
    settings: UserSettings,
    soundPlayer: SoundPlayer,
    onUpdateBestStreak: (Int) -> Unit,
    onBack: () -> Unit,
) {
    var difficulty by remember { mutableStateOf("Easy") }
    var batchSeed by remember { mutableStateOf(20261226L) }
    val puzzles = remember(difficulty, batchSeed) { SoloChessEngine.generateBatch(difficulty, 12, batchSeed) }
    var index by remember(difficulty, batchSeed) { mutableIntStateOf(0) }
    val currentPuzzle = puzzles.getOrNull(index)

    var history by remember(currentPuzzle) {
        mutableStateOf(if (currentPuzzle != null) listOf(currentPuzzle.initialBoard) else emptyList())
    }
    var selectedSq by remember(currentPuzzle) { mutableStateOf<Int?>(null) }
    var hintMove by remember(currentPuzzle) { mutableStateOf<Move?>(null) }
    var streak by remember { mutableIntStateOf(0) }
    var solvedThisBoard by remember(currentPuzzle) { mutableStateOf(false) }

    val currentState = history.lastOrNull()
    val legalCaptures = remember(currentState) {
        if (currentState != null) SoloChessEngine.legalCaptureMoves(currentState) else emptyList()
    }

    val targetSquares =
        remember(selectedSq, legalCaptures) {
            val s = selectedSq ?: return@remember emptySet<Int>()
            legalCaptures.filter { it.from == s }.map { it.to }.toSet()
        }

    val marks =
        remember(selectedSq, targetSquares) {
            buildMap<Int, Color> {
                selectedSq?.let { put(it, NfColors.ElectricPurple.copy(alpha = 0.45f)) }
                for (t in targetSquares) put(t, NfColors.Emerald.copy(alpha = 0.45f))
            }
        }

    val tm = rememberTextMeasurer()

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Solo Chess Elimination",
            subtitle = "Capture every piece to 1 survivor · Max 2 moves/piece",
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Easy", "Medium", "Hard").forEach { d ->
                    NightfallPill(d, difficulty == d, {
                        difficulty = d
                    })
                }
            }

            if (currentPuzzle == null || currentState == null) {
                NightfallCard {
                    Text("Generating verified puzzle set…", style = nfDisplay(15))
                }
                return@Column
            }

            NightfallCard(highlighted = solvedThisBoard) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Puzzle #${index + 1} ($difficulty)", style = nfDisplay(15))
                        Text(
                            if (solvedThisBoard) "Solved cleanly! 1 piece remains."
                            else if (legalCaptures.isEmpty()) "No captures left — Undo or Restart."
                            else "${currentState.pieceCount} pieces remaining · Every move must capture",
                            style = nfBody(12, color = if (solvedThisBoard) NfColors.Emerald else NfColors.TextSecondary),
                        )
                    }
                    NightfallTag("Streak $streak (Best ${settings.bestSoloChessStreak})", NfColors.Amber)
                }
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
            ) {
                ChessBoard(
                    position = soloBoardToPosition(currentState),
                    last = null,
                    label = null,
                    arrows = hintMove?.let { listOf(it) } ?: emptyList(),
                    flipped = false,
                    theme = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard, settings.customBoardLightHex, settings.customBoardDarkHex),
                    pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
                    modifier = Modifier.fillMaxSize(),
                    showCoordinates = settings.showCoordinates,
                    highlightLast = false,
                    animate = false,
                    marks = marks,
                )

                // Overlay move-credit badges ("2" / "1" / "0") & handle capture taps
                Canvas(
                    Modifier
                        .fillMaxSize()
                        .pointerInput(currentState, selectedSq, solvedThisBoard) {
                            detectTapGestures { offset ->
                                if (solvedThisBoard) return@detectTapGestures
                                val sqLen = size.width / 8f
                                val f = (offset.x / sqLen).toInt().coerceIn(0, 7)
                                val r = 7 - (offset.y / sqLen).toInt().coerceIn(0, 7)
                                val tappedSq = sq(f, r)
                                val curSel = selectedSq
                                if (curSel != null) {
                                    val matching = legalCaptures.firstOrNull { it.from == curSel && it.to == tappedSq }
                                    if (matching != null) {
                                        val nextState = SoloChessEngine.applyCapture(currentState, matching)
                                        history = history + nextState
                                        selectedSq = null
                                        hintMove = null
                                        if (nextState.pieceCount == 1) {
                                            solvedThisBoard = true
                                            streak++
                                            if (streak > settings.bestSoloChessStreak) onUpdateBestStreak(streak)
                                            soundPlayer.play(SoundEvent.End, settings)
                                        } else {
                                            soundPlayer.play(SoundEvent.Capture, settings)
                                        }
                                        return@detectTapGestures
                                    }
                                }
                                selectedSq =
                                    if (curSel == tappedSq || legalCaptures.none { it.from == tappedSq }) null
                                    else tappedSq
                            }
                        },
                ) {
                    val sqLen = size.width / 8f
                    for (s in 0 until 64) {
                        val pt = currentState.board[s]
                        if (pt == Piece.NONE) continue
                        val creditsLeft = currentState.credits[s]
                        val f = s % 8
                        val r = s / 8
                        val x = f * sqLen
                        val y = (7 - r) * sqLen
                        val badgeColor =
                            when (creditsLeft) {
                                2 -> NfColors.ElectricPurple
                                1 -> NfColors.Amber
                                else -> NfColors.TextMuted
                            }
                        drawCircle(badgeColor, radius = sqLen * 0.14f, center = Offset(x + sqLen * 0.80f, y + sqLen * 0.20f))
                        val label = tm.measure(
                            creditsLeft.toString(),
                            TextStyle(fontSize = (sqLen * 0.16f).coerceIn(8f, 12f).sp, fontWeight = FontWeight.Black, color = Color.White),
                        )
                        drawText(
                            label,
                            topLeft = Offset(x + sqLen * 0.80f - label.size.width / 2f, y + sqLen * 0.20f - label.size.height / 2f),
                        )
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NightfallSecondaryButton(
                    text = "Undo",
                    enabled = history.size > 1 && !solvedThisBoard,
                    onClick = {
                        history = history.dropLast(1)
                        selectedSq = null
                        hintMove = null
                    },
                    modifier = Modifier.weight(1f),
                )
                NightfallSecondaryButton(
                    text = "Hint",
                    enabled = !solvedThisBoard,
                    onClick = {
                        val sol = SoloChessEngine.solve(currentState)?.firstOrNull()
                        if (sol != null) hintMove = Move(sol.from, sol.to)
                    },
                    modifier = Modifier.weight(1f),
                )
                NightfallSecondaryButton(
                    text = "Restart",
                    onClick = {
                        history = listOf(currentPuzzle.initialBoard)
                        selectedSq = null
                        hintMove = null
                        solvedThisBoard = false
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            NightfallPrimaryButton(
                text = if (solvedThisBoard) "Next Verified Puzzle →" else "Skip to Next Puzzle",
                onClick = {
                    if (!solvedThisBoard) streak = 0
                    if (index < puzzles.lastIndex) {
                        index++
                    } else {
                        batchSeed += 17L
                    }
                },
            )
        }
    }
}
