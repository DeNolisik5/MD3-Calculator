package com.narezany.calculator

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.narezany.calculator.settings.SettingsViewModel
import com.narezany.calculator.ui.CalculatorRoute
import com.narezany.calculator.ui.theme.CalculatorTheme
import com.narezany.calculator.ui.theme.ThemeMode

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Draw behind the system bars; Compose handles the insets.
        enableEdgeToEdge()

        setContent {
            val settings: SettingsViewModel = viewModel()
            val themeMode by settings.themeMode.collectAsStateWithLifecycle()
            val interfaceStyle by settings.interfaceStyle.collectAsStateWithLifecycle()
            val backgroundGradient by settings.backgroundGradient.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            // Keep status/navigation bar icons readable for the chosen theme.
            LaunchedEffect(darkTheme) {
                val barStyle = SystemBarStyle.auto(
                    AndroidColor.TRANSPARENT,
                    AndroidColor.TRANSPARENT,
                ) { darkTheme }
                this@MainActivity.enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle,
                )
            }

            CalculatorTheme(themeMode = themeMode, style = interfaceStyle) {
                CalculatorRoute(
                    themeMode = themeMode,
                    interfaceStyle = interfaceStyle,
                    backgroundGradient = backgroundGradient,
                    onThemeModeChange = settings::setThemeMode,
                    onInterfaceStyleChange = settings::setInterfaceStyle,
                    onBackgroundGradientChange = settings::setBackgroundGradient,
                )
            }
        }
    }
}
