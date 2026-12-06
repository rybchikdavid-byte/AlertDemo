# Alert Demo

Нативное Android-приложение: полноэкранное окно экстренного оповещения для демонстрации.

- Java, без сторонних библиотек;
- сирена генерируется на лету через `AudioTrack` (STREAM_ALARM);
- вибрация через `VibrationEffect` с повтором;
- окно поверх экрана блокировки (`showWhenLocked` + `turnScreenOn`).

## Сборка

APK собирается в GitHub Actions (`.github/workflows/build.yml`) и публикуется в Releases.

## Установка

Скачать `app-debug.apk` из последнего релиза и открыть на телефоне.

Пакет `com.valoria.alertdemo`, minSdk 21, targetSdk 34, arm64 и armeabi-v7a.
