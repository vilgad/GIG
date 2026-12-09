# GIG — Task & Project Management API

A Spring Boot 3 / Java 21 REST backend for teams: projects, tasks, Kanban boards, threaded comments with `@mentions`, iCalendar feeds and PDF reports. Secured with JWT, role- and ownership-based access control, and covered by 65 integration tests that run against a real PostgreSQL in CI.

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![CI](https://github.com/vilgad/GIG/actions/workflows/ci.yml/badge.svg)](https://github.com/vilgad/GIG/actions/workflows/ci.yml)

## Highlights

- **Secure by default:** every route needs a JWT except login, registration, health check and the token-protected calendar feed. `AccessChecker` scopes `MANAGER` writes to assigned projects/tasks, `LoginAttemptService` throttles brute-force attempts (`5` per `15 min` → `429` + `Retry-After: 900`), and `ApplicationExceptionHandler` returns structured `ErrorResponse` payloads without leaking internals.
- **Transactional integrity & async side effects:** core mutations run inside `@Transactional` boundaries, while SMTP emails (`AsyncMailSender`) and Telegram alerts (`TelegramService`) dispatch *after commit* (`AfterCommit`) on a bounded `@Async` pool (`core=2`, `max=4`, `queue=100`) — so a mail outage or rolled-back transaction never leaves partial state.
- **Features:** threaded comments with `@mentions`, Kanban boards per user and project, rotatable 256-bit `SecureRandom` iCal subscription links, and OpenPDF productivity reports.
- **Tested against real PostgreSQL:** **65 MockMvc integration tests** across 8 suites on a singleton `postgres:16-alpine` Testcontainers instance (with `@MockitoBean JavaMailSender`), run automatically with a Docker build in GitHub Actions on every push and PR.
- **Container-ready:** multi-stage `Dockerfile` running as a non-root user (`prod` profile by default), `docker-compose.yml` with DB healthchecks, and idempotent startup seeding (`DataInitializer`).

## Architecture

```mermaid
flowchart LR
    Client[Client / Calendar App] --> Filter["JWT filter + SecurityConfig"]
    Filter --> Controllers["REST controllers + @PreAuthorize"]
    Controllers --> Access[AccessChecker]
    Controllers --> Services["Services (@Transactional)"]
    Access --> Repos[Spring Data JPA]
    Services --> Repos
    Repos --> DB[(PostgreSQL 16)]
    Services --> Hook[After-commit hook]
    Hook --> Pool["@Async executor"]
    Pool --> Mail[SMTP]
    Pool --> TG[Telegram Bot API]
```

Layered as controller → service → repository. Data model, trade-offs and lessons learned: [docs/DESIGN.md](docs/DESIGN.md).

## Tech stack

Java 21 · Spring Boot 3.4 (Web, Security, Data JPA, Validation, Mail) · PostgreSQL 16 · JJWT · ModelMapper · SpringDoc OpenAPI · iCal4j · OpenPDF · JUnit 5, MockMvc, Testcontainers · Maven · Docker Compose · GitHub Actions · Dependabot

## Quick start

### Prerequisites

Choose either **Docker** (easiest — no Java or PostgreSQL install needed) or **Local Java**:

- **Option A — With Docker (recommended):** [Git](https://git-scm.com/) + [Docker & Docker Compose](https://docs.docker.com/get-docker/) (Docker Desktop on Windows/macOS, or Docker Engine on Linux).
- **Option B — Without Docker:** [Git](https://git-scm.com/), **Java 21 JDK** (e.g., Eclipse Temurin 21), and **PostgreSQL 16** running locally. *(Maven is not needed — `./mvnw` is included.)*
- **To run the test suite:** Java 21 JDK + a running Docker daemon (Testcontainers manages PostgreSQL automatically).

### 1. Clone and configure `.env`

```bash
git clone https://github.com/vilgad/GIG.git
cd GIG
cp .env.example .env
```

Open `.env` and update:
1. **`JWT_SECRET`** — generate a 48-byte Base64 secret:
   ```bash
   openssl rand -base64 48
   ```
2. **`DB_PASSWORD`** — set a password (Docker Compose creates the DB automatically; for local Postgres, match your local DB user/password).
3. **First `ADMIN` (recommended):** registration only creates `USER` accounts and role changes require an `ADMIN`. Set `ADMIN_USERNAME`, `ADMIN_EMAIL`, and `ADMIN_PASSWORD` (8+ characters) before the first boot.
4. **SMTP & Telegram (optional for local testing):** keep the placeholders or add your Gmail App Password / `@BotFather` token — notifications run asynchronously after commit, so unconfigured mail/Telegram only logs a warning without breaking API requests.

### 2. Run the application

**Option A — Docker Compose (starts PostgreSQL 16 + API):**

```bash
docker compose up --build
```

**Option B — Locally without Docker:**

Create the database once in PostgreSQL (`CREATE DATABASE gig_db;`), ensure `DB_HOST=localhost` in `.env`, then run:

```bash
./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run
```

### 3. Verify and try the API

First verify the server is up by opening `http://localhost:8080/api/v1/ping` (returns `OK`), then test endpoints using any of the options below:

- **Option 1 — Swagger UI (easiest in browser):**
  1. Open `http://localhost:8080/docs`.
  2. Call `POST /api/v1/users` to register (or skip if using your seeded `ADMIN`), then `POST /api/v1/auth/login` to get your JWT from `data.token`.
  3. Click **Authorize** (top right) and paste the token to call protected endpoints.
- **Option 2 — Postman (1-click import of all 49 endpoints):**
  1. In Postman, click **Import** and paste `http://localhost:8080/v3/api-docs` — this auto-generates a ready-to-use collection with all endpoints and request schemas.
  2. Call `POST /api/v1/users` then `POST /api/v1/auth/login`, copy `data.token`, and under the collection's **Authorization** tab select **Bearer Token** and paste the token.
- **Option 3 — `curl` (terminal):**

```bash
# 1) Register a user
curl -X POST http://localhost:8080/api/v1/users \
  -H 'Content-Type: application/json' \
  -d '{"name":"Alice","dob":"1998-05-14","username":"alice_dev","email":"alice@example.com","password":"Password123!"}'

# 2) Log in to receive your JWT
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"alice_dev","password":"Password123!"}'
```

### 4. Run the test suite

Ensure Docker is running, then execute all **65 integration tests** (against `postgres:16-alpine`):

```bash
./mvnw -B verify
```

The 8 test suites verify JWT enforcement (`SecurityAccessTest`), rate limiting & role lockouts (`AuthTest`, `RoleManagementTest`), cross-project `MANAGER` isolation (`TaskOwnershipTest`), comment rollback + post-commit email dispatch (`CommentTest`), bean validation (`ValidationTest`), token rotation (`CalendarTest`), and route matching (`RoutesTest`).

## API

49 endpoints under `/api/v1`: users, projects, tasks, comments, calendar, reports and Telegram. Explore them in Swagger UI or see the table in [docs/API.md](docs/API.md).

## Key design decisions

- **Deny by default, ownership-scoped writes.** A strict allowlist plus `.anyRequest().authenticated()`, and an `AccessChecker` so a manager cannot touch projects or tasks outside their own.
- **Identity comes from the token, never from the request.** Registration always creates a `USER`; only an `ADMIN` can change roles; comment author, password change and Telegram linking all use the authenticated user.
- **Notifications run after commit, asynchronously.** Core writes stay atomic and fast; delivery is best-effort (a transactional outbox is the next step).
- **Calendar apps cannot send headers,** so feeds use a rotatable 256-bit token in the URL instead of a public username-based endpoint.

## Known limitations

- Read endpoints are open to any authenticated user; only writes are role- and ownership-checked.
- Tasks that belong to no project can be edited by any `MANAGER` until they are attached to one.
- Login throttling is in-memory (resets on restart, single instance).
- Notifications are lost if the JVM stops before they are dispatched.
- No pagination, and the schema is managed by Hibernate (`ddl-auto: update`) rather than migrations.

More detail (ER diagram, trade-offs, and debugging notes on `@Async` proxy wiring, `Role` equality, and Docker 29 Testcontainers setup): [docs/DESIGN.md](docs/DESIGN.md).

## Contact

Rohit Gupta — [rohitgupta16685@gmail.com](mailto:rohitgupta16685@gmail.com) — [GitHub @vilgad](https://github.com/vilgad)
