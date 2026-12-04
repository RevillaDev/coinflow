# 0011. Release 1.0 scope decisions

- Status: Accepted
- Date: 2026-12-04

## Context

Four open questions affected the first phases of the roadmap: how to ship the brand fonts, how pure Kotlin use cases are injected, whether recurring expenses are part of 1.0, and whether categories are fixed or user-defined.

## Decision

1. **Fonts:** Space Grotesk and Inter are loaded as downloadable Google Fonts (`androidx.compose.ui:ui-text-google-fonts`, from the Compose BOM) with the system font as fallback.
2. **Injection in `:core:domain`:** use cases use `@Inject constructor` with `javax.inject:javax.inject` (the only Android-free injection dependency allowed in pure Kotlin modules).
3. **Recurring expenses:** out of scope for 1.0. The liquid quick-action menu shows two actions (New expense, Budget); "Recurring expense" is added after 1.0.
4. **Categories:** fixed in 1.0 as a domain enum (Food, Transport, Utilities, Shopping, Health, Leisure), stored by stable string id. Custom categories come after 1.0.

## Consequences

- Downloadable fonts keep the APK smaller but depend on Google Play Services; the fallback keeps the UI usable without them. Requires the font certificates resource in `:core:designsystem`.
- `ui-text-google-fonts` and `javax.inject` are added to the version catalog in the branches that first use them (`feature/core-designsystem`, `feature/core-data`).
- Storing categories by string id keeps the database ready for custom categories later.
- The design canvas shows three quick actions; the 1.0 implementation shows two.

## Alternatives considered

- Bundled `.ttf` files — works offline and needs no dependency, but increases APK size.
- `@Provides` for every use case — no new dependency, but repetitive wiring.
- Recurring expenses and custom categories in 1.0 — delay the first release.
