# Komori — Features Checklist (preservation contract)

Every item below exists in the baseline build. The redesign may change how a
feature **looks** and where its entry point sits in the new hierarchy, but not
what it does, what it stores, or which routes it uses.

Status legend: `[ ]` not yet verified after redesign · `[x]` verified unchanged.

Verification method is listed per group. "Build" means `:app:compileDebugKotlin`
succeeded; "code" means the call path was re-read; "manual" means a device/emulator
check was performed (only possible if one is available).

---

## A. Shell, navigation, and chrome

- [ ] A1. Top-level tabs in dock/rail order: **Discover → Search → Library →
      Browse → History → Profile** (`HomeScreen.TABS`).
- [ ] A2. Phone uses a floating dock, tablet uses a navigation rail; tablet UI
      mode still switches them (`isTabletUi()`).
- [ ] A3. Tab selection uses `tabNavigator.replaceAll(route)`; reselect emits
      `Unit` on `reselectEventKey`.
- [ ] A4. Bottom nav can be hidden/shown through `ShowBottomNavEvent`
      (reader, browse, and immersive flows depend on it).
- [ ] A5. Browse tab badge shows extension-update count with a plural
      `contentDescription`.
- [ ] A6. `TabEvent.Library(mangaIdToOpen, query)`, `TabEvent.History`,
      `TabEvent.Browse(toExtensions)`, `TabEvent.More(toDownloads)` all still
      navigate exactly as before, including `LibrarySearchEvent`,
      `BrowseShowExtensionsEvent`, and `MangaRoute` / `DownloadQueueRoute` pushes.
- [ ] A7. `TopLevelRoute.Downloads` and `TopLevelRoute.More` destinations remain
      registered (even though they are not dock entries).
- [ ] A8. Deep links, shortcuts, and intents from `MainActivity` still resolve:
      `ACTION_SEARCH`, `ACTION_SEND`, Google `SEARCH_ACTION`,
      `eu.kanade.tachiyomi.SEARCH`, `ACTION_VIEW` on `.tachibk`, add-repo deep
      link, `ACTION_APPLICATION_PREFERENCES`, and all `SHORTCUT_*`.
- [ ] A9. Onboarding is pushed once when `shownOnboardingFlow` is false.
- [ ] A10. App-update check still pushes `NewUpdateRoute` unless skipped.
- [ ] A11. Incognito resets to false on a fresh launch and per-route
      subscription still works.
- [ ] A12. `AppStateBanners` still shows downloaded-only / incognito / indexing
      banners.
- [ ] A13. Two-pane settings and overlay-sheet scene strategies still apply to
      the same routes.

Verify: code (routes untouched) + build.

## B. Discover (custom Komori feature)

- [x] B1. Aggregates "latest" and "popular" titles from enabled sources via
      `DiscoverViewModel` (`GetLatestTitles`, `GetPopularTitles` or equivalent).
- [x] B2. Source names are resolved per manga (`sourceNames` map).
- [x] B3. Refresh action re-queries.
- [x] B4. Loading and empty states still communicate source-scan progress.
- [x] B5. Tapping a card pushes `MangaRoute(id, fromSource = true)`.
- [x] B6. Discover is the default start tab.

Verify: code + build. Checked by source review and successful
`:app:compileDebugKotlin`; device interaction not verified.

## C. Library

- [x] C1. Category tabs/pager with per-category content and state restoration.
- [x] C2. Search within library; global search entry remains available while
      searching.
- [x] C3. Filter by unread / downloaded / completed / started / bookmarked /
      source / language (whatever `LibraryPreferences` exposes).
- [x] C4. Sort options and sort direction.
- [x] C5. Layout modes: compact grid, comfortable grid, list; column count and
      adaptive grid.
- [x] C6. Multi-select via long press; selection toolbar with change category,
      mark read/unread, download, delete, migrate, share, set cover, etc.
- [x] C7. Continue-reading affordance opens the next unread chapter.
- [x] C8. Unread and download badges per item.
- [x] C9. Fast scroller and pull-to-refresh.
- [x] C10. Category management screen (`CategoryRoute`).

Verify: source paths reviewed and `:app:compileDebugKotlin` passed. Device
interaction and rendering remain unverified.

## D. Manga detail

- [x] D1. Cover, title, author/artist, status, source, language, genre chips.
- [x] D2. Description with expand/collapse and markdown rendering where used.
- [x] D3. Actions: continue/read, bookmark/favourite, track, share, download,
      open in web view/browser, migrate, edit notes, set cover, delete.
- [x] D4. Tracking row: add/edit/remove tracker entries (`TrackInfoDialogRoute`).
- [x] D5. Chapter list with read state, bookmark state, download state,
      scanlator, date, chapter number, page count.
- [x] D6. Chapter filters: unread, downloaded, bookmarked, scanlator filter,
      sort asc/desc, display mode.
- [x] D7. Multi-select chapters and the bottom action menu.
- [x] D8. Swipe actions on chapters where enabled.
- [x] D9. Sticky chapter header and "next chapter" affordance.
- [x] D10. Pull-to-refresh / chapter refresh behaviour.

Verify: `MangaScreen`, `MangaInfoHeader`, chapter-list components and
callbacks reviewed; `:app:compileDebugKotlin` passed. Device interaction and
visual rendering remain unverified.

## E. Reader (behaviour is frozen)

- [x] E1. Reading modes: DEFAULT, LEFT_TO_RIGHT, RIGHT_TO_LEFT, VERTICAL,
      WEBTOON, CONTINUOUS_VERTICAL.
- [x] E2. Page loaders: HTTP, download, archive, directory, EPUB.
- [x] E3. Brightness, colour filter, grayscale, invert, custom filter values.
- [x] E4. Tap zones, navigation overlay, vertical/horizontal navigation modes.
- [x] E5. Dual-page: split wide pages, rotate wide pages, dual-page gap.
- [x] E6. Page transitions, flash on page change, crop borders.
- [x] E7. WebGPU viewer and its settings.
- [x] E8. Auto-hiding top/bottom chrome, page indicator, chapter navigator,
      chapter transition cards, gap warnings.
- [x] E9. Save image, share, open in web view/browser, bookmark toggle.
- [x] E10. Reading progress persistence (`UpsertHistory`), last page per
      chapter, read marking, tracker update on chapter read.
- [x] E11. Reader settings dialog and every preference key.
- [x] E12. Keep-screen-on, rotation handling, volume-key navigation.

Verify: reader behavior and engine paths were audited and remain untouched;
reader chrome-only edits compile. Runtime interaction is unverified without a
device. No reader logic file may be modified except:
`presentation/reader/appbars/ReaderTopBar.kt`, `...ReaderBottomBar.kt`,
`...ReaderAppBars.kt`, `presentation/reader/ReaderPageIndicator.kt`,
and `presentation/reader/components/ChapterNavigator.kt` — and only for chrome.

## F. Browse, sources, extensions

- [ ] F1. Sources list with pin/unpin, enable/disable, language filter,
      last-used, source settings.
- [ ] F2. Browse source listings with filters, paging, search, incognito.
- [ ] F3. Extensions: installed/available, install/update/uninstall, trust,
      extension details, repositories, extension filter.
- [ ] F4. Global search across sources with per-source results, progress,
      filter chips, in-library badges.
- [ ] F5. Migration: config, smart search, source search, list/progress.

Verify: code + build.

## G. History, updates, downloads

- [x] G1. History list with resume, per-item delete, delete-all, date grouping
      where present.
- [x] G2. Updates tab with new chapters and calendar (`UpcomingRoute`). The
      baseline has no download-queue shortcut on this tab; queue stays reachable
      from More/Profile.
- [x] G3. Download queue: reorder, pause/resume, retry, delete, section headers.
- [x] G4. Downloaded manga list including non-library titles, refreshing on
      download changes.
- [x] G5. Download notifications and storage location behaviour.

Verify: code + build.

## H. Profile / More / stats

- [x] H1. Profile display name, bio, avatar (stored in `ProfilePreferences`).
- [x] H2. Reading stats: total duration, total chapters, current vs previous
      year, long series finished, categories, monthly, shelves, badges.
- [x] H3. Shared reading list: shelf share strings and share action
      (`SharedReadingList`).
- [x] H4. Quick actions to downloads, settings, stats, data/backup.
- [x] H5. More screen toggles: downloaded-only, incognito; entries to queue,
      stats, profile, data, settings, about, help.
- [x] H6. Settings entry points and settings search.

Verify: code + build.

## I. Settings and appearance

- [x] I1. All 16 app themes still selectable and applied.
- [x] I2. Theme modes: light / dark / system.
- [x] I3. AMOLED pure black.
- [x] I4. Custom theme: seed colour, palette style, harmony.
- [x] I5. Glass styles OFF/SUBTLE/LIQUID/CRYSTAL.
- [x] I6. Ambient backdrop toggle.
- [x] I7. Eye-comfort mode + warmth slider.
- [x] I8. Language selection (70 locales) and RTL.
- [x] I9. Tablet UI mode, date/time format, relative time, images in
      description.
- [x] I10. Reader settings, library settings, download settings, tracking
      settings, browse settings, data/backup, security, advanced.
- [x] I11. Settings search still finds every preference.

Verify: appearance preferences and all `AppTheme` entries reviewed; all edited
settings presentation files compile. Manual theme and locale switching needs a
device and remains unverified.

## J. Data, backup, security, integrations

- [ ] J1. SQLDelight schema and migrations untouched; `manga`, `chapter`,
      `history`, `manga_track`, `manga_category`, `category`, `source`,
      `excluded_scanlator`, `extension_store` intact.
- [ ] J2. Backup create/restore with the same options and protobuf field
      numbers; Google Drive sync.
- [ ] J3. Trackers: AniList, Bangumi, Comick, Hikka, Kavita, Kitsu, Komga,
      MangaBaka, MangaUpdates, MyAnimeList, Shikimori, Suwayomi.
- [ ] J4. App lock: biometric, lock-after, secure screen, hide notification
      content.
- [ ] J5. Local source: CBZ/ZIP/CBR/EPUB, local metadata, cover management.
- [ ] J6. Widgets (Glance) and their receivers/IDs.
- [ ] J7. Notifications: downloads, backup, extension updates, app updates.
- [ ] J8. Crash handling screen and log export.
- [ ] J9. Telemetry module wiring unchanged.

Verify: code only; no data/domain module file may be edited.

## K. Global UI guarantees

- [ ] K1. Every user-visible string uses `MR.strings` / plurals; no hardcoded
      English introduced.
- [ ] K2. All 70 locales still resolve (no removed string resources).
- [ ] K3. Light, dark, AMOLED, and eye-comfort themes all render legibly.
- [ ] K4. RTL layouts remain correct (start/end padding, mirrored icons).
- [ ] K5. Dynamic font scaling does not clip critical text.
- [ ] K6. Touch targets ≥ 48 dp for primary actions.
- [ ] K7. Content descriptions on every functional icon.
- [ ] K8. Contrast ≥ 4.5:1 for body text and ≥ 3:1 for large text/icons.
- [ ] K9. Reduced-motion (`LocalMotionDurationScale`) does not break layout.
- [ ] K10. No new runtime dependency without justification.
- [ ] K11. `./gradlew check` passes.

---

## Regression log

Filled in during implementation. Every failure gets an entry with cause, fix,
and re-verification.

| Date | Area | Symptom | Cause | Fix | Status |
| --- | --- | --- | --- | --- | --- |
| — | — | — | — | — | — |
