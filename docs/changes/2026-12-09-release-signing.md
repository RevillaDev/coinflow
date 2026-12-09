# Release signing

- Date: 2026-12-09
- Status: Done
- Branch: `feature/release-signing`
- Modules: `:app`
- Related ADRs: 0011

## Goal

Version 1.0.0 can be signed for Google Play without the key or its passwords ever entering the repository.

## Changes

- The developer created the upload key and signed the first bundle with Android Studio's Generate Signed App Bundle wizard. Its certificate is checked with `keytool -printcert`: it is not the debug key and it is valid until 2051.
- `app/.gitignore` now ignores `/release`, where the wizard writes `app-release.aab` and `mapping.txt`, so they cannot be committed by mistake.
- New `docs/release.md`: where the key lives, Play App Signing, the steps to build and check a bundle, and the `versionCode` rule. It is linked from `docs/README.md`.
- `release` keeps signing with the debug key in Gradle, for local R8 checks. The wizard overrides it when building for Play.
- Roadmap: 5.2 ✅.

There is no red phase: these are build and documentation changes.

Suggested commit: `build(app): ignore signed bundles and document the release signing`
