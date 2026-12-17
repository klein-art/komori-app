# i18n

This module houses the string resources and translations.

Original English strings live in `src/commonMain/moko-resources/base/`:

| File | Ownership | Source |
| --- | --- | --- |
| `base/strings.xml` | Strings shared with [Mihon](https://github.com/mihonapp/mihon) | English must match Mihon's base |
| `base/strings_komori.xml` | Komori-only strings and Komori rewrites of Mihon keys | This repository |

Translations mirror the same split in every locale folder:

| File | Ownership | Where translations come from |
| --- | --- | --- |
| `<locale>/strings.xml` | Shared strings | Mihon's Weblate (`weblate-mihon-mihon` branch), synced by the script below |
| `<locale>/strings_komori.xml` | Komori-only and Komori-rewritten strings | Komori's own Weblate project or pull requests |

Keys are never renamed or removed: code references `MR.strings.<key>`. Shared keys live in
`base/strings.xml`, and their English text must match Mihon's. Put Komori-only strings, and
Komori rewrites of a Mihon key (for example the crash screen text that points to GitHub), in
`base/strings_komori.xml` and translate them in `<locale>/strings_komori.xml`. The sync script
refuses to run if a `base/strings.xml` entry differs from Mihon's English text.

## Weblate

Shared strings are translated at [Mihon's Weblate](https://mihon.app/docs/contribute#translation).
Missing or corrected shared translations should be submitted there so every Mihon fork benefits.

Komori-only and Komori-rewritten strings belong in Komori's own Weblate project. Limit that
project to the `strings_komori.xml` files (for example with the file mask
`*/strings_komori.xml`) and use `base/strings_komori.xml` as the source.

## Syncing shared translations from Mihon

Run the sync script to pull the latest shared translations from Mihon's Weblate branch:

```powershell
powershell -File .\i18n\tools\sync-mihon-i18n.ps1
```

PowerShell 7+: `pwsh ./i18n/tools/sync-mihon-i18n.ps1`

The script verifies that shared English text matches Mihon, updates shared entries with Mihon's
translations, appends translations that are new in Mihon, keeps local translations that Mihon does
not have yet (`local-only`), and drops keys that no longer exist in `base/strings.xml`. It never
touches `strings_komori.xml`. Use `-MihonRepo` and `-Branch` to pull from another fork or branch.
`plurals.xml` is still maintained manually.
