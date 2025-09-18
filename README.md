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


## Ai Logs
Used Gemini for Arch:
- [ ] System design this in android using clean mvvm, ideally it should contain 3 screens, respective viewmodels, usecases and repository with network and local, use hilt for dependency injection (along with the given project details)
- [ ] draw uml diagram and data flow diagrams for above architecture with text in pictorial format
- [ ] complete chat -> https://g.co/gemini/share/9639030b86a1

Used Cursur agent coding
- [ ] Create the respective classes in this project use clean mvvm, and hilt for dependency injection also add respective libraries for testing, coroutine testing room and hilt(along with above uml diagrams for class structuring and functionalities)
- [ ] add horizontal sliding when switing between the tabs
- [ ] (Gave complete ui description and generated image from gemini to cursor for each screen( logs are attached to drive link(complete logs)))
- [ ] I had to retry for chart library finally this  worked “use androidmpChart library for displaying charts”
- [ ] add a donut chart next, I can add MPAndroidChart’s PieChart and wire it to totalsByCategory with a legend and percentages.
- [ ] create a share utily class in different package and  add a function to share a file to third party apps through intent
- [ ] on clicking on share icon in export screen save the whole screen as a pdf and trigger the share function in share utils
- [ ] create readme with a short description and complete description along with the shared data flow and uml diagrams on top also  add comments for each functionality
complete chat is present in file  [cursor_implement_clean_mvvm_with_hilt_a.md](cursor_implement_clean_mvvm_with_hilt_a.md)

## download Link
https://drive.google.com/file/d/1aBxd8eTpGXmb8HAnbrEmiutHkNZueZsh/view?usp=drive_link

## Check list
All features are implemented except animation when adding an expense

## Screen Shots!
[Screenshot_20250918_193137.png](Screenshot_20250918_193137.png)![Screenshot_20250918_193222.png](Screenshot_20250918_193222.png)![Screenshot_20250918_193229.png](Screenshot_20250918_193229.png)