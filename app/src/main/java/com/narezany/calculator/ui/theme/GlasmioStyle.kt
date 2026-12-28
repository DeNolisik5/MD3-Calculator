package com.narezany.calculator.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Glasmio (iOS 27 Liquid Glass) design tokens, recreated natively in Compose.
 *
 * Values follow NEORUAA/Glasmio v0.1.7 (GlasmioTheme.kt, GlassTokens.kt,
 * GlasmioTypography.kt, design-reference.md): iOS light/dark semantic colours,
 * continuous-curvature radii, SF-like type tracking and the layered glass look
 * (translucent tint, top specular sheen, gradient stroke and soft shadow).
 */
@Immutable
data class GlassColors(
    val isDark: Boolean,
    val accent: Color,
    val content: Color,
    val secondaryContent: Color,
    val container: Color,
    val prominentContainer: Color,
    val subtleStroke: Color,
    val groupedBackground: Color,
    val elevatedBackground: Color,
    val separator: Color,
    val tertiaryContent: Color,
    val destructive: Color,
)

/** iOS segmented-control track tint (Glasmio `segmentedControlBackground`). */
val GlassColors.segmentedControlBackground: Color
    get() = if (isDark) Color.White.copy(alpha = 0.12f) else Color(0x1F767680)

/** UIKit resolved semantic grays for nested filled controls. */
val GlassColors.systemGray4: Color
    get() = if (isDark) Color(0xFF3A3A3C) else Color(0xFFD1D1D6)

val GlassColors.systemGray5: Color
    get() = if (isDark) Color(0xFF2C2C2E) else Color(0xFFE5E5EA)

/** iOS switch: green when on, system gray track when off. */
val GlassColors.switchOn: Color
    get() = if (isDark) Color(0xFF30D158) else Color(0xFF34C759)

val GlassColors.switchTrackOff: Color
    get() = if (isDark) Color(0xFF59595E) else Color(0xFFC5C5C7)

/** iOS calculator operator tint. */
val GlassColors.calculatorOrange: Color
    get() = if (isDark) Color(0xFFFF9F0A) else Color(0xFFFF9500)

fun defaultGlassColors(
    isDark: Boolean,
    accent: Color = if (isDark) Color(0xFF0091FF) else Color(0xFF0088FF),
): GlassColors = GlassColors(
    isDark = isDark,
    accent = accent,
    content = if (isDark) Color.White else Color.Black,
    secondaryContent = if (isDark) Color(0xB2EBEBF5) else Color.Black.copy(alpha = 0.58f),
    container = if (isDark) Color(0xFF1C1C1E).copy(alpha = 0.54f) else Color(0xFFF8F8FA).copy(alpha = 0.64f),
    prominentContainer = accent.copy(alpha = if (isDark) 0.76f else 0.84f),
    subtleStroke = if (isDark) Color(0x2BFFFFFF) else Color.White.copy(alpha = 0.64f),
    groupedBackground = if (isDark) Color.Black else Color(0xFFF2F2F6),
    elevatedBackground = if (isDark) Color(0xFF1C1C1E) else Color.White,
    separator = if (isDark) Color(0x2BFFFFFF) else Color(0xFFE6E6E6),
    tertiaryContent = if (isDark) Color(0x4DEBEBF5) else Color(0x4D3C3C43),
    destructive = if (isDark) Color(0xFFFF4245) else Color(0xFFFF383C),
)

val LocalGlassColors = staticCompositionLocalOf { defaultGlassColors(isDark = false) }

/** Glasmio maps Apple's semantic type styles onto Material roles. */
private fun iosTextStyle(
    size: Int,
    lineHeight: Int,
    weight: Int,
    tracking: Float,
    italic: Boolean = false,
): TextStyle = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = FontWeight(weight),
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = tracking.sp,
    fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
)

/** iOS Large Dynamic Type metrics and weights from GlasmioTypography.kt. */
val GlasmioTypography = Typography(
    displayLarge = iosTextStyle(34, 41, 700, 0.40f),
    displayMedium = iosTextStyle(28, 34, 700, 0.38f),
    displaySmall = iosTextStyle(22, 28, 700, -0.26f),
    headlineLarge = iosTextStyle(34, 41, 700, 0.40f),
    headlineMedium = iosTextStyle(28, 34, 700, 0.38f),
    headlineSmall = iosTextStyle(22, 28, 700, -0.26f),
    titleLarge = iosTextStyle(20, 25, 590, -0.45f),
    titleMedium = iosTextStyle(17, 22, 590, -0.43f),
    titleSmall = iosTextStyle(15, 20, 590, -0.23f),
    bodyLarge = iosTextStyle(17, 22, 400, -0.43f),
    bodyMedium = iosTextStyle(15, 20, 400, -0.23f),
    bodySmall = iosTextStyle(13, 18, 400, -0.08f),
    labelLarge = iosTextStyle(17, 22, 590, -0.43f),
    labelMedium = iosTextStyle(12, 16, 400, 0f),
    labelSmall = iosTextStyle(11, 13, 400, 0.06f),
)

/** Glasmio shape scale: continuous radii 8 / 16 / 26 / 38 / 44dp. */
val GlasmioShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(26.dp),
    large = RoundedCornerShape(38.dp),
    extraLarge = RoundedCornerShape(44.dp),
)

/** Glasmio `glasmioColorScheme`: iOS grouped background and system accent blue. */
fun glasmioColorScheme(
    isDark: Boolean,
    accent: Color = if (isDark) Color(0xFF0091FF) else Color(0xFF0088FF),
): ColorScheme {
    val c = defaultGlassColors(isDark, accent)
    return if (isDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = c.prominentContainer,
            onPrimaryContainer = Color.White,
            secondary = c.accent,
            onSecondary = Color.White,
            secondaryContainer = c.systemGray4,
            onSecondaryContainer = c.content,
            background = c.groupedBackground,
            onBackground = c.content,
            surface = c.elevatedBackground,
            onSurface = c.content,
            surfaceVariant = c.systemGray5,
            onSurfaceVariant = c.secondaryContent,
            outline = c.tertiaryContent,
            outlineVariant = c.separator,
            error = c.destructive,
            onError = Color.White,
            surfaceContainer = Color(0xFF1C1C1E),
            surfaceContainerHigh = Color(0xFF262629),
            surfaceContainerHighest = Color(0xFF303034),
            surfaceContainerLow = Color(0xFF161618),
            surfaceContainerLowest = Color(0xFF0A0A0C),
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = c.prominentContainer,
            onPrimaryContainer = Color.White,
            secondary = c.accent,
            onSecondary = Color.White,
            secondaryContainer = c.systemGray5,
            onSecondaryContainer = c.content,
            background = c.groupedBackground,
            onBackground = c.content,
            surface = c.elevatedBackground,
            onSurface = c.content,
            surfaceVariant = c.systemGray5,
            onSurfaceVariant = c.secondaryContent,
            outline = Color(0xFFB0B0B5),
            outlineVariant = c.separator,
            error = c.destructive,
            onError = Color.White,
            surfaceContainer = Color.White,
            surfaceContainerHigh = Color.White,
            surfaceContainerHighest = Color(0xFFF2F2F6),
            surfaceContainerLow = Color(0xFFFAFAFC),
            surfaceContainerLowest = Color.White,
        )
    }
}

/**
 * Layered Liquid Glass surface: translucent tint, top specular sheen,
 * gradient highlight stroke and a soft shadow. Pressed surfaces brighten
 * slightly while the expressive spatial spring scales them.
 */
fun Modifier.liquidGlass(
    shape: Shape,
    tint: Color,
    colors: GlassColors,
    pressed: Boolean = false,
    prominent: Boolean = false,
    elevation: Dp = 8.dp,
): Modifier {
    val isDark = colors.isDark
    val base = when {
        !pressed -> tint
        prominent -> lerp(tint, Color.White, 0.10f)
        else -> lerp(tint, Color.White, if (isDark) 0.12f else 0.18f)
    }
    val bottom = lerp(base, Color.Black, if (isDark) 0.12f else 0.05f)
    val fill = Brush.verticalGradient(
        0f to base,
        0.55f to base,
        1f to bottom,
    )
    val sheenAlpha = when {
        prominent && pressed -> 0.44f
        prominent -> 0.34f
        pressed -> if (isDark) 0.28f else 0.78f
        else -> if (isDark) 0.16f else 0.62f
    }
    val sheen = Brush.verticalGradient(
        0f to Color.White.copy(alpha = sheenAlpha),
        0.46f to Color.White.copy(alpha = sheenAlpha * 0.14f),
        0.72f to Color.Transparent,
        1f to Color.Black.copy(alpha = if (isDark) 0.14f else 0.035f),
    )
    val stroke = Brush.verticalGradient(
        0f to Color.White.copy(alpha = if (isDark) (if (prominent) 0.58f else 0.40f) else 0.95f),
        0.5f to Color.White.copy(alpha = if (isDark) 0.16f else 0.38f),
        1f to Color.White.copy(alpha = if (isDark) 0.05f else 0.18f),
    )
    return this
        .shadow(elevation = if (pressed) 2.dp else elevation, shape = shape, clip = false)
        .clip(shape)
        .background(fill, shape)
        .background(sheen, shape)
        .border(BorderStroke(1.dp, stroke), shape)
}
