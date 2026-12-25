package com.nightfall.chess.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nightfall.chess.R
import com.nightfall.chess.ui.theme.AvatarChip
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallEmblem
import com.nightfall.chess.ui.theme.NightfallPill
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val scale = remember { Animatable(0.75f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
        alpha.animateTo(1f, tween(450))
        delay(500)
        onFinished()
    }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(NfColors.Obsidian, NfColors.Charcoal, NfColors.DeepViolet.copy(alpha = 0.35f)),
                    ),
                ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                this.alpha = 0.35f + alpha.value * 0.65f
            },
        ) {
            Image(
                painter = painterResource(R.drawable.nf_crest_ultimate),
                contentDescription = "Nightfall Chess Crest",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(116.dp).clip(RoundedCornerShape(26.dp)).border(2.dp, NfColors.ElectricPurple.copy(alpha = 0.7f), RoundedCornerShape(26.dp)),
            )
            Spacer(Modifier.height(20.dp))
            Text("NIGHTFALL CHESS · 3.0.0 ULTIMATE EDITION", style = nfDisplay(22, NfColors.TextPrimary, FontWeight.ExtraBold))
            Spacer(Modifier.height(6.dp))
            Text("Your Chess. Your Rules. · 100% Offline", style = nfBody(12, FontWeight.Bold, NfColors.Lavender))
        }
    }
}

private val avatarOptions = listOf("knight_violet", "crown_cyan", "rook_emerald", "bishop_amber", "queen_crimson", "king_lavender")
private val countryOptions = listOf("US", "GB", "DE", "FR", "IN", "ID", "JP", "BR", "CA", "NO")

@Composable
fun OnboardingScreen(
    onComplete: (username: String, avatarKey: String, countryCode: String) -> Unit,
) {
    var username by remember { mutableStateOf("NightfallPlayer") }
    var selectedAvatar by remember { mutableStateOf("knight_violet") }
    var selectedCountry by remember { mutableStateOf("US") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .nightfallBackground()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(20.dp))
        Image(
            painter = painterResource(R.drawable.nf_hero_strategist),
            contentDescription = "Nightfall Strategist",
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(92.dp).clip(CircleShape).border(2.dp, NfColors.ElectricPurple, CircleShape),
        )
        Spacer(Modifier.height(14.dp))
        Text("Welcome to Nightfall Chess 3.0", style = nfDisplay(22), textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            "Your Chess. Your Rules. An independent, 100% offline chess platform powered by Stockfish 17.1.",
            style = nfBody(14, color = NfColors.TextSecondary),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))

        NightfallCard {
            Text("Create Your Local Identity", style = nfDisplay(16))
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = username,
                onValueChange = {
                    username = it
                    error = null
                },
                label = { Text("Player Handle") },
                singleLine = true,
                colors =
                    OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NfColors.ElectricPurple,
                        unfocusedBorderColor = NfColors.Border,
                    ),
                modifier = Modifier.fillMaxWidth(),
            )
            error?.let {
                Spacer(Modifier.height(6.dp))
                Text(it, style = nfBody(12, color = NfColors.Crimson))
            }

            Spacer(Modifier.height(16.dp))
            Text("Select Emblem", style = nfBody(13, FontWeight.Bold, NfColors.Lavender))
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                for (key in avatarOptions) {
                    val selected = key == selectedAvatar
                    Box(
                        Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (selected) 2.5.dp else 0.dp,
                                color = if (selected) NfColors.ElectricPurple else NfColors.Obsidian,
                                shape = CircleShape,
                            )
                            .clickable { selectedAvatar = key },
                        contentAlignment = Alignment.Center,
                    ) {
                        AvatarChip(key, username, size = 44.dp)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Region", style = nfBody(13, FontWeight.Bold, NfColors.Lavender))
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                countryOptions.take(5).forEach { code ->
                    NightfallPill(code, selectedCountry == code, { selectedCountry = code }, Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                countryOptions.drop(5).forEach { code ->
                    NightfallPill(code, selectedCountry == code, { selectedCountry = code }, Modifier.weight(1f))
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        NightfallCard {
            Text("Included Offline Ecosystem · Everything Free", style = nfDisplay(15))
            Spacer(Modifier.height(8.dp))
            Text("• Stockfish 17.1 AI Bots, Anime Packs & Emotes", style = nfBody(13, color = NfColors.TextSecondary))
            Text("• Crazyhouse, Horde, Blindfold, Chess960 & More", style = nfBody(13, color = NfColors.TextSecondary))
            Text("• 46,345 Lichess Puzzles, Rush, Streak & Marathon", style = nfBody(13, color = NfColors.TextSecondary))
            Text("• Full Game Review, Opening Tree & Local Elo Ranks", style = nfBody(13, color = NfColors.TextSecondary))
        }

        Spacer(Modifier.height(24.dp))
        NightfallPrimaryButton(
            text = "Enter Nightfall Chess",
            onClick = {
                val clean = username.trim()
                if (clean.length < 2) {
                    error = "Please enter at least 2 characters."
                } else {
                    onComplete(clean, selectedAvatar, selectedCountry)
                }
            },
        )
        Spacer(Modifier.height(24.dp))
    }
}
