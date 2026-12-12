# Backup rules

- Date: 2026-12-11
- Status: Done
- Branch: `bugfix/backup-rules` (from `release/1.0`)
- Modules: `:app`
- Related ADRs: —

## Goal

Make explicit what Android's backup copies. Expenses and budgets should follow the user to a new phone through their Google account's backup or a device-to-device transfer, and nothing else should be copied.

## Cause

`backup_rules.xml` and `data_extraction_rules.xml` were still Android Studio's template: comments only, no rules. With no rules Android backs up every file of the app. Today that happens to include the database, but it also takes in anything added later, such as caches or settings tied to one device.

## Changes

- `backup_rules.xml` (Android 11 and below, `fullBackupContent`): include only the `database` domain.
- `data_extraction_rules.xml` (Android 12 and up): the same rule for `cloud-backup` and `device-transfer`.
- The whole `database` domain is included, not only `coinflow.db`. Room uses write-ahead logging, so the latest changes may still be in `coinflow.db-wal`.
- `allowBackup` stays `true`. The privacy policy draft in the Play listing document already explains the Android backup.

There is no red phase. Backup is configuration that unit and UI tests cannot reach, so it is checked by hand on the emulator.

## Manual check

With the debug build installed and at least one expense saved:

```bash
adb shell bmgr enable true
adb shell bmgr transport com.android.localtransport/.LocalTransport
adb shell bmgr backupnow com.revilla.labs.coinflow
adb shell pm clear com.revilla.labs.coinflow
adb shell bmgr restore com.revilla.labs.coinflow
```

Open the app: the expense must be back. On Android 17, `bmgr restore` needs the restore set's token: `adb shell bmgr list sets` shows it, then run `adb shell bmgr restore <token> com.revilla.labs.coinflow`.

Result on the Pixel 10 Pro emulator (Android 17) with the local transport: the backup and restore worked, and the saved expense came back after `pm clear`.

Suggested commit: `fix(app): back up only the database with explicit rules`
