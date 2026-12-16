# Contributing to Lantern

Thanks for helping. Lantern is small on purpose, so the best contributions keep it minimal,
fast and terminal-like.

## Reporting bugs

Use the [issue templates](https://github.com/brianabdl/Lantern/issues/new/choose). For lock
screen problems, always include your device, ROM, Android version and LSPosed version: the
module depends on SystemUI's view IDs, which differ between ROMs.

## ROM compatibility reports

A report that the lock screen module works, or exactly what breaks, on a ROM other than TECNO
HiOS is very useful. A screenshot of the lock screen and the `Lantern:` lines from LSPosed's
module log are usually enough to add support. Remove personal notification content first.

## Development setup

1. Open the project in Android Studio, or use the Gradle wrapper from a terminal.
2. Build and test:

   ```bash
   ./gradlew assembleDebug
   ./gradlew testDebugUnitTest lintDebug
   ```

3. For the launcher, install the debug APK and set Lantern as the home app.
4. For the lock screen, enable the module in LSPosed with System UI in scope. After every
   install, restart SystemUI so the new code loads:

   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   adb shell su -c 'killall com.android.systemui'
   ```

   Installing an update stops the launcher, so press Home once afterwards to bring Lantern back.

## Guidelines

- **Kotlin style:** the official Kotlin style (`kotlin.code.style=official`), 4-space indent,
  120-column lines. See `.editorconfig`.
- **Comments explain why,** not what. Platform quirks and ROM-specific workarounds always get a
  comment.
- **Lock screen code runs inside SystemUI.** Never let an exception escape a hook: a crash there
  takes down the status bar and lock screen. Wrap new hook code in the existing guards, and
  prefer hiding system views (alpha, visibility) over removing them.
- **Tests:** logic that does not need a device, like search ranking, gets a unit test in
  `app/src/test`.
- **One change per pull request,** with screenshots for anything visible.

## Commit messages

Use [Conventional Commits](https://www.conventionalcommits.org/), for example
`feat(lock): show next alarm` or `fix(search): rank word prefixes above substrings`.

## License

By contributing, you agree that your contributions are licensed under the
[GNU GPL v3.0](LICENSE), like the rest of the project.
