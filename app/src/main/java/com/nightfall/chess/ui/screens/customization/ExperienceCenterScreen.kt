package com.nightfall.chess.ui.screens.customization

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nightfall.chess.R
import com.nightfall.chess.core.customization.VictoryAnimationStyle
import com.nightfall.chess.data.local.prefs.BackgroundStyle
import com.nightfall.chess.data.local.prefs.ThemeMode
import com.nightfall.chess.data.local.prefs.UserSettings
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground

private data class ExperienceTierPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val accent: Color,
    val badge: String,
    val features: List<String>,
    val apply: (UserSettings) -> UserSettings,
)

private val experienceTiers = listOf(
    ExperienceTierPreset(
        id = "nightfall_plus",
        title = "Nightfall Plus Collection",
        subtitle = "Clean Competitive Studio · 100% Free",
        accent = NfColors.Cyan,
        badge = "PLUS",
        features = listOf(
            "Unlimited Rated, Rush, Streak & Survival Puzzles",
            "Tournament Classic Green board + Neo pieces",
            "Depth 15 Multi-PV 2 engine + Live Play Coach",
            "All 37+ Nightfall, Pro & Anime opponents unlocked by play",
        ),
        apply = { s ->
            s.copy(
                themeMode = ThemeMode.SYSTEM,
                boardThemeId = "tournament_green",
                pieceSetId = "neo",
                stockfishDepth = 15,
                multiPvLines = 2,
                coachEnabled = true,
                evalBarEnabled = true,
                botReactionsEnabled = true,
            )
        },
    ),
    ExperienceTierPreset(
        id = "nightfall_pro",
        title = "Nightfall Pro Collection",
        subtitle = "Deep Tactical Workspace · 100% Free",
        accent = NfColors.ElectricPurple,
        badge = "PRO",
        features = listOf(
            "Obsidian Violet board + Shadow Obsidian pieces",
            "Deep Depth 18 Multi-PV 3 Stockfish analysis",
            "All 12 Interactive Analytics Charts + Report Export",
            "All Courses, Trap Trainer & Blindfold visualization tools",
        ),
        apply = { s ->
            s.copy(
                themeMode = ThemeMode.DARK,
                backgroundStyle = BackgroundStyle.GRADIENT,
                boardThemeId = "obsidian_violet",
                pieceSetId = "obsidian",
                stockfishDepth = 18,
                multiPvLines = 3,
                coachEnabled = true,
                evalBarEnabled = true,
                showEngineArrows = true,
                botReactionsEnabled = true,
                victoryAnimation = VictoryAnimationStyle.VIOLET_BURST,
            )
        },
    ),
    ExperienceTierPreset(
        id = "nightfall_elite",
        title = "Nightfall Elite Collection",
        subtitle = "Grandmaster Engine Studio · 100% Free",
        accent = NfColors.Amber,
        badge = "ELITE",
        features = listOf(
            "Electric Cyber Neon board + Anime Aura Highlighting",
            "Maximum Depth 20 Multi-PV 4 offline engine setup",
            "Full 6-Format Local Tournaments, PGN Manager & Backup",
            "Every feature unlocked natively with zero subscriptions",
        ),
        apply = { s ->
            s.copy(
                themeMode = ThemeMode.DARK,
                backgroundStyle = BackgroundStyle.GRADIENT,
                boardThemeId = "cyber_neon",
                pieceSetId = "cyber",
                animePieceThemeId = "anime_crimson",
                stockfishDepth = 20,
                multiPvLines = 4,
                coachEnabled = true,
                evalBarEnabled = true,
                showEngineArrows = true,
                boardEffectsEnabled = true,
                botReactionsEnabled = true,
                victoryAnimation = VictoryAnimationStyle.CROWN,
            )
        },
    ),
)

@Composable
fun ExperienceCenterScreen(
    settings: UserSettings,
    onApplyPreset: ((UserSettings) -> UserSettings) -> Unit,
    onOpenCustomize: () -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit,
) {
    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Nightfall Experience Center",
            subtitle = "Zero Subscriptions · Every Collection Free Forever",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF1F1638), Color(0xFF10131C))))
                        .border(1.dp, NfColors.ElectricPurple.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.nf_emblem_badge),
                            contentDescription = "Nightfall Emblem",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(62.dp).clip(RoundedCornerShape(14.dp)),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Your Chess. Your Rules.", style = nfDisplay(18, NfColors.Lavender))
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Every Nightfall Plus, Pro, and Elite tool—unlimited Stockfish analysis, 46,345 puzzles, anime bots, and 12 charts—is 100% free and offline.",
                                style = nfBody(12, color = NfColors.TextSecondary),
                            )
                        }
                    }
                }
            }

            items(experienceTiers.size) { idx ->
                val tier = experienceTiers[idx]
                NightfallCard(highlighted = tier.id == "nightfall_pro") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(tier.title, style = nfDisplay(17))
                            Text(tier.subtitle, style = nfBody(12, FontWeight.Bold, tier.accent))
                        }
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(tier.accent.copy(alpha = 0.2f))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text("${tier.badge} · FREE", style = nfBody(11, FontWeight.ExtraBold, tier.accent))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    for (feat in tier.features) {
                        Text("✓ $feat", style = nfBody(13, color = NfColors.TextSecondary))
                    }
                    Spacer(Modifier.height(12.dp))
                    NightfallPrimaryButton(
                        text = "Activate ${tier.badge} Preset",
                        onClick = {
                            onApplyPreset(tier.apply)
                            onNotify("${tier.title} preset applied!")
                        },
                        height = 44.dp,
                    )
                }
            }

            item {
                NightfallSecondaryButton(
                    text = "Open Full Appearance & Emoji Studio",
                    onClick = onOpenCustomize,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
