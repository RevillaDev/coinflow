# 0006. LiveData for UI state, Channel for one-off events

- Status: Accepted
- Date: 2026-12-04

## Context

Screens need observable state that is lifecycle-aware, plus one-off events (navigation, snackbars) that must be delivered exactly once.

## Decision

- Each ViewModel exposes one immutable `UiState` as `LiveData`, observed in Compose with `observeAsState()` (`compose-runtime-livedata`).
- User interactions arrive through a single `onAction(action: <Screen>Action)`.
- Classification: user input is always an Action; anything the UI must keep showing is UiState (including field errors and open dialogs); anything that must happen once (navigation, transient errors) is an Event. Navigation always goes Action → ViewModel → Event, even without logic. See `docs/architecture.md#action-event-or-uistate`.
- One-off events are sent through `Channel(Channel.BUFFERED)` and exposed as `Flow` with `receiveAsFlow()`, collected lifecycle-aware in the navigation entry with `ObserveEvents`.

## Consequences

- LiveData is lifecycle-aware out of the box and familiar to the team.
- Repository `Flow`s are converted with `asLiveData()`.
- `LiveData.value` is nullable; tests and the navigation entry use non-null initial values (`MutableLiveData(initialState)`, `observeAsState(initial)`).
- Note: current Android guidance favours `StateFlow` for new code. If the project moves to `StateFlow`, record it in a new ADR that supersedes this one.

## Alternatives considered

- `StateFlow` with `collectAsStateWithLifecycle()` — recommended by Google; not chosen by team preference.
- Events as LiveData with an "event wrapper" — error-prone re-delivery handling.
