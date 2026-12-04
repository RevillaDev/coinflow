# Normalize line endings with .gitattributes

- Date: 2026-12-04
- Status: Done
- Branch: `feature/git-attributes`
- Modules: none (repository configuration)
- Related ADRs: 0009

## Goal

Stop line-ending-only changes (LF ↔ CRLF) from showing up as modified files when the project is edited on Windows.

## Scope

- In scope: `.gitattributes` (text files stored and checked out with LF, `.bat`/`.cmd` with CRLF, binaries marked as binary), note in `docs/git-workflow.md`.
- Out of scope: rewriting history.

## Tests first (red)

Not applicable: repository configuration only. Verification: `git status` shows no line-ending-only changes after checkout on Windows.

Suggested commit: `chore: normalize line endings with gitattributes`
