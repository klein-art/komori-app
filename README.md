<div align="center">
  <img src=".github/assets/logo.png" width="140" alt="Komori">
  <h1>Komori</h1>
  <p>A free and open-source manga, webtoon and comic reader for Android.</p>
  <p>
    <a href="https://github.com/klein-art/komori-app/actions/workflows/build.yml"><img src="https://github.com/klein-art/komori-app/actions/workflows/build.yml/badge.svg" alt="Build & Test"></a>
    <a href="https://github.com/klein-art/komori-app/releases"><img src="https://img.shields.io/github/v/release/klein-art/komori-app" alt="Latest release"></a>
    <a href="LICENSE"><img src="https://img.shields.io/badge/license-Apache--2.0-blue" alt="License: Apache 2.0"></a>
  </p>
</div>

Komori focuses on a clean reading experience, a customizable library, offline
downloads and broad tracker support. It is built with Kotlin and Jetpack
Compose and follows Material 3.

Komori is an independent fork of [Mihon](https://github.com/mihonapp/mihon), which
continues the [Tachiyomi](https://github.com/tachiyomiorg/tachiyomi) project. It is
not affiliated with or endorsed by either project.

## العربية

كوموري قارئ مانغا وويبتون وقصص مصوّرة مجاني ومفتوح المصدر لأندرويد، بواجهة
عربية كاملة تدعم الاتجاه من اليمين إلى اليسار.

- تصميم «Ink & Vermilion» بخطوط عناوين تحريرية وفواصل رفيعة ووضع داكن حقيقي.
- تنزيل الفصول للقراءة دون اتصال، وتبويب «التنزيلات» يعرض كل ما نزّلته حتى لو لم
  يكن في المكتبة.
- مزامنة تقدّم القراءة مع MangaBaka وMyAnimeList وAniList وKitsu وغيرها.
- بلا تتبّع ولا إعلانات، والتطبيق لا يستضيف أي محتوى.

[حمّل أحدث إصدار](https://github.com/klein-art/komori-app/releases) — يتطلب أندرويد 8.0
أو أحدث. راجع [ROADMAP.md](ROADMAP.md) لمعرفة ما هو قادم. للمزيد من
اللقطات وخطوات التثبيت، افتح [موقع كوموري](https://klein-art.github.io/komori-app/).

## Why Komori instead of Mihon?

Komori is a young fork and does not try to beat Mihon feature for feature. It is
for people who want a different look and a few changed behaviours:

- **Its own visual identity.** The interface follows an "Ink & Vermilion" theme:
  warm ink-black surfaces, washi-coloured text, editorial serif headings and
  hairline dividers. See
  [docs/design/DESIGN_PLAN.md](docs/design/DESIGN_PLAN.md) for the full direction.
- **A downloads view that lists everything you downloaded**, including titles
  that are not in your library, and refreshes while downloads change.
- **No telemetry and no upstream branding.** Published builds ship without crash
  reporting and without Mihon's links or support campaign.

Everything else — reading modes, trackers, backup, library categories — follows
Mihon, and Komori can pick up fixes from upstream.

## Screenshots

| Discover | Library | History | Profile |
| --- | --- | --- | --- |
| <img src="docs/screenshots/discover.jpg" width="180" alt="Discover screen"> | <img src="docs/screenshots/library.jpg" width="180" alt="Library screen"> | <img src="docs/screenshots/history.jpg" width="180" alt="History screen"> | <img src="docs/screenshots/profile.jpg" width="180" alt="Profile screen"> |

## Features

- Local reading of content.
- Configurable reader with multiple viewing modes, reading directions and
  display settings.
- Tracker support for MangaBaka, MyAnimeList, AniList, Kitsu, MangaUpdates,
  Shikimori, Bangumi and Hikka.
- Library categories, filters and automatic chapter updates.
- Offline downloads with a dedicated downloaded-library view that lists every
  downloaded title, including ones that are not in the library.
- Light and dark themes.
- Local and cloud backup support.

## Download

Komori requires Android 8.0 or newer.

APK builds are published on the
[Releases](https://github.com/klein-art/komori-app/releases) page. Download the
`arm64-v8a` build unless you know your device needs another architecture, then
open the file on the device to install it.

Release builds starting with 1.0.2 are signed with Komori's release key, so
newer releases install over older ones. Earlier versions were signed with a
development key: uninstall 1.0.1 or older before installing 1.0.2. Android
asks you to allow installing apps from that source.

See [CHANGELOG.md](CHANGELOG.md) for what changed in each release.

To get new releases automatically, add this repository URL to
[Obtainium](https://github.com/ImranR98/Obtainium):

```
https://github.com/klein-art/komori-app
```

Release announcements are also posted to [@komori_app](https://t.me/komori_app)
on Telegram. There is an Arabic-first website with screenshots and install
steps at <https://klein-art.github.io/komori-app/> (English:
<https://klein-art.github.io/komori-app/en/>).

## Building

You need:

- JDK 21.
- The Android SDK with platform 37.2 and NDK 29.0.14206865.

```shell
./gradlew assembleRelease
```

The APKs are written to `app/build/outputs/apk/release/`.

To run the project checks:

```shell
./gradlew check
```

`docs/build/build-Komori.bat` wraps a Windows build and copies the `arm64-v8a`
APK to `Komori.apk` for convenience.

## Project layout

- `app`: Android application and Compose UI.
- `core`, `core-metadata`: shared Android building blocks.
- `domain`: use cases, models and repository contracts.
- `data`: database, network and repository implementations.
- `source-api`, `source-local`: source and local-reading APIs.
- `presentation-core`, `presentation-widget`: shared presentation code and the
  home-screen widget.
- `i18n`: translated UI strings.
- `telemetry`: optional crash reporting, disabled in the published builds.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for how the modules depend on
each other.

## Contributing

Bug reports and pull requests are welcome in the
[Komori repository](https://github.com/klein-art/komori-app). See
[CONTRIBUTING.md](CONTRIBUTING.md) for details.

Before opening an issue, check that the problem is reproducible with the latest
build and include the app version, Android version and relevant logs.

Questions and setup help belong in
[Discussions](https://github.com/klein-art/komori-app/discussions) rather than
the issue tracker.

Translations live in `i18n/src/commonMain/moko-resources`; shared strings follow Mihon's
translations, and Komori-only or Komori-rewritten strings (`strings_komori.xml`) can be
contributed as pull requests. See [i18n/README.md](i18n/README.md).

[ROADMAP.md](ROADMAP.md) lists what is planned next.

## Security

Please report vulnerabilities privately as described in [SECURITY.md](SECURITY.md).

## Credits and license

Komori is distributed under the Apache License, Version 2.0. See [LICENSE](LICENSE)
for the full text and [NOTICE](NOTICE) for attribution.

Komori is based on the open-source Mihon and Tachiyomi projects. Their original
copyright notices are preserved in the license and source files.

## Disclaimer

Komori does not host or provide any content. Sources and extensions are
provided by third parties, and their use is the responsibility of the user.
