# Komori — Protected Components

File-level boundaries for the redesign. "Protected" means **behaviour, data
contract and public signature are frozen**. Restyling inside a protected UI
file is allowed only where explicitly listed under "UI-editable".

---

## 1. Never modify

### 1.1 Data layer — `data/src/main/**`

- `**/*.sq` (all SQLDelight queries and tables) and `data/src/main/sqldelight/tachiyomi/migrations/*.sqm`
  (append-only history; `20.sqm` is the latest).
- `tachiyomi/data/DatabaseAdapter.kt`, `DatabaseBindings.kt`.
- Every `*RepositoryImpl.kt` (manga, chapter, category, history, track, updates,
  source, stub source, restore, database, extension store).
- `app/src/main/java/eu/kanade/tachiyomi/data/coil/**` (image fetchers/keyers).
- `app/src/main/java/eu/kanade/tachiyomi/data/download/**` (manager, store,
  provider, cache, worker, notifier, pending deleter, `model/Download.kt`).
- `app/src/main/java/eu/kanade/tachiyomi/data/backup/**` including
  `models/Backup.kt` — protobuf field numbers are a wire contract with users'
  existing backup files.
- `app/src/main/java/eu/kanade/tachiyomi/data/track/**` (all 12 tracker
  integrations, `TrackerManager`, DTOs, interceptors).
- `app/src/main/java/eu/kanade/tachiyomi/data/notification/**`.
- `app/src/main/java/eu/kanade/tachiyomi/data/updater/**`.
- `app/src/main/java/eu/kanade/tachiyomi/extension/**`.

### 1.2 Domain layer — `domain/src/main/**`

All models, repository interfaces, interactors and services. In particular:

- `tachiyomi/domain/manga/model/Manga.kt`, `MangaCover.kt`
- `tachiyomi/domain/chapter/model/Chapter.kt`
- `tachiyomi/domain/library/model/LibraryManga.kt`
- `tachiyomi/domain/history/model/**`
- `tachiyomi/domain/track/model/**`
- Every `*Preferences.kt` under `domain` — preference **keys** are persisted
  user data. Adding a new key is allowed; renaming or removing one is not.

### 1.3 Reader engine — `app/src/main/java/eu/kanade/tachiyomi/ui/reader/**`

Frozen: `ReaderActivity.kt`, `ReaderViewModel.kt`, `loader/**`, `model/**`,
`viewer/**` (pager, webtoon, webgpu, navigation), `setting/**`
(`ReaderPreferences.kt`, `ReadingMode.kt`, `ReaderOrientation.kt`,
`GeneralSettings.kt`, `ReaderSettingsViewModel.kt`), `SaveImageNotifier.kt`.

Reader chrome that **may** be restyled (structure and behaviour preserved):

- `presentation/reader/appbars/ReaderAppBars.kt`
- `presentation/reader/appbars/ReaderTopBar.kt`
- `presentation/reader/appbars/ReaderBottomBar.kt`
- `presentation/reader/ReaderPageIndicator.kt`
- `presentation/reader/components/ChapterNavigator.kt`

Not editable even for looks: `ReaderNavigationOverlay.kt`,
`ReaderContentOverlay.kt`, `DisplayRefreshHost.kt`, `ChapterTransition.kt`
(they sit on the render path; revisit only with a dedicated performance pass).

### 1.4 Security and platform entry points

- `app/src/main/java/eu/kanade/tachiyomi/ui/security/SecureActivityDelegate.kt`, `UnlockActivity.kt`
- `core/security/**` (`SecurityPreferences.kt`)
- `app/src/main/AndroidManifest.xml` (activities, services, receivers,
  shortcuts, intent filters, permissions)
- `app/src/main/java/eu/kanade/tachiyomi/ui/main/MainActivity.kt` — intent
  handling, onboarding/update pushes, incognito reset, `NavDisplay` wiring.
  Only additive UI changes (e.g. passing a new composition local) are allowed,
  and only if no branch is altered.
- `app/src/main/java/mihon/app/di/**` (DI graph).
- `app/src/main/java/mihon/core/navigation/AppNavGraph.kt` — route registry.
- `core/navigation/src/main/kotlin/mihon/core/navigation/AppRoutes.kt`,
  `Navigator.kt`, `OverlaySheetScene.kt`, `TwoPaneSettingsScene.kt`.

### 1.5 Build and tooling

- `gradle/**`, `gradle/libs.versions.toml`, `gradle/mihon.versions.toml`
  (adding a bundled font does not require a dependency change).
- `settings.gradle.kts`, root `build.gradle.kts`, `gradle.properties`.
- `.github/**`, `fastlane/**`, `i18n/src/commonMain/moko-resources/**`
  (strings may be **added**, never renamed/removed).
- `baseline-profile/**`, `telemetry/**`, `source-api/**`, `source-local/**`.

---

## 2. Modify with care

These files hold Komori's custom behaviour. Redesign is expected, regression is
not.

| File | Contract to keep |
| --- | --- |
| `app/.../ui/home/HomeScreen.kt` | `TopLevelRoute` keys + `reselectEventKey`, `TABS` order, `TabEvent` handling, `ShowBottomNavEvent`, badge logic, `NavigatorDisplay` decorators |
| `app/.../ui/home/DiscoverScreen.kt` | `DiscoverViewModel` state consumption, both sections, refresh, `MangaRoute(id, true)` |
| `app/.../ui/home/DiscoverViewModel.kt` | state shape and source queries |
| `app/.../ui/profile/ProfileScreen.kt`, `ProfileViewModel.kt`, `ProfilePreferences.kt`, `SharedReadingList.kt` | profile fields, shelf/share model, avatar picker |
| `app/.../presentation/more/stats/ProfileScreenContent.kt`, `stats/data/ProfileScreenState.kt` | stat fields and their sources |
| `app/.../presentation/library/components/*` | item click/long-click, selection set, continue-reading callback, download/unread badges, grid/list modes |
| `app/.../presentation/manga/MangaScreen.kt`, `components/MangaInfoHeader.kt`, `MangaChapterListItem.kt`, `MangaToolbar.kt`, `MangaBottomActionMenu.kt` | every action callback, chapter selection, filters, tracking row |
| `presentation-core/.../theme/KomoriVisualConfig.kt` | 4 glass styles, ambient backdrop, eye-comfort inputs, `LocalKomoriVisualConfig` |
| `app/.../presentation/theme/TachiyomiTheme.kt` | 16 themes, AMOLED, custom seed/palette, eye-comfort mapping, `MaterialExpressiveTheme` |
| `app/.../domain/ui/UiPreferences.kt` | preference keys |
| `presentation-core/.../components/material/Scaffold.kt` | ambient backdrop wrapping + FAB padding |
| `presentation-core/.../screens/EmptyScreen.kt`, `InfoScreen.kt`, `LoadingScreen.kt` | parameters used by callers; may be restyled but must remain callable as-is |
| `app/.../presentation/more/MoreScreen.kt` | all rows and their destinations |
| `app/.../presentation/more/settings/**` | every preference key binding and widget contract |

---

## 3. Safe to redesign freely

- `presentation-core/.../theme/` **new files** (tokens, type, shape, extended
  colours) plus `Typography.kt`, `Color.kt`.
- `app/src/main/res/font/*` (new bundled fonts).
- `app/.../presentation/components/AppBar.kt` — visual only; `AppBar.Action`,
  `AppBar.OverflowAction`, `SearchToolbar`, `AppBarTitle` signatures stay.
- `presentation-core/.../components/` shells, cards, badges, pills, list
  headers.
- `presentation/history/components/HistoryItem.kt`.
- `presentation/browse/components/*` item visuals.
- `presentation/download/DownloadQueueList.kt` visuals (reorder logic stays).
- `presentation/more/onboarding/**` visuals.
- `presentation/reader/appbars/*` and `ReaderPageIndicator.kt`.
- New preview/test-only files.

---

## 4. Data-flow invariants

1. UI never writes to the database directly; it calls the same ViewModel
   method it called before.
2. No screen constructs its own repository or preference store.
3. Navigation always goes through `LocalNavigator`/`ResultEventBus`.
4. Images always go through `MangaCover` / Coil with the existing
   `asMangaCover()` keys; no new image loading path.
5. No screen may start or stop workers, downloads, or trackers differently.
6. The reader is launched exactly as before (`ReaderActivity.newIntent`), with
   the same arguments.

---

## 5. Change gates

Before any commit-sized change is accepted:

- `:app:compileDebugKotlin` succeeds.
- `./gradlew check` passes at the end of each phase.
- `git diff --stat` (or archive diff) shows **no** file from §1.1–1.3 unless the
  change is listed in §1.3's UI-editable set.
- `FEATURES_CHECKLIST.md` items touched by the change are re-verified.
