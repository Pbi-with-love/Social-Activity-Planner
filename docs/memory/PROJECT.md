# Project
Owner: Opus (orchestrator). Workers read only.

## Idea
Social Activity Planner: backend that helps a group of friends agree on one activity. Users, groups with roles (`owner`/`admin`/`member`), group chat and direct chat. Details: `README.md`, `docs/api-plan.md`, ERD in `docs/diagram.md`.

## Goals / non-goals
- Out of scope for the MVP: feeds, followers, likes, background location tracking, payments, multi-stop itineraries.
- Course final assignment (architecture project): needs ≥2 separately runnable apps, a hosted database and/or broker (not on the local machine), asynchronous events/queues, and one outside service. Architecture decided (user, 2026-12-18): **event-driven**. Broker for the demo: the course's hosted **Artemis** (JMS, `spring-boot-starter-artemis`; topics for pub/sub); Kafka is a possible later swap, so keep publishing behind an interface. `community-service` publishes events, a new `notification-service` consumes them. Broker host, users and passwords come from the course material and live only in environment variables, never in tracked files. No passwords in Git.

## Demo story
-
