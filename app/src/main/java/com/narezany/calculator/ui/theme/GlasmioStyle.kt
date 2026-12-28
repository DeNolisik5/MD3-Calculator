package com.narezany.calculator.ui.theme

import androidx.compose.ui.graphics.Color
import io.github.neoruaa.glasmio.core.GlassColors

/**
 * App-specific accent on top of the real Glasmio [GlassColors] tokens
 * (Glasmio v0.1.7, `io.github.neoruaa.glasmio.core`).
 */

/** iOS calculator operator tint. */
val GlassColors.calculatorOrange: Color
    get() = if (isDark) Color(0xFFFF9F0A) else Color(0xFFFF9500)
