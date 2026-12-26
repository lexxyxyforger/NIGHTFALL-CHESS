package com.nightfall.chess.ui.screens.training

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Pgn
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.rating.TimeCategory
import com.nightfall.chess.core.rating.TimeControlPreset
import com.nightfall.chess.core.review.OpeningBook
import com.nightfall.chess.core.review.OpeningEntry
import com.nightfall.chess.core.training.EndgameDrills
import com.nightfall.chess.core.training.OpeningTrap
import com.nightfall.chess.core.training.OpeningTrapCatalog
import com.nightfall.chess.data.local.db.EndgameCompletionEntity
import com.nightfall.chess.data.local.db.GameEntity
import com.nightfall.chess.data.repository.NightfallRepository
import com.nightfall.chess.engine.BotCatalog
import com.nightfall.chess.ui.MatchLaunchConfig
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
fun OpeningExplorerScreen(
    games: List<GameEntity>,
    repo: NightfallRepository,
    onBack: () -> Unit,
    onPracticeOpening: (fen: String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var tab by remember { mutableIntStateOf(0) } // 0 Explorer, 1 Opening Tree, 2 Trap Trainer
    var query by remember { mutableStateOf("") }
    var book by remember { mutableStateOf(OpeningBook.EMPTY) }
    var results by remember { mutableStateOf<List<OpeningEntry>>(emptyList()) }
    var selectedTrap by remember { mutableStateOf<OpeningTrap?>(null) }

    val localOpeningStats = remember(games) {
        games.filter { !it.openingName.isNullOrBlank() }
            .groupBy { it.openingName!! }
            .mapValues { (_, list) ->
                val w = list.count { (it.result == "1-0" && it.playerIsWhite) || (it.result == "0-1" && !it.playerIsWhite) }
                val d = list.count { it.result == "1/2-1/2" }
                Triple(list.size, w, d)
            }
    }

    val openingTreeNodes = remember(games) {
        data class NodeAcc(var count: Int = 0, var wins: Int = 0, var draws: Int = 0)
        val map = LinkedHashMap<String, NodeAcc>()
        for (g in games) {
            val parsed = runCatching { Pgn.parse(g.pgn) }.getOrNull() ?: continue
            if (parsed.moves.isEmpty() || g.startFen != Position.START_FEN) continue
            val prefixSans = parsed.sans().take(4).mapIndexed { i, san -> "${if (i % 2 == 0) "${i / 2 + 1}." else ""}$san" }
            for (len in 1..prefixSans.size) {
                val key = prefixSans.take(len).joinToString(" ")
                val acc = map.getOrPut(key) { NodeAcc() }
                acc.count++
                if ((g.result == "1-0" && g.playerIsWhite) || (g.result == "0-1" && !g.playerIsWhite)) acc.wins++
                else if (g.result == "1/2-1/2") acc.draws++
            }
        }
        map.entries.sortedByDescending { it.value.count }.take(30).map { (line, acc) ->
            Triple(line, acc.count, if (acc.count == 0) 0 else acc.wins * 100 / acc.count)
        }
    }

    LaunchedEffect(Unit) {
        val loaded = repo.getOpeningBook()
        book = loaded
        results = loaded.search("")
    }

    LaunchedEffect(query, book) {
        results = book.search(query, limit = 100)
    }

    val activeTrap = selectedTrap
    if (activeTrap != null) {
        TrapTrainerDetail(trap = activeTrap, onBack = { selectedTrap = null }, onAnalyze = onPracticeOpening)
        return
    }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Opening Explorer",
            subtitle = "7,981 ECO Lines · Repertoire Tree · Trap Trainer",
            onBack = onBack,
        )

        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            NightfallPill("ECO", tab == 0, { tab = 0 }, Modifier.weight(1f))
            NightfallPill("Tree", tab == 1, { tab = 1 }, Modifier.weight(1f))
            NightfallPill("Traps", tab == 2, { tab = 2 }, Modifier.weight(1f))
            NightfallPill("Repertoire", tab == 3, { tab = 3 }, Modifier.weight(1f))
        }

        if (tab == 0) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search ECO or Opening Name (e.g. Sicilian, C50, Caro-Kann)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(results, key = { it.bookKey + it.eco }) { entry ->
                    val localStat = localOpeningStats[entry.name]
                    NightfallCard(
                        onClick = {
                            scope.launch { repo.markOpeningStudied() }
                            val fullFen = "${entry.bookKey} - 0 1"
                            val validFen = Position.validateFen(fullFen).getOrNull()?.fen() ?: Position.START_FEN
                            onPracticeOpening(validFen)
                        },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(NfColors.ElectricPurple.copy(alpha = 0.2f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Text(entry.eco, style = nfDisplay(13, NfColors.ElectricPurple))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(entry.name, style = nfDisplay(14))
                                if (localStat != null) {
                                    Text(
                                        "Your Local Record: ${localStat.first}g · ${localStat.second}W ${localStat.third}D",
                                        style = nfBody(11, FontWeight.Bold, NfColors.Emerald),
                                    )
                                } else {
                                    Text("Tap to train in Analysis Board", style = nfBody(11, color = NfColors.TextSecondary))
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        } else if (tab == 1) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (openingTreeNodes.isEmpty()) {
                    item {
                        NightfallCard {
                            Text("Personal Opening Tree", style = nfDisplay(16))
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Play or import standard chess games to populate frequency and win-rate branches for your opening moves.",
                                style = nfBody(13, color = NfColors.TextSecondary),
                            )
                        }
                    }
                } else {
                    items(openingTreeNodes, key = { it.first }) { (line, count, winPct) ->
                        NightfallCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(line, style = nfDisplay(14))
                                    Text("$count games recorded", style = nfBody(11, color = NfColors.TextSecondary))
                                }
                                Text("$winPct% Win", style = nfDisplay(14, if (winPct >= 50) NfColors.Emerald else NfColors.Amber))
                            }
                        }
                    }
                }
            }
        } else if (tab == 2) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(OpeningTrapCatalog.traps, key = { it.id }) { trap ->
                    NightfallCard(onClick = { selectedTrap = trap }) {
                        Text("${trap.name} (${trap.eco})", style = nfDisplay(15))
                        Text(trap.opening, style = nfBody(12, FontWeight.Bold, NfColors.ElectricPurple))
                        Spacer(Modifier.height(4.dp))
                        Text(trap.explanation, style = nfBody(12, color = NfColors.TextSecondary))
                    }
                }
            }
        } else {
            val savedLines by repo.observeRepertoire().collectAsState(initial = emptyList())
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (savedLines.isEmpty()) {
                    item {
                        NightfallCard {
                            Text("Custom Opening Repertoire", style = nfDisplay(16))
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Save custom White or Black lines directly from the Analysis Board using 'Save Repertoire' to drill them offline.",
                                style = nfBody(13, color = NfColors.TextSecondary),
                            )
                        }
                    }
                } else {
                    items(savedLines, key = { it.id }) { line ->
                        NightfallCard(highlighted = true) {
                            Text("${line.title} (${if (line.sideIsWhite) "White" else "Black"})", style = nfDisplay(14))
                            if (line.eco.isNotBlank()) {
                                Text("ECO ${line.eco}", style = nfBody(11, FontWeight.Bold, NfColors.ElectricPurple))
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                NightfallPrimaryButton(
                                    text = "Practice Line",
                                    onClick = { onPracticeOpening(line.fen) },
                                    modifier = Modifier.weight(1.3f),
                                    height = 40.dp,
                                )
                                NightfallSecondaryButton(
                                    text = "Delete",
                                    onClick = { scope.launch { repo.deleteRepertoireLine(line.id) } },
                                    modifier = Modifier.weight(0.7f),
                                    height = 40.dp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrapTrainerDetail(
    trap: OpeningTrap,
    onBack: () -> Unit,
    onAnalyze: (String) -> Unit,
) {
    val trapMoves = remember(trap.id) { trap.keyMoves() }
    val initPos = remember(trap.id) { Position.fromFen(trap.fen) }
    var pos by remember(trap.id) { mutableStateOf(initPos) }
    var step by remember(trap.id) { mutableIntStateOf(0) }
    var lastMove by remember(trap.id) { mutableStateOf<Move?>(null) }
    var feedback by remember(trap.id) { mutableStateOf(trap.hint) }
    val done = step >= trapMoves.size

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(title = trap.name, subtitle = "${trap.opening} · ECO ${trap.eco}", onBack = onBack)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            InteractiveBoard(
                position = pos,
                flipped = !initPos.white,
                last = lastMove,
                arrows = emptyList(),
                theme = BoardThemes.boards[0],
                pieceSet = BoardThemes.pieces[0],
                enabled = !done,
                onMove = { played ->
                    val expected = trapMoves.getOrNull(step) ?: return@InteractiveBoard
                    if (played == expected) {
                        var nextPos = pos.play(played)
                        var nextStep = step + 1
                        var nextLast = played
                        val reply = trapMoves.getOrNull(nextStep)
                        if (reply != null) {
                            nextPos = nextPos.play(reply)
                            nextStep++
                            nextLast = reply
                        }
                        pos = nextPos
                        step = nextStep
                        lastMove = nextLast
                        feedback = if (nextStep >= trapMoves.size) "Trap mastered! ${trap.explanation}" else "Correct! Find the follow-up!"
                    } else {
                        feedback = "Not the trap line. Hint: ${trap.hint}"
                    }
                },
            )
            NightfallCard(highlighted = done) {
                Text(feedback, style = nfBody(13, FontWeight.Bold, if (done) NfColors.Emerald else NfColors.Lavender))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NightfallSecondaryButton("Reset", { pos = initPos; step = 0; lastMove = null; feedback = trap.hint }, Modifier.weight(1f))
                NightfallPrimaryButton("Analyze Position", { onAnalyze(trap.fen) }, Modifier.weight(1f), height = 46.dp)
            }
        }
    }
}

@Composable
fun EndgameTrainerScreen(
    completions: List<EndgameCompletionEntity>,
    onBack: () -> Unit,
    onLaunchDrill: (MatchLaunchConfig) -> Unit,
) {
    val completedIds = remember(completions) { completions.map { it.drillId }.toSet() }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Endgame Trainer",
            subtitle = "${completedIds.size} / ${EndgameDrills.drills.size} Mastered vs Stockfish",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(EndgameDrills.drills, key = { it.id }) { drill ->
                val done = drill.id in completedIds
                NightfallCard(highlighted = done) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(drill.title, style = nfDisplay(16))
                        Text(
                            if (done) "Completed ✓" else drill.difficulty,
                            style = nfBody(12, FontWeight.Bold, if (done) NfColors.Emerald else NfColors.Lavender),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("${drill.category} · ${if (drill.playerIsWhite) "Play as White" else "Play as Black"}", style = nfBody(12, color = NfColors.Cyan))
                    Spacer(Modifier.height(6.dp))
                    Text(drill.objective, style = nfBody(13))
                    Spacer(Modifier.height(6.dp))
                    Text("Coach Tip: ${drill.coachTip}", style = nfBody(12, color = NfColors.TextSecondary))
                    Spacer(Modifier.height(12.dp))
                    NightfallPrimaryButton(
                        text = if (done) "Replay Drill" else "Start Drill vs Stockfish",
                        onClick = {
                            onLaunchDrill(
                                MatchLaunchConfig(
                                    isTwoPlayer = false,
                                    bot = BotCatalog.bots[23], // Eclipse 2320
                                    playerIsWhite = drill.playerIsWhite,
                                    timePreset =
                                        TimeControlPreset(
                                            id = "classical_30_0",
                                            label = "30+0",
                                            baseSeconds = 1800,
                                            incrementSeconds = 0,
                                            category = TimeCategory.CLASSICAL,
                                        ),
                                    rated = false,
                                    customStartFen = drill.fen,
                                    endgameDrillId = drill.id,
                                ),
                            )
                        },
                        height = 44.dp,
                    )
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}
