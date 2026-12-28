package com.narezany.calculator.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.narezany.calculator.ui.theme.ExpressiveMotion
import com.narezany.calculator.ui.theme.GlassColors
import com.narezany.calculator.ui.theme.InterfaceStyle
import com.narezany.calculator.ui.theme.LocalGlassColors
import com.narezany.calculator.ui.theme.ThemeMode
import com.narezany.calculator.ui.theme.liquidGlass
import com.narezany.calculator.ui.theme.segmentedControlBackground
import com.narezany.calculator.ui.theme.switchOn
import com.narezany.calculator.ui.theme.switchTrackOff

/**
 * Settings sheet:
 * - interface style: Monet (Material 3 Expressive) / Glasmio (iOS Liquid Glass);
 * - appearance: system / light / dark;
 * - Monet background gradient on/off.
 *
 * The sheet itself follows the selected style, so switching to Glasmio turns
 * the dialog into an iOS grouped sheet with segmented controls and switches.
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
        InterfaceStyle.MONET -> MonetSettingsDialog(
            interfaceStyle = interfaceStyle,
            themeMode = themeMode,
            backgroundGradient = backgroundGradient,
            onInterfaceStyleChange = onInterfaceStyleChange,
            onThemeModeChange = onThemeModeChange,
            onBackgroundGradientChange = onBackgroundGradientChange,
            onDismiss = onDismiss,
        )
        InterfaceStyle.GLASMIO -> GlasmioSettingsDialog(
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
// Glasmio (iOS 27 Liquid Glass) settings sheet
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
    val glass = LocalGlassColors.current
    val sheetShape = RoundedCornerShape(38.dp)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = if (glass.isDark) 0.5f else 0.24f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            )
            BoxWithConstraints(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            ) {
                val sheetMaxHeight = maxHeight * 0.94f
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = sheetMaxHeight)
                        .shadow(elevation = 26.dp, shape = sheetShape, clip = false)
                        .clip(sheetShape)
                        .background(
                            Brush.verticalGradient(
                                0f to lerp(
                                    glass.groupedBackground,
                                    Color.White,
                                    if (glass.isDark) 0.07f else 0.22f,
                                ),
                                0.22f to glass.groupedBackground,
                                1f to glass.groupedBackground,
                            ),
                            sheetShape,
                        )
                        .border(
                            BorderStroke(
                                1.dp,
                                Brush.verticalGradient(
                                    0f to Color.White.copy(alpha = if (glass.isDark) 0.32f else 0.95f),
                                    0.35f to Color.White.copy(alpha = if (glass.isDark) 0.08f else 0.30f),
                                    1f to Color.Transparent,
                                ),
                            ),
                            sheetShape,
                        )
                        .consumeTaps(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp)
                            .padding(top = 18.dp, bottom = 20.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Настройки",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.headlineMedium,
                                color = glass.content,
                            )
                            GlasmioDoneButton(onClick = onDismiss)
                        }

                        Spacer(Modifier.height(18.dp))
                        GlasmioSectionHeader("СТИЛЬ ИНТЕРФЕЙСА")
                        GlasmioGroupedCard(glass = glass, innerPadding = 8.dp) {
                            GlasmioSegmentedControl(
                                options = InterfaceStyle.entries.map { it.label },
                                selectedIndex = interfaceStyle.ordinal,
                                onSelected = { onInterfaceStyleChange(InterfaceStyle.entries[it]) },
                            )
                        }

                        Spacer(Modifier.height(18.dp))
                        GlasmioSectionHeader("ТЕМА ОФОРМЛЕНИЯ")
                        GlasmioGroupedCard(glass = glass, innerPadding = 8.dp) {
                            GlasmioSegmentedControl(
                                options = ThemeMode.entries.map { it.label },
                                selectedIndex = themeMode.ordinal,
                                onSelected = { onThemeModeChange(ThemeMode.entries[it]) },
                            )
                        }

                        Spacer(Modifier.height(18.dp))
                        GlasmioSectionHeader("ТЕМА MONET")
                        GlasmioGroupedCard(glass = glass, innerPadding = 0.dp) {
                            GlasmioGradientRow(
                                checked = backgroundGradient,
                                enabled = interfaceStyle == InterfaceStyle.MONET,
                                onCheckedChange = onBackgroundGradientChange,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Градиент фона работает в стиле Monet. В Glasmio используются фирменные iOS-обои с мягкими цветными пятнами.",
                            modifier = Modifier.padding(horizontal = 16.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.secondaryContent,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlasmioDoneButton(onClick: () -> Unit) {
    val glass = LocalGlassColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = ExpressiveMotion.spatial(),
        label = "glasmioDoneScale",
    )
    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(36.dp)
            .liquidGlass(
                shape = CircleShape,
                tint = glass.prominentContainer,
                colors = glass,
                pressed = pressed,
                prominent = true,
                elevation = 6.dp,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Готово",
            color = Color.White,
            fontSize = 15.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight(590),
            letterSpacing = (-0.23).sp,
        )
    }
}

@Composable
private fun GlasmioSectionHeader(text: String) {
    val glass = LocalGlassColors.current
    Text(
        text = text,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
        color = glass.secondaryContent,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight(510),
        letterSpacing = 0.3.sp,
    )
}

@Composable
private fun GlasmioGroupedCard(
    glass: GlassColors,
    innerPadding: Dp,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(glass.elevatedBackground, shape)
            .border(
                BorderStroke(
                    0.5.dp,
                    glass.separator.copy(alpha = if (glass.isDark) 0.9f else 0.8f),
                ),
                shape,
            )
            .padding(innerPadding),
    ) {
        content()
    }
}

@Composable
private fun GlasmioGradientRow(
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val glass = LocalGlassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = if (enabled) 1f else 0.5f }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        ) {
            Text(
                text = "Градиент фона",
                style = MaterialTheme.typography.bodyLarge,
                color = glass.content,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (enabled) "Цветной градиент и мягкие пятна фона" else "Доступно только в стиле Monet",
                style = MaterialTheme.typography.bodySmall,
                color = glass.secondaryContent,
            )
        }
        GlasmioSwitch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
        )
    }
}

/** iOS switch: 63 x 28 track, white thumb, system green when on. */
@Composable
private fun GlasmioSwitch(
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val glass = LocalGlassColors.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) glass.switchOn else glass.switchTrackOff,
        animationSpec = ExpressiveMotion.effects(),
        label = "glassSwitchTrack",
    )
    val thumbX by animateDpAsState(
        targetValue = if (checked) 33.dp else 2.dp,
        animationSpec = ExpressiveMotion.spatial(),
        label = "glassSwitchThumb",
    )
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 1.04f else 1f,
        animationSpec = ExpressiveMotion.spatial(),
        label = "glassSwitchScale",
    )
    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .size(width = 59.dp, height = 28.dp)
            .toggleable(
                value = checked,
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .clip(CircleShape)
            .background(trackColor, CircleShape)
            .border(
                0.5.dp,
                Color.Black.copy(alpha = if (glass.isDark) 0.25f else 0.06f),
                CircleShape,
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbX)
                .size(24.dp)
                .shadow(elevation = 2.dp, shape = CircleShape, clip = false)
                .background(Color.White, CircleShape),
        )
    }
}

/** iOS segmented control: 36dp track, 30dp selected lens sliding with the spatial spring. */
@Composable
private fun GlasmioSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalGlassColors.current
    val count = options.size.coerceAtLeast(1)
    val trackShape = RoundedCornerShape(11.dp)
    val lensShape = RoundedCornerShape(8.dp)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(trackShape)
            .background(glass.segmentedControlBackground, trackShape),
    ) {
        val segmentWidth = maxWidth / count.toFloat()
        val indicatorX by animateDpAsState(
            targetValue = segmentWidth * selectedIndex.toFloat(),
            animationSpec = ExpressiveMotion.spatial(),
            label = "segmentIndicatorX",
        )

        Box(
            modifier = Modifier
                .offset(x = indicatorX)
                .padding(3.dp)
                .width(segmentWidth - 6.dp)
                .fillMaxHeight()
                .shadow(
                    elevation = if (glass.isDark) 3.dp else 2.dp,
                    shape = lensShape,
                    clip = false,
                )
                .clip(lensShape)
                .background(if (glass.isDark) Color(0xFF636366) else Color.White, lensShape)
                .border(
                    0.5.dp,
                    Color.White.copy(alpha = if (glass.isDark) 0.18f else 0.9f),
                    lensShape,
                ),
        )

        Row(modifier = Modifier.fillMaxSize()) {
            options.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val itemInteraction = remember { MutableInteractionSource() }
                val contentColor by animateColorAsState(
                    targetValue = if (selected) glass.content else glass.secondaryContent,
                    animationSpec = ExpressiveMotion.effects(),
                    label = "segmentContentColor",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = itemInteraction,
                            indication = null,
                            role = Role.Tab,
                            onClick = { if (!selected) onSelected(index) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = contentColor,
                        fontSize = 13.sp,
                        lineHeight = 16.sp,
                        fontWeight = if (selected) FontWeight(590) else FontWeight(400),
                        letterSpacing = (-0.08).sp,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** Swallows taps inside a sheet so they never reach the dismiss scrim behind it. */
private fun Modifier.consumeTaps(): Modifier = pointerInput(Unit) {
    detectTapGestures { }
}
