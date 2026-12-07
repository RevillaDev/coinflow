# CLAUDE.md — Coinflow

Coinflow is an offline-first Android expense tracker. All data lives on the device (Room). Single-activity app built with Jetpack Compose and Navigation 3.

- Package / namespace: `com.revilla.labs.coinflow`
- minSdk 26 · compileSdk / targetSdk 37
- AGP 9 (built-in Kotlin) · Gradle 9.6 · Kotlin 2.2
- Versions and libraries: `gradle/libs.versions.toml` (version catalog, the only place where versions are declared)
- Project documentation: `docs/` — read `docs/README.md` before starting any task

---

## 1. Non-negotiable rules

1. **Never create commits.** Do not run `git commit`, `git push`, `git commit --amend`, `git rebase`, `git reset`, `git stash`, `git merge` or `git tag`. The developer commits after validating the code. Read-only git commands (`git status`, `git diff`, `git log`, `git branch --list`) are allowed, plus creating and switching to a work branch (section 10).
2. **Always start with TDD.** Follow the workflow in section 4, including its two mandatory stops.
3. **English everywhere in code.** Classes, functions, composables, variables, packages, test names, resource names and file names are written in English and are self-explanatory.
4. **No comments unless necessary.** Code must explain itself through naming and small functions. A comment is allowed only to explain *why* something non-obvious is done (a workaround, a platform bug, a business rule). Never leave commented-out code or `TODO`s without a linked issue.
5. **Every screen has light and dark previews** (section 7).
6. **Keep `docs/` up to date.** Every change gets a change record in `docs/changes/`; architectural decisions get an ADR in `docs/adr/` (section 9).
7. **Do not add dependencies on your own.** If a task needs a library that is not in `libs.versions.toml`, stop and propose it to the developer (name, purpose, version) before adding it.
8. **Every change lives in its own branch.** Never work directly on `main` or `release/x.x`. Use `feature/`, `bugfix/` or `hotfix/` branches as described in section 10.
9. **Never pass a ViewModel to a composable.** A composable receives only the state (`uiState`) and the callback that sends actions to the ViewModel (`onAction`). The ViewModel is resolved and wired only inside the navigation entry (section 2, "ViewModel boundary").

---

## 2. Architecture

MVVM + Clean Architecture with Unidirectional Data Flow. Full description: `docs/architecture.md`.

```
UI layer        Nav entry → Screen (stateless)  ⇄  ViewModel
                        │ Action ↓        ↑ UiState (LiveData) / Event (one-off)
Domain layer    UseCase  →  Repository interface  ·  domain models
                                   │
Data layer      Repository implementation  →  Room DAO  (Single Source of Truth)
```

Dependency rule: dependencies always point inward. Domain is pure Kotlin and knows nothing about Android, Room or Compose.

### Single Source of Truth (SSOT) and state hoisting

Everything starts at the root composable `CoinflowApp` (`:app`), and the root of all state is the **navigation back stack**. State flows down as parameters; events flow up as lambdas to the owner of that state. Only the owner mutates it.

```
CoinflowApp  (owns: backStack, isQuickActionsMenuExpanded)
 ├─ LiquidBottomBar(selectedTab = derived from backStack, onTabSelected ↑, onQuickActionSelected ↑)
 └─ NavDisplay(backStack)
     └─ NavEntry(key)  →  ViewModel scoped to the entry (owns the screen UiState)
         └─ <Screen>Screen(uiState, onAction)  →  child composables (values ↓, callbacks ↑)
```

- **Navigation is the origin.** The back stack is created once in `CoinflowApp` with `rememberNavBackStack(HomeKey)`. The current screen, the selected bottom-bar tab and the bottom-bar visibility are **derived** from it, never stored in a second variable.
- **App-level UI state** (the back stack, whether the liquid quick-action menu is expanded) lives in `CoinflowApp` and is passed down. No feature keeps its own copy.
- **Screen state** is owned by the ViewModel of the navigation entry. The ViewModel is born when its key enters the back stack and is cleared when the key leaves it.
- **Composables never receive a ViewModel.** `<Screen>Screen` and its children receive values and callbacks only; they never read a ViewModel, the Navigator or a repository. Purely visual state (scroll, focus, animation progress) may stay local with `remember`.
- **Events go up, never sideways.** A screen asks to navigate by calling a callback; the callback reaches the `Navigator`, which wraps the back stack created at the root.
- **Persisted data** comes from Room through repositories (`Flow` → `asLiveData()`); ViewModels never keep their own copies of stored data.

### State, actions and events

Each screen defines three types next to its ViewModel:

| Type | Shape | Direction | Transport |
|---|---|---|---|
| `<Screen>UiState` | immutable `data class` | ViewModel → UI | `LiveData<<Screen>UiState>` |
| `<Screen>Action` | `sealed interface` | UI → ViewModel | single `fun onAction(action: <Screen>Action)` |
| `<Screen>Event` | `sealed interface` | ViewModel → UI, one-off (navigation, snackbar, haptics) | `Channel` exposed as `Flow<<Screen>Event>` |

```kotlin
@HiltViewModel
class AddExpenseViewModel @Inject constructor(
    private val saveExpense: SaveExpenseUseCase,
) : ViewModel() {

    private val _uiState = MutableLiveData(AddExpenseUiState())
    val uiState: LiveData<AddExpenseUiState> = _uiState

    private val _events = Channel<AddExpenseEvent>(Channel.BUFFERED)
    val events: Flow<AddExpenseEvent> = _events.receiveAsFlow()

    fun onAction(action: AddExpenseAction) {
        when (action) {
            is AddExpenseAction.AmountChanged -> updateAmount(action.amount)
            AddExpenseAction.SaveClicked -> save()
        }
    }
}
```

- State derived from repositories uses `flow.asLiveData()` (or `map`/`combine` before `asLiveData()`), never manual copies.
- The ViewModel never references the `Navigator`, `NavKey`s of other features or Android `Context`. It emits navigation **events**; the navigation entry translates them into `Navigator` calls.
- Business logic lives in use cases, not in ViewModels or composables.

### Action, Event or UiState?

Direction decides: an **Action** goes UI → ViewModel (what the user did); an **Event** goes ViewModel → UI once (what the UI must do as a consequence); **UiState** is what the UI shows until something changes.

| Question | Answer |
|---|---|
| Did the user do something (tap, type, select, dismiss)? | `Action`, always. It is the only way the screen talks to the ViewModel. |
| Must the UI stay like this until something changes (a dialog open, a field error, a loading flag, selected values)? | `UiState` |
| Must it happen once and be forgotten (navigate, transient error message, haptic)? | `Event` |

Rules:
- **Saving a form:** the tap is an Action (`SaveClicked`). The ViewModel sets `isSaving = true` in `UiState`, runs the use case and then emits an Event: `NavigateBack` on success, `ShowError(messageRes)` on an unexpected failure. Field validation errors (`amountError`) are `UiState`, not Events, because they must stay visible.
- **Navigating to another screen:** the tap is an Action (`AddBudgetClicked`); the ViewModel emits a navigation Event (`NavigateToAddBudget`); the `entry<Key> { }` block calls the `Navigator`. This applies even when no logic is involved, so there is a single exit path and it is testable on the JVM.
- **Dialogs, pickers and bottom sheets** are `UiState` flags (`isMonthPickerVisible`) driven by Actions (`MonthSelectorClicked`, `MonthPickerDismissed`), so they survive configuration changes.
- **No `Load`/`Refresh` Actions for data.** Screen data comes from repository flows combined in the ViewModel and exposed with `asLiveData()`; Room updates every screen automatically.
- **Bottom-bar tabs and the liquid quick-action menu** are not screen Actions: they belong to `CoinflowApp`, which owns the back stack. A screen that navigates to a top-level destination emits an Event, and its entry calls `navigator.navigateToTopLevel(key)`.
- Name Actions after what the user did (`SaveClicked`, `TransactionClicked(id)`), and Events after what must happen (`NavigateBack`, `NavigateToEditExpense(id)`).

Reference example (Home) and full flows: `docs/architecture.md#action-event-or-uistate`.

### ViewModel boundary

The ViewModel never leaves its navigation entry. The `entry<Key> { }` block in the feature's entry builder is the only place that:

1. resolves the ViewModel with `hiltViewModel()`,
2. observes `uiState` with `observeAsState(initialState)`,
3. collects one-off `events` with `ObserveEvents` (`:core:ui`) and turns them into `Navigator` calls,
4. calls the stateless screen with **only** `uiState` and `onAction = viewModel::onAction`.

```kotlin
entry<AddExpenseKey> {
    val viewModel = hiltViewModel<AddExpenseViewModel>()
    val uiState by viewModel.uiState.observeAsState(AddExpenseUiState())
    ObserveEvents(viewModel.events) { event ->
        when (event) {
            AddExpenseEvent.NavigateBack -> navigator.goBack()
        }
    }
    AddExpenseScreen(uiState = uiState, onAction = viewModel::onAction)
}
```

Forbidden:
- A composable parameter of a ViewModel type, including defaults such as `viewModel: AddExpenseViewModel = hiltViewModel()`.
- Calling `hiltViewModel()` / `viewModel()` anywhere except an `entry<Key> { }` block.
- Passing `LiveData`, `Flow` or any other ViewModel property to a composable; pass the observed value instead.
- Changing state inside a composable. Every action is sent through `onAction` and handled in `ViewModel.onAction`, the only place where screen state changes.

### Money and dates

- Amounts are stored as `Long` minor units (cents of PEN, `S/`). Never use `Float`/`Double` for money.
- Dates use `java.time` (`LocalDate`, `Instant`); Room stores them as epoch values through `TypeConverter`s.

---

## 3. Modules

One Gradle module per feature, split into `api` and `impl` (Navigation 3 modularization guidance). Full map and dependency rules: `docs/architecture.md#modules`.

```
:app                         MainActivity, NavDisplay, Hilt application, aggregates every :impl
build-logic/                 included build with convention plugins (android library, compose, hilt, room, feature)
:core:model                  pure Kotlin domain models
:core:domain                 repository interfaces and shared use cases (pure Kotlin)
:core:data                   repository implementations, mappers, Hilt bindings
:core:database               Room database, entities, DAOs, converters, migrations
:core:designsystem           CoinflowTheme, colors, typography, shared components (liquid bottom bar, segmented control)
:core:ui                     shared composables and preview helpers
:core:navigation             Navigator (wraps the root back stack), EntryBuilder type, currentTopLevelKey helper
:core:testing                fakes, test rules, test data builders
:feature:<name>:api          NavKeys only (@Serializable data objects / classes)
:feature:<name>:impl         Screen, ViewModel, UiState/Action/Event, use cases, entry builder (ViewModel ↔ Screen wiring), DI module
```

Planned features (see `docs/design/screens.md`): `home`, `expense` (add/edit expense), `transactions`, `statistics`, `budgets`.

Dependency rules:
- `:feature:x:impl` may depend on `:feature:y:api`, never on `:feature:y:impl`.
- `:feature:*:api` depends only on `navigation3-runtime` and `kotlinx-serialization`.
- `:core:model` and `:core:domain` are pure Kotlin (JVM) modules.
- Only `:app` depends on every `:impl` module.
- Module build files apply convention plugins from `build-logic` (`coinflow.android.application`, `coinflow.android.library`, `coinflow.android.compose`, `coinflow.hilt`, `coinflow.android.room`, `coinflow.jvm.library`, `coinflow.feature.api`, `coinflow.android.feature`); never duplicate Android configuration across modules. See `docs/build-logic.md`.
- Every new module includes its own `.gitignore` containing `/build`.

Package naming: `com.revilla.labs.coinflow.<core|feature>.<name>`, for example `com.revilla.labs.coinflow.feature.budgets`.

---

## 4. TDD workflow (mandatory)

Every behaviour change starts with a test. Details and examples: `docs/testing.md`.

1. **Red.** Write the failing tests for the behaviour (ViewModel, use case, repository, DAO or UI test). Run them and confirm they fail for the expected reason (an assertion, not a compilation error: add minimal stubs if needed so the test compiles).
2. **STOP — red checkpoint.** Do not write production code yet. Report the failing tests, show the test run output and suggest a commit message, for example `test(budgets): add failing tests for budget overrun status`. Wait for the developer to review and commit.
3. **Green.** Write the minimum production code to make the tests pass. Run the full test suite of the affected modules.
4. **Refactor.** Clean up production and test code while keeping all tests green.
5. **STOP — green checkpoint.** Report that all tests pass, summarize the implementation and suggest a commit message, for example `feat(budgets): show overrun status per category`. Wait for the developer to commit.

Never skip the red checkpoint, and never weaken or delete a test to make it pass.

---

## 5. Clean Code and SOLID

- Small functions that do one thing; small classes with a single reason to change.
- Names reveal intent: `calculateRemainingBudget`, not `calc`; `isOverBudget`, not `flag`. No abbreviations except well-known ones (`id`, `url`, `ui`).
- Prefer immutability (`val`, immutable collections, `data class` copies).
- Depend on abstractions: repositories are interfaces in `:core:domain`, implementations in `:core:data`, bound with Hilt `@Binds`.
- Open for extension, closed for modification: new categories, payment methods or screens must not require editing unrelated code.
- Interfaces are small and focused (Interface Segregation).
- No magic numbers or strings: use named constants, design tokens and string resources.
- Avoid nullable types when a sensible default or sealed type expresses the state better.
- Apply SOLID when it adds clarity; do not add abstractions without a second use or a test seam that needs them.

---

## 6. Navigation 3

Full guide: `docs/navigation.md`.

- Each destination is a `NavKey` declared in its feature `:api` module:
  ```kotlin
  @Serializable data object BudgetsKey : NavKey
  @Serializable data class EditExpenseKey(val expenseId: Long) : NavKey
  ```
- `:core:navigation` defines the entry builder type and the `Navigator`, a plain class that wraps the back stack owned by `CoinflowApp`:
  ```kotlin
  typealias EntryBuilder = EntryProviderScope<NavKey>.(Navigator) -> Unit
  ```
- Each feature exposes its entries as an extension of `EntryProviderScope<NavKey>` in its `:impl` module and contributes it to Hilt with `@IntoSet`:
  ```kotlin
  fun EntryProviderScope<NavKey>.budgetsEntry(navigator: Navigator) {
      entry<BudgetsKey> {
          val viewModel = hiltViewModel<BudgetsViewModel>()
          val uiState by viewModel.uiState.observeAsState(BudgetsUiState())
          ObserveEvents(viewModel.events) { event ->
              when (event) {
                  BudgetsEvent.NavigateToAddBudget -> navigator.navigate(AddBudgetKey)
              }
          }
          BudgetsScreen(uiState = uiState, onAction = viewModel::onAction)
      }
  }

  @Module
  @InstallIn(SingletonComponent::class)
  object BudgetsNavigationModule {
      @IntoSet
      @Provides
      fun provideBudgetsEntryBuilder(): EntryBuilder = { navigator -> budgetsEntry(navigator) }
  }
  ```
- `MainActivity` injects `Set<@JvmSuppressWildcards EntryBuilder>` and passes it to `CoinflowApp`, which creates the back stack and the `Navigator` and builds `NavDisplay` with `entryProvider { entryBuilders.forEach { builder -> builder(navigator) } }`.
- `NavDisplay` uses `rememberSaveableStateHolderNavEntryDecorator()` and `rememberViewModelStoreNavEntryDecorator()` so every entry has its own saved state and ViewModel scope.
- ViewModels are obtained **only** inside the `entry<Key> { }` block with `hiltViewModel()` (`androidx.hilt.lifecycle.viewmodel.compose`) and never passed to composables. ViewModels that need the key's arguments use assisted injection with `hiltViewModel<VM, VM.Factory>(creationCallback = { factory -> factory.create(key) })`.

---

## 7. Compose UI

- Every screen is a stateless `<Screen>Screen(uiState: <Screen>UiState, onAction: (<Screen>Action) -> Unit, modifier: Modifier = Modifier)`. It is wired to its ViewModel only in the navigation entry (section 2, "ViewModel boundary"). Previews and UI tests render this same composable.
- Child composables receive only the part of the state they show and narrow callbacks (`onCategorySelected: (Category) -> Unit`), never the whole `onAction` when a narrower callback is enough.
- **Previews:** every `<Screen>Screen` has a private preview annotated with `@PreviewLightDark`, wrapped in `CoinflowTheme`, using realistic sample state. Add extra previews for empty, loading and error states when they exist.
- Use only design tokens from `:core:designsystem` (`CoinflowTheme.colors`, typography, spacing); never hard-code colors or sizes in features. See `docs/design/design-system.md`.
- Every composable that emits UI takes `modifier: Modifier = Modifier` as its first optional parameter.
- **One composable per file.** Each `@Composable` function lives in its own `.kt` file named after it (`AmountCard.kt` holds `AmountCard`). The file may also hold that composable's own `@PreviewLightDark` previews and private non-composable constants or helpers used only by it; nothing else. A screen's child composables go in a `component/` package next to the screen with `internal` visibility, and values shared by several of them go in a non-composable file (`<Screen>Dimensions.kt`).
- User-facing text lives in string resources, never hard-coded. Icon-only buttons need a `contentDescription`.
- Text contrast must meet WCAG AA (4.5:1) in both themes; touch targets are at least 48 dp.
- Animations follow the specs in `docs/design/design-system.md` (spring-based selection indicators, liquid quick-action menu).

---

## 8. Testing

- JVM unit tests (`src/test`): ViewModels, use cases, repositories, mappers. JUnit 4, `kotlinx-coroutines-test` with a `MainDispatcherRule`, `InstantTaskExecutorRule` for `LiveData`.
- Prefer hand-written fakes from `:core:testing` over mocking libraries.
- Room DAOs: instrumented tests with an in-memory database (`src/androidTest`).
- Compose: UI tests on the stateless `<Screen>Screen` with `createComposeRule()`.
- Test names describe behaviour. JVM tests use backtick sentences (`` `saving a valid expense emits navigate back event` ``); instrumented tests use camelCase (`savingValidExpense_emitsNavigateBackEvent`).
- Structure every test as given / when / then using blank lines, not comments.

Commands:

```bash
./gradlew test                                   # all JVM unit tests
./gradlew :feature:budgets:impl:testDebugUnitTest # one module
./gradlew connectedDebugAndroidTest              # instrumented tests (device/emulator required)
./gradlew lint
./gradlew assembleDebug
```

---

## 9. Documentation (`docs/`)

| Path | Content |
|---|---|
| `docs/README.md` | Index of all documentation |
| `docs/architecture.md` | Layers, SSOT, state/events, module map and dependency rules |
| `docs/navigation.md` | Navigation 3 setup, keys, entry builders, Navigator |
| `docs/testing.md` | TDD workflow, test types, conventions |
| `docs/dependencies.md` | Libraries in use and why |
| `docs/build-logic.md` | Convention plugins and which module uses each |
| `docs/design/design-system.md` | Colors (light/dark tokens), typography, components, motion |
| `docs/design/screens.md` | Screen inventory and link to the design canvas |
| `docs/adr/` | Architecture Decision Records (`NNNN-title.md`, template in `0000-template.md`) |
| `docs/changes/` | One record per change (`YYYY-MM-DD-short-title.md`, template in `TEMPLATE.md`) |
| `docs/git-workflow.md` | Branching model, branch naming and merge flow |
| `docs/roadmap.md` | Phases and branches up to 1.0; update an item's status when its branch starts and when it is merged |

Before starting a task: read the relevant docs, create the work branch (section 10) and create the change record. When a task changes architecture, dependencies or design tokens, update the matching document and add an ADR if a decision was made.

---

## 10. Git branching

Every change is developed in its own branch. There is no `develop` branch. Full guide: `docs/git-workflow.md`.

| Branch | Created from | Used for | Merged into (by the developer) |
|---|---|---|---|
| `main` | — | Integration of finished work | — |
| `feature/<short-name>` | `main` | New features and improvements | `main` |
| `release/x.x` | `main` | Preparing and publishing version x.x | its fixes are merged back into `main` |
| `bugfix/<short-name>` | `release/x.x` | Bugs found while stabilizing release x.x | `release/x.x` |
| `hotfix/<short-name>` | `release/x.x` | Urgent fixes to an already published release x.x | `release/x.x` |

Rules:
- `feature/` and `release/` branches always start from `main`.
- `bugfix/` and `hotfix/` branches always start from a `release/x.x` branch, so they only exist when that release branch exists. Without a release branch, every change (fixes included) goes in a `feature/` branch.
- Branch names are lowercase English kebab-case and describe the change: `feature/add-expense-screen`, `bugfix/budget-overrun-percentage`, `hotfix/crash-on-empty-amount`.
- One branch per change record in `docs/changes/`; write the branch name in the record.
- Before starting a task, check the current branch with `git branch --show-current`. If it is `main` or `release/x.x`, create the work branch from the correct base with `git switch -c <type>/<short-name>` and say which branch was created. If the base is unclear (for example, whether a fix belongs to a release and which one), or the working tree has uncommitted changes, ask the developer before switching.
- Never create `release/` branches, merge, rebase, push, delete branches or open pull requests. The developer does all of that after review.
