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

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

[GPL-3.0](LICENSE). Bundles [DejaVu Sans Mono](https://dejavu-fonts.github.io/) under its [own license](licenses/DejaVu-Fonts.txt).
