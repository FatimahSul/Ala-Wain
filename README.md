<div align="center">

![Ala Wain? The expense tracker that starts your month on payday](docs/media/banner.png)

**Your salary lands, and two weeks later you're asking: where did it go?**<br>
Ala Wain? ("Where to?" in Arabic) shows you, and warns you before you overspend.

![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-1F4450?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-1F4450?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-1F4450?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![98 automated tests](https://img.shields.io/badge/automated_tests-98-E5B567?style=for-the-badge)

![Adding an expense, reading the insights, changing the theme and the language](docs/media/demo.gif)

**[▶ Watch the full demo](docs/media/ala-wain-demo.mp4)** (1 minute)

</div>

## Why it's different

| | |
| :-- | :-- |
| 📅 **Starts on payday** | Your month runs from salary to salary, not from the 1st. |
| 💡 **Explains the numbers** | "At this pace you'll go over by 900 SAR. Keep it to 47 a day and you'll make it." |
| 🔔 **Speaks up in time** | Warns you at 80% and 100%, for the whole budget or one category. |
| 🌍 **Truly bilingual** | Arabic and English, with the layout flipping to match. |
| 🔒 **Private** | No account, no internet, no permissions. Your data stays on your phone. |

![Four screens: home, insights, budget and the dark theme](docs/media/screens.png)

## Under the hood

- **MVVM with one-way data flow:** Jetpack Compose → ViewModel → Repository → Room.
- **Rules kept apart from screens:** every insight is a plain Kotlin function with its own tests.
- **Safe updates:** a tested database migration keeps everything the user recorded.
- **Exact money:** amounts are whole halalas, so sums never drift by a halala.
- **Readable everywhere:** a test checks text contrast in all ten colour palettes.

More in [Architecture](docs/ARCHITECTURE.md) and [what was tested, and what wasn't](DEVELOPMENT_STATUS.md).

## Try it

1. Open the project in **Android Studio Quail 4** or newer.
2. Run it on an emulator or a phone with Android 8.0 or newer.
3. Tap **See it with sample data** to explore a full app straight away.

<details>
<summary><b>Run the tests</b></summary>

<br>

```bash
./gradlew testDebugUnitTest          # 75 tests, on the computer
./gradlew connectedDebugAndroidTest  # 23 tests, on an emulator
```

The emulator tests clear the debug app's data. On Windows, type `gradlew` in place of `./gradlew`.

</details>

---

<div align="center">

Designed and developed by **Fatimah AlGhofaily** · فاطمة الغفيلي

© 2026 All rights reserved. The code is here to be read, not reused: see the [license](LICENSE).<br>
<sub>Pictures and video are drawn from the app's own screens with sample data. Fonts: Almarai and Baloo Bhaijaan 2, under the SIL Open Font License.</sub>

</div>
