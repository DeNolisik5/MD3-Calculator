# Changelog

## 1.2.0-prerelease4

- Исправлен баг ввода: после каждой цифры ошибочно вставлялся знак умножения (сломанный implicit-multiply для цифр).
- Фон Glasmio в тёмной теме сделан OLED-чёрным (чистый чёрный с лёгкими бликами для глубины стекла).
- Возвращена поддержка Android 7.0+ (minSdk 24). На Android < 12 стиль Glasmio недоступен (библиотека Liquid Glass требует API 31+), выбор интерфейса скрыт, используется Monet.

## 1.2.0-prerelease3

- Glasmio-стиль переведён на реальные компоненты Glasmio v0.1.7 (`io.github.neoruaa.glasmio:glasmio-ui`/`glasmio-preference`) вместо самописной имитации: `GlassSurface` с нативной Liquid Glass-рефракцией/материалами, `GlasmioBackdropHost`, `GlasmioIconButton`, `GlasmioBottomSheet`, `GlasmioSheetTopToolbar`, `GlasmioSegmentedControl`, `GlasmioSwitchPreference`, сгруппированные списки/карточки.
- Настройки Glasmio теперь используют настоящий iOS-style sheet и grouped-list компоненты библиотеки; поведение Monet-настроек сохранено.
- Оптимизация размера APK: исключены неиспользуемые зависимости (`material-icons-extended`, `sfcompose`, `reorderable`), из merge исключены bundled SF Symbols assets (`assets/glasmio/sfcompose`, ~75 MB в AAR) и неиспользуемая JNI-библиотека `libglasmio_liquid_menu_sdf.so`.
- Сборка обновлена под стек Glasmio: AGP 9.4.1, Gradle 9.6.0, Kotlin 2.4.21, JDK 21, compileSdk/targetSdk 37 (Android 16 / 37.1), Compose BOM 2026.09.00, Material 3 1.4.0, core-ktx 1.20.0, activity-compose 1.13.0, lifecycle 2.11.1.
- **Важно:** `minSdk` поднят до 31 (Android 12+). Поддержка Android 7–11 (API 24–30) прекращена, так как Glasmio требует API 31+.

## 1.2.0-prerelease2

- Новый стиль интерфейса **Glasmio** (iOS 27 Liquid Glass): стеклянные панели/кнопки, iOS-обои, настройки в виде iOS-sheet с segmented controls и переключателями.
- Переключатель стиля интерфейса в настройках: **Monet** (Material 3 Expressive) / **Glasmio**.
- Отдельный переключатель градиента фона для темы Monet (в Glasmio используются фирменные iOS-обои).
- Исправлена тёмная тема Glasmio (читаемость/контраст), обновлены превью и документация.

## 1.2.0-prerelease

- Научный режим калькулятора (`sin/cos/tan`, `ln/log`, `√`, степень, скобки, `π/e`, `x²`) с анимированным переключением.
- Настройки темы: системная/светлая/тёмная.
- Настроена release-подпись APK через GitHub Actions secrets и проверка подписи/сертификата в CI.
- Обновлены README/документация и скриншоты.

## 1.1.1

- Актуальные скриншоты приложения в README.
- Улучшена читаемость отображения примера/результата.

## 1.1.0

- Первый публичный релиз нативного калькулятора MD3 (Kotlin + Jetpack Compose, Material 3 Expressive).
