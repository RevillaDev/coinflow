# Releasing

How to build and sign a version for Google Play.

## Keys

- The **upload key** lives outside the repository. Keep it with its passwords in a password manager and in a second backup.
  - Its certificate is valid until 2051.
  - SHA-256: `B1:FA:A5:19:22:F1:82:A7:F1:F6:C7:7D:B5:C7:D4:B4:84:D7:C4:15:33:9E:7C:60:67:55:4F:43:4F:EE:CE:A9`.
- Enrol the app in **Play App Signing**. Google then keeps the key that signs what users install, and the upload key only proves the bundle comes from you. If the upload key is lost, Play support can reset it.
- The `release` build type in `app/build.gradle.kts` signs with the debug key. That is only for installing the minified build locally (see the R8 check in `changes/2026-12-07-release-config.md`). Play rejects bundles signed with it.

## Building the bundle

1. Check `versionCode` and `versionName` in `app/build.gradle.kts`. Every upload needs a higher `versionCode`: 1.0.0 was 1 and 1.1.0 is 2. A fix release after 1.1.0 would be 1.1.1 with 3.
2. Android Studio › Build › Generate Signed App Bundle or APK › Android App Bundle. Choose the upload key, then the `release` variant. The wizard's key replaces the debug signing.
3. The bundle and R8's `mapping.txt` land in `app/release/`, which git ignores.
4. Check the signature without opening the key:

   ```bash
   keytool -printcert -jarfile app/release/app-release.aab
   ```

   The owner must not be `CN=Android Debug`, and the SHA-256 must match the one above.
5. Upload the bundle to Play Console. Keep `mapping.txt` next to it, because Play needs it to read crash stack traces.

## Branches

`release/x.x` starts from `main` once everything for that version is merged. Fixes go through `bugfix/` branches from it (see `git-workflow.md`).
