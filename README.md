# JGW App Build

Private repository for building the Android Timer APK, Android Teacher APK, and Windows Timer EXE without mixing them into the update website repository.

## Build from iPhone

1. Open the **Actions** tab.
2. Select **Build Android APKs and Windows EXE**.
3. Tap **Run workflow** and run it on `main`.
4. Open the completed workflow run.
5. Download `android-apks` and/or `windows-timer-exe` from **Artifacts**.

## Required source layout

The build workflow expects the native source projects at:

- `delivery/apps/android` (Gradle multi-project containing `:timer` and `:teacher`)
- `delivery/apps/windows/TimerWindows/TimerWindows.csproj`

The source archive must be added to this repository with that exact `delivery/` directory structure before the workflow can build. The update website source is intentionally not built here.

## Important signing note

Android artifacts named `*-DEBUG-TEST-ONLY.apk` are debug builds for testing. Artifacts named `*-UNSIGNED.apk` are unsigned and are not normal installable releases. Do not publish them as updates to an existing installation. Updating an existing Android app requires its original signing key and a higher versionCode. No signing key is stored in this repository.

The Windows artifact is a self-contained x64 executable. The target PC still needs the Microsoft Edge WebView2 Runtime to run the app.
