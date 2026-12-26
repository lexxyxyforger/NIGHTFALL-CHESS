package com.nightfall.chess.ui.screens.puzzles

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.training.OfflinePuzzle
import com.nightfall.chess.core.training.PuzzleBook
import com.nightfall.chess.data.local.db.CustomPuzzleEntity
import com.nightfall.chess.data.local.db.ProfileEntity
import com.nightfall.chess.data.local.db.PuzzleAttemptEntity
import com.nightfall.chess.data.local.prefs.UserSettings
import com.nightfall.chess.data.repository.NightfallRepository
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

enum class PuzzleMode { RATED, DAILY, RUSH, SURVIVAL, STREAK, BATTLE_BOT, MARATHON }

private data class FixedPuzzleLaunch(
    val puzzle: OfflinePuzzle,
    val opponentStarts: Boolean,
    val title: String,
    val mode: String,
)

@Composable
fun PuzzleDashboardScreen(
    profile: ProfileEntity?,
    attempts: List<PuzzleAttemptEntity>,
    missedAttempts: List<PuzzleAttemptEntity>,
    customPuzzles: List<CustomPuzzleEntity>,
    settings: UserSettings,
    repo: NightfallRepository,
    soundPlayer: SoundPlayer,
    initialMode: PuzzleMode? = null,
    onBack: (() -> Unit)? = null,
) {
    val scope = rememberCoroutineScope()
    var activeMode by remember(initialMode) { mutableStateOf(initialMode) }
    var fixedPuzzle by remember { mutableStateOf<FixedPuzzleLaunch?>(null) }
    var selectedTheme by remember(settings.preferredPuzzleTheme) { mutableStateOf(settings.preferredPuzzleTheme) }
    var tab by remember { mutableIntStateOf(0) } // 0 Modes, 1 Missed Review, 2 Custom & History
    var showCreateCustom by remember { mutableStateOf(false) }

    if (fixedPuzzle != null) {
        val launch = fixedPuzzle!!
        SingleFixedPuzzleScreen(
            title = launch.title,
            puzzle = launch.puzzle,
            opponentStarts = launch.opponentStarts,
            settings = settings,
            soundPlayer = soundPlayer,
            onSolved = { clean -> scope.launch { repo.recordPuzzleAttempt(launch.puzzle, clean, launch.mode) } },
            onBack = { fixedPuzzle = null },
        )
        return
    }

    when (activeMode) {
        PuzzleMode.RATED ->
            StandardPuzzleScreen(
                isDaily = false,
                themeFilter = selectedTheme.ifBlank { null },
                profile = profile,
                settings = settings,
                repo = repo,
                soundPlayer = soundPlayer,
                onBack = { activeMode = null },
            )
        PuzzleMode.DAILY ->
            StandardPuzzleScreen(
                isDaily = true,
                themeFilter = null,
                profile = profile,
                settings = settings,
                repo = repo,
                soundPlayer = soundPlayer,
                onBack = { activeMode = null },
            )
        PuzzleMode.RUSH ->
            PuzzleGauntletScreen(
                timed = true,
                oneStrikeOnly = false,
                title = "Puzzle Rush (3 Min)",
                settings = settings,
                repo = repo,
                soundPlayer = soundPlayer,
                onBack = { activeMode = null },
            )
        PuzzleMode.SURVIVAL ->
            PuzzleGauntletScreen(
                timed = false,
                oneStrikeOnly = false,
                title = "Survival Mode (3 Strikes)",
                settings = settings,
                repo = repo,
                soundPlayer = soundPlayer,
                onBack = { activeMode = null },
            )
        PuzzleMode.STREAK ->
            PuzzleGauntletScreen(
                timed = false,
                oneStrikeOnly = true,
                title = "Puzzle Streak",
                settings = settings,
                repo = repo,
                soundPlayer = soundPlayer,
                onBack = { activeMode = null },
            )
        PuzzleMode.BATTLE_BOT ->
            PuzzleBattleVsBotScreen(
                playerRating = profile?.puzzleRating ?: 1200,
                settings = settings,
                repo = repo,
                soundPlayer = soundPlayer,
                onBack = { activeMode = null },
            )
        PuzzleMode.MARATHON ->
            PuzzleGauntletScreen(
                timed = false,
                oneStrikeOnly = false,
                title = "Puzzle Marathon (10 Strikes)",
                maxAllowedStrikes = 10,
                settings = settings,
                repo = repo,
                soundPlayer = soundPlayer,
                onBack = { activeMode = null },
            )
        null -> {
            val p = profile ?: ProfileEntity(username = "NightfallPlayer")
            val todayStart = remember { LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() }
            val dailySolved =
                remember(attempts, todayStart) {
                    attempts.any { it.mode == "DAILY" && it.solvedClean && it.attemptedAt >= todayStart }
                }
            var themes by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
            LaunchedEffect(Unit) { themes = repo.getPuzzleBook().availableThemes() }

            val cleanCount = remember(attempts) { attempts.count { it.solvedClean } }
            val solvePct = if (attempts.isEmpty()) 0 else (cleanCount * 100 / attempts.size)

            Column(Modifier.fillMaxSize().nightfallBackground()) {
                NightfallTopBar(
                    title = "Puzzles",
                    subtitle = "46,345 Verified Lichess Tactics (CC0)",
                    onBack = onBack,
                )

                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NightfallPill("Modes", tab == 0, { tab = 0 }, Modifier.weight(1f))
                    NightfallPill("Missed (${missedAttempts.size})", tab == 1, { tab = 1 }, Modifier.weight(1f))
                    NightfallPill("Custom & Log", tab == 2, { tab = 2 }, Modifier.weight(1f))
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (tab == 0) {
                        item {
                            NightfallCard(highlighted = true) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text("Puzzle Rating", style = nfBody(12, color = NfColors.Lavender))
                                        Text("${p.puzzleRating}", style = nfDisplay(24))
                                        Text("Peak ${p.bestPuzzle} · $solvePct% Clean", style = nfBody(11, color = NfColors.TextSecondary))
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Streak", style = nfBody(12, color = NfColors.Lavender))
                                        Text("${p.puzzleStreak}", style = nfDisplay(24, NfColors.Emerald))
                                        Text("Best ${p.bestPuzzleStreak}", style = nfBody(11, color = NfColors.TextSecondary))
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Best Rush", style = nfBody(12, color = NfColors.Lavender))
                                        Text("${p.bestRushScore}", style = nfDisplay(24, NfColors.Cyan))
                                        Text("Records", style = nfBody(11, color = NfColors.TextSecondary))
                                    }
                                }
                            }
                        }
                        item {
                            ModeCard("Rated Tactics", if (selectedTheme.isBlank()) "Matched to ${p.puzzleRating}" else "Theme: $selectedTheme", Icons.Rounded.Extension, NfColors.ElectricPurple) {
                                activeMode = PuzzleMode.RATED
                            }
                        }
                        item {
                            ModeCard("Daily Puzzle", if (dailySolved) "Solved today · Tap to replay" else "Daily offline puzzle (${LocalDate.now()})", Icons.Rounded.CalendarToday, if (dailySolved) NfColors.Emerald else NfColors.Cyan) {
                                activeMode = PuzzleMode.DAILY
                            }
                        }
                        item {
                            val todayDate = remember { LocalDate.now() }
                            var dailyBook by remember { mutableStateOf<PuzzleBook?>(null) }
                            LaunchedEffect(Unit) { dailyBook = repo.getPuzzleBook() }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Daily Puzzle Calendar (Past 14 Days)", style = nfBody(12, FontWeight.Bold, NfColors.Lavender))
                                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    for (offset in 0..13) {
                                        val d = todayDate.minusDays(offset.toLong())
                                        val label = if (offset == 0) "Today" else "${d.month.name.take(3)} ${d.dayOfMonth}"
                                        NightfallPill(label, offset == 0, {
                                            val book = dailyBook ?: return@NightfallPill
                                            val puz = book.dailyPuzzleForDay(d.toEpochDay()) ?: return@NightfallPill
                                            fixedPuzzle = FixedPuzzleLaunch(puz, true, "Daily Archive · $d", "DAILY")
                                        })
                                    }
                                }
                            }
                        }
                        item {
                            ModeCard("Puzzle Rush", "3 minutes · 3 strikes · escalating difficulty", Icons.Rounded.Timer, NfColors.Amber) {
                                activeMode = PuzzleMode.RUSH
                            }
                        }
                        item {
                            ModeCard("Survival Mode", "Untimed gauntlet · 3 strikes allowed", Icons.Rounded.Shield, NfColors.Lavender) {
                                activeMode = PuzzleMode.SURVIVAL
                            }
                        }
                        item {
                            ModeCard("Puzzle Streak", "One mistake ends the run · test your precision", Icons.Rounded.LocalFireDepartment, NfColors.Crimson) {
                                activeMode = PuzzleMode.STREAK
                            }
                        }
                        item {
                            ModeCard("Puzzle Battle vs Bot", "2-minute tactical sprint against calibrated bot pace", Icons.Rounded.Bolt, NfColors.ElectricPurple) {
                                activeMode = PuzzleMode.BATTLE_BOT
                            }
                        }
                        item {
                            ModeCard("Puzzle Marathon", "10-strike endurance puzzle challenge · build stamina", Icons.Rounded.Shield, NfColors.Emerald) {
                                activeMode = PuzzleMode.MARATHON
                            }
                        }
                        item {
                            Text("Filter Rated Puzzles by Theme", style = nfDisplay(15))
                            Spacer(Modifier.height(6.dp))
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                for ((key, label) in themes) {
                                    NightfallPill(label, selectedTheme == key, { selectedTheme = key })
                                }
                            }
                        }
                    } else if (tab == 1) {
                        if (missedAttempts.isEmpty()) {
                            item {
                                NightfallCard {
                                    Text("No missed puzzles!", style = nfDisplay(15))
                                    Text("Puzzles you miss during training appear here for targeted review.", style = nfBody(13, color = NfColors.TextSecondary))
                                }
                            }
                        } else {
                            items(missedAttempts, key = { it.id }) { m ->
                                NightfallCard(onClick = {
                                    scope.launch {
                                        repo.getPuzzleById(m.puzzleId)?.let {
                                            fixedPuzzle =
                                                FixedPuzzleLaunch(
                                                    puzzle = it,
                                                    opponentStarts = true,
                                                    title = "Review Missed Puzzle #${it.id}",
                                                    mode = "RETRY",
                                                )
                                        }
                                    }
                                }) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text("Puzzle #${m.puzzleId} · Rating ${m.puzzleRating}", style = nfDisplay(14))
                                            Text(m.themes.replace(",", " · "), style = nfBody(11, color = NfColors.TextSecondary), maxLines = 1)
                                        }
                                        Text("Retry →", style = nfBody(12, FontWeight.Bold, NfColors.ElectricPurple))
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            val themeStats = remember(attempts) {
                                val counts = HashMap<String, Pair<Int, Int>>() // total to clean
                                for (a in attempts) {
                                    for (t in a.themes.split(',').map { it.trim() }.filter { it.isNotBlank() }) {
                                        val prev = counts[t] ?: (0 to 0)
                                        counts[t] = (prev.first + 1) to (prev.second + if (a.solvedClean) 1 else 0)
                                    }
                                }
                                counts.entries.filter { it.value.first >= 1 }
                                    .sortedByDescending { it.value.second.toDouble() / it.value.first }
                            }
                            NightfallCard(highlighted = true) {
                                Text("Puzzle Performance Report", style = nfDisplay(15))
                                Spacer(Modifier.height(4.dp))
                                Text("Total Attempts: ${attempts.size} · Clean Accuracy: $solvePct%", style = nfBody(12, FontWeight.Bold, NfColors.Lavender))
                                val strongest = themeStats.take(3).joinToString { "${it.key} (${it.value.second}/${it.value.first})" }
                                val weakest = themeStats.reversed().take(3).joinToString { "${it.key} (${it.value.second}/${it.value.first})" }
                                if (strongest.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text("Strongest: $strongest", style = nfBody(11, color = NfColors.Emerald))
                                    Text("Needs Work: $weakest", style = nfBody(11, color = NfColors.Amber))
                                }
                            }
                        }
                        item {
                            NightfallPrimaryButton(
                                text = "+ Create Custom Puzzle",
                                onClick = { showCreateCustom = true },
                                height = 46.dp,
                            )
                        }
                        if (customPuzzles.isNotEmpty()) {
                            item { Text("Your Custom Puzzles", style = nfDisplay(15)) }
                            items(customPuzzles, key = { it.id }) { cp ->
                                NightfallCard(onClick = {
                                    val moves = cp.solutionUci.split(' ').filter { it.isNotBlank() }.mapNotNull { runCatching { Move.fromUci(it) }.getOrNull() }
                                    if (moves.isNotEmpty()) {
                                        fixedPuzzle =
                                            FixedPuzzleLaunch(
                                                puzzle = OfflinePuzzle(cp.id, cp.fen, moves, 1500, listOf("custom")),
                                                opponentStarts = false,
                                                title = "Custom Puzzle · ${cp.title}",
                                                mode = "CUSTOM",
                                            )
                                    }
                                }) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(cp.title, style = nfDisplay(14))
                                            Text("Solution: ${cp.solutionUci}", style = nfBody(11, color = NfColors.Lavender))
                                        }
                                        Text(
                                            "Delete",
                                            style = nfBody(11, FontWeight.Bold, NfColors.Crimson),
                                            modifier = Modifier.clickable { scope.launch { repo.deleteCustomPuzzle(cp.id) } }.padding(6.dp),
                                        )
                                    }
                                }
                            }
                        }
                        item { Text("Puzzle Attempt History", style = nfDisplay(15)) }
                        items(attempts.take(30), key = { it.id }) { a ->
                            NightfallCard {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        if (a.solvedClean) "✓" else "✕",
                                        style = nfDisplay(15, if (a.solvedClean) NfColors.Emerald else NfColors.Crimson),
                                        modifier = Modifier.width(26.dp),
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text("${a.mode} · #${a.puzzleId} (${a.puzzleRating})", style = nfDisplay(13))
                                        Text(a.themes.replace(",", " · "), style = nfBody(11, color = NfColors.TextSecondary), maxLines = 1)
                                    }
                                    Text("${a.ratingAfter}", style = nfDisplay(14, NfColors.ElectricPurple))
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }

            if (showCreateCustom) {
                CreateCustomPuzzleDialog(
                    onDismiss = { showCreateCustom = false },
                    onSave = { title, fen, uci ->
                        scope.launch {
                            repo.saveCustomPuzzle(title, fen, uci)
                            showCreateCustom = false
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun CreateCustomPuzzleDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, fen: String, uci: String) -> Unit,
) {
    var title by remember { mutableStateOf("Back Rank Exercise") }
    var fen by remember { mutableStateOf("6k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1") }
    var solution by remember { mutableStateOf("d1d8") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NfColors.Charcoal,
        title = { Text("Create Custom Puzzle", style = nfDisplay(18)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = fen,
                    onValueChange = { fen = it; error = null },
                    label = { Text("Starting FEN") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = solution,
                    onValueChange = { solution = it; error = null },
                    label = { Text("Solution UCI (e.g. d1d8)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                )
                error?.let { Text(it, style = nfBody(12, color = NfColors.Crimson)) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val res = Position.validateFen(fen)
                val moves = solution.trim().split(' ').filter { it.isNotBlank() }
                if (res.isFailure) {
                    error = res.exceptionOrNull()?.message ?: "Invalid FEN"
                } else if (moves.isEmpty() || runCatching { Move.fromUci(moves[0]) }.getOrNull()?.let { res.getOrThrow().legalMoves().contains(it) } != true) {
                    error = "First solution move is not legal in that FEN."
                } else {
                    onSave(title, fen, solution.trim())
                }
            }) {
                Text("Save", style = nfBody(14, FontWeight.Bold, NfColors.ElectricPurple))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", style = nfBody(14, FontWeight.Bold, NfColors.TextSecondary))
            }
        },
    )
}

@Composable
private fun ModeCard(title: String, subtitle: String, icon: ImageVector, accent: Color, onClick: () -> Unit) {
    NightfallCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = nfDisplay(15))
                Text(subtitle, style = nfBody(12, color = NfColors.TextSecondary))
            }
            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = NfColors.Lavender)
        }
    }
}

@Composable
private fun SingleFixedPuzzleScreen(
    title: String,
    puzzle: OfflinePuzzle,
    opponentStarts: Boolean,
    settings: UserSettings,
    soundPlayer: SoundPlayer,
    onSolved: (clean: Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val startStep = if (opponentStarts) 1 else 0
    val initialPos = remember(puzzle.id) {
        val base = Position.fromFen(puzzle.fen)
        if (opponentStarts) base.play(puzzle.moves[0]) else base
    }
    var pos by remember(puzzle.id) { mutableStateOf(initialPos) }
    var lastMove by remember(puzzle.id) { mutableStateOf(if (opponentStarts) puzzle.moves[0] else null) }
    var step by remember(puzzle.id) { mutableIntStateOf(startStep) }
    var solved by remember(puzzle.id) { mutableStateOf(false) }
    var clean by remember(puzzle.id) { mutableStateOf(true) }
    var feedback by remember(puzzle.id) { mutableStateOf("Find the best move.") }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(title = title, onBack = onBack)
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            InteractiveBoard(
                position = pos,
                flipped = !initialPos.white,
                last = lastMove,
                arrows = emptyList(),
                theme = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard),
                pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
                enabled = !solved,
                showCoordinates = settings.showCoordinates,
                highlightLast = settings.highlightLastMove,
                animationSpeed = settings.animationSpeed,
                reducedMotion = settings.reduceMotion,
                autoQueen = settings.autoQueen,
                onMove = { m ->
                    val expected = puzzle.moves.getOrNull(step) ?: return@InteractiveBoard
                    val after = pos.play(m)
                    if (m == expected || after.isCheckmate()) {
                        soundPlayer.play(soundPlayer.eventFor(pos, m), settings)
                        if (step + 1 >= puzzle.moves.size || after.isCheckmate()) {
                            pos = after
                            lastMove = m
                            solved = true
                            feedback = "Solved!"
                            onSolved(clean)
                        } else {
                            val rep = puzzle.moves[step + 1]
                            pos = after.play(rep)
                            lastMove = rep
                            step += 2
                            feedback = "Correct! Continue…"
                        }
                    } else {
                        clean = false
                        feedback = "Incorrect move — try again."
                    }
                },
            )
            NightfallCard(highlighted = solved) {
                Text(feedback, style = nfDisplay(15, if (solved) NfColors.Emerald else NfColors.TextPrimary))
            }
        }
    }
}

@Composable
private fun StandardPuzzleScreen(
    isDaily: Boolean,
    themeFilter: String?,
    profile: ProfileEntity?,
    settings: UserSettings,
    repo: NightfallRepository,
    soundPlayer: SoundPlayer,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var puzzle by remember { mutableStateOf<OfflinePuzzle?>(null) }
    var pos by remember { mutableStateOf<Position?>(null) }
    var step by remember { mutableIntStateOf(0) }
    var lastMove by remember { mutableStateOf<Move?>(null) }
    var feedback by remember { mutableStateOf("Find the winning tactical continuation.") }
    var solved by remember { mutableStateOf(false) }
    var cleanAttempt by remember { mutableStateOf(true) }
    var scored by remember { mutableStateOf(false) }
    var ratingDelta by remember { mutableStateOf<Int?>(null) }
    var hintSquare by remember { mutableStateOf<Int?>(null) }
    var flipped by remember { mutableStateOf(false) }

    suspend fun loadNext() {
        val targetRating = ((profile?.puzzleRating ?: 1200) + settings.puzzleDifficultyOffset).coerceIn(400, 2800)
        val next = if (isDaily) repo.getDailyPuzzle() else repo.pickPuzzle(targetRating, themeFilter)
        puzzle = next
        if (next != null && next.moves.isNotEmpty()) {
            val initPos = Position.fromFen(next.fen)
            val oppMove = next.moves[0]
            val afterOpp = initPos.play(oppMove)
            pos = afterOpp
            lastMove = oppMove
            step = 1
            flipped = !afterOpp.white
            solved = false
            cleanAttempt = true
            scored = false
            ratingDelta = null
            hintSquare = null
            feedback = "${PuzzleBook.title(next.themes)} · ${if (afterOpp.white) "White" else "Black"} to move"
        }
    }

    LaunchedEffect(isDaily, themeFilter) { loadNext() }
    LaunchedEffect(solved, isDaily, settings.puzzleAutoAdvance) {
        if (solved && !isDaily && settings.puzzleAutoAdvance) {
            delay(1100L)
            loadNext()
        }
    }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = if (isDaily) "Daily Puzzle" else "Rated Tactics",
            subtitle = puzzle?.let { "Rating ${it.rating} · ${PuzzleBook.title(it.themes)}" } ?: "Loading…",
            onBack = onBack,
        )

        val curPuzzle = puzzle
        val curPos = pos
        if (curPuzzle == null || curPos == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = NfColors.ElectricPurple)
            }
            return@Column
        }

        Column(Modifier.weight(1f).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Your Rating: ${profile?.puzzleRating ?: 1200}", style = nfDisplay(15))
                ratingDelta?.let { d ->
                    Text(if (d >= 0) "+$d" else "$d", style = nfDisplay(15, if (d >= 0) NfColors.Emerald else NfColors.Crimson))
                }
                Text("Streak ${profile?.puzzleStreak ?: 0}", style = nfBody(13, FontWeight.Bold, NfColors.Lavender))
            }

            val marks = hintSquare?.let { mapOf(it to NfColors.Cyan.copy(alpha = 0.55f)) } ?: emptyMap()

            InteractiveBoard(
                position = curPos,
                flipped = when (settings.trainingOrientation) {
                    com.nightfall.chess.data.local.prefs.BoardOrientation.WHITE -> false
                    com.nightfall.chess.data.local.prefs.BoardOrientation.BLACK -> true
                    com.nightfall.chess.data.local.prefs.BoardOrientation.AUTO -> flipped
                },
                last = lastMove,
                arrows = emptyList(),
                theme = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard),
                pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
                enabled = !solved,
                showCoordinates = settings.showCoordinates,
                highlightLast = settings.highlightLastMove,
                animationSpeed = settings.animationSpeed,
                reducedMotion = settings.reduceMotion,
                dragAndDropEnabled = settings.dragAndDrop,
                tapToMoveEnabled = settings.tapToMove,
                legalHintsEnabled = settings.showLegalHints,
                hapticFeedback = settings.hapticFeedback,
                autoQueen = settings.autoQueen,
                marks = marks,
                onMove = { move ->
                    val expected = curPuzzle.moves.getOrNull(step) ?: return@InteractiveBoard
                    val afterUser = curPos.play(move)
                    if (move == expected || afterUser.isCheckmate()) {
                        if (settings.puzzleSoundEnabled) {
                            soundPlayer.play(soundPlayer.eventFor(curPos, move), settings)
                        }
                        hintSquare = null
                        if (step + 1 >= curPuzzle.moves.size || afterUser.isCheckmate()) {
                            pos = afterUser
                            lastMove = move
                            solved = true
                            feedback =
                                if (settings.showSolutionExplanation) "Solved! Motif: ${PuzzleBook.title(curPuzzle.themes)}"
                                else "Puzzle solved!"
                            if (!scored && settings.saveTrainingProgress) {
                                scored = true
                                scope.launch {
                                    ratingDelta = repo.recordPuzzleAttempt(curPuzzle, cleanAttempt, if (isDaily) "DAILY" else "STANDARD")
                                }
                            }
                        } else {
                            val reply = curPuzzle.moves[step + 1]
                            val afterReply = afterUser.play(reply)
                            pos = afterReply
                            lastMove = reply
                            step += 2
                            feedback = "Correct! Keep going…"
                        }
                    } else {
                        cleanAttempt = false
                        feedback = "Not quite — try a different move."
                        if (!scored && settings.saveTrainingProgress) {
                            scored = true
                            scope.launch {
                                ratingDelta = repo.recordPuzzleAttempt(curPuzzle, false, if (isDaily) "DAILY" else "STANDARD")
                            }
                        }
                    }
                },
            )

            NightfallCard(highlighted = solved) {
                Text(feedback, style = nfDisplay(15, if (solved) NfColors.Emerald else NfColors.TextPrimary))
                Spacer(Modifier.height(4.dp))
                Text(curPuzzle.themes.joinToString(" · "), style = nfBody(11, color = NfColors.TextSecondary))
            }
        }

        Row(
            Modifier.fillMaxWidth().background(NfColors.Charcoal).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (settings.puzzleHintsEnabled) {
                NightfallSecondaryButton("Hint", { cleanAttempt = false; hintSquare = curPuzzle.moves.getOrNull(step)?.from }, Modifier.weight(1f), enabled = !solved)
            }
            NightfallSecondaryButton(
                "Solution",
                {
                    cleanAttempt = false
                    val exp = curPuzzle.moves.getOrNull(step)
                    if (exp != null) {
                        pos = curPos.play(exp)
                        lastMove = exp
                        solved = true
                        feedback =
                            if (settings.showSolutionExplanation) "Solution: ${curPos.san(exp)} (${PuzzleBook.title(curPuzzle.themes)})"
                            else "Solution move: ${curPos.san(exp)}"
                    }
                },
                Modifier.weight(1f),
                enabled = !solved,
            )
            NightfallPrimaryButton(if (isDaily) "Retry" else "Next", { scope.launch { loadNext() } }, Modifier.weight(1f), height = 46.dp)
        }
    }
}

@Composable
private fun PuzzleGauntletScreen(
    timed: Boolean,
    oneStrikeOnly: Boolean,
    title: String,
    maxAllowedStrikes: Int = if (oneStrikeOnly) 1 else 3,
    settings: UserSettings,
    repo: NightfallRepository,
    soundPlayer: SoundPlayer,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val maxStrikes = maxAllowedStrikes
    var batch by remember { mutableStateOf<List<OfflinePuzzle>>(emptyList()) }
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var strikes by remember { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf(180) }
    var runOver by remember { mutableStateOf(false) }

    var pos by remember { mutableStateOf<Position?>(null) }
    var step by remember { mutableIntStateOf(0) }
    var lastMove by remember { mutableStateOf<Move?>(null) }
    var flipped by remember { mutableStateOf(false) }

    fun loadPuzzleAt(list: List<OfflinePuzzle>, idx: Int) {
        val p = list.getOrNull(idx)
        if (p == null || p.moves.isEmpty()) {
            runOver = true
            return
        }
        val initPos = Position.fromFen(p.fen)
        val oppMove = p.moves[0]
        val after = initPos.play(oppMove)
        pos = after
        lastMove = oppMove
        step = 1
        flipped = !after.white
    }

    LaunchedEffect(Unit) {
        val seq = repo.getRushBatch()
        batch = seq
        loadPuzzleAt(seq, 0)
    }

    LaunchedEffect(timed, runOver, batch.isEmpty()) {
        if (!timed || batch.isEmpty() || runOver) return@LaunchedEffect
        while (secondsLeft > 0 && !runOver) {
            delay(1000)
            secondsLeft--
        }
        if (secondsLeft <= 0 && !runOver) {
            runOver = true
            repo.recordRushScore(score)
        }
    }

    val subtitle =
        if (timed) "Score $score · Strikes $strikes/$maxStrikes · ${secondsLeft / 60}:${"%02d".format(secondsLeft % 60)}"
        else "Score $score · Strikes $strikes/$maxStrikes"

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(title = title, subtitle = subtitle, onBack = onBack)

        if (runOver) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                NightfallCard(highlighted = true) {
                    Text("$title Complete", style = nfDisplay(20))
                    Spacer(Modifier.height(8.dp))
                    Text("Final Score: $score", style = nfDisplay(30, NfColors.Cyan))
                    Text("Strikes: $strikes / $maxStrikes", style = nfBody(14, color = NfColors.TextSecondary))
                    Spacer(Modifier.height(16.dp))
                    NightfallPrimaryButton(
                        text = "Play Again",
                        onClick = {
                            scope.launch {
                                val seq = repo.getRushBatch()
                                batch = seq
                                index = 0
                                score = 0
                                strikes = 0
                                secondsLeft = 180
                                runOver = false
                                loadPuzzleAt(seq, 0)
                            }
                        },
                    )
                }
            }
            return@Column
        }

        val curPos = pos
        val curPuzzle = batch.getOrNull(index)
        if (curPos == null || curPuzzle == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = NfColors.ElectricPurple)
            }
            return@Column
        }

        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Puzzle #${index + 1} (${curPuzzle.rating})", style = nfDisplay(15))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(maxStrikes) { i ->
                        Box(
                            Modifier
                                .size(14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (i < strikes) NfColors.Crimson else NfColors.SurfaceHigh)
                                .border(1.dp, NfColors.Border, RoundedCornerShape(4.dp)),
                        )
                    }
                }
            }

            InteractiveBoard(
                position = curPos,
                flipped = flipped,
                last = lastMove,
                arrows = emptyList(),
                theme = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard),
                pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
                showCoordinates = settings.showCoordinates,
                highlightLast = settings.highlightLastMove,
                animationSpeed = settings.animationSpeed,
                reducedMotion = settings.reduceMotion,
                autoQueen = settings.autoQueen,
                onMove = { move ->
                    val expected = curPuzzle.moves.getOrNull(step) ?: return@InteractiveBoard
                    val afterUser = curPos.play(move)
                    if (move == expected || afterUser.isCheckmate()) {
                        soundPlayer.play(soundPlayer.eventFor(curPos, move), settings)
                        if (step + 1 >= curPuzzle.moves.size || afterUser.isCheckmate()) {
                            score++
                            index++
                            loadPuzzleAt(batch, index)
                        } else {
                            val reply = curPuzzle.moves[step + 1]
                            pos = afterUser.play(reply)
                            lastMove = reply
                            step += 2
                        }
                    } else {
                        strikes++
                        if (strikes >= maxStrikes) {
                            runOver = true
                            scope.launch { repo.recordRushScore(score) }
                        } else {
                            index++
                            loadPuzzleAt(batch, index)
                        }
                    }
                },
            )
        }
    }
}

@Composable
private fun PuzzleBattleVsBotScreen(
    playerRating: Int,
    settings: UserSettings,
    repo: NightfallRepository,
    soundPlayer: SoundPlayer,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val botPaceSeconds = remember(playerRating) { (11 - ((playerRating - 1000) / 300)).coerceIn(4, 14) }
    var batch by remember { mutableStateOf<List<OfflinePuzzle>>(emptyList()) }
    var index by remember { mutableIntStateOf(0) }
    var playerScore by remember { mutableIntStateOf(0) }
    var botScore by remember { mutableIntStateOf(0) }
    var strikes by remember { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf(120) }
    var runOver by remember { mutableStateOf(false) }

    var pos by remember { mutableStateOf<Position?>(null) }
    var step by remember { mutableIntStateOf(0) }
    var lastMove by remember { mutableStateOf<Move?>(null) }
    var flipped by remember { mutableStateOf(false) }

    fun loadPuzzleAt(list: List<OfflinePuzzle>, idx: Int) {
        val p = list.getOrNull(idx) ?: run { runOver = true; return }
        if (p.moves.isEmpty()) { runOver = true; return }
        val initPos = Position.fromFen(p.fen)
        val oppMove = p.moves[0]
        val after = initPos.play(oppMove)
        pos = after
        lastMove = oppMove
        step = 1
        flipped = !after.white
    }

    LaunchedEffect(Unit) {
        val seq = repo.getRushBatch()
        batch = seq
        loadPuzzleAt(seq, 0)
    }

    LaunchedEffect(runOver, batch.isEmpty()) {
        if (batch.isEmpty() || runOver) return@LaunchedEffect
        while (secondsLeft > 0 && !runOver) {
            delay(1000)
            secondsLeft--
            val elapsed = 120 - secondsLeft
            if (elapsed > 0 && elapsed % botPaceSeconds == 0 && !runOver) {
                botScore++
            }
        }
        if (secondsLeft <= 0 && !runOver) {
            runOver = true
            repo.recordRushScore(playerScore)
        }
    }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Puzzle Battle vs Bot",
            subtitle = "You $playerScore - $botScore Bot · Strikes $strikes/3 · ${secondsLeft / 60}:${"%02d".format(secondsLeft % 60)}",
            onBack = onBack,
        )

        if (runOver) {
            val verdict = when {
                playerScore > botScore -> "Victory! You out-solved the Bot!"
                playerScore < botScore -> "Bot Takes This Round!"
                else -> "Dead Heat Draw!"
            }
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                NightfallCard(highlighted = true) {
                    Text(verdict, style = nfDisplay(18))
                    Spacer(Modifier.height(8.dp))
                    Text("You: $playerScore · Bot (pace ${botPaceSeconds}s): $botScore", style = nfDisplay(20, NfColors.Cyan))
                    Spacer(Modifier.height(14.dp))
                    NightfallPrimaryButton(
                        text = "Battle Again",
                        onClick = {
                            scope.launch {
                                val seq = repo.getRushBatch()
                                batch = seq
                                index = 0
                                playerScore = 0
                                botScore = 0
                                strikes = 0
                                secondsLeft = 120
                                runOver = false
                                loadPuzzleAt(seq, 0)
                            }
                        },
                    )
                }
            }
            return@Column
        }

        val curPos = pos
        val curPuzzle = batch.getOrNull(index)
        if (curPos == null || curPuzzle == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = NfColors.ElectricPurple)
            }
            return@Column
        }

        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("You: $playerScore pts", style = nfDisplay(16, NfColors.Emerald))
                Text("Puzzle #${index + 1} (${curPuzzle.rating})", style = nfBody(13, FontWeight.Bold, NfColors.Lavender))
                Text("Bot: $botScore pts", style = nfDisplay(16, NfColors.Amber))
            }
            InteractiveBoard(
                position = curPos,
                flipped = flipped,
                last = lastMove,
                arrows = emptyList(),
                theme = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard),
                pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
                showCoordinates = settings.showCoordinates,
                highlightLast = settings.highlightLastMove,
                animationSpeed = settings.animationSpeed,
                reducedMotion = settings.reduceMotion,
                autoQueen = settings.autoQueen,
                onMove = { move ->
                    val expected = curPuzzle.moves.getOrNull(step) ?: return@InteractiveBoard
                    val afterUser = curPos.play(move)
                    if (move == expected || afterUser.isCheckmate()) {
                        soundPlayer.play(soundPlayer.eventFor(curPos, move), settings)
                        if (step + 1 >= curPuzzle.moves.size || afterUser.isCheckmate()) {
                            playerScore++
                            index++
                            loadPuzzleAt(batch, index)
                        } else {
                            val reply = curPuzzle.moves[step + 1]
                            pos = afterUser.play(reply)
                            lastMove = reply
                            step += 2
                        }
                    } else {
                        strikes++
                        if (strikes >= 3) {
                            runOver = true
                            scope.launch { repo.recordRushScore(playerScore) }
                        } else {
                            index++
                            loadPuzzleAt(batch, index)
                        }
                    }
                },
            )
        }
    }
}
