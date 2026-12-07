# One composable per file

- Date: 2026-12-07
- Status: Done
- Branch: `feature/one-composable-per-file`
- Modules: `:core:designsystem`
- Related ADRs: —

## Goal

Apply the rule added in `CLAUDE.md` (section 7) to the code that existed before it: every `@Composable` in its own file, together only with its previews and private non-composable helpers.

## Scope

- In scope: `AnimatedSegmentedControl` and `LiquidBottomBar`, the only files that held more than one composable.
- Out of scope: behaviour, design and public API. Callers keep the same imports (`component.AnimatedSegmentedControl`, `component.SegmentedOption`, `component.LiquidBottomBar`, `component.BottomBarItem`, `component.LiquidBottomBarDefaults`).

## Changes

| Before | After |
|---|---|
| `AnimatedSegmentedControl.kt` with `SegmentedOption` and private `SegmentLabel` | `SegmentedOption.kt`; `segmented/SegmentLabel.kt` (`internal`); shared sizes in `segmented/SegmentedControlDimensions.kt` |
| `LiquidBottomBar.kt` with `BottomBarItem`, `LiquidBottomBarDefaults`, 7 private composables, motion math and the gooey effect | `BottomBarItem.kt`, `LiquidBottomBarDefaults.kt`; `liquid/FloatingBar.kt`, `TabGroup.kt`, `BottomBarTab.kt`, `MenuScrim.kt`, `LiquidLayer.kt`, `QuickActionButton.kt`, `MenuButton.kt` (`internal`); `liquid/LiquidBottomBarDimensions.kt`, `liquid/LiquidMotion.kt` (stagger, bubble scale and offset), `liquid/GooeyRenderEffect.kt`; preview sample items in `liquid/PreviewBottomBarItems.kt` |

Every new composable file has its own `@PreviewLightDark` preview. The two `LiquidBottomBar` previews become one preview with a `PreviewParameterProvider` (menu collapsed and expanded), so the file holds no preview-only composable.

## Tests

No new tests: behaviour does not change. The existing `AnimatedSegmentedControlTest` and `LiquidBottomBarTest` are the safety net and must stay green, together with `CoinflowAppTest` and `AddExpenseScreenTest`, which use both components.

Suggested commit: `refactor(designsystem): keep each composable in its own file`
