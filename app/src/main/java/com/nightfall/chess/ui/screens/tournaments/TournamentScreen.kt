package com.nightfall.chess.ui.screens.tournaments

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.rating.TimeControlPreset
import com.nightfall.chess.core.rating.TournamentEngine
import com.nightfall.chess.core.rating.TournamentFormat
import com.nightfall.chess.data.local.db.TournamentEntity
import com.nightfall.chess.data.repository.NightfallRepository
import com.nightfall.chess.data.repository.TournamentSerializer
import com.nightfall.chess.engine.BotCatalog
import com.nightfall.chess.ui.MatchLaunchConfig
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
fun TournamentScreen(
    tournaments: List<TournamentEntity>,
    repo: NightfallRepository,
    onBack: () -> Unit,
    onPlayRound: (MatchLaunchConfig) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var activeState by remember(tournaments) {
        mutableStateOf(
            tournaments.firstOrNull { !it.finished }?.let { runCatching { TournamentSerializer.decode(it.stateJson) }.getOrNull() },
        )
    }
    var showCustomBuilder by remember { mutableStateOf(false) }
    var customTitle by remember { mutableStateOf("My Anime Invitational") }
    var selectedCustomIds by remember { mutableStateOf(setOf("astra_vale", "kael_draven", "rin_solace", "nyra_shade", "sylas_ember")) }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Local AI Tournaments",
            subtitle = "Swiss, Round-Robin, Knockout, Arena & Championships",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                NightfallCard {
                    Text("Create Offline Competition", style = nfDisplay(16))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "You play every round vs Stockfish opponents; bot-vs-bot games resolve via Elo expectation.",
                        style = nfBody(12, color = NfColors.TextSecondary),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NightfallPrimaryButton(
                            text = "Swiss (4R)",
                            onClick = { scope.launch { activeState = repo.createTournament(TournamentFormat.SWISS) } },
                            modifier = Modifier.weight(1f),
                            height = 42.dp,
                        )
                        NightfallSecondaryButton(
                            text = "Round-Robin",
                            onClick = { scope.launch { activeState = repo.createTournament(TournamentFormat.ROUND_ROBIN) } },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NightfallSecondaryButton(
                            text = "Knockout",
                            onClick = { scope.launch { activeState = repo.createTournament(TournamentFormat.KNOCKOUT) } },
                            modifier = Modifier.weight(1f),
                        )
                        NightfallSecondaryButton(
                            text = "Arena (5R)",
                            onClick = { scope.launch { activeState = repo.createTournament(TournamentFormat.ARENA) } },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NightfallSecondaryButton(
                            text = "Bot Championship",
                            onClick = { scope.launch { activeState = repo.createTournament(TournamentFormat.BOT_CHAMPIONSHIP) } },
                            modifier = Modifier.weight(1f),
                        )
                        NightfallPill(
                            text = if (showCustomBuilder) "Hide Builder" else "Custom",
                            selected = showCustomBuilder,
                            onClick = { showCustomBuilder = !showCustomBuilder },
                        )
                    }
                }
            }

            if (showCustomBuilder) {
                item {
                    NightfallCard(highlighted = true) {
                        Text("Custom Tournament Lineup", style = nfDisplay(15))
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = customTitle,
                            onValueChange = { customTitle = it },
                            label = { Text("Tournament Name") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NfColors.ElectricPurple, unfocusedBorderColor = NfColors.Border),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Select up to 7 Opponents (${selectedCustomIds.size} selected):", style = nfBody(12, color = NfColors.TextSecondary))
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (b in BotCatalog.bots.take(45)) {
                                val picked = b.id in selectedCustomIds
                                NightfallPill("${b.name} (${b.rating})", picked, {
                                    selectedCustomIds = if (picked && selectedCustomIds.size > 1) selectedCustomIds - b.id else (selectedCustomIds + b.id).take(7).toSet()
                                })
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        NightfallPrimaryButton(
                            text = "Launch Custom Tournament",
                            onClick = {
                                scope.launch {
                                    activeState = repo.createTournament(TournamentFormat.CUSTOM, selectedCustomIds.toList(), customTitle)
                                    showCustomBuilder = false
                                }
                            },
                            height = 44.dp,
                        )
                    }
                }
            }

            activeState?.let { st ->
                item {
                    NightfallCard(highlighted = true) {
                        Text("${st.title} · Round ${st.round}/${st.totalRounds}", style = nfDisplay(16))
                        Spacer(Modifier.height(4.dp))
                        Text("Format: ${st.format.title}", style = nfBody(11, FontWeight.Bold, NfColors.Lavender))
                        Spacer(Modifier.height(8.dp))
                        st.competitors.forEachIndexed { idx, c ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (c.eliminated) NfColors.Crimson.copy(alpha = 0.08f) else NfColors.SurfaceHigh.copy(alpha = 0.45f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("#${idx + 1}", style = nfDisplay(13, NfColors.ElectricPurple), modifier = Modifier.width(30.dp))
                                Text(
                                    if (c.isHuman) "${c.name} (You)" else "${c.name} (${c.rating})",
                                    style = nfBody(13, if (c.isHuman) FontWeight.Bold else FontWeight.Normal),
                                    modifier = Modifier.weight(1f),
                                )
                                if (st.format == TournamentFormat.KNOCKOUT && c.eliminated) {
                                    Text("OUT  ", style = nfBody(10, FontWeight.Bold, NfColors.Crimson))
                                }
                                Text("${c.points} pts", style = nfDisplay(14, NfColors.Emerald))
                            }
                        }

                        if (st.currentRoundPairings.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Text("Round ${st.round} Bracket / Pairings:", style = nfBody(12, FontWeight.Bold, NfColors.TextSecondary))
                            for (p in st.currentRoundPairings) {
                                val wName = st.competitors.firstOrNull { it.id == p.whiteId }?.name ?: p.whiteId
                                val bName = st.competitors.firstOrNull { it.id == p.blackId }?.name ?: p.blackId
                                Text("• $wName vs $bName ${p.result?.let { "[$it]" } ?: ""}", style = nfBody(11, color = NfColors.TextMuted))
                            }
                        }

                        if (!st.finished) {
                            Spacer(Modifier.height(10.dp))
                            val oppInfo = TournamentEngine.findHumanOpponentBot(st)
                            if (oppInfo != null) {
                                val (bot, humanWhite) = oppInfo
                                NightfallPrimaryButton(
                                    text = "Play Round ${st.round} vs ${bot.name} (${bot.rating})",
                                    onClick = {
                                        onPlayRound(
                                            MatchLaunchConfig(
                                                isTwoPlayer = false,
                                                bot = bot,
                                                playerIsWhite = humanWhite,
                                                timePreset = TimeControlPreset.presets[7],
                                                rated = true,
                                                tournamentId = st.id,
                                            ),
                                        )
                                    },
                                    height = 46.dp,
                                )
                            } else {
                                Text("Human eliminated or bye round — tap Archive or start another bracket.", style = nfBody(12, color = NfColors.Amber))
                            }
                        } else {
                            Spacer(Modifier.height(8.dp))
                            val champion = st.competitors.firstOrNull()
                            Text("Champion: ${champion?.name ?: "—"} (${champion?.points ?: 0.0} pts)", style = nfDisplay(15, NfColors.Cyan))
                        }
                    }
                }
            }

            val completed = tournaments.filter { it.finished }
            if (completed.isNotEmpty()) {
                item { Text("Tournament History", style = nfDisplay(16)) }
                items(completed, key = { it.id }) { t ->
                    val decoded = remember(t.id) { runCatching { TournamentSerializer.decode(t.stateJson) }.getOrNull() }
                    NightfallCard(onClick = { if (decoded != null) activeState = decoded }) {
                        val winner = decoded?.competitors?.firstOrNull()
                        Text(t.title, style = nfDisplay(14))
                        Text(
                            "Winner: ${winner?.name ?: "—"} (${winner?.points ?: 0.0} pts) · ${t.format}",
                            style = nfBody(12, color = NfColors.Lavender),
                        )
                    }
                }
            }
        }
    }
}
