# Komori — Design Plan

## 0. The direction

**Ink & Vermilion (墨 · 朱).**

A manga reading room at night: warm ink-black surfaces, washi-toned text,
printing-editorial typography, hairline rules instead of boxes, and a single
vermilion seal that marks only what is alive — continuation, selection,
progress. Glass is not decoration; it is what floats above the page.

Why this direction:

- Komori already owns a "soft warm glass" identity. That is a real asset, but it
  was applied to every surface equally, so nothing is special. The redesign
  keeps the glass and **reserves** it for chrome, hero and sheets; content
  becomes calm, tonal and typographic.
- The generic-AI tells in the current build are not colour: they are Roboto, one
  radius on everything, identical card rails, and a 2×2 stat grid. Those are the
  things this plan replaces.
- Manga is a print medium. Editorial structure — eyebrows, rules, chapter
  numerals, cover-led hierarchy — reads as *about manga* rather than *about
  Material Design*.

Two rules that decide every ambiguity:

1. **One accent, earned.** Vermilion appears on continuation, selection, current
   progress, and destructive confirmation. Nothing else.
2. **Structure before container.** Prefer a hairline, a tonal step, or space
   over another rounded card.

---

## 1. Design tokens

Implemented in `presentation-core/.../theme/`:

- `KomoriColors.kt` — extended semantic tokens via `CompositionLocal`
- `KomoriType.kt` — real `Typography` + extra display/meta styles
- `KomoriShape.kt` — `Shapes` + extra radii
- `KomoriSpacing.kt` — 4 dp grid
- `KomoriMotion.kt` — durations, easings, springs
- `KomoriVisualConfig.kt` — existing glass config, extended (real shadows)

### 1.1 Colour

The **default** theme becomes Ink & Vermilion. All other 15 themes and Monet
stay selectable and inherit the same *structure* (they supply hues; the token
layer supplies roles and tonal steps).

Dark (default):

| Role | Value | Use |
| --- | --- | --- |
| `background` | `#0A0C0B` | ink page |
| `surface` | `#101412` | base panel |
| `surfaceContainerLowest` | `#0C0F0E` | wells, reader letterbox |
| `surfaceContainerLow` | `#121715` | content panels |
| `surfaceContainer` | `#161C19` | app bar, sheets |
| `surfaceContainerHigh` | `#1C2320` | floating chrome base |
| `surfaceContainerHighest` | `#232B27` | fields, pressed states |
| `onBackground` / `onSurface` | `#EDEAE3` | washi text |
| `onSurfaceVariant` | `#A8B1AA` | secondary text |
| `outline` | `#6E7972` | icons, hints |
| `outlineVariant` | `#2B3430` | hairlines |
| `primary` | `#FF7A55` | vermilion (seal) |
| `onPrimary` | `#3B1005` | |
| `primaryContainer` | `#5C2418` | |
| `onPrimaryContainer` | `#FFD9CC` | |
| `secondary` | `#8FBFA1` | jade (tracking, success) |
| `onSecondary` | `#0B2A1B` | |
| `secondaryContainer` | `#24402F` | |
| `onSecondaryContainer` | `#C6E8D2` | |
| `tertiary` | `#D9B36C` | sand (ratings, premium) |
| `onTertiary` | `#33240A` | |
| `tertiaryContainer` | `#4A3717` | |
| `onTertiaryContainer` | `#F2DDB0` | |
| `error` | `#FFB4AB` | |
| `inverseSurface` | `#EDEAE3` | |
| `inverseOnSurface` | `#1A1F1C` | |
| `inversePrimary` | `#A83A22` | |
| `surfaceTint` | `primary` | |

Light:

| Role | Value |
| --- | --- |
| `background` | `#F7F4EC` (washi) |
| `surface` | `#FFFDF7` |
| `surfaceContainerLow` | `#F1EDE2` |
| `surfaceContainer` | `#EAE5D9` |
| `surfaceContainerHigh` | `#E3DDCF` |
| `surfaceContainerHighest` | `#DCD6C7` |
| `onSurface` | `#1A1C19` |
| `onSurfaceVariant` | `#4E554F` |
| `outline` | `#74786F` |
| `outlineVariant` | `#C9CABE` |
| `primary` | `#A83A22` |
| `onPrimary` | `#FFFFFF` |
| `primaryContainer` | `#FFDAD0` |
| `onPrimaryContainer` | `#3B0A00` |
| `secondary` | `#3F6350` |
| `tertiary` | `#7A5B1E` |

Extended tokens (`KomoriColors`):

```
hairline          onSurface @ 10%      // structural rules
hairlineStrong    onSurface @ 18%
inkWash           primary @ 7%         // tinted bands, progress track
coverScrimTop     Color.Transparent
coverScrimBottom  scrim @ 88%
coverShadow       Color.Black @ 45%    // only on dark; 18% on light
success           secondary (dark) / #2F6B4B (light)
warning           tertiary
accentWash        primary @ 12%
```

The amber `ColorScheme.active` hack becomes `KomoriColors.live` derived from
`primary`; no screen-local colour literals remain outside the palette files.

### 1.2 Typography

Bundled fonts (OFL, shipped with attribution):

- **Fraunces** — display serif with optical-size and weight axes. Used for screen
  titles, hero titles, chapter numerals and stat figures. Weight 600, positive
  `SOFT`/`WONK` left at default; optical sizing enabled.
- **Instrument Sans** — UI sans for everything else. Weights 400/500/600.

Fallbacks: any non-Latin script falls back to the platform font automatically
(CJK titles in the library render in Noto, which is correct). No custom font is
applied to reading content.

Scale (Material slots + extras):

| Token | Family | Weight | Size / line | Tracking |
| --- | --- | --- | --- | --- |
| `displayHero` | Fraunces | 600 | 44 / 46 | -0.8 |
| `displayLarge` | Fraunces | 600 | 38 / 42 | -0.6 |
| `displayMedium` | Fraunces | 600 | 32 / 36 | -0.5 |
| `displaySmall` | Fraunces | 600 | 27 / 32 | -0.4 |
| `headlineMedium` | Fraunces | 600 | 24 / 30 | -0.3 |
| `titleLarge` | Instrument | 600 | 21 / 27 | -0.15 |
| `titleMedium` | Instrument | 600 | 17 / 23 | 0 |
| `titleSmall` | Instrument | 600 | 15 / 20 | 0.1 |
| `bodyLarge` | Instrument | 400 | 15 / 23 | 0 |
| `bodyMedium` | Instrument | 400 | 14 / 20 | 0.1 |
| `bodySmall` | Instrument | 400 | 13 / 18 | 0.1 |
| `labelLarge` | Instrument | 600 | 13 / 18 | 0.2 |
| `labelMedium` | Instrument | 500 | 11 / 16 | 0.6 |
| `labelSmall` | Instrument | 500 | 10 / 14 | 0.8 |
| `numeralLarge` | Fraunces | 600 | 34 / 36 | 0.1 + `tnum` |
| `numeralSmall` | Instrument | 600 | 15 / 18 | 0.2 + `tnum` |
| `meta` | Instrument | 500 | 11 / 15 | 0.7, uppercase role |
| `readerPage` | Instrument | 600 | 11 / 14 | 0.8 + `tnum` |

`labelMedium`/`meta` are the eyebrow style: uppercase, wide tracking, secondary
colour. It replaces the coloured rectangle next to section titles.

### 1.3 Shape

| Token | Value | Use |
| --- | --- | --- |
| `extraSmall` | 4 dp | badges, progress bars, tags |
| `small` | 10 dp | covers, thumbnails, chips |
| `medium` | 16 dp | panels, grouped lists, sheets |
| `large` | 22 dp | glass panels, hero media |
| `extraLarge` | 28 dp | floating dock, reader chrome, dialogs |
| `cover` | 8 dp | library covers (print-like, not bubbly) |
| `circle` | 50 % | avatars, icon buttons, play affordances |

Rule: content containers use `medium`; covers use `cover`/`small`; only chrome
that floats uses `large`/`extraLarge`. No more 24 dp everywhere.

### 1.4 Spacing

`4 / 8 / 12 / 16 / 24 / 32 / 48`. Screen gutter `20 dp` on phones, `32 dp` on
tablets. Section gap `32 dp`, item gap `12 dp`, list row padding `16 dp`
horizontal. Existing `Padding` constants keep their values; new code uses
`KomoriSpacing`.

### 1.5 Elevation and surface tiers

| Tier | Treatment | Examples |
| --- | --- | --- |
| 0 Page | `KomoriAmbientBackdrop` (unchanged) | every scaffold |
| 1 Panel | flat `surfaceContainerLow`, no border, optional top hairline | settings groups, profile sections, chapter list |
| 2 Raised | tonal step + `shadow(2 dp)` | dropdowns, popovers, app bar when scrolled |
| 3 Float | glass fill + gradient hairline + **real** `shadow(10 dp)` | dock/rail, reader bars, selection bar, sheets |

`Modifier.komoriLiquidGlass` gains a working `Modifier.shadow(elevation, shape,
clip = false)` behind the clip. This is the highest-leverage single fix in the
audit: every existing glass surface immediately reads as raised.

### 1.6 Motion

| Token | Spec |
| --- | --- |
| `quick` | `tween(120, LinearOutSlowInEasing)` |
| `standard` | `tween(220, FastOutSlowInEasing)` |
| `emphasized` | `tween(360, CubicBezierEasing(0.2, 0, 0, 1))` |
| `spring` | `spring(dampingRatio = 0.78f, stiffness = 480f)` |
| `gentle` | `spring(dampingRatio = 0.9f, stiffness = 260f)` |

Motion moments:

1. **Dock selection** — selected item expands its label (width + fade,
   `spring`), icon lifts 1 dp.
2. **Cover press** — scale `0.97` with `spring`, no ripple over artwork.
3. **Chapter read** — numeral colour and tick animate to muted over `standard`.
4. **Stats** — numbers count up once on first composition (`animateIntAsState`),
   `emphasized`.
5. **Entrance** — lists fade+rise 8 dp on first frame only, staggered by index
   with a 24 ms step (cap 8 items).
6. **Screen transitions** — keep existing Navigation 3 specs.
7. Everything respects `LocalMotionDurationScale`; no infinite animation.

---

## 2. Component specifications

### 2.1 `KomoriDock` (replaces duplicate dock/rail internals)

One shared item composable, two layouts.

- Glass panel, `extraLarge` radius, 1 dp gradient hairline, real `shadow(10 dp)`,
  `navigationBars` inset + 12 dp margin.
- Height 64 dp; each destination ≥ 48 dp tall.
- Unselected: 24 dp icon, `onSurfaceVariant`.
- Selected: vermilion icon + label (11 sp, `labelMedium` tracking) revealed with
  `animateContentSize`; no background pill, no underline. Scarcity of accent does
  the work.
- Labels for all six destinations are available to TalkBack and become visible
  after first selection, so ambiguity is solved without six cramped labels.
- Rail: same item, vertical, label to the side of the selected icon.
- The panel does **not** scroll; six items fit at 360 dp because only one label
  is visible at a time.

### 2.2 `KomoriPanel` / `SectionHeader`

- `KomoriPanel`: `surfaceContainerLow`, `medium` radius, `16 dp` padding, no
  border, optional `hairline` top divider.
- `SectionHeader`: row with eyebrow (`meta`) + optional count in
  `onSurfaceVariant`, title in `titleLarge` or `displaySmall`, optional trailing
  text action in vermilion. Hairline below only when followed by dense rows.
- Replaces `SectionCard`'s bordered bubble. `SectionCard` keeps its signature
  but becomes this treatment, so existing callers improve for free.

### 2.3 `MangaCover` presentation

- New `CoverFit` wrapper: shadow, `cover` radius, 1 dp top-light hairline,
  optional bottom scrim (55 % height) with title overlay.
- Library grid: cover only, no card; title below, 2 lines, `bodySmall`; unread
  count as a vermilion numeral at the cover's bottom-end, not a dark pill.
- Continue button: 32 dp glass circle with play glyph, bottom-end, 8 dp inset;
  the whole card is still the tap target.
- Selected: 2 dp vermilion ring + check seal at top-start; cover dims to 72 %.

### 2.4 Chapter row

```
[ 12 ]  Chapter title                       [state]
        Scanlator · 2d ago
```

- Number in `numeralSmall` (Fraunces), fixed 40 dp column, muted when read.
- Title `titleSmall`, one line; scanlator/date in `meta`.
- Unread: 3 dp vermilion tick in the left margin.
- Downloaded: small jade check; in-progress: 16 dp circular progress.
- Bookmarked: sand bookmark glyph.
- Read rows: 62 % content alpha; no background change.
- Scanlator groups: sticky header row with name + count in `meta`, hairline
  below.

### 2.5 Buttons and chips

- Primary action: filled vermilion, `extraLarge` pill, 52 dp tall, 15 sp
  semibold, icon + label. One per screen maximum.
- Secondary: outlined hairline pill, `onSurface` text, 44 dp tall.
- Tertiary: text-only vermilion with 0.7 alpha pressed state.
- Chips: hairline outline, `small` radius, no fill; selected chips fill
  `accentWash` with vermilion text.
- Filter/sort: `meta` labels with chevrons in the app bar, not filled chips.

### 2.6 App bar

- Transparent by default over the ambient backdrop; becomes a tonal panel with a
  bottom hairline after 8 dp of scroll (existing scroll behaviour where
  available, otherwise a static hairline).
- Top-level title: Fraunces `displaySmall` (27 sp), left aligned, baseline 20 dp
  from the status bar.
- Detail screens: back + title `titleLarge` + actions, 56 dp tall.
- Actions: 44 dp icon buttons with 20 dp glyphs; overflow unchanged.
- Search: a full-width 44 dp field with `surfaceContainerHighest`, `small`
  radius, leading search glyph, trailing clear; no outlined M3 field.

### 2.7 Dialog / sheet

- `extraLarge` radius, `surfaceContainer` fill, hairline top, `24 dp` padding,
  title in `titleLarge`, body `bodyMedium`, actions right-aligned text buttons.
- Glass only for anchored sheets and bottom sheets.

### 2.8 Empty / loading / error

- **Loading**: skeleton shimmer matching the target layout (cover rails, grid
  tiles, list rows) on `surfaceContainerLow` blocks with a 1.2 s sweep. No
  centred spinner except for full-screen route loads.
- **Empty**: hairline-framed medallion with the Komori mark (vector, drawn from
  the existing logo geometry), headline in Fraunces, one sentence in
  `bodyMedium`, one vermilion action. The kaomoji stays as an optional flourish
  inside the medallion — it is Komori-specific and should not be deleted.
- **Error**: same shell, vermilion rule, retry action, technical detail
  collapsible.

---

## 3. Screen redesigns

### 3.1 Discover — "the reading room"

1. **Hero** (first item): the most recent in-progress library title or the newest
   release. 2:3 cover at 46 % width, blurred ambient backdrop derived from the
   cover (reuse `MangaInfoHeader`'s blur at lower radius), title in
   `displaySmall`, source in `meta`, one vermilion "Continue · Ch. 12" pill and a
   thin progress line. Falls back gracefully to the newest release when the
   library is empty.
2. **Continue reading rail**: landscape 232×132 cards — cover thumbnail, title
   2 lines, chapter, 2 dp progress track (vermilion fill on `inkWash`).
3. **Latest releases**: mixed-size rail — first card 168 dp, following 132 dp,
   covers with title below and source in `meta`.
4. **Popular across sources**: ranked list, not a rail. Rank numerals 1–10 in
   Fraunces at 28 sp, 44 dp cover, title, source. Rows separated by hairlines.
5. Section headers use eyebrow + title, right-aligned count ("128 titles").
6. Pull-to-refresh with a vermilion indicator; app bar title only.
7. Loading: skeleton of hero + rail + 4 ranked rows.

Data: unchanged `DiscoverViewModel` state. Hero uses the first "continue" item if
the library query is available; otherwise the first latest item. (If adding a
library query would touch protected data code, the hero uses `latest.first()` —
no new data path.)

### 3.2 Library

- Header: "Library" in Fraunces, item count in `meta`; search field; category
  tabs as a scrollable hairline tab strip with animated vermilion indicator
  (replaces `TabRow`).
- Grid: 3 columns on a 360 dp phone, `cover` radius, 8 dp gaps, title below.
  Comfortable mode: 2 columns with larger covers and 1-line chapter meta.
- List: 72 dp cover, title `titleSmall`, chapter `bodySmall`, time `meta`,
  trailing overflow; hairline between rows, no cards.
- Selection: floating glass action bar above the dock with item count and
  actions; items get a vermilion ring and a check seal.
- Continue-reading: 32 dp glass play button on the cover, plus a 2 dp progress
  line across the cover bottom.

### 3.3 Manga detail

- Hero: full-bleed blurred cover backdrop (keep 10 dp blur, reduce alpha to
  0.18), cover 132×198 with real shadow and hairline, title in `displaySmall`
  wrapping 3 lines, author and status in `meta` with a jade dot for
  ongoing/completed.
- Primary action row: full-width vermilion "Continue" pill with chapter number;
  bookmark, track, download, overflow as 44 dp tonal icon buttons beneath.
- Meta strip: source · language · chapters · last update in a single hairline
  row, values right-aligned, `numeralSmall` for counts.
- Description: 4 lines collapsed with "More" in vermilion; typography
  `bodyMedium` at 0.82 alpha.
- Chapters: scanlator-grouped, `numeralSmall` numbers, unread ticks, sticky
  header with filter/sort actions. "Next up" row highlighted with `accentWash`
  background and a vermilion left rule.
- Multi-select: bottom bar becomes the floating glass selection bar used in the
  library.

### 3.4 Profile

- Header: 72 dp circular avatar with hairline ring, name in `displaySmall`,
  bio `bodyMedium`, edit as a text action.
- **Ledger**, not tiles: one horizontal panel with three figures — chapters
  read, hours read, series finished — separated by 1 dp vertical hairlines;
  figures in `numeralLarge`, labels in `meta`.
- Year activity: 12 bars, 8 dp wide, `onSurface` at 25 % for past months,
  vermilion for the current month, value above the tallest bar only; month
  initials in `meta`.
- Categories: rows with name, hairline track, vermilion fill, count right in
  `numeralSmall`.
- Shelves: overlapping cover stack (3 covers, 8 dp offsets) + shelf name +
  count + share action.
- Downloads and settings entries in a single panel of hairline rows.

### 3.5 History

- Sticky date headers ("Today", "Yesterday", "12 March") in `meta` with a
  hairline.
- 56 dp cover, title `titleSmall`, chapter + time `bodySmall` muted, resume by
  tapping the row, remove by swipe (existing) and by overflow.
- Rows are flat with hairlines — no card surfaces.

### 3.6 Browse / Extensions / Global search

- Source rows: 40 dp icon, name `titleSmall`, language/last-used `meta`,
  pin and overflow as 44 dp icons; hairline separators.
- Extension state as text (`Update`, `Installed`, `Obsolete`) in the row's
  trailing column, with colour as reinforcement only.
- Global search: 48 dp field, source chips as hairlines, results in the library
  grid language; per-source section headers with counts; a "Searching 14
  sources" progress row instead of an indeterminate bar.
- Empty search: suggestion chips of the user's most-used sources.

### 3.7 Settings

- Group headers: `meta` uppercase + hairline; no card borders.
- Rows: 56 dp, 20 dp leading icon in `onSurfaceVariant`, title `bodyLarge`,
  summary `bodySmall` muted, trailing control. Selected radios/checks in
  vermilion.
- Appearance: theme preview cards keep their mini-UI concept but use the new
  type and radii; glass selector becomes a segmented row with a glass preview
  swatch; warmth slider track uses vermilion fill.
- Reader settings: keep tabbed dialog; chips restyled as hairline chips, sliders
  with vermilion fill and `numeralSmall` values.

### 3.8 Reader chrome

Content untouched.

- Top bar: transparent → gradient scrim when visible; title `titleSmall`, chapter
  in `meta`; actions 44 dp.
- Bottom bar: one centred glass pill 56 dp tall with three controls (reading
  mode, orientation, settings) + a page indicator at its leading edge; no
  separate page pill.
- Page indicator: `12 — 69` in `readerPage` with tabular figures and a 2 dp
  progress line beneath; single semantics node.
- Chapter navigator: keep glass, restyle slider thumb to vermilion, labels in
  `numeralSmall`.
- Chapter transition cards: hairline outlines, Fraunces chapter numbers.

### 3.9 Onboarding / crash / update

- Onboarding: replace the rocket with the Komori mark in a hairline medallion,
  step dots under the card, vermilion primary button, same steps and handlers.
- Update: changelog in `bodyMedium`, version in `numeralLarge`, primary download
  button.
- Crash: keep the stack trace collapsible, add the medallion and a clear
  "Restart" primary action.

---

## 4. Implementation phases

| Phase | Scope | Gate |
| --- | --- | --- |
| **P0** | Tokens: palette, fonts + typography, shapes, spacing, motion, extended colours, real glass shadows | `:app:compileDebugKotlin` |
| **P1** | Primitives: `KomoriPanel`, `SectionHeader`, cover wrapper, chips/buttons, dock/rail, app bar, empty/loading | build |
| **P2** | Discover | build + checklist B |
| **P3** | Library (grid, list, toolbar, selection, category strip) | build + checklist C |
| **P4** | Manga detail (hero, actions, chapter rows, grouping) | build + checklist D |
| **P5** | Profile, History, More, Downloads | build + checklist G/H |
| **P6** | Reader chrome, settings surfaces, onboarding | build + checklist E/I |
| **P7** | Accessibility pass, contrast, `./gradlew check`, docs update | check |

Each phase ends with a build; the final phase runs `./gradlew check`.

## 5. Risks and mitigations

| Risk | Mitigation |
| --- | --- |
| Bundled fonts inflate APK (~0.55 MB) | Two variable files only; no italics for Fraunces |
| Variable-font weights unsupported on some OEMs | Declare weights via `Font(...)` entries with `variationSettings`; Android falls back to the default instance, layout unaffected |
| Palette change breaks the 15 alternative themes | Default scheme only; all others keep their own colours, token layer derives roles |
| Eye-comfort mode assumes specific hues | Extended tokens derive from the active scheme, never hardcoded |
| `shadow` on many glass surfaces costs draw time | Only tier-3 surfaces cast shadows (≤4 per screen) |
| 6 tabs without labels | Selected label + TalkBack labels; no tab removed |
| Discover hero needs library data | Use existing Discover state; no new data path, no protected file touched |
| Reader regressions | Reader chrome files only; no loader/viewer/preference edits |
| String regressions | Only add `MR.strings`; never rename; run `check` which includes lint |

## 6. Definition of done

- All four docs reflect reality.
- `FEATURES_CHECKLIST.md` fully checked except items that require a device.
- `./gradlew check` green.
- Default theme, AMOLED, light, eye-comfort and RTL all legible.
- Every screen in §3 uses tokens, not literals.
