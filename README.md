<div align="center">

# lantern.

**A terminal-style home screen and lock screen for Android.**
Launch apps without the noise.

[![CI](https://github.com/brianabdl/Lantern/actions/workflows/ci.yml/badge.svg)](https://github.com/brianabdl/Lantern/actions/workflows/ci.yml)
[![License: GPL v3](https://img.shields.io/badge/license-GPLv3-blue.svg)](LICENSE)
![Android 7.0+](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)

<a href="docs/media/demo.mp4"><img src="docs/media/demo.gif" alt="Lantern demo: the lock screen, searching for an app, the app table, filtering, and the long-press menu" width="100%"></a>

<sub>Click the animation for the full-quality video.</sub>

</div>

## Screenshots

<p align="center">
  <img src="docs/media/home.png" alt="Home tab: logo, Info and System panels, grep prompt and favorites" width="30%">
  &nbsp;
  <img src="docs/media/apps.png" alt="Apps tab: every installed app in a name and package table" width="30%">
  &nbsp;
  <img src="docs/media/lock.png" alt="Lock screen: clock, date, battery, camera, torch and lock actions, restyled notification" width="30%">
</p>

## Features

### Launcher

- **`grep` to launch.** Type a few letters and the best match is highlighted; Enter opens it.
  Matches are ranked by where the text appears (start of the name, start of a word, anywhere),
  then by how often you open each app.
- **Info and System panels.** Time, date, battery, app count, RAM, storage, uptime and Android version.
- **Favorites** on the home tab, in the order you add them.
- **Apps tab.** Every installed app in one table, name and package side by side, with a `/` filter.
- **Long-press menu.** Favorite, hide, or open the app's system info page.
- **Hidden apps.** Hidden apps drop out of search and the app list. Triple-tap the logo to see them.
- **Distraction-free.** The status bar stays hidden; swipe down from the top edge to peek at it.
- Follows the system 12/24-hour setting and font size.

### Lock screen (optional, needs root and LSPosed)

- Replaces the system lock screen look with Lantern's: clock, date, battery, and
  `[ camera ]` `[ torch ]` `[ lock ]` actions.
- Restyles the system's own notifications to match: monospace text, no cards, no app icons.
  Tap, swipe-to-dismiss and expand still work, because they are still SystemUI's notifications.
- Leaves security alone. Swipe up, fingerprint and the PIN screen are the system's own and
  work exactly as before.

### Privacy

Lantern asks for no permissions and has no internet access: no analytics, no tracking. Favorites, hidden apps
and launch counts stay in the app's private storage on your phone.

## Install

1. Download the latest APK from [Releases](https://github.com/brianabdl/Lantern/releases) and install it.
2. Press Home and choose **Lantern**, then **Always**.
   You can also set it in **Settings › Apps › Default apps › Home app**.

### Lock screen module

The lock screen runs inside SystemUI as an [LSPosed](https://github.com/LSPosed/LSPosed) module,
so it needs a rooted phone with LSPosed installed.

1. Open LSPosed, enable **Lantern**, and tick **System UI** in its scope.
2. Reboot, or restart SystemUI from a root shell: `su -c 'killall com.android.systemui'`.

> [!IMPORTANT]
> The module has been tested on **TECNO HiOS (Android 15)** only. It finds the lock screen's
> parts by their view IDs, and other ROMs may name them differently. Every hook is wrapped in
> error handling, so on an unsupported ROM it does nothing instead of crashing SystemUI.
> If it does not work on your phone, please [open an issue](https://github.com/brianabdl/Lantern/issues/new/choose)
> with your device and ROM.

## Build from source

Requirements: the Android SDK (API 37) and JDK 17 or newer to start Gradle. Gradle downloads
the JDK the build itself uses (25) on first run.

```bash
git clone https://github.com/brianabdl/Lantern.git
cd Lantern
./gradlew assembleDebug          # app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest lintDebug
```

Release builds are signed from environment variables (or the same names as Gradle properties),
never from files in the repository:

| Environment variable        | Gradle property            |
| --------------------------- | -------------------------- |
| `LANTERN_KEYSTORE`          | `lantern.keystore`         |
| `LANTERN_KEYSTORE_PASSWORD` | `lantern.keystorePassword` |
| `LANTERN_KEY_ALIAS`         | `lantern.keyAlias`         |
| `LANTERN_KEY_PASSWORD`      | `lantern.keyPassword`      |

Without them, `./gradlew assembleRelease` produces an unsigned APK.

## How it works

```
app/src/main/java/com/lantern/android/
├── MainActivity.kt        Home and Apps tabs (Jetpack Compose)
├── Search.kt              Match ranking for grep and the / filter
├── AppRepository.kt       Installed apps, launching, favorites, hidden apps, launch counts
├── SystemStatus.kt        Battery, RAM, storage and uptime
├── ui/                    Bordered panels, hint bar, terminal palette and typography
└── xposed/                Lock screen module, loaded by LSPosed into SystemUI
    ├── SystemUiHook.kt          Entry point; inserts the lock screen view and keeps it in sync
    ├── LockScreenView.kt        The lock screen itself, built from plain Views
    └── KeyguardNotifications.kt Restyles SystemUI's notification rows, restores them in the shade
```

The lock screen draws **behind** SystemUI's own notifications and bouncer, and hides the stock
clock and shortcuts by making them transparent rather than removing them. SystemUI's
controllers keep running untouched, which is what keeps unlocking, notifications and biometrics
working.

## Contributing

Bug reports, ROM compatibility reports and pull requests are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

Lantern is free software, released under the [GNU General Public License v3.0](LICENSE).

It bundles [DejaVu Sans Mono](https://dejavu-fonts.github.io/), under its
[own license](licenses/DejaVu-Fonts.txt).
