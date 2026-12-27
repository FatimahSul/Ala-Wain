# Ala Wain? · على وين؟

An Android app that shows where your money goes. Arabic and English, five themes, no account, no internet.

**Status:** milestone 1 of 6. The app shell works: navigation, themes, dark mode, languages and settings. Recording money comes next. See [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md).

## Run it

1. Open this folder in Android Studio Quail 4 (2026.1.4) or newer: **File > Open**.
2. Wait for the Gradle sync to finish. The first one downloads the libraries.
3. In **Device Manager**, create a phone with Android 8.0 (API 26) or newer.
4. Press **Run**.

## Test it

| Command | What it checks | Needs an emulator |
| --- | --- | --- |
| `./gradlew testDebugUnitTest` | Saved settings, text contrast in all ten palettes | No |
| `./gradlew connectedDebugAndroidTest` | Navigation, themes and languages in the running app | Yes |
| `./gradlew lintDebug` | Android's own code checks, including missing translations | No |

On Windows, type `gradlew` in place of `./gradlew`.

## Where things are

```
app/src/main/java/com/alawain/app/
  data/            settings and how they are saved
  ui/theme/        palettes, fonts
  ui/navigation/   routes and the bottom bar
  ui/settings/     settings screen
  ui/common/       shared parts
app/src/main/res/values/      English text
app/src/main/res/values-ar/   Arabic text
```

Built with Kotlin, Jetpack Compose, Navigation Compose and DataStore. Versions are in `gradle/libs.versions.toml`.

## Privacy

The app has no internet permission, and its data is kept out of cloud backup.

## Fonts

Almarai and Baloo Bhaijaan 2, both under the SIL Open Font License. The licences are in `docs/licenses`.
