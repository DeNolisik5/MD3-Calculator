# MD3 Calculator — нативный Android (Kotlin + Jetpack Compose)

![icon](docs/icon-512.png)

Полностью нативное приложение-калькулятор. Без HTML, JavaScript, WebView и
браузерных движков — только Kotlin, Jetpack Compose и Material 3 Expressive.

| Параметр | Значение |
|---|---|
| Язык | Kotlin 2.0.21 |
| UI | Jetpack Compose (BOM 2025.12.01), Material 3 1.4.0, XML-лейаутов нет |
| Дизайн | Material 3 Expressive + Dynamic Color (Material You / обои) |
| Моушен | M3E-токены: spatial spring 0.8 / 380, effects 1.0 / 1600 |
| Версия | 1.2.0-prerelease (versionCode 4) |
| Gradle / AGP | 8.9 / 8.7.3 |
| compileSdk / minSdk | 35 / 24 (Android 7.0+) |
| Подпись | собственный release-ключ через GitHub Actions Secrets |
| Сборка | GitHub Actions → готовый APK и GitHub Release |

Репозиторий: <https://github.com/DeNolisik5/MD3-Calculator>

## Возможности

- Обычный режим: сложение, вычитание, умножение, деление, проценты, смена
  знака, `AC`, `⌫`, десятичная точка, `=`.
- **Научный режим** (кнопка `ƒx` сверху): `sin`, `cos`, `tan`, `ln`, `log`,
  `√`, `xʸ`, `x²`, `π`, `(`, `)`, `e`. Тригонометрия в радианах; незакрытые
  скобки автоматически закрываются при предпросмотре и `=`.
- Умный парсер с приоритетом операций (`2+3×4 = 14`), степенями (`2^10`,
  `2^0.5`), контекстными процентами (`200+10% = 220`, `200−10% = 180`,
  `200×10% = 20`), неявным умножением (`2π`), точной арифметикой на
  `BigDecimal` (`0.1+0.2 = 0.3`) и живым предпросмотром результата.
- Деление на ноль, корень из отрицательного числа, логарифм от
  неположительного — понятное сообщение вместо краша.
- Состояние в `ViewModel` + `StateFlow`, продублировано в `SavedStateHandle`:
  выражение, история и научный режим переживают поворот и смерть процесса.
- **Верхняя группа кнопок** справа: научный режим + настройки. Внешние углы
  полностью скруглены, внутренние — меньше (MD3 connected button group),
  между кнопками 2dp. Кнопка научного режима морфит ширину и цвет.
- **Настройки темы**: системная / светлая / тёмная, применяется сразу и
  сохраняется в `SharedPreferences`. Dynamic Color на Android 12+ сохранён.
- Haptic feedback на каждое нажатие: key-tick + `EFFECT_TICK`; для «=» —
  `EFFECT_CLICK`.
- Клавиши в духе M3 Expressive: в покое — таблетка, при нажатии радиус
  морфится в *large increased* (20dp, у коротких научных клавиш —
  пропорционально меньше). Геометрия на M3E spatial-спринге `0.8 / 380`
  (`ExpressiveMotion.spatial()`), цвет — на effects-спринге `1.0 / 1600`.
  Ripple и рамка обрезаются по анимированной форме.
- Переключение научного режима анимируется тем же spatial-спрингом: клавиши
  плавно двигаются и меняют размер, научные ряды раскрываются с overshoot и
  мягко проявляются (effects); дисплей и клавиатура делят высоту плавно.
- Адаптивная вёрстка: портрет — колонка, ландшафт — компактный режим.

## Что нового в 1.2.0-prerelease

- Научный режим с морфингом раскладки и набором научных функций.
- Связанная группа кнопок сверху справа (научный режим + настройки).
- Диалог настроек с переключением системной / светлой / тёмной темы.
- Реальная release-подпись: отдельный keystore в GitHub Actions Secrets,
  R8 + shrinkResources, проверка подписи в CI, автопубликация релиза по тегу.
- Подробности — в [CHANGELOG.md](CHANGELOG.md).

## Прошлые версии

- **1.1.1** — убран верхний заголовок, в релиз идёт оптимизированный APK.
- **1.1.0** — M3E-моушен клавиш (морфинг радиуса, spatial/effects спринги).
- **1.0.0** — первый релиз.

## Структура проекта

```
native-calculator/
├── .github/workflows/build.yml        # сборка, подпись, публикация релиза
├── CHANGELOG.md                       # заметки к релизу
├── app/
│   ├── build.gradle.kts               # версия, release signing из env
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/narezany/calculator/
│       │   │   ├── MainActivity.kt             # тема, системные бары
│       │   │   ├── calc/
│       │   │   │   ├── CalculatorEngine.kt     # парсер и математика
│       │   │   │   └── CalculatorViewModel.kt  # StateFlow + SavedStateHandle
│       │   │   ├── settings/
│       │   │   │   └── SettingsViewModel.kt    # SharedPreferences (тема)
│       │   │   └── ui/
│       │   │       ├── CalculatorScreen.kt     # дисплей, клавиатура, верхняя группа
│       │   │       ├── SettingsDialog.kt       # диалог настроек
│       │   │       ├── Haptics.kt
│       │   │       └── theme/                  # Color.kt, Theme.kt, Type.kt, Motion.kt
│       │   └── res/                            # строки, темы, adaptive-иконки
│       └── test/java/com/narezany/calculator/CalculatorEngineTest.kt
├── docs/icon-512.png
├── gradle/wrapper/…
├── tools/make_icon.py                 # генератор иконки (Python + Pillow)
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
└── README.md
```

## Локальная сборка

Нужны JDK 17 и Android SDK (проще всего — Android Studio).

```bash
# из папки native-calculator
chmod +x gradlew
./gradlew :app:assembleDebug

# юнит-тесты движка выражений
./gradlew :app:testDebugUnitTest

# готовый APK: app/build/outputs/apk/debug/app-debug.apk
```

Без переменных окружения release собирается с debug-ключом (удобно локально).
Для настоящей подписи задайте `ANDROID_KEYSTORE_FILE`, `ANDROID_KEYSTORE_PASSWORD`,
`ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`.

## Как скачать APK

Готовый APK лежит в релизах:
<https://github.com/DeNolisik5/MD3-Calculator/releases> — у релиза
`v1.2.0-prerelease` прикреплён `MD3-Calculator-1.2.0-prerelease.apk`
(release, R8, подписан настоящим release-ключом).

> **Важно:** подпись 1.2.0 отличается от 1.1.1 (там был debug-ключ). Перед
> установкой удалите старую версию приложения, иначе Android не даст обновить.

Либо соберите сами через Actions:

1. Откройте репозиторий → вкладка **Actions**.
2. Выберите workflow **Build APK** → последний запуск.
3. Внизу страницы, блок **Artifacts**:
   - `native-calculator-release-apk` — оптимизированный APK (~1.3 МБ);
   - `native-calculator-debug-apk` — debug-вариант для отладки.
4. Скачайте ZIP, распакуйте, установите APK, разрешив установку из
   неизвестных источников.

Сборка запускается на каждый `push` в `main`, на тег `v*` (тогда же
публикуется GitHub Release) и вручную: **Actions → Build APK → Run workflow**.

## Release-подпись и секреты

- Keystore (PKCS12, RSA 3072, alias `md3calculator`) и пароли хранятся только
  в GitHub Actions Secrets репозитория и в зашифрованном виде передаются в
  workflow. В репозиторий и архивы ключ не попадает.
- Секреты: `ANDROID_KEYSTORE_BASE64` (keystore в base64),
  `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`.
- Workflow декодирует ключ во временный файл раннера, после сборки проверяет
  сертификат через `apksigner verify --print-certs` и удаляет временный файл.
- При пуше тега вида `v1.2.0-prerelease` job `release` скачивает release APK,
  переименовывает его в `MD3-Calculator-<версия>.apk` и создаёт GitHub Release
  (теги с `-` помечаются как prerelease).

## Архив проекта

Рядом лежит `native-calculator.zip` — тот же проект (без `.git`), если нужно
передать его или распаковать заново.

## Пересобрать иконку

```bash
pip install --break-system-packages pillow
python3 tools/make_icon.py
```

Скрипт рисует иконку с нуля: градиент, белая «карточка» калькулятора, дисплей и
клавиши, акцентная клавиша «=»; раскладывает PNG по всем плотностям
(adaptive foreground/background/monochrome, legacy, круглая) и `docs/icon-512.png`.

## Примечания

- Dynamic Color работает на Android 12+; ниже — фирменная фиолетово-розовая
  тема. Выбор светлой/тёмной темы применяется к обеим палитрам.
- Приложение не требует интернета и не собирает данных.
- Единственное разрешение — `VIBRATE` (виброотклик).

## Лицензия

MIT — см. `LICENSE`.
