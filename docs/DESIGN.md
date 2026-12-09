# Design Notes

## Data model

```mermaid
erDiagram
    users }o--o{ roles : "user_roles"
    users }o--o{ projects : "user_projects"
    users }o--o{ task : "user_task"
    projects ||--o{ task : contains
    task ||--o{ comments : has
    users ||--o{ comments : writes
    comments ||--o{ comments : "replies (parent_id)"
    comments }o--o{ users : mentions
    task ||--o{ attachments : "entity only, not implemented"

    users {
        bigint id PK
        string username UK
        string email UK
        string password "BCrypt hash"
        string calendar_token UK
    }
    projects {
        bigint id PK
        string name UK
        date start_date
        date end_date
    }
    task {
        bigint id PK
        string title
        string status
        string priority
        datetime due_date
        datetime completed_at
    }
    comments {
        bigint id PK
        text content
        bigint parent_id FK
    }
```

## Design decisions and trade-offs

**Deny by default, ownership-scoped writes.** `SecurityConfig` uses a small allowlist (login, registration, health check, token feed, Swagger) and `.anyRequest().authenticated()`, so a new endpoint is never exposed by accident. Role checks alone were not enough for `MANAGER`, so `AccessChecker` (`@accessChecker.canManageProject` / `canManageTask`) verifies project membership.
*Trade-offs:* it returns `true` for IDs that do not exist so the service can answer `404` instead of `403`. Tasks that belong to no project are editable by any manager, which the create-then-assign workflow needs; a `createdBy` field or a mandatory `projectId` would close that gap. At scale the member-collection loading would become `EXISTS` queries.

**Identity comes from the token, never from the request.** Registration ignores any requested roles and always creates a `USER`; role changes go through an `ADMIN`-only endpoint. Comment author, password change and Telegram linking use the authenticated principal. The first `ADMIN` is bootstrapped from environment variables by `DataInitializer`.

**Post-commit asynchronous notifications.** Mail and Telegram calls used to run inside service methods, so an outage could fail a request and a rollback could still leave notifications sent. They are now registered as after-commit hooks (`AfterCommit`) and run on a small bounded `@Async` pool (core 2, max 4, queue 100).
*Trade-off:* delivery is best-effort and held in memory, so it does not survive a JVM crash. The next step is `@TransactionalEventListener` with a transactional outbox.

**Rotatable calendar tokens.** Calendar clients cannot send `Authorization` headers, and the old username-based public endpoint exposed any user's tasks. Each user can generate a 32-byte `SecureRandom` Base64URL token (`POST /calendar/token`) and subscribe via `GET /calendar/feed/{token}.ics`; rotating it kills the old link.
*Trade-off:* the token is stored as plain text; storing a SHA-256 hash would protect against database dumps.

**In-memory login throttling.** `LoginAttemptService` allows 5 failed attempts per username in a fixed 15-minute window, then answers `429` with `Retry-After`. Unknown usernames are counted the same way, so the response does not reveal which accounts exist. Expired entries are purged once the map passes 10,000 keys.
*Trade-offs:* no extra infrastructure, but counters reset on restart, are not shared between instances, and an attacker can lock a known username for 15 minutes. A multi-instance setup would use Redis and Bucket4j.

## Known limitations

- Read endpoints are open to any authenticated user (all users, projects, tasks and comments, including lookup by email or username). Only writes are role- and ownership-checked.
- Tasks that belong to no project can be edited by any `MANAGER` until they are attached to one.
- Login throttling is in-memory and per instance.
- Notifications are best-effort and lost if the JVM stops before dispatch.
- No pagination on collection endpoints; schema managed by `ddl-auto: update` (no Flyway/Liquibase migrations).
- Tasks cannot be deleted through the API (`DELETE /tasks/{id}/users` only unassigns users). File attachments exist as an entity but are not implemented.
- The calendar token is stored in plain text.

## Challenges and lessons learned

- **Testcontainers vs Docker Engine 29:** Testcontainers 1.20.4 failed with `client version 1.32 is too old`. Pinning `testcontainers.version` to 1.21.4 fixed it, and keeping `junit-bom` in `dependencyManagement` fixed the transitive JUnit 4 resolution that an explicit `junit.version` property had broken.
- **`@Async` and proxies:** `@Async` uses JDK proxies by default, so injecting the concrete `TelegramService` threw `BeanNotOfRequiredTypeException`. Injecting the interface and using `@EnableAsync(proxyTargetClass = true)` fixed it.
- **Entity equality:** `user.getRoles().contains(new Role("ADMIN"))` always returned `false` because `Role` had no `equals()`, so admin and manager comment moderation silently never worked. Comparing role names fixed it, and a test now covers it.
- **Validation pitfalls:** `@NotEmpty` on a `LocalDateTime` throws instead of returning `400`, a missing `@Valid` let bad payloads reach PostgreSQL, and `Optional.get()` produced `500` instead of `404`. Auditing every DTO and controller made these consistent.
