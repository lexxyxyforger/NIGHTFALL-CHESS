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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.nightfall.chess.core.settings.ExperienceConfigPreset
import com.nightfall.chess.core.settings.SettingsPresets
import com.nightfall.chess.data.local.prefs.UserSettings
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTag
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground

@Composable
fun ExperienceCenterScreen(
    settings: UserSettings,
    onApplyPreset: ((UserSettings) -> UserSettings) -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onNotify: (String) -> Unit,
    onBack: () -> Unit,
) {
    var pendingPreview by remember { mutableStateOf<ExperienceConfigPreset?>(null) }

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Nightfall Experience Presets",
            subtitle = "Zero Subscriptions · Every Feature Free & Offline",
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
                            modifier = Modifier.size(60.dp).clip(RoundedCornerShape(14.dp)),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Your Chess. Your Rules.", style = nfDisplay(18, NfColors.Lavender))
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "All 46,345 puzzles, Stockfish 17.1 analysis, coaching, and customization work 100% offline with zero paywalls. Pick a preset or tailor every detail yourself.",
                                style = nfBody(12, color = NfColors.TextSecondary),
                            )
                        }
                    }
                }
            }

            items(SettingsPresets.all.size) { idx ->
                val preset = SettingsPresets.all[idx]
                val isActive = settings.activeExperiencePreset == preset.id
                val diffCount = remember(settings, preset) { SettingsPresets.computeDiff(settings, preset).size }
                NightfallCard(highlighted = isActive) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(preset.title, style = nfDisplay(17))
                            Text(preset.subtitle, style = nfBody(12, FontWeight.Bold, NfColors.Lavender))
                        }
                        NightfallTag(
                            if (isActive) "ACTIVE" else "$diffCount CHANGES",
                            if (isActive) NfColors.Emerald else NfColors.ElectricPurple,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(preset.description, style = nfBody(12, color = NfColors.TextSecondary))
                    Spacer(Modifier.height(8.dp))
                    for (feat in preset.highlights) {
                        Text("✓ $feat", style = nfBody(12, color = NfColors.TextPrimary))
                    }
                    Spacer(Modifier.height(12.dp))
                    NightfallPrimaryButton(
                        text = if (isActive && diffCount == 0) "Currently Active" else "Preview & Apply ${preset.title}",
                        enabled = !(isActive && diffCount == 0),
                        onClick = { pendingPreview = preset },
                        height = 44.dp,
                    )
                }
            }

            item {
                val isCustom = settings.activeExperiencePreset == "custom"
                NightfallCard(highlighted = isCustom) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Custom Preset", style = nfDisplay(17))
                            Text("Fine-tuned directly in the Settings Center", style = nfBody(12, color = NfColors.TextSecondary))
                        }
                        if (isCustom) NightfallTag("ACTIVE", NfColors.Emerald)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NightfallSecondaryButton(
                            text = "Open Settings Center",
                            onClick = onOpenSettings,
                            modifier = Modifier.weight(1f),
                        )
                        NightfallSecondaryButton(
                            text = "Avatar & Emoji Studio",
                            onClick = onOpenCustomize,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    pendingPreview?.let { preset ->
        val diffs = remember(settings, preset) { SettingsPresets.computeDiff(settings, preset) }
        AlertDialog(
            onDismissRequest = { pendingPreview = null },
            containerColor = NfColors.Charcoal,
            title = { Text("Apply ${preset.title}?", style = nfDisplay(17)) },
            text = {
                Column(Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (diffs.isEmpty()) {
                        Text("Your current settings already match this preset.", style = nfBody(13, color = NfColors.TextSecondary))
                    } else {
                        Text("${diffs.size} setting(s) will update:", style = nfBody(13, FontWeight.Bold, NfColors.Lavender))
                        for (d in diffs) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(d.label, style = nfBody(12, FontWeight.Bold), modifier = Modifier.weight(1f))
                                Text("${d.currentValue} -> ${d.nextValue}", style = nfBody(12, color = NfColors.ElectricPurple))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onApplyPreset(preset.apply)
                    pendingPreview = null
                    onNotify("${preset.title} applied")
                }) {
                    Text("Apply Preset", style = nfBody(14, FontWeight.Bold, NfColors.ElectricPurple))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPreview = null }) {
                    Text("Cancel", style = nfBody(14, FontWeight.Bold, NfColors.TextSecondary))
                }
            },
        )
    }
}
