package com.narezany.calculator.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.core.GlasmioTheme

private val LightColors = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
)

/** Extra round shapes, the "squircle" grammar of Material 3 Expressive. */
private val CalculatorShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(18.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(40.dp),
)

/** User selectable light/dark appearance, stored in SharedPreferences by SettingsViewModel. */
enum class ThemeMode(val label: String) {
    SYSTEM("Системная"),
    LIGHT("Светлая"),
    DARK("Тёмная"),
}

/**
 * Whole-interface visual style:
 * - [MONET] — Material 3 Expressive with Material You dynamic colour;
 * - [GLASMIO] — iOS 27 Liquid Glass powered by the real Glasmio library.
 */
enum class InterfaceStyle(val label: String, val subtitle: String) {
    MONET("Monet", "Material 3 Expressive"),
    GLASMIO("Glasmio", "iOS 27 Liquid Glass"),
}

val LocalInterfaceStyle = staticCompositionLocalOf { InterfaceStyle.MONET }

/**
 * @param themeMode system / light / dark, chosen in the settings dialog.
 * @param style whole-interface style: Monet (Material 3 Expressive) or Glasmio (Liquid Glass).
 * @param dynamicColor when true (default) the palette is derived from the
 * user's wallpaper on Android 12+, i.e. Material You (Monet style only).
 */
@Composable
fun CalculatorTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    style: InterfaceStyle = InterfaceStyle.MONET,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkThemeCompat()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    if (style == InterfaceStyle.GLASMIO && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        GlasmioCalculatorTheme(darkTheme = darkTheme, content = content)
        return
    }

    val context = LocalContext.current
    val colorScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (darkTheme) DarkColors else LightColors
    }

    CompositionLocalProvider(LocalInterfaceStyle provides style) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CalculatorTypography,
            shapes = CalculatorShapes,
            content = content,
        )
    }
}

@Composable
private fun GlasmioCalculatorTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    GlasmioTheme(isDark = darkTheme) {
        CompositionLocalProvider(
            LocalInterfaceStyle provides InterfaceStyle.GLASMIO,
            content = content,
        )
    }
}

@Composable
private fun isSystemInDarkThemeCompat(): Boolean = androidx.compose.foundation.isSystemInDarkTheme()
