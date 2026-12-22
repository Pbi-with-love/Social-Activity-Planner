# Agent Instructions & Workflow Rules

## Mandatory Pre-Implementation Gatekeeper

Before writing, modifying, or deleting any code or configuration in this repository, you **MUST** follow the pre-implementation skills workflow defined in [`.agents/skills/pre-implementation/SKILL.md`](.agents/skills/pre-implementation/SKILL.md).

### Required Execution Stages:

1. **Before any implementation:**
   - **Brainstorming:** If a feature or architecture is not yet concrete or has open design choices, read and follow [`.agents/skills/brainstorming/SKILL.md`](.agents/skills/brainstorming/SKILL.md).
   - **Concise Planning:** Always generate a clear, atomic step-by-step plan using [`.agents/skills/concise-planning/SKILL.md`](.agents/skills/concise-planning/SKILL.md) and get user alignment before modifying files.
   - **Architecture & Backend Standards:** Strictly follow the engineering standards in [`.agents/skills/spring-boot-backend-guidelines/SKILL.md`](.agents/skills/spring-boot-backend-guidelines/SKILL.md) for all Java 21 / Spring Boot code.
   - **Systematic Debugging:** If addressing a bug or test failure, strictly diagnose the root cause using [`.agents/skills/systematic-debugging/SKILL.md`](.agents/skills/systematic-debugging/SKILL.md) before attempting any code fix. Speculative fixes are forbidden.

2. **After code changes:**
   - **Lint & Validate:** Always validate changes with test and build checks per [`.agents/skills/lint-and-validate/SKILL.md`](.agents/skills/lint-and-validate/SKILL.md).
   - **Kaizen:** Apply continuous improvement and clean code principles per [`.agents/skills/kaizen/SKILL.md`](.agents/skills/kaizen/SKILL.md).

3. **Saving work:**
   - **Git Pushing:** When requested to commit/push, follow [`.agents/skills/git-pushing/SKILL.md`](.agents/skills/git-pushing/SKILL.md).

# Project Guide

## Repository shape

This repository is the start of a modular monolith for the Social Activity Planner bachelor thesis. The root `README.md` is the product and research source of truth: the core problem is combining heterogeneous member constraints and preferences into a practical, explainable group activity plan. The currently implemented slice is the Spring Boot `community-service` module.

The module is a Java 21 Spring Boot application using Gradle Kotlin DSL. `CommunityServiceApplication` is the application entry point in `com.socialactivityplanner.community_service`. The build already includes Spring MVC, validation, JPA, WebSocket, PostgreSQL, and Flyway dependencies, plus user and group services; REST controllers, authentication, WebSocket chat, and the planning engine are not implemented yet.

## Build and test

Run commands from `community-service/` (or prefix them with `cd community-service &&`):

```bash
./gradlew build
./gradlew test
./gradlew spotlessApply
./gradlew spotlessCheck
./gradlew test --tests "*UserServiceImplTest"
./gradlew test --tests "com.socialactivityplanner.community_service.CommunityServiceApplicationTests.contextLoads"
./gradlew bootRun
```

Use the checked-in Gradle wrapper and Java 21. Spotless enforces google-java-format; `check` runs it together with the tests.

The default `application.yaml` activates the `dev` profile. `src/main/resources/application-dev.yaml` reads the PostgreSQL connection (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`) from the ignored `community-service/.env`; copy `.env.example` to create it. The app must run from `community-service/`, and the context test starts Flyway and validates the JPA schema, so PostgreSQL must be reachable with the configured database before running the test or application. `build`, `check`, and a full `test` therefore run migrations against whatever database `.env` points to; use `--tests` for unit tests only. Never put credentials in `application*.yaml` or commit `.env`.

## Persistence conventions

Flyway owns schema changes under `src/main/resources/db/migration`; add the next versioned migration rather than relying on Hibernate to create or mutate tables. JPA is configured with `ddl-auto: validate`, so entity mappings must match the migration schema. The initial `users` table uses UUID identifiers, unique username/email values, password hashes (never plaintext passwords), and created/updated timestamps.

## Planner and domain conventions

When implementing the thesis core, keep planning logic as a pure Java service behind a `PlanningStrategy` interface. It must not depend on HTTP, Spring infrastructure, or database code so multiple strategies can be evaluated against the same inputs.

Apply hard constraints first (day, maximum budget, duration range, and maximum travel distance); invalid candidates must not be ranked as valid. Score remaining candidates from weighted member preferences, then combine average satisfaction, minimum-member fairness, normalized cost, and normalized travel time using configurable weights. Results must be deterministic for identical inputs, return the top three candidates, and include explanations for both accepted rankings and rejected candidates.

Keep baseline strategies (majority voting, average score, least misery/maximin, and the fairness-aware weighted planner) comparable under the same input model. Preserve evaluation data needed by the README’s research metrics: exact input, removed candidates, per-member contributions, score components, and execution time.

## Source and package conventions

Use the existing package name `com.socialactivityplanner.community_service`; the underscore is intentional because hyphens are not valid Java package identifiers. Keep new code under the existing module/package structure and follow the current Spring Boot/Gradle conventions. Treat the root README as the authority for MVP boundaries: do not expand the product into feeds, followers, likes, payments, background tracking, or multi-stop itineraries.
