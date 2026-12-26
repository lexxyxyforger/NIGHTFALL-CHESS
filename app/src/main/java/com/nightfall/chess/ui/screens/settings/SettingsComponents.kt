package com.nightfall.chess.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay

@Composable
fun SettingsSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search settings (e.g. Stockfish, AMOLED, Clock, PGN)",
) {
    val shape = RoundedCornerShape(if (NfColors.roundedCards) 14.dp else 6.dp)
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        shape = shape,
        placeholder = {
            Text(
                placeholder,
                style = nfBody(13, color = NfColors.TextSecondary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        leadingIcon = {
            Icon(Icons.Rounded.Search, contentDescription = "Search settings", tint = NfColors.ElectricPurple)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = NfColors.TextSecondary)
                }
            }
        },
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedContainerColor = NfColors.Surface,
                unfocusedContainerColor = NfColors.Surface,
                focusedBorderColor = NfColors.ElectricPurple,
                unfocusedBorderColor = NfColors.Border,
                focusedTextColor = NfColors.TextPrimary,
                unfocusedTextColor = NfColors.TextPrimary,
            ),
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp),
    )
}

@Composable
fun SettingsCategoryCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeValue: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = NfColors.ElectricPurple,
) {
    val shape = RoundedCornerShape(if (NfColors.roundedCards) 14.dp else 6.dp)
    Surface(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 66.dp)
                .clip(shape)
                .clickable(onClick = onClick)
                .semantics { contentDescription = "$title settings. $badgeValue" },
        color = NfColors.Surface,
        shape = shape,
        border = BorderStroke(1.dp, NfColors.Border),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = nfDisplay(15), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = nfBody(12, color = NfColors.TextSecondary), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (badgeValue.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(badgeValue, style = nfBody(11, FontWeight.Bold, accent), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = NfColors.TextMuted)
        }
    }
}

@Composable
fun SettingsSection(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    NightfallCard(modifier = modifier) {
        Text(title, style = nfDisplay(15, NfColors.Lavender))
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = nfBody(12, color = NfColors.TextSecondary))
        }
        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = NfColors.Border.copy(alpha = 0.7f))
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
fun SettingsSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
    enabled: Boolean = true,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = nfBody(14, FontWeight.Medium, if (enabled) NfColors.TextPrimary else NfColors.TextMuted))
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = nfBody(11, color = NfColors.TextSecondary))
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = NfColors.ElectricPurple,
                uncheckedBorderColor = NfColors.Border,
            ),
        )
    }
}

@Composable
fun SettingsSlider(
    title: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    subtitle: String? = null,
    steps: Int = 0,
    enabled: Boolean = true,
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = nfBody(14, FontWeight.Medium, if (enabled) NfColors.TextPrimary else NfColors.TextMuted))
            Text(valueText, style = nfBody(13, FontWeight.Bold, NfColors.ElectricPurple))
        }
        if (!subtitle.isNullOrBlank()) {
            Text(subtitle, style = nfBody(11, color = NfColors.TextSecondary))
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            enabled = enabled,
            colors = SliderDefaults.colors(
                thumbColor = NfColors.ElectricPurple,
                activeTrackColor = NfColors.ElectricPurple,
                inactiveTrackColor = NfColors.SurfaceHigh,
            ),
        )
    }
}

@Composable
fun <T> SettingsSegmentedControl(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    subtitle: String? = null,
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = nfBody(14, FontWeight.Medium))
        if (!subtitle.isNullOrBlank()) {
            Text(subtitle, style = nfBody(11, color = NfColors.TextSecondary))
        }
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(NfColors.SurfaceHigh)
                .border(1.dp, NfColors.Border, RoundedCornerShape(10.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            for ((item, label) in options) {
                val active = item == selected
                Box(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) NfColors.ElectricPurple else Color.Transparent)
                        .clickable { onSelect(item) }
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label,
                        style = nfBody(11, FontWeight.Bold, if (active) Color.White else NfColors.TextSecondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun <T> SettingsDropdown(
    title: String,
    selectedLabel: String,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit,
    subtitle: String? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = nfBody(14, FontWeight.Medium))
        if (!subtitle.isNullOrBlank()) {
            Text(subtitle, style = nfBody(11, color = NfColors.TextSecondary))
        }
        Box(Modifier.fillMaxWidth()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NfColors.SurfaceHigh)
                    .border(1.dp, NfColors.Border, RoundedCornerShape(10.dp))
                    .clickable { expanded = true }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(selectedLabel, style = nfBody(13, FontWeight.Bold, NfColors.Lavender), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Select option", tint = NfColors.TextSecondary)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = NfColors.Charcoal,
            ) {
                for ((value, label) in options) {
                    DropdownMenuItem(
                        text = { Text(label, style = nfBody(13)) },
                        onClick = {
                            expanded = false
                            onSelect(value)
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsPreviewCard(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    NightfallCard(modifier = modifier, highlighted = true) {
        Text(title, style = nfDisplay(15))
        if (!subtitle.isNullOrBlank()) {
            Text(subtitle, style = nfBody(11, color = NfColors.TextSecondary))
        }
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
fun SettingsResetDialog(
    title: String,
    message: String,
    confirmLabel: String = "Reset",
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NfColors.Charcoal,
        title = { Text(title, style = nfDisplay(17)) },
        text = { Text(message, style = nfBody(13, color = NfColors.TextSecondary)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, style = nfBody(14, FontWeight.Bold, NfColors.Crimson))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", style = nfBody(14, FontWeight.Bold, NfColors.ElectricPurple))
            }
        },
    )
}
