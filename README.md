# Komori

[![Build & Test](https://github.com/klein-art/komori-app/actions/workflows/build.yml/badge.svg)](https://github.com/klein-art/komori-app/actions/workflows/build.yml)

Komori is a free and open-source manga, webtoon and comic reader for Android.
It focuses on a clean reading experience, a customizable library, offline
downloads and broad tracker support.

Komori is an independent fork of [Mihon](https://github.com/mihonapp/mihon), which
continues the [Tachiyomi](https://github.com/tachiyomiorg/tachiyomi) project. It is
not affiliated with or endorsed by either project.

## Features

- Local reading of content.
- Configurable reader with multiple viewing modes, reading directions and
  display settings.
- Tracker support for MangaBaka, MyAnimeList, AniList, Kitsu, MangaUpdates,
  Shikimori, Bangumi and Hikka.
- Library categories, filters and automatic chapter updates.
- Offline downloads with a dedicated downloaded-library view.
- Light and dark themes.
- Local and cloud backup support.

Komori requires Android 8.0 or newer.

## Download

APK builds are published on the
[Releases](https://github.com/klein-art/komori-app/releases) page.

## Building

You need the Android SDK and a JDK compatible with the project's Gradle setup.

```shell
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`.

To run the project checks:

```shell
./gradlew check
```

## Project layout

- `app`: Android application and Compose UI.
- `domain`: use cases, models and repository contracts.
- `data`: database, network and repository implementations.
- `source-api`, `source-local`: source and local-reading APIs.
- `i18n`: translated UI strings.

## Contributing

Bug reports and pull requests are welcome in the
[Komori repository](https://github.com/klein-art/komori-app). See
[CONTRIBUTING.md](CONTRIBUTING.md) for details.

Before opening an issue, check that the problem is reproducible with the latest
build and include the app version, Android version and relevant logs.

Translations live in `i18n/src/commonMain/moko-resources`; missing or corrected
strings can be submitted as a pull request.

## Credits and license

Komori is distributed under the Apache License, Version 2.0. See [LICENSE](LICENSE)
for the full text and [NOTICE](NOTICE) for attribution.

Komori is based on the open-source Mihon and Tachiyomi projects. Their original
copyright notices are preserved in the license and source files.

## Disclaimer

Komori does not host or provide any content. Sources and extensions are
provided by third parties, and their use is the responsibility of the user.
