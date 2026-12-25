package com.nightfall.chess.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.nightfall.chess.core.customization.AvatarCategory
import com.nightfall.chess.core.customization.AvatarProfileDef
import com.nightfall.chess.core.customization.ExpressionStyle
import com.nightfall.chess.core.customization.EyewearStyle
import com.nightfall.chess.core.customization.FacialFeature
import com.nightfall.chess.core.customization.HairStyle
import com.nightfall.chess.core.customization.OutfitStyle

/**
 * Anatomically proportioned portrait painter designed for human, anime, fantasy,
 * dark-luxury, minimalist, and chess-themed avatars with zero uncanny artifacts.
 */
@Composable
fun AvatarPortraitCanvas(
    avatar: AvatarProfileDef,
    modifier: Modifier = Modifier,
) {
    val bg1 = Color(avatar.bgHex1)
    val bg2 = Color(avatar.bgHex2)
    val skin = Color(avatar.skinHex)
    val skinShadow = Color(
        red = (skin.red * 0.82f),
        green = (skin.green * 0.78f),
        blue = (skin.blue * 0.76f),
        alpha = 1f,
    )
    val hair = Color(avatar.hairHex)
    val hairHighlight = Color(
        red = (hair.red + (1f - hair.red) * 0.16f),
        green = (hair.green + (1f - hair.green) * 0.16f),
        blue = (hair.blue + (1f - hair.blue) * 0.22f),
        alpha = 1f,
    )
    val outfit = Color(avatar.outfitHex)
    val accent = Color(avatar.accentHex)

    Box(modifier.clipToBounds()) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f

            // Studio gradient + subtle rim halo
            drawRect(Brush.radialGradient(listOf(bg2, bg1), Offset(cx, h * 0.4f), w * 0.75f))
            drawCircle(
                brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.22f), Color.Transparent), Offset(cx, h * 0.42f), w * 0.46f),
                radius = w * 0.46f,
                center = Offset(cx, h * 0.42f),
            )

            // Back hair layer (for long/wavy/hijab/bob)
            drawBackHair(avatar.hairStyle, w, h, cx, hair)

            // Shoulders & Outfit
            drawOutfit(avatar.outfitStyle, w, h, cx, outfit, accent, skinShadow)

            // Neck & soft chin shadow
            val neckW = if (avatar.wideJaw) w * 0.19f else w * 0.15f
            drawRoundRect(
                color = skinShadow,
                topLeft = Offset(cx - neckW * 0.5f, h * 0.57f),
                size = Size(neckW, h * 0.18f),
                cornerRadius = CornerRadius(neckW * 0.4f, neckW * 0.4f),
            )

            // Ears
            val headW = if (avatar.wideJaw) w * 0.36f else w * 0.33f
            val headCy = h * 0.44f
            val headH = h * 0.36f
            drawCircle(skinShadow, radius = w * 0.042f, center = Offset(cx - headW * 0.51f, headCy + h * 0.02f))
            drawCircle(skinShadow, radius = w * 0.042f, center = Offset(cx + headW * 0.51f, headCy + h * 0.02f))

            // Sculpted cranium & natural jaw contour
            val headPath = Path().apply {
                val topY = headCy - headH * 0.54f
                val cheekY = headCy + headH * 0.06f
                val chinY = headCy + headH * 0.52f
                val jawW = if (avatar.wideJaw) headW * 0.42f else headW * 0.34f
                moveTo(cx, topY)
                cubicTo(cx + headW * 0.56f, topY, cx + headW * 0.54f, cheekY, cx + jawW, chinY - h * 0.045f)
                cubicTo(cx + jawW * 0.55f, chinY + h * 0.01f, cx - jawW * 0.55f, chinY + h * 0.01f, cx - jawW, chinY - h * 0.045f)
                cubicTo(cx - headW * 0.54f, cheekY, cx - headW * 0.56f, topY, cx, topY)
                close()
            }
            drawPath(headPath, skin)

            if (avatar.category == AvatarCategory.CHESS_THEMED) {
                drawChessCrownAccent(w, h, cx, accent)
            }

            // Balanced natural facial features
            drawEyesAndBrows(avatar, w, h, cx, headW, headCy, hair)
            drawNoseAndMouth(avatar, w, h, cx, headCy, skinShadow)
            drawFacialExtras(avatar, w, h, cx, headW, headCy, hair, accent)
            drawEyewear(avatar.eyewear, w, h, cx, headW, headCy, accent)

            // Front hair layer / bangs / hairline
            drawFrontHair(avatar.hairStyle, w, h, cx, headW, headCy, hair, hairHighlight, accent)
        }
    }
}

private fun DrawScope.drawBackHair(style: HairStyle, w: Float, h: Float, cx: Float, hair: Color) {
    when (style) {
        HairStyle.WAVY_LONG -> {
            drawOval(hair, Offset(cx - w * 0.25f, h * 0.19f), Size(w * 0.50f, h * 0.55f))
        }
        HairStyle.BOB_CUT -> {
            drawRoundRect(hair, Offset(cx - w * 0.24f, h * 0.19f), Size(w * 0.48f, h * 0.40f), CornerRadius(w * 0.20f, w * 0.20f))
        }
        HairStyle.HIGH_BUN -> {
            drawCircle(hair, radius = w * 0.11f, center = Offset(cx, h * 0.16f))
            drawCircle(hair, radius = w * 0.20f, center = Offset(cx, h * 0.36f))
        }
        HairStyle.BRAIDS -> {
            drawRoundRect(hair, Offset(cx - w * 0.22f, h * 0.23f), Size(w * 0.08f, h * 0.46f), CornerRadius(12f, 12f))
            drawRoundRect(hair, Offset(cx + w * 0.14f, h * 0.23f), Size(w * 0.08f, h * 0.46f), CornerRadius(12f, 12f))
        }
        HairStyle.HIJAB_DRAPE -> {
            val shawl = Path().apply {
                moveTo(cx - w * 0.28f, h * 0.85f)
                cubicTo(cx - w * 0.30f, h * 0.20f, cx + w * 0.30f, h * 0.20f, cx + w * 0.28f, h * 0.85f)
                close()
            }
            drawPath(shawl, hair)
        }
        else -> Unit
    }
}

private fun DrawScope.drawOutfit(
    style: OutfitStyle,
    w: Float,
    h: Float,
    cx: Float,
    outfit: Color,
    accent: Color,
    skinShadow: Color,
) {
    val body = Path().apply {
        moveTo(w * 0.14f, h)
        cubicTo(w * 0.16f, h * 0.72f, cx - w * 0.18f, h * 0.70f, cx, h * 0.70f)
        cubicTo(cx + w * 0.18f, h * 0.70f, w * 0.84f, h * 0.72f, w * 0.86f, h)
        close()
    }
    drawPath(body, outfit)
    when (style) {
        OutfitStyle.SUIT_TIE -> {
            val shirt = Path().apply {
                moveTo(cx - w * 0.09f, h * 0.71f)
                lineTo(cx + w * 0.09f, h * 0.71f)
                lineTo(cx, h * 0.92f)
                close()
            }
            drawPath(shirt, Color(0xFFF1F5F9))
            drawLine(accent, Offset(cx, h * 0.74f), Offset(cx, h * 0.96f), strokeWidth = w * 0.036f, cap = StrokeCap.Round)
        }
        OutfitStyle.BLAZER_TURTLENECK -> {
            drawRoundRect(
                Color(0xFF1E293B),
                Offset(cx - w * 0.095f, h * 0.68f),
                Size(w * 0.19f, h * 0.14f),
                CornerRadius(w * 0.05f, w * 0.05f),
            )
            drawLine(accent.copy(alpha = 0.7f), Offset(cx - w * 0.14f, h * 0.73f), Offset(cx - w * 0.04f, h), 2.5f)
            drawLine(accent.copy(alpha = 0.7f), Offset(cx + w * 0.14f, h * 0.73f), Offset(cx + w * 0.04f, h), 2.5f)
        }
        OutfitStyle.COLLARED_SHIRT -> {
            drawPath(
                Path().apply {
                    moveTo(cx - w * 0.10f, h * 0.70f); lineTo(cx, h * 0.80f); lineTo(cx + w * 0.10f, h * 0.70f); close()
                },
                skinShadow.copy(alpha = 0.45f),
            )
        }
        OutfitStyle.HOODIE -> {
            drawArc(
                color = accent.copy(alpha = 0.75f),
                startAngle = 10f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.14f, h * 0.65f),
                size = Size(w * 0.28f, h * 0.16f),
                style = Stroke(width = w * 0.028f, cap = StrokeCap.Round),
            )
        }
        OutfitStyle.ACADEMY_UNIFORM, OutfitStyle.ARMOR_CLOAK -> {
            drawLine(accent, Offset(cx - w * 0.16f, h * 0.74f), Offset(cx + w * 0.16f, h * 0.74f), strokeWidth = 3f)
            drawPath(
                Path().apply {
                    moveTo(cx - w * 0.11f, h * 0.72f); lineTo(cx, h * 0.88f); lineTo(cx + w * 0.11f, h * 0.72f)
                },
                accent.copy(alpha = 0.65f),
                style = Stroke(width = 2.4f),
            )
        }
        else -> Unit
    }
}

private fun DrawScope.drawEyesAndBrows(
    avatar: AvatarProfileDef,
    w: Float,
    h: Float,
    cx: Float,
    headW: Float,
    headCy: Float,
    hair: Color,
) {
    val eyeY = headCy + h * 0.005f
    val dx = headW * 0.21f
    val eyeRx = if (avatar.category == AvatarCategory.ANIME_INSPIRED) w * 0.036f else w * 0.027f
    val eyeRy = if (avatar.category == AvatarCategory.ANIME_INSPIRED) h * 0.025f else h * 0.017f
    val iris = Color(0xFF1E222D)

    for (sign in listOf(-1f, 1f)) {
        val ex = cx + sign * dx
        // Sclera soft oval
        drawOval(Color(0xFFFDFCFA), Offset(ex - eyeRx, eyeY - eyeRy), Size(eyeRx * 2f, eyeRy * 2f))
        // Centered iris + natural catchlight
        val ir = eyeRy * 0.92f
        drawCircle(iris, radius = ir, center = Offset(ex, eyeY))
        drawCircle(Color.White.copy(alpha = 0.85f), radius = ir * 0.34f, center = Offset(ex - ir * 0.28f, eyeY - ir * 0.28f))
        // Clean upper lash arc
        drawLine(Color(0xFF1A1920), Offset(ex - eyeRx, eyeY - eyeRy * 0.3f), Offset(ex + eyeRx, eyeY - eyeRy * 0.3f), strokeWidth = 2.1f, cap = StrokeCap.Round)

        // Proportioned eyebrow
        val browY = eyeY - h * 0.042f
        val slant = when (avatar.expression) {
            ExpressionStyle.FOCUSED -> sign * h * 0.007f
            ExpressionStyle.WARM, ExpressionStyle.CONFIDENT_SMILE -> -sign * h * 0.005f
            else -> 0f
        }
        drawLine(
            hair,
            Offset(ex - eyeRx * 1.1f, browY - slant),
            Offset(ex + eyeRx * 1.1f, browY + slant),
            strokeWidth = 2.6f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawNoseAndMouth(
    avatar: AvatarProfileDef,
    w: Float,
    h: Float,
    cx: Float,
    headCy: Float,
    skinShadow: Color,
) {
    // Subtle nose contour
    val noseBottom = headCy + h * 0.075f
    drawLine(skinShadow, Offset(cx, headCy + h * 0.018f), Offset(cx - w * 0.012f, noseBottom), strokeWidth = 1.8f, cap = StrokeCap.Round)
    drawLine(skinShadow, Offset(cx - w * 0.014f, noseBottom), Offset(cx + w * 0.016f, noseBottom - h * 0.004f), strokeWidth = 1.8f, cap = StrokeCap.Round)

    // Expression mouth
    val my = headCy + h * 0.125f
    val mw = w * 0.072f
    val curve = when (avatar.expression) {
        ExpressionStyle.CONFIDENT_SMILE -> h * 0.022f
        ExpressionStyle.WARM, ExpressionStyle.SERENE -> h * 0.015f
        ExpressionStyle.FOCUSED -> h * 0.003f
        ExpressionStyle.CALM -> h * 0.007f
    }
    val mouthPath = Path().apply {
        moveTo(cx - mw, my)
        cubicTo(cx - mw * 0.4f, my + curve, cx + mw * 0.4f, my + curve, cx + mw, my)
    }
    drawPath(mouthPath, Color(0xFF7F453E), style = Stroke(width = 2.4f, cap = StrokeCap.Round))
}

private fun DrawScope.drawFacialExtras(
    avatar: AvatarProfileDef,
    w: Float,
    h: Float,
    cx: Float,
    headW: Float,
    headCy: Float,
    hair: Color,
    accent: Color,
) {
    when (avatar.feature) {
        FacialFeature.STUBBLE -> {
            drawArc(
                hair.copy(alpha = 0.22f), 15f, 150f, false,
                Offset(cx - headW * 0.34f, headCy + h * 0.03f), Size(headW * 0.68f, h * 0.16f),
                style = Stroke(width = h * 0.025f, cap = StrokeCap.Round),
            )
        }
        FacialFeature.FULL_BEARD -> {
            val beard = Path().apply {
                moveTo(cx - headW * 0.38f, headCy + h * 0.06f)
                cubicTo(cx - headW * 0.36f, headCy + h * 0.22f, cx + headW * 0.36f, headCy + h * 0.22f, cx + headW * 0.38f, headCy + h * 0.06f)
                lineTo(cx + headW * 0.22f, headCy + h * 0.11f)
                lineTo(cx - headW * 0.22f, headCy + h * 0.11f)
                close()
            }
            drawPath(beard, hair.copy(alpha = 0.88f))
        }
        FacialFeature.GOATEE -> {
            drawOval(hair.copy(alpha = 0.85f), Offset(cx - w * 0.045f, headCy + h * 0.14f), Size(w * 0.09f, h * 0.055f))
        }
        FacialFeature.FRECKLES -> {
            for (dx in listOf(-0.18f, -0.14f, 0.14f, 0.18f)) {
                drawCircle(Color(0xFF9C5B42).copy(alpha = 0.55f), 1.6f, Offset(cx + headW * dx, headCy + h * 0.05f))
            }
        }
        FacialFeature.BEAUTY_MARK -> {
            drawCircle(Color(0xFF2D1E1B), 1.9f, Offset(cx + headW * 0.16f, headCy + h * 0.09f))
        }
        FacialFeature.SCAR -> {
            drawLine(accent.copy(alpha = 0.8f), Offset(cx + headW * 0.16f, headCy - h * 0.04f), Offset(cx + headW * 0.26f, headCy + h * 0.06f), 2f)
        }
        FacialFeature.NONE -> Unit
    }
}

private fun DrawScope.drawEyewear(style: EyewearStyle, w: Float, h: Float, cx: Float, headW: Float, headCy: Float, accent: Color) {
    val eyeY = headCy + h * 0.005f
    val dx = headW * 0.21f
    when (style) {
        EyewearStyle.ROUND -> {
            val r = w * 0.058f
            drawCircle(Color(0xFFE2E8F0), r, Offset(cx - dx, eyeY), style = Stroke(2.2f))
            drawCircle(Color(0xFFE2E8F0), r, Offset(cx + dx, eyeY), style = Stroke(2.2f))
            drawLine(Color(0xFFE2E8F0), Offset(cx - dx + r, eyeY), Offset(cx + dx - r, eyeY), 2f)
        }
        EyewearStyle.RECTANGLE, EyewearStyle.HALF_RIM -> {
            val bw = w * 0.115f
            val bh = h * 0.062f
            drawRoundRect(Color(0xFFCBD5E1), Offset(cx - dx - bw * 0.5f, eyeY - bh * 0.5f), Size(bw, bh), CornerRadius(6f, 6f), style = Stroke(2.2f))
            drawRoundRect(Color(0xFFCBD5E1), Offset(cx + dx - bw * 0.5f, eyeY - bh * 0.5f), Size(bw, bh), CornerRadius(6f, 6f), style = Stroke(2.2f))
            drawLine(Color(0xFFCBD5E1), Offset(cx - dx + bw * 0.5f, eyeY), Offset(cx + dx - bw * 0.5f, eyeY), 2f)
        }
        EyewearStyle.VISOR -> {
            drawRoundRect(accent.copy(alpha = 0.6f), Offset(cx - headW * 0.42f, eyeY - h * 0.032f), Size(headW * 0.84f, h * 0.064f), CornerRadius(12f, 12f))
        }
        EyewearStyle.NONE -> Unit
    }
}

private fun DrawScope.drawFrontHair(
    style: HairStyle,
    w: Float,
    h: Float,
    cx: Float,
    headW: Float,
    headCy: Float,
    hair: Color,
    highlight: Color,
    accent: Color,
) {
    val top = headCy - h * 0.21f
    when (style) {
        HairStyle.SHORT_FADE, HairStyle.BUZZ -> {
            drawArc(hair, 180f, 180f, true, Offset(cx - headW * 0.53f, top), Size(headW * 1.06f, h * 0.22f))
        }
        HairStyle.SIDE_PART -> {
            val path = Path().apply {
                moveTo(cx - headW * 0.54f, headCy - h * 0.05f)
                cubicTo(cx - headW * 0.55f, top - h * 0.03f, cx + headW * 0.55f, top - h * 0.03f, cx + headW * 0.54f, headCy - h * 0.05f)
                cubicTo(cx + headW * 0.2f, top + h * 0.08f, cx - headW * 0.1f, top + h * 0.06f, cx - headW * 0.54f, headCy - h * 0.05f)
                close()
            }
            drawPath(path, hair)
            drawLine(highlight, Offset(cx - headW * 0.22f, top + h * 0.03f), Offset(cx + headW * 0.3f, top + h * 0.04f), 2.2f, StrokeCap.Round)
        }
        HairStyle.CURLY_TOP -> {
            for (i in -3..3) {
                drawCircle(hair, radius = w * 0.068f, center = Offset(cx + i * w * 0.048f, top + h * 0.055f))
            }
        }
        HairStyle.SPIKED_ANIME -> {
            val spikes = Path().apply {
                moveTo(cx - headW * 0.55f, headCy - h * 0.04f)
                lineTo(cx - headW * 0.62f, top)
                lineTo(cx - headW * 0.25f, top + h * 0.02f)
                lineTo(cx - headW * 0.15f, top - h * 0.06f)
                lineTo(cx + headW * 0.05f, top + h * 0.03f)
                lineTo(cx + headW * 0.28f, top - h * 0.05f)
                lineTo(cx + headW * 0.58f, top + h * 0.02f)
                lineTo(cx + headW * 0.54f, headCy - h * 0.04f)
                close()
            }
            drawPath(spikes, hair)
        }
        HairStyle.SWEEPING_BANGS, HairStyle.BOB_CUT, HairStyle.WAVY_LONG, HairStyle.HIGH_BUN, HairStyle.BRAIDS -> {
            val dome = Path().apply {
                moveTo(cx - headW * 0.56f, headCy - h * 0.02f)
                cubicTo(cx - headW * 0.56f, top - h * 0.04f, cx + headW * 0.56f, top - h * 0.04f, cx + headW * 0.56f, headCy - h * 0.02f)
                cubicTo(cx + headW * 0.22f, top + h * 0.12f, cx - headW * 0.22f, top + h * 0.12f, cx - headW * 0.56f, headCy - h * 0.02f)
                close()
            }
            drawPath(dome, hair)
        }
        HairStyle.HIJAB_DRAPE -> {
            drawArc(hair, 175f, 190f, false, Offset(cx - headW * 0.58f, top - h * 0.01f), Size(headW * 1.16f, h * 0.36f), style = Stroke(w * 0.065f))
        }
        HairStyle.CROWN_SILHOUETTE -> {
            val crown = Path().apply {
                moveTo(cx - headW * 0.42f, top + h * 0.05f)
                lineTo(cx + headW * 0.42f, top + h * 0.05f)
                lineTo(cx + headW * 0.48f, top - h * 0.05f)
                lineTo(cx + headW * 0.20f, top)
                lineTo(cx, top - h * 0.08f)
                lineTo(cx - headW * 0.20f, top)
                lineTo(cx - headW * 0.48f, top - h * 0.05f)
                close()
            }
            drawPath(crown, accent)
        }
    }
}

private fun DrawScope.drawChessCrownAccent(w: Float, h: Float, cx: Float, accent: Color) {
    drawCircle(accent.copy(alpha = 0.28f), radius = w * 0.44f, center = Offset(cx, h * 0.48f), style = Stroke(2f))
}
