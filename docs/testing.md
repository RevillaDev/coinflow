# Testing

Every behaviour change is test-driven. Decision: [ADR-0007](adr/0007-tdd-with-developer-commits.md).

## TDD cycle with checkpoints

| Step | Who | Output |
|---|---|---|
| 1. Red | Claude | Failing tests that compile and fail on an assertion |
| 2. Red checkpoint | Developer | Reviews tests and commits, e.g. `test(expense): add failing tests for amount validation` |
| 3. Green | Claude | Minimum production code; full module test suite passing |
| 4. Refactor | Claude | Cleaner code, tests still green |
| 5. Green checkpoint | Developer | Reviews and commits, e.g. `feat(expense): validate amount before saving` |

Claude never runs `git commit`. At each checkpoint it stops, shows the test output and proposes the commit message.

## What to test where

| Target | Source set | Tools |
|---|---|---|
| ViewModel (state, actions, events) | `src/test` | JUnit 4, `kotlinx-coroutines-test`, `MainDispatcherRule`, `InstantTaskExecutorRule`, fakes |
| Use cases | `src/test` | JUnit 4, fakes |
| Repository implementations, mappers | `src/test` | JUnit 4, fake DAOs |
| Room DAOs, migrations | `src/androidTest` | In-memory Room database, `room-testing` |
| Stateless screens | `src/androidTest` | `createComposeRule()`, semantics matchers |
| Navigation wiring | `src/androidTest` in `:app` | Hilt testing, Compose test rule |

## Conventions

- Test the public contract: `onAction` in, `uiState` / `events` out. Never test private functions.
- Fakes live in `:core:testing` (`FakeExpenseRepository`, `FakeBudgetRepository`), keep state in memory with `MutableStateFlow`, compute totals from the stored data, order like the DAOs and expose `savedExpenses` / `savedBudgets` for assertions.
- Test data builders from `:core:testing` (`anExpense(amount = 3_590)`, `aBudget(limit = 150_000)`) keep tests short and intention-revealing; amounts are minor units and dates default to `TestCalendar.today` / `TestCalendar.currentMonth`.
- `MainDispatcherRule` replaces `Dispatchers.Main` with an `UnconfinedTestDispatcher`; pass a `StandardTestDispatcher` when a test must control timing.
- A test only needs `testImplementation(project(":core:testing"))`: it brings JUnit, `kotlinx-coroutines-test` and `:core:model`. Feature modules get it from `coinflow.android.feature`.
- A ViewModel that builds its state with `asLiveData()` touches `Dispatchers.Main` when it is created, so create it in `@Before` (after `MainDispatcherRule` has replaced `Dispatchers.Main`), never in a field initializer, and observe `uiState` with `observeForever` while the test runs.
- One behaviour per test. Given / when / then separated by blank lines, no comments.
- To test motion under "Remove animations", create the rule with `createComposeRule(effectContext = object : MotionDurationScale { override val scaleFactor = 0f })`. Then set `mainClock.autoAdvance = false`, change the state and advance the clock by a short time. `LiquidBottomBarWithoutAnimationsTest` is the example.
- JVM test names are backtick sentences; instrumented test names are camelCase.

```kotlin
class AddExpenseViewModelTest {

    @get:Rule val instantTaskExecutorRule = InstantTaskExecutorRule()
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val expenseRepository = FakeExpenseRepository()
    private val viewModel = AddExpenseViewModel(SaveExpenseUseCase(expenseRepository))

    @Test
    fun `save is disabled while the amount is empty`() {
        viewModel.onAction(AddExpenseAction.CategorySelected(Category.FOOD))

        assertFalse(viewModel.uiState.value!!.isSaveEnabled)
    }

    @Test
    fun `saving a valid expense stores it and emits navigate back`() = runTest {
        viewModel.onAction(AddExpenseAction.AmountChanged("35.90"))
        viewModel.onAction(AddExpenseAction.CategorySelected(Category.FOOD))

        viewModel.onAction(AddExpenseAction.SaveClicked)

        assertEquals(3590L, expenseRepository.savedExpenses.single().amount.minorUnits)
        assertEquals(AddExpenseEvent.NavigateBack, viewModel.events.first())
    }
}
```

## Testing Actions, Events and UiState

Each Action gets at least one test that checks its outcome where it belongs:

```kotlin
@Test
fun `tapping see all transactions emits navigate to transactions`() = runTest {
    viewModel.onAction(HomeAction.SeeAllTransactionsClicked)

    assertEquals(HomeEvent.NavigateToTransactions, viewModel.events.first())
}

@Test
fun `tapping the month selector opens the month picker`() {
    viewModel.onAction(HomeAction.MonthSelectorClicked)

    assertTrue(viewModel.uiState.value!!.isMonthPickerVisible)
}
```

## Commands

```bash
./gradlew test
./gradlew :feature:expense:impl:testDebugUnitTest
./gradlew connectedDebugAndroidTest
./gradlew :feature:budgets:impl:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.revilla.labs.coinflow.feature.budgets.impl.budgets.BudgetsScreenTest
```

The `class` argument runs one test class. It applies to every module in the command, so give each module its own command.

Instrumented tests need a responsive emulator. Use a stable system image, hardware graphics and the three animation scales off in Developer options. Otherwise each test waits seconds for the activity to stop.
