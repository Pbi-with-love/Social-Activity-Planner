---
name: spec-driven-development
description: Writes and checks a Spring Boot feature spec in docs/specs/ that a worker can implement test-first without asking questions. Use when writing or reviewing a spec, when a request is vague, or when one request bundles several features and must be split.
---

# Spec-driven development (Spring Boot)
The reader is a worker that sees only the spec, its `reads:` files and the code. It cannot check with you, and it follows the text literally: what you leave out it guesses, and what you add it builds. The format is `docs/specs/TEMPLATE.md`; the process is the loop in `CLAUDE.md`.

## 1. Split
Write one spec per feature that can be tested and merged alone. Split when parts have their own data or consumers, or when one part could be dropped without changing the others. Order by dependency, with no cycles: login → user endpoints → group endpoints. More than about 10 criteria usually means two specs.

Split by feature, not by layer: the migration, entity, service and controller of one feature belong together.

## 2. Find what exists
Workers tend to write again what is already there. Before writing criteria, search for the service, DTOs, mapper, exceptions and tables the feature needs, and read them. Under `Existing code`, give full paths for what to reuse, what to change, and one class whose style to copy. Say it plainly when part of the feature is done: "the service exists; this spec adds the controller".

Compare the existing behaviour with the criteria. Where they differ, the fix is part of this spec, with its own criterion.

## 3. Write criteria
One rule per criterion, with an id and a concrete example. State what a test can observe: status, body fields, rows in the database, an event sent.

```
REQUEST: "Users can register"

- [ ] AC1: When the body is valid, `POST /api/v1/users` returns 201 with `id, userName, email, createdAt, updatedAt`. Both times are set and no password field is returned.
- [ ] AC2: When the email is already used, in any letter case, it returns 409 and saves nothing. Example: `a@x.io` exists, send `A@x.io`.
- [ ] AC3: The password has 8 to 72 characters. 7 or 73 → 400 with `errors.password`; 8 or 72 → 201.
```

"Handles errors properly" is not a criterion, because no test can fail it. Check that the list covers:
- the successful result, and what is stored
- every refusal, with its status
- both sides of each limit
- each state, and the moves that are not allowed (a `pending` chat accepts no messages)

If the result depends on who calls, fill in the `Permissions` table. Every row needs a test for a caller who is allowed and one for a caller who is refused.

## 4. Ask what specs usually miss
Read [references/questions.md](references/questions.md): the REST part for each endpoint, the Data part for each migration, the Events part only if the feature sends or receives one. Each answer that matters becomes a criterion, a decision or an open question. Do not copy the list into the spec.

## 5. Show who decided
- `User:` decisions come from the plan you were given. Copy them; never change or drop one.
- `Opus:` decisions are yours, each with a short reason.
- An open question starts with `ASK:` and gives your default. Use it only when the answer changes what gets built and only the user can give it. Decide everything else yourself.

## 6. Limit the work
Under `Out of scope`, name what a keen worker would add next (for example: password reset, email verification, admin endpoints). Describe behaviour and name the classes involved, but leave method bodies to the worker.

## 7. Check
Run this from the repo root and fix the spec until it prints `OK`. The only failure you may hand over is `ASK`.

```
.claude/skills/spec-driven-development/scripts/check-spec.sh docs/specs/<spec>.md
```

Then read the spec once as the worker: for each criterion, could you write the test without guessing? Mappings, queries, constraints and timestamps need a real PostgreSQL test (see the table in `.agents/skills/be-spring-boot/SKILL.md`); mocks do not cover them.
