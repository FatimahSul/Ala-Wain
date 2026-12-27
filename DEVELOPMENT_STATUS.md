# Development status

Last updated: 28 December 2026

## Milestones

- [x] 1. Foundation: navigation, five themes, dark mode, Arabic and English
- [ ] 2. Transactions: add, edit, delete, undo, search, saved in Room
- [ ] 3. Cycle and home: payday cycle, summary, comparison
- [ ] 4. Budget: monthly and per category, alerts
- [ ] 5. Analytics and insights
- [ ] 6. Release: sample data, quality review, APK, documentation

## Verified for milestone 1

| Check | Result |
| --- | --- |
| Debug and release builds | Passed. The release APK is unsigned |
| Unit tests | 4 of 4 passed |
| Lint | No errors |
| Screen tests on an emulator | Written and compiled, **not run yet** |
| Real phone | Not tested |

## Decisions

- **Build plugin 9.4.1, not 9.5:** Android Studio Quail 4 supports up to 9.4.
- **compileSdk 37.1:** Compose 1.13.1 requires it.
- **Screen tests run on an emulator.** Robolectric was tried and dropped: a very large download, and the emulator tests the real system.
- **Application ID `com.alawain.app`:** can change until the app is first published, never after.
- Sea is the default theme. Olive, wine, lavender and pink are choices in settings.

## Known limits

- The four tabs and the add screen say they are being built. `UnderConstructionScreen.kt` is deleted when the last one is done.
- Settings shows only what works. Payday, alerts, sample data and delete arrive with their milestones.
