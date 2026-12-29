---
name: be-spring-boot
description: >-
  BE only. Java 21 / Spring Boot 4 rules for this repo: layers, DTOs, JPA,
  Flyway, errors and which kind of test to write. Use when writing, testing or
  reviewing code in a service folder such as community-service/.
---

# Spring Boot rules
Copy the style of the nearest existing class first. These rules cover what that class may not show.

## Layers
- `controller` → `service` (interface) → `service.impl` → `repository`. A controller never touches a repository or an entity.
- Controller: `@RestController`, `/api/v1/...`, `@Valid` on every body, status codes as in `CONTRACTS.md`. No business logic.
- Service: `@Service @RequiredArgsConstructor @Transactional(readOnly = true)` on the class, `@Transactional` on each write method. Constructor injection only.
- The caller's id comes from the authenticated principal, never from the request body or a query parameter. Check permissions in the service.
- DTOs are records in `dto.request` (Jakarta Validation) and `dto.response`; convert with the static classes in `mapper`. Never return an entity or `passwordHash`.
- Errors: throw an `ApiException` subclass with an `ErrorCode`; the handler does the rest. No try/catch in controllers. Codes and steps: `docs/error-handling.md`.

## JPA
- Entities: `@Getter`, protected no-args constructor, a constructor that checks required fields, and named methods for changes (`changeRole`). No `@Data`, no public setters.
- Ids: `@UuidGenerator(style = VERSION_7)`. Times: `Instant` with `timestamptz`.
- Associations are `LAZY`. When a response needs one, load it with `@EntityGraph` or a fetch join to avoid N+1.
- Enums are stored in lowercase through `LowercaseEnumConverter`, to match the CHECK constraints.
- `@CreationTimestamp` and `@UpdateTimestamp` are set at flush. Before mapping a response that contains them, call `saveAndFlush` (create) or `flush` (update), and map the returned instance; otherwise they are null or old.
- With `@MapsId` on a single-column id, do not set the id yourself. Spring Data then treats the entity as existing, calls `merge`, and Hibernate fails with `null identifier`.
- `existsBy...` before an insert does not stop two requests at once. The UNIQUE constraint does, and with Hibernate it arrives as `DataIntegrityViolationException`, not `DuplicateKeyException`. `GlobalExceptionHandler` maps it to 409 only when the SQLSTATE is `23505`, and picks the code by constraint name; other broken constraints are bugs and stay 500.
- For a caller's mistake throw `InvalidRequestException` (400). `IllegalArgumentException` means a bug and becomes 500.

## Flyway
- Every schema change is a new `V<n>__<name>.sql` in the `social_activity` schema. Never edit a migration that is on `main` or has already run on the shared database.
- `ddl-auto` stays `validate`: change the entity and the migration in the same commit.

## Which test
| What changed | Test |
|---|---|
| Business rule or permission | Plain JUnit 5 + Mockito (`@ExtendWith(MockitoExtension.class)`), no Spring context |
| Controller: status, JSON, validation, security | `@WebMvcTest(XController.class)` with `@MockitoBean` for the service |
| Entity mapping, query, constraint, migration, timestamps | Real PostgreSQL (`@DataJpaTest` or `@SpringBootTest`). Mocks cannot catch these |

- Spring Boot 4: `@MockBean` is gone, use `@MockitoBean`. The slice annotations moved to `org.springframework.boot.webmvc.test.autoconfigure` and `org.springframework.boot.data.jpa.test.autoconfigure`.
- `@DataJpaTest` replaces the datasource by default; add `@AutoConfigureTestDatabase(replace = Replace.NONE)` to keep PostgreSQL. Never use H2.
- Database tests run on the shared Supabase dev database through `community-service/.env`: `@Transactional` on the class, random names and emails, `saveAndFlush` or `flush` so constraints are checked before the rollback. Example: `DatabaseIntegrationTest`.
- If `.env` is missing, say so in `worker_done`. Do not read or print it, and do not replace the test with a mock.
- **Security in `@WebMvcTest`:** without `spring-boot-starter-security-test` the slice runs no security filters, so a protected endpoint answers 200 to an anonymous call. It is not in the build yet: ask to add it (it also brings `@WithMockUser`), or test 401 and 403 with `@SpringBootTest` over HTTP.
