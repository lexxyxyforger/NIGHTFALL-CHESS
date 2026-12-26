package com.nightfall.chess.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.chess.Clock
import com.nightfall.chess.core.review.EngineLine
import com.nightfall.chess.core.review.Label
import com.nightfall.chess.ui.board.EvalBarHorizontal

/** Centralized spacing, sizing, corner, and elevation tokens for NIGHTFALL CHESS 4.0.0. */
object NightfallDesignTokens {
    val SpaceXs = 4.dp
    val SpaceSm = 8.dp
    val SpaceMd = 12.dp
    val SpaceLg = 16.dp
    val SpaceXl = 24.dp

    val RadiusSm = 8.dp
    val RadiusMd = 12.dp
    val RadiusLg = 16.dp
    val RadiusPill = 24.dp

    val IconSm = 16.dp
    val IconMd = 20.dp
    val IconLg = 24.dp
    val ActionButtonSize = 44.dp
}

@Composable
fun ChessClockCard(
    seconds: Double,
    active: Boolean,
    showClock: Boolean,
    clockFontScale: Float = 1.0f,
    lowTimeThreshold: Double = 20.0,
    compact: Boolean = false,
) {
    if (!showClock) return
    val isLow = lowTimeThreshold > 0.0 && seconds <= lowTimeThreshold && active
    val bg by animateColorAsState(
        targetValue = when {
            isLow -> NfColors.Crimson.copy(alpha = 0.24f)
            active -> NfColors.ElectricPurple.copy(alpha = 0.24f)
            else -> NfColors.Obsidian
        },
        animationSpec = tween(180),
        label = "clockBg",
    )
    Box(
        Modifier
            .clip(RoundedCornerShape(NightfallDesignTokens.RadiusSm))
            .background(bg)
            .border(
                1.dp,
                when {
                    isLow -> NfColors.Crimson.copy(alpha = 0.7f)
                    active -> NfColors.ElectricPurple.copy(alpha = 0.65f)
                    else -> NfColors.Border
                },
                RoundedCornerShape(NightfallDesignTokens.RadiusSm),
            )
            .padding(horizontal = if (compact) 10.dp else 12.dp, vertical = if (compact) 5.dp else 7.dp)
            .semantics { contentDescription = "Remaining time ${Clock.show(seconds)}" },
    ) {
        Text(
            text = Clock.show(seconds),
            style = nfDisplay(
                (17f * clockFontScale).toInt().coerceIn(13, 25),
                if (isLow) NfColors.Crimson else NfColors.TextPrimary,
            ),
            maxLines = 1,
        )
    }
}

@Composable
fun CapturedPiecesRow(
    capturedGlyphs: String,
    materialLead: Int,
    statusLabel: String? = null,
    statusColor: Color = NfColors.Cyan,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (!statusLabel.isNullOrBlank()) {
            Text(statusLabel, style = nfBody(11, FontWeight.Bold, statusColor), maxLines = 1)
        }
        if (capturedGlyphs.isNotBlank()) {
            Text(
                capturedGlyphs,
                style = nfBody(11, color = NfColors.TextSecondary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
        if (materialLead > 0) {
            Text("+$materialLead", style = nfBody(11, FontWeight.ExtraBold, NfColors.Emerald))
        }
    }
}

@Composable
fun PlayerInfoCard(
    name: String,
    rating: Int?,
    ratingDelta: Int? = null,
    materialLead: Int,
    capturedGlyphs: String,
    seconds: Double,
    active: Boolean,
    thinking: Boolean,
    inCheck: Boolean = false,
    avatarId: String? = null,
    showClock: Boolean = true,
    clockFontScale: Float = 1.0f,
    lowTimeThreshold: Double = 20.0,
    compactRow: Boolean = false,
) {
    val border by animateColorAsState(
        targetValue = when {
            inCheck -> NfColors.Crimson
            active -> NfColors.ElectricPurple
            else -> NfColors.Border
        },
        animationSpec = tween(180),
        label = "playerBorder",
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(NightfallDesignTokens.RadiusMd),
        color = if (active) NfColors.SurfaceHigh else NfColors.Charcoal,
        border = BorderStroke(if (active || inCheck) 1.5.dp else 1.dp, border),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compactRow) 10.dp else 12.dp, vertical = if (compactRow) 6.dp else 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            avatarId?.let { id ->
                val av = com.nightfall.chess.core.customization.AvatarCatalog.byId(id)
                Box(
                    Modifier
                        .size(if (compactRow) 32.dp else 36.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, if (active) NfColors.ElectricPurple else NfColors.BorderAccent, CircleShape),
                ) {
                    AvatarPortraitCanvas(av, Modifier.fillMaxSize())
                }
                Spacer(Modifier.width(10.dp))
            }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (inCheck) NfColors.Crimson else if (active) NfColors.Emerald else NfColors.TextMuted),
                    )
                    Text(name, style = nfDisplay(15), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    rating?.let { r ->
                        Text("$r", style = nfBody(12, FontWeight.Bold, NfColors.Lavender))
                    }
                    ratingDelta?.let { d ->
                        val sign = if (d >= 0) "+$d" else "$d"
                        val col = if (d >= 0) NfColors.Emerald else NfColors.Crimson
                        Text(sign, style = nfBody(11, FontWeight.ExtraBold, col))
                    }
                }
                val statusStr = when {
                    inCheck -> "In Check"
                    thinking -> "Thinking…"
                    active -> "To Move"
                    else -> null
                }
                val statusCol = when {
                    inCheck -> NfColors.Crimson
                    thinking -> NfColors.Cyan
                    else -> NfColors.Lavender
                }
                CapturedPiecesRow(
                    capturedGlyphs = capturedGlyphs,
                    materialLead = materialLead,
                    statusLabel = statusStr,
                    statusColor = statusCol,
                )
            }
            Spacer(Modifier.width(8.dp))
            ChessClockCard(
                seconds = seconds,
                active = active,
                showClock = showClock,
                clockFontScale = clockFontScale,
                lowTimeThreshold = lowTimeThreshold,
                compact = compactRow,
            )
        }
    }
}

@Composable
fun EvaluationBar(
    eval: EngineLine?,
    flipped: Boolean,
    visible: Boolean = true,
    modifier: Modifier = Modifier,
) {
    if (!visible) return
    EvalBarHorizontal(eval = eval, flipped = flipped, modifier = modifier)
}

@Composable
fun ChessBoardContainer(
    modifier: Modifier = Modifier,
    topBar: (@Composable () -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        topBar?.invoke()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(NightfallDesignTokens.RadiusMd))
                .background(NfColors.Charcoal.copy(alpha = 0.4f))
                .border(1.dp, NfColors.Border.copy(alpha = 0.6f), RoundedCornerShape(NightfallDesignTokens.RadiusMd)),
            content = content,
        )
    }
}

@Composable
fun MoveHistoryPanel(
    sans: List<String>,
    moveTimes: List<String?>,
    activePly: Int,
    openingLabel: String?,
    expanded: Boolean,
    showMoveTimes: Boolean,
    onSelectPly: (Int) -> Unit,
    onFirst: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onLast: () -> Unit,
    onToggleExpanded: () -> Unit,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(sans.size, activePly) {
        if (sans.isNotEmpty()) {
            val idx = (activePly - 1).coerceIn(0, sans.lastIndex)
            listState.animateScrollToItem(idx)
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = NfColors.Charcoal,
        border = BorderStroke(1.dp, NfColors.Border),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f).clickable(onClick = onToggleExpanded), verticalAlignment = Alignment.CenterVertically) {
                    Icon(NightfallIcons.Gameplay.MoveHistory, contentDescription = "Move history", tint = NfColors.Lavender, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        openingLabel?.takeIf { it.isNotBlank() } ?: if (sans.isEmpty()) "Starting Position" else "${sans.size} plies played",
                        style = nfBody(11, FontWeight.Bold, NfColors.Lavender),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (sans.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                        SmallNavIconButton(NightfallIcons.Gameplay.FirstMove, "First move", onClick = onFirst, enabled = activePly > 0)
                        SmallNavIconButton(NightfallIcons.Gameplay.PrevMove, "Previous move", onClick = onPrev, enabled = activePly > 0)
                        SmallNavIconButton(NightfallIcons.Gameplay.NextMove, "Next move", onClick = onNext, enabled = activePly < sans.size)
                        SmallNavIconButton(NightfallIcons.Gameplay.LastMove, "Current position", onClick = onLast, enabled = activePly < sans.size)
                    }
                }
            }

            if (sans.isNotEmpty()) {
                if (expanded) {
                    val pairs = (sans.indices step 2).map { i ->
                        Triple(i / 2 + 1, i, i + 1)
                    }
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for ((moveNo, wIdx, bIdx) in pairs) {
                            Column(
                                Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(NfColors.Surface)
                                    .border(1.dp, NfColors.Border, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Text("$moveNo.", style = nfBody(10, FontWeight.Bold, NfColors.TextMuted))
                                MoveSanChip(sans[wIdx], moveTimes.getOrNull(wIdx), activePly == wIdx + 1, showMoveTimes) { onSelectPly(wIdx + 1) }
                                if (bIdx < sans.size) {
                                    MoveSanChip(sans[bIdx], moveTimes.getOrNull(bIdx), activePly == bIdx + 1, showMoveTimes) { onSelectPly(bIdx + 1) }
                                }
                            }
                        }
                    }
                } else {
                    LazyRow(
                        state = listState,
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        itemsIndexed(sans) { idx, san ->
                            val prefix = if (idx % 2 == 0) "${idx / 2 + 1}." else ""
                            MoveSanChip("$prefix$san", moveTimes.getOrNull(idx), activePly == idx + 1, showMoveTimes) { onSelectPly(idx + 1) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoveSanChip(
    label: String,
    moveTime: String?,
    selected: Boolean,
    showTime: Boolean,
    onClick: () -> Unit,
) {
    Column(
        Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) NfColors.ElectricPurple.copy(alpha = 0.24f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(
            label,
            style = nfBody(12, if (selected) FontWeight.Bold else FontWeight.Medium, if (selected) NfColors.Lavender else NfColors.TextPrimary),
        )
        if (showTime && moveTime != null) {
            Text(moveTime, style = nfBody(9, color = NfColors.TextMuted))
        }
    }
}

@Composable
private fun SmallNavIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    enabled: Boolean,
) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(30.dp)) {
        Icon(icon, contentDescription = description, tint = if (enabled) NfColors.TextPrimary else NfColors.TextMuted, modifier = Modifier.size(18.dp))
    }
}

@Composable
fun GameActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accent: Color = NfColors.ElectricPurple,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 44.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(NightfallDesignTokens.RadiusMd),
        colors = ButtonDefaults.buttonColors(
            containerColor = accent,
            contentColor = Color.White,
            disabledContainerColor = NfColors.SurfaceHigh,
            disabledContentColor = NfColors.TextMuted,
        ),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, style = nfBody(13, FontWeight.Bold, if (enabled) Color.White else NfColors.TextMuted), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun IconActionButton(
    icon: ImageVector,
    contentDescription: String,
    label: String? = null,
    onClick: () -> Unit,
    enabled: Boolean = true,
    active: Boolean = false,
    tint: Color = if (active) NfColors.ElectricPurple else NfColors.TextPrimary,
) {
    Column(
        modifier =
            Modifier
                .heightIn(min = NightfallDesignTokens.ActionButtonSize)
                .clip(RoundedCornerShape(10.dp))
                .background(if (active) NfColors.ElectricPurple.copy(alpha = 0.2f) else NfColors.SurfaceHigh)
                .border(1.dp, if (active) NfColors.ElectricPurple else NfColors.Border, RoundedCornerShape(10.dp))
                .clickable(enabled = enabled, onClick = onClick)
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .semantics { this.contentDescription = contentDescription },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = if (enabled) tint else NfColors.TextMuted, modifier = Modifier.size(19.dp))
        if (!label.isNullOrBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(label, style = nfBody(10, FontWeight.Bold, if (enabled) NfColors.TextSecondary else NfColors.TextMuted), maxLines = 1)
        }
    }
}

@Composable
fun MoveClassificationBadge(
    label: Label,
    showText: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val badgeColor = Color(label.color)
    Row(
        modifier =
            modifier
                .clip(RoundedCornerShape(NightfallDesignTokens.RadiusSm))
                .background(badgeColor.copy(alpha = 0.16f))
                .border(1.dp, badgeColor.copy(alpha = 0.6f), RoundedCornerShape(NightfallDesignTokens.RadiusSm))
                .padding(horizontal = 6.dp, vertical = 3.dp)
                .semantics { contentDescription = "Move classification: ${label.title}" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            Modifier.size(22.dp).clip(CircleShape).background(badgeColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = NightfallIcons.forClassification(label),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp),
            )
        }
        Text(label.symbol, style = nfDisplay(12, badgeColor))
        if (showText) {
            Text(label.title, style = nfBody(12, FontWeight.Bold, NfColors.TextPrimary), maxLines = 1)
        }
    }
}

@Composable
fun BoardThemeCard(
    theme: BoardTheme,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(86.dp)
            .clip(RoundedCornerShape(NightfallDesignTokens.RadiusMd))
            .background(if (selected) NfColors.ElectricPurple.copy(alpha = 0.18f) else NfColors.Surface)
            .border(if (selected) 2.dp else 1.dp, if (selected) NfColors.ElectricPurple else NfColors.Border, RoundedCornerShape(NightfallDesignTokens.RadiusMd))
            .clickable(onClick = onClick)
            .padding(8.dp)
            .semantics { contentDescription = "${theme.name} board theme" },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(62.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, NfColors.Border, RoundedCornerShape(8.dp)),
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val h = size.width / 2f
                drawRect(theme.light, Offset.Zero, Size(h, h))
                drawRect(theme.dark, Offset(h, 0f), Size(h, h))
                drawRect(theme.dark, Offset(0f, h), Size(h, h))
                drawRect(theme.light, Offset(h, h), Size(h, h))
                drawRect(theme.lastMoveTint, Offset(h, 0f), Size(h, h))
                drawCircle(theme.legalHintColor, radius = h * 0.18f, center = Offset(h * 0.5f, h * 1.5f))
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(theme.name, style = nfBody(11, if (selected) FontWeight.Bold else FontWeight.Medium, if (selected) NfColors.Lavender else NfColors.TextPrimary), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun PieceSetCard(
    pieceSet: PieceSet,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(104.dp)
            .clip(RoundedCornerShape(NightfallDesignTokens.RadiusMd))
            .background(if (selected) NfColors.ElectricPurple.copy(alpha = 0.2f) else NfColors.Surface)
            .border(if (selected) 2.dp else 1.dp, if (selected) NfColors.ElectricPurple else NfColors.Border, RoundedCornerShape(NightfallDesignTokens.RadiusMd))
            .clickable(onClick = onClick)
            .padding(8.dp)
            .semantics { contentDescription = "${pieceSet.name} piece set" },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(pieceSet.white[5]), contentDescription = null, modifier = Modifier.size(26.dp))
            Image(painterResource(pieceSet.white[4]), contentDescription = null, modifier = Modifier.size(26.dp))
            Image(painterResource(pieceSet.black[1]), contentDescription = null, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(pieceSet.name, style = nfBody(11, FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(pieceSet.styleTag.substringBefore("·").trim(), style = nfBody(9, color = NfColors.TextMuted), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun AssetPreviewCard(
    title: String,
    subtitle: String,
    licenseTag: String,
    preview: @Composable () -> Unit,
) {
    NightfallCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            preview()
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = nfDisplay(14))
                Text(subtitle, style = nfBody(12, color = NfColors.TextSecondary))
                Spacer(Modifier.height(4.dp))
                NightfallTag(licenseTag, NfColors.ElectricPurple)
            }
        }
    }
}
