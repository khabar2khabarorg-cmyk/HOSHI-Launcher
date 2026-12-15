# HOSHI Launcher

A lightweight, offline-first Android home launcher designed for older and low-memory phones such as the Samsung Galaxy A20s.

## Features
- Minimal dark interface with a purple accent
- Search installed launcher apps
- Launch apps with one tap
- No ads, analytics, accounts, or network permission
- Android 8.0 (API 26) and newer
- Small native Kotlin app with no third-party runtime dependencies

## Build
Open this project in Android Studio, or run:

```bash
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions builds the debug APK on every push to `main` and on manual workflow dispatch. Download the `HOSHI-Launcher-debug-apk` artifact from the Actions run.

## Install
Install the APK, press the phone's Home button, and choose HOSHI Launcher. You can change the default launcher later in Android Settings > Apps > Default apps > Home app.

## Privacy
The app requests no internet permission and does not collect or transmit user data.
