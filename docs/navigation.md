# Navigation

Coinflow uses **Navigation 3** with modularized navigation code. The back stack is created in the root composable and is the origin of all UI state ([ADR-0010](adr/0010-ssot-root-composable-navigation.md)). Keys live in `:feature:<name>:api`, entries in `:feature:<name>:impl` as extension functions of `EntryProviderScope<NavKey>`, collected in `:app` through Hilt multibindings. Decision: [ADR-0003](adr/0003-navigation-3-modularized.md).

## Keys (`:feature:<name>:api`)

```kotlin
@Serializable
data object HomeKey : NavKey

@Serializable
data object AddExpenseKey : NavKey

@Serializable
data class EditExpenseKey(val expenseId: Long) : NavKey
```

Keys are `@Serializable` so the back stack can be saved. They carry only identifiers, never full objects.

## Navigator and entry builder type (`:core:navigation`)

The back stack is created in the root composable (`CoinflowApp`); the `Navigator` is a plain class that wraps it, so every navigation request ends up mutating that single source of truth.

```kotlin
typealias EntryBuilder = EntryProviderScope<NavKey>.(Navigator) -> Unit

class Navigator(
    private val backStack: MutableList<NavKey>,
    private val startKey: NavKey,
) {

    fun navigate(key: NavKey) {
        if (backStack.lastOrNull() != key) backStack.add(key)
    }

    fun navigateToTopLevel(key: NavKey) {
        backStack.clear()
        backStack.add(startKey)
        if (key != startKey) backStack.add(key)
    }

    fun goBack() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }
}
```

- `NavBackStack` (from `rememberNavBackStack`) implements `MutableList<NavKey>`; tests use a plain `mutableListOf`.
- Top-level navigation keeps the start destination at the bottom: system back from any tab returns to Home before leaving the app.
- `List<NavKey>.currentTopLevelKey(topLevelKeys)` returns the closest top-level key from the top of the back stack; the bottom bar uses it to know which tab is selected.
- `TopLevelDestination` (Home, Transactions, Statistics, Budgets with their keys and icons) lives in `:app`, because it references feature keys and `:core:navigation` must not depend on features.

## Entry builders (`:feature:<name>:impl`)

```kotlin
fun EntryProviderScope<NavKey>.expenseEntries(navigator: Navigator) {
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
    entry<EditExpenseKey> { key ->
        val viewModel = hiltViewModel<EditExpenseViewModel, EditExpenseViewModel.Factory>(
            creationCallback = { factory -> factory.create(key.expenseId) },
        )
        val uiState by viewModel.uiState.observeAsState(EditExpenseUiState())
        ObserveEvents(viewModel.events) { event ->
            when (event) {
                EditExpenseEvent.NavigateBack -> navigator.goBack()
            }
        }
        EditExpenseScreen(uiState = uiState, onAction = viewModel::onAction)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object ExpenseNavigationModule {

    @IntoSet
    @Provides
    fun provideExpenseEntryBuilder(): EntryBuilder = { navigator -> expenseEntries(navigator) }
}
```

## Root composable (`:app`)

`MainActivity` only injects the entry builders and calls `CoinflowApp`. The root composable owns the back stack and derives everything else from it.

```kotlin
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var entryBuilders: Set<@JvmSuppressWildcards EntryBuilder>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CoinflowTheme {
                CoinflowApp(entryBuilders = entryBuilders)
            }
        }
    }
}

@Composable
fun CoinflowApp(entryBuilders: Set<EntryBuilder>, modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(HomeKey)
    val navigator = remember(backStack) { Navigator(backStack, startKey = HomeKey) }
    val selectedTab = TopLevelDestination.from(backStack.currentTopLevelKey(TopLevelDestination.keys))
    val isOnTab = backStack.lastOrNull() in TopLevelDestination.keys
    var isQuickActionsMenuExpanded by rememberSaveable { mutableStateOf(false) }

    val closeMenuOrGoBack: () -> Unit = {
        if (isQuickActionsMenuExpanded) {
            isQuickActionsMenuExpanded = false
        } else {
            navigator.goBack()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        NavDisplay(
            backStack = backStack,
            onBack = closeMenuOrGoBack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entryBuilders.forEach { builder -> builder(navigator) }
            },
        )
        if (isOnTab) {
            LiquidBottomBar(
                tabs = TopLevelDestination.entries.map { destination ->
                    BottomBarItem(destination, stringResource(destination.labelRes), destination.icon)
                },
                selectedTab = selectedTab,
                onTabSelected = { destination -> navigator.navigateToTopLevel(destination.key) },
                quickActions = QuickAction.entries.map { action ->
                    BottomBarItem(action, stringResource(action.labelRes), action.icon)
                },
                isMenuExpanded = isQuickActionsMenuExpanded,
                onMenuToggle = { isQuickActionsMenuExpanded = !isQuickActionsMenuExpanded },
                onQuickActionSelected = { action ->
                    isQuickActionsMenuExpanded = false
                    navigator.navigate(action.key)
                },
                expandMenuLabel = stringResource(R.string.quick_actions_expand),
                collapseMenuLabel = stringResource(R.string.quick_actions_collapse),
            )
        }
    }
    BackHandler(enabled = isQuickActionsMenuExpanded) {
        isQuickActionsMenuExpanded = false
    }
}
```

`selectedTab` is derived from the back stack (`currentTopLevelKey` finds the closest tab key; `TopLevelDestination.from` maps it to the tab, or `null`), so the bottom bar can never disagree with the screen on display.

## Rules

- The back stack created in `CoinflowApp` is the single source of truth for navigation; nothing else stores the current screen or tab.
- ViewModels never touch the Navigator. They emit navigation events; the `entry<Key> { }` block collects them and calls the Navigator.
- The `entry<Key> { }` block is the only place that resolves a ViewModel; screens receive only `uiState` and `onAction`.
- A feature navigates to another feature only through that feature's `:api` key.
- Top-level destinations (Home, Transactions, Statistics, Budgets) use `navigateToTopLevel`; the quick actions of the liquid menu use `navigate`.
- Each entry gets its own `ViewModelStore` through `rememberViewModelStoreNavEntryDecorator()`; the ViewModel is cleared when its entry leaves the back stack.
- Every key has exactly one entry, registered by its feature: Navigation 3 rejects two entries for the same key. During Phase 4 `:app` held placeholder entries for features not built yet; the last one went away with Statistics, together with the placeholder package. A new feature adds its keys to its `:api` module and its entries to its `:impl` module in the same branch.
- The bottom bar is shown only while the top of the back stack is a tab; quick-action screens (New expense, Edit expense, New budget) are full screen.
- System back closes the quick-action menu before it pops the back stack.
