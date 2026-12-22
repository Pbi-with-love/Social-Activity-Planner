---
area: be
service: community-service
depends_on: []
parallel_with: []
reads: [docs/memory/CONVENTIONS.md, docs/memory/CONTRACTS.md]
---

# Spec NNN: <title>

## Goal
<one or two sentences>

## Acceptance criteria
- [ ] ...

## Decisions (Opus's call, override if wrong)
- <decision> — <why, or research file>

## Scope
- May edit: <paths inside the service folder>
- Must not touch: <paths>

## Tests (written test-first by the worker)
Worker commits `test(NNN)` red first; tests are read-only after that commit.
- <test file paths>

## Contract changes
- <REST endpoints or events added/changed in docs/memory/CONTRACTS.md by this spec, or none>

## Boundaries
- Always: run tests before reporting, follow `docs/memory/CONVENTIONS.md`, smallest diff that passes
- Ask first (via `orca orchestration ask`): new dependencies, Flyway migrations that change existing tables, edits outside scope, a test or contract that looks wrong
- Never: edit or delete tests after the red commit, write docs/memory or docs/specs, commit secrets, push or merge

## Open questions
- ...

## Commands
- Test: `cd <service> && ./gradlew test spotlessCheck`
- Run: `cd <service> && ./gradlew bootRun`

## Evidence required in worker_done (one consolidated report)
- Files changed + commit sha
- Test-commit SHA; test output re-run by the worker (command + pass/fail counts)
- Open issues / assumptions

## Failure semantics
Non-zero test exit or a test changed after the red commit = Task failed (not a deliverable).
