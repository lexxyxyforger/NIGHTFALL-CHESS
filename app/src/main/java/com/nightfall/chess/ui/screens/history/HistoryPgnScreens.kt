package com.nightfall.chess.ui.screens.history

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nightfall.chess.data.local.db.GameEntity
import com.nightfall.chess.data.repository.NightfallRepository
import com.nightfall.chess.ui.theme.EmptyStateCard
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
import java.text.DateFormat
import java.util.Date

@Composable
fun GameHistoryScreen(
    games: List<GameEntity>,
    onReviewGame: (String) -> Unit,
    onOpenPgnManager: () -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
    onSaveNotes: (String, String) -> Unit,
    onDeleteGame: (String) -> Unit,
    onBack: () -> Unit,
) {
    var filterMode by remember { mutableStateOf("ALL") } // ALL, FAV, WINS, DRAWS, LOSSES, PGN
    var query by remember { mutableStateOf("") }
    var noteTarget by remember { mutableStateOf<GameEntity?>(null) }

    val filtered = remember(games, filterMode, query) {
        val q = query.trim().lowercase()
        games.filter { g ->
            val won = (g.result == "1-0" && g.playerIsWhite) || (g.result == "0-1" && !g.playerIsWhite)
            val draw = g.result == "1/2-1/2"
            val matchFilter =
                when (filterMode) {
                    "FAV" -> g.isFavorite
                    "WINS" -> won
                    "DRAWS" -> draw
                    "LOSSES" -> !won && !draw && g.result != "*"
                    "PGN" -> g.mode == "IMPORTED"
                    else -> true
                }
            val matchQuery =
                q.isEmpty() ||
                    g.whiteName.lowercase().contains(q) ||
                    g.blackName.lowercase().contains(q) ||
                    (g.openingName?.lowercase()?.contains(q) == true) ||
                    g.notes.lowercase().contains(q)
            matchFilter && matchQuery
        }
    }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Game Archive",
            subtitle = "${games.size} Saved Matches",
            onBack = onBack,
            actions = {
                Text(
                    "PGN",
                    style = nfBody(13, FontWeight.Bold, NfColors.ElectricPurple),
                    modifier = Modifier.clickable(onClick = onOpenPgnManager).padding(horizontal = 10.dp, vertical = 6.dp),
                )
            },
        )

        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search opponent, opening, or notes") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                NightfallPill("All", filterMode == "ALL", { filterMode = "ALL" })
                NightfallPill("Favorites", filterMode == "FAV", { filterMode = "FAV" })
                NightfallPill("Wins", filterMode == "WINS", { filterMode = "WINS" })
                NightfallPill("Draws", filterMode == "DRAWS", { filterMode = "DRAWS" })
                NightfallPill("Losses", filterMode == "LOSSES", { filterMode = "LOSSES" })
                NightfallPill("Imported", filterMode == "PGN", { filterMode = "PGN" })
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No Games Match",
                        subtitle = "Play an AI or 2P match, or import PGN games.",
                        actionLabel = "Open PGN Manager",
                        onAction = onOpenPgnManager,
                    )
                }
            } else {
                items(filtered, key = { it.id }) { g ->
                    val won = (g.result == "1-0" && g.playerIsWhite) || (g.result == "0-1" && !g.playerIsWhite)
                    val draw = g.result == "1/2-1/2"
                    val badge = if (won) NfColors.Emerald else if (draw) NfColors.Amber else NfColors.Crimson
                    NightfallCard(onClick = { onReviewGame(g.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(badge.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(g.result, style = nfBody(11, FontWeight.Bold, badge))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("${g.whiteName} vs ${g.blackName}", style = nfDisplay(14), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${g.timeCategory} · ${g.openingName ?: g.termination} · ${DateFormat.getDateInstance(DateFormat.SHORT).format(Date(g.playedAt))}",
                                    style = nfBody(11, color = NfColors.TextSecondary),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (g.notes.isNotBlank()) {
                                    Text("Note: ${g.notes}", style = nfBody(11, color = NfColors.Lavender), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            IconButton(onClick = { onToggleFavorite(g.id, !g.isFavorite) }) {
                                Icon(
                                    if (g.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = "Favorite",
                                    tint = if (g.isFavorite) NfColors.Amber else NfColors.TextMuted,
                                )
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Text(
                                "Note",
                                style = nfBody(11, FontWeight.Bold, NfColors.ElectricPurple),
                                modifier = Modifier.clickable { noteTarget = g }.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                            Text(
                                "Delete",
                                style = nfBody(11, FontWeight.Bold, NfColors.Crimson),
                                modifier = Modifier.clickable { onDeleteGame(g.id) }.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    noteTarget?.let { target ->
        var text by remember(target.id) { mutableStateOf(target.notes) }
        AlertDialog(
            onDismissRequest = { noteTarget = null },
            containerColor = NfColors.Charcoal,
            title = { Text("Game Note", style = nfDisplay(17)) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Notes") },
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveNotes(target.id, text.trim())
                    noteTarget = null
                }) { Text("Save", style = nfBody(14, FontWeight.Bold, NfColors.ElectricPurple)) }
            },
            dismissButton = {
                TextButton(onClick = { noteTarget = null }) { Text("Cancel", style = nfBody(14, FontWeight.Bold, NfColors.TextSecondary)) }
            },
        )
    }
}

@Composable
fun PgnManagerScreen(
    games: List<GameEntity>,
    repo: NightfallRepository,
    onBack: () -> Unit,
    onOpenGameReview: (String) -> Unit,
    onNotify: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var pgnInput by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(title = "PGN Manager", subtitle = "Import & Export Portable Game Notation", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                NightfallCard {
                    Text("Import PGN (Single or Multi-Game)", style = nfDisplay(16))
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pgnInput,
                        onValueChange = { pgnInput = it; status = null },
                        label = { Text("Paste PGN text here") },
                        minLines = 5,
                        maxLines = 9,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    status?.let {
                        Spacer(Modifier.height(6.dp))
                        Text(it, style = nfBody(12, color = NfColors.ElectricPurple))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NightfallSecondaryButton(
                            text = "Paste Clipboard",
                            onClick = { pgnInput = clipboard.getText()?.text.orEmpty() },
                            modifier = Modifier.weight(1f),
                        )
                        NightfallPrimaryButton(
                            text = "Import Games",
                            onClick = {
                                scope.launch {
                                    repo.importPgnGames(pgnInput).onSuccess { imported ->
                                        status = "Imported ${imported.size} game(s)."
                                        pgnInput = ""
                                        if (imported.size == 1) onOpenGameReview(imported.first().id)
                                    }.onFailure { err ->
                                        status = err.message ?: "Failed to parse PGN."
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            height = 46.dp,
                        )
                    }
                }
            }

            item {
                NightfallCard {
                    Text("Export Library", style = nfDisplay(16))
                    Spacer(Modifier.height(6.dp))
                    Text("Copy all ${games.size} saved games as one PGN bundle.", style = nfBody(12, color = NfColors.TextSecondary))
                    Spacer(Modifier.height(10.dp))
                    NightfallSecondaryButton(
                        text = "Copy All PGNs to Clipboard",
                        enabled = games.isNotEmpty(),
                        onClick = {
                            val bundle = games.joinToString("\n\n") { it.pgn }
                            clipboard.setText(AnnotatedString(bundle))
                            onNotify("Copied ${games.size} PGN(s)")
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            items(games.take(12), key = { it.id }) { g ->
                NightfallCard {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${g.whiteName} vs ${g.blackName}", style = nfDisplay(14))
                            Text("${g.result} · ${g.openingName ?: g.timeCategory}", style = nfBody(11, color = NfColors.TextSecondary))
                        }
                        NightfallPill("Copy", false, {
                            clipboard.setText(AnnotatedString(g.pgn))
                            onNotify("Game PGN copied")
                        })
                        Spacer(Modifier.width(6.dp))
                        NightfallPill("Review", true, { onOpenGameReview(g.id) })
                    }
                }
            }
        }
    }
}
