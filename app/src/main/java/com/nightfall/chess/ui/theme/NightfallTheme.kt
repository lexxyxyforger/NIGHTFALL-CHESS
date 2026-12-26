package com.nightfall.chess.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import com.nightfall.chess.R
import com.nightfall.chess.data.local.prefs.BackgroundStyle
import com.nightfall.chess.data.local.prefs.ThemeMode
import com.nightfall.chess.data.local.prefs.UiDensity
import com.nightfall.chess.data.local.prefs.UserSettings

/** Theme-aware color token set. Light and dark palettes share the same roles. */
data class NfPalette(
    val obsidian: Color,
    val charcoal: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val border: Color,
    val borderAccent: Color,
    val electricPurple: Color,
    val neonViolet: Color,
    val lavender: Color,
    val deepViolet: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val emerald: Color,
    val cyan: Color,
    val amber: Color,
    val crimson: Color,
    val evalWhite: Color,
    val evalBlack: Color,
    val arrowBest: Color,
    val arrowThreat: Color,
) {
    companion object {
        val Dark =
            NfPalette(
                obsidian = Color(0xFF0B0B10),
                charcoal = Color(0xFF14141D),
                surface = Color(0xFF1B1B27),
                surfaceHigh = Color(0xFF252536),
                border = Color(0xFF2E2E44),
                borderAccent = Color(0xFF5B3FA6),
                electricPurple = Color(0xFF8B5CF6),
                neonViolet = Color(0xFFA855F7),
                lavender = Color(0xFFC4B5FD),
                deepViolet = Color(0xFF3B1F7A),
                textPrimary = Color(0xFFF5F3FF),
                textSecondary = Color(0xFFA8A6BD),
                textMuted = Color(0xFF6F6D85),
                emerald = Color(0xFF10B981),
                cyan = Color(0xFF22D3EE),
                amber = Color(0xFFF59E0B),
                crimson = Color(0xFFEF4444),
                evalWhite = Color(0xFFF5F3FF),
                evalBlack = Color(0xFF1F1D2B),
                arrowBest = Color(0xCC8B5CF6),
                arrowThreat = Color(0xCCF59E0B),
            )

        val Light =
            NfPalette(
                obsidian = Color(0xFFF4F2FA),
                charcoal = Color(0xFFFFFFFF),
                surface = Color(0xFFFFFFFF),
                surfaceHigh = Color(0xFFECE8F6),
                border = Color(0xFFD8D3E6),
                borderAccent = Color(0xFF7C5CE0),
                electricPurple = Color(0xFF6D4AE0),
                neonViolet = Color(0xFF7C3AED),
                lavender = Color(0xFF5B3FD6),
                deepViolet = Color(0xFFE4DDFB),
                textPrimary = Color(0xFF1A1726),
                textSecondary = Color(0xFF5B566E),
                textMuted = Color(0xFF8B869D),
                emerald = Color(0xFF047857),
                cyan = Color(0xFF0E7490),
                amber = Color(0xFFB45309),
                crimson = Color(0xFFDC2626),
                evalWhite = Color(0xFFFFFFFF),
                evalBlack = Color(0xFF2B2838),
                arrowBest = Color(0xCC6D4AE0),
                arrowThreat = Color(0xCCB45309),
            )

        val Amoled =
            Dark.copy(
                obsidian = Color.Black,
                charcoal = Color(0xFF06060A),
                surface = Color(0xFF0E0E16),
                surfaceHigh = Color(0xFF171722),
                border = Color(0xFF28283B),
            )
    }
}

/**
 * Global color tokens read by every composable. The active palette is swapped by
 * [NightfallTheme] and the whole tree is re-keyed so every reader recomposes.
 */
object NfColors {
    var palette: NfPalette = NfPalette.Dark
    var boldBody: Boolean = false
    var roundedCards: Boolean = true
    var hapticUi: Boolean = true

    val Obsidian: Color get() = palette.obsidian
    val Charcoal: Color get() = palette.charcoal
    val Surface: Color get() = palette.surface
    val SurfaceHigh: Color get() = palette.surfaceHigh
    val Border: Color get() = palette.border
    val BorderAccent: Color get() = palette.borderAccent

    val ElectricPurple: Color get() = palette.electricPurple
    val NeonViolet: Color get() = palette.neonViolet
    val Lavender: Color get() = palette.lavender
    val DeepViolet: Color get() = palette.deepViolet

    val TextPrimary: Color get() = palette.textPrimary
    val TextSecondary: Color get() = palette.textSecondary
    val TextMuted: Color get() = palette.textMuted

    val Emerald: Color get() = palette.emerald
    val Cyan: Color get() = palette.cyan
    val Amber: Color get() = palette.amber
    val Crimson: Color get() = palette.crimson

    val EvalWhite: Color get() = palette.evalWhite
    val EvalBlack: Color get() = palette.evalBlack
    val ArrowBest: Color get() = palette.arrowBest
    val ArrowThreat: Color get() = palette.arrowThreat
}

val DisplayFont =
    FontFamily(
        Font(R.font.montserrat_bold, FontWeight.Bold),
        Font(R.font.montserrat_extrabold, FontWeight.ExtraBold),
    )

val BodyFont =
    FontFamily(
        Font(R.font.roboto_regular, FontWeight.Normal),
        Font(R.font.roboto_medium, FontWeight.Medium),
        Font(R.font.roboto_bold, FontWeight.Bold),
    )

fun nfDisplay(size: Int, color: Color = NfColors.TextPrimary, weight: FontWeight = FontWeight.Bold): TextStyle =
    TextStyle(fontFamily = DisplayFont, fontWeight = weight, fontSize = size.sp, color = color, letterSpacing = (-0.3).sp)

fun nfBody(size: Int, weight: FontWeight = FontWeight.Normal, color: Color = NfColors.TextPrimary): TextStyle {
    val effWeight =
        if (NfColors.boldBody && weight == FontWeight.Normal) FontWeight.SemiBold
        else if (NfColors.boldBody && weight == FontWeight.Medium) FontWeight.Bold
        else weight
    return TextStyle(fontFamily = BodyFont, fontWeight = effWeight, fontSize = size.sp, color = color, lineHeight = (size * 1.35f).sp)
}

private fun NfPalette.highContrastDark(): NfPalette =
    copy(
        obsidian = Color(0xFF000000),
        charcoal = Color(0xFF0A0A0F),
        surface = Color(0xFF14141C),
        surfaceHigh = Color(0xFF242433),
        border = Color(0xFF8A8AA3),
        electricPurple = Color(0xFFA78BFA),
        lavender = Color(0xFFDDD6FE),
        textPrimary = Color.White,
        textSecondary = Color(0xFFE2E0F0),
        textMuted = Color(0xFFB8B5CC),
        emerald = Color(0xFF34D399),
        cyan = Color(0xFF67E8F9),
        amber = Color(0xFFFBBF24),
        crimson = Color(0xFFF87171),
    )

private fun NfPalette.highContrastLight(): NfPalette =
    copy(
        obsidian = Color.White,
        charcoal = Color.White,
        surface = Color.White,
        surfaceHigh = Color(0xFFF0EDF8),
        border = Color(0xFF3F3A52),
        electricPurple = Color(0xFF4C1D95),
        lavender = Color(0xFF4C1D95),
        textPrimary = Color.Black,
        textSecondary = Color(0xFF2B2738),
        textMuted = Color(0xFF4A445C),
        emerald = Color(0xFF065F46),
        cyan = Color(0xFF0E566A),
        amber = Color(0xFF92400E),
        crimson = Color(0xFFB91C1C),
    )

/** Resolves the user's theme preference (including follow-system) to a concrete palette. */
@Composable
fun resolvePalette(settings: UserSettings): NfPalette {
    val modeBase =
        when (settings.themeMode) {
            ThemeMode.LIGHT -> NfPalette.Light
            ThemeMode.DARK -> NfPalette.Dark
            ThemeMode.AMOLED -> NfPalette.Amoled
            ThemeMode.SYSTEM -> if (isSystemInDarkTheme()) NfPalette.Dark else NfPalette.Light
        }
    val high =
        if (!settings.highContrast) modeBase
        else if (modeBase === NfPalette.Dark) modeBase.highContrastDark() else modeBase.highContrastLight()
    val customAccent = settings.accentColorHex
    if (customAccent == 0xFF8B5CF6L || settings.highContrast) return high
    val accentCol = Color(customAccent)
    val accentSoft =
        if (high.obsidian.luminance() < 0.5f) {
            Color(
                red = (accentCol.red + 0.35f).coerceAtMost(1f),
                green = (accentCol.green + 0.35f).coerceAtMost(1f),
                blue = (accentCol.blue + 0.35f).coerceAtMost(1f),
            )
        } else {
            accentCol.copy(alpha = 0.85f)
        }
    return high.copy(electricPurple = accentCol, neonViolet = accentCol, lavender = accentSoft, borderAccent = accentCol)
}

val LocalNightfallBackground = staticCompositionLocalOf<Brush?> { null }

/** Applies the persisted root background (solid or gradient) behind every screen. */
@Composable
fun Modifier.nightfallBackground(): Modifier {
    val brush = LocalNightfallBackground.current
    return if (brush != null) background(brush) else background(NfColors.Obsidian)
}

@Composable
fun NightfallTheme(
    settings: UserSettings = UserSettings(),
    content: @Composable () -> Unit,
) {
    val palette = resolvePalette(settings)
    val isDark = palette.obsidian.luminance() < 0.5f
    NfColors.palette = palette
    NfColors.boldBody = settings.boldText
    NfColors.roundedCards = settings.roundedCards
    NfColors.hapticUi = settings.hapticFeedback && settings.hapticUiFeedback

    val density = LocalDensity.current
    val fontScale =
        density.fontScale *
            settings.fontScaleMultiplier *
            (if (settings.largeText) 1.15f else 1f)
    val densityScale =
        when (settings.uiDensity) {
            UiDensity.COMFORTABLE -> 1.04f
            UiDensity.STANDARD -> 1.0f
            UiDensity.COMPACT -> 0.90f
        }

    key(
        settings.themeMode,
        settings.backgroundStyle,
        settings.highContrast,
        settings.largeText,
        settings.fontScaleMultiplier,
        settings.boldText,
        settings.roundedCards,
        settings.uiDensity,
        settings.accentColorHex,
    ) {
        CompositionLocalProvider(
            LocalDensity provides Density(density.density * densityScale, fontScale),
            LocalNightfallBackground provides settings.backgroundBrush(),
        ) {
            MaterialTheme(
                colorScheme =
                    if (isDark) {
                        darkColorScheme(
                            primary = palette.electricPurple,
                            onPrimary = palette.textPrimary,
                            secondary = palette.lavender,
                            onSecondary = palette.obsidian,
                            tertiary = palette.neonViolet,
                            background = palette.obsidian,
                            onBackground = palette.textPrimary,
                            surface = palette.charcoal,
                            onSurface = palette.textPrimary,
                            surfaceVariant = palette.surface,
                            onSurfaceVariant = palette.textSecondary,
                            outline = palette.border,
                            error = palette.crimson,
                        )
                    } else {
                        lightColorScheme(
                            primary = palette.electricPurple,
                            onPrimary = Color.White,
                            secondary = palette.lavender,
                            onSecondary = Color.White,
                            tertiary = palette.neonViolet,
                            background = palette.obsidian,
                            onBackground = palette.textPrimary,
                            surface = palette.charcoal,
                            onSurface = palette.textPrimary,
                            surfaceVariant = palette.surface,
                            onSurfaceVariant = palette.textSecondary,
                            outline = palette.border,
                            error = palette.crimson,
                        )
                    },
                typography =
                    Typography().let { t ->
                        t.copy(
                            headlineMedium = nfDisplay(24),
                            titleLarge = nfDisplay(20),
                            titleMedium = nfBody(16, FontWeight.Bold),
                            bodyLarge = nfBody(15),
                            bodyMedium = nfBody(14, color = NfColors.TextSecondary),
                            labelLarge = nfBody(14, FontWeight.Bold),
                            labelSmall = nfBody(11, FontWeight.Medium, NfColors.TextMuted),
                        )
                    },
                content = content,
            )
        }
    }
}

/** Applies the user's background preference to full-screen roots. */
fun UserSettings.backgroundBrush(): Brush {
    val base = NfColors.Obsidian
    return when (backgroundStyle) {
        BackgroundStyle.GRADIENT ->
            Brush.verticalGradient(
                listOf(base, NfColors.Charcoal, NfColors.DeepViolet.copy(alpha = 0.35f)),
            )
        BackgroundStyle.ACCENT_WASH ->
            Brush.verticalGradient(
                listOf(base, NfColors.ElectricPurple.copy(alpha = 0.18f), NfColors.Charcoal),
            )
        BackgroundStyle.SOLID -> Brush.linearGradient(listOf(base, base))
    }
}

/** Effective board animation speed after reduced-motion preference. */
fun UserSettings.effectiveAnimationSpeed(): Int = if (reduceMotion) 0 else animationSpeed
