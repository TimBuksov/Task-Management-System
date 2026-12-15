# Task Management System

A Kanban-style task board backed by a Java REST API. The application demonstrates task lifecycle management, persistent task data and authenticated API access using Spring Security HTTP Basic.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring%20Boot](https://img.shields.io/badge/Spring%20Boot-3.5.6-6db33f)
![Spring%20Security](https://img.shields.io/badge/Spring%20Security-HTTP%20Basic-6db33f)
![Database](https://img.shields.io/badge/Database-H2-336699)
![Build](https://img.shields.io/badge/Build-Maven-C71A36)


## Screenshots

### Kanban Board

Organize tasks across three workflow stages: TODO, IN PROGRESS,
and DONE. Each task displays its title, description, priority,
and due date. Task status can be updated directly from the board
using a dropdown menu.

![Kanban Board](docs/screenshots/kanban-board.png)

### Create Task

Create new tasks by specifying a title, description, priority,
and due date. Newly created tasks appear in the TODO column,
ready to be managed throughout the workflow.

![Create Task](docs/screenshots/create-task.png)



Screenshot gallery is being prepared. See the [capture checklist](docs/screenshots/README.md).

## Key features

- Create tasks with a title, optional details, priority and due date.
- Organize tasks into To Do, In Progress and Done columns; change status with a dropdown and delete tasks from the board.
- Support full task updates and status-filtered listing through the REST API.
- Protect API requests with HTTP Basic authentication using a single in-memory demo account.
- Persist tasks in a local H2 database and validate task titles, status and priority.
- Show task metadata, request feedback and loading errors in a vanilla JavaScript interface.

## Architecture

```mermaid
flowchart LR
    UI[Kanban board] -->|HTTP Basic and JSON| SEC[Spring Security]
    SEC --> API[TaskController]
    API --> R[TaskRepository]
    R --> DB[(H2 database)]
```

Spring Boot serves the static HTML, CSS and JavaScript frontend. `SecurityConfig` protects API access, `TaskController` handles task operations, and Spring Data JPA persists the `Task` entity.

## Getting started

**Requirements:** JDK 21 and Maven 3.9+.

Windows PowerShell (repository root):

```powershell
$env:DEMO_PASSWORD = 'your-local-demo-password'
mvn spring-boot:run
```

macOS / Linux:

```bash
DEMO_PASSWORD=your-local-demo-password mvn spring-boot:run
```

Open [http://localhost:8081](http://localhost:8081). Enter username `demo` and the password you set in the application fields, then select **Load tasks**. The static page is public, but API access requires credentials. Use only a local demo password.

## Configuration

The application uses a file-backed H2 database under `data/`. Local data is ignored by Git. Optional environment variables: `PORT`, `DB_URL`, `DB_USER`, and `DB_PASSWORD`. The H2 web console is disabled.

## REST API

Base URL: `http://localhost:8081/api` (HTTP Basic credentials required).

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/tasks` | List tasks; optional `?status=TODO` |
| POST | `/tasks` | Create task (201) |
| PUT | `/tasks/{id}` | Replace task details |
| PATCH | `/tasks/{id}/status` | Change task status |
| DELETE | `/tasks/{id}` | Delete task (204) |

Example request (`POST /api/tasks`):

```json
{
  "title": "Review API documentation",
  "details": "Check request and response examples",
  "priority": "HIGH",
  "status": "TODO",
  "dueDate": "2026-12-20"
}
```

Status values: `TODO`, `IN_PROGRESS`, `DONE`. Priority values: `LOW`, `MEDIUM`, `HIGH`. New tasks default to `TODO` and `MEDIUM` if these fields are omitted. Due date is optional.

To change status, send `{"status":"DONE"}` to `PATCH /api/tasks/{id}/status`. Invalid input returns 400, missing tasks return 404, and unauthenticated API requests return 401.

## Development and testing

From the repository root:

```bash
mvn spotless:apply
mvn clean test
mvn spotless:check
```

GitHub Actions runs Java formatting checks and backend tests on pushes and pull requests. It also checks frontend formatting with Prettier 3.6.2.

### Test coverage

`TaskApiTest` checks missing-task status updates, invalid status input, task defaults and transition to Done.

To format the static frontend (requires Node.js and npm):

```bash
npx --yes prettier@3.6.2 --write 'src/main/resources/static/**/*.{js,jsx,html,css}'
```

## Scope and future improvements

This is a local demo with one fixed in-memory account and a shared task database. It has no registration or per-user ownership checks. CSRF protection is disabled in the current configuration. Do not deploy publicly without a production security design and HTTPS.

Potential improvements include account registration, database-backed credentials, task ownership, a CSRF strategy, full editing in the UI, drag-and-drop, Docker, PostgreSQL and broader integration coverage.
