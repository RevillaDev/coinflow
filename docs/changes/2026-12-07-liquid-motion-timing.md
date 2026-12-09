# Liquid motion timing

- Date: 2026-12-07
- Status: Done
- Branch: `feature/liquid-motion-timing`
- Modules: `:core:designsystem`
- Related ADRs: 0008

## Goal

The liquid bottom bar moves like the canvas ("Inicio" artboard). Each piece has the design's own duration, curve and delay. Today a single spring drives the whole menu.

| Piece | Canvas | Before |
|---|---|---|
| Curve | `cubic-bezier(.68, -0.4, .27, 1.4)`: backs off at the start and overshoots at the end | spring (damping 0.6, low stiffness) |
| Bubbles: move and scale from 0.4 to 1 | 700 ms | as long as the spring takes |
| Delay between bubbles | 70 ms each; reverse order when closing | 12 % of the progress, same order both ways |
| Icon and label of each bubble | fade in over 220 ms (CSS `ease`), 200 ms after the bubble starts; fade out at once | follow the bubble progress |
| Final position, 2 actions | (−104, −62) and (104, −62) from the menu button center | (−78, −78) and (78, −78) on an arc |
| Menu button: scale to 0.9, icon turns 135° | 500 ms, liquid curve | follow the spring |
| Scrim | fades over 300 ms (CSS `ease`), `rgba(20,24,34,0.5)` | follows the spring, black at 50 % |
| Selected tab | pops in over 460 ms, liquid curve, scale from 0.6 and opacity from 0.3; the old one goes at once | bouncy spring from scale 0 |
| Gap between label and bubble | 8 px | 6 dp |
| Goo blur | `feGaussianBlur stdDeviation 9` (9 dp at any density) | fixed blur radius of 18 px. On a 2.6× screen that is a 3.6 dp sigma, so the bubbles barely melt together |
| Goo edge | alpha × 22 − 10 (soft edge) | alpha × 40 − 4500/255 (hard edge) |

## Cycles

1. **Motion spec**: `LiquidMotion` holds the design timings, delays, slots and curves (JVM tests). A UI test checks where the bubbles settle.
2. **Implementation**: an `updateTransition` with a `tween` per piece replaces the single spring.

## Tests first (red)

`LiquidMotion` gains stubs that return 0, `DpOffset.Zero` and `LinearEasing`:

- the durations;
- the tab start values;
- `actionDelayMillis` and `contentFadeDelayMillis`;
- `actionTarget`;
- `LiquidEasing` and `CssEase`;
- the goo constants and `gooBlurRadiusPx`.

`LiquidMotionTest` (JVM, 12 tests):

- `the motion uses the design timings`: 700, 220, 500, 300 and 460 ms.
- `a newly selected tab pops in from the design start values`: scale 0.6, alpha 0.3.
- `opening moves each quick action 70 ms after the previous one`: 0, 70, 140.
- `closing moves the quick actions back in reverse order`: 140, 70, 0.
- `quick action content fades in 200 ms after its bubble starts moving`: 200, 270.
- `quick action content fades out at once when closing`.
- `two quick actions take the left and right design slots`.
- `three quick actions also take the top design slot`: (0, −122).
- `the liquid easing backs off at the start and overshoots at the end`: −0.0459 at 0.1, 0.5873 at 0.5 and 1.0437 at 0.9, worked out from the CSS curve.
- `fades use the CSS ease curve`: 0.4085 at 0.25 and 0.8024 at 0.5.
- `the goo blur matches the design blur at any density`: Android turns a blur radius into a sigma as `0.57735 × radius + 0.5`. A 9 dp sigma is therefore a 14.722 px radius at 1× and 45.899 px at 3×.
- `the goo edge matches the design filter`: alpha × 22, offset −10 × 255 = −2550.

`LiquidBottomBarTest.quickActionsSettleInTheDesignSlots` (UI): with the menu open, "Nuevo gasto" settles at (−104, −62) and "Presupuesto" at (104, −62) from the menu button's center, within 1 dp.

Expected: 11 of the 12 JVM tests fail. `quick action content fades out at once when closing` passes already, because the stub returns 0 and the design says 0; it guards the green code. The UI test fails at (−78, −78).

Suggested commit: `test(designsystem): expect the liquid menu to follow the design timing`

## Implementation (green)

- `LiquidMotion` holds the design values:
  - durations: 700, 220, 500, 300 and 460 ms;
  - the 70 ms stagger, reversed when closing;
  - the 200 ms content lag;
  - the slots: left, top and right; 2 actions use left and right, 1 action uses top;
  - `LiquidEasing` and `CssEase` as `CubicBezierEasing`;
  - the tab pop start values;
  - the goo constants and `gooBlurRadiusPx`.

  The old spring, the 12 % stagger and the 110 dp arc are gone.
- `liquidMenuMotion(isMenuExpanded, actionCount)` (new file `LiquidMenuMotion.kt`) runs one `updateTransition`, with a `tween` for each of these:
  - the scrim;
  - the menu button;
  - each bubble, delayed by its stagger;
  - each bubble's content, delayed by its lag.

  The menu stays composed while the transition runs (`currentState || targetState`). Everything is still a Compose animation, so "Remove animations" ends it at once.
- `LiquidBottomBar` passes those values to `MenuScrim`, `LiquidLayer`, `QuickActionButton` and `MenuButton`.
- `QuickActionButton`:
  - scales the label and the bubble together around the bubble's center, like the canvas's `<a>`;
  - fades with the content alpha;
  - has 8 dp between the label and the bubble (`LabelGap`).
- `MenuScrim` uses `#141822` at 50 %.
- `BottomBarTab`:
  - an `Animatable` pops a newly selected tab in from 0.6 and 0.3 over 460 ms;
  - the deselected one drops its highlight at once;
  - the tab that starts selected shows without a pop, so previews and the first frame look settled.
- `gooeyRenderEffect(density)` uses the density-aware blur radius and the design's alpha × 22 − 2550.
- `MenuAreaWidth` grows from 300 to 340 dp, so the overshoot and the labels of the side slots stay inside it.
- `docs/design/design-system.md` describes the liquid motion with these values.

Suggested commit: `feat(designsystem): give the liquid menu the design timing and goo`

## Crisp edges

The canvas filter ends with `feBlend in="SourceGraphic" in2="goo"`. That draws the shapes, sharp, on top of their melted version, so each bubble keeps a clean round edge while the goo joins them. The app only drew the melted version, so its edges looked softer.

- `LiquidShapes` (new file): the menu button blob and the bubbles, which used to live inside `LiquidLayer`.
- `LiquidLayer` draws `LiquidShapes` twice: first with the gooey `RenderEffect`, then plain on top. Below API 31 the effect is `null` and both copies match.
- This only changes how the pixels look. No test can see it, so there is no red phase; check it by eye next to the canvas.
- This change was made at night while the user was away. It has not been compiled or run, because the remote shell cannot reach the Gradle distribution. Build and look at it before integrating the branch.

Suggested commit: `feat(designsystem): draw crisp liquid shapes over the goo`
