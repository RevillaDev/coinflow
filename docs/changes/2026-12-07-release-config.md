# Release configuration

- Date: 2026-12-07
- Status: In progress
- Branch: `feature/release-config`
- Modules: `:app`
- Related ADRs: 0011

## Goal

The app is ready to build as 1.0.0. It has its own launcher icon, and the minified release build runs without missing classes.

## Scope

1. **Version**: `versionName` 1.0.0 and `versionCode` 1. Fixes during stabilization become 1.0.1, 1.0.2… with `versionCode` going up by one each time.
2. **App icon**: an adaptive vector icon with a coin crossed by a wave. The background is the brand gradient and there is a monochrome layer. Design: canvas artboard "Icono de la app".
3. **R8 check**: build the minified release, install it and walk every screen.

These are configuration changes with nothing to unit-test, so there is no red phase. Each one is checked by building and running the app.

## Version

- `app/build.gradle.kts`: `versionName` goes from "1.0" to "1.0.0".

Suggested commit: `build(app): set version 1.0.0`
