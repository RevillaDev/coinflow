# 0004. Hilt for dependency injection

- Status: Accepted
- Date: 2026-12-04

## Context

Modules need to provide repositories, use cases, the database and navigation entry builders without manual wiring.

## Decision

Use Hilt (Dagger 2.59+, required for AGP 9) with KSP. ViewModels are `@HiltViewModel` and obtained in Navigation 3 entries with `hiltViewModel()` from `androidx.hilt:hilt-lifecycle-viewmodel-compose`. ViewModels that need navigation arguments use assisted injection (`@AssistedInject` + `@AssistedFactory`, `creationCallback`).

## Consequences

- Repository interfaces are bound with `@Binds` in `:core:data`.
- Entry builders are collected with multibindings (`@IntoSet`).
- Tests use fakes directly in JVM tests and `hilt-android-testing` in instrumented tests.

## Alternatives considered

- Koin — runtime resolution, weaker compile-time guarantees.
- Manual DI — too much boilerplate across feature modules.
