package com.nightfall.chess.ui.screens.train

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.rating.TimeControlPreset
import com.nightfall.chess.core.training.CalculationTrainerCatalog
import com.nightfall.chess.core.training.OpeningTrainerCatalog
import com.nightfall.chess.core.training.VisualizationEngine
import com.nightfall.chess.data.local.db.PuzzleAttemptEntity
import com.nightfall.chess.data.local.prefs.UserSettings
import com.nightfall.chess.data.repository.NightfallRepository
import com.nightfall.chess.engine.BotCatalog
import com.nightfall.chess.ui.MatchLaunchConfig
import com.nightfall.chess.ui.audio.SoundPlayer
import com.nightfall.chess.ui.board.ChessBoard
import com.nightfall.chess.ui.board.FenEditorDialog
import com.nightfall.chess.ui.board.InteractiveBoard
import com.nightfall.chess.ui.theme.BoardThemes
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallPill
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground
import kotlinx.coroutines.launch

@Composable
fun TrainHubScreen(
    missedAttempts: List<PuzzleAttemptEntity>,
    settings: UserSettings,
    repo: NightfallRepository,
    soundPlayer: SoundPlayer,
    onOpenEndgames: () -> Unit,
    onLaunchCheckmateTrain: () -> Unit,
    onLaunchTacticsTrain: (String?) -> Unit,
    onStartCustomPositionMatch: (MatchLaunchConfig) -> Unit,
    onOpenCoordinateReflex: () -> Unit = {},
    onOpenSoloChess: () -> Unit = {},
    onBack: (() -> Unit)? = null,
) {
    val scope = rememberCoroutineScope()
    var mode by remember { mutableIntStateOf(0) } // 0 Overview, 1 Opening Trainer, 2 Calculation, 3 Visualization
    var showFenEditor by remember { mutableStateOf(false) }
    var customTrainPos by remember { mutableStateOf(Position.start()) }

    val weakTheme =
        remember(missedAttempts) {
            missedAttempts
                .flatMap { it.themes.split(' ') }
                .filter { it.isNotBlank() && it != "short" && it != "long" && it != "crushing" }
                .groupingBy { it }
                .eachCount()
                .maxByOrNull { it.value }
                ?.key
        }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Training Studio",
            subtitle = "Openings, Endgames, Calculation, Visualization & Weakness Drills",
            onBack = onBack,
        )

        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NightfallPill("All Trainers", mode == 0, { mode = 0 })
            NightfallPill("Opening Trainer", mode == 1, { mode = 1 })
            NightfallPill("Calculation", mode == 2, { mode = 2 })
            NightfallPill("Visualization", mode == 3, { mode = 3 })
        }

        when (mode) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        NightfallCard(highlighted = true, onClick = { mode = 1 }) {
                            Text("Interactive Opening Trainer", style = nfDisplay(16))
                            Spacer(Modifier.height(4.dp))
                            Text("Practice 8 master ECO repertoires move-by-move against automated responses.", style = nfBody(13, color = NfColors.TextSecondary))
                        }
                    }
                    item {
                        NightfallCard(onClick = onOpenEndgames) {
                            Text("Endgame Trainer (11 Drills)", style = nfDisplay(16))
                            Spacer(Modifier.height(4.dp))
                            Text("Master Lucena, Philidor, Opposition, and rook/minor endgames vs calibrated Stockfish.", style = nfBody(13, color = NfColors.TextSecondary))
                        }
                    }
                    item {
                        NightfallCard(onClick = onLaunchCheckmateTrain) {
                            Text("Checkmate & Tactics Trainer", style = nfDisplay(16))
                            Spacer(Modifier.height(4.dp))
                            Text("Target Mate in 1/2/3, Back Rank, Forks, Pins & Skewers from 46,345 offline puzzles.", style = nfBody(13, color = NfColors.TextSecondary))
                        }
                    }
                    item {
                        NightfallCard(onClick = { onLaunchTacticsTrain(weakTheme) }) {
                            Text("Weakness-Based Trainer", style = nfDisplay(16, NfColors.Amber))
                            Spacer(Modifier.height(4.dp))
                            Text(
                                if (weakTheme != null) "Detected most missed motif: '$weakTheme'. Tap to drill targeted puzzles."
                                else "Solve puzzles cleanly or build a mistake history to unlock targeted weakness sets.",
                                style = nfBody(13, color = NfColors.TextSecondary),
                            )
                        }
                    }
                    item {
                        NightfallCard {
                            Text("Custom Position Trainer", style = nfDisplay(16))
                            Spacer(Modifier.height(4.dp))
                            Text("Set up any custom position or endgame and drill it directly against Stockfish.", style = nfBody(13, color = NfColors.TextSecondary))
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                NightfallSecondaryButton("Edit FEN Board", { showFenEditor = true }, Modifier.weight(1f))
                                NightfallPrimaryButton(
                                    text = "Play Setup vs AI",
                                    onClick = {
                                        onStartCustomPositionMatch(
                                            MatchLaunchConfig(
                                                isTwoPlayer = false,
                                                bot = BotCatalog.botById(settings.defaultBotId),
                                                playerIsWhite = customTrainPos.white,
                                                timePreset = TimeControlPreset.byId("rapid_15_10"),
                                                rated = false,
                                                customStartFen = customTrainPos.fen(),
                                            ),
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    height = 44.dp,
                                )
                            }
                        }
                    }
                    item {
                        NightfallCard(highlighted = true, onClick = onOpenCoordinateReflex) {
                            Text("Coordinate Reflex Trainer (4 Tiers)", style = nfDisplay(16, NfColors.ElectricPurple))
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Fast-tap board coordinates across Foundation, Hidden Coords, Flip Mastery & Blitz Blind modes (Best ${settings.bestReflexScore}).",
                                style = nfBody(13, color = NfColors.TextSecondary),
                            )
                        }
                    }
                    item {
                        NightfallCard(onClick = onOpenSoloChess) {
                            Text("Solo Chess Elimination", style = nfDisplay(16, NfColors.Cyan))
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Capture-only elimination puzzles solved down to 1 final surviving piece (max 2 moves/piece).",
                                style = nfBody(13, color = NfColors.TextSecondary),
                            )
                        }
                    }
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NightfallSecondaryButton("Calculation Lab", { mode = 2 }, Modifier.weight(1f))
                            NightfallSecondaryButton("Visualization Blitz", { mode = 3 }, Modifier.weight(1f))
                        }
                    }
                    item { Spacer(Modifier.height(14.dp)) }
                }
            }

            1 -> {
                var selectedIdx by remember { mutableIntStateOf(0) }
                val line = OpeningTrainerCatalog.lines[selectedIdx]
                var ply by remember(line.id) { mutableIntStateOf(if (line.sideIsWhite) 0 else 1) }
                var pos by remember(line.id) {
                    mutableStateOf(
                        if (line.sideIsWhite) Position.start()
                        else Position.start().play(Move.fromUci(line.movesUci[0])),
                    )
                }
                var lastMove by remember(line.id) {
                    mutableStateOf(if (line.sideIsWhite) null else Move.fromUci(line.movesUci[0]))
                }
                var feedback by remember(line.id) { mutableStateOf("Play ${if (line.sideIsWhite) "White" else "Black"}'s next book move!") }
                val finished = ply >= line.movesUci.size

                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OpeningTrainerCatalog.lines.forEachIndexed { i, op ->
                                NightfallPill("${op.eco} ${op.name.substringBefore(":")}", selectedIdx == i, { selectedIdx = i })
                            }
                        }
                    }
                    item {
                        InteractiveBoard(
                            position = pos,
                            flipped = !line.sideIsWhite,
                            last = lastMove,
                            arrows = emptyList(),
                            theme = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard, settings.customBoardLightHex, settings.customBoardDarkHex),
                            pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
                            enabled = !finished,
                            showCoordinates = settings.showCoordinates,
                            coordinateStyle = settings.coordinateStyle,
                            legalIndicatorStyle = settings.legalIndicatorStyle,
                            animePieceThemeId = settings.animePieceThemeId,
                            highlightLast = settings.highlightLastMove,
                            animationSpeed = settings.animationSpeed,
                            reducedMotion = settings.reduceMotion,
                            autoQueen = settings.autoQueen,
                            onMove = { m ->
                                val expected = line.movesUci.getOrNull(ply) ?: return@InteractiveBoard
                                if (m.uci == expected) {
                                    soundPlayer.play(soundPlayer.eventFor(pos, m), settings.soundSetId, settings.soundVolume)
                                    var nextPos = pos.play(m)
                                    var nextMove = m
                                    var nextPly = ply + 1
                                    if (nextPly < line.movesUci.size) {
                                        val autoReply = Move.fromUci(line.movesUci[nextPly])
                                        nextPos = nextPos.play(autoReply)
                                        nextMove = autoReply
                                        nextPly++
                                    }
                                    pos = nextPos
                                    lastMove = nextMove
                                    ply = nextPly
                                    if (nextPly >= line.movesUci.size) {
                                        feedback = "Repertoire completed! ${line.coachSummary}"
                                        scope.launch { repo.recordOpeningDrillCompleted(line.eco) }
                                    } else {
                                        feedback = "Accurate book move!"
                                    }
                                } else {
                                    feedback = "Book deviation! Try looking for the main ${line.name} continuation (${expected.take(2)} -> ${expected.drop(2)})."
                                }
                            },
                        )
                    }
                    item {
                        NightfallCard {
                            Text("${line.eco} · ${line.name}", style = nfDisplay(15))
                            Spacer(Modifier.height(4.dp))
                            Text(feedback, style = nfBody(13, FontWeight.Bold, if (finished) NfColors.Emerald else NfColors.Lavender))
                            Spacer(Modifier.height(8.dp))
                            NightfallSecondaryButton("Reset Line", {
                                ply = if (line.sideIsWhite) 0 else 1
                                pos = if (line.sideIsWhite) Position.start() else Position.start().play(Move.fromUci(line.movesUci[0]))
                                lastMove = if (line.sideIsWhite) null else Move.fromUci(line.movesUci[0])
                                feedback = "Play ${if (line.sideIsWhite) "White" else "Black"}'s next book move!"
                            }, Modifier.fillMaxWidth())
                        }
                    }
                }
            }

            2 -> {
                var idx by remember { mutableIntStateOf(0) }
                val drill = CalculationTrainerCatalog.drills[idx % CalculationTrainerCatalog.drills.size]
                var chosen by remember(drill.id) { mutableStateOf<Int?>(null) }

                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        ChessBoard(
                            position = Position.fromFen(drill.fen),
                            last = null,
                            label = null,
                            arrows = emptyList(),
                            flipped = false,
                            theme = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard),
                            pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
                            showCoordinates = settings.showCoordinates,
                            coordinateStyle = settings.coordinateStyle,
                            animePieceThemeId = settings.animePieceThemeId,
                            animate = false,
                        )
                    }
                    item {
                        NightfallCard {
                            Text(drill.title, style = nfDisplay(16))
                            Spacer(Modifier.height(4.dp))
                            Text("Calculate the variation mentally without moving pieces, then pick the winning sequence:", style = nfBody(12, color = NfColors.TextSecondary))
                            Spacer(Modifier.height(8.dp))
                            drill.candidateOptions.forEachIndexed { oIdx, label ->
                                val isCorrect = oIdx == drill.correctOptionIndex
                                val bg =
                                    when {
                                        chosen == null -> NfColors.SurfaceHigh
                                        isCorrect -> NfColors.Emerald.copy(alpha = 0.25f)
                                        chosen == oIdx -> NfColors.Crimson.copy(alpha = 0.25f)
                                        else -> NfColors.SurfaceHigh
                                    }
                                Column(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(bg)
                                        .border(1.dp, NfColors.Border, RoundedCornerShape(10.dp))
                                        .clickable(enabled = chosen == null) { chosen = oIdx }
                                        .padding(10.dp),
                                ) {
                                    Text(label, style = nfDisplay(13))
                                }
                            }
                            if (chosen != null) {
                                Spacer(Modifier.height(8.dp))
                                Text("Solution: ${drill.solutionLine} — ${drill.explanation}", style = nfBody(12, FontWeight.Bold, NfColors.Lavender))
                                Spacer(Modifier.height(8.dp))
                                NightfallPrimaryButton("Next Calculation", { idx++ }, height = 42.dp)
                            }
                        }
                    }
                }
            }

            3 -> {
                var qIdx by remember { mutableIntStateOf(0) }
                var score by remember { mutableIntStateOf(0) }
                var answered by remember(qIdx) { mutableStateOf<Int?>(null) }
                val question = remember(qIdx) { VisualizationEngine.generateQuestion(qIdx) }

                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        NightfallCard(highlighted = true) {
                            Text("Board Visualization Streak: $score", style = nfDisplay(17, NfColors.ElectricPurple))
                            Spacer(Modifier.height(6.dp))
                            Text(question.prompt, style = nfDisplay(15))
                            Spacer(Modifier.height(10.dp))
                            question.options.forEachIndexed { i, opt ->
                                val isRight = i == question.correctIndex
                                val bg =
                                    when {
                                        answered == null -> NfColors.SurfaceHigh
                                        isRight -> NfColors.Emerald.copy(alpha = 0.25f)
                                        answered == i -> NfColors.Crimson.copy(alpha = 0.25f)
                                        else -> NfColors.SurfaceHigh
                                    }
                                Column(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(bg)
                                        .border(1.dp, NfColors.Border, RoundedCornerShape(10.dp))
                                        .clickable(enabled = answered == null) {
                                            answered = i
                                            if (isRight) score++ else score = 0
                                        }
                                        .padding(12.dp),
                                ) {
                                    Text(opt, style = nfDisplay(14))
                                }
                            }
                            if (answered != null) {
                                Spacer(Modifier.height(8.dp))
                                Text(question.explanation, style = nfBody(12, color = NfColors.Lavender))
                                Spacer(Modifier.height(8.dp))
                                NightfallPrimaryButton("Next Square Drill", { qIdx++ }, height = 42.dp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFenEditor) {
        FenEditorDialog(
            initialPosition = customTrainPos,
            boardTheme = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard),
            pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
            onDismiss = { showFenEditor = false },
            onApply = { p ->
                customTrainPos = p
                showFenEditor = false
            },
        )
    }
}
