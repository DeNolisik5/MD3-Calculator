package com.narezany.calculator.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.narezany.calculator.calc.CalculatorUiState
import com.narezany.calculator.calc.CalculatorViewModel
import com.narezany.calculator.ui.theme.CalculatorTheme
import com.narezany.calculator.ui.theme.ExpressiveMotion
import com.narezany.calculator.ui.theme.GlassColors
import com.narezany.calculator.ui.theme.InterfaceStyle
import com.narezany.calculator.ui.theme.LocalGlassColors
import com.narezany.calculator.ui.theme.LocalInterfaceStyle
import com.narezany.calculator.ui.theme.ThemeMode
import com.narezany.calculator.ui.theme.calculatorOrange
import com.narezany.calculator.ui.theme.liquidGlass
import com.narezany.calculator.ui.theme.systemGray4
import com.narezany.calculator.ui.theme.systemGray5

/** Every user intent the keypad can produce. */
sealed interface CalcAction {
    data class Digit(val value: Char) : CalcAction
    data class Operator(val symbol: String) : CalcAction
    data object Decimal : CalcAction
    data object Percent : CalcAction
    data object ToggleSign : CalcAction
    data object Backspace : CalcAction
    data object Clear : CalcAction
    data object Equals : CalcAction
    data class Function(val token: String) : CalcAction
    data class Constant(val symbol: String) : CalcAction
    data object OpenParen : CalcAction
    data object CloseParen : CalcAction
    data object Square : CalcAction
    data object ToggleScientific : CalcAction
}

@Composable
fun CalculatorRoute(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    interfaceStyle: InterfaceStyle = InterfaceStyle.MONET,
    backgroundGradient: Boolean = true,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    onInterfaceStyleChange: (InterfaceStyle) -> Unit = {},
    onBackgroundGradientChange: (Boolean) -> Unit = {},
    viewModel: CalculatorViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var settingsOpen by rememberSaveable { mutableStateOf(false) }

    CalculatorScreen(
        state = state,
        onAction = { action ->
            when (action) {
                is CalcAction.Digit -> viewModel.onDigit(action.value)
                is CalcAction.Operator -> viewModel.onOperator(action.symbol)
                CalcAction.Decimal -> viewModel.onDecimal()
                CalcAction.Percent -> viewModel.onPercent()
                CalcAction.ToggleSign -> viewModel.onToggleSign()
                CalcAction.Backspace -> viewModel.onBackspace()
                CalcAction.Clear -> viewModel.onClear()
                CalcAction.Equals -> viewModel.onEquals()
                is CalcAction.Function -> viewModel.onFunction(action.token)
                is CalcAction.Constant -> viewModel.onConstant(action.symbol)
                CalcAction.OpenParen -> viewModel.onOpenParen()
                CalcAction.CloseParen -> viewModel.onCloseParen()
                CalcAction.Square -> viewModel.onSquare()
                CalcAction.ToggleScientific -> viewModel.onToggleScientific()
            }
        },
        backgroundGradient = backgroundGradient,
        onOpenSettings = { settingsOpen = true },
    )

    if (settingsOpen) {
        SettingsDialog(
            interfaceStyle = interfaceStyle,
            themeMode = themeMode,
            backgroundGradient = backgroundGradient,
            onInterfaceStyleChange = onInterfaceStyleChange,
            onThemeModeChange = onThemeModeChange,
            onBackgroundGradientChange = onBackgroundGradientChange,
            onDismiss = { settingsOpen = false },
        )
    }
}

@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    onAction: (CalcAction) -> Unit,
    modifier: Modifier = Modifier,
    backgroundGradient: Boolean = true,
    onOpenSettings: () -> Unit = {},
) {
    val haptics = rememberCalculatorHaptics()
    val colors = MaterialTheme.colorScheme
    val style = LocalInterfaceStyle.current
    val glass = LocalGlassColors.current

    // One spatial spring drives every geometry change when the scientific
    // keypad appears or disappears (with the M3E overshoot), while the fade
    // uses the critically damped effects spring.
    val sciFraction by animateFloatAsState(
        targetValue = if (state.scientific) 1f else 0f,
        animationSpec = ExpressiveMotion.spatial(),
        label = "scientificFraction",
    )
    val sciAlpha by animateFloatAsState(
        targetValue = if (state.scientific) 1f else 0f,
        animationSpec = ExpressiveMotion.fastEffects(),
        label = "scientificAlpha",
    )

    Box(modifier = modifier.fillMaxSize()) {
        if (style == InterfaceStyle.MONET) {
            if (backgroundGradient) {
                // Expressive ambient light: vertical gradient plus two soft
                // colour clouds tinted by the dynamic (wallpaper based) palette.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to colors.surfaceContainerLowest,
                                0.45f to colors.surface,
                                1f to colors.surface,
                            )
                        )
                ) {
                    Box(
                        Modifier
                            .offset(x = (-120).dp, y = (-120).dp)
                            .size(340.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(colors.primary.copy(alpha = 0.30f), Color.Transparent)
                                ),
                                CircleShape,
                            )
                    )
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 110.dp, y = 90.dp)
                            .size(300.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(colors.tertiary.copy(alpha = 0.22f), Color.Transparent)
                                ),
                                CircleShape,
                            )
                    )
                }
            } else {
                // Gradient disabled in settings: plain, flat Monet surface.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.surface),
                )
            }
        } else {
            GlasmioWallpaper(glass)
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp)
        ) {
            val landscape = maxWidth > maxHeight
            val topPad = if (landscape) 4.dp else 8.dp
            val bottomPad = if (landscape) 4.dp else 10.dp
            val topBarHeight = if (landscape) 40.dp else 46.dp
            val barGap = if (landscape) 6.dp else 10.dp
            val gap = if (landscape) 8.dp else 12.dp

            val available = (maxHeight - topPad - bottomPad - topBarHeight - barGap - gap)
                .coerceAtLeast(0.dp)

            val sciGeom = sciFraction.coerceIn(0f, 1.06f)
            val baseDisplayFraction = if (landscape) 1f / 3.4f else 1f / 2.45f
            val compactDisplayFraction = if (landscape) 0.25f else 0.30f
            val displayFraction = (baseDisplayFraction +
                (compactDisplayFraction - baseDisplayFraction) * sciGeom)
                .coerceIn(0.14f, 0.55f)
            val displayHeight = available * displayFraction
            val keypadHeight = (available - displayHeight).coerceAtLeast(0.dp)

            Column(modifier = Modifier.fillMaxSize()) {
                Spacer(Modifier.height(topPad))

                TopBar(
                    scientific = state.scientific,
                    height = topBarHeight,
                    onToggleScientific = { onAction(CalcAction.ToggleScientific) },
                    onOpenSettings = onOpenSettings,
                    haptics = haptics,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(barGap))

                DisplayPanel(
                    state = state,
                    compact = landscape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(displayHeight),
                )

                Spacer(Modifier.height(gap))

                Keypad(
                    height = keypadHeight,
                    scientific = state.scientific,
                    scientificFraction = sciGeom,
                    scientificAlpha = sciAlpha.coerceIn(0f, 1f),
                    onAction = onAction,
                    haptics = haptics,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(keypadHeight),
                )

                Spacer(Modifier.height(bottomPad))
            }
        }
    }
}

/**
 * Glasmio wallpaper: soft iOS-style pastel gradient (light) or deep night
 * gradient (dark) with blurred colour blooms that make the glass surfaces
 * visibly refract a living background. Independent of the Monet gradient switch.
 */
@Composable
private fun GlasmioWallpaper(glass: GlassColors) {
    val isDark = glass.isDark
    val base = if (isDark) {
        Brush.verticalGradient(
            0f to Color(0xFF0A0E1B),
            0.42f to Color(0xFF151129),
            0.78f to Color(0xFF160D1F),
            1f to Color(0xFF07070D),
        )
    } else {
        Brush.verticalGradient(
            0f to Color(0xFFE7F1FF),
            0.40f to Color(0xFFF1ECFF),
            0.74f to Color(0xFFFFF0F5),
            1f to Color(0xFFECF5FF),
        )
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(base),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            fun blob(fx: Float, fy: Float, radiusFraction: Float, color: Color, alpha: Float) {
                val center = Offset(size.width * fx, size.height * fy)
                val radius = size.minDimension * radiusFraction
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            color.copy(alpha = alpha),
                            color.copy(alpha = alpha * 0.42f),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = radius,
                    ),
                    radius = radius,
                    center = center,
                )
            }
            if (isDark) {
                blob(0.08f, 0.10f, 0.92f, Color(0xFF2F6BFF), 0.46f)
                blob(0.96f, 0.20f, 0.82f, Color(0xFF8B5CFF), 0.36f)
                blob(0.12f, 0.72f, 0.88f, Color(0xFF00A8C6), 0.28f)
                blob(0.92f, 0.90f, 0.92f, Color(0xFFFF4F8B), 0.28f)
            } else {
                blob(0.08f, 0.08f, 0.95f, Color(0xFF8EBEFF), 0.55f)
                blob(0.95f, 0.18f, 0.85f, Color(0xFFD4B8FF), 0.46f)
                blob(0.10f, 0.74f, 0.88f, Color(0xFF8FE3E0), 0.36f)
                blob(0.92f, 0.90f, 0.95f, Color(0xFFFFB3C9), 0.42f)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.White.copy(alpha = if (isDark) 0.05f else 0.28f),
                        0.30f to Color.Transparent,
                    )
                ),
        )
    }
}

/**
 * Top-right action group: scientific mode toggle + settings.
 *
 * Monet style: MD3 connected button group (pill outer corners, 9dp inner
 * corners, 2dp gap). Glasmio style: separate Liquid Glass capsules (iOS 27
 * toolbar actions). In both styles the scientific button morphs its width
 * and both buttons use the M3E spatial/effects springs.
 */
@Composable
private fun TopBar(
    scientific: Boolean,
    height: Dp,
    onToggleScientific: () -> Unit,
    onOpenSettings: () -> Unit,
    haptics: CalculatorHaptics,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val style = LocalInterfaceStyle.current
    val glass = LocalGlassColors.current
    val outer = height / 2
    val inner = if (height < 44.dp) 8.dp else 9.dp
    val sciShape = RoundedCornerShape(
        topStart = outer,
        bottomStart = outer,
        topEnd = inner,
        bottomEnd = inner,
    )
    val settingsShape = RoundedCornerShape(
        topStart = inner,
        bottomStart = inner,
        topEnd = outer,
        bottomEnd = outer,
    )

    val sciWidth by animateDpAsState(
        targetValue = if (scientific) 118.dp else 54.dp,
        animationSpec = ExpressiveMotion.spatial(),
        label = "scientificButtonWidth",
    )
    val sciLabel = if (scientific) "Выключить научный режим" else "Включить научный режим"

    if (style == InterfaceStyle.GLASMIO) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlasmioTopButton(
                width = sciWidth,
                height = height,
                active = scientific,
                glass = glass,
                onClickLabel = sciLabel,
                haptics = haptics,
                onClick = onToggleScientific,
            ) { contentColor ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "ƒx",
                        color = contentColor,
                        fontSize = 17.sp,
                        fontWeight = FontWeight(560),
                        fontStyle = FontStyle.Italic,
                        letterSpacing = (-0.2).sp,
                        maxLines = 1,
                    )
                    AnimatedVisibility(
                        visible = scientific,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        Text(
                            text = "Научный",
                            modifier = Modifier.padding(start = 6.dp),
                            color = contentColor,
                            fontSize = 15.sp,
                            fontWeight = FontWeight(510),
                            letterSpacing = (-0.23).sp,
                            maxLines = 1,
                        )
                    }
                }
            }
            GlasmioTopButton(
                width = if (height < 44.dp) 42.dp else 46.dp,
                height = height,
                active = false,
                glass = glass,
                onClickLabel = "Настройки",
                haptics = haptics,
                onClick = onOpenSettings,
            ) { contentColor ->
                TuneIcon(color = contentColor, modifier = Modifier.size(21.dp))
            }
        }
    } else {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ConnectedGroupButton(
                shape = sciShape,
                containerColor = if (scientific) colors.primary else colors.surfaceContainerHigh,
                contentColor = if (scientific) colors.onPrimary else colors.onSurface,
                onClickLabel = sciLabel,
                haptics = haptics,
                onClick = onToggleScientific,
                modifier = Modifier
                    .height(height)
                    .width(sciWidth),
            ) { contentColor ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = "ƒx",
                        color = contentColor,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        maxLines = 1,
                    )
                    AnimatedVisibility(
                        visible = scientific,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        Text(
                            text = "Научный",
                            modifier = Modifier.padding(start = 6.dp),
                            color = contentColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(Modifier.width(2.dp))

            ConnectedGroupButton(
                shape = settingsShape,
                containerColor = colors.surfaceContainerHigh,
                contentColor = colors.onSurface,
                onClickLabel = "Настройки",
                haptics = haptics,
                onClick = onOpenSettings,
                modifier = Modifier
                    .height(height)
                    .width(if (height < 44.dp) 46.dp else 52.dp),
            ) { contentColor ->
                TuneIcon(color = contentColor, modifier = Modifier.size(22.dp))
            }
        }
    }
}

/** Glasmio Liquid Glass capsule button used in the top action group. */
@Composable
private fun GlasmioTopButton(
    width: Dp,
    height: Dp,
    active: Boolean,
    glass: GlassColors,
    onClickLabel: String,
    haptics: CalculatorHaptics,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (Color) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = ExpressiveMotion.spatial(),
        label = "glassTopButtonScale",
    )
    val contentColor by animateColorAsState(
        targetValue = if (active) Color.White else glass.content,
        animationSpec = ExpressiveMotion.effects(),
        label = "glassTopButtonContent",
    )
    val tint by animateColorAsState(
        targetValue = if (active) glass.prominentContainer else glass.container,
        animationSpec = ExpressiveMotion.effects(),
        label = "glassTopButtonTint",
    )
    val shape = CircleShape

    Box(
        modifier = modifier
            .height(height)
            .width(width)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .liquidGlass(
                shape = shape,
                tint = tint,
                colors = glass,
                pressed = pressed,
                prominent = active,
                elevation = 8.dp,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClickLabel = onClickLabel,
                role = Role.Button,
                onClick = {
                    haptics.tick()
                    onClick()
                },
            )
            .semantics { contentDescription = onClickLabel },
        contentAlignment = Alignment.Center,
    ) {
        content(contentColor)
    }
}

@Composable
private fun ConnectedGroupButton(
    shape: Shape,
    containerColor: Color,
    contentColor: Color,
    onClickLabel: String,
    haptics: CalculatorHaptics,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (Color) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = ExpressiveMotion.spatial(),
        label = "groupButtonScale",
    )
    val background by animateColorAsState(
        targetValue = if (pressed) lerp(containerColor, contentColor, 0.16f) else containerColor,
        animationSpec = ExpressiveMotion.effects(),
        label = "groupButtonBackground",
    )
    val foreground by animateColorAsState(
        targetValue = contentColor,
        animationSpec = ExpressiveMotion.effects(),
        label = "groupButtonForeground",
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(elevation = 2.dp, shape = shape, clip = false)
            .clip(shape)
            .background(background)
            .border(1.dp, lerp(background, foreground, 0.14f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = foreground),
                onClickLabel = onClickLabel,
                role = Role.Button,
                onClick = {
                    haptics.tick()
                    onClick()
                },
            )
            .semantics { contentDescription = onClickLabel },
        contentAlignment = Alignment.Center,
    ) {
        content(foreground)
    }
}

/** Simple "tune" sliders glyph drawn with Canvas, no icon dependency needed. */
@Composable
private fun TuneIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val stroke = 2.dp.toPx()
        val knob = 2.9.dp.toPx()
        val startX = 2.dp.toPx()
        val endX = size.width - 2.dp.toPx()
        val ys = floatArrayOf(0.25f * size.height, 0.5f * size.height, 0.75f * size.height)
        val knobs = floatArrayOf(0.66f, 0.34f, 0.66f)
        for (i in 0..2) {
            val y = ys[i]
            drawLine(
                color = color,
                start = Offset(startX, y),
                end = Offset(endX, y),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = color,
                radius = knob,
                center = Offset(size.width * knobs[i], y),
            )
        }
    }
}

@Composable
private fun DisplayPanel(
    state: CalculatorUiState,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val isGlass = LocalInterfaceStyle.current == InterfaceStyle.GLASMIO
    val glass = LocalGlassColors.current
    val shape = if (isGlass) RoundedCornerShape(38.dp) else RoundedCornerShape(34.dp)
    val scrollState = rememberScrollState()

    LaunchedEffect(state.expression) {
        // Wait for layout, then keep the caret end of a long expression visible.
        withFrameNanos { }
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    // Monet: translucent M3 surface. Glasmio: large Liquid Glass panel
    // (38dp continuous corner, top specular sheen, gradient stroke, shadow).
    val surfaceModifier = if (isGlass) {
        Modifier.liquidGlass(
            shape = shape,
            tint = glass.container,
            colors = glass,
            elevation = 14.dp,
        )
    } else {
        Modifier
            .clip(shape)
            .background(colors.surfaceContainerHigh.copy(alpha = 0.72f))
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.45f), shape)
    }

    val contentColor = if (isGlass) glass.content else colors.onSurface
    val mutedColor = if (isGlass) glass.secondaryContent else colors.onSurfaceVariant
    val emptyColor = if (isGlass) glass.tertiaryContent else colors.onSurfaceVariant.copy(alpha = 0.45f)
    val previewColor = if (isGlass) glass.accent else colors.primary
    val errorColor = if (isGlass) glass.destructive else colors.error

    Column(
        modifier = modifier
            .then(surfaceModifier)
            .padding(horizontal = if (compact) 16.dp else 22.dp, vertical = if (compact) 10.dp else 18.dp),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.End,
    ) {
        AnimatedVisibility(
            visible = state.history.isNotEmpty() && !compact,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Text(
                text = state.history,
                style = if (isGlass) {
                    MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp)
                } else {
                    MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.Medium)
                },
                color = mutedColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.height(4.dp))

        val display = state.expression.ifBlank { "0" }
        val baseSize = when {
            display.length <= 9 -> if (isGlass) 60f else 54f
            display.length <= 12 -> if (isGlass) 50f else 46f
            display.length <= 16 -> if (isGlass) 40f else 38f
            display.length <= 22 -> if (isGlass) 31f else 30f
            else -> 24f
        }
        val targetSize = if (compact) baseSize * 0.7f else baseSize
        val fontSize by animateFloatAsState(
            targetValue = targetSize,
            animationSpec = ExpressiveMotion.spatial<Float>(),
            label = "displayFontSize",
        )
        val displayStyle = if (isGlass) {
            MaterialTheme.typography.displayLarge.copy(
                fontSize = fontSize.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = (-1.8).sp,
            )
        } else {
            MaterialTheme.typography.displayLarge.copy(fontSize = fontSize.sp)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.End,
        ) {
            Text(
                text = display,
                style = displayStyle,
                color = if (state.expression.isBlank()) emptyColor else contentColor,
                maxLines = 1,
                softWrap = false,
            )
        }

        AnimatedVisibility(
            visible = state.previewVisible,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Text(
                text = "= ${state.preview}",
                style = if (isGlass) {
                    MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 24.sp,
                        fontWeight = FontWeight(590),
                        letterSpacing = (-0.4).sp,
                    )
                } else {
                    MaterialTheme.typography.headlineMedium
                },
                color = previewColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        AnimatedVisibility(
            visible = state.error != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Text(
                text = state.error.orEmpty(),
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp),
                color = errorColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private enum class KeyKind { Digit, Operator, Function, Equals }

private data class KeySpec(
    val label: String,
    val description: String,
    val kind: KeyKind,
    val action: CalcAction,
    val smallLabel: Boolean = false,
)

private val PressedCornerRadius = 20.dp

private val KeypadRows: List<List<KeySpec>> = listOf(
    listOf(
        KeySpec("AC", "Сброс", KeyKind.Function, CalcAction.Clear),
        KeySpec("⌫", "Удалить последний символ", KeyKind.Function, CalcAction.Backspace),
        KeySpec("%", "Процент", KeyKind.Function, CalcAction.Percent),
        KeySpec("÷", "Деление", KeyKind.Operator, CalcAction.Operator("÷")),
    ),
    listOf(
        KeySpec("7", "Семь", KeyKind.Digit, CalcAction.Digit('7')),
        KeySpec("8", "Восемь", KeyKind.Digit, CalcAction.Digit('8')),
        KeySpec("9", "Девять", KeyKind.Digit, CalcAction.Digit('9')),
        KeySpec("×", "Умножение", KeyKind.Operator, CalcAction.Operator("×")),
    ),
    listOf(
        KeySpec("4", "Четыре", KeyKind.Digit, CalcAction.Digit('4')),
        KeySpec("5", "Пять", KeyKind.Digit, CalcAction.Digit('5')),
        KeySpec("6", "Шесть", KeyKind.Digit, CalcAction.Digit('6')),
        KeySpec("−", "Вычитание", KeyKind.Operator, CalcAction.Operator("-")),
    ),
    listOf(
        KeySpec("1", "Один", KeyKind.Digit, CalcAction.Digit('1')),
        KeySpec("2", "Два", KeyKind.Digit, CalcAction.Digit('2')),
        KeySpec("3", "Три", KeyKind.Digit, CalcAction.Digit('3')),
        KeySpec("+", "Сложение", KeyKind.Operator, CalcAction.Operator("+")),
    ),
    listOf(
        KeySpec("±", "Сменить знак", KeyKind.Function, CalcAction.ToggleSign),
        KeySpec("0", "Ноль", KeyKind.Digit, CalcAction.Digit('0')),
        KeySpec(".", "Десятичная точка", KeyKind.Digit, CalcAction.Decimal),
        KeySpec("=", "Равно", KeyKind.Equals, CalcAction.Equals),
    ),
)

private val ScientificRows: List<List<KeySpec>> = listOf(
    listOf(
        KeySpec("sin", "Синус", KeyKind.Function, CalcAction.Function("sin("), smallLabel = true),
        KeySpec("cos", "Косинус", KeyKind.Function, CalcAction.Function("cos("), smallLabel = true),
        KeySpec("tan", "Тангенс", KeyKind.Function, CalcAction.Function("tan("), smallLabel = true),
        KeySpec("xʸ", "Возвести в степень", KeyKind.Operator, CalcAction.Operator("^"), smallLabel = true),
    ),
    listOf(
        KeySpec("ln", "Натуральный логарифм", KeyKind.Function, CalcAction.Function("ln("), smallLabel = true),
        KeySpec("log", "Десятичный логарифм", KeyKind.Function, CalcAction.Function("log("), smallLabel = true),
        KeySpec("√", "Квадратный корень", KeyKind.Function, CalcAction.Function("√(")),
        KeySpec("x²", "Квадрат", KeyKind.Operator, CalcAction.Square, smallLabel = true),
    ),
    listOf(
        KeySpec("π", "Число пи", KeyKind.Function, CalcAction.Constant("π")),
        KeySpec("(", "Открыть скобку", KeyKind.Function, CalcAction.OpenParen),
        KeySpec(")", "Закрыть скобку", KeyKind.Function, CalcAction.CloseParen),
        KeySpec("e", "Число e", KeyKind.Function, CalcAction.Constant("e")),
    ),
)

@Composable
private fun Keypad(
    height: Dp,
    scientific: Boolean,
    scientificFraction: Float,
    scientificAlpha: Float,
    onAction: (CalcAction) -> Unit,
    haptics: CalculatorHaptics,
    modifier: Modifier = Modifier,
) {
    val gap = 10.dp
    val showSci = scientific || scientificFraction > 0.01f
    val heightValue = height.value.coerceAtLeast(0f)
    // When fully open: 5 main rows + 3 slightly shorter scientific rows and
    // 7 gaps fit into the keypad height.  Main rows take the rest.
    val mainRowHeight = ((heightValue - 7f * gap.value) / 7.34f).coerceAtLeast(0f)
    val sciRowHeight = mainRowHeight * 0.78f
    val fullSciBlockValue = 3f * sciRowHeight + 3f * gap.value
    val sciBlockHeight = (fullSciBlockValue * scientificFraction.coerceAtLeast(0f))
        .coerceIn(0f, heightValue)
        .dp

    Column(modifier = modifier) {
        if (showSci && fullSciBlockValue > 0f) {
            // Clip-reveal: the inner column keeps its full height so the
            // scientific keys are revealed as the block grows, and the main
            // keypad slides and resizes in sync.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(sciBlockHeight)
                    .clipToBounds(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(fullSciBlockValue.dp)
                        .alpha(scientificAlpha),
                ) {
                    ScientificRows.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(sciRowHeight.dp),
                            horizontalArrangement = Arrangement.spacedBy(gap),
                        ) {
                            row.forEach { key ->
                                CalcKey(
                                    key = key,
                                    haptics = haptics,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    onClick = { onAction(key.action) },
                                )
                            }
                        }
                        Spacer(Modifier.height(gap))
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            KeypadRows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                ) {
                    row.forEach { key ->
                        CalcKey(
                            key = key,
                            haptics = haptics,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = { onAction(key.action) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcKey(
    key: KeySpec,
    haptics: CalculatorHaptics,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    when (LocalInterfaceStyle.current) {
        InterfaceStyle.MONET -> MonetCalcKey(key, haptics, modifier, onClick)
        InterfaceStyle.GLASMIO -> GlasmioCalcKey(key, haptics, modifier, onClick)
    }
}

/**
 * Glasmio (iOS 27 Liquid Glass) key: translucent glass capsule with a top
 * specular sheen, gradient stroke and soft shadow. Digits use frosted glass,
 * function keys a denser gray glass, operators and equals iOS calculator
 * orange glass. Pressed keys brighten and scale with the M3E spatial spring.
 */
@Composable
private fun GlasmioCalcKey(
    key: KeySpec,
    haptics: CalculatorHaptics,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val glass = LocalGlassColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val tint = when (key.kind) {
        KeyKind.Digit -> if (glass.isDark) glass.container else Color.White.copy(alpha = 0.60f)
        KeyKind.Function -> if (glass.isDark) {
            glass.systemGray4.copy(alpha = 0.72f)
        } else {
            glass.systemGray5.copy(alpha = 0.78f)
        }
        KeyKind.Operator -> glass.calculatorOrange.copy(alpha = if (glass.isDark) 0.78f else 0.86f)
        KeyKind.Equals -> glass.calculatorOrange.copy(alpha = 0.94f)
    }
    val contentColor = when (key.kind) {
        KeyKind.Digit, KeyKind.Function -> glass.content
        KeyKind.Operator, KeyKind.Equals -> Color.White
    }
    val prominent = key.kind == KeyKind.Operator || key.kind == KeyKind.Equals

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = ExpressiveMotion.spatial(),
        label = "glassKeyScale",
    )

    BoxWithConstraints(modifier = modifier) {
        val pillRadius = minOf(maxWidth, maxHeight) / 2
        val shape = RoundedCornerShape(pillRadius)
        val baseSize = (maxHeight.value * 0.40f).coerceIn(15f, 32f)
        val labelSize = if (key.smallLabel) {
            (baseSize * 0.74f).coerceIn(13f, 22f)
        } else {
            baseSize
        }
        val labelWeight = when (key.kind) {
            KeyKind.Digit -> FontWeight(500)
            KeyKind.Function -> FontWeight(510)
            KeyKind.Operator, KeyKind.Equals -> FontWeight(590)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .liquidGlass(
                    shape = shape,
                    tint = tint,
                    colors = glass,
                    pressed = pressed,
                    prominent = prominent,
                    elevation = if (prominent) 10.dp else 7.dp,
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClickLabel = key.description,
                    onClick = {
                        haptics.tick(strong = key.kind == KeyKind.Equals)
                        onClick()
                    },
                )
                .semantics { contentDescription = key.description },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = key.label,
                color = contentColor,
                fontSize = labelSize.sp,
                fontWeight = labelWeight,
                letterSpacing = (-0.4).sp,
                maxLines = 1,
            )
        }
    }
}

/**
 * M3 Expressive key (Monet style).
 *
 * Geometry (corner radius, scale, elevation) is driven by the M3E spatial
 * spring — `ExpressiveMotion.spatial()`, i.e. the expressive default
 * `spring(dampingRatio = 0.8f, stiffness = 380f)` — so the key overshoots
 * slightly and settles instead of easing linearly. Colour uses the matching
 * effects spring (1.0 / 1600).
 *
 * At rest the key is a full pill (`percent = 50`). While pressed it morphs to
 * the M3 "large increased" corner (20dp, or a proportional smaller corner on
 * the shorter scientific keys) and back. The animated shape is applied with
 * `clip`, so background, border and ripple all follow it.
 */
@Composable
private fun MonetCalcKey(
    key: KeySpec,
    haptics: CalculatorHaptics,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    val containerColor = when (key.kind) {
        KeyKind.Digit -> colors.surfaceContainerHigh
        KeyKind.Function -> colors.secondaryContainer
        KeyKind.Operator -> colors.primaryContainer
        KeyKind.Equals -> colors.primary
    }
    val contentColor = when (key.kind) {
        KeyKind.Digit -> colors.onSurface
        KeyKind.Function -> colors.onSecondaryContainer
        KeyKind.Operator -> colors.onPrimaryContainer
        KeyKind.Equals -> colors.onPrimary
    }

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    // Expressive motion tokens: spatial springs move geometry, effects springs
    // change colour. Values are the M3E defaults (0.8/380 and 1.0/1600).
    val spatialDp = ExpressiveMotion.spatial<Dp>()
    val spatialFloat = ExpressiveMotion.spatial<Float>()
    val effectsColor = ExpressiveMotion.effects<Color>()

    BoxWithConstraints(modifier = modifier) {
        // Rest: a full pill, exactly like an M3 Expressive button.
        val pillRadius = minOf(maxWidth, maxHeight) / 2
        // Pressed: morph into the M3 "large increased" corner token, but keep
        // it proportional on the shorter scientific keys so the morph shows.
        val pressedRadius = minOf(PressedCornerRadius, pillRadius * 0.66f)
        val cornerRadius by animateDpAsState(
            targetValue = if (pressed) pressedRadius else pillRadius,
            animationSpec = spatialDp,
            label = "keyCornerRadius",
        )
        val shape = RoundedCornerShape(cornerRadius)

        val scale by animateFloatAsState(
            targetValue = if (pressed) 0.92f else 1f,
            animationSpec = spatialFloat,
            label = "keyScale",
        )
        val elevation by animateDpAsState(
            targetValue = if (pressed) 0.dp else 3.dp,
            animationSpec = spatialDp,
            label = "keyElevation",
        )
        val background by animateColorAsState(
            targetValue = if (pressed) lerp(containerColor, contentColor, 0.16f) else containerColor,
            animationSpec = effectsColor,
            label = "keyColor",
        )
        val borderColor = if (key.kind == KeyKind.Equals) {
            colors.onPrimary.copy(alpha = 0.22f)
        } else {
            colors.outlineVariant.copy(alpha = 0.28f)
        }

        // Keys grow and shrink with the available space, so the keypad stays
        // readable in landscape as well. Captured here because BoxWithConstraints
        // scope is not accessible from the nested Box below.
        val baseSize = (maxHeight.value * 0.42f).coerceIn(15f, 33f)
        val labelSize = if (key.smallLabel) {
            (baseSize * 0.74f).coerceIn(13f, 22f)
        } else {
            baseSize
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .shadow(elevation = elevation, shape = shape, clip = false)
                .clip(shape)
                .background(background)
                .border(1.dp, borderColor, shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = contentColor),
                    onClickLabel = key.description,
                    onClick = {
                        haptics.tick(strong = key.kind == KeyKind.Equals)
                        onClick()
                    },
                )
                .semantics { contentDescription = key.description },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = key.label,
                color = contentColor,
                fontSize = labelSize.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun CalculatorPreview() {
    CalculatorTheme(themeMode = ThemeMode.DARK) {
        CalculatorScreen(
            state = CalculatorUiState(
                expression = "sin(π÷2)+2²",
                preview = "5",
                history = "32÷8 =",
                scientific = true,
            ),
            onAction = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun CalculatorGlasmioPreview() {
    CalculatorTheme(themeMode = ThemeMode.LIGHT, style = InterfaceStyle.GLASMIO) {
        CalculatorScreen(
            state = CalculatorUiState(
                expression = "sin(π÷2)+2²",
                preview = "5",
                history = "32÷8 =",
                scientific = true,
            ),
            onAction = {},
        )
    }
}
