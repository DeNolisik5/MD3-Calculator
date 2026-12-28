package com.narezany.calculator.ui

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.narezany.calculator.ui.theme.ExpressiveMotion
import com.narezany.calculator.ui.theme.InterfaceStyle
import com.narezany.calculator.ui.theme.ThemeMode
import io.github.neoruaa.glasmio.preference.GlasmioSwitchPreference
import io.github.neoruaa.glasmio.ui.GlasmioBottomSheet
import io.github.neoruaa.glasmio.ui.GlasmioCardTitle
import io.github.neoruaa.glasmio.ui.GlasmioGroupedList
import io.github.neoruaa.glasmio.ui.GlasmioGroupedTableFooter
import io.github.neoruaa.glasmio.ui.GlasmioListRow
import io.github.neoruaa.glasmio.ui.GlasmioSegmentedControl
import io.github.neoruaa.glasmio.ui.GlasmioSheetButton
import io.github.neoruaa.glasmio.ui.GlasmioSheetCardList
import io.github.neoruaa.glasmio.ui.GlasmioSheetTopToolbar
import io.github.neoruaa.glasmio.ui.LocalGlasmioSheetContentPadding

private val supportsGlasmioStyle: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/**
 * Settings sheet:
 * - interface style: Monet (Material 3 Expressive) / Glasmio (iOS Liquid Glass);
 * - appearance: system / light / dark;
 * - Monet background gradient on/off.
 *
 * The sheet itself follows the selected style, so switching to Glasmio turns
 * the dialog into an iOS grouped sheet with segmented controls and switches.
 * On Android < 12 (API 31) only Monet is available.
 */
@Composable
fun SettingsDialog(
    interfaceStyle: InterfaceStyle,
    themeMode: ThemeMode,
    backgroundGradient: Boolean,
    onInterfaceStyleChange: (InterfaceStyle) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onBackgroundGradientChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    when (interfaceStyle) {
        InterfaceStyle.GLASMIO -> if (supportsGlasmioStyle) {
            GlasmioSettingsDialog(
                interfaceStyle = interfaceStyle,
                themeMode = themeMode,
                backgroundGradient = backgroundGradient,
                onInterfaceStyleChange = onInterfaceStyleChange,
                onThemeModeChange = onThemeModeChange,
                onBackgroundGradientChange = onBackgroundGradientChange,
                onDismiss = onDismiss,
            )
        } else {
            MonetSettingsDialog(
                interfaceStyle = interfaceStyle,
                themeMode = themeMode,
                backgroundGradient = backgroundGradient,
                onInterfaceStyleChange = onInterfaceStyleChange,
                onThemeModeChange = onThemeModeChange,
                onBackgroundGradientChange = onBackgroundGradientChange,
                onDismiss = onDismiss,
            )
        }
        InterfaceStyle.MONET -> MonetSettingsDialog(
            interfaceStyle = interfaceStyle,
            themeMode = themeMode,
            backgroundGradient = backgroundGradient,
            onInterfaceStyleChange = onInterfaceStyleChange,
            onThemeModeChange = onThemeModeChange,
            onBackgroundGradientChange = onBackgroundGradientChange,
            onDismiss = onDismiss,
        )
    }
}

// ---------------------------------------------------------------------------
// Monet (Material 3 Expressive) settings dialog
// ---------------------------------------------------------------------------

@Composable
private fun MonetSettingsDialog(
    interfaceStyle: InterfaceStyle,
    themeMode: ThemeMode,
    backgroundGradient: Boolean,
    onInterfaceStyleChange: (InterfaceStyle) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onBackgroundGradientChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val gradientEnabled = interfaceStyle == InterfaceStyle.MONET

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.32f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .consumeTaps(),
                shape = RoundedCornerShape(32.dp),
                color = colors.surfaceContainerHigh,
                tonalElevation = 6.dp,
                shadowElevation = 16.dp,
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                ) {
                    Text(
                        text = "Настройки",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.onSurface,
                    )
                    Spacer(Modifier.height(14.dp))
                    if (supportsGlasmioStyle) {
                        SettingsLabel("Стиль интерфейса")
                        Spacer(Modifier.height(10.dp))
                        InterfaceStyle.entries.forEachIndexed { index, item ->
                            StyleOptionRow(
                                style = item,
                                selected = item == interfaceStyle,
                                onClick = { onInterfaceStyleChange(item) },
                            )
                            if (index != InterfaceStyle.entries.lastIndex) {
                                Spacer(Modifier.height(8.dp))
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                    }
                    SettingsLabel("Тема оформления")
                    Spacer(Modifier.height(10.dp))
                    ThemeMode.entries.forEachIndexed { index, mode ->
                        ThemeOptionRow(
                            mode = mode,
                            selected = mode == themeMode,
                            onClick = { onThemeModeChange(mode) },
                        )
                        if (index != ThemeMode.entries.lastIndex) {
                            Spacer(Modifier.height(8.dp))
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    MonetGradientRow(
                        checked = backgroundGradient,
                        enabled = gradientEnabled,
                        onCheckedChange = onBackgroundGradientChange,
                    )

                    Spacer(Modifier.height(20.dp))
                    DoneButton(onClick = onDismiss)
                }
            }
        }
    }
}

@Composable
private fun SettingsLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun StyleOptionRow(
    style: InterfaceStyle,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val shape = RoundedCornerShape(20.dp)
    val container by animateColorAsState(
        targetValue = if (selected) colors.secondaryContainer else colors.surfaceContainer,
        animationSpec = ExpressiveMotion.effects(),
        label = "styleRowContainer",
    )
    val content by animateColorAsState(
        targetValue = if (selected) colors.onSecondaryContainer else colors.onSurface,
        animationSpec = ExpressiveMotion.effects(),
        label = "styleRowContent",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) colors.secondary else colors.outlineVariant.copy(alpha = 0.65f),
        animationSpec = ExpressiveMotion.effects(),
        label = "styleRowBorder",
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = ExpressiveMotion.spatial(),
        label = "styleRowScale",
    )
    val dotScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = ExpressiveMotion.spatial(),
        label = "styleRadioDot",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(container)
            .border(1.5.dp, borderColor, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = content),
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = style.label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = content,
            )
            Text(
                text = style.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = content.copy(alpha = 0.68f),
            )
        }
        Box(
            modifier = Modifier
                .size(22.dp)
                .border(2.dp, if (selected) colors.secondary else colors.outline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .graphicsLayer {
                        scaleX = dotScale
                        scaleY = dotScale
                    }
                    .clip(CircleShape)
                    .background(colors.secondary),
            )
        }
    }
}

@Composable
private fun ThemeOptionRow(
    mode: ThemeMode,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val shape = RoundedCornerShape(20.dp)
    val container by animateColorAsState(
        targetValue = if (selected) colors.secondaryContainer else colors.surfaceContainer,
        animationSpec = ExpressiveMotion.effects(),
        label = "themeRowContainer",
    )
    val content by animateColorAsState(
        targetValue = if (selected) colors.onSecondaryContainer else colors.onSurface,
        animationSpec = ExpressiveMotion.effects(),
        label = "themeRowContent",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) colors.secondary else colors.outlineVariant.copy(alpha = 0.65f),
        animationSpec = ExpressiveMotion.effects(),
        label = "themeRowBorder",
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = ExpressiveMotion.spatial(),
        label = "themeRowScale",
    )
    val dotScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = ExpressiveMotion.spatial(),
        label = "themeRadioDot",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(container)
            .border(1.5.dp, borderColor, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = content),
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = mode.label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = content,
        )
        Box(
            modifier = Modifier
                .size(22.dp)
                .border(2.dp, if (selected) colors.secondary else colors.outline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .graphicsLayer {
                        scaleX = dotScale
                        scaleY = dotScale
                    }
                    .clip(CircleShape)
                    .background(colors.secondary),
            )
        }
    }
}

@Composable
private fun MonetGradientRow(
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceContainer)
            .border(1.5.dp, colors.outlineVariant.copy(alpha = 0.65f), shape)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Градиент фона",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) colors.onSurface else colors.onSurface.copy(alpha = 0.45f),
            )
            Text(
                text = if (enabled) "Цветной градиент и мягкие пятна" else "Доступно в стиле Monet",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.6f),
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

@Composable
private fun DoneButton(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = ExpressiveMotion.spatial(),
        label = "doneButtonScale",
    )
    val container by animateColorAsState(
        targetValue = if (pressed) lerp(colors.primary, colors.onPrimary, 0.14f) else colors.primary,
        animationSpec = ExpressiveMotion.effects(),
        label = "doneButtonColor",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(container)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = colors.onPrimary),
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Готово",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onPrimary,
        )
    }
}

// ---------------------------------------------------------------------------
// Glasmio (iOS 27 Liquid Glass) settings sheet — real Glasmio components
// ---------------------------------------------------------------------------

@Composable
private fun GlasmioSettingsDialog(
    interfaceStyle: InterfaceStyle,
    themeMode: ThemeMode,
    backgroundGradient: Boolean,
    onInterfaceStyleChange: (InterfaceStyle) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onBackgroundGradientChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val listState = rememberLazyListState()
    val contentPadding = LocalGlasmioSheetContentPadding.current

    GlasmioBottomSheet(
        onDismissRequest = onDismiss,
        title = "Настройки",
        topBar = {
            GlasmioSheetTopToolbar(
                title = "Настройки",
                actions = {
                    GlasmioSheetButton(onClick = onDismiss) {
                        Text("Готово", style = MaterialTheme.typography.labelLarge)
                    }
                },
            )
        },
    ) {
        GlasmioSheetCardList(
            modifier = Modifier.fillMaxWidth(),
            state = listState,
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 16.dp,
            ),
        ) {
            item {
                GlasmioCardTitle("Стиль интерфейса")
                GlasmioGroupedList {
                    GlasmioListRow(
                        title = "Стиль",
                        showTopSeparator = false,
                        adjustment = {
                            GlasmioSegmentedControl(
                                items = InterfaceStyle.entries.map { it to it.label },
                                selected = interfaceStyle,
                                onSelected = onInterfaceStyleChange,
                            )
                        },
                    )
                }
            }
            item {
                GlasmioCardTitle("Тема оформления")
                GlasmioGroupedList {
                    GlasmioListRow(
                        title = "Тема",
                        showTopSeparator = false,
                        adjustment = {
                            GlasmioSegmentedControl(
                                items = ThemeMode.entries.map { it to it.label },
                                selected = themeMode,
                                onSelected = onThemeModeChange,
                            )
                        },
                    )
                }
            }
            item {
                GlasmioCardTitle("Тема Monet")
                GlasmioGroupedList {
                    GlasmioSwitchPreference(
                        title = { Text("Градиент фона") },
                        description = if (interfaceStyle == InterfaceStyle.MONET) {
                            "Цветной градиент и мягкие пятна фона"
                        } else {
                            "Доступно только в стиле Monet"
                        },
                        checked = backgroundGradient,
                        onCheckedChange = onBackgroundGradientChange,
                        isEnabled = interfaceStyle == InterfaceStyle.MONET,
                        rowClickable = true,
                        showTopSeparator = false,
                        switchContentDescription = "Градиент фона",
                    )
                }
                GlasmioGroupedTableFooter(
                    "Градиент фона работает в стиле Monet. В Glasmio используются фирменные iOS-обои с мягкими цветными пятнами."
                )
            }
        }
    }
}

/** Swallows taps inside a sheet so they never reach the dismiss scrim behind it. */
private fun Modifier.consumeTaps(): Modifier = pointerInput(Unit) {
    detectTapGestures { }
}
