# API Reference

Interactive Swagger UI is available at `http://localhost:8080/docs` (OpenAPI JSON at `/v3/api-docs`).

> **Access model:** every route requires a valid JWT except `POST /api/v1/auth/login`, `POST /api/v1/users` (registration), `GET /api/v1/ping`, `GET /api/v1/calendar/feed/{token}.ics`, Swagger UI/OpenAPI docs, and `OPTIONS` preflight requests. Read endpoints are open to any authenticated user (see [Known Limitations](DESIGN.md#known-limitations)); write endpoints are role- and ownership-checked.

### Health & Authentication

| Method | Path | Description | Auth Required |
| --- | --- | --- | --- |
| `POST` | `/api/v1/auth/login` | Authenticate with `username` and `password`; returns JWT (rate-limited) | No (rate-limited) |
| `GET` | `/api/v1/ping` | Service health check (`"OK"`) | No |

### Users

| Method | Path | Description | Auth Required |
| --- | --- | --- | --- |
| `GET` | `/api/v1/users` | List all users | Authenticated |
| `POST` | `/api/v1/users` | Register a new user (always gets the `USER` role; sends welcome email) | No |
| `GET` | `/api/v1/users/by-email` | Get a user by email (`?email=`) | Authenticated |
| `GET` | `/api/v1/users/by-username` | Get a user by username (`?username=`) | Authenticated |
| `GET` | `/api/v1/users/{userId}` | Get a user by ID | Authenticated |
| `PUT` | `/api/v1/users/{userId}` | Update profile (`name`, `dob`) | `ADMIN` or self |
| `DELETE` | `/api/v1/users/{userId}` | Delete a user and send confirmation email | `ADMIN` |
| `GET` | `/api/v1/users/{userId}/kanban` | A user's tasks grouped by `Status` | Authenticated |
| `GET` | `/api/v1/users/{userId}/projects` | List projects a user belongs to | Authenticated |
| `GET` | `/api/v1/users/{userId}/tasks` | List tasks assigned to a user | Authenticated |
| `GET` | `/api/v1/users/{username}/mentioned-comments` | List comments that mention a user | Authenticated |
| `PUT` | `/api/v1/users/me/password` | Change the authenticated user's password | Authenticated |
| `PUT` | `/api/v1/users/me/telegram-chat` | Link the authenticated user's Telegram chat from bot updates | Authenticated |
| `PUT` | `/api/v1/users/{userId}/role` | Set a non-`ADMIN` role for a non-`ADMIN` user (`?role=`) | `ADMIN` |
| `DELETE` | `/api/v1/users/{userId}/tasks` | Unassign all tasks from a user | `ADMIN` |
| `DELETE` | `/api/v1/users/{userId}/tasks/{taskId}` | Unassign one task from a user | `ADMIN` or `MANAGER` (project member) |

### Projects

| Method | Path | Description | Auth Required |
| --- | --- | --- | --- |
| `GET` | `/api/v1/projects` | List all projects | Authenticated |
| `POST` | `/api/v1/projects` | Create a project | `ADMIN` |
| `GET` | `/api/v1/projects/kanban` | Project tasks grouped by `Status` (`?projectName=`) | Authenticated |
| `GET` | `/api/v1/projects/{id}` | Get a project by ID | Authenticated |
| `PUT` | `/api/v1/projects/{id}` | Update project details and notify members | `ADMIN` or `MANAGER` (project member) |
| `DELETE` | `/api/v1/projects/{id}` | Delete a project and its tasks; notify members | `ADMIN` |
| `GET` | `/api/v1/projects/{projectId}/tasks` | List tasks of a project | Authenticated |
| `GET` | `/api/v1/projects/{projectId}/users` | List users assigned to a project | Authenticated |
| `PUT` | `/api/v1/projects/{projectId}/users/{userId}` | Add a user to a project and send email | `ADMIN` or `MANAGER` (project member) |

### Tasks

| Method | Path | Description | Auth Required |
| --- | --- | --- | --- |
| `GET` | `/api/v1/tasks` | List all tasks | Authenticated |
| `POST` | `/api/v1/tasks` | Create a task (defaults: `To Do`, `Low`) | `ADMIN` or `MANAGER` |
| `GET` | `/api/v1/tasks/{taskId}` | Get a task by ID | Authenticated |
| `PUT` | `/api/v1/tasks/{taskId}` | Update task fields (sets `completedAt` on completion) | `ADMIN` or `MANAGER` (project member) |
| `GET` | `/api/v1/tasks/{taskId}/project` | Get the project a task belongs to | Authenticated |
| `GET` | `/api/v1/tasks/{taskId}/users` | List users assigned to a task | Authenticated |
| `PUT` | `/api/v1/tasks/{taskId}/priority` | Update task priority (`?priority=`) | `ADMIN` or `MANAGER` (project member) |
| `PUT` | `/api/v1/tasks/{taskId}/status` | Update task status (`?status=`) | `ADMIN` or `MANAGER` (project member) |
| `DELETE` | `/api/v1/tasks/{taskId}/users` | Unassign every user from a task (the task itself is kept) | `ADMIN` or `MANAGER` (project member) |
| `PUT` | `/api/v1/tasks/{taskId}/project/{projectId}` | Attach a task to a project | `ADMIN` or `MANAGER` (member of both) |
| `PUT` | `/api/v1/tasks/{taskId}/users/{userId}` | Assign a task to a user and notify by email | `ADMIN` or `MANAGER` (project member) |

### Comments, Calendar, Reports & Telegram

| Method | Path | Description | Auth Required |
| --- | --- | --- | --- |
| `GET` | `/api/v1/calendar/download` | Download your own `.ics` file | Authenticated |
| `POST` | `/api/v1/calendar/token` | Generate or rotate your personal `.ics` feed token | Authenticated |
| `GET` | `/api/v1/calendar/feed/{token}.ics` | Public `.ics` subscription feed (access is the token) | No (token in URL) |
| `GET` | `/api/v1/comments` | List comments written by a user (`?author=`) | Authenticated |
| `POST` | `/api/v1/comments` | Create a comment or reply with `@mention` alerts | Authenticated |
| `DELETE` | `/api/v1/comments/{commentId}` | Delete a comment and its replies | Author, `ADMIN`, or `MANAGER` |
| `GET` | `/api/v1/comments/{commentId}/mentions` | List users mentioned in a comment | Authenticated |
| `GET` | `/api/v1/reports/users/{username}/productivity` | Download a productivity report as PDF | `ADMIN`, `MANAGER`, or self |
| `GET` | `/api/v1/tasks/{taskId}/comments` | List comments on a task | Authenticated |
| `GET` | `/api/v1/telegram/updates` | Fetch incoming Telegram bot updates | `ADMIN` |
| `POST` | `/api/v1/telegram/messages` | Send a message via the Telegram bot (`?chatId=&message=`) | `ADMIN` |
