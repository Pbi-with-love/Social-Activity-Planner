---
area: be
service: community-service
depends_on: []
parallel_with: []
reads: [docs/memory/CONVENTIONS.md, docs/memory/CONTRACTS.md]
---

# Spec {{NNN}}: {{title}}

## Goal
{{one or two sentences: what changes for the user, and why}}

## Existing code
Use what is listed here. Do not write it again.
- Reuse: `{{full path}}` — {{what it already does}}
- Change: `{{full path}}` — {{what is different after this spec, or remove the line}}
- Copy the style of: `{{full path}}`

## Acceptance criteria
- [ ] AC1: {{When <call or state>, <observable result>. Example: <input> → <result>}}

## Permissions
{{Remove this section if every logged-in user gets the same result}}
| Action | Not logged in | Outsider | member | admin | owner |
|---|---|---|---|---|---|
| {{action}} | 401 | {{403}} | {{403}} | {{200}} | {{200}} |

## Out of scope
- {{what a keen worker might add, but must not}}

## Decisions
- User: {{decision the user made in the plan}}
- Opus: {{decision}} — {{why, or research file}}

## Scope
- May edit: {{paths inside the service folder: main, test, migration}}
- Must not touch: {{paths}}

## Tests
Written test-first: the worker commits `test({{NNN}})` red, and the tests are read-only after that commit. Each test names its criterion: `@DisplayName("{{NNN}}-AC1: ...")`. A criterion that already holds before the change is marked `guard` in the Type column; every other one needs a red test.
| Criteria | Test class | Type |
|---|---|---|
| AC1 | `{{full path}}` | {{unit, @WebMvcTest or real PostgreSQL; add "guard" if it already holds}} |

## Contract changes
- {{REST endpoints or events added or changed in docs/memory/CONTRACTS.md by this spec, or none}}

## Boundaries
- Always: run tests before reporting, follow `docs/memory/CONVENTIONS.md`, smallest diff that passes
- Ask first (via `orca orchestration ask`): new dependencies, Flyway migrations that change existing tables, `SecurityConfig` changes not described here, edits outside scope, a test or contract that looks wrong
- Never: edit or delete tests after the red commit, write docs/memory or docs/specs, commit secrets, push or merge

## Open questions
- {{"None", or "ASK: <question only the user can answer> (default: <your default>)"}}

## Commands
- Test: `cd {{service}} && ./gradlew test --rerun spotlessCheck`
- Run: `cd {{service}} && ./gradlew bootRun`

## Evidence required in worker_done (one consolidated report)
- Files changed + commit sha
- Test-commit SHA; test output re-run by the worker (command + pass/fail counts)
- Open issues / assumptions

## Failure semantics
Non-zero test exit or a test changed after the red commit = Task failed (not a deliverable).
