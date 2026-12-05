# Core navigation

- Date: 2026-12-04
- Status: Done
- Branch: `feature/core-navigation`
- Modules: `:core:navigation`
- Related ADRs: 0003, 0010

## Goal

A tested `Navigator` that is the only way to change the root back stack, the `EntryBuilder` type used by every feature, and a helper that derives the selected bottom-bar tab from the back stack.

## Scope

- In scope: `Navigator(backStack: MutableList<NavKey>, startKey)` with `navigate`, `navigateToTopLevel`, `goBack`; `EntryBuilder` typealias; `List<NavKey>.currentTopLevelKey(topLevelKeys)`.
- Out of scope: `TopLevelDestination` (moves to `:app`, because it references feature keys and `:core:navigation` must not depend on features), `CoinflowApp` (phase 3).

## Design notes

- The Navigator receives `MutableList<NavKey>`: `NavBackStack` from `rememberNavBackStack` implements it, and tests use a plain list.
- Top-level navigation keeps the start destination at the bottom, so system back from any tab returns to Home before leaving the app.

## Tests first (red)

- [x] `NavigatorTest` — push, no duplicate on top, back removes top, back keeps start destination, top-level keeps only start below, top-level to start leaves only start
- [x] `TopLevelSelectionTest` — start alone, closest top-level below a detail screen, none in the back stack

Expected red result: 7 of 9 tests fail. Each test builds its back stack directly, so it only depends on the method under test. Two tests pass with the empty stubs by nature: `going back on the start destination keeps it` (a guard that the back stack must not change) and `there is no selected top-level key when the back stack has none` (`null` is the expected answer).

Suggested commit: `test(core-navigation): add failing tests for navigator and top-level selection`

## Implementation (green)

- `navigate` adds the key unless it is already on top.
- `navigateToTopLevel` rebuilds the back stack as `[startKey]` or `[startKey, key]`.
- `goBack` removes the top key only while more than one key remains.
- `currentTopLevelKey` returns the last top-level key in the back stack.

Suggested commit: `feat(core-navigation): add navigator and top-level selection`

## Docs updated

- [x] navigation (Navigator signature, TopLevelDestination in `:app`), architecture, CLAUDE.md, roadmap
