package com.nightfall.chess.ui.screens.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Pgn
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.rating.TimeCategory
import com.nightfall.chess.core.rating.TimeControlPreset
import com.nightfall.chess.core.training.LessonCatalog
import com.nightfall.chess.core.training.LessonCourse
import com.nightfall.chess.core.training.MasterGame
import com.nightfall.chess.core.training.MasterGames
import com.nightfall.chess.data.local.db.LessonCompletionEntity
import com.nightfall.chess.data.local.db.ProfileEntity
import com.nightfall.chess.data.local.prefs.UserSettings
import com.nightfall.chess.data.repository.NightfallRepository
import com.nightfall.chess.engine.BotCatalog
import com.nightfall.chess.ui.MatchLaunchConfig
import com.nightfall.chess.ui.audio.SoundPlayer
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
fun LearnHubScreen(
    profile: ProfileEntity?,
    lessonCompletions: List<LessonCompletionEntity>,
    endgamesCompleted: Int,
    onOpenLessons: () -> Unit,
    onOpenOpenings: () -> Unit,
    onOpenEndgames: () -> Unit,
    onOpenMasterGames: () -> Unit,
    onOpenAnalysis: () -> Unit,
    onOpenHistoryForReview: () -> Unit,
) {
    val totalSteps = LessonCatalog.courses.sumOf { it.steps.size }
    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Learn & Analyze",
            subtitle = "Training Rating ${profile?.trainingRating ?: 1200} · 100% Offline",
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                LearnMenuCard(
                    title = "Interactive Lessons",
                    subtitle = "${lessonCompletions.size}/$totalSteps exercises completed across 10 courses",
                    icon = Icons.Rounded.School,
                    accent = NfColors.ElectricPurple,
                    onClick = onOpenLessons,
                )
            }
            item {
                LearnMenuCard(
                    title = "Opening Explorer",
                    subtitle = "7,981 ECO lines + your local opening win/loss performance",
                    icon = Icons.Rounded.MenuBook,
                    accent = NfColors.Cyan,
                    onClick = onOpenOpenings,
                )
            }
            item {
                LearnMenuCard(
                    title = "Endgame Trainer",
                    subtitle = "$endgamesCompleted/11 theoretical drills vs calibrated Stockfish",
                    icon = Icons.Rounded.AutoStories,
                    accent = NfColors.Emerald,
                    onClick = onOpenEndgames,
                )
            }
            item {
                LearnMenuCard(
                    title = "Master Games Study",
                    subtitle = "Annotated classics by Morphy, Anderssen, Capablanca & Fischer",
                    icon = Icons.Rounded.HistoryEdu,
                    accent = NfColors.Amber,
                    onClick = onOpenMasterGames,
                )
            }
            item {
                LearnMenuCard(
                    title = "Full Analysis Board",
                    subtitle = "Stockfish Multi-PV, FEN/PGN editor, variation lines & annotations",
                    icon = Icons.Rounded.Psychology,
                    accent = NfColors.Lavender,
                    onClick = onOpenAnalysis,
                )
            }
            item {
                LearnMenuCard(
                    title = "Game Review Archive",
                    subtitle = "Review played or imported games move-by-move with accuracy scores",
                    icon = Icons.Rounded.RateReview,
                    accent = NfColors.ElectricPurple,
                    onClick = onOpenHistoryForReview,
                )
            }
        }
    }
}

@Composable
private fun LearnMenuCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
) {
    NightfallCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = nfDisplay(16))
                Text(subtitle, style = nfBody(12, color = NfColors.TextSecondary))
            }
            Text("→", style = nfDisplay(18, NfColors.TextSecondary))
        }
    }
}

@Composable
fun LessonsScreen(
    completions: List<LessonCompletionEntity>,
    settings: UserSettings,
    repo: NightfallRepository,
    soundPlayer: SoundPlayer,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var activeCourse by remember { mutableStateOf<LessonCourse?>(null) }
    var stepIndex by remember { mutableIntStateOf(0) }
    var cleanAttempt by remember { mutableStateOf(true) }
    var solvedStep by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }

    val completedKeys = remember(completions) { completions.map { "${it.courseId}:${it.stepId}" }.toSet() }

    val course = activeCourse
    if (course == null) {
        Column(Modifier.fillMaxSize().nightfallBackground()) {
            NightfallTopBar(title = "Chess Courses", subtitle = "10 Structured Offline Curricula", onBack = onBack)

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(LessonCatalog.courses, key = { it.id }) { c ->
                    val done = c.steps.count { "${c.id}:${it.id}" in completedKeys }
                    val progress = done.toFloat() / c.steps.size.coerceAtLeast(1)
                    NightfallCard(
                        highlighted = done == c.steps.size,
                        onClick = {
                            activeCourse = c
                            stepIndex = 0
                            cleanAttempt = true
                            solvedStep = false
                            showHint = false
                            feedback = null
                        },
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(c.title, style = nfDisplay(16))
                            Text(c.level, style = nfBody(12, FontWeight.Bold, NfColors.ElectricPurple))
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(c.summary, style = nfBody(12, color = NfColors.TextSecondary))
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = NfColors.Emerald,
                            trackColor = NfColors.SurfaceHigh,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("$done / ${c.steps.size} exercises completed", style = nfBody(11, color = NfColors.Lavender))
                    }
                }
            }
        }
        return
    }

    val step = course.steps[stepIndex]
    val startPos = remember(step.id) { Position.fromFen(step.fen) }
    var boardPos by remember(step.id) { mutableStateOf(startPos) }
    var lastMove by remember(step.id) { mutableStateOf<Move?>(null) }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = course.title,
            subtitle = "Exercise ${stepIndex + 1} of ${course.steps.size}",
            onBack = { activeCourse = null },
        )

        Column(Modifier.weight(1f).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            NightfallCard(highlighted = solvedStep) {
                Text(step.prompt, style = nfDisplay(15))
                Spacer(Modifier.height(4.dp))
                Text(
                    feedback ?: if (showHint) "Hint: ${step.hintText}" else "Make the key move on the board.",
                    style = nfBody(12, color = if (solvedStep) NfColors.Emerald else NfColors.Lavender),
                )
                if (solvedStep) {
                    Spacer(Modifier.height(6.dp))
                    Text(step.explanation, style = nfBody(12, color = NfColors.TextSecondary))
                }
            }

            InteractiveBoard(
                position = boardPos,
                flipped = !startPos.white,
                last = lastMove,
                arrows = emptyList(),
                theme = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard),
                pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
                enabled = !solvedStep,
                showCoordinates = settings.showCoordinates,
                highlightLast = settings.highlightLastMove,
                animationSpeed = settings.animationSpeed,
                reducedMotion = settings.reduceMotion,
                autoQueen = settings.autoQueen,
                onMove = { m ->
                    if (m.uci == step.expectedUci || boardPos.play(m).isCheckmate()) {
                        soundPlayer.play(soundPlayer.eventFor(boardPos, m), settings)
                        boardPos = boardPos.play(m)
                        lastMove = m
                        solvedStep = true
                        feedback = "Correct!"
                        scope.launch { repo.markLessonStepCompleted(course.id, step.id, cleanAttempt) }
                    } else {
                        cleanAttempt = false
                        feedback = "Not the lesson move — try again or use Hint."
                    }
                },
            )
        }

        Row(Modifier.fillMaxWidth().background(NfColors.Charcoal).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NightfallSecondaryButton("Hint", { cleanAttempt = false; showHint = true }, Modifier.weight(1f), enabled = !solvedStep)
            NightfallPrimaryButton(
                text = if (stepIndex + 1 < course.steps.size) "Next Exercise" else "Finish Course",
                onClick = {
                    if (stepIndex + 1 < course.steps.size) {
                        stepIndex++
                        cleanAttempt = true
                        solvedStep = false
                        showHint = false
                        feedback = null
                    } else {
                        activeCourse = null
                    }
                },
                modifier = Modifier.weight(1f),
                height = 46.dp,
            )
        }
    }
}

@Composable
fun MasterGamesScreen(
    settings: UserSettings,
    onBack: () -> Unit,
    onAnalyzePosition: (fen: String) -> Unit,
    onPlayFromHere: (MatchLaunchConfig) -> Unit,
) {
    var selected by remember { mutableStateOf<MasterGame?>(null) }
    val cur = selected

    if (cur == null) {
        Column(Modifier.fillMaxSize().nightfallBackground()) {
            NightfallTopBar(title = "Master Games Study", subtitle = "Public-Domain Annotated Classics", onBack = onBack)
            LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(MasterGames.games, key = { it.id }) { g ->
                    NightfallCard(onClick = { selected = g }) {
                        Text("${g.title} (${g.year})", style = nfDisplay(16))
                        Text("${g.players} · ECO ${g.eco}", style = nfBody(12, FontWeight.Bold, NfColors.ElectricPurple))
                        Spacer(Modifier.height(4.dp))
                        Text(g.summary, style = nfBody(12, color = NfColors.TextSecondary))
                    }
                }
            }
        }
        return
    }

    val game = remember(cur.id) { Pgn.parse(cur.pgn) }
    val positions = remember(cur.id) { game.positions() }
    val sans = remember(cur.id) { game.sans() }
    var ply by remember(cur.id) { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    var guessMode by remember(cur.id) { mutableStateOf(false) }
    var guessHits by remember(cur.id) { mutableIntStateOf(0) }
    var guessTries by remember(cur.id) { mutableIntStateOf(0) }
    var guessFeedback by remember(cur.id) { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(title = cur.title, subtitle = cur.players, onBack = { selected = null })

        Column(Modifier.weight(1f).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                NightfallPill(
                    text = if (guessMode) "Guess Mode ON ($guessHits/$guessTries)" else "Guess the Master Move",
                    selected = guessMode,
                    onClick = {
                        guessMode = !guessMode
                        guessFeedback = if (guessMode) "Find ${if (positions[ply].white) "White" else "Black"}'s move on the board!" else null
                    },
                )
                if (guessMode && ply < game.moves.size) {
                    NightfallPill("Reveal Move", false, {
                        val expected = game.moves[ply]
                        guessFeedback = "Master played: ${positions[ply].san(expected)}"
                    })
                }
            }

            InteractiveBoard(
                position = positions[ply],
                flipped = flipped,
                last = if (ply > 0) game.moves[ply - 1] else null,
                arrows = emptyList(),
                theme = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard),
                pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
                enabled = guessMode && ply < game.moves.size,
                showCoordinates = settings.showCoordinates,
                highlightLast = settings.highlightLastMove,
                animationSpeed = settings.animationSpeed,
                reducedMotion = settings.reduceMotion,
                autoQueen = settings.autoQueen,
                onMove = { played ->
                    val expected = game.moves.getOrNull(ply) ?: return@InteractiveBoard
                    guessTries++
                    if (played == expected) {
                        guessHits++
                        guessFeedback = "Correct! ${positions[ply].san(expected)}"
                        ply++
                    } else {
                        guessFeedback = "Not ${positions[ply].san(played)} — try again or Reveal."
                    }
                },
            )

            guessFeedback?.let { msg ->
                NightfallCard(highlighted = msg.startsWith("Correct")) {
                    Text(msg, style = nfBody(13, FontWeight.Bold, if (msg.startsWith("Correct")) NfColors.Emerald else NfColors.Amber))
                }
            }

            NightfallCard {
                Text(cur.summary, style = nfBody(13, color = NfColors.TextSecondary))
            }

            val shownSans = if (guessMode) sans.take(ply) else sans
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                itemsIndexed(shownSans) { idx, san ->
                    val on = ply == idx + 1
                    Text(
                        text = "${if (idx % 2 == 0) "${idx / 2 + 1}." else ""}$san",
                        style = nfBody(12, if (on) FontWeight.Bold else FontWeight.Normal, if (on) Color.White else NfColors.TextSecondary),
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (on) NfColors.ElectricPurple else NfColors.Surface)
                                .clickable { ply = idx + 1 }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NightfallSecondaryButton(
                    text = "Analyze Here",
                    onClick = { onAnalyzePosition(positions[ply].fen()) },
                    modifier = Modifier.weight(1f),
                )
                NightfallPrimaryButton(
                    text = "Play vs Engine",
                    onClick = {
                        onPlayFromHere(
                            MatchLaunchConfig(
                                isTwoPlayer = false,
                                bot = BotCatalog.bots[18], // Warden 1940
                                playerIsWhite = positions[ply].white,
                                timePreset = TimeControlPreset.presets[7],
                                rated = false,
                                customStartFen = positions[ply].fen(),
                            ),
                        )
                    },
                    modifier = Modifier.weight(1f),
                    height = 46.dp,
                )
            }
        }

        Row(Modifier.fillMaxWidth().background(NfColors.Charcoal).padding(10.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            NightfallPill("Flip", false, { flipped = !flipped })
            NightfallPill("Start", false, { ply = 0 })
            NightfallPill("Prev", false, { if (ply > 0) ply-- })
            NightfallPill("Next", false, { if (ply < game.moves.size) ply++ })
        }
    }
}
