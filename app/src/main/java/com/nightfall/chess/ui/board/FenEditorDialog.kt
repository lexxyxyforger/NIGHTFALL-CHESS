package com.nightfall.chess.ui.board

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.chess.Piece
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.core.chess.sq
import com.nightfall.chess.ui.theme.BoardTheme
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallPill
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.PieceSet
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay

@Composable
fun FenEditorDialog(
    initialPosition: Position,
    boardTheme: BoardTheme,
    pieceSet: PieceSet,
    onDismiss: () -> Unit,
    onApply: (Position) -> Unit,
) {
    var pos by remember { mutableStateOf(initialPosition) }
    var selectedBrush by remember { mutableIntStateOf(Piece.QUEEN) } // 0 = erase, +1..+6 white, -1..-6 black
    var fenText by remember(pos) { mutableStateOf(pos.fen()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NfColors.Charcoal,
        title = { Text("FEN & Position Editor", style = nfDisplay(18)) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Interactive 8x8 placement grid
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, NfColors.Border, RoundedCornerShape(10.dp)),
                ) {
                    Column(Modifier.fillMaxSize()) {
                        for (r in 7 downTo 0) {
                            Row(Modifier.weight(1f).fillMaxWidth()) {
                                for (f in 0..7) {
                                    val s = sq(f, r)
                                    val p = pos[s]
                                    val isLight = (f + r) % 2 != 0
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .background(if (isLight) boardTheme.light else boardTheme.dark)
                                            .clickable {
                                                pos =
                                                    if (p == selectedBrush) {
                                                        pos.withSquare(s, 0)
                                                    } else {
                                                        pos.withSquare(s, selectedBrush)
                                                    }
                                                errorMsg = null
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (p != 0) {
                                            val kind = kotlin.math.abs(p)
                                            val resId = if (p > 0) pieceSet.white[kind - 1] else pieceSet.black[kind - 1]
                                            Image(painterResource(resId), null, Modifier.fillMaxSize(0.84f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // White piece palette + Erase
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    for (k in 1..6) {
                        val on = selectedBrush == k
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (on) NfColors.ElectricPurple else NfColors.SurfaceHigh)
                                .clickable { selectedBrush = k },
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(painterResource(pieceSet.white[k - 1]), null, Modifier.size(28.dp))
                        }
                    }
                    Box(
                        Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selectedBrush == 0) NfColors.Crimson else NfColors.SurfaceHigh)
                            .clickable { selectedBrush = 0 },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("✕", style = nfBody(14, FontWeight.Bold))
                    }
                }

                // Black piece palette
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    for (k in 1..6) {
                        val on = selectedBrush == -k
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (on) NfColors.ElectricPurple else NfColors.SurfaceHigh)
                                .clickable { selectedBrush = -k },
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(painterResource(pieceSet.black[k - 1]), null, Modifier.size(28.dp))
                        }
                    }
                    Spacer(Modifier.size(38.dp))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NightfallPill("White to Move", pos.white, { pos = pos.withSideToMove(true) }, Modifier.weight(1f))
                    NightfallPill("Black to Move", !pos.white, { pos = pos.withSideToMove(false) }, Modifier.weight(1f))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NightfallPill("Start Pos", false, { pos = Position.start(); errorMsg = null }, Modifier.weight(1f))
                    NightfallPill("Kings Only", false, { pos = Position.kingsOnly(); errorMsg = null }, Modifier.weight(1f))
                }

                OutlinedTextField(
                    value = fenText,
                    onValueChange = {
                        fenText = it
                        Position.validateFen(it).onSuccess { valid ->
                            pos = valid
                            errorMsg = null
                        }.onFailure { err ->
                            errorMsg = err.message
                        }
                    },
                    label = { Text("FEN String", style = nfBody(12, color = NfColors.Lavender)) },
                    textStyle = nfBody(12),
                    singleLine = true,
                    colors =
                        OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NfColors.ElectricPurple,
                            unfocusedBorderColor = NfColors.Border,
                        ),
                    modifier = Modifier.fillMaxWidth(),
                )

                errorMsg?.let { Text(it, style = nfBody(12, color = NfColors.Crimson)) }
            }
        },
        confirmButton = {
            NightfallPrimaryButton(
                text = "Load Position",
                onClick = {
                    val err = pos.isValidBoardPosition()
                    if (err != null) {
                        errorMsg = err
                    } else {
                        onApply(pos)
                    }
                },
                height = 44.dp,
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", style = nfBody(14, FontWeight.Bold, NfColors.TextSecondary))
            }
        },
    )
}
