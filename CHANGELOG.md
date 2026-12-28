# Changelog

## 1.2.0-prerelease4
- Исправлен ввод: после цифр больше не вставляется лишний `×` (implicit-multiply оставлен только для `)`, `%`, `²`, `π`, `e`).
- Glasmio (тёмная тема): OLED-чёрный фон (#000000) с мягкими бликами для глубины стекла.
- Поддержка Android 7.0+ возвращена (`minSdk 24`); на Android < 12 выбор Glasmio скрыт (Liquid Glass требует API 31+), используется Monet.

## 1.2.0-prerelease3
- Glasmio переведён на реальные компоненты v0.1.7 (`glasmio-ui`/`glasmio-preference`): `GlassSurface`, `GlasmioBackdropHost`, `GlasmioIconButton`, `GlasmioBottomSheet`, `GlasmioSegmentedControl`, `GlasmioSwitchPreference`, grouped list/card.
- Размер APK уменьшен: исключены `material-icons-extended`/`sfcompose`/`reorderable`, assets `glasmio/sfcompose` и JNI `libglasmio_liquid_menu_sdf.so`.
- Стек: AGP 9.4.1, Gradle 9.6.0, Kotlin 2.4.21, JDK 21, compile/target SDK 37.1, Compose BOM 2026.09.00 (Material 3 1.4.0).
- Примечание: в этой версии `minSdk` был 31 (Android 12+); в prerelease4 возвращён до 24.

## 1.2.0-prerelease2
- Новый стиль **Glasmio** (iOS 27 Liquid Glass): стеклянные панели/кнопки, iOS-обои, настройки в iOS-sheet (segmented controls/switches).
- Переключатель стиля **Monet / Glasmio**; отдельный переключатель градиента фона для Monet.
- Исправлен контраст/читаемость тёмной темы Glasmio.

## 1.2.0-prerelease
- Научный режим (`sin/cos/tan`, `ln/log`, `√`, `xʸ`, `x²`, `π/e`, скобки) с анимацией.
- Настройки темы: системная/светлая/тёмная.
- Release-подпись APK через GitHub Actions secrets + проверка подписи в CI.

## 1.1.1
- Обновлены скриншоты в README.
- Улучшена читаемость примера/результата.

## 1.1.0
- Первый публичный релиз: нативный калькулятор MD3 (Kotlin + Jetpack Compose, Material 3 Expressive).
