# 0001. MVVM + Clean Architecture

- Status: Accepted
- Date: 2026-12-04

## Context

Coinflow needs a structure that is easy to test first (TDD), keeps business rules out of the UI and scales across several feature modules.

## Decision

Use MVVM in the UI layer and Clean Architecture layering: UI (Compose + ViewModel) → Domain (use cases, repository interfaces, models) ← Data (repository implementations, Room). Data flows one way: actions up, state down.

## Consequences

- ViewModels and use cases are tested on the JVM with fakes.
- The domain layer is pure Kotlin and reusable.
- More types per feature (UiState, Action, Event, use cases); accepted in exchange for clarity and testability.

## Alternatives considered

- MVI with a reducer library — more ceremony than the app needs.
- ViewModel calling DAOs directly — mixes layers and makes testing harder.
