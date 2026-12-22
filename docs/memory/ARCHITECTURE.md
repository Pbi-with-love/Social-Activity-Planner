# Architecture

## community-service (only service so far)
- Java 21, Spring Boot 4.1.1, Gradle (Kotlin DSL), package `com.socialactivityplanner.community_service`.
- Layers: `controller` (not built yet) → `service` / `service.impl` → `repository` (Spring Data JPA) → `entity`. DTOs in `dto.request` / `dto.response`, `mapper`, `exception` (`GlobalExceptionHandler`), `config` (`SecurityConfig`).
- Data: Postgres on Supabase, schema `social_activity`, migrations by Flyway (`db/migration`), Hibernate `ddl-auto: validate`.
- Conversations are shared by group chats and direct chats; one access check (`ConversationAccessChecker`, still on the unmerged branch `feat/conversation-messaging`).

## Other services
TBD.
