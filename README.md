# Чеки

Локальный журнал личных расходов для Android и iOS. Показывает итог месяца, разбивку по категориям и операции по дням. Добавить расход можно по сумме, категории и необязательной заметке. Удаление запрашивает подтверждение. При первом запуске доступны вымышленные примеры расходов.

## Скриншоты

| Платформа | Журнал | Новый расход |
|---|---|---|
| iOS | <img src="screenshots/ios-dashboard.jpg" width="220" alt="Месячный итог и журнал на iOS"> | <img src="screenshots/ios-form.jpg" width="220" alt="Форма нового расхода на iOS"> |
| Android | <img src="screenshots/android-dashboard.jpg" width="220" alt="Месячный итог и журнал на Android"> | <img src="screenshots/android-form.jpg" width="220" alt="Форма нового расхода на Android"> |

## Сборка

**iOS** — Xcode 26 или новее, iOS 26 или новее, XcodeGen.

```sh
cd ios
xcodegen generate
open Cheki.xcodeproj
```

Выберите симулятор iPhone и запустите схему Cheki.

**Android** — JDK 17, Android SDK 35, Build Tools 35.0.1. Минимальная версия Android — 8.0 (API 26).

```sh
cd android
./gradlew :app:assembleDebug
```

APK находится в `android/app/build/outputs/apk/debug/app-debug.apk`. Чтобы запустить приложение в эмуляторе, можно открыть `android` в Android Studio и выбрать модуль `app`.

## Исходники

- `ios/` — SwiftUI и UserDefaults.
- `android/` — Kotlin, Jetpack Compose, Material 3 и SharedPreferences.
- `shared/` — общие вымышленные операции для первого запуска.

Суммы хранятся в целых копейках. Все данные остаются на устройстве. Иконка нарисована для проекта, значки интерфейса — системные. Исходный код под [лицензией MIT](LICENSE).
