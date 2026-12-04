# 0003. Navigation 3 with modularized entry builders

- Status: Accepted
- Date: 2026-12-04

## Context

Navigation must work across feature modules, keep a ViewModel per destination and integrate with Hilt.

## Decision

- Use Navigation 3 (`navigation3-runtime`, `navigation3-ui`).
- Destinations are `@Serializable` `NavKey`s in feature `:api` modules.
- Each `:impl` module exposes entry builders as extension functions of `EntryProviderScope<NavKey>` and contributes them to a Hilt `Set<EntryBuilder>` with `@IntoSet`, where `EntryBuilder = EntryProviderScope<NavKey>.(Navigator) -> Unit`.
- The back stack is created in the root composable `CoinflowApp` with `rememberNavBackStack` ([ADR-0010](0010-ssot-root-composable-navigation.md)). A plain `Navigator` class in `:core:navigation` wraps it and is passed to every entry builder.
- `NavDisplay` uses `rememberSaveableStateHolderNavEntryDecorator()` and `rememberViewModelStoreNavEntryDecorator()`.

## Consequences

- Adding a feature does not require editing `:app` navigation code.
- ViewModels are scoped to their entry and obtained with `hiltViewModel()`.
- The back stack survives configuration changes and process death because `rememberNavBackStack` saves the `@Serializable` keys.

## Alternatives considered

- Navigation Compose 2.x with a NavHost graph — string/route-based, less control over the back stack.
- A Hilt-scoped `Navigator` owning its own back stack — moves the source of truth out of the composition and loses process-death restoration.
