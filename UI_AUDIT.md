# Komori — UI/UX Audit

Baseline snapshot taken before any source change.
App version `1.0.0`, application ID `app.komori`.

---

## 1. Snapshot

| Property | Value |
| --- | --- |
| Language | Kotlin only — 0 Java files |
| Kotlin sources | 962 (excluding generated `build/` output) |
| `@Composable` declarations in `app` + `presentation-core` | 769 |
| Screen/Tab-level composables | 74 |
| UI framework | Jetpack Compose (no XML layouts) |
| Design system | Material 3 + Material 3 Expressive (`MaterialExpressiveTheme`) |
| Compose BOM | `2026.11.01` |
| Navigation | Navigation 3 (`NavKey`, `Navigator`, `NavigatorDisplay`, scene strategies) |
| DI | Metro (`dev.zacsweers.metrox`), `appGraph` in `mihon.app.di` |
| Database | SQLDelight, 9 tables, migrations `1.sqm`–`20.sqm` |
| Image loading | Coil 3 |
| Paging | Paging 3 |
| minSdk / targetSdk | 26 / 36 |
| Locales | 70 |
| Bundled fonts | **none** — the app renders in the platform default (Roboto) |
| Gradle modules | `app`, `domain`, `data`, `presentation-core`, `presentation-widget`, `source-api`, `source-local`, `core:navigation`, `core:common`, `core:archive`, `core:metro`, `core-metadata`, `i18n`, `icons:*`, `telemetry`, `baseline-profile` |

### What the app is

A premium manga reader: library management, multi-source browsing through
user-installed extensions, downloads, reading history, tracking integration,
backup/restore, and a full-screen reader with six reading modes, colour
filters, dual-page handling and a WebGPU renderer.

It is a heavily customised fork of Mihon/Tachiyomi. The Komori-specific layer
is already substantial and is treated as first-class product surface, not as
upstream code to be quietly replaced.

---

## 2. Architecture

```
core:navigation  →  NavKey routes, Navigator, scene strategies
        ↑
      app        →  UI (Compose), ViewModels, readers, downloader,
        ↓           trackers, backup, extension loader, DI graph
 domain          →  models, repository interfaces, interactors, services
        ↑
      data       →  SQLDelight repositories, backup protobuf, image cache
        ↑
   source-api / source-local / telemetry / i18n / icons
```

Rules that the UI layer already follows and that the redesign must keep:

- ViewModels expose `StateFlow<State>`; screens collect with
  `collectAsStateWithLifecycle()`.
- Screens are stateless-ish hosts: state in, callbacks out. Navigation happens
  through `LocalNavigator.current.push(...)`, never by constructing intents.
- Every string goes through `stringResource(MR.strings…)` /
  `pluralStringResource`. 70 locales are shipped; hardcoded English is a
  regression.
- Theme values come from `MaterialTheme`; hardcoded colours are rare but do
  exist (see §7).

---

## 3. Current design system

### 3.1 Theme pipeline

`app/src/main/java/eu/kanade/presentation/theme/TachiyomiTheme.kt`

1. Resolves the user's `AppTheme` (16 choices: Default, Monet, Custom,
   Catppuccin, Green Apple, Lavender, Midnight Dusk, Nord, Strawberry Daiquiri,
   Tako, Teal Turquoise, Tidal Wave, Yin Yang, Yotsuba, Tokyo Night,
   Monochrome) through `ThemeColorScheme`/`BaseColorScheme` implementations in
   `presentation/theme/colorscheme/`.
2. Handles AMOLED pure-black override, `ThemeMode` (light/dark/system).
3. Builds `KomoriVisualConfig(glassStyle, eyeComfortEnabled, eyeComfortWarmth,
   ambientBackdropEnabled, isDark, isAmoled)` and provides it through
   `LocalKomoriVisualConfig`.
4. Wraps everything in `MaterialExpressiveTheme`.

The default palette (`TachiyomiColorScheme`) is the "Liquid Glass" set: a
muted violet primary (`#D0BCFF`), cyan secondary, pink tertiary on a dark
violet-tinted surface stack. It is pleasant but reads as the stock Material 3
default purple, and it is applied to nearly every interactive element.

### 3.2 Glass & atmosphere

`presentation-core/.../theme/KomoriVisualConfig.kt`

- `KomoriGlassStyle`: `OFF | SUBTLE | LIQUID | CRYSTAL` — controls alpha of a
  vertical gradient fill plus a white-to-tint hairline border.
- `Modifier.komoriLiquidGlass(shape, …)` and `KomoriGlassSurface(...)`.
- `KomoriAmbientBackdrop` — a three-stop vertical gradient from
  background→primary-tinted top and a warm bottom tint in eye-comfort mode.

This is the app's strongest existing identity move and the redesign keeps it,
but it is currently attached to *large opaque containers* rather than being
reserved for floating chrome. Applied to ordinary body cards it costs contrast
without buying depth.

### 3.3 Typography

`presentation-core/.../theme/Typography.kt` contains exactly one extension:

```kotlin
val Typography.header: TextStyle  // bodyMedium + onSurfaceVariant + SemiBold
```

Everything else is the stock Material 3 type scale rendered in Roboto. This is
the single largest cause of the "generic Android app" impression:

- No display face, so screen titles and card titles differ only by size.
- Roboto at `bodyMedium`/`titleMedium` gives flat hierarchy in the library
  grid, manga header and Profile.
- No tabular figures, so chapter counts, page counts and stats jitter between
  values.
- No monospace/tracking treatment for metadata (source, language, date).

### 3.4 Shape, spacing, motion

- Shape: `MaterialTheme.shapes` is untouched (stock M3: 4/12/16 dp + full).
  Individual files then hardcode `RoundedCornerShape(12.dp)`, `(16.dp)`,
  `(24.dp)` inline. Result: cards, dock, chips and dialogs have unrelated
  radii with no rule behind them.
- Spacing: `presentation-core/.../components/material/padding` exposes M3
  spacing constants, but many screens use literal `16.dp`/`12.dp`/`8.dp`
  inline, plus ad-hoc `20.dp` section gaps in Discover.
- Motion: Material motion is available (`soup.compose.material.motion`), and
  Navigation 3 uses `materialSharedAxisX` for pushes plus a 200 ms fade-through
  for tab switches. Individual screens mostly snap.

### 3.5 Surfaces & elevation

`SectionCard` (presentation-core) wraps content in `KomoriGlassSurface` with
`RoundedCornerShape(12.dp)` and a title. It is used for most settings and
list groupings. There is no second-level surface treatment (no "paper" vs
"panel" vs "chrome" distinction), so all containers compete at the same
visual weight.

---

## 4. Shell and navigation

`HomeScreen.kt` owns the tab navigator and the floating chrome.

- Tabs (dock/rail order): **Discover → Search → Library → Browse → History →
  Profile**. `Downloads` and `More` are registered destinations but are not
  dock entries.
- Phone: `LiquidGlassFloatingDock` — a translucent 24 dp pill containing
  icon-only items, horizontally scrollable, with a 3 dp selected underline.
- Tablet: `LiquidGlassNavigationRail` — the same visual language vertically.
- Both sit on `KomoriAmbientBackdrop` and are inset with
  `WindowInsets.navigationBars`.

Findings:

1. **Six icon-only tabs on a phone.** No labels, so two of the six
   (`Discover`/`Search`, `Browse`/`Library`) are ambiguous on first run; the
   scrollable dock can hide the last tab on narrow screens.
2. **Duplicated chrome.** `LiquidGlassFloatingDock` and
   `LiquidGlassNavigationRail` repeat the same item-building logic (badge,
   selection colour, ripple, click semantics) with slightly different shapes
   and paddings. Divergence here is guaranteed over time.
3. **Selected state is triple-encoded** (container fill + primary tint + 3 dp
   underline), which makes the dock feel busy while the icon labels stay absent.
4. The dock floats over content, but scrollable screens do not reserve a
   consistent bottom inset for it; some lists end at the last item, some add
   `12.dp`, some add `96.dp`.

---

## 5. Screen-by-screen assessment

Severity: **P0** = undermines the product identity, **P1** = visibly unpolished,
**P2** = polish opportunity.

### 5.1 Discover — `ui/home/DiscoverScreen.kt` (P0)

The first screen a user sees after install.

- Two identical `LazyRow`s ("Latest releases", "Popular across sources") of
  identical 138 dp cards. This is the textbook "vertical stack of identical
  rows" pattern: no focal point, no editorial hierarchy, no reason to scroll.
- Cards are a `surfaceContainerLow` box with 8 dp padding around a 12 dp cover
  and a 4 dp primary bar next to the section title. The primary bar is the only
  designed gesture on the screen.
- Empty and loading states are a single line of grey text ("Loading titles from
  sources…"), left-aligned at 16 dp, inside a screen that otherwise has no
  skeleton or progress affordance.
- The top bar is a stock `AppBar` with two unlabelled icon buttons.
- No connection between Discover and the user's own library or reading
  progress — it is a feed, not a home.

### 5.2 Library — `ui/library/LibraryTab.kt` + `presentation/library/**` (P1)

Functionally the richest screen (categorised pager, search, filters, sort,
selection/batch actions, comfortable grid, list mode, continue-reading).

- `CommonMangaItem` renders cover + title + optional badges with stock
  `MaterialTheme.typography`. In grid mode the unread/download badges are small
  dark chips directly on the artwork; in list mode the layout is a flat row
  with no hairlines or grouping.
- The toolbar (`LibraryToolbar`) uses stock `TopAppBar`/`SmallTopAppBar`
  sizing with an inline search field; the category pager's tabs use stock M3
  `TabRow`, which is visually disconnected from the floating dock below.
- Selection mode changes the top bar but individual items have no distinct
  selected treatment beyond a tint.
- `LibraryComfortableGrid` and `LibraryPager` are thin wrappers over the same
  item, so the "comfortable" mode differs only in column count.

### 5.3 Manga detail — `presentation/manga/MangaScreen.kt` +
`components/MangaInfoHeader.kt`, `MangaChapterListItem.kt` (P0)

The screen where users decide to read.

- `MangaInfoHeader` is a large composition: cover, gradient scrim, title,
  author/artist, status chips, description with expand, action row, tracking
  row, tag `FlowRow`. Everything sits in one `Column` with `8.dp`/`16.dp`
  gaps. The cover is presented at a fixed size next to text that wraps
  underneath it, so the artwork never dominates.
- The action row is a set of icon+label buttons of equal weight; "Continue"
  has no visual priority over "Track" or "Share".
- Chapter rows (`MangaChapterListItem`) are dense two-line rows with a leading
  read/bookmark affordance, name, scanlator, date and download state. There is
  no scanlator grouping header, no chapter-number typographic treatment, and
  no distinction between "next up" and the rest of the list.
- The sticky chapter header and the filter bar use different corner treatments
  from the cards below.

### 5.4 Reader — `ui/reader/**`, `presentation/reader/**` (P1)

Functionality is deep and must not change (six reading modes, WebGPU,
brightness/colour filters, dual-page, page transitions, tap zones).

Chrome:

- `ReaderTopBar` is a transparent `AppBar` with title + chapter title,
  bookmark, web/browser/share overflow.
- `ReaderBottomBar` is a single row of icon buttons (reading mode, rotate,
  settings) with no labels and no page scrubber.
- `ReaderPageIndicator` is a small dark pill with `current / total` text — the
  only place tabular figures obviously matter and the only place the current
  code hand-writes a `TextStyle` with hardcoded colours.

The reader content itself is untouched by this audit; only the chrome needs
work.

### 5.5 Profile — `ui/profile/ProfileScreen.kt` +
`presentation/more/stats/ProfileScreenContent.kt` (P0)

The "identity" tab, and the most visibly improvised screen.

- `ProfileScreenContent` is a `LazyColumn` of `SectionCard`s: avatar circle,
  display name, bio, then a 2×2 grid of equal stat tiles, then category bars,
  then monthly bars, then a shelf list. Every block has the same visual weight.
- The stat tiles are the canonical "symmetric 2×2 grid of equal tiles".
- Bars are plain `Box` fills with no baseline, no labels on the axis and no
  value typography.
- Shared reading list entries are rows of text with a share string, not
  presented as a collection.

### 5.6 Browse / Extensions / Global search (P1)

- `SourcesTab` / `ExtensionsTab` use stock list rows with leading icons and
  trailing overflow menus; extension state (installed/update/obsolete) is
  conveyed by small labels and colour only.
- `GlobalSearchScreen` shows a search field then a flat result grid; there is
  no query-composition affordance, no per-source grouping and no empty-state
  guidance beyond text.
- `BrowseSourceScreen` inherits the generic pager/grid with a stock filter
  dialog.

### 5.7 History / Updates / Downloads (P2)

- `HistoryItem` is the most customised list row in the app (cover, title,
  chapter, relative time, remove affordance) but is built from a `Surface`
  with a 12 dp radius and a hairline border, which conflicts with the
  16 dp/24 dp language elsewhere.
- Updates uses the same `CommonMangaItem` family; its "new chapters" grouping
  is a plain header.
- Download queue is a dense list of progress rows; progress is a stock
  `LinearProgressIndicator` with no queue-level summary.

### 5.8 Settings (P2)

`SectionCard` groups + stock preference widgets (`SwitchPreferenceWidget`,
`TextPreferenceWidget`, `ListPreferenceWidget`). It is clean and consistent —
the best-executed area — but fully generic: no page-level header treatment, no
iconography system, no grouping hierarchy beyond card borders.

### 5.9 Onboarding / crash / update / web view (P2)

Onboarding is a short route into settings/data; the crash screen is a stack
trace with a restart button; the update screen is a two-pane changelog view;
web view is a stock toolbar over a `WebView`. None of these carry the brand.

---

## 6. Component inventory (representative)

| Area | Components |
| --- | --- |
| Shell | `LiquidGlassFloatingDock`, `LiquidGlassNavigationRail`, `KomoriAmbientBackdrop` |
| Core | `AppBar`, `SectionCard`, `EmptyScreen`, `LoadingScreen`, `MangaCover`, `SetEdgeToEdge` |
| Library | `LibraryPager`, `LibraryToolbar`, `LibraryContent`, `CommonMangaItem`, `LibraryComfortableGrid`, `LibraryList`, category tabs |
| Manga | `MangaInfoHeader`, `MangaChapterListItem`, `MangaCover`, chapter dialogs, action buttons |
| Reader | `ReaderTopBar`, `ReaderBottomBar`, `ReaderPageIndicator`, page transitions |
| History | `HistoryItem`, date headers |
| Profile/Stats | `ProfileScreenContent`, stat tiles, bars, shelves |
| Settings | `SectionCard`, preference widgets, search |
| Common | `KomoriGlassSurface`, `MaskPattern`, `Pill`, `Badge`, `TeamBadge` |

Total shared-component surface is modest (roughly 60 reusable composables);
the rest are screen-local. That makes a token-first redesign tractable: fixing
`MaterialTheme` + a handful of shared primitives propagates widely.

---

## 7. Design debt (ranked)

1. **No typographic voice.** Roboto + stock M3 scale. No display face, no
   tabular numerals, no metadata style, no negative tracking on large text.
2. **Accent inflation.** Primary is used for section bars, source names,
   ghosts, overlays, badges, links, indicators. Scarcity is gone, so emphasis
   is gone.
3. **Uniform container treatment.** Every card is `KomoriGlassSurface` or a
   `surfaceContainer*` box with a hairline and a 12/16 dp radius. There is no
   hierarchy between hero, panel, row and chrome.
4. **Duplicated chrome logic** in the dock and rail (see §4.2).
5. **Inconsistent spacing scale.** 4/8/10/12/14/16/20/24 dp all appear as
   literal values; the same visual gap is expressed differently on adjacent
   screens.
6. **Flat surfaces.** `background`, `surface` and `surfaceContainerLow` sit
   within a couple of luminance points of each other in the default dark
   scheme, so nothing recedes.
7. **Hardcoded colour.** `Color.kt` defines `ColorScheme.active` as
   `Color(255,235,59)`; `ReaderPageIndicator` hardcodes `Color(235,23,…)`;
   several gradient/scrim values in `MangaInfoHeader` and `DiscoverScreen` are
   literals.
8. **No motion language.** Only navigation transitions animate. No shared
   element between cover and detail, no staggered list entrance, no animated
   counters for stats.
9. **Empty/loading/error states are text.** `LoadingScreen` is a bare
   `CircularProgressIndicator`; `EmptyScreen` is an icon + title + subtitle
   with no illustration or action affordance beyond an optional button.
10. **Discover is not a home.** No personalisation, no continuation, no
    editorial structure.

---

## 8. Accessibility findings

- **Dock/rail**: icon-only with `contentDescription` set to the tab title, so
  TalkBack is correct, but the visible affordance is ambiguous for sighted
  users and there is no selected-state semantic beyond `Role.Tab`.
- Tap targets are generally ≥48 dp (`IconButton`), but the dock items are
  ~38 dp tall including padding — below the 48 dp recommendation.
- Badge counts are read as bare numbers; the plural description is attached
  via `semantics` only on the Browse badge.
- Contrast: `onSurfaceVariant` on `surfaceContainer` is acceptable, but
  secondary text inside glass surfaces at `SUBTLE`/`LIQUID` alpha can drop
  below 4.5:1 over the ambient gradient, especially in light theme.
- Type scaling: most text uses `MaterialTheme.typography`, so it follows the
  system font scale, but fixed-height rows (`height(...)` on history/reader
  rows) will clip at large scales.
- Motion: no `LocalMotionDurationScale`-aware alternative paths; all
  transitions honour the system animator duration scale implicitly through
  Compose, which is correct.
- The reader's chrome is icon-only; page position is text-only.

---

## 9. Constraints for the redesign

- No new runtime dependency unless it is required for a stated design goal.
- Bundled fonts must be open-licence and shipped with attribution in the
  existing licences screen.
- Every existing colour-scheme choice, glass style, eye-comfort mode and
  AMOLED option must keep working and keep its preference key.
- Discover/Profile/Downloads customisations are Komori features, not
  scaffolding: they get redesigned, never removed.
- The reader's loaders, viewers and preference keys are untouchable.

See `FEATURES_CHECKLIST.md` for the complete preservation list and
`PROTECTED_COMPONENTS.md` for file-level boundaries.
