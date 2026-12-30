# Development status

Last updated: 30 December 2026

## Milestones

- [x] 1. Foundation: navigation, five themes, dark mode, Arabic and English
- [x] 2. Transactions: add, edit, delete, undo, search, saved in Room
- [x] 3. Cycle and home: payday cycle, summary, comparison
- [x] 4. Budget: monthly and per category, alerts, first-launch setup
- [x] 5. Analytics and insights
- [x] 6. Release code: sample data, quality review, APK, documentation

## Verified for version 1.0.0

| Check | Result |
| --- | --- |
| Debug and release builds | Passed. The release APK is unsigned until the owner signs it |
| Unit tests | 75 of 75 passed |
| Lint | No errors |
| Screens | Checked as images on a computer: Arabic, English, dark, all five themes, large text |
| Emulator, Android 11 | 23 of 23 passed on 30 December 2026. After that run, two small display changes were made (the insight card's press effect and the credit line in settings), so run it once more |
| Speed with 5,000 transactions | Reading and summing them took under a second on the emulator |
| Release APK on a device | **Not tried yet** |
| Real phone | Not tested |

## Decisions

- **Build plugin 9.4.1, not 9.5:** Android Studio Quail 4 supports up to 9.4.
- **compileSdk 37.1:** Compose 1.13.1 requires it.
- **Screen tests run on an emulator.** Robolectric was tried and dropped: a very large download, and the emulator tests the real system.
- **Application ID `com.alawain.app`:** can change until the app is first published, never after.
- **Amounts are whole halalas** (1 riyal = 100), so sums never drift.
- **One table holds expenses and income.** Categories are fixed in code, and their names live in the text files.
- **Dates stop at today.** A future date would distort the cycle and forecast.
- **The cycle is worked out from the date, never saved,** so changing payday moves nothing in the database.
- **Home works without a budget.** It then shows spending against income.
- **Budget changes are added, not overwritten,** so an old cycle keeps the budget it had.
- **One alert at a time.** The most serious goes first, and another one waits for the next expense. Changing a limit lets it warn again.
- **Alerts stay inside the app,** with no system notification. Only recording an expense can cause one, and the app is open then. So the app asks for no permission.
- **Insights are fixed rules in `domain/Insight.kt`.** One appears only with enough data, and the home screen shows the first.
- **The daily chart, the average and category changes leave fixed expenses out.** Rent would flatten the chart, and paying it two days later isn't a saving.
- **Insights about a whole cycle need recording to have started by its third day.**
- **Sample data has its own database file,** and a banner on every tab while it shows. Deleting all data is hidden then.
- **Blocks keep between 25% and 75% of each cut,** so small ones stay readable. Their numbers are exact.
- **Deleting has no question first.** The message at the bottom offers undo.
- **Room 2.8.5, KSP 2.3.16.** Any change to the table needs a migration.
- Sea is the default theme. Olive, wine, lavender and pink are choices in settings.

## Before release

- The owner creates a signing key and tries the signed APK: [docs/RELEASE.md](docs/RELEASE.md).
- Run every test on a recent Android version too. So far only Android 11 has been used.

## Known limits

- Undo disappears if Android closes the app while the message is showing.
