<div align="center">

# Lantern

A terminal-style home screen and lock screen for Android.

[![CI](https://github.com/brianabdl/Lantern/actions/workflows/ci.yml/badge.svg)](https://github.com/brianabdl/Lantern/actions/workflows/ci.yml)
[![License: GPL v3](https://img.shields.io/badge/license-GPLv3-blue.svg)](LICENSE)
![Android 7.0+](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)

<a href="docs/media/demo.mp4"><img src="docs/media/demo.gif" alt="Lantern demo: lock screen, app search, app list, filtering and the long-press menu" width="100%"></a>

</div>

<p align="center">
  <img src="docs/media/home.png" alt="Home tab" width="30%">
  &nbsp;
  <img src="docs/media/apps.png" alt="Apps tab" width="30%">
  &nbsp;
  <img src="docs/media/lock.png" alt="Lock screen" width="30%">
</p>

## Features

Launcher

- Search with `grep`: type a few letters and press Enter to open the best match. Results are
  ranked by name prefix, then word prefix, then substring, then how often you open the app.
- Info and System panels: time, date, battery, RAM, storage, uptime and Android version.
- Favorites, a full app list with a `/` filter, and a long-press menu to favorite, hide or open app info.
- Hidden apps, shown by triple-tapping the logo.
- Hidden status bar; swipe down from the top edge to show it.

Lock screen (optional, requires root and LSPosed)

- Clock, date, battery, and camera, torch and lock actions.
- System notifications restyled to match. Tapping, dismissing and expanding work as usual.
- Unlocking (swipe, fingerprint, PIN) is handled by the system and is unchanged.

Lantern requests no permissions and has no internet access.

## Install

1. Download the APK from [Releases](https://github.com/brianabdl/Lantern/releases) and install it.
2. Set Lantern as the default home app in Settings › Apps › Default apps › Home app.

To enable the lock screen:

1. In LSPosed, enable Lantern and select System UI in its scope.
2. Reboot, or restart SystemUI: `su -c 'killall com.android.systemui'`.

> [!NOTE]
> The lock screen module is tested on TECNO HiOS (Android 15) only. It locates SystemUI views
> by ID, which can differ between ROMs. On an unsupported ROM it does nothing rather than
> crashing SystemUI. Compatibility reports are welcome in [issues](https://github.com/brianabdl/Lantern/issues/new/choose).

## Build

Requires the Android SDK (API 37) and JDK 17+. Gradle provisions JDK 25 for the build.

```bash
git clone https://github.com/brianabdl/Lantern.git
cd Lantern
./gradlew assembleDebug
./gradlew testDebugUnitTest lintDebug
```

Release builds are signed only when these environment variables (or the matching Gradle
properties) are set; otherwise the APK is unsigned.

| Environment variable        | Gradle property            |
| --------------------------- | -------------------------- |
| `LANTERN_KEYSTORE`          | `lantern.keystore`         |
| `LANTERN_KEYSTORE_PASSWORD` | `lantern.keystorePassword` |
| `LANTERN_KEY_ALIAS`         | `lantern.keyAlias`         |
| `LANTERN_KEY_PASSWORD`      | `lantern.keyPassword`      |

## Project structure

```
app/src/main/java/com/lantern/android/
├── MainActivity.kt          Home and Apps tabs (Jetpack Compose)
├── Search.kt                Search ranking
├── AppRepository.kt         Apps, launching, favorites, hidden apps
├── SystemStatus.kt          Battery, memory, storage, uptime
├── ui/                      Panels, palette, typography
└── xposed/                  LSPosed module, runs inside SystemUI
    ├── SystemUiHook.kt
    ├── LockScreenView.kt
    └── KeyguardNotifications.kt
```

The lock screen is drawn beneath SystemUI's notifications and bouncer. Stock lock screen
elements are made transparent rather than removed, so SystemUI keeps handling unlocking,
notifications and biometrics.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

[GPL-3.0](LICENSE). Bundles [DejaVu Sans Mono](https://dejavu-fonts.github.io/) under its [own license](licenses/DejaVu-Fonts.txt).
