Looking to report an issue or make a feature request? Please use the
[issue tracker](https://github.com/klein-art/komori-app/issues).

---

Thanks for your interest in contributing to Komori!

# Code contributions

Pull requests are welcome!

If you're interested in taking on [an open issue](https://github.com/klein-art/komori-app/issues),
please comment on it so others are aware. You do not need to ask for permission
nor an assignment.

## Prerequisites

Before you start, please note that the ability to use the following technologies
is **required** and that existing contributors will not actively teach them to
you.

- Basic [Android development](https://developer.android.com/)
- [Kotlin](https://kotlinlang.org/)

### Tools

- [Android Studio](https://developer.android.com/studio)
- Emulator or phone with developer options enabled to test changes.

## Getting help

Questions about the codebase or about using Komori belong in
[Discussions](https://github.com/klein-art/komori-app/discussions); the issue
tracker is for reproducible bugs and concrete feature requests.

# Translations

Translations live in `i18n/src/commonMain/moko-resources`. Shared strings (`strings.xml`) follow
Mihon's translations; Komori-only and Komori-rewritten strings (`strings_komori.xml`) and corrections
can be submitted as pull requests. See [i18n/README.md](i18n/README.md) for the file layout and sync tooling.

# Forks

Forks are allowed so long as they abide by [the project's LICENSE](https://github.com/klein-art/komori-app/blob/main/LICENSE).

When creating a fork, remember to:

- Avoid confusion with the main app:
    - Change the app name
    - Change the app icon
    - Change or disable the [app update checker](https://github.com/klein-art/komori-app/blob/main/app/src/main/java/eu/kanade/tachiyomi/data/updater/AppUpdateChecker.kt)
- Avoid installation conflicts:
    - Change the `applicationId` in [`build.gradle.kts`](https://github.com/klein-art/komori-app/blob/main/app/build.gradle.kts)
- Avoid polluting analytics and crash reporting services:
    - If you want to use Firebase analytics, replace [`google-services.json`](https://github.com/klein-art/komori-app/blob/main/app/google-services.json) with your own
