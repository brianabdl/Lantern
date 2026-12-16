# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project uses
[Semantic Versioning](https://semver.org/).

## [Unreleased]

## [1.0.0]

### Added

- Terminal-style launcher with Home and Apps tabs.
- `grep` search on the home tab; Enter launches the best match. Ranking prefers name prefixes,
  then word prefixes, then substrings, and breaks ties by launch count.
- Info and System panels: time, date, battery, app count, RAM, storage, uptime, Android version.
- Favorites, hidden apps (triple-tap the logo to see them) and a long-press menu.
- Optional LSPosed module that replaces the lock screen look inside SystemUI: clock, date,
  battery, camera, torch and lock actions.
- The lock screen restyles SystemUI's notifications to match (monospace, no cards, no app icons)
  and restores them in the pulled-down shade.

[Unreleased]: https://github.com/brianabdl/lantern/compare/v1.0.0...HEAD
[1.0.0]: https://github.com/brianabdl/lantern/releases/tag/v1.0.0
