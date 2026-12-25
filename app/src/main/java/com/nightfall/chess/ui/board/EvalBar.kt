package com.nightfall.chess.ui.board

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.review.Classifier
import com.nightfall.chess.core.review.EngineLine
import com.nightfall.chess.core.review.Label
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.nfBody
import kotlin.math.abs

fun evalText(line: EngineLine?, gameOverResult: String? = null): String {
    if (gameOverResult != null) return gameOverResult
    line ?: return "0.0"
    val m = line.mate
    if (m != null) return if (m > 0) "M$m" else "-M${abs(m)}"
    val pawns = (line.cp ?: 0) / 100.0
    return if (pawns >= 0) String.format("+%.1f", pawns) else String.format("%.1f", pawns)
}

@Composable
fun EvalBarHorizontal(
    eval: EngineLine?,
    flipped: Boolean,
    modifier: Modifier = Modifier,
) {
    val whiteWin = eval?.let { Classifier.win(it.score).toFloat() } ?: 0.5f
    val targetFraction = if (flipped) 1f - whiteWin else whiteWin
    val animFraction by animateFloatAsState(targetFraction.coerceIn(0.03f, 0.97f), tween(300), label = "evalH")

    Box(
        modifier
            .fillMaxWidth()
            .height(22.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(NfColors.EvalBlack)
            .border(1.dp, NfColors.Border, RoundedCornerShape(8.dp)),
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(animFraction)
                .background(if (flipped) NfColors.EvalBlack else NfColors.EvalWhite),
        )
        if (flipped) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(1f - animFraction)
                    .align(Alignment.CenterEnd)
                    .background(NfColors.EvalWhite),
            )
        }
        Text(
            text = evalText(eval),
            style = nfBody(11, FontWeight.Bold, if (animFraction > 0.55f) NfColors.Obsidian else NfColors.TextPrimary),
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
fun EvalGraph(
    evals: List<EngineLine>,
    keyMarks: List<Pair<Int, Label>>,
    selectedPly: Int?,
    onSelectPly: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (evals.isEmpty()) return
    Canvas(
        modifier
            .fillMaxWidth()
            .height(112.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(NfColors.Charcoal)
            .border(1.dp, NfColors.Border, RoundedCornerShape(14.dp))
            .pointerInput(evals.size) {
                detectTapGestures { offset ->
                    val ratio = (offset.x / size.width).coerceIn(0f, 1f)
                    val idx = (ratio * (evals.size - 1)).toInt().coerceIn(0, evals.lastIndex)
                    onSelectPly(idx)
                }
            }
            .padding(vertical = 8.dp),
    ) {
        val w = size.width
        val h = size.height
        val mid = h / 2f
        drawLine(NfColors.Border, Offset(0f, mid), Offset(w, mid), strokeWidth = 1.5f)

        val points = evals.mapIndexed { i, e ->
            val x = if (evals.size == 1) w / 2f else (i.toFloat() / (evals.size - 1)) * w
            val win = Classifier.win(e.score).toFloat().coerceIn(0.02f, 0.98f)
            val y = (1f - win) * h
            Offset(x, y)
        }

        val fillPath = Path().apply {
            moveTo(points.first().x, mid)
            for (pt in points) lineTo(pt.x, pt.y)
            lineTo(points.last().x, mid)
            close()
        }
        drawPath(
            fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(NfColors.Lavender.copy(alpha = 0.45f), NfColors.ElectricPurple.copy(alpha = 0.08f)),
            ),
        )

        val linePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
        }
        drawPath(
            linePath,
            color = NfColors.Lavender,
            style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        for ((ply, label) in keyMarks) {
            val pt = points.getOrNull(ply + 1) ?: continue
            drawCircle(Color(label.color), radius = 6f, center = pt)
            drawCircle(NfColors.Obsidian, radius = 6f, center = pt, style = Stroke(width = 1.5f))
        }

        if (selectedPly != null) {
            val pt = points.getOrNull((selectedPly + 1).coerceIn(0, points.lastIndex))
            if (pt != null) {
                drawLine(NfColors.NeonViolet, Offset(pt.x, 0f), Offset(pt.x, h), strokeWidth = 2f)
                drawCircle(NfColors.TextPrimary, radius = 7f, center = pt)
            }
        }
    }
}
