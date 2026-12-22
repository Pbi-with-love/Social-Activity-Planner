# Conventions
Owner: Opus. Workers read only.

## Shared
- Each service is a top-level folder with its own Gradle build. A spec's `May edit` stays inside its service folder.
- Local servers bind to `127.0.0.1`. Check a port first with `lsof -nP -iTCP:<port> -sTCP:LISTEN`. Tests use an ephemeral port.
- Test-first: worker commits `test(NNN): ...` (red), then `feat(NNN): ...` (green). Tests are read-only after the red commit.
- Smallest diff that meets the spec; no new dependency without `orca orchestration ask`.
- Secrets (DB password, broker URL, API keys) come from environment variables, never from tracked files.

## BE
- Java and Spring rules: `.agents/skills/be-spring-boot/SKILL.md`.
- Test: `cd <service> && ./gradlew test --rerun`. Formatting: google-java-format via Spotless, so `./gradlew spotlessCheck` must pass (`spotlessApply` fixes it).
- Follow the existing layering in `docs/memory/ARCHITECTURE.md`: thin controllers, logic in `service.impl`, mappers for entity↔DTO, errors through `exception` + `GlobalExceptionHandler`.
- Schema changes only through a new Flyway migration `V<n>__<name>.sql`; never edit an applied one.
- Messages are only soft-deleted (`deleted_at`). A hard delete of the last message leaves `conversation.last_message_id` null while older messages remain.
- The current Supabase database is for development and tests. Production will be a separate database, filled by the same Flyway migrations. Never point tests or a dev `.env` at production.
- Database tests share that database: put `@Transactional` on the test class so it rolls back, use random names and emails, and never delete or count rows the test did not create.
- DB connection: `application-dev.yaml` reads `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` from the git-ignored `<service>/.env` (copy `.env.example`) or from environment variables. Run the app from the service folder.
- A full `./gradlew test`, `check` or `build` runs `contextLoads`, which applies Flyway migrations to that database, even from an unmerged branch. So run only one spec with a migration at a time, and once a migration has run, do not edit it: add the next version.

## Planner (thesis core)
When implementing the thesis core, keep planning logic as a pure Java service behind a `PlanningStrategy` interface. It must not depend on HTTP, Spring infrastructure, or database code so multiple strategies can be evaluated against the same inputs.

Apply hard constraints first (day, maximum budget, duration range, and maximum travel distance); invalid candidates must not be ranked as valid. Score remaining candidates from weighted member preferences, then combine average satisfaction, minimum-member fairness, normalized cost, and normalized travel time using configurable weights. Results must be deterministic for identical inputs, return the top three candidates, and include explanations for both accepted rankings and rejected candidates.

Keep baseline strategies (majority voting, average score, least misery/maximin, and the fairness-aware weighted planner) comparable under the same input model. Preserve evaluation data needed by the README’s research metrics: exact input, removed candidates, per-member contributions, score components, and execution time.
