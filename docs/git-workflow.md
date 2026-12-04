# Git workflow

Every change is developed in its own branch and the developer performs every commit, merge and push after reviewing the code. There is no `develop` branch: `main` is the integration branch. Decision: [ADR-0009](adr/0009-git-flow-branching.md).

## Branches

```
main ──●────●──────●────────●────────────●──────▶
        \  /       \                    /
feature/ ●●         \                  /      (fixes merged back into main)
                     release/1.0 ●──●──●──●
                                   \ /   \ /
                         bugfix/...  ●     ●  hotfix/... (after publishing 1.0)
```

| Branch | Created from | Purpose | Merged into |
|---|---|---|---|
| `main` | — | Integration of finished work | — |
| `feature/<short-name>` | `main` | New features and improvements | `main` |
| `release/x.x` | `main` | Prepare and publish version x.x | Fixes merged back into `main` |
| `bugfix/<short-name>` | `release/x.x` | Bugs found while stabilizing release x.x | `release/x.x` |
| `hotfix/<short-name>` | `release/x.x` | Urgent fixes to a published release x.x | `release/x.x` |

- `feature/` and `release/` always start from `main`.
- `bugfix/` and `hotfix/` always start from a `release/x.x`; they only exist when that release branch exists. Before the first release, every change, fixes included, uses `feature/`.
- Fixes made in a release branch are merged back into `main` so they are not lost in the next release.

## Naming

- Lowercase English kebab-case, describing the change: `feature/liquid-bottom-bar`, `feature/budgets-screen`, `bugfix/statistics-month-total`, `hotfix/crash-on-empty-amount`.
- Release branches use the version: `release/1.0`, `release/1.1`.
- One branch per change record (`docs/changes/`). The record's `Branch:` field holds the branch name.

## Commits inside a branch

Each TDD cycle produces two commits made by the developer (see [testing.md](testing.md)):

1. `test(<scope>): ...` — failing tests (red checkpoint)
2. `feat|fix|refactor(<scope>): ...` — implementation with all tests passing (green checkpoint)

Use `fix(<scope>)` in `bugfix/` and `hotfix/` branches.

## What the AI assistant may do

| Allowed | Not allowed |
|---|---|
| `git status`, `git diff`, `git log`, `git branch --list`, `git branch --show-current` | `git commit`, `git push`, `git merge`, `git rebase`, `git reset`, `git stash`, `git tag` |
| `git switch -c feature/...` from `main`, or `git switch -c bugfix/...` / `hotfix/...` from the right `release/x.x`, when starting a task | Creating `release/` branches, deleting branches, opening pull requests, switching branches with uncommitted changes without asking |

## Line endings

`.gitattributes` stores every text file with LF and checks it out with LF (`.bat`/`.cmd` use CRLF). Changes that only switch LF ↔ CRLF are not real changes; if they appear, run `git add --renormalize .` and check that `git status` is clean.
