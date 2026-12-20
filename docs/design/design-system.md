# Design system — "Noche índigo"

Source of truth for colors, typography, components and motion. Implemented in `:core:designsystem` as `CoinflowTheme` with `lightColorScheme` / `darkColorScheme`. Every text/background pair below meets WCAG AA (4.5:1).

## Color tokens

### Light

| Token (Material 3) | Name | Hex | Check |
|---|---|---|---|
| `background` | Background | `#F3F5F9` | Ink on it 12.8:1 |
| `surface` | Surface | `#FFFFFF` | Secondary text on it 5.8:1 |
| `onSurface` / `onBackground` | Ink | `#242C3B` | 12.8:1 on background |
| `onSurfaceVariant` | Secondary text | `#5D6678` | 5.3:1 on background |
| `primary` | Indigo | `#4B4CED` | White on it 5.9:1 |
| `onPrimary` | — | `#FFFFFF` | |
| `primaryContainer` | Indigo container | `#E4E5FD` | Text `#3536B8` 7.1:1 |
| `onPrimaryContainer` | — | `#3536B8` | |
| `inverseSurface` | Navy card | `#242C3B` | Cyan on it 6.0:1 |
| `tertiary` | Cyan accent | `#37B6E9` | Only on dark surfaces or with navy text (never white text) |
| `error` | Error | `#C2261F` | 5.9:1 on white |
| `outline` / `outlineVariant` | Borders / dividers | `#DFE3EC` / `#EDF0F5` | Decorative |
| custom `warning` | Warning | `#B45309` | 5.0:1 on white |

### Dark

| Token (Material 3) | Name | Hex | Check |
|---|---|---|---|
| `background` | Background | `#222834` | Ink on it 12.6:1 |
| `surface` | Surface (cards) | `#2A3242` | Secondary text 5.7:1 |
| `surfaceContainerHigh` | Elevated | `#353F54` | White 10.5:1 |
| `onSurface` | Ink | `#E9EDF5` | 11.0:1 on surface |
| `onSurfaceVariant` | Secondary text | `#A3ADBF` | 5.7:1 on surface |
| `primary` | Light indigo (text, icons) | `#8B93FF` | 4.7:1 on surface |
| `primaryContainer` | Button indigo | `#4B4CED` | White 5.9:1 |
| `secondaryContainer` | Indigo container | `#2F3266` | Text `#BFC1FF` 7.0:1 |
| `tertiary` | Cyan accent | `#37B6E9` | 4.5:1 on elevated |
| `error` | Error | `#FF8A84` | 5.7:1 on surface |
| custom `warning` | Warning | `#F5B454` | 7.1:1 on surface |

### Brand gradient

`linear-gradient(135deg, #2A93E0 → #4B4CED)` for the liquid FAB, its quick-action bubbles and the active bottom-bar tab. White icons on it reach ≥ 3.3:1 (non-text minimum 3:1). Do not place body text on the gradient.

### App icon

An adaptive vector icon: a white coin ring crossed by a wave on the brand gradient. Its foreground doubles as the monochrome layer for themed icons. Source: `app/src/main/res/drawable/ic_launcher_*.xml`; design: canvas artboard "Icono de la app".

### Category colors

| Category | Light bg / icon | Dark bg / icon | Chart |
|---|---|---|---|
| Food | `#FFEFD2` / `#8A5300` | `#463519` / `#F7C46B` | `#C2700A` (dark `#F2A93B`) |
| Transport | `#D9F2FC` / `#0B6C93` | `#173B52` / `#7FD3F5` | `#168BBD` (dark `#37B6E9`) |
| Utilities | `#E4E5FD` / `#3536B8` | `#2F3266` / `#BFC1FF` | `#4B4CED` (dark `#7C7EF7`) |
| Shopping | `#FFE2D6` / `#B23C12` | `#4A2A22` / `#FFA98A` | `#E8613C` |
| Health | `#FFE0E6` / `#B0163E` | `#4A2232` / `#FF9DB4` | `#D9467A` |
| Leisure | `#D4F3EC` / `#0D6B60` | `#173E3D` / `#7EDCCB` | `#1FA58F` |

### Budget status

| Status | Rule | Bar | Text (light / dark) |
|---|---|---|---|
| On track | < 85 % | primary | secondary text |
| Near limit | ≥ 85 % and ≤ 100 % | `#C2700A` (dark `#F2A93B`) | `#B45309` / `#F5B454` |
| Over budget | > 100 % | `#E5484D` | `#C2261F` / `#FF8A84` |

## Tokens in code

| Doc token | Compose |
|---|---|
| Material 3 roles | `MaterialTheme.colorScheme` (`LightColorScheme` / `DarkColorScheme`) |
| Summary card container, content, secondary, track, accent | `CoinflowTheme.extendedColors.summaryCard` |
| Warning, warning container | `extendedColors.warning`, `warningContainer`, `onWarningContainer` |
| Error chip | `extendedColors.errorContainer`, `onErrorContainer` |
| Muted content (paused chip, unselected segment text) | `extendedColors.mutedContent` (`#424B5E` / `#A3ADBF`) |
| Budget bars | `colorScheme.primary` (on track), `extendedColors.budgetNearLimit`, `budgetOverLimit` |
| Brand gradient | `extendedColors.brandGradient.start` / `.end` |
| Category colors | `extendedColors.categories.food` … `.leisure` (`container`, `content`, `chart`) |

`ColorAccessibilityTest` checks, in both themes:

- every text pair (≥ 4.5:1);
- every graphic against what it sits on (≥ 3:1): the budget bars on their track, the summary card accent on its track, each chart color on `surface`;
- white icons on the gradient (≥ 3:1).

A new color pair must be added to that test. Chart colors and the near-limit bar are deeper in the light theme because the dark-theme amber and cyan are below 3:1 on white.

## Typography

| Style | Font | Size / weight | Use |
|---|---|---|---|
| `displaySmall` | Space Grotesk | 38 / SemiBold | Large amounts |
| `headlineSmall` | Space Grotesk | 24 / SemiBold | Screen titles |
| `titleSmall` | Inter | 15 / SemiBold | Section headers |
| `bodyMedium` | Inter | 14 / Regular–SemiBold | Lists, fields |
| `bodySmall` | Inter | 13 / Regular–SemiBold | Secondary text: summaries, form labels, card details, hints |
| `labelMedium` | Inter | 12 / Regular | Secondary labels |
| `labelSmall` | Inter | 11 / Medium | Chart axes |

Amounts use tabular figures (`fontFeatureSettings = "tnum"`). Fonts are downloadable Google Fonts with the system font as fallback (ADR-0011); the provider certificates live in `:core:designsystem` `res/values/font_certs.xml`. Wrap every screen and preview in `CoinflowTheme { }` and read extended tokens with `CoinflowTheme.extendedColors`.

## Components

| Component | Spec |
|---|---|
| `LiquidBottomBar` | Stateless overlay: draw it as the last child of a full-screen `Box`; scrollable content adds `LiquidBottomBarDefaults.ContentBottomPadding`. Floating bar: 16 dp from edges, 68 dp tall, 26 dp corners, shadow. Two icon tabs on each side (Home, Transactions · Statistics, Budgets) and a central 64 dp FAB. Active tab: gradient tile 52×44 dp with white icon, pop-in spring. |
| Liquid quick-action menu | FAB tap reveals bubbles in an arc — 1.0: New expense and Budget; Recurring expense after 1.0 (ADR-0011) — with a gooey/metaball effect, staggered 70 ms, overshoot spring; labels above each bubble; scrim behind. The FAB icon rotates 135° from + to ×. Tapping the scrim or × closes it in reverse order. |
| `SelectablePill` | Rounded single-select chip: navy with cyan text when selected, surface with an outline otherwise, colors animated in 250 ms. Used for the Transactions category filter and the budget scope. |
| `AnimatedSegmentedControl` | Track with a sliding pill (spring with slight bounce, ~420 ms) and label color cross-fade (250 ms). Used for payment method and statistics period. |
| Category selector | 3×2 grid of cards; selected card scales to 1.03 with a primary border and an icon pop. |
| Summary card | Navy (light) / elevated (dark) card with amount, budget progress (cyan) and remaining amount. |

## Motion (Compose)

- Selection indicators: `animateDpAsState` / `animateFloatAsState` with `spring(dampingRatio = Spring.DampingRatioMediumBouncy)`.
- Color changes: `animateColorAsState(tween(250))`.
- Liquid menu: follows the canvas ("Inicio" artboard). The values live in `LiquidMotion` and `LiquidMotionTest` checks them.
  - The liquid curve is `cubic-bezier(.68, -0.4, .27, 1.4)`. It backs off at the start and overshoots at the end.
  - Bubbles: 700 ms on that curve. Each one starts 70 ms after the previous, in reverse order when closing. They grow from 0.4 and settle at (±104, −62), plus (0, −122) when there is a third action.
  - Each bubble's icon and label fade in over 220 ms (CSS `ease`), 200 ms after the bubble starts, and fade out at once.
  - The menu button shrinks to 0.9 and its icon turns 135°, over 500 ms on the liquid curve.
  - The scrim, `#141822` at 50 %, fades over 300 ms (CSS `ease`).
  - A newly selected tab pops from scale 0.6 and opacity 0.3 over 460 ms on the liquid curve. The old one goes at once.
- Liquid effect: blur plus alpha threshold, using `RenderEffect` on API 31+, as in the canvas's `feGaussianBlur stdDeviation 9` with alpha × 22 − 10.
  - The blur is 9 dp at any density. Android takes a radius, so the radius is `(9 dp in px − 0.5) / 0.57735`.
  - Below API 31 the bubbles still move and scale, without melting.
- Respect the system "Remove animations" setting. Drive all motion with `animate*AsState` / `Animatable` specs, because Compose scales them by the system animator duration scale and they finish at once when it is zero. Do not use `withFrameNanos` loops or infinite transitions for motion that carries meaning. `LiquidBottomBarWithoutAnimationsTest` guards the quick-action menu.

## Accessibility

- Screen titles and section titles are semantic headings (`Modifier.semantics { heading() }`), so TalkBack can jump between them. Each screen test checks its headings with `hasText(...) and isHeading()`.
- An empty list uses `EmptyState(message, hint)` from `:core:designsystem`. The message says what is missing and the hint says what to do next. Both are merged into one node, so TalkBack reads them together.
