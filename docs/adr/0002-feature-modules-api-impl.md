# 0002. Gradle module per feature (api/impl)

- Status: Accepted
- Date: 2026-12-04

## Context

Features should build and be tested in isolation, and navigate to each other without depending on each other's implementation.

## Decision

Each feature has `:feature:<name>:api` (NavKeys only) and `:feature:<name>:impl` (UI, ViewModel, use cases, entry builder, DI). Shared code lives in `:core:*` modules. Build configuration is shared through convention plugins in `build-logic/`.

## Consequences

- Faster incremental builds and clear ownership.
- `:impl` modules never depend on other `:impl` modules; cross-feature navigation goes through `:api` keys.
- More Gradle modules to maintain; convention plugins keep their build files minimal.

## Alternatives considered

- Single `:app` module with packages — simpler at first, but no enforced boundaries.
- Layer modules only (`:data`, `:domain`, `:ui`) — features stay coupled.
