# Security Incident Tracker

A web application for security teams to log incidents, assign them to analysts and track them to closure, with a full change history and SQL-based reports.

## Features

- **Incident management:** create, view and edit incidents, each with a severity and an affected asset.
- **Status workflow:** `OPEN` → `IN_PROGRESS` → `CLOSED`. An incident in progress can go back to open, and a closed one can be reopened.
- **Search:** filter by status and severity, search titles, and page through results.
- **Notes and history:** add investigation notes and see who made each change.
- **Roles:** analyst and lead permissions.
- **Reports:** open incidents per analyst, average closure time by severity, assets with repeat incidents, analyst ranking and above-average assets.
- **Security:** BCrypt password hashing, CSRF protection, parameterised queries and safe rendering of user text.

| Action | Analyst | Lead |
|---|---|---|
| Create, edit and add notes | Yes | Yes |
| Start, close and return to open | Yes | Yes |
| Choose who a new incident is assigned to | No (assigned to self) | Yes |
| Reassign an incident | No | Yes |
| Reopen a closed incident | No | Yes |

## Tech stack

Java 21, Spring Boot 4, Spring Security, JdbcTemplate, PostgreSQL, Flyway, HTML, CSS, JavaScript, JUnit, Mockito, GitHub Actions.

## Setup

**Prerequisites:** JDK 21, Maven and PostgreSQL running on `localhost:5432` with the `postgres` user.

1. Clone the repository.
   ```bash
   git clone https://github.com/harshXrathore/incident-tracker.git
   cd incident-tracker
   ```
2. Create the application and test databases.
   ```bash
   psql -U postgres -f setup.sql
   ```
3. Set two environment variables.

   | Variable | Purpose |
   |---|---|
   | `DB_PASSWORD` | Your PostgreSQL password |
   | `APP_PASSWORD` | Initial password for the sample users |

   ```bash
   # Linux or macOS
   export DB_PASSWORD='your-db-password'
   export APP_PASSWORD='choose-a-password'
   ```
   ```powershell
   # Windows PowerShell
   $env:DB_PASSWORD="your-db-password"
   $env:APP_PASSWORD="choose-a-password"
   ```
4. Start the application.
   ```bash
   mvn spring-boot:run
   ```
5. Open http://localhost:8080 and log in.

| Username | Role |
|---|---|
| `Meera` | Lead |
| `Asha` | Analyst |
| `Ravi` | Analyst |

Flyway creates the tables and sample data on first start. `APP_PASSWORD` is applied only to users who have no password yet, so changing it later does not reset existing passwords.

## API

All endpoints need a logged-in session. Requests that change data also need the CSRF token in the `X-XSRF-TOKEN` header.

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/incidents` | Search (`status`, `severity`, `q`, `page`, `size`) |
| POST | `/api/incidents` | Create |
| GET, PUT | `/api/incidents/{id}` | View or edit |
| PUT | `/api/incidents/{id}/status/{status}` | Change status |
| PUT | `/api/incidents/{id}/assignee/{userId}` | Reassign (lead only) |
| GET, POST | `/api/incidents/{id}/notes` | List or add notes |
| GET | `/api/incidents/{id}/history` | Change history |
| GET | `/api/reports/{name}` | `open-per-analyst`, `avg-closure-hours`, `repeat-assets`, `analyst-rank`, `above-average-assets` |
| GET | `/api/users`, `/api/assets`, `/api/me` | Lookup data and current user |

## Project structure

```
src/main/java/com/harsh/tracker/
  controller/   REST endpoints
  service/      business rules and transactions
  repository/   SQL queries
  dto/          request objects and validation
  model/        severity and status values
  security/     login and roles
  exception/    error handling
src/main/resources/
  db/migration/ Flyway scripts
  static/       web pages
src/test/       unit and database tests
```

## Database

```mermaid
erDiagram
    users ||--o{ incidents : "is assigned"
    assets ||--o{ incidents : "is affected by"
    incidents ||--o{ incident_notes : has
    incidents ||--o{ incident_history : has
    users ||--o{ incident_notes : writes
    users |o--o{ incident_history : makes
```

## Tests

```bash
mvn test
```

Set `DB_PASSWORD` first. The database tests delete all incidents in `tracker_test`, and never in `tracker`. GitHub Actions runs the build and tests on every push and pull request.

## Limitations

- Built for local use over plain HTTP. Do not host it publicly as it is.
- No screens for managing users or assets.
- No automated tests for the web pages or HTTP endpoints.
