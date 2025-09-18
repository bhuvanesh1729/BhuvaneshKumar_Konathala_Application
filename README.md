# Smart Expense Tracker

A modern Android app built with Kotlin, Jetpack Compose, Hilt (DI), Room (local DB), Coroutines + Flow (reactive), and Navigation. It follows Clean Architecture with MVVM.

## Architecture (Static Structure)
```
+--------------------------------------------------------------------------------------------------+
|                                  SMART EXPENSE TRACKER ARCHITECTURE                              |
+--------------------------------------------------------------------------------------------------+

+---------------------------+       +----------------------------+       +--------------------------+       +------------------------------+
|        🎨 UI Layer         |       |    🧠 ViewModel Layer      |       |      ⚙️ Domain Layer       |       |       💾 Data Layer          |
|    (Jetpack Compose)      |       |      (Android ViewModel)   |       |       (Pure Kotlin)      |       |      (Repository Pattern)    |
|---------------------------|       |----------------------------|       |--------------------------|       |------------------------------|
|                           |       |                            |       |                          |       |                              |
|  - ExpenseEntryScreen     | ----> | - ExpenseEntryViewModel    | ----> | - AddExpenseUseCase      | ----> |  interface ExpenseRepository |
|  - ExpenseListScreen      | ----> | - ExpenseListViewModel     | ----> | - GetExpensesForDateUseCase| ----> |                              |
|  - ExpenseReportScreen    | ----> | - ExpenseReportViewModel   | ----> | - GenerateReportUseCase  |       |  class ExpenseRepositoryImpl |
|                           |       |                            |       |          ...             |       |                              |
+---------------------------+       +----------------------------+       +--------------------------+       +--------------+---------------+
                                                                                                                    |                |
                                          DATA FLOW (Flow<T>)                                                       |                |
<-------------------------------------------------------------------------------------------------------------------+                |
                                          (Observes State Changes)                                                    |                |
                                                                                                                      V                V
                                                                                                            +----------------+  +-------------------+
                                                                                                            |   🌐 Network   |  |   🗄️ Local DB    |
                                                                                                            |  (Retrofit)    |  |     (Room)      |
                                                                                                            |----------------|  |-------------------|
                                                                                                            | - ExpenseApi   |  | - ExpenseDao    |
                                                                                                            | - ExpenseDto   |  | - ExpenseEntity |
                                                                                                            +----------------+  +-------------------+
```

## Data Flows

### Adding a New Expense
```
+---------------+-----------------------------+-----------------------------+---------------------------+---------------------------------+
|   STEP        |      🎨 UI Layer            |    🧠 ViewModel             |      ⚙️ Domain Layer        |       💾 Data Layer             |
|   (Action)    |   (ExpenseEntryScreen)      |  (ExpenseEntryViewModel)    |      (AddExpenseUseCase)  | (Repository -> DAO -> DB)       |
+---------------+-----------------------------+-----------------------------+---------------------------+---------------------------------+
| 1. User Input | User enters data, clicks -> |                             |                           |                                 |
|    "Submit"   | vm.addExpense(data)         |                             |                           |                                 |
| 2. Validation |                             | Validates data,             |                           |                                 |
|    & Call     |                             | Creates `Expense` obj, ---> |                           |                                 |
|               |                             | Calls use case              |                           |                                 |
| 3. Business   |                             |                             | Receives `Expense`, ----> |                                 |
|    Logic      |                             |                             | Calls repository          |                                 |
| 4. Data       |                             |                             |                           | Receives `Expense`,             |
|   Persistence |                             |                             |                           | Maps to `ExpenseEntity`, ------>|
|               |                             |                             |                           | Calls DAO to INSERT in DB       |
| 5. Feedback   | Shows Toast/Animation <---- | Updates UI State <----------| Returns success <---------| Operation completes             |
+---------------+-----------------------------+-----------------------------+---------------------------+---------------------------------+
```

### Viewing Expense List (Reactive Flow)
```
+---------------+-----------------------------+-----------------------------+---------------------------+---------------------------------+
|   STEP        |      🎨 UI Layer            |    🧠 ViewModel             |      ⚙️ Domain Layer        |       💾 Data Layer             |
|   (Action)    |    (ExpenseListScreen)      |   (ExpenseListViewModel)    |  (GetExpensesForDateUseCase)| (Repository -> DAO -> DB)      |
+---------------+-----------------------------+-----------------------------+---------------------------+---------------------------------+
| 1. Request    | Screen loads / Date changed | Calls use case, ----------> |                           |                                 |
|    Data       |                             | starts collecting `Flow`    |                           |                                 |
| 2. Fetch      |                             |                             | Calls repository, ------> |                                 |
|               |                             |                             | gets `Flow<List>`         |                                 |
| 3. Query      |                             |                             |                           | DAO returns Flow that emits     |
|               |                             |                             |                           | on data change                  |
| 4. Data       |                             | Receives list, updates ---->|                           | <-------------------------------|
|    Emission   |                             | `StateFlow<UiState>`        |                           | Emits `Flow<List<Entity>>`      |
| 5. UI Update  | Recomposes with new list <--|                             |                           |                                 |
+---------------+-----------------------------+-----------------------------+---------------------------+---------------------------------+
```

### Generating an Expense Report
```
+---------------+-----------------------------+-----------------------------+---------------------------+---------------------------------+
|   STEP        |      🎨 UI Layer            |    🧠 ViewModel             |      ⚙️ Domain Layer        |       💾 Data Layer             |
|   (Action)    |   (ExpenseReportScreen)     |  (ExpenseReportViewModel)   |  (GenerateReportUseCase)  | (Repository -> DAO -> DB)      |
+---------------+-----------------------------+-----------------------------+---------------------------+---------------------------------+
| 1. Request    | loadReport(last 7 days) --->| use case collects Flow ---> |                           |                                 |
| 2. Fetch Raw  |                             |                             | Repository emits expenses | DAO returns list for range      |
| 3. Process    |                             |                             | Groups, totals, builds    |                                 |
|               |                             |                             | Report model              |                                 |
| 4. Display    | <--- UiState updated        |                             |                           |                                 |
+---------------+-----------------------------+-----------------------------+---------------------------+---------------------------------+
```

---

## Short Description
Smart Expense Tracker helps you log daily expenses, view per-day lists with filters and sorting, and generate visual reports (donut + bar charts). Built with Compose and Clean Architecture.

## Detailed Description
- Clean MVVM with domain use cases and repository abstractions
- Hilt for dependency injection
- Room for local persistence with reactive `Flow`
- Jetpack Compose UI with Material 3
- Navigation Compose with bottom tabs and animated transitions
- Coroutines & StateFlow for state management
- MPAndroidChart used via `AndroidView` for charts
- Share utility to export the Reports screen as a PDF to third‑party apps

## Key Features (with references)
- Expense entry
  - Screen: `ui/expense/ExpenseEntryScreen.kt`
  - ViewModel: `ui/expense/ExpenseEntryViewModel.kt` (validates and saves; exposes live "Total Spent Today")
  - Use case: `domain/usecase/AddExpenseUseCase.kt`
- Expense list (per date)
  - Screen: `ui/expense/ExpenseListScreen.kt` (date picker, sort by time/category)
  - ViewModel: `ui/expense/ExpenseListViewModel.kt`
  - Use case: `domain/usecase/GetExpensesForDateUseCase.kt`
- Reports
  - Screen: `ui/report/ExpenseReportScreen.kt` (donut pie of categories + bar chart over time; PDF share)
  - ViewModel: `ui/report/ExpenseReportViewModel.kt` (loads last 7 days on init)
  - Use case: `domain/usecase/GenerateReportUseCase.kt`
- Data layer
  - Room: `data/local/AppDatabase.kt`, `data/local/ExpenseDao.kt`, `data/local/ExpenseEntity.kt`
  - Repository: `data/repository/ExpenseRepositoryImpl.kt`
  - Mappers: `data/mapper/ExpenseMapper.kt`
- DI modules
  - `di/AppModule.kt`, `di/NetworkModule.kt`
- Sharing
  - `utils/ShareUtils.kt` + `res/xml/file_paths.xml` + FileProvider in manifest

## Module & Package Structure
```
app/src/main/java/com/.../
  data/
    local/ (Room DB, DAO, Entity)
    mapper/ (Entity ⇄ Domain)
    repository/ (RepositoryImpl)
    seed/ (initial mock data)
  domain/
    model/ (Expense, Report)
    repository/ (interfaces)
    usecase/ (AddExpense, GetExpensesForDate, GenerateReport)
  ui/
    expense/ (Entry/List screens & VMs)
    report/ (Report screen & VM)
  di/ (Hilt modules)
  utils/ (ShareUtils)
```

## Build & Run
- Requirements: Android Studio Giraffe+ (AGP 8.11+), JDK 17, Kotlin 2.0+
- Clone and open in Android Studio
- Sync Gradle, then run the `app` configuration on a device/emulator (minSdk 24)

## Testing
- Unit tests ready via JUnit, Truth, MockK, Turbine
- Room/Coroutine test dependencies are included; add your tests under `app/src/test` and `app/src/androidTest`

## Notable UI Behaviors
- Entry screen
  - Large amount field, description, category & payment dropdowns, date picker
  - Live header: "Total Spent Today" updates as you add expenses
  - After save: form clears and a short toast is shown
- List screen
  - Top app bar with date picker action
  - Sort menu: sort by time or category for the chosen date
  - FAB navigates to entry screen
- Reports screen
  - Period selector (prev/next month placeholders)
  - Donut chart by category, bar chart over time
  - Share icon exports the entire screen to PDF and opens system share sheet

## Comments on Functionality
- Room is used as the single source of truth; UI observes Flows from DAOs through repository/use cases
- Hilt provides singletons for DB, DAO, Retrofit and binds repository implementation
- MPAndroidChart is embedded using `AndroidView` for charts where Compose-native is insufficient
- Sharing uses a `FileProvider` with URIs to comply with scoped storage
- All date conversions use `LocalDate` and device timezone to ensure correct epoch-day grouping

## License
This project is provided as-is for demonstration/assessment purposes.
