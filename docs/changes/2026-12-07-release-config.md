# Release configuration

- Date: 2026-12-07
- Status: Done
- Branch: `feature/release-config`
- Modules: `:app`
- Related ADRs: 0011

## Goal

The app is ready to build as 1.0.0. It has its own launcher icon, and the minified release build runs without missing classes.

## Scope

1. **Version**: `versionName` 1.0.0 and `versionCode` 1. Fixes during stabilization become 1.0.1, 1.0.2… with `versionCode` going up by one each time.
2. **App icon**: an adaptive vector icon with a coin crossed by a wave. The background is the brand gradient and there is a monochrome layer. Design: canvas artboard "Icono de la app".
3. **R8 check**: sign the release build with the debug key, then build the minified release, install it and walk every screen.

These are configuration changes with nothing to unit-test, so there is no red phase. Each one is checked by building and running the app.

## Version

- `app/build.gradle.kts`: `versionName` goes from "1.0" to "1.0.0".

Suggested commit: `build(app): set version 1.0.0`

## App icon

- The design is the "Icono de la app" artboard in the canvas. It shows the launcher masks, the themed icon and small sizes.
- `drawable/ic_launcher_background.xml`: the brand gradient, from `#2A93E0` at the top left to `#4B4CED` at the bottom right.
- `drawable/ic_launcher_foreground.xml`: two white strokes, 6 dp wide, on the 108 dp canvas.
  - A ring of radius 24 around the center.
  - A wave across it, with round caps.
  - Both stay inside the 66 dp safe zone, so no launcher mask crops them.
- The adaptive icons in `mipmap-anydpi` (`ic_launcher`, `ic_launcher_round`) keep using these layers. The foreground also serves as the `monochrome` layer for themed icons on Android 13+.
- The template `.webp` icons in `mipmap-mdpi` … `mipmap-xxxhdpi` are deleted. With `minSdk` 26 every device uses the adaptive icon.
- The design canvas's light palette now shows the deeper chart and near-limit colors from the accessibility polish.

Suggested commit: `feat(app): add the Coinflow launcher icon`

## R8 check

### Syncing with main

The branch started before the amount card and liquid motion branches were integrated. `main` was merged into it, so R8 runs on the current code. The only conflict was the change index; it keeps all the rows.

### Signing

- The `release` build type signs with the debug key (`signingConfigs.getByName("debug")`). That way the minified build can be installed on the emulator over the debug one.
- **This is not for publishing.** The `release/1.0` branch must replace it with the real upload key, kept out of git.

Suggested commit: `build(app): sign release builds with the debug key for local checks`

### Manual check

Build and install the minified release:

```bash
./gradlew :app:assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

Walk every screen and watch `adb logcat` for crashes:

- Add an expense.
- Open it from Home and from Transactions, edit it, then delete it.
- In Transactions, search and filter by category.
- Change the month in Home.
- In Statistics, switch between week, month and year.
- Create, edit and delete an overall budget and a category budget.
- Open and close the liquid menu.
- Leave the app on another screen. Run `adb shell am kill com.revilla.labs.coinflow` and reopen it from recents. The back stack must come back, which checks that R8 kept the serializers of the navigation keys.

Result, with the minified release on the Pixel 10 Pro emulator (Android 17):

- `assembleRelease` passes. R8 reports no missing classes: there is no `missing_rules.txt`. The APK is 2.1 MB.
- After `am kill` in the background, the app reopens on the same screen, so the navigation keys survive R8.
- The walk through every screen shows no crash, so no keep rules are needed. The convention plugins' library rules and the consumer rules of Hilt, Room and kotlinx.serialization are enough.
