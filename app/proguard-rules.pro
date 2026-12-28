# Compose and AndroidX ship their own consumer rules, nothing special is required here.
# Keep the calculator entry point (used from the manifest and reflection-free anyway).
-keep class com.narezany.calculator.MainActivity { *; }

# The ViewModel is created reflectively by SavedStateViewModelFactory; keep its
# (SavedStateHandle) constructor so the R8 release build can always instantiate it.
-keepclassmembers class com.narezany.calculator.calc.CalculatorViewModel {
    <init>(androidx.lifecycle.SavedStateHandle);
}

# SettingsViewModel is an AndroidViewModel instantiated by AndroidViewModelFactory.
-keepclassmembers class com.narezany.calculator.settings.SettingsViewModel {
    <init>(android.app.Application);
}

# Optional Glasmio icon/layout backends are excluded from this app (assets and
# Gradle modules); the calculator does not call them, so silence R8's warnings.
-dontwarn androidx.compose.material.icons.**
-dontwarn com.nevoit.sfcompose.**
-dontwarn sh.calvin.reorderable.**
