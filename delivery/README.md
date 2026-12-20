# JGW Syllabus Tracker — app source

This repository contains native app source for Android Timer, Android Teacher, and Windows Timer. It is separate from the website repository.

| App | Package / assembly | Source version |
|---|---|---|
| Timer Android | `com.syllabustracker.app` | 1.0.0 (provisional) |
| Teacher Android | `com.kesug.timerteacher` | 1.0.0 (provisional) |
| Windows | `timer.exe` | 1.0.0 (provisional) |

## Build

Use the GitHub **Actions** tab and run **Build Android APKs and Windows EXE**. The workflow builds both Android projects on Ubuntu and the Windows wrapper on a Windows runner, then uploads downloadable artifacts.

## Important Android signing warning

No original Android signing keystore was included in the supplied source archive. Debug APKs are for testing; release APKs are unsigned. These builds cannot update an existing installation signed with a different/original key. Do not uninstall an existing app or publish these artifacts as production updates until signing continuity and versionCode are verified.

## Windows runtime

The Windows EXE is self-contained for .NET, but the target PC still needs the Microsoft Edge WebView2 Runtime to run the app.

## Update system status

The app source has an empty `UPDATE_ORIGIN`. The independent update service is not deployed/configured by this repository. In-app verified APK installation and safe staged Windows self-update are not implemented; do not describe automatic updating as production-ready.
