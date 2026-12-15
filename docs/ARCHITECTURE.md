# Architecture

Komori is a multi-module Gradle project. The app is a fork of Mihon, so the
module split follows the same layering: the UI depends on the domain layer, the
domain layer depends on repository contracts, and the data layer implements
them.

```
app ──▶ domain ──▶ source-api
 │        │
 │        └─────▶ data (SQLDelight, network)
 └─────▶ presentation-core, presentation-widget, core:*
```

## Modules

| Module | Responsibility |
| --- | --- |
| `app` | Application entry point, Compose screens, app-level repositories and the extension host. |
| `domain` | Models, use cases and the repository interfaces the UI talks to. |
| `data` | SQLDelight schema and queries, plus the repository implementations that back the domain contracts. |
| `source-api` | The API that manga sources and extensions are compiled against. |
| `source-local` | Source for reading files the user already has on the device. |
| `presentation-core` | Shared Compose theme, components and paging helpers used by the screens. |
| `presentation-widget` | Home-screen widget. |
| `core:common` | Networking interceptors, security preferences and other small utilities. |
| `core:archive` | Archive and EPUB readers for downloaded content. |
| `core:navigation` | Navigation routes, navigator and scene helpers. |
| `core:metro` | Dependency injection graph and coroutine scope wiring. |
| `core-metadata` | Readers and writers for ComicInfo and Mihon/Tachiyomi metadata files. |
| `i18n` | UI strings, translated through moko-resources. |
| `icons:*` | Generated icon sets. |
| `baseline-profile` | Baseline profile and startup benchmark generation. |
| `telemetry` | Crash reporting. Compiled in only when telemetry is enabled. |

## Build variants

The `dist` Gradle property selects what a build is for:

| Property | Build types | Telemetry | Updater |
| --- | --- | --- | --- |
| none (`local`) | any | off | off |
| `-Pdist=ci` | any | on unless `-Pinclude-telemetry=false` | on |
| `-Pdist=github` | any | on unless `-Pinclude-telemetry=false` | on |
| `-Pdist=foss` | `foss` | off | on |

Build types are `debug`, `release`, `foss` (different application ID suffix),
`nightly` and `benchmark`.

CI builds with `-Pdist=ci -Pinclude-telemetry=false`, because
`app/google-services.json` belongs to another application ID and would make the
telemetry plugin fail the build.

## Where things live

- Screens: `app/src/main/java/eu/kanade/presentation/**` and
  `app/src/main/java/eu/kanade/tachiyomi/ui/**`.
- Strings: `i18n/src/commonMain/moko-resources/base/strings.xml` plus per-locale
  files next to it.
- Database: `data/src/main/sqldelight/**`.
- Extensions are third-party APKs loaded at runtime through `source-api`; they
  are not part of this repository.
