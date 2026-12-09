# GIG — Task & Project Management Backend

A stateless REST API for multi-user project coordination, task tracking, Kanban boards, threaded comments, calendar feeds, and PDF productivity reporting.

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![CI](https://github.com/vilgad/GIG/actions/workflows/ci.yml/badge.svg)](https://github.com/vilgad/GIG/actions/workflows/ci.yml)
<!-- TODO: Uncomment and verify once a LICENSE file is added to the repository root
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
-->
<!-- TODO: Uncomment and update once the Render deployment is live and verified
[![Live API](https://img.shields.io/badge/Live-API-brightgreen)](https://your-render-url.onrender.com)
[![Swagger Docs](https://img.shields.io/badge/API-Docs-blue)](https://your-render-url.onrender.com/docs)
-->

## Overview

Teams coordinating projects and deliverables need consistent access boundaries, structured task workflows, and reliable notifications without coupling external integrations to database writes. GIG (Get It Going) provides a Spring Boot 3.4 / Java 21 backend backed by PostgreSQL, stateless JWT authentication, and role- and ownership-scoped authorization (`ADMIN`, `MANAGER`, `USER`). Beyond core project and task CRUD, it delivers user and project Kanban views, threaded task comments with `@mention` alerts over SMTP and Telegram, rotatable token-based iCalendar (`.ics`) feeds, and downloadable OpenPDF productivity reports.

<!-- TODO: Add 1-2 sentences explaining your personal motivation for building GIG -->

## Key Features

- **Stateless JWT Auth & Brute-Force Protection:** Issues HS256 JWT tokens via `AuthController` and `JwtUtils`, while `LoginAttemptService` tracks failed logins per username in a 15-minute sliding window (`5` attempts max, returning `429 Too Many Requests` with `Retry-After: 900`).
- **Role- & Ownership-Based Access Control:** Enforces deny-by-default security (`PUBLIC_URLS` allowlist + `.anyRequest().authenticated()`), method-level `@PreAuthorize` rules, and project/task membership checks via `AccessChecker` so `MANAGER` users only mutate projects and tasks they belong to.
- **Project, Task & Kanban Workflows:** Tracks projects with validated date ranges (`CreateProjectRequest`), tasks with `Priority` (`Urgent`, `High`, `Medium`, `Low`) and `Status` (`To Do`, `In Progress`, `Review`, `Completed`, `Backlog`), automatic `completedAt` timestamps, and Kanban grouping per user or project.
- **Threaded Comments & `@mention` Notifications:** Supports top-level comments and nested replies (`parentCommentId`), records `@mentionedUsers`, and dispatches email and Telegram alerts asynchronously after database commit.
- **Decoupled Post-Commit Notifications:** Executes SMTP emails (`AsyncMailSender`) and Telegram Bot messages (`TelegramService`) on a bounded `notify-` async executor only after the enclosing transaction commits (`AfterCommit`), keeping core mutations atomic and resilient to external outages.
- **Private Token-Based iCalendar Feeds:** Generates rotatable 256-bit `SecureRandom` Base64URL tokens (`calendarToken`) for unauthenticated `.ics` calendar subscriptions (`/api/v1/calendar/public/feed/{token}.ics`) alongside authenticated `.ics` downloads via `ical4j`.
- **PDF Productivity Reports:** Exports per-user task history, status, priority, and completion duration (in hours) as downloadable PDF files using OpenPDF (`ReportController`).
- **Idempotent Startup Seeding & Standardized Errors:** Seeds default roles (`ADMIN`, `USER`, `MANAGER`) and an optional environment-configured initial `ADMIN` via `DataInitializer`, while `ApplicationExceptionHandler` maps validation, domain, and routing errors to structured `ErrorResponse` payloads without leaking stack traces.

## Tech Stack

| Category | Technologies |
| --- | --- |
| **Language & Framework** | Java 21, Spring Boot 3.4.2 (Web, Validation, Mail) |
| **Data & Persistence** | Spring Data JPA / Hibernate, PostgreSQL 16 (`postgres:16-alpine`) |
| **Security** | Spring Security 6, JJWT 0.12.6 (HS256), BCrypt |
| **API & Mapping** | SpringDoc OpenAPI / Swagger UI 2.8.4, ModelMapper 2.4.4, Lombok 1.18.36 |
| **Integrations & Exports** | iCal4j 3.2.14 (`.ics`), OpenPDF 2.2.2 (PDF), Telegram Bot HTTP API, SMTP (`JavaMailSender`) |
| **Testing** | JUnit 5 (BOM 5.11.4), Spring MockMvc, Spring Security Test, Mockito, Testcontainers 1.21.4 |
| **Build, CI & Deployment** | Maven (`./mvnw`), Multi-stage Docker (`eclipse-temurin:21`), Docker Compose, GitHub Actions, Dependabot, Render |

## Architecture

```mermaid
flowchart LR
    Client[Client / Calendar App] --> Filter[AuthTokenFilter + SecurityConfig]
    Filter --> Controllers[REST Controllers + @PreAuthorize]
    Filter -.-> EntryPoint[JwtAuthEntryPoint / 401]
    Controllers --> Access[AccessChecker]
    Controllers --> Services[Service Layer @Transactional]
    Controllers -.-> Advice[ApplicationExceptionHandler]
    Access --> Repos[Spring Data JPA Repositories]
    Services --> Repos
    Repos --> DB[(PostgreSQL 16)]
    Services --> CommitHook[AfterCommit Synchronization]
    CommitHook --> Pool["@Async Executor (notify-*)"]
    Pool --> Mail[SMTP / JavaMailSender]
    Pool --> TG[Telegram Bot API]
```

### Layers & Package Structure

- **Security (`security/`):** Configures stateless filter chains (`SecurityConfig`), JWT parsing/signing (`JwtUtils`, `AuthTokenFilter`), unauthorized JSON responses (`JwtAuthEntryPoint`), login rate limiting (`LoginAttemptService`), and SpEL resource-ownership checks (`AccessChecker`).
- **Controllers (`controller/`):** Expose versioned `/api/v1/**` endpoints, trigger `@Valid` payload checks, resolve the caller from `Authentication`, and delegate to service interfaces.
- **Services (`service/`):** Encapsulate business rules and `@Transactional` boundaries across `user`, `project`, `task`, `comment`, `calendar`, `report`, `email`, and `telegram` subpackages.
- **Repositories & Entities (`repository/`, `entity/`, `enums/`):** JPA entities (`User`, `Project`, `Task`, `Comment`, `Role`) and Spring Data repositories backed by PostgreSQL.
- **DTOs & Exception Handling (`request/`, `dto/`, `response/`, `advice/`, `exception/`):** Separate API contracts (`Create*Request`, `Update*Request`, `ApiResponse`, `JwtResponse`, `ErrorResponse`) from JPA entities, with `ApplicationExceptionHandler` translating exceptions centrally.

## Design Decisions & Trade-offs

- **Deny-by-Default Routing & Resource-Scoped `MANAGER` Access:** I replaced the original secured-URL list with a strict `PUBLIC_URLS` allowlist and `.anyRequest().authenticated()` in `SecurityConfig` so new endpoints are never accidentally exposed. For `MANAGER` operations, I introduced `AccessChecker` (`@accessChecker.canManageProject` / `canManageTask`) instead of relying solely on role checks, preventing a manager from modifying projects or tasks they are not assigned to. *Trade-off:* `AccessChecker` loads the target entity's member collection and returns `true` when an ID does not exist so the service layer can still return `404` instead of `403`; at higher scale, I would replace this with direct `EXISTS` JPQL queries.
- **Post-Commit Asynchronous Notifications (`AfterCommit` + `@Async`):** Originally, SMTP emails and Telegram calls ran synchronously inside service methods, which could fail or hang requests on external outages and leave partial notifications if a transaction rolled back (for example, when a `@mention` lookup failed mid-loop). I wrapped dispatches in `TransactionSynchronization.afterCommit()` (`AfterCommit`) backed by a bounded `notify-` thread pool (`core=2`, `max=4`, `queue=100`). *Trade-off:* This guarantees database atomicity and keeps HTTP latency low, but delivery is best-effort in memory and would not survive a JVM crash—a production evolution would use `TransactionalEventListener` or a persistent Transactional Outbox.
- **Rotatable 256-bit Tokens for Calendar Subscriptions:** Calendar clients cannot attach `Authorization: Bearer` headers when polling `.ics` feed URLs, while username-based public endpoints previously exposed any user's task list. I added a `SecureRandom` 32-byte Base64URL `calendarToken` on `User` (`POST /api/v1/calendar/private/token` to generate/rotate, `GET /api/v1/calendar/public/feed/{token}.ics` to subscribe). *Trade-off:* Keeps feed links unguessable and revocable without breaking calendar clients; to further harden against database dumps, the column should store a SHA-256 hash of the token rather than the raw value.
- **In-Memory Login Rate Limiting (`LoginAttemptService`):** I implemented per-username failure tracking (`5` attempts per `15` minutes, returning `429` + `Retry-After: 900`) using a bounded `ConcurrentHashMap`, treating unknown usernames identically to avoid username enumeration. *Trade-off:* Requires zero extra infrastructure for a single-instance deployment, but counters reset on restarts, are not shared across replicas, and allow an attacker to lock out a known username for 15 minutes. In a multi-instance setup, I would back this with Redis + Bucket4j keyed on `(IP + username)`.
- **Security Hardening with Backward-Compatible Contracts:** During registration (`UserService.createUser`), I removed client-supplied roles and forced the default `USER` role (adding an `ADMIN`-only `/private/assign-role` endpoint for promotions), and moved comment authoring and password changes to derive the caller from `Authentication` instead of request body fields. *Trade-off:* I kept legacy `/public/` path segments on authenticated routes so existing frontend clients do not break, while tightening `LoginRequest` to accept `username` explicitly.

## API Overview

Interactive Swagger UI is available at `http://localhost:8080/docs` (OpenAPI JSON at `/v3/api-docs`).

> **Note on route paths:** Several authenticated endpoints still contain `/public/` in their URL path as a legacy naming convention. `SecurityConfig` enforces JWT authentication on **all** endpoints except `OPTIONS` preflight requests and the four explicit `PUBLIC_URLS` groups (`/api/v1/auth/**`, `/api/v1/users/public/create-user`, `/api/v1/ping/**`, `/api/v1/calendar/public/feed/**`).

### Health & Authentication

| Method | Path | Description | Auth Required |
| --- | --- | --- | --- |
| `GET` | `/api/v1/ping/check` | Service health check (`"OK"`) | No |
| `POST` | `/api/v1/auth/login` | Authenticate with username and password; returns JWT | No (rate-limited) |

### Users (`/api/v1/users`)

| Method | Path | Description | Auth Required |
| --- | --- | --- | --- |
| `POST` | `/api/v1/users/public/create-user` | Register a new user (assigned `USER` role; sends welcome email) | No |
| `GET` | `/api/v1/users/public/user?userId={id}` | Get user DTO by ID | Authenticated |
| `GET` | `/api/v1/users/public/get-all-users` | List all users | Authenticated |
| `GET` | `/api/v1/users/public/get-user-by-email?email={email}` | Get user DTO by email | Authenticated |
| `GET` | `/api/v1/users/public/get-user-by-username?username={username}` | Get user DTO by username | Authenticated |
| `GET` | `/api/v1/users/public/get-user-tasks?userId={id}` | List tasks assigned to a user | Authenticated |
| `GET` | `/api/v1/users/public/get-user-projects?userId={id}` | List projects assigned to a user | Authenticated |
| `GET` | `/api/v1/users/public/get-kanban-board?userId={id}` | Get user tasks grouped by `Status` | Authenticated |
| `GET` | `/api/v1/users/public/get-mentioned-comments?username={username}` | List comments mentioning a user | Authenticated |
| `PUT` | `/api/v1/users/public/update-user?userId={id}` | Update profile (`name`, `dob`) | `ADMIN` or self |
| `PUT` | `/api/v1/users/public/change-password` | Change the authenticated user's password | `ADMIN`, `MANAGER`, or `USER` |
| `PUT` | `/api/v1/users/private/update-telegram-chat-id?username={username}` | Link Telegram chat ID from bot updates | `ADMIN`, `MANAGER`, or `USER` |
| `PUT` | `/api/v1/users/private/assign-role?userId={id}&role={role}` | Assign a non-`ADMIN` role to a non-`ADMIN` user | `ADMIN` |
| `DELETE` | `/api/v1/users/private/delete-user?userId={id}` | Delete a user and send confirmation email | `ADMIN` |
| `DELETE` | `/api/v1/users/private/delete-all-user-tasks?userId={id}` | Unassign all tasks from a user | `ADMIN` |
| `DELETE` | `/api/v1/users/private/delete-user-task?userId={id}&taskId={taskId}` | Unassign a specific task from a user | `ADMIN` or `MANAGER` (task member) |

### Projects (`/api/v1/projects`)

| Method | Path | Description | Auth Required |
| --- | --- | --- | --- |
| `POST` | `/api/v1/projects/private/create-project` | Create a new project | `ADMIN` |
| `PUT` | `/api/v1/projects/private/update-project?id={id}` | Update project details and notify assigned members | `ADMIN` or `MANAGER` (project member) |
| `PUT` | `/api/v1/projects/private/assign-project-to-user?projectId={pId}&userId={uId}` | Assign a user to a project and send email | `ADMIN` or `MANAGER` (project member) |
| `DELETE` | `/api/v1/projects/private/delete-project?id={id}` | Delete project and its tasks; notify members | `ADMIN` |
| `GET` | `/api/v1/projects/public/get-project-by-id?id={id}` | Get project DTO by ID | Authenticated |
| `GET` | `/api/v1/projects/public/get-all-projects` | List all projects | Authenticated |
| `GET` | `/api/v1/projects/public/get-tasks?projectId={id}` | List tasks belonging to a project | Authenticated |
| `GET` | `/api/v1/projects/public/get-users?projectId={id}` | List users assigned to a project | Authenticated |
| `GET` | `/api/v1/projects/public/get-kanban-board?projectName={name}` | Get project tasks grouped by `Status` | Authenticated |

### Tasks (`/api/v1/tasks`)

| Method | Path | Description | Auth Required |
| --- | --- | --- | --- |
| `POST` | `/api/v1/tasks/private/create-task` | Create a task (defaults: `To Do`, `Low`) | `ADMIN` or `MANAGER` |
| `PUT` | `/api/v1/tasks/private/update-task?taskId={id}` | Update task fields (records `completedAt` on completion) | `ADMIN` or `MANAGER` (task project member) |
| `PUT` | `/api/v1/tasks/private/update-status?taskId={id}&status={status}` | Update task status (requires an assigned project) | `ADMIN` or `MANAGER` (task project member) |
| `PUT` | `/api/v1/tasks/private/update-priority?taskId={id}&priority={priority}` | Update task priority | `ADMIN` or `MANAGER` (task project member) |
| `PUT` | `/api/v1/tasks/private/assign-task-to-user?taskId={id}&userId={uId}` | Assign a task to a user and notify via email | `ADMIN` or `MANAGER` (task project member) |
| `PUT` | `/api/v1/tasks/private/assign-project-to-task?projectId={pId}&taskId={tId}` | Link a task to a project | `ADMIN` or `MANAGER` (member of both) |
| `DELETE` | `/api/v1/tasks/private/delete-task?taskId={id}` | Unassign all users from a task | `ADMIN` or `MANAGER` (task project member) |
| `GET` | `/api/v1/tasks/public/get-task-by-id?taskId={id}` | Get task DTO by ID | Authenticated |
| `GET` | `/api/v1/tasks/public/get-all-tasks` | List all tasks | Authenticated |
| `GET` | `/api/v1/tasks/public/get-users-assigned?taskId={id}` | List users assigned to a task | Authenticated |
| `GET` | `/api/v1/tasks/public/get-project?taskId={id}` | Get the project linked to a task | Authenticated |

### Comments, Calendar, Reports & Telegram

| Method | Path | Description | Auth Required |
| --- | --- | --- | --- |
| `POST` | `/api/v1/comments/private/create-comment` | Create comment or reply with `@mention` alerts | `ADMIN`, `MANAGER`, or `USER` |
| `DELETE` | `/api/v1/comments/private/delete-comment?commentId={id}` | Delete a comment and its relationships | Author, `ADMIN`, or `MANAGER` |
| `GET` | `/api/v1/comments/public/get-task-comments?taskId={id}` | List comments on a task | Authenticated |
| `GET` | `/api/v1/comments/public/get-user-comments?username={username}` | List comments by a user | Authenticated |
| `GET` | `/api/v1/comments/public/get-mentioned-users?commentId={id}` | List users mentioned in a comment | Authenticated |
| `POST` | `/api/v1/calendar/private/token` | Generate or rotate personal `.ics` feed token | Authenticated |
| `GET` | `/api/v1/calendar/private/download` | Download authenticated user's `.ics` file | Authenticated |
| `GET` | `/api/v1/calendar/public/feed/{token}.ics` | Public `.ics` subscription feed via token | No |
| `GET` | `/api/v1/report/get-performance-file?username={username}` | Download user productivity report PDF | `ADMIN`, `MANAGER`, or self |
| `GET` | `/api/v1/telegram-bot/private/fetch-user-updates` | Fetch incoming Telegram bot updates | `ADMIN` |
| `POST` | `/api/v1/telegram-bot/private/send-message?message={m}&chatId={id}` | Send a message via Telegram bot | `ADMIN` |

## Getting Started

### Prerequisites

- **With Docker:** Docker and Docker Compose
- **Without Docker:** Java 21 JDK, PostgreSQL 16, and the included Maven Wrapper (`./mvnw`)

### 1. Clone and Configure

```bash
git clone https://github.com/vilgad/GIG.git
cd GIG
cp .env.example .env
```

Generate a Base64 JWT secret and update `.env` with your database, SMTP, and Telegram values:

```bash
openssl rand -base64 48
```

### 2. Run with Docker Compose

```bash
docker compose up --build
```

This starts PostgreSQL (`postgres:16-alpine`) with a healthcheck and launches the Spring Boot app (`prod` profile) on `http://localhost:8080`.

### 3. Run Locally Without Docker

Ensure a local PostgreSQL instance is running with the database/credentials matching `.env` (`DB_HOST=localhost`), then start the application (`dev` profile by default, which automatically imports `.env`):

```bash
./mvnw spring-boot:run
```

Verify the server and open Swagger UI at `http://localhost:8080/docs`:

```bash
curl http://localhost:8080/api/v1/ping/check
```

### Sample Request & Response

Register a user and log in:

```bash
curl -s -X POST http://localhost:8080/api/v1/users/public/create-user \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice Smith",
    "dob": "1998-05-14",
    "username": "alice_dev",
    "email": "alice@example.com",
    "password": "Password123!"
  }'
```

```bash
curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice_dev",
    "password": "Password123!"
  }'
```

Sample login response (`200 OK`):

```json
{
  "message": "Login Success!",
  "data": {
    "id": 1,
    "username": "alice_dev",
    "token": "<jwt-token>",
    "type": "Bearer",
    "issueAt": "2026-12-09 12:00:00",
    "expirationTime": "2026-12-10 12:00:00",
    "authorities": [
      {
        "authority": "ROLE_USER"
      }
    ]
  }
}
```

## Configuration

| Variable | Description | Example / Default |
| --- | --- | --- |
| `PORT` | HTTP server port | `8080` |
| `SPRING_PROFILES_ACTIVE` | Active Spring profile (`dev` locally, `prod` in Docker/Render) | `dev` |
| `CORS_ALLOWED_ORIGINS` | Comma-separated allowed CORS origins | `http://localhost:3000` |
| `DB_HOST` | PostgreSQL host (overridden to `db` in `docker-compose.yml`) | `localhost` |
| `DB_PORT` | PostgreSQL port | `5432` |
| `DB_NAME` | PostgreSQL database name | `gig_db` |
| `DB_USERNAME` | PostgreSQL username | `gig_user` |
| `DB_PASSWORD` | PostgreSQL password | `change_me` |
| `JWT_SECRET` | Base64-encoded HMAC key (`openssl rand -base64 48`) | `<base64-secret>` |
| `JWT_EXPIRATION` | JWT validity duration in milliseconds | `86400000` (24h) |
| `SMTP_HOST` | Outgoing SMTP host | `smtp.gmail.com` |
| `SMTP_PORT` | Outgoing SMTP port | `587` |
| `SMTP_USERNAME` | SMTP username / sender address | `your_email@gmail.com` |
| `SMTP_PASSWORD` | SMTP password or Gmail App Password | `<app-password>` |
| `TELEGRAM_BOT_TOKEN` | Bot token from `@BotFather` | `<telegram-bot-token>` |
| `ADMIN_USERNAME` | Optional initial `ADMIN` username seeded on startup | `""` |
| `ADMIN_EMAIL` | Optional initial `ADMIN` email seeded on startup | `""` |
| `ADMIN_PASSWORD` | Optional initial `ADMIN` password (min 8 chars) | `""` |

## Running Tests

The test suite contains **59 integration tests** across 7 classes (`AuthTest`, `CalendarTest`, `CommentTest`, `RoleManagementTest`, `SecurityAccessTest`, `TaskOwnershipTest`, `ValidationTest`) extending `AbstractIntegrationTest`. Tests run against a singleton `postgres:16-alpine` Testcontainers instance with `JavaMailSender` mocked via `@MockitoBean`.

A running Docker daemon is required for Testcontainers:

```bash
./mvnw -B verify
```

GitHub Actions (`.github/workflows/ci.yml`) runs `./mvnw -B verify` and verifies `docker build -t gig-backend:ci .` on pushes to `main`/`master` and pull requests.

<!-- TODO: Configure JaCoCo in pom.xml and document test coverage metrics here
### Coverage
- Line / branch coverage: XX% (`./mvnw jacoco:report`)
-->

## Project Structure

```text
.
├── .github/
│   ├── workflows/ci.yml          # Maven verify + Docker build CI pipeline
│   └── dependabot.yml            # Automated Maven, Actions, and Docker updates
├── src/
│   ├── main/
│   │   ├── java/com/snippet/gig/
│   │   │   ├── advice/           # Global @RestControllerAdvice exception handler
│   │   │   ├── controller/       # REST endpoints (Auth, User, Project, Task, Comment, Calendar, Report, Telegram, Ping)
│   │   │   ├── data/             # Idempotent DataInitializer for roles and optional ADMIN bootstrap
│   │   │   ├── dto/              # Read DTOs (UserDto, ProjectDto, TaskDto)
│   │   │   ├── entity/           # JPA entities (User, Project, Task, Comment, Role, Attachment)
│   │   │   ├── enums/            # Status, Priority, Roles enums with Jackson converters
│   │   │   ├── exception/        # Domain exceptions (400, 404, 409, email error)
│   │   │   ├── pojo/             # Telegram API response models
│   │   │   ├── repository/       # Spring Data JPA repositories
│   │   │   ├── request/          # Validated request payloads
│   │   │   ├── response/         # ApiResponse, JwtResponse, ErrorResponse wrappers
│   │   │   ├── security/         # SecurityConfig, JWT filter/utils, LoginAttemptService, AccessChecker, SwaggerConfig
│   │   │   ├── service/          # Business logic interfaces and implementations
│   │   │   └── utils/            # AfterCommit transaction hook and UserDetail adapter
│   │   └── resources/            # application.yml, application-dev.yml, application-prod.yml
│   └── test/                     # Testcontainers integration test suite (59 tests) and application-test.yml
├── .env.example                  # Environment variable template
├── Dockerfile                    # Multi-stage JDK 21 build + non-root JRE 21 runtime
├── docker-compose.yml            # Local PostgreSQL 16 + app stack
├── pom.xml                       # Maven build & dependencies
└── render.yaml                   # Render deployment blueprint
```

## Challenges & Learnings

- **Testcontainers Compatibility with Docker Engine 29 & JUnit BOM:** Testcontainers' default `1.20.4` release failed against Docker Engine 29 (`client version 1.32 is too old`), and an explicit `junit.version` property in `pom.xml` broke transitive JUnit 4 resolution needed by Testcontainers. Pinning `testcontainers.version` to `1.21.4` and keeping `junit-bom` `5.11.4` in `<dependencyManagement>` resolved both issues.
- **`@Async` Proxying and Interface Injection:** Enabling `@Async` defaults to JDK dynamic proxies (`proxyTargetClass = false`), which caused `BeanNotOfRequiredTypeException` when `CommentService` injected concrete `TelegramService` instead of `ITelegramService`. Switching to interface injection and `@EnableAsync(proxyTargetClass = true)` fixed proxy wiring cleanly.
- **Entity Equality Bug in Role Checks:** `CommentService.deleteComment` originally checked `user.getRoles().contains(new Role("ADMIN"))`, which always returned `false` because `Role` did not override `equals()`/`hashCode()`. Checking role names via `Role::getName` fixed `ADMIN`/`MANAGER` comment moderation.
- **Validation & `Optional` Null-Safety Pitfalls:** Using `@NotEmpty` on `LocalDateTime` caused validator exceptions (`500`) instead of `400`, missing `@Valid` annotations let malformed payloads hit PostgreSQL, and `.get()` on `Optional` threw `NoSuchElementException` instead of `404 ResourceNotFoundException`. Auditing every DTO and controller standardized `400`/`404` responses across the API.

## Future Improvements

- Replace `spring.jpa.hibernate.ddl-auto=update` and `ApplicationReadyEvent` seeding with **Flyway** or **Liquibase** schema migrations.
- Migrate login rate limiting from in-memory `ConcurrentHashMap` to **Redis + Bucket4j** (keyed on IP + username) for multi-instance support.
- Store **SHA-256 hashes** of `calendarToken` values in PostgreSQL and add a token revocation endpoint (`DELETE /api/v1/calendar/private/token`).
- Refactor notifications to Spring `ApplicationEventPublisher` + `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)` or a **Transactional Outbox** for guaranteed delivery.
- Add pagination and filtering on collection endpoints (`get-all-tasks`, `get-all-projects`, `get-all-users`) and optimize `AccessChecker` with `EXISTS` JPQL queries.
- Clean up legacy `/public/` URL segments on authenticated routes alongside frontend clients.
- Complete file attachment storage integration (referenced by the `Attachment` entity and `IAttachmentService`).

<!-- TODO: Uncomment and verify once deployed on Render
## Deployment

Deployed on **Render** using `render.yaml` and the multi-stage `Dockerfile`:

- **Live API:** `https://your-render-url.onrender.com`
- **Swagger UI:** `https://your-render-url.onrender.com/docs`
- **Health Check:** `/api/v1/ping/check`
-->

## Contact

- **Author:** Rohit Gupta — [rohitgupta16685@gmail.com](mailto:rohitgupta16685@gmail.com) — [GitHub (@vilgad)](https://github.com/vilgad)
<!-- TODO: Add LinkedIn / portfolio link if desired -->

<!-- TODO: Uncomment after adding a LICENSE file to the repository root
## License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.
-->
