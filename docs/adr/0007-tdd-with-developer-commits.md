# 0007. TDD with developer-owned commits

- Status: Accepted
- Date: 2026-12-04

## Context

The team wants every behaviour to be test-driven and the git history to show the failing tests before the implementation, while keeping full control over what gets committed.

## Decision

- Every change follows Red → Green → Refactor.
- Two checkpoints per cycle: after the failing tests (developer commits `test(...)`) and after the passing implementation (developer commits `feat(...)` / `fix(...)` / `refactor(...)`).
- AI assistants never run `git commit` or any history-changing git command; they stop at each checkpoint and propose a commit message.

## Consequences

- History shows test-first development.
- The developer validates every commit.
- Work pauses at each checkpoint until the developer commits.

## Alternatives considered

- Single commit per feature — loses the test-first evidence.
- Automatic commits by the assistant — rejected; the developer validates the code first.
