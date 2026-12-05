# Core design system

- Date: 2026-12-04
- Status: In progress
- Branch: `feature/core-designsystem`
- Modules: `:core:designsystem`
- Related ADRs: 0008, 0011

## Goal

`CoinflowTheme` with the "Noche índigo" light and dark tokens, typography and the shared components, with accessible contrast guaranteed by tests.

## Scope and TDD cycles

This branch runs several red/green cycles, one per area:

1. **Colors** — `LightColorScheme`, `DarkColorScheme`, `CoinflowExtendedColors` (summary card, warning, error containers, budget bars, brand gradient, category palette) and `Color.contrastRatioAgainst` (WCAG relative luminance).
2. **Typography** — downloadable Google Fonts (Space Grotesk, Inter) with system fallback, `CoinflowTheme`.
3. **Components** — `AnimatedSegmentedControl`, category chip, summary card.
4. **LiquidBottomBar** — floating bar, two quick actions (New expense, Budget), liquid menu.

Out of scope: mapping domain `Category` to colors (`:core:ui`), wiring the bar to navigation (`feature/app-shell`).

## Cycle 1 — Colors

### Tests first (red)

- [x] `ContrastRatioTest` — black/white 21:1, a color against itself 1:1, indigo/white 5.91:1 in both orders
- [x] `ColorAccessibilityTest` — every text pair in light and dark ≥ 4.5:1 (scheme roles, summary card, warning and error containers, six categories); white icons on the brand gradient ≥ 3:1

Color tokens are design data copied from `docs/design/design-system.md`; only `contrastRatioAgainst` is a stub (returns 0), so all 6 tests fail.

Suggested commit: `test(core-designsystem): add failing contrast tests for color tokens`

### Implementation (green)

- `contrastRatioAgainst`: WCAG 2.x relative luminance (sRGB linearization, 0.2126/0.7152/0.0722 weights) and `(lighter + 0.05) / (darker + 0.05)`.
- All palette pairs were pre-computed with the same formula; the tightest is the cyan accent on the dark summary card (4.54:1).

Suggested commit: `feat(core-designsystem): compute WCAG contrast ratio for color tokens`

## Docs updated

- [x] design-system (Compose token names)
