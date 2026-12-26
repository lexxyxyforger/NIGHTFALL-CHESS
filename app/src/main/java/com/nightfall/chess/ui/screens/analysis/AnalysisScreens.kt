package com.nightfall.chess.ui.screens.analysis

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.chess.Game
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Pgn
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.review.CoachPersonaCatalog
import com.nightfall.chess.core.review.Explain
import com.nightfall.chess.core.review.Label
import com.nightfall.chess.core.review.OpeningBook
import com.nightfall.chess.core.review.Phase
import com.nightfall.chess.core.review.PositionEval
import com.nightfall.chess.core.review.Review
import com.nightfall.chess.core.review.nextKeyMove
import com.nightfall.chess.data.local.db.GameEntity
import com.nightfall.chess.data.local.prefs.BoardOrientation
import com.nightfall.chess.data.local.prefs.UserSettings
import com.nightfall.chess.data.repository.NightfallRepository
import com.nightfall.chess.engine.StockfishEngineManager
import com.nightfall.chess.ui.audio.SoundPlayer
import com.nightfall.chess.ui.board.EvalBarHorizontal
import com.nightfall.chess.ui.board.EvalGraph
import com.nightfall.chess.ui.board.FenEditorDialog
import com.nightfall.chess.ui.board.InteractiveBoard
import com.nightfall.chess.ui.board.evalText
import com.nightfall.chess.ui.theme.BoardThemes
import com.nightfall.chess.ui.theme.MoveClassificationBadge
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
fun AnalysisDashboardScreen(
    initialFen: String?,
    settings: UserSettings,
    repo: NightfallRepository,
    stockfish: StockfishEngineManager,
    soundPlayer: SoundPlayer,
    onBack: (() -> Unit)? = null,
    onNotify: (String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    var startFen by remember(initialFen) { mutableStateOf(initialFen ?: Position.START_FEN) }
    var positions by remember(startFen) { mutableStateOf(listOf(Position.fromFen(startFen))) }
    var moves by remember(startFen) { mutableStateOf(listOf<Move>()) }
    var cursor by remember(startFen) { mutableIntStateOf(0) }
    // Side-line variation support: keeps main line intact while exploring alternative branches
    var variationActive by remember(startFen) { mutableStateOf(false) }
    var mainLineBackup by remember(startFen) { mutableStateOf<Pair<List<Position>, List<Move>>?>(null) }
    val annotations = remember(startFen) { mutableStateMapOf<Int, String>() }

    var flipped by remember { mutableStateOf(false) }
    var engineEnabled by remember(settings.engineEnabled) { mutableStateOf(settings.engineEnabled) }
    var liveEval by remember { mutableStateOf<PositionEval?>(null) }
    var searchMs by remember { mutableLongStateOf(0L) }
    var showFenEditor by remember { mutableStateOf(false) }
    var openingName by remember { mutableStateOf<String?>(null) }
    var book by remember { mutableStateOf(OpeningBook.EMPTY) }
    var annotateMode by remember { mutableStateOf(false) }
    var circleMode by remember { mutableStateOf(false) }
    var annotateFrom by remember { mutableStateOf<Int?>(null) }
    var userArrows by remember { mutableStateOf(listOf<Pair<Move, Color>>()) }
    var userCircles by remember { mutableStateOf(listOf<Pair<Int, Color>>()) }
    var arrowPaletteIdx by remember { mutableIntStateOf(0) }
    val arrowPalette = listOf(NfColors.ElectricPurple, NfColors.Emerald, NfColors.Amber, NfColors.Crimson)

    val currentPos = positions[cursor]
    val fen = currentPos.fen()

    LaunchedEffect(Unit) { book = repo.getOpeningBook() }
    LaunchedEffect(fen, book) { openingName = book.lookup(currentPos)?.let { "${it.first} · ${it.second}" } }

    LaunchedEffect(fen, engineEnabled, settings.stockfishDepth, settings.multiPvLines, settings.stockfishTimeMs) {
        if (!engineEnabled || !stockfish.isAvailable() || currentPos.isCheckmate() || currentPos.isStalemate()) {
            liveEval = null
            return@LaunchedEffect
        }
        val t0 = System.currentTimeMillis()
        runCatching {
            stockfish.streamAnalysis(
                fen = fen,
                depth = settings.stockfishDepth,
                lines = settings.multiPvLines,
                threads = settings.stockfishThreads,
                hashMb = settings.stockfishHashMb,
                movetimeMs = settings.stockfishTimeMs,
            ).collect { ev ->
                liveEval = ev
                searchMs = System.currentTimeMillis() - t0
            }
        }
    }

    val bestArrows =
        if (engineEnabled && settings.showEngineArrows) {
            liveEval?.lines?.firstOrNull()?.move?.let { uci ->
                runCatching { Move.fromUci(uci) }.getOrNull()?.takeIf { currentPos.legalMoves().contains(it) }?.let { listOf(it) }
            } ?: emptyList()
        } else {
            emptyList()
        }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = if (variationActive) "Analysis (Variation)" else "Analysis Board",
            subtitle = openingName ?: "Multi-PV Stockfish 17.1 Explorer",
            onBack = onBack,
        )

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (settings.evalBarEnabled) {
                EvalBarHorizontal(liveEval?.lines?.firstOrNull(), flipped)
            }

            InteractiveBoard(
                position = currentPos,
                flipped = flipped,
                last = if (cursor > 0) moves[cursor - 1] else null,
                arrows = bestArrows,
                annotationArrows = userArrows,
                annotationCircles = userCircles,
                theme = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard),
                pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
                enabled = !annotateMode && !circleMode,
                marks = annotateFrom?.let { mapOf(it to arrowPalette[arrowPaletteIdx].copy(alpha = 0.45f)) } ?: emptyMap(),
                allowPreMove = annotateMode || circleMode,
                preMoveIsWhite = true,
                onSetPreMove = { spec ->
                    if (spec != null) {
                        val col = arrowPalette[arrowPaletteIdx]
                        if (circleMode) {
                            val sqIdx = spec.to
                            val ex = userCircles.indexOfFirst { it.first == sqIdx }
                            userCircles = if (ex >= 0) userCircles.toMutableList().apply { removeAt(ex) } else userCircles + (sqIdx to col)
                        } else {
                            val arrowMove = Move(spec.from, spec.to)
                            val existingIdx = userArrows.indexOfFirst { it.first.from == spec.from && it.first.to == spec.to }
                            userArrows =
                                if (existingIdx >= 0) userArrows.toMutableList().apply { removeAt(existingIdx) }
                                else userArrows + (arrowMove to col)
                        }
                    }
                    annotateFrom = null
                },
                showCoordinates = settings.showCoordinates,
                highlightLast = settings.highlightLastMove,
                animationSpeed = settings.animationSpeed,
                reducedMotion = settings.reduceMotion,
                dragAndDropEnabled = settings.dragAndDrop,
                tapToMoveEnabled = settings.tapToMove,
                legalHintsEnabled = settings.showLegalHints,
                autoQueen = settings.autoQueen,
                onMove = { m ->
                    userArrows = emptyList()
                    userCircles = emptyList()
                    soundPlayer.play(soundPlayer.eventFor(currentPos, m), settings)
                    if (cursor < positions.lastIndex && !variationActive) {
                        mainLineBackup = positions to moves
                        variationActive = true
                    }
                    val trimmedPos = positions.take(cursor + 1) + currentPos.play(m)
                    val trimmedMoves = moves.take(cursor) + m
                    positions = trimmedPos
                    moves = trimmedMoves
                    cursor = trimmedPos.lastIndex
                },
            )

            // User Annotation Arrow & Circle Controls
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                NightfallPill(if (annotateMode) "Arrow ON" else "Draw Arrows", annotateMode, { annotateMode = !annotateMode; if (annotateMode) circleMode = false })
                NightfallPill(if (circleMode) "Circle ON" else "Circle Sq", circleMode, { circleMode = !circleMode; if (circleMode) annotateMode = false })
                if (annotateMode || circleMode) {
                    listOf("Violet", "Green", "Amber", "Red").forEachIndexed { idx, lbl ->
                        NightfallPill(lbl, arrowPaletteIdx == idx, { arrowPaletteIdx = idx })
                    }
                }
                if (userArrows.isNotEmpty() || userCircles.isNotEmpty()) {
                    NightfallPill("Clear (${userArrows.size + userCircles.size})", false, { userArrows = emptyList(); userCircles = emptyList() })
                }
            }

            // Move Annotation Strip + Return to Mainline
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                for (sym in listOf("!!", "!", "!?", "?!", "?")) {
                    val active = cursor > 0 && annotations[cursor - 1] == sym
                    NightfallPill(sym, active, {
                        if (cursor > 0) {
                            if (active) annotations.remove(cursor - 1) else annotations[cursor - 1] = sym
                        }
                    })
                }
                Spacer(Modifier.weight(1f))
                if (variationActive && mainLineBackup != null) {
                    NightfallPill("Mainline", true, {
                        val (mp, mm) = mainLineBackup!!
                        positions = mp
                        moves = mm
                        cursor = cursor.coerceAtMost(mp.lastIndex)
                        variationActive = false
                        mainLineBackup = null
                    })
                }
            }

            // Multi-PV Lines
            NightfallCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (!stockfish.isAvailable()) "Engine Unavailable (non-arm64)"
                        else if (engineEnabled) "Depth ${liveEval?.depth ?: "…"} · ${searchMs}ms"
                        else "Engine Paused",
                        style = nfDisplay(14),
                    )
                    NightfallPill(if (engineEnabled) "Engine ON" else "Engine OFF", engineEnabled, { engineEnabled = !engineEnabled })
                }
                Spacer(Modifier.height(8.dp))
                val lines = liveEval?.lines.orEmpty()
                if (lines.isEmpty()) {
                    Text(
                        if (currentPos.isCheckmate()) "Checkmate"
                        else if (currentPos.isStalemate()) "Stalemate"
                        else if (engineEnabled) "Calculating top lines…"
                        else "Enable engine to evaluate position.",
                        style = nfBody(12, color = NfColors.TextSecondary),
                    )
                } else {
                    for ((idx, line) in lines.withIndex()) {
                        val pvText = remember(fen, line.pv) { formatPvSan(currentPos, line.pv.take(6)) }
                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                evalText(line),
                                style = nfDisplay(13, if (idx == 0) NfColors.ElectricPurple else NfColors.TextSecondary),
                                modifier = Modifier.width(56.dp),
                            )
                            Text(pvText, style = nfBody(12, color = NfColors.TextPrimary), maxLines = 1)
                        }
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val repoScope = rememberCoroutineScope()
                NightfallSecondaryButton("FEN Editor", { showFenEditor = true }, Modifier.weight(1f))
                NightfallSecondaryButton(
                    "Save Repertoire",
                    {
                        if (moves.isNotEmpty()) {
                            repoScope.launch {
                                val title = openingName ?: "Analysis Line (${moves.size} ply)"
                                val ecoCode = openingName?.substringBefore("·")?.trim().orEmpty()
                                val ok = repo.saveRepertoireLine(title, !flipped, ecoCode, moves.map { it.uci }, startFen)
                                onNotify(if (ok) "Saved to Opening Repertoire" else "Could not validate line")
                            }
                        } else {
                            onNotify("Play moves on board before saving line")
                        }
                    },
                    Modifier.weight(1f),
                )
                NightfallSecondaryButton(
                    "Copy PGN",
                    {
                        val g = Game(mapOf("Event" to "Nightfall Analysis", "Result" to "*"), startFen, moves)
                        clipboard.setText(AnnotatedString(g.toPgn()))
                        onNotify("PGN copied to clipboard")
                    },
                    Modifier.weight(1f),
                )
            }
        }

        Row(
            Modifier.fillMaxWidth().background(NfColors.Charcoal).padding(10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            NightfallPill("Flip", false, { flipped = !flipped })
            NightfallPill("Undo", false, { if (cursor > 0) cursor-- })
            NightfallPill("Redo", false, { if (cursor < positions.lastIndex) cursor++ })
            NightfallPill("Reset", false, {
                startFen = Position.START_FEN
                positions = listOf(Position.start())
                moves = emptyList()
                cursor = 0
                variationActive = false
                mainLineBackup = null
                annotations.clear()
            })
        }
    }

    if (showFenEditor) {
        FenEditorDialog(
            initialPosition = currentPos,
            boardTheme = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard),
            pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
            onDismiss = { showFenEditor = false },
            onApply = { newPos ->
                showFenEditor = false
                startFen = newPos.fen()
                positions = listOf(newPos)
                moves = emptyList()
                cursor = 0
                variationActive = false
                mainLineBackup = null
            },
        )
    }
}

private fun formatPvSan(start: Position, ucis: List<String>): String {
    val sb = StringBuilder()
    var p = start
    for (u in ucis) {
        val m = runCatching { Move.fromUci(u) }.getOrNull() ?: break
        if (!p.legalMoves().contains(m)) break
        if (p.white) sb.append(p.fullmove).append(". ") else if (sb.isEmpty()) sb.append(p.fullmove).append("... ")
        sb.append(p.san(m)).append(' ')
        p = p.play(m)
    }
    return sb.toString().trim()
}

@Composable
fun GameReviewScreen(
    gameId: String,
    settings: UserSettings,
    repo: NightfallRepository,
    stockfish: StockfishEngineManager,
    soundPlayer: SoundPlayer,
    onBack: () -> Unit,
) {
    var entity by remember(gameId) { mutableStateOf<GameEntity?>(null) }
    var cachedAnalysis by remember(gameId) { mutableStateOf<com.nightfall.chess.data.local.db.GameAnalysisEntity?>(null) }
    var review by remember(gameId) { mutableStateOf<Review?>(null) }
    var analysing by remember { mutableStateOf(false) }
    var cancelRequested by remember { mutableStateOf(false) }
    var progressDone by remember { mutableIntStateOf(0) }
    var progressTotal by remember { mutableIntStateOf(1) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var tab by remember { mutableIntStateOf(0) } // 0 Summary, 1 Move-by-Move
    var ply by remember { mutableIntStateOf(0) }
    var showBest by remember { mutableStateOf(false) }
    var retryMode by remember { mutableStateOf(false) }
    var retryFeedback by remember { mutableStateOf<String?>(null) }
    var flipped by remember { mutableStateOf(false) }
    var autoPlaying by remember { mutableStateOf(false) }

    LaunchedEffect(autoPlaying, ply, review) {
        val r = review ?: return@LaunchedEffect
        if (!autoPlaying) return@LaunchedEffect
        if (ply >= r.moves.lastIndex) {
            autoPlaying = false
            return@LaunchedEffect
        }
        kotlinx.coroutines.delay(950)
        if (autoPlaying && ply < r.moves.lastIndex) ply++
    }

    suspend fun runAnalysis(gEntity: GameEntity) {
        if (!stockfish.isAvailable()) {
            errorMsg = "Stockfish arm64 binary not available on this device ABI."
            return
        }
        analysing = true
        cancelRequested = false
        errorMsg = null
        val game = Pgn.parse(gEntity.pgn)
        val positions = game.positions()
        progressTotal = positions.size
        progressDone = 0
        val evals = ArrayList<PositionEval>(positions.size)
        for (pos in positions) {
            if (cancelRequested) {
                stockfish.stopCurrent()
                analysing = false
                errorMsg = "Analysis cancelled by user."
                return
            }
            if (pos.isCheckmate() || pos.isStalemate()) {
                evals.add(PositionEval(emptyList(), 0))
            } else {
                evals.add(
                    stockfish.analyseOnce(
                        fen = pos.fen(),
                        depth = settings.reviewAnalysisDepth.coerceIn(8, 18),
                        lines = settings.multiPvLines.coerceIn(1, 5),
                        threads = settings.stockfishThreads,
                        hashMb = settings.stockfishHashMb,
                        movetimeMs = settings.stockfishTimeMs,
                    ),
                )
            }
            progressDone++
        }
        if (cancelRequested) {
            analysing = false
            errorMsg = "Analysis cancelled by user."
            return
        }
        review = repo.saveGameReview(gEntity.id, evals, settings.reviewAnalysisDepth.coerceIn(8, 18))
        cachedAnalysis = repo.getCachedGameAnalysis(gEntity.id)
        analysing = false
    }

    LaunchedEffect(gameId) {
        val loaded = repo.db.gameDao().getGame(gameId)
        entity = loaded
        if (loaded != null) {
            flipped =
                when (settings.boardOrientation) {
                    BoardOrientation.WHITE -> false
                    BoardOrientation.BLACK -> true
                    BoardOrientation.AUTO -> !loaded.playerIsWhite
                }
            cachedAnalysis = repo.getCachedGameAnalysis(loaded.id)
            val existing = repo.loadReview(loaded)
            if (existing != null) review = existing else runAnalysis(loaded)
        }
    }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Game Review",
            subtitle = entity?.let { "${it.whiteName} vs ${it.blackName}" } ?: "Loading…",
            onBack = onBack,
        )

        if (analysing) {
            Column(
                Modifier.fillMaxSize().padding(28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator(color = NfColors.ElectricPurple)
                Spacer(Modifier.height(16.dp))
                Text("Analyzing with Stockfish 17.1…", style = nfDisplay(18))
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progressDone.toFloat() / progressTotal.coerceAtLeast(1) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = NfColors.ElectricPurple,
                    trackColor = NfColors.SurfaceHigh,
                )
                Spacer(Modifier.height(8.dp))
                Text("Position $progressDone / $progressTotal", style = nfBody(13, color = NfColors.Lavender))
                Spacer(Modifier.height(16.dp))
                NightfallSecondaryButton(
                    text = "Cancel Analysis",
                    onClick = {
                        cancelRequested = true
                        stockfish.stopCurrent()
                        onBack()
                    },
                    modifier = Modifier.width(160.dp),
                )
            }
            return@Column
        }

        val curReview = review
        val curEntity = entity
        if (errorMsg != null) {
            Column(Modifier.padding(20.dp)) {
                NightfallCard {
                    Text("Analysis Unavailable", style = nfDisplay(17, NfColors.Crimson))
                    Spacer(Modifier.height(6.dp))
                    Text(errorMsg!!, style = nfBody(13, color = NfColors.TextSecondary))
                }
            }
            return@Column
        }

        if (curReview == null || curEntity == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = NfColors.ElectricPurple)
            }
            return@Column
        }

        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NightfallPill("Summary", tab == 0, { tab = 0; retryMode = false }, Modifier.weight(1f))
            NightfallPill("Move Review", tab == 1, { tab = 1 }, Modifier.weight(1f))
        }

        if (tab == 0) {
            val marks = curReview.moves.filter { !it.label.good || it.label in setOf(Label.Brilliant, Label.Great, Label.Tricky) }
                .map { it.ply to it.label }
            val highlights = curReview.highlights(curEntity.playerIsWhite)

            LazyColumn(
                Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    NightfallCard(highlighted = true) {
                        Text(Explain.summary(curReview, curEntity.playerIsWhite), style = nfDisplay(15))
                        if (settings.showOpeningInfo) {
                            curReview.opening?.let {
                                Spacer(Modifier.height(4.dp))
                                Text("${curReview.eco ?: ""} · $it", style = nfBody(12, color = NfColors.ElectricPurple))
                            }
                        }
                        cachedAnalysis?.let { ca ->
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Cached Review · ${ca.engineVersion} (Depth ${ca.depth})",
                                style = nfBody(11, color = NfColors.Lavender),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        val reviewClipboard = LocalClipboardManager.current
                        NightfallSecondaryButton(
                            text = "Copy Game PGN",
                            onClick = { reviewClipboard.setText(AnnotatedString(curEntity.pgn)) },
                            modifier = Modifier.fillMaxWidth(),
                            height = 40.dp,
                        )
                    }
                }
                if (settings.showEvalGraph) {
                    item {
                        EvalGraph(
                            evals = curReview.evals,
                            keyMarks = marks,
                            selectedPly = null,
                            onSelectPly = { idx ->
                                ply = (idx - 1).coerceIn(0, curReview.moves.lastIndex)
                                tab = 1
                            },
                        )
                    }
                }
                if (settings.showAccuracyScore) {
                    item {
                        NightfallCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(curReview.game.white, style = nfDisplay(14))
                                    Text("${String.format("%.1f", curReview.accuracyWhite)}% Accuracy", style = nfDisplay(19))
                                    Text("Est. Perf ${curReview.rating(true)}", style = nfBody(12, color = NfColors.Lavender))
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(curReview.game.black, style = nfDisplay(14))
                                    Text("${String.format("%.1f", curReview.accuracyBlack)}% Accuracy", style = nfDisplay(19))
                                    Text("Est. Perf ${curReview.rating(false)}", style = nfBody(12, color = NfColors.Lavender))
                                }
                            }
                        }
                    }
                }
                if (highlights.isNotEmpty()) {
                    item {
                        NightfallCard {
                            Text("Critical Moments", style = nfDisplay(15))
                            Spacer(Modifier.height(6.dp))
                            for (h in highlights) {
                                val mr = curReview.moves[h.ply]
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            ply = h.ply
                                            tab = 1
                                        }
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("${h.title}: ${mr.san}", style = nfBody(13, FontWeight.Bold))
                                    Text(h.label.title, style = nfBody(12, FontWeight.Bold, Color(h.label.color)))
                                }
                            }
                        }
                    }
                }
                if (settings.showMoveClassifications) {
                    item {
                        NightfallCard {
                            Text("Move Classifications", style = nfDisplay(15))
                            Spacer(Modifier.height(8.dp))
                            for (l in Label.entries) {
                                if (l == Label.Mistake && !settings.highlightMistakes) continue
                                if (l == Label.Blunder && !settings.highlightBlunders) continue
                                if (l == Label.Brilliant && !settings.highlightBrilliants) continue
                                val w = curReview.count(true, l)
                                val b = curReview.count(false, l)
                                if (w == 0 && b == 0) continue
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val first = curReview.moves.firstOrNull { it.label == l }?.ply
                                            if (first != null) {
                                                ply = first
                                                tab = 1
                                            }
                                        }
                                        .padding(vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(w.toString(), style = nfDisplay(14, Color(l.color)), modifier = Modifier.width(36.dp))
                                    MoveClassificationBadge(label = l, showText = true, modifier = Modifier.weight(1f))
                                    Spacer(Modifier.width(8.dp))
                                    Text(b.toString(), style = nfDisplay(14, Color(l.color)))
                                }
                            }
                        }
                    }
                }
                item {
                    val phases = curReview.phases(curEntity.playerIsWhite)
                    NightfallCard {
                        Text("Phase Breakdown", style = nfDisplay(15))
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            for (ph in Phase.entries) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(phases[ph]?.let { "${it.toInt()}%" } ?: "-", style = nfDisplay(15, NfColors.ElectricPurple))
                                    Text(ph.title, style = nfBody(11, color = NfColors.TextSecondary))
                                }
                            }
                        }
                    }
                }
                item {
                    NightfallPrimaryButton("Open Move-by-Move Review", onClick = { tab = 1 })
                    Spacer(Modifier.height(16.dp))
                }
            }
        } else {
            val positions = remember(curReview) { curReview.game.positions() }
            val spent = remember(curReview) { curReview.game.spent() }
            val mr = curReview.moves.getOrNull(ply)
            val bestMove = mr?.bestUci?.let { runCatching { Move.fromUci(it) }.getOrNull() }?.takeIf { positions[ply].legalMoves().contains(it) }
            val pvContinuationMoves = remember(curReview, ply) {
                val out = ArrayList<Move>()
                var p = positions[ply]
                for (uci in mr?.bestPv.orEmpty().take(6)) {
                    val m = runCatching { Move.fromUci(uci) }.getOrNull() ?: break
                    if (!p.legalMoves().contains(m)) break
                    out.add(m)
                    p = p.play(m)
                }
                out
            }
            var pvStep by remember(ply) { mutableIntStateOf(0) }
            val showingPv = pvStep > 0 && pvContinuationMoves.isNotEmpty()
            val pvPositions = remember(positions, ply, pvContinuationMoves) {
                val list = ArrayList<Position>(pvContinuationMoves.size + 1)
                var p = positions[ply]
                list.add(p)
                for (m in pvContinuationMoves) {
                    p = p.play(m)
                    list.add(p)
                }
                list
            }
            val showingBest = showBest && mr != null && bestMove != null && mr.label != Label.Best
            val boardPos =
                when {
                    mr == null -> positions[0]
                    showingPv -> pvPositions[pvStep.coerceIn(0, pvPositions.lastIndex)]
                    retryMode -> positions[ply]
                    showingBest -> positions[ply].play(bestMove!!)
                    else -> positions[ply + 1]
                }
            val boardMove =
                when {
                    showingPv -> pvContinuationMoves.getOrNull(pvStep - 1)
                    retryMode -> null
                    showingBest -> bestMove
                    else -> curReview.game.moves.getOrNull(ply)
                }
            val arrowMoves = if (!showingPv && !retryMode && !showingBest && settings.showEngineArrows && bestMove != null && mr?.label != Label.Best) listOf(bestMove) else emptyList()

            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (settings.evalBarEnabled) {
                    EvalBarHorizontal(mr?.evalAfter, flipped)
                }

                InteractiveBoard(
                    position = boardPos,
                    flipped = flipped,
                    last = boardMove,
                    arrows = arrowMoves,
                    theme = BoardThemes.boardById(settings.boardThemeId, settings.colorblindBoard),
                    pieceSet = BoardThemes.pieceSetById(settings.pieceSetId),
                    enabled = retryMode,
                    showCoordinates = settings.showCoordinates,
                    highlightLast = settings.highlightLastMove,
                    animationSpeed = if (settings.reviewAnimationEnabled) settings.animationSpeed else 0,
                    reducedMotion = settings.reduceMotion || !settings.reviewAnimationEnabled,
                    label = if (retryMode || !settings.showMoveClassifications) null else if (showingBest) Label.Best else mr?.label,
                    showLabels = settings.showBoardLabels && settings.showMoveClassifications,
                    onMove = { candidate ->
                        if (retryMode && bestMove != null) {
                            if (candidate == bestMove) {
                                retryFeedback = "Exact best move (${mr?.bestSan ?: bestMove.uci})!"
                                retryMode = false
                                showBest = true
                            } else {
                                retryFeedback = "Not quite: try finding ${if (positions[ply].white) "White" else "Black"}'s strongest move."
                            }
                        }
                    },
                )

                if (mr != null) {
                    var selectedCoachId by remember(settings.selectedCoachId) { mutableStateOf(settings.selectedCoachId) }
                    val words = Explain.move(curReview, ply, mr.white == curEntity.playerIsWhite, spent.getOrNull(ply))
                    val coachNotes = remember(curReview, ply, selectedCoachId) {
                        Explain.coachAdviceForPersona(curReview, ply, selectedCoachId)
                    }
                    NightfallCard(highlighted = true) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MoveClassificationBadge(label = mr.label, showText = false)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(words.headline, style = nfDisplay(15))
                                Text(retryFeedback ?: words.line, style = nfBody(12, color = NfColors.TextSecondary))
                            }
                        }
                        if (!retryMode && settings.coachEnabled && coachNotes.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                for (cp in CoachPersonaCatalog.all) {
                                    NightfallPill("${cp.glyph} ${cp.name}", selectedCoachId == cp.id, { selectedCoachId = cp.id })
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            for (note in coachNotes) {
                                Text("• $note", style = nfBody(11, color = NfColors.Lavender))
                            }
                        }
                        if (bestMove != null && mr.label != Label.Best) {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                NightfallSecondaryButton(
                                    text = if (showBest) "Played (${mr.san})" else "Best (${mr.bestSan ?: bestMove.uci})",
                                    onClick = { pvStep = 0; retryMode = false; retryFeedback = null; showBest = !showBest },
                                    modifier = Modifier.weight(1f),
                                )
                                NightfallSecondaryButton(
                                    text = if (retryMode) "Cancel Retry" else "Retry Move",
                                    onClick = {
                                        pvStep = 0
                                        showBest = false
                                        retryMode = !retryMode
                                        retryFeedback = if (retryMode) "Find the engine's best move on the board." else null
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        if (pvContinuationMoves.isNotEmpty() && !retryMode) {
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    if (showingPv) "Best Follow-up $pvStep/${pvContinuationMoves.size}" else "Show Follow-up (${pvContinuationMoves.size} ply)",
                                    style = nfBody(11, FontWeight.Bold, NfColors.Cyan),
                                    modifier = Modifier.weight(1f),
                                )
                                NightfallPill("◀", false, { if (pvStep > 0) pvStep-- })
                                NightfallPill("▶", showingPv, {
                                    if (pvStep < pvContinuationMoves.size) pvStep++ else pvStep = 0
                                })
                                if (showingPv) {
                                    NightfallPill("Reset", false, { pvStep = 0 })
                                }
                            }
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(curReview.moves) { idx, item ->
                        val selected = idx == ply
                        Text(
                            text = "${if (item.white) "${idx / 2 + 1}." else ""}${item.san}",
                            style = nfBody(12, if (selected) FontWeight.Bold else FontWeight.Normal, if (selected) Color.White else NfColors.TextSecondary),
                            modifier =
                                Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) NfColors.ElectricPurple else NfColors.Surface)
                                    .clickable {
                                        showBest = false
                                        retryMode = false
                                        retryFeedback = null
                                        ply = idx
                                        soundPlayer.play(soundPlayer.eventFor(positions[idx], curReview.game.moves[idx]), settings)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth().background(NfColors.Charcoal).horizontalScroll(rememberScrollState()).padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                NightfallPill("Flip", false, { flipped = !flipped })
                NightfallPill("Prev", false, { autoPlaying = false; if (ply > 0) { showBest = false; retryMode = false; retryFeedback = null; ply-- } })
                NightfallPill(if (autoPlaying) "⏸ Pause" else "▶ Replay", autoPlaying, {
                    showBest = false
                    retryMode = false
                    retryFeedback = null
                    autoPlaying = !autoPlaying
                })
                NightfallPill("Key", false, {
                    autoPlaying = false
                    showBest = false
                    retryMode = false
                    retryFeedback = null
                    ply = nextKeyMove(curReview.moves, ply)
                })
                NightfallPill("Next", false, { autoPlaying = false; if (ply < curReview.moves.lastIndex) { showBest = false; retryMode = false; retryFeedback = null; ply++ } })
            }
        }
    }
}
