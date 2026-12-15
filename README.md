# Task Management System

A Kanban-style task board backed by **Java 21, Spring Boot, JPA, and Spring Security HTTP Basic**.

## Features
- Task create / list / update / delete; filter by status through API
- Move tasks between To Do, In Progress, and Done; set priority and deadline
- Demo HTTP Basic login; file-backed H2 database

## Run
Requires Java 21 and Maven 3.9+:

```bash
# macOS / Linux
DEMO_PASSWORD=your-local-password mvn spring-boot:run
# Windows PowerShell
$env:DEMO_PASSWORD='your-local-password'; mvn spring-boot:run
```

Visit http://localhost:8081 and sign in with **demo** / your password.

Example: `curl -u demo:your-local-password http://localhost:8081/api/tasks`

Run tests with `mvn test`.

## Limitations / roadmap
Authentication is a **single fixed demo account**, not registration. It is not a production identity system. Tasks are shared within the demo database. Next upgrades: account registration, hashed database credentials, ownership checks, CSRF strategy, broader integration coverage, Docker and PostgreSQL. Do not deploy without hardening.

## Code formatting

Run these commands from the project root. The Java check and API tests also run in GitHub Actions.

```bash
mvn spotless:apply
mvn spotless:check test
npx --yes prettier@3.6.2 --write 'src/main/resources/static/**/*.{js,jsx,html,css}'
```
