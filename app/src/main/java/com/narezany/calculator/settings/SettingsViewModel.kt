package com.narezany.calculator.settings

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.narezany.calculator.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Small settings store backed by SharedPreferences.
 * For now it only holds the theme choice (system / light / dark); future
 * settings can be added here without touching the calculator state.
 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _themeMode = MutableStateFlow(readThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        if (_themeMode.value == mode) return
        _themeMode.value = mode
        prefs.edit().putString(KEY_THEME_MODE, mode.storageValue()).apply()
    }

    private fun readThemeMode(): ThemeMode {
        val raw = prefs.getString(KEY_THEME_MODE, null) ?: return ThemeMode.SYSTEM
        return ThemeMode.entries.firstOrNull { it.storageValue() == raw } ?: ThemeMode.SYSTEM
    }

    // Explicit strings so R8 optimisations of enum names can never break the
    // persisted preference.
    private fun ThemeMode.storageValue(): String = when (this) {
        ThemeMode.SYSTEM -> "system"
        ThemeMode.LIGHT -> "light"
        ThemeMode.DARK -> "dark"
    }

    companion object {
        private const val PREFS_NAME = "calculator_settings"
        private const val KEY_THEME_MODE = "theme_mode"
    }
}
