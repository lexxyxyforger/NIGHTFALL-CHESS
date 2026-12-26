package com.nightfall.chess.ui.board

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nightfall.chess.core.chess.ChessVariant
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Piece
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.chess.PreMoveSpec
import com.nightfall.chess.core.chess.VariantRules
import com.nightfall.chess.core.chess.fileOf
import com.nightfall.chess.core.chess.rankOf
import com.nightfall.chess.core.chess.sq
import com.nightfall.chess.core.customization.CoordinateStyle
import com.nightfall.chess.core.customization.CustomizationCatalog
import com.nightfall.chess.core.customization.LegalIndicatorStyle
import com.nightfall.chess.core.review.Label
import com.nightfall.chess.ui.theme.BoardTheme
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.PieceSet
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun piecePainters(set: PieceSet): Array<Painter?> {
    val out = arrayOfNulls<Painter>(13)
    for (i in 0 until 6) {
        out[6 + i + 1] = painterResource(set.white[i])
        out[6 - i - 1] = painterResource(set.black[i])
    }
    return out
}

private data class Slide(val piece: Int, val from: Int, val to: Int)

private class BoardAnim(
    val slides: List<Slide>,
    val fadeOut: List<Pair<Int, Int>>,
    val fadeIn: Set<Int>,
)

private fun diffPositions(a: Position, b: Position): BoardAnim {
    val gone = (0 until 64).filter { a[it] != 0 && a[it] != b[it] }.toMutableList()
    val came = (0 until 64).filter { b[it] != 0 && b[it] != a[it] }
    val slides = ArrayList<Slide>()
    val fadeIn = HashSet<Int>()
    fun dist(x: Int, y: Int) = abs(fileOf(x) - fileOf(y)) + abs(rankOf(x) - rankOf(y))
    for (t in came) {
        val p = b[t]
        val src = gone.filter { a[it] == p }.minByOrNull { dist(it, t) }
        if (src != null) {
            slides.add(Slide(p, src, t))
            gone.remove(src)
        } else {
            fadeIn.add(t)
        }
    }
    return BoardAnim(slides, gone.map { it to a[it] }, fadeIn)
}

@Composable
fun ChessBoard(
    position: Position,
    last: Move?,
    label: Label?,
    arrows: List<Move>,
    flipped: Boolean,
    theme: BoardTheme,
    pieceSet: PieceSet,
    modifier: Modifier = Modifier,
    showCoordinates: Boolean = true,
    coordinateStyle: CoordinateStyle = if (showCoordinates) CoordinateStyle.INSIDE else CoordinateStyle.NONE,
    animePieceThemeId: String = "none",
    highlightLast: Boolean = true,
    showLabels: Boolean = true,
    animate: Boolean = true,
    animationSpeed: Int = 2,
    reducedMotion: Boolean = false,
    marks: Map<Int, Color> = emptyMap(),
    hidden: Int? = null,
    hidePieces: Boolean = false,
    arrowColor: Color = NfColors.ArrowBest,
    annotationArrows: List<Pair<Move, Color>> = emptyList(),
    annotationCircles: List<Pair<Int, Color>> = emptyList(),
    highlightCheckSquare: Boolean = true,
    pieceScale: Float = 0.86f,
    largerCoordinates: Boolean = false,
    uppercaseCoordinates: Boolean = false,
    talkBackEnabled: Boolean = true,
) {
    val animeStyle = remember(animePieceThemeId) { CustomizationCatalog.animePieceThemeById(animePieceThemeId) }
    val effectivePieceSet =
        if (animeStyle.id != "none") {
            com.nightfall.chess.ui.theme.BoardThemes.pieceSetById(animeStyle.basePieceSetId)
        } else {
            pieceSet
        }
    val pieces = piecePainters(effectivePieceSet)
    val tm = rememberTextMeasurer()
    val lightCol by animateColorAsState(theme.light, tween(if (reducedMotion) 0 else 280), label = "lightSq")
    val darkCol by animateColorAsState(theme.dark, tween(if (reducedMotion) 0 else 280), label = "darkSq")
    val fen = position.fen()
    val shown = remember { arrayOf(position) }
    val glide = remember { Animatable(1f) }
    val pop = remember { Animatable(1f) }
    val fade = remember { Animatable(1f) }
    var anim by remember { mutableStateOf<BoardAnim?>(null) }

    LaunchedEffect(fen) {
        val from = shown[0]
        shown[0] = position
        val speed =
            when (animationSpeed) {
                1 -> 1.6f
                3 -> 0.55f
                else -> 1f
            }
        if (animate && !reducedMotion && animationSpeed != 0 && from.fen() != fen) {
            anim = diffPositions(from, position)
            pop.snapTo(0f)
            fade.snapTo(0f)
            glide.snapTo(0f)
            glide.animateTo(1f, tween((190 * speed).toInt(), easing = FastOutSlowInEasing))
            anim = null
            launch { pop.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 500f)) }
            fade.animateTo(1f, tween(130))
        } else {
            anim = null
            glide.snapTo(1f)
            pop.snapTo(1f)
            fade.snapTo(1f)
        }
    }

    val kingSq = remember(fen) { position.kingSquare(position.white) }
    val checkSq = remember(fen) { if (kingSq >= 0 && position.inCheck()) kingSq else -1 }
    val mateSq = remember(fen) { if (kingSq >= 0 && position.isCheckmate()) kingSq else -1 }
    val lastHighlightTint = label?.let { Color(it.color).copy(alpha = 0.36f) } ?: theme.lastMoveTint
    val checkColor = theme.checkColor

    val outsideCoords = showCoordinates && coordinateStyle == CoordinateStyle.OUTSIDE
    val insideCoords = showCoordinates && coordinateStyle == CoordinateStyle.INSIDE
    val animeAuraColor = if (animeStyle.id != "none" && animeStyle.auraHex != 0L) Color(animeStyle.auraHex) else null
    val boardDescription =
        remember(fen, checkSq, mateSq, last) {
            buildString {
                append(if (position.white) "White to move" else "Black to move")
                if (mateSq >= 0) append(", checkmate")
                else if (checkSq >= 0) append(", king in check")
                last?.let { append(", last move ${it.uci}") }
            }
        }

    Box(
        modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(if (outsideCoords) NfColors.Charcoal else Color.Transparent)
            .border(1.dp, NfColors.Border, RoundedCornerShape(12.dp))
            .then(
                if (talkBackEnabled) Modifier.semantics { contentDescription = boardDescription }
                else Modifier,
            ),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val framePad = if (outsideCoords) size.width * 0.045f else 0f
            val boardLen = size.width - framePad * 2f
            val sqSize = boardLen / 8f
            translate(framePad, framePad) {
                for (r in 0..7) {
                    for (f in 0..7) {
                        val s = sq(f, r)
                        val x = (if (flipped) 7 - f else f) * sqSize
                        val y = (if (flipped) r else 7 - r) * sqSize
                        val isLight = (f + r) % 2 != 0
                        drawRect(if (isLight) lightCol else darkCol, Offset(x, y), Size(sqSize, sqSize))
                        if (highlightLast && last != null && (s == last.from || s == last.to)) {
                            drawRect(lastHighlightTint, Offset(x, y), Size(sqSize, sqSize))
                        }
                        marks[s]?.let { drawRect(it, Offset(x, y), Size(sqSize, sqSize)) }
                        if (s == checkSq && highlightCheckSquare) {
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(checkColor.copy(alpha = 0.85f), Color.Transparent),
                                    center = Offset(x + sqSize / 2f, y + sqSize / 2f),
                                    radius = sqSize * 0.65f,
                                ),
                                topLeft = Offset(x, y),
                                size = Size(sqSize, sqSize),
                            )
                        }
                        if (s == mateSq) {
                            drawCircle(
                                color = Color(0xFFF59E0B).copy(alpha = 0.9f),
                                radius = sqSize * 0.44f,
                                center = Offset(x + sqSize / 2f, y + sqSize / 2f),
                                style = Stroke(width = sqSize * 0.08f),
                            )
                        }
                        if (animeAuraColor != null && position[s] != 0) {
                            drawCircle(
                                color = animeAuraColor.copy(alpha = 0.16f),
                                radius = sqSize * 0.36f,
                                center = Offset(x + sqSize / 2f, y + sqSize / 2f),
                            )
                        }
                    }
                }

                if (insideCoords) {
                    val coordScale = if (largerCoordinates) 1.32f else 1f
                    val coordSize = (sqSize * 0.21f * coordScale).coerceIn(8f, 17f).sp
                    for (i in 0..7) {
                        val rawFile = ('a' + (if (flipped) 7 - i else i)).toString()
                        val fileChar = if (uppercaseCoordinates) rawFile.uppercase() else rawFile
                        val rankChar = ('1' + (if (flipped) i else 7 - i)).toString()
                        val bottomIsLight = (i + (if (flipped) 7 else 0)) % 2 != 0
                        val leftIsLight = ((if (flipped) 7 else 0) + (7 - i)) % 2 != 0
                        val bottomColor = if (bottomIsLight) theme.coordinateOnLight else theme.coordinateOnDark
                        val leftColor = if (leftIsLight) theme.coordinateOnLight else theme.coordinateOnDark
                        drawText(
                            tm,
                            fileChar,
                            Offset(i * sqSize + sqSize * 0.76f, boardLen - sqSize * if (largerCoordinates) 0.34f else 0.27f),
                            TextStyle(fontSize = coordSize, fontWeight = FontWeight.Bold, color = bottomColor.copy(alpha = 0.9f)),
                        )
                        drawText(
                            tm,
                            rankChar,
                            Offset(sqSize * 0.08f, i * sqSize + sqSize * 0.05f),
                            TextStyle(fontSize = coordSize, fontWeight = FontWeight.Bold, color = leftColor.copy(alpha = 0.9f)),
                        )
                    }
                }

                val a = anim
                if (!hidePieces) {
                    if (a != null && glide.value < 1f) {
                        val movingTos = a.slides.map { it.to }.toSet()
                        for (s in 0 until 64) {
                            if (s == hidden || s in movingTos || s in a.fadeIn) continue
                            val p = position[s]
                            if (p != 0) drawPiece(pieces[p + 6], squareOrigin(s, flipped, sqSize), sqSize, pieceScale = pieceScale)
                        }
                        for ((s, p) in a.fadeOut) {
                            drawPiece(pieces[p + 6], squareOrigin(s, flipped, sqSize), sqSize, alpha = 1f - glide.value, pieceScale = pieceScale)
                            val capCenter = squareCenter(s, flipped, sqSize)
                            drawCircle(
                                color = NfColors.Crimson.copy(alpha = (1f - glide.value) * 0.65f),
                                radius = sqSize * (0.28f + 0.30f * glide.value),
                                center = capCenter,
                                style = Stroke(width = 3f),
                            )
                        }
                        for (s in a.fadeIn) {
                            val p = position[s]
                            if (p != 0) drawPiece(pieces[p + 6], squareOrigin(s, flipped, sqSize), sqSize, alpha = glide.value, pieceScale = pieceScale)
                        }
                        for (sl in a.slides) {
                            val fromPt = squareOrigin(sl.from, flipped, sqSize)
                            val toPt = squareOrigin(sl.to, flipped, sqSize)
                            val cur = Offset(fromPt.x + (toPt.x - fromPt.x) * glide.value, fromPt.y + (toPt.y - fromPt.y) * glide.value)
                            drawPiece(pieces[sl.piece + 6], cur, sqSize, pieceScale = pieceScale)
                        }
                    } else {
                        for (s in 0 until 64) {
                            if (s == hidden) continue
                            val p = position[s]
                            if (p != 0) drawPiece(pieces[p + 6], squareOrigin(s, flipped, sqSize), sqSize, pieceScale = pieceScale)
                        }
                    }
                }

                if (arrows.isNotEmpty() && fade.value > 0.02f) {
                    val alphaArrow = arrowColor.copy(alpha = arrowColor.alpha * fade.value)
                    for (ar in arrows) {
                        drawArrow(ar, flipped, sqSize, alphaArrow)
                    }
                }
                for ((ar, col) in annotationArrows) {
                    drawArrow(ar, flipped, sqSize, col)
                }
                for ((cSq, col) in annotationCircles) {
                    if (cSq in 0..63) {
                        drawCircle(
                            color = col,
                            radius = sqSize * 0.44f,
                            center = squareCenter(cSq, flipped, sqSize),
                            style = Stroke(width = sqSize * 0.08f),
                        )
                    }
                }

                if (label != null && last != null && showLabels && pop.value > 0.02f) {
                    val center = squareCenter(last.to, flipped, sqSize)
                    val badgeR = sqSize * 0.23f * pop.value
                    val bx = (center.x + sqSize * 0.30f).coerceAtMost(boardLen - badgeR - 2f)
                    val by = (center.y - sqSize * 0.30f).coerceAtLeast(badgeR + 2f)
                    if (label == Label.Brilliant) {
                        val diamond = Path().apply {
                            moveTo(bx, by - badgeR * 1.15f)
                            lineTo(bx + badgeR * 1.1f, by)
                            lineTo(bx, by + badgeR * 1.15f)
                            lineTo(bx - badgeR * 1.1f, by)
                            close()
                        }
                        drawPath(diamond, Color(label.color))
                        drawPath(diamond, Color.White.copy(alpha = 0.85f), style = Stroke(width = 2f))
                    } else {
                        drawCircle(Color(label.color), radius = badgeR, center = Offset(bx, by))
                        drawCircle(Color.Black.copy(alpha = 0.7f), radius = badgeR, center = Offset(bx, by), style = Stroke(width = 2f))
                    }
                    val measured = tm.measure(
                        label.symbol,
                        TextStyle(color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = (badgeR * 0.88f).toSp()),
                    )
                    drawText(
                        measured,
                        topLeft = Offset(bx - measured.size.width / 2f, by - measured.size.height / 2f),
                    )
                }
            }
            if (outsideCoords) {
                val labelColor = NfColors.TextSecondary
                val coordScale = if (largerCoordinates) 1.25f else 1f
                val coordSize = (framePad * 0.56f * coordScale).coerceIn(7f, 14f).sp
                for (i in 0..7) {
                    val rawFile = ('a' + (if (flipped) 7 - i else i)).toString()
                    val fileChar = if (uppercaseCoordinates) rawFile.uppercase() else rawFile
                    val rankChar = ('1' + (if (flipped) i else 7 - i)).toString()
                    val fm = tm.measure(fileChar, TextStyle(fontSize = coordSize, fontWeight = FontWeight.Bold, color = labelColor))
                    drawText(
                        fm,
                        topLeft = Offset(framePad + i * sqSize + sqSize / 2f - fm.size.width / 2f, size.height - framePad * 0.85f),
                    )
                    val rm = tm.measure(rankChar, TextStyle(fontSize = coordSize, fontWeight = FontWeight.Bold, color = labelColor))
                    drawText(
                        rm,
                        topLeft = Offset(framePad * 0.22f, framePad + i * sqSize + sqSize / 2f - rm.size.height / 2f),
                    )
                }
            }
        }
    }
}

@Composable
fun InteractiveBoard(
    position: Position,
    flipped: Boolean,
    last: Move?,
    arrows: List<Move>,
    theme: BoardTheme,
    pieceSet: PieceSet,
    modifier: Modifier = Modifier,
    variant: ChessVariant = ChessVariant.STANDARD,
    enabled: Boolean = true,
    showCoordinates: Boolean = true,
    coordinateStyle: CoordinateStyle = if (showCoordinates) CoordinateStyle.INSIDE else CoordinateStyle.NONE,
    legalIndicatorStyle: LegalIndicatorStyle = LegalIndicatorStyle.DOTS,
    animePieceThemeId: String = "none",
    highlightLast: Boolean = true,
    animationSpeed: Int = 2,
    reducedMotion: Boolean = false,
    dragAndDropEnabled: Boolean = true,
    tapToMoveEnabled: Boolean = true,
    legalHintsEnabled: Boolean = true,
    moveConfirmation: Boolean = false,
    hapticFeedback: Boolean = true,
    autoQueen: Boolean = false,
    marks: Map<Int, Color> = emptyMap(),
    label: Label? = null,
    showLabels: Boolean = true,
    arrowColor: Color = NfColors.ArrowBest,
    hidePieces: Boolean = false,
    extraDropMoves: List<Move> = emptyList(),
    selectedDropPiece: Int? = null,
    onClearDrop: () -> Unit = {},
    allowPreMove: Boolean = false,
    preMoveIsWhite: Boolean = true,
    preMove: PreMoveSpec? = null,
    onSetPreMove: (PreMoveSpec?) -> Unit = {},
    annotationArrows: List<Pair<Move, Color>> = emptyList(),
    annotationCircles: List<Pair<Int, Color>> = emptyList(),
    highlightCheckSquare: Boolean = true,
    showCaptureIndicators: Boolean = true,
    pieceScale: Float = 0.86f,
    largerCoordinates: Boolean = false,
    uppercaseCoordinates: Boolean = false,
    talkBackEnabled: Boolean = true,
    onMove: (Move) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val fen = position.fen()
    var selected by remember(fen) { mutableStateOf<Int?>(null) }
    var promoMoves by remember(fen) { mutableStateOf<List<Move>?>(null) }
    val legal = remember(fen, variant) { VariantRules.legalMoves(position, variant) }
    val dropTargets = remember(extraDropMoves, selectedDropPiece) {
        if (selectedDropPiece != null) extraDropMoves.filter { it.dropPieceType == selectedDropPiece } else emptyList()
    }
    var dragPos by remember(fen) { mutableStateOf<Offset?>(null) }
    var dropped by remember { mutableStateOf(false) }
    LaunchedEffect(fen) { dropped = false }
    val painters = piecePainters(pieceSet)

    val tints =
        buildMap {
            putAll(marks)
            preMove?.let { pm ->
                put(pm.from, NfColors.Amber.copy(alpha = 0.36f))
                put(pm.to, NfColors.Amber.copy(alpha = 0.44f))
            }
            for (dm in dropTargets) put(dm.to, theme.selectedTint)
            selected?.let { put(it, theme.selectedTint) }
        }

    fun dispatchMove(m: Move) {
        if (hapticFeedback) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onClearDrop()
        onMove(m)
    }

    Box(modifier.aspectRatio(1f)) {
        ChessBoard(
            position = position,
            last = last,
            label = label,
            arrows = arrows,
            flipped = flipped,
            theme = theme,
            pieceSet = pieceSet,
            modifier = Modifier.fillMaxSize(),
            showCoordinates = showCoordinates,
            coordinateStyle = coordinateStyle,
            animePieceThemeId = animePieceThemeId,
            highlightLast = highlightLast,
            showLabels = showLabels,
            animate = !dropped,
            animationSpeed = animationSpeed,
            reducedMotion = reducedMotion,
            marks = tints,
            hidden = if (dragPos != null) selected else null,
            hidePieces = hidePieces,
            arrowColor = arrowColor,
            annotationArrows = annotationArrows,
            annotationCircles = annotationCircles,
            highlightCheckSquare = highlightCheckSquare,
            pieceScale = pieceScale,
            largerCoordinates = largerCoordinates,
            uppercaseCoordinates = uppercaseCoordinates,
            talkBackEnabled = talkBackEnabled,
        )

        val outsideCoords = showCoordinates && coordinateStyle == CoordinateStyle.OUTSIDE
        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(fen, flipped, enabled, allowPreMove, preMoveIsWhite, preMove, autoQueen, dragAndDropEnabled, tapToMoveEnabled, moveConfirmation, outsideCoords, selectedDropPiece, dropTargets) {
                    val framePad = if (outsideCoords) size.width * 0.045f else 0f
                    val s = (size.width - framePad * 2f) / 8f
                    fun squareAt(o: Offset): Int? {
                        val bx = o.x - framePad
                        val by = o.y - framePad
                        if (bx < 0f || by < 0f || bx >= s * 8f || by >= s * 8f) return null
                        val x = (bx / s).toInt().coerceIn(0, 7)
                        val y = (by / s).toInt().coerceIn(0, 7)
                        return sq(if (flipped) 7 - x else x, if (flipped) y else 7 - y)
                    }

                    fun submitMoves(here: List<Move>) {
                        if (here.size > 1) {
                            if (autoQueen) {
                                selected = null
                                dispatchMove(here.firstOrNull { it.promo == Piece.QUEEN } ?: here[0])
                            } else {
                                promoMoves = here
                            }
                        } else {
                            selected = null
                            dispatchMove(here[0])
                        }
                    }

                    awaitEachGesture {
                        val down = awaitFirstDown()
                        if (!enabled && !allowPreMove) return@awaitEachGesture
                        val startSq = squareAt(down.position)
                        if (!enabled && allowPreMove) {
                            while (true) {
                                val ev = awaitPointerEvent()
                                val c = ev.changes.firstOrNull { it.id == down.id } ?: break
                                if (!c.pressed) break
                            }
                            if (tapToMoveEnabled && startSq != null) {
                                val pm = preMove
                                if (pm != null && (startSq == pm.from || startSq == pm.to)) {
                                    onSetPreMove(null)
                                    selected = null
                                    return@awaitEachGesture
                                }
                                val curSel = selected
                                if (curSel == null) {
                                    val p = position[startSq]
                                    selected = if (p != 0 && (p > 0) == preMoveIsWhite) startSq else null
                                } else if (startSq != curSel) {
                                    onSetPreMove(PreMoveSpec(curSel, startSq, Piece.QUEEN))
                                    selected = null
                                } else {
                                    selected = null
                                }
                            }
                            return@awaitEachGesture
                        }
                        val canLift = dragAndDropEnabled && startSq != null && legal.any { it.from == startSq }
                        var dragging = false
                        var endPos = down.position
                        while (true) {
                            val ev = awaitPointerEvent()
                            val c = ev.changes.firstOrNull { it.id == down.id } ?: break
                            endPos = c.position
                            if (!c.pressed) break
                            if (!dragging && canLift && (c.position - down.position).getDistance() > viewConfiguration.touchSlop) {
                                dragging = true
                                selected = startSq
                            }
                            if (dragging) {
                                dragPos = c.position
                                c.consume()
                            }
                        }
                        if (dragging) {
                            dragPos = null
                            val dest = squareAt(endPos)
                            val matching = if (dest != null) legal.filter { it.from == startSq && it.to == dest } else emptyList()
                            if (matching.isNotEmpty()) {
                                dropped = true
                                submitMoves(matching)
                            }
                        } else if (tapToMoveEnabled && startSq != null) {
                            val dropMatch = dropTargets.firstOrNull { it.to == startSq }
                            if (dropMatch != null) {
                                selected = null
                                dispatchMove(dropMatch)
                                return@awaitEachGesture
                            }
                            val curSel = selected
                            if (curSel != null) {
                                val matching = legal.filter { it.from == curSel && it.to == startSq }
                                if (matching.isNotEmpty()) {
                                    submitMoves(matching)
                                    return@awaitEachGesture
                                }
                            }
                            selected = if (curSel == startSq || legal.none { it.from == startSq }) null else startSq
                        }
                    }
                },
        ) {
            val framePad = if (outsideCoords) size.width * 0.045f else 0f
            val sqSize = (size.width - framePad * 2f) / 8f
            val sel = selected
            if (sel != null && enabled && legalHintsEnabled) {
                val dests = legal.filter { it.from == sel }.map { it.to }.distinct()
                val hintColor = theme.legalHintColor
                translate(framePad, framePad) {
                    for (d in dests) {
                        val center = squareCenter(d, flipped, sqSize)
                        val isCap = position[d] != 0 || (abs(position[sel]) == Piece.PAWN && d == position.ep)
                        when {
                            isCap && showCaptureIndicators -> drawCircle(hintColor, radius = sqSize * 0.42f, center = center, style = Stroke(width = sqSize * 0.09f))
                            legalIndicatorStyle == LegalIndicatorStyle.RINGS -> drawCircle(hintColor, radius = sqSize * 0.22f, center = center, style = Stroke(width = sqSize * 0.06f))
                            legalIndicatorStyle == LegalIndicatorStyle.GLOW -> drawCircle(
                                brush = Brush.radialGradient(listOf(hintColor, Color.Transparent), center, sqSize * 0.32f),
                                radius = sqSize * 0.32f,
                                center = center,
                            )
                            else -> drawCircle(hintColor, radius = sqSize * 0.16f, center = center)
                        }
                    }
                }
            }
            val drag = dragPos
            if (drag != null && sel != null && !hidePieces) {
                val p = position[sel]
                if (p != 0) {
                    val lifted = sqSize * 1.15f
                    drawPiece(painters[p + 6], Offset(drag.x - lifted / 2f, drag.y - lifted / 2f), lifted)
                }
            }
        }
    }

    promoMoves?.let { options ->
        val isWhite = position.white
        val ordered = listOf(Piece.QUEEN, Piece.ROOK, Piece.BISHOP, Piece.KNIGHT)
        AlertDialog(
            onDismissRequest = { promoMoves = null; selected = null },
            containerColor = NfColors.Charcoal,
            title = { Text("Promote Pawn", style = nfDisplay(18)) },
            text = {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    for (kind in ordered) {
                        val move = options.firstOrNull { it.promo == kind } ?: continue
                        val resId = if (isWhite) pieceSet.white[kind - 1] else pieceSet.black[kind - 1]
                        Box(
                            Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(NfColors.SurfaceHigh)
                                .border(1.dp, NfColors.BorderAccent, RoundedCornerShape(12.dp))
                                .clickable {
                                    promoMoves = null
                                    selected = null
                                    dispatchMove(move)
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(painterResource(resId), contentDescription = Piece.name(kind), modifier = Modifier.size(44.dp))
                        }
                    }
                }
            },
            confirmButton = {},
        )
    }
}

private fun squareOrigin(s: Int, flipped: Boolean, sqSize: Float): Offset {
    val f = fileOf(s)
    val r = rankOf(s)
    val x = (if (flipped) 7 - f else f) * sqSize
    val y = (if (flipped) r else 7 - r) * sqSize
    return Offset(x, y)
}

private fun squareCenter(s: Int, flipped: Boolean, sqSize: Float): Offset {
    val o = squareOrigin(s, flipped, sqSize)
    return Offset(o.x + sqSize / 2f, o.y + sqSize / 2f)
}

private fun DrawScope.drawPiece(painter: Painter?, origin: Offset, sqSize: Float, alpha: Float = 1f, pieceScale: Float = 0.86f) {
    painter ?: return
    val pad = sqSize * ((1f - pieceScale.coerceIn(0.72f, 0.98f)) / 2f)
    translate(origin.x + pad, origin.y + pad) {
        with(painter) {
            draw(Size(sqSize - pad * 2f, sqSize - pad * 2f), alpha = alpha)
        }
    }
}

private fun DrawScope.drawArrow(move: Move, flipped: Boolean, sqSize: Float, color: Color) {
    val a = squareCenter(move.from, flipped, sqSize)
    val b = squareCenter(move.to, flipped, sqSize)
    val dx = b.x - a.x
    val dy = b.y - a.y
    val len = kotlin.math.hypot(dx, dy)
    if (len < 1f) return
    val ux = dx / len
    val uy = dy / len
    val start = Offset(a.x + ux * sqSize * 0.16f, a.y + uy * sqSize * 0.16f)
    val headLen = sqSize * 0.34f
    val shaftEnd = Offset(b.x - ux * headLen * 0.65f, b.y - uy * headLen * 0.65f)
    drawLine(color, start, shaftEnd, strokeWidth = sqSize * 0.14f, cap = StrokeCap.Round)
    val angle = atan2(dy, dx)
    val spread = Math.toRadians(28.0)
    val p1 = Offset(b.x - headLen * cos(angle - spread).toFloat(), b.y - headLen * sin(angle - spread).toFloat())
    val p2 = Offset(b.x - headLen * cos(angle + spread).toFloat(), b.y - headLen * sin(angle + spread).toFloat())
    val tri = Path().apply {
        moveTo(b.x, b.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        close()
    }
    drawPath(tri, color)
}
