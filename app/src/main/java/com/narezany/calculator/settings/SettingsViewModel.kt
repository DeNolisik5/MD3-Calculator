package com.narezany.calculator.settings

import android.app.Application
import android.content.Context
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import com.narezany.calculator.ui.theme.InterfaceStyle
import com.narezany.calculator.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Small settings store backed by SharedPreferences:
 * interface style (Monet / Glasmio), theme mode (system / light / dark)
 * and the Monet background-gradient switch.
 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(readThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _interfaceStyle = MutableStateFlow(readInterfaceStyle())
    val interfaceStyle: StateFlow<InterfaceStyle> = _interfaceStyle.asStateFlow()

    private val _backgroundGradient = MutableStateFlow(
        prefs.getBoolean(KEY_BACKGROUND_GRADIENT, true)
    )
    val backgroundGradient: StateFlow<Boolean> = _backgroundGradient.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        if (_themeMode.value == mode) return
        _themeMode.value = mode
        prefs.edit().putString(KEY_THEME_MODE, mode.storageValue()).apply()
    }

    fun setInterfaceStyle(style: InterfaceStyle) {
        val resolved = if (!supportsGlasmioStyle) InterfaceStyle.MONET else style
        if (_interfaceStyle.value == resolved) return
        _interfaceStyle.value = resolved
        prefs.edit().putString(KEY_INTERFACE_STYLE, resolved.storageValue()).apply()
    }

    fun setBackgroundGradient(enabled: Boolean) {
        if (_backgroundGradient.value == enabled) return
        _backgroundGradient.value = enabled
        prefs.edit().putBoolean(KEY_BACKGROUND_GRADIENT, enabled).apply()
    }

    private fun readThemeMode(): ThemeMode {
        val raw = prefs.getString(KEY_THEME_MODE, null) ?: return ThemeMode.SYSTEM
        return ThemeMode.entries.firstOrNull { it.storageValue() == raw } ?: ThemeMode.SYSTEM
    }

    private fun readInterfaceStyle(): InterfaceStyle {
        if (!supportsGlasmioStyle) return InterfaceStyle.MONET
        val raw = prefs.getString(KEY_INTERFACE_STYLE, null) ?: return InterfaceStyle.MONET
        return InterfaceStyle.entries.firstOrNull { it.storageValue() == raw } ?: InterfaceStyle.MONET
    }

    // Explicit strings so R8 optimisations of enum names can never break the
    // persisted preference.
    private fun ThemeMode.storageValue(): String = when (this) {
        ThemeMode.SYSTEM -> "system"
        ThemeMode.LIGHT -> "light"
        ThemeMode.DARK -> "dark"
    }

    private fun InterfaceStyle.storageValue(): String = when (this) {
        InterfaceStyle.MONET -> "monet"
        InterfaceStyle.GLASMIO -> "glasmio"
    }

    companion object {
        /** Glasmio Liquid Glass library requires API 31+. */
        val supportsGlasmioStyle: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        private const val PREFS_NAME = "calculator_settings"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_INTERFACE_STYLE = "interface_style"
        private const val KEY_BACKGROUND_GRADIENT = "background_gradient"
    }
}
