# 0008. "Noche índigo" design system

- Status: Accepted
- Date: 2026-12-04

## Context

The app needs a consistent visual language in light and dark themes with accessible contrast. The base palette provided was `#242C3B`, `#37B6E9`, `#4B4CED`, `#353F54`, `#222834`.

## Decision

Adopt the "Noche índigo" design system documented in `docs/design/design-system.md`, with these adjustments for accessibility:

- `#37B6E9` is used as an accent on dark surfaces only (white text on it is 2.3:1).
- The brand gradient starts at `#2A93E0` instead of `#37B6E9` so white icons on it reach ≥ 3.3:1.
- Dark theme adds `#2A3242` for cards because `#242C3B` and `#222834` are too close (1.05:1) to separate background and surface.
- Dark theme uses `#8B93FF` for indigo text and icons (`#4B4CED` on dark is 2.1:1); `#4B4CED` remains the button background.
- A light theme is derived: background `#F3F5F9`, surface white, ink `#242C3B`, secondary `#5D6678`.

## Consequences

- All text pairs meet WCAG AA (4.5:1).
- Features use tokens from `:core:designsystem` only.

## Alternatives considered

- Using the palette unchanged — fails contrast for white text on cyan and for indigo text in dark mode.
