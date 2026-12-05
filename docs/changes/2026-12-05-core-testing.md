# Core testing

- Date: 2026-12-05
- Status: Done
- Branch: `feature/core-testing`
- Modules: `:core:testing`
- Related ADRs: 0007

## Goal

Shared test utilities so ViewModel, use case and repository tests stay short: a rule that replaces `Dispatchers.Main`, and test data builders for expenses and budgets.

## Scope

- In scope: `:core:testing` (`coinflow.jvm.library`) with `MainDispatcherRule`, `TestCalendar`, `anExpense()` and `aBudget()`. The module exposes `:core:model`, JUnit and `kotlinx-coroutines-test` as `api`, so a test only needs `testImplementation(project(":core:testing"))`.
- Out of scope: fake repositories (they need the `:core:domain` interfaces, item 2.2). `InstantTaskExecutorRule` stays in `androidx.arch.core:core-testing`, which the feature convention plugin already adds; it is an Android library, so this JVM module can't expose it.

## Tests first (red)

- [x] `MainDispatcherRuleTest` — a coroutine launched on `Dispatchers.Main` runs right away on the test dispatcher
- [x] `ExpenseBuildersTest` — every given value is kept; defaults are a S/ 35.90 food expense paid in cash on `TestCalendar.today`
- [x] `BudgetBuildersTest` — every given value is kept; defaults are an overall S/ 1,500.00 budget for `TestCalendar.currentMonth`; default expenses fall inside the default budget month

The builders' stubs ignore their parameters and return fixed values, and the rule's stub never replaces `Dispatchers.Main`. Expected red: 6 tests. The 5 builder tests fail on `assertEquals`; the rule test fails with `IllegalStateException: Module with the Main dispatcher is missing`, which is exactly the problem the rule solves.

Suggested commit: `test(core-testing): add failing tests for main dispatcher rule and test data builders`

## Implementation (green)

- `MainDispatcherRule` sets `Dispatchers.Main` to its test dispatcher before each test and resets it after. The default `UnconfinedTestDispatcher` runs `viewModelScope` work right away; pass a `StandardTestDispatcher` to control timing with `testDispatcher.scheduler`.
- `anExpense()` and `aBudget()` pass every parameter through; amounts are given in minor units (`anExpense(amount = 3_590)`).
- `TestCalendar` fixes "today" so builders and future fakes agree on the current month.

Suggested commit: `feat(core-testing): add main dispatcher rule and test data builders`

## Docs updated

- [x] roadmap
- [x] testing
