# 0010. Single Source of Truth at the root composable, born from navigation

- Status: Accepted
- Date: 2026-12-04

## Context

Several parts of the UI depend on the same facts: which screen is visible, which bottom-bar tab is selected, whether the quick-action menu is open. If each part keeps its own copy, they drift apart (for example, a tab highlighted that does not match the screen shown).

## Decision

- The root composable `CoinflowApp` is the top of the state tree. It creates the navigation back stack with `rememberNavBackStack(HomeKey)`; that back stack is the origin of all UI state.
- Everything that can be computed from the back stack (current screen, selected tab, bottom-bar visibility) is derived, never stored.
- App-level UI state (quick-action menu expanded) is hoisted to `CoinflowApp`.
- Screen state is owned by the ViewModel of each navigation entry, created and cleared with its key.
- State flows down as parameters and events flow up as callbacks to the owner; only the owner mutates its state.
- No composable receives a ViewModel. The `entry<Key> { }` block of each navigation entry resolves the ViewModel, observes its `uiState` and `events`, and passes only `uiState` and `onAction` to the stateless screen. Every action is handled in `ViewModel.onAction`.
- A plain `Navigator` wraps the root back stack and is the only way to change it.

## Consequences

- The bottom bar and the visible screen cannot disagree.
- Navigation state survives configuration changes and process death.
- Stateless composables are trivial to preview (light/dark) and to test.
- Callbacks must be threaded from the screen down to its children; accepted as the cost of explicit data flow.

## Alternatives considered

- Hilt-scoped `Navigator` owning the back stack outside the composition — a second source of truth and no process-death restoration.
- Each feature tracking its own selection/visibility state — duplicates state and drifts.
