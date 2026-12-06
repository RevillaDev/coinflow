# Architecture

Coinflow follows **MVVM + Clean Architecture** with **Unidirectional Data Flow (UDF)** and a strict **Single Source of Truth (SSOT)** policy. Decisions behind this design: [ADR-0001](adr/0001-mvvm-clean-architecture.md), [ADR-0010](adr/0010-ssot-root-composable-navigation.md), [ADR-0005](adr/0005-room-single-source-of-truth.md), [ADR-0006](adr/0006-livedata-ui-state-and-events.md).

## Layers

```
┌──────────────────────────── UI layer (feature :impl) ────────────────────────────┐
│  Nav entry      ──observes──▶ LiveData<UiState>        Flow<Event> ──▶ Navigator   │
│       │                                                                          │
│  <Screen>Screen (stateless) ──Action──▶ <Screen>ViewModel                         │
└───────────────────────────────────────────┬──────────────────────────────────────┘
                                            │ calls
┌──────────────────────────── Domain layer (:core:domain, feature use cases) ──────┐
│  UseCase  ──▶  Repository interface      Domain models (:core:model)             │
└───────────────────────────────────────────┬──────────────────────────────────────┘
                                            │ implemented by
┌──────────────────────────── Data layer (:core:data, :core:database) ─────────────┐
│  RepositoryImpl  ──▶  Room DAO (Flow)  ──▶  SQLite        ← persisted data        │
└──────────────────────────────────────────────────────────────────────────────────┘
```

- **UI layer:** composables and ViewModels. Renders state and forwards user intent. No business rules.
- **Domain layer:** use cases (one public `operator fun invoke`), repository interfaces and domain models. Pure Kotlin.
- **Data layer:** repository implementations, Room entities, DAOs, mappers between entities and domain models.

Dependencies point inward: UI → Domain ← Data. The domain layer never imports Android, Room or Compose.

## Single Source of Truth and state hoisting

Everything is born in the root composable `CoinflowApp` (`:app`), and the root of all UI state is the **navigation back stack**. State flows down; events flow up to the owner; only the owner mutates the state.

```
MainActivity
 └─ CoinflowApp ─────────────── owns: backStack (rememberNavBackStack), isQuickActionsMenuExpanded
     │   derives: currentKey, selectedTopLevelTab, isBottomBarVisible
     ├─ LiquidBottomBar(selectedTab ↓, isMenuExpanded ↓, onTabSelected ↑, onMenuToggle ↑, onQuickActionSelected ↑)
     └─ NavDisplay(backStack ↓, onBack ↑)
         └─ NavEntry(key)
             └─ ViewModel (scoped to the entry) ─── owns: <Screen>UiState
                 └─ <Screen>Screen(uiState ↓, onAction ↑) ─ values ↓ / callbacks ↑ ─ children
                    (the NavEntry block resolves the ViewModel and wires it; the ViewModel never goes further down)
```

| State | Owner | Rule |
|---|---|---|
| Back stack (which screens exist and which is visible) | `CoinflowApp` via `rememberNavBackStack` | The origin of everything. Created once; mutated only through the `Navigator` that wraps it. Survives configuration changes and process death. |
| Selected bottom-bar tab, bottom-bar visibility, current screen | Derived from the back stack | Never stored separately; computed from `backStack`. |
| App-level UI state (quick-action menu expanded) | `CoinflowApp` (`rememberSaveable`) | Passed down to the bottom bar; changed through callbacks. |
| Screen state | ViewModel of the navigation entry | One immutable `UiState`; created when the key is pushed, cleared when it is popped. |
| Persisted data | Room, through repositories | `Flow` from DAOs → domain models → `asLiveData()`. No in-memory copies. |
| Purely visual state | The composable that draws it | Scroll, focus, animation progress (`remember`). |

Rules:
1. State lives in the lowest common ancestor that needs it; app-wide UI state lives in `CoinflowApp`.
2. Anything that can be computed from the back stack is derived, not stored.
3. No composable receives a ViewModel. The navigation entry resolves it, observes its state and events, and passes only `uiState` and `onAction` to the stateless screen; children get values in and callbacks out.
4. Navigation requests travel up as callbacks to the `Navigator`; no composable or ViewModel mutates the back stack directly.

## State, actions and events

```
User ──tap──▶ Screen ──Action──▶ ViewModel ──▶ UseCase ──▶ Repository ──▶ Room
                ▲                    │                                     │
                └──── UiState ◀──────┘◀──────────── Flow ◀─────────────────┘
                                     │
                                     └── Event (one-off) ──▶ Nav entry ──▶ Navigator / Snackbar
```

| Type | Kind | Example |
|---|---|---|
| `AddExpenseUiState` | `data class`, immutable, default values | `amount`, `selectedCategory`, `paymentMethod`, `isSaveEnabled` |
| `AddExpenseAction` | `sealed interface` | `AmountChanged(value)`, `CategorySelected(category)`, `SaveClicked` |
| `AddExpenseEvent` | `sealed interface` | `NavigateBack`, `ShowError(messageRes)` |

Rules:
- The ViewModel exposes `val uiState: LiveData<…>`, `val events: Flow<…>` and `fun onAction(action)`. Nothing else is public.
- Events are sent through `Channel(Channel.BUFFERED)` and exposed with `receiveAsFlow()` so each event is delivered once.
- Every action is handled in `ViewModel.onAction`; it is the only place where screen state changes.
- The navigation entry collects events with `ObserveEvents` (lifecycle-aware, `:core:ui`) and turns navigation events into `Navigator` calls (and therefore changes to the root back stack).

## Action, Event or UiState?

The direction decides:

- **Action** — UI → ViewModel. What the user did. Always the entry point.
- **Event** — ViewModel → UI, delivered once. What the UI must do as a consequence (navigate, show a transient message).
- **UiState** — ViewModel → UI, persistent. What the UI shows until something changes (dialog open, field error, loading, selected values).

Quick test: if the UI must *stay* like that, it is `UiState`; if it must *happen once and be forgotten*, it is an `Event`; whatever the user does enters as an `Action`.

### Saving a form

```
User taps "Save"
  → Action  AddExpenseAction.SaveClicked              (Screen → onAction)
  → UiState isSaving = true                           (button disabled, progress shown)
  → ViewModel validates and calls SaveExpenseUseCase
      ✔ saved        → Event  AddExpenseEvent.NavigateBack
      ✘ invalid      → UiState amountError = R.string.error_amount_required
      ✘ unexpected   → Event  AddExpenseEvent.ShowError(R.string.error_saving)
```

### Navigating to another screen

```
User taps "New budget"
  → Action  BudgetsAction.AddBudgetClicked             (Screen → onAction)
  → Event   BudgetsEvent.NavigateToAddBudget
  → entry<BudgetsKey> { } → navigator.navigate(AddBudgetKey)
```

Navigation always goes through the ViewModel, even without logic: the screen only has `onAction`, there is one exit path, and the behaviour is tested on the JVM ("tapping X emits NavigateToX"). Bottom-bar tabs and the liquid quick-action menu are the exception: they belong to `CoinflowApp`, which owns the back stack.

### Summary

| Situation | Action | Event | UiState |
|---|---|---|---|
| Tap "Save" | `SaveClicked` | | `isSaving = true` |
| Saved successfully | | `NavigateBack` | |
| Amount is empty | | | `amountError` |
| Database failure | | `ShowError(…)` | |
| Tap "New budget" | `AddBudgetClicked` | `NavigateToAddBudget` | |
| Open month picker | `MonthSelectorClicked` | | `isMonthPickerVisible = true` |

### Reference example: Home

```kotlin
sealed interface HomeAction {
    data object MonthSelectorClicked : HomeAction
    data class MonthSelected(val month: YearMonth) : HomeAction
    data object MonthPickerDismissed : HomeAction
    data object SeeCategoryDetailClicked : HomeAction
    data object SeeAllTransactionsClicked : HomeAction
    data class TransactionClicked(val expenseId: Long) : HomeAction
}

sealed interface HomeEvent {
    data object NavigateToStatistics : HomeEvent
    data object NavigateToTransactions : HomeEvent
    data class NavigateToEditExpense(val expenseId: Long) : HomeEvent
}

data class HomeUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val isMonthPickerVisible: Boolean = false,
    val spent: Money = Money.ZERO,
    val budget: Money = Money.ZERO,
    val remaining: Money = Money.ZERO,
    val budgetProgress: Float = 0f,
    val daysLeftInMonth: Int = 0,
    val spentToday: Money = Money.ZERO,
    val dailyAverage: Money = Money.ZERO,
    val categoryBreakdown: List<CategoryShare> = emptyList(),
    val latestTransactions: List<TransactionItem> = emptyList(),
    val isLoading: Boolean = true,
)
```

| On screen | Action | Result |
|---|---|---|
| Calendar button | `MonthSelectorClicked` | `UiState`: `isMonthPickerVisible = true` |
| Pick another month | `MonthSelected(month)` | `UiState`: `selectedMonth` changes and data is recalculated |
| Close the picker | `MonthPickerDismissed` | `UiState`: `isMonthPickerVisible = false` |
| "See details" (by category) | `SeeCategoryDetailClicked` | `Event`: `NavigateToStatistics` |
| "See all" (latest transactions) | `SeeAllTransactionsClicked` | `Event`: `NavigateToTransactions` |
| Tap a transaction | `TransactionClicked(id)` | `Event`: `NavigateToEditExpense(id)` |

```kotlin
entry<HomeKey> {
    val viewModel = hiltViewModel<HomeViewModel>()
    val uiState by viewModel.uiState.observeAsState(HomeUiState())
    ObserveEvents(viewModel.events) { event ->
        when (event) {
            HomeEvent.NavigateToStatistics -> navigator.navigateToTopLevel(StatisticsKey)
            HomeEvent.NavigateToTransactions -> navigator.navigateToTopLevel(TransactionsKey)
            is HomeEvent.NavigateToEditExpense -> navigator.navigate(EditExpenseKey(event.expenseId))
        }
    }
    HomeScreen(uiState = uiState, onAction = viewModel::onAction)
}
```

Notes:
1. There is no `LoadData` or `Refresh` Action. The ViewModel combines repository flows with `selectedMonth` and exposes the result with `asLiveData()`; when an expense is saved elsewhere, Room updates Home automatically.
2. Opening the month picker is state, not an Event: it must stay open across configuration changes.
3. Statistics and Transactions are top-level tabs, so the entry uses `navigateToTopLevel`; the selected tab is derived from the back stack and updates by itself.

## ViewModel boundary

```
entry<Key> { }                         ← the only place that knows the ViewModel
  viewModel = hiltViewModel()
  uiState  = viewModel.uiState.observeAsState(initial)
  ObserveEvents(viewModel.events) → Navigator
  <Screen>Screen(uiState, onAction = viewModel::onAction)
       │ values ↓            ▲ actions ↑ (registered in ViewModel.onAction)
       ▼                     │
  child composables (stateless)
```

Forbidden: ViewModel parameters in composables (including `= hiltViewModel()` defaults), `hiltViewModel()` outside an `entry<Key> { }` block, passing `LiveData`/`Flow` to composables, and mutating screen state inside composables.

```kotlin
@Composable
fun <T> ObserveEvents(events: Flow<T>, onEvent: (T) -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnEvent by rememberUpdatedState(onEvent)
    LaunchedEffect(events, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            withContext(Dispatchers.Main.immediate) {
                events.collect { event -> currentOnEvent(event) }
            }
        }
    }
}
```
- Repository flows become state with `asLiveData()` (after `map`/`combine` when several sources are needed).

## Domain conventions

- Money: `Long` minor units (cents) with currency `PEN` (`S/`). Formatting happens in the UI layer.
- Dates: `java.time.LocalDate` for expense dates and `YearMonth` for budget months. Room stores dates as epoch days and months as `yyyy-MM`; categories, payment methods and budget scopes as their persisted ids (`BudgetScope.Overall` is `overall`). Amounts are `INTEGER` minor units.
- Categories (`FOOD`, `TRANSPORT`, `UTILITIES`, `SHOPPING`, `HEALTH`, `LEISURE`) and payment methods (`CASH`, `CARD`, `MOBILE_WALLET` for Yape/Plin) are enums with a persisted `id` (`food`, `cash`, `mobile_wallet`…). Ids never change once released; tests guard them. Look them up with `fromId`.
- An `Expense` amount is always positive (enforced in its `init`).
- A `Budget` has a `BudgetScope`: `Overall` for the monthly total or `ForCategory(category)`.
- Budget status comes from `BudgetStatus.of(spent, limit)`: over the limit → `OVER_BUDGET`; from 85 % up to 100 % → `NEAR_LIMIT`; otherwise `ON_TRACK`. Integer arithmetic only, no floating point.

## Modules

```
:app
  └─ depends on every :feature:*:impl, :core:designsystem, :core:navigation, :core:data

:feature:<name>:api      → navigation3-runtime, kotlinx-serialization
:feature:<name>:impl     → own :api, other features' :api, :core:domain, :core:model,
                           :core:designsystem, :core:ui, :core:navigation
:core:data               → :core:domain, :core:model, :core:database
:core:database           → :core:model (Room)
:core:domain             → :core:model (pure Kotlin)
:core:model              → nothing (pure Kotlin)
:core:designsystem       → Compose Material 3
:core:ui                 → :core:designsystem, :core:model
:core:navigation         → navigation3-runtime
:core:testing            → :core:domain, :core:model (test fakes and rules)
build-logic/             → convention plugins used by every module
```

| Module | Contents |
|---|---|
| `:app` | `CoinflowApplication` (`@HiltAndroidApp`), `MainActivity`, `CoinflowApp` root composable (back stack, `NavDisplay`, liquid bottom bar) |
| `:core:model` | `Expense`, `Category`, `PaymentMethod`, `Budget`, `Money` |
| `:core:domain` | `ExpenseRepository`, `BudgetRepository` interfaces; shared use cases (`ObserveBudgetProgressUseCase`, `SaveExpenseUseCase`) |
| `:core:data` | `RoomExpenseRepository`, `RoomBudgetRepository`, entity ↔ domain mappers, `DataModule` (`@Binds`); keeps `:core:database` as `implementation` so features never see entities |
| `:core:database` | `CoinflowDatabase`, entities, DAOs (`ExpenseDao`, `BudgetDao`), query results (`CategoryTotal`, `MonthTotal`), converters, `DatabaseModule`, migrations, exported schemas |
| `:core:designsystem` | `CoinflowTheme`, color tokens, typography, `LiquidBottomBar`, `AnimatedSegmentedControl`, category chips |
| `:core:ui` | Shared composables (amount text, transaction row), `ObserveEvents`, preview sample data |
| `:core:navigation` | `Navigator` (wraps the root back stack), `EntryBuilder` type, `currentTopLevelKey` helper (`TopLevelDestination` lives in `:app` because it references feature keys) |
| `:core:testing` | `MainDispatcherRule`, `FakeExpenseRepository`, `FakeBudgetRepository`, test data builders (`anExpense()`, `aBudget()`), `TestCalendar` |
| `:feature:home` | Monthly summary, category breakdown, latest transactions |
| `:feature:expense` | Add / edit expense |
| `:feature:transactions` | Searchable, filterable history grouped by day |
| `:feature:statistics` | Category donut, 6-month trend |
| `:feature:budgets` | Monthly and per-category budgets with status |

Dependency rules:
1. An `:impl` module never depends on another `:impl` module.
2. `:api` modules contain only `NavKey`s.
3. `:core:model` and `:core:domain` stay pure Kotlin.
4. Only `:app` aggregates `:impl` modules.
5. Shared build configuration lives in `build-logic` convention plugins.
