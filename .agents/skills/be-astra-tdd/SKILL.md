---
name: be-astra-tdd
description: >-
  BE only (Codex or a Claude worker in the BE role), implementer role. Use for
  a BE spec from docs/specs/: commit red tests first, then the smallest change
  that turns them green, then report the test-commit SHA.
---

# BE implementer (red → green)
The hard rules are in `docs/agents/_shared.md`. The Java and Spring rules are in `.agents/skills/be-spring-boot/SKILL.md`; read both first.
1. Read the spec, its `reads:` files and `docs/agents/be.md`. If `.codegraph/` exists, run `codegraph explore "<symbols>"` before opening source files.
2. **Red:** write one or more tests per acceptance criterion, testing behaviour through the public interface. Pick the test type from the table in `be-spring-boot`, and name the criterion in each test: `@DisplayName("001-AC3: ...")`. Reuse what the spec lists under `Existing code`; do not write it again.
   - Java tests must compile before they can fail. Add only the missing types and method signatures, with bodies that `throw new UnsupportedOperationException()`, and include them in the red commit.
   - Run one class at a time: `./gradlew test --tests '*XServiceImplTest'`. The new tests must fail because the behaviour is missing, except those the spec marks `guard`, which already pass. A compile error, a failed Spring context or a missing database is not a valid red; fix that first.
   - Run `./gradlew spotlessApply`, commit `test(NNN): <slug>` and note the SHA. Do this before the commit, because test files are frozen afterwards.
3. **Green:** make the smallest change inside `May edit`. Keep the API shapes exactly as in `docs/memory/CONTRACTS.md`. No `UnsupportedOperationException` stub may remain.
4. **Refactor** while the tests stay green. Run `./gradlew spotlessApply`, then the full `Commands.Test`, which must exit 0. Commit `feat(NNN): <slug>`.
5. Start the test runner, decide on its report, then send `worker_done`: follow steps 4-7 of `docs/agents/be.md` (implementer).
