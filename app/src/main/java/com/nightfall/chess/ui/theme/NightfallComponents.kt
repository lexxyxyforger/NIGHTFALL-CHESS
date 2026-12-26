package com.nightfall.chess.ui.theme

import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.customization.AvatarCatalog
import com.nightfall.chess.core.customization.CustomizationCatalog
import com.nightfall.chess.engine.NightfallBot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val localBitmapCache = LruCache<String, ImageBitmap>(24)

/** Original NIGHTFALL CHESS vector crest (no third-party or SonderChess marks). */
@Composable
fun NightfallEmblem(
    size: Dp = 44.dp,
    glow: Boolean = true,
) {
    val palette = NfColors.palette
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        if (glow) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.electricPurple.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(w / 2f, h / 2f),
                    radius = w * 0.58f,
                ),
            )
        }
        val shield =
            Path().apply {
                moveTo(w * 0.50f, h * 0.08f)
                lineTo(w * 0.86f, h * 0.24f)
                lineTo(w * 0.86f, h * 0.56f)
                cubicTo(w * 0.86f, h * 0.76f, w * 0.68f, h * 0.88f, w * 0.50f, h * 0.94f)
                cubicTo(w * 0.32f, h * 0.88f, w * 0.14f, h * 0.76f, w * 0.14f, h * 0.56f)
                lineTo(w * 0.14f, h * 0.24f)
                close()
            }
        drawPath(shield, palette.charcoal)
        drawPath(shield, palette.lavender.copy(alpha = 0.7f), style = Stroke(width = w * 0.035f))

        val knight =
            Path().apply {
                moveTo(w * 0.34f, h * 0.74f)
                lineTo(w * 0.68f, h * 0.74f)
                lineTo(w * 0.64f, h * 0.54f)
                lineTo(w * 0.70f, h * 0.40f)
                lineTo(w * 0.58f, h * 0.27f)
                lineTo(w * 0.52f, h * 0.19f)
                lineTo(w * 0.44f, h * 0.26f)
                lineTo(w * 0.30f, h * 0.34f)
                lineTo(w * 0.26f, h * 0.44f)
                lineTo(w * 0.35f, h * 0.49f)
                lineTo(w * 0.44f, h * 0.44f)
                lineTo(w * 0.39f, h * 0.58f)
                close()
            }
        drawPath(knight, Brush.linearGradient(listOf(palette.lavender, palette.electricPurple)))
        drawCircle(palette.obsidian, radius = w * 0.032f, center = Offset(w * 0.42f, h * 0.37f))
    }
}

@Composable
fun NightfallTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Surface(color = NfColors.Charcoal, tonalElevation = 0.dp) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when {
                navigationIcon != null -> {
                    navigationIcon()
                    Spacer(Modifier.width(4.dp))
                }
                onBack != null -> {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = NfColors.TextPrimary)
                    }
                }
                else -> {
                    Spacer(Modifier.width(6.dp))
                    NightfallEmblem(size = 32.dp, glow = false)
                    Spacer(Modifier.width(10.dp))
                }
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = nfDisplay(18), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, style = nfBody(12, color = NfColors.TextSecondary), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, content = actions)
        }
    }
}

@Composable
fun NightfallCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val border by animateColorAsState(
        targetValue = if (highlighted) NfColors.ElectricPurple else NfColors.Border,
        animationSpec = tween(200),
        label = "cardBorder",
    )
    val shape = RoundedCornerShape(if (NfColors.roundedCards) 16.dp else 6.dp)
    val haptics = LocalHapticFeedback.current
    Surface(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(shape)
                .then(
                    if (onClick != null) {
                        Modifier.clickable {
                            if (NfColors.hapticUi) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onClick()
                        }
                    } else {
                        Modifier
                    },
                ),
        color = NfColors.Surface,
        shape = shape,
        border = BorderStroke(1.dp, border),
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun NightfallPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 52.dp,
) {
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(if (NfColors.roundedCards) 14.dp else 6.dp)
    Button(
        onClick = {
            if (NfColors.hapticUi) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = height),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        shape = shape,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = NfColors.ElectricPurple,
                contentColor = Color.White,
                disabledContainerColor = NfColors.SurfaceHigh,
                disabledContentColor = NfColors.TextMuted,
            ),
    ) {
        Text(
            text = text,
            style = nfDisplay(15, if (enabled) Color.White else NfColors.TextMuted),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun NightfallSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 46.dp,
) {
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(if (NfColors.roundedCards) 12.dp else 6.dp)
    OutlinedButton(
        onClick = {
            if (NfColors.hapticUi) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        modifier = modifier.heightIn(min = height),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        shape = shape,
        border = BorderStroke(1.dp, if (enabled) NfColors.BorderAccent else NfColors.Border),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = NfColors.Lavender),
    ) {
        Text(
            text = text,
            style = nfBody(13, FontWeight.Bold, if (enabled) NfColors.Lavender else NfColors.TextMuted),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun NightfallPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .heightIn(min = 36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (selected) NfColors.ElectricPurple else NfColors.SurfaceHigh)
                .border(1.dp, if (selected) NfColors.Lavender.copy(alpha = 0.45f) else NfColors.Border, RoundedCornerShape(10.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = nfBody(12, FontWeight.Bold, if (selected) Color.White else NfColors.TextSecondary),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun NightfallTag(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .clip(RoundedCornerShape(8.dp))
                .background(color.copy(alpha = 0.16f))
                .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = nfBody(11, FontWeight.Bold, color),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun rememberLocalImageBitmap(uriString: String): ImageBitmap? {
    val context = LocalContext.current
    val decoded by produceState<ImageBitmap?>(initialValue = localBitmapCache.get(uriString), key1 = uriString) {
        if (uriString.isBlank()) {
            value = null
            return@produceState
        }
        localBitmapCache.get(uriString)?.let {
            value = it
            return@produceState
        }
        value =
            withContext(Dispatchers.IO) {
                runCatching {
                    val uri = Uri.parse(uriString)
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, bounds)
                    }
                    var sample = 1
                    while ((bounds.outWidth / sample) > 512 || (bounds.outHeight / sample) > 512) {
                        sample *= 2
                    }
                    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, opts)?.asImageBitmap()
                    }?.also { bmp ->
                        localBitmapCache.put(uriString, bmp)
                    }
                }.getOrNull()
            }
    }
    return decoded
}

@Composable
fun AvatarChip(
    avatarKey: String,
    username: String,
    size: Dp = 48.dp,
    frameId: String = "obsidian_edge",
    customUri: String = "",
    badgeEmoji: String? = null,
) {
    val avatarDef = AvatarCatalog.byId(avatarKey)
    val frame = CustomizationCatalog.frameById(frameId)
    val frameBrush = Brush.linearGradient(listOf(Color(frame.primaryHex), Color(frame.secondaryHex)))
    val customImg = rememberLocalImageBitmap(customUri)

    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(2.5.dp, frameBrush, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (customImg != null) {
                Image(
                    bitmap = customImg,
                    contentDescription = username,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                )
            } else {
                AvatarPortraitCanvas(
                    avatar = avatarDef,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                )
            }
        }
        val tag = badgeEmoji?.takeIf { it.isNotBlank() }
        if (tag != null && size >= 44.dp) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(NfColors.Charcoal)
                    .border(1.dp, Color(frame.primaryHex), CircleShape)
                    .padding(horizontal = 4.dp, vertical = 1.dp),
            ) {
                Text(tag, style = nfBody(10))
            }
        }
    }
}

@Composable
fun BotAvatarEmblem(
    bot: NightfallBot,
    size: Dp = 46.dp,
    customUriOverride: String = bot.customAvatarUri.orEmpty(),
) {
    val accent = Color(bot.accentHex)
    val customImg = rememberLocalImageBitmap(customUriOverride)
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(accent.copy(alpha = 0.34f), NfColors.SurfaceHigh),
                        ),
                    )
                    .border(1.5.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (customImg != null) {
                Image(
                    bitmap = customImg,
                    contentDescription = bot.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (bot.category.isAnime) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(bot.badgeEmoji, style = nfBody((size.value * 0.34f).toInt()))
                    Text(bot.emblemTag, style = nfDisplay((size.value * 0.24f).toInt().coerceAtLeast(9), accent))
                }
            } else {
                Text(bot.emblemTag, style = nfDisplay((size.value * 0.34f).toInt(), accent))
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    NightfallCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NightfallEmblem(size = 48.dp)
            Text(title, style = nfDisplay(17))
            Text(subtitle, style = nfBody(13, color = NfColors.TextSecondary))
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                NightfallSecondaryButton(actionLabel, onAction)
            }
        }
    }
}

@Composable
fun NightfallSectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = nfDisplay(16))
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = nfBody(11, color = NfColors.TextSecondary))
            }
        }
        if (actionLabel != null && onAction != null) {
            Text(
                actionLabel,
                style = nfBody(12, FontWeight.Bold, NfColors.ElectricPurple),
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onAction).padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
fun NightfallProgressBar(
    progress: Float,
    color: Color = NfColors.ElectricPurple,
    modifier: Modifier = Modifier,
) {
    LinearProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        modifier = modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
        color = color,
        trackColor = NfColors.SurfaceHigh,
    )
}

@Composable
fun NightfallLoadingState(
    message: String = "Analyzing locally…",
    modifier: Modifier = Modifier,
) {
    NightfallCard(modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.5.dp,
                color = NfColors.ElectricPurple,
            )
            Text(message, style = nfBody(13, FontWeight.Medium, NfColors.TextSecondary))
        }
    }
}
