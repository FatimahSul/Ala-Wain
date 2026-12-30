# Architecture

```
Screen (Compose)  ->  ViewModel  ->  Repository  ->  Room database
      ^                   |              |              or DataStore (settings)
      +---- state --------+              |
                          +-- rules in domain/ (plain Kotlin)
```

Data flows one way. A screen shows a state and reports taps. A view model turns saved data into that state using the rules in `domain/`. When a transaction is saved, Room sends the new list and every screen updates by itself.

## Where to change things

| To change | Open |
| --- | --- |
| An insight, or when it appears | `domain/Insight.kt`, then `InsightTest.kt` |
| The words on screen | `res/values/strings.xml` and `res/values-ar/strings.xml` |
| A theme's colours | `ui/theme/Palettes.kt`. A test checks that text stays readable |
| Categories | `domain/Transaction.kt`, `ui/common/Labels.kt` and both text files |
| What is saved | `domain/Transaction.kt` or `domain/Budget.kt`, plus a new version and migration in `data/AppDatabase.kt` |
| The sample data | `domain/SampleData.kt` |

## Folders

```
app/src/main/java/com/alawain/app/
  domain/          the rules: amounts, payday cycle, summary, budget, insights, sample data, filters
  data/            the database and saved settings
  ui/              one folder per screen, plus theme, navigation and shared parts (common)
app/src/main/res/values/      English text
app/src/main/res/values-ar/   Arabic text
app/schemas/                  a record of each database version
```

## Choices worth knowing

- **Money is whole halalas in a `Long`.** Decimals such as 0.1 lose accuracy when added up.
- **The cycle is worked out from the date, never saved.** Changing payday moves no data.
- **Budget changes are added with a start date.** Old cycles keep the budget they really had.
- **Rules are plain functions that take the date.** Tests can stand on day 7 or on the last day of a cycle at once.
- **Sample data is a second database file.** Repositories follow whichever file is in use, so the two can't mix.
- **Objects are created by hand in `AppContainer`.** With this few of them, a library such as Hilt would add more than it saves.
- **Charts are drawn with Compose boxes.** Three simple charts didn't need a library.

## Database versions

`app/schemas/` holds the shape of each version. Version 2 added budgets and alerts. A new version needs a migration and a test like `updatingTheAppKeepsEveryTransaction`. Never let Room delete and rebuild: the phone holds the user's only copy.
