# Komori Redesign — Progress

Last updated: 2026-12-06

## Status

| Phase | State |
| --- | --- |
| Skills installed | Present; quality review flagged one weak source |
| Audit (4 documents) | Done |
| Baseline build | Passing (`:app:compileDebugKotlin`, offline) |
| Checkpoint | Source archive (no Git on machine) |
| P0 Design tokens | Done; compile verified |
| P1 Primitives | Done; shared panels, hairlines, headers, chips and empty state compile |
| P2 Discover | Done; code paths reviewed and compile verified |
| P3 Library | Done; grid, list, tabs and selection treatment compile verified |
| P4 Manga detail | Done; hero actions, metadata and chapter rows restyled; compile verified |
| P5 Profile / History / More | Done; More, profile, history and download queue restyled; code paths reviewed |
| P6 Reader chrome / settings | Done; reader progress, onboarding steps and settings hierarchy aligned; compile verified |
| P7 Accessibility + `check` | Build and optimized Release APKs complete; device-level verification remains unavailable |

## Environment

- No `git` on this machine and the folder is not a repository, so a Git
  checkpoint is impossible. Baseline checkpoint is a verified source archive:
  `C:\Users\Klein\AppData\Local\Temp\opencode\komori-baseline-20261206-011737.zip`
  (1,605 files, 962 Kotlin sources, 4.2 MB). Created before any source change.
- Build command (works):
  `$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"`;
  `$env:ANDROID_HOME="C:\Users\Klein\AppData\Local\Android\Sdk"`;
  `.\gradlew.bat :app:compileDebugKotlin --offline --console=plain`
- Baseline result: `BUILD SUCCESSFUL in 4m 42s` (159 tasks up-to-date).
- No emulator/device is attached, so visual verification is static + previews.

## Skills installed

Project-local, discovered by OpenCode under `.opencode/skills/`:

| Skill | Licence | Purpose |
| --- | --- | --- |
| `android-compose-design` | MIT | Distinctive Compose UI, escaping generic M3 defaults; theme/type/shape/composition/motion guidance |
| `m3e` | Apache-2.0 | Material 3 / Material 3 Expressive component and theming reference |
| `app-ui-slopless` | MIT | Native mobile UX critique, accessibility and design-quality workflow |

Install scripts were inspected before use; no network calls, credentials or
package installs occur in them.

Quality review: `android-compose-design` is directly relevant but its upstream
GitHub repository is very small (2 stars, one commit) and its MIT license has
an unfilled `<YOUR NAME>` copyright placeholder. Do not present it as a
verified high-quality installation. Before extending the installed set,
replace it with a better-maintained Compose skill and read that skill's full
`SKILL.md`; avoid adding redundant design-only skills. The other two skills
have complete licenses and their checked-in `SKILL.md` files were read.

## Decisions

1. **Direction**: "Ink & Vermilion" — warm ink-black, washi text, editorial
   Fraunces + Instrument Sans, hairline structure, vermilion reserved for
   continuation/selection/progress. Full spec in `DESIGN_PLAN.md`.
2. **Keep the glass system** but reserve it for floating chrome and hero
   surfaces; fix the ignored `shadowElevation`.
3. **Default palette replaced** with Ink & Vermilion; the other 15 themes and
   Monet remain and inherit the new structure.
4. **Fonts**: Fraunces (display) + Instrument Sans (UI), both OFL, bundled as
   two variable TTFs (~0.55 MB).
5. **No data, domain, reader-engine or navigation-contract changes.** Reader
   work is limited to chrome files listed in `PROTECTED_COMPONENTS.md`.
6. **No new runtime dependencies.**

## Completed

- Project structure, routes, features and visual system audited by two
  independent read-only passes; findings merged into `UI_AUDIT.md`.
- `UI_AUDIT.md`, `FEATURES_CHECKLIST.md`, `PROTECTED_COMPONENTS.md`,
  `DESIGN_PLAN.md` written.
- Baseline source archive created and verified.
- Baseline `:app:compileDebugKotlin` verified green.
- Re-ran `:app:compileDebugKotlin` in this session. Fixed missing Compose and
  `LocalKomoriColors` imports in `EmptyScreen.kt`; build now succeeds
  (`BUILD SUCCESSFUL`, 162 tasks, 5 executed).
- Reviewed Discover source flow: enabled-source aggregation, refresh,
  source labels, loading/empty states, card-to-detail routing and default tab
  are retained. Device-level interaction verification remains unavailable.
- Library grid titles now sit below their covers, cover corners and spacing
  use Komori tokens, and selected items use a vermilion outline without a
  filled selection panel. Continue-reading and selection callbacks are intact.
- Re-ran `:app:compileDebugKotlin` after the library change; build succeeds
  (`BUILD SUCCESSFUL`, 162 tasks, 3 executed). Only existing warnings in
  `MangaNotesDisplay.kt`, `DownloadStream.kt` and `WebGpuViewer.kt` appeared.
- Refined the library category strip with a tonal background, vermilion
  indicator, and hairline divider; selection count uses tabular display type.
- Library list rows now use portrait covers, a minimum 76 dp row height and
  inset hairlines. Existing badge, long-press, selection and resume callbacks
  are unchanged. The latest `:app:compileDebugKotlin` passed (162 tasks, 3
  executed).
- Manga detail hero actions now use a flat, hairline-separated strip instead
  of a large glass panel. The manga title uses the editorial headline face;
  chapter rows use the system spacing and title scale. Read, bookmark, download,
  swipe, selection, tracking, filter, refresh and navigation callbacks remain
  connected. D1–D10 were checked against `MangaScreen` and its component paths.
- Rebuilt after the manga detail changes: `:app:compileDebugKotlin` passed
  (`BUILD SUCCESSFUL in 1m 40s`, 162 tasks; 3 executed). No device is attached,
  so runtime interaction and visual rendering remain unverified.
- P5 started: More sections now use restrained hairline groupings; profile name
  and reading-hour metrics use editorial typography. Navigation and widget
  callbacks were left in place. History entries now use open editorial rows
  instead of repeated rounded cards, with clearer title/time hierarchy. Download
  queue and remaining updates/download/profile routes remain to review.
- First P5 build found a missing `MaterialTheme` import in More's remaining
  divider; restored it. The next compile passed (`BUILD SUCCESSFUL in 2m 41s`,
  162 tasks; 3 executed). A subsequent history row visual edit still needs a
  build before it is verified.
- Rebuilt after flattening history entries and promoting title/time hierarchy:
  `:app:compileDebugKotlin` passed (`BUILD SUCCESSFUL in 2m 7s`, 162 tasks; 3
  executed). G1 is checked after reviewing search, date grouping, resume,
  per-item delete and clear-history callbacks. Device behavior remains untested.
- Download queue rows now use the shared spacing and numeral/title type; resting
  rows are flat, with lift reserved for active dragging. Drag ordering, section
  boundaries, progress, move-to-top/bottom and cancellation actions are intact.
  G3 reviewed; `:app:compileDebugKotlin` passed after the history and queue edits
  (`BUILD SUCCESSFUL in 1m 50s`, 162 tasks; 3 executed).
- Reviewed the remaining P5 contracts: Updates retains chapter opening, filters,
  selection, download/bookmark/read actions and Upcoming calendar; downloaded
  manga observes `DownloadCache.changes`; notification and storage settings code
  is unchanged. Profile fields, derived statistics, shelf import/share and
  quick actions retain their ViewModel and route wiring. P5/G/H source checks
  are recorded in `FEATURES_CHECKLIST.md`.
- Audit correction: the baseline Updates tab has no direct download-queue
  shortcut. The queue remains reachable from More and Profile; this pre-existing
  route placement is documented instead of claimed as an Updates action.
- P6 started within the approved reader chrome: page indicator and both
  horizontal/vertical chapter navigator counters now use tabular `readerPage`
  typography. Page-change callbacks, next/previous actions, slider state and
  reader engine files are untouched. `:app:compileDebugKotlin` passed
  (`BUILD SUCCESSFUL in 2m 5s`, 162 tasks; 3 executed).
- Onboarding's animated step content now sits on the shared calm Komori panel
  rather than a glass slab; its existing zero-padding content bounds, step
  transitions, permission flows and finish/restore actions remain intact.
- Settings preference groups now use a small vermilion uppercase eyebrow and
  consistent breathing room; preference selection, highlighting, search and
  persistence remain untouched. The page indicator now combines the tabular
  page range with a thin progress line and one progress semantics node; onboarding
  has four animated step pills with progress semantics. The first compile found
  a Compose context issue in the Canvas; the accent is now captured outside the
  draw scope. The corrected build passed (`BUILD SUCCESSFUL in 1m 49s`, 162
  tasks; 3 executed). E and I checks are documented in `FEATURES_CHECKLIST.md`.
- First full `check` executed 643 tasks but failed only `:app:spotlessKotlinCheck`
  for import ordering/line endings in five app files. `:app:spotlessApply` then
  passed; it only applied the repository formatter. `HomeScreen` routing logic
  remains intact; no navigation behavior was edited in this formatting pass.
- Second `check` passed app formatting but found only import ordering in
  `presentation-core/.../EmptyScreen.kt`. The first core formatter run exposed
  ktlint's constant-name rule in the new motion tokens; renamed those constants
  to screaming snake case, then `:presentation-core:spotlessApply` passed.
  Re-running full `check` now.
- Third full `check` passed (`BUILD SUCCESSFUL in 8m 34s`, 828 tasks; 191
  executed). Its lint report still identified two non-observable `Locale` reads
  in Profile stats, so replaced those with Compose's observable `LocalLocale`.
- Final full `check` passed after that fix (`BUILD SUCCESSFUL in 10m 13s`, 828
  tasks; 31 executed). Lint reports 0 errors and 120 warnings.
- Optimized Release packaging passed (`assembleRelease`, `BUILD SUCCESSFUL in
  17m 7s`). R8 minification and resource shrinking completed. Four ABI APKs were
  produced: `arm64-v8a` (34.2 MB), `armeabi-v7a` (28.8 MB), `x86_64` (37.2 MB),
  and `x86` (37.2 MB). `apksigner verify --verbose --print-certs` passed for all
  four. The Release build currently uses the Gradle debug signing configuration;
  these APKs are installable for sideloading but are not signed for Play Store
  publication or a durable production update identity.
- The optimized APKs were not installed or exercised on a device/emulator. The
  source-only full check and APK signature verification do not establish
  runtime behavior, rendering, or absence of all bugs.
- Confirmed the recorded baseline ZIP still exists.
- Confirmed OpenCode project discovery paths contain `SKILL.md` at
  `.opencode/skills/{android-compose-design,m3e,app-ui-slopless}/SKILL.md`.

## Remaining

- Complete remaining items in `DESIGN_PLAN.md` §4 and `FEATURES_CHECKLIST.md`.
- Replace the low-quality `android-compose-design` skill after finding a
  better-maintained source and reviewing its full `SKILL.md`.
- Install and visually/interactively test the APK on a device or emulator when
  one is available; keep the lack of runtime verification explicit meanwhile.
- Configure a proper release signing identity before any Play Store release.

## Known issues / blockers

- **No Git.** Checkpoint is an archive; diffs must be produced manually.
- **No device.** Rendering, contrast, motion and runtime interactions are not
  verified on-device; source review and the full build/check are not substitutes.
- Gradle needs its normal user home to compile generated accessors on this
  Windows environment. The offline compile passed when run with the regular
  Gradle user home; sandboxed/local-home attempts fail during JAR filesystem
  cleanup. Use the regular build invocation for later verification.
- Build output is buffered through PowerShell, so long builds appear silent
  until they finish; use the background shell and wait for the notification.
