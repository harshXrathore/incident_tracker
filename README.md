# Security Incident Tracker

A web app to log, assign and track security incidents.

Java 21, Spring Boot, Spring Security, JdbcTemplate, PostgreSQL, Flyway, HTML, CSS, JavaScript.

## Setup
1. Install JDK 21, Maven and PostgreSQL.
2. Create the databases: `psql -U postgres -f setup.sql`
3. Set `DB_PASSWORD` and `APP_PASSWORD` (bash: `export NAME=value`, PowerShell: `$env:NAME="value"`).
4. Run `mvn spring-boot:run` and open http://localhost:8080

Users: Meera (lead), Asha and Ravi (analysts). `APP_PASSWORD` sets their first password.

## Tests
`mvn test` needs `DB_PASSWORD`. It deletes incidents in `tracker_test` only.

## Design
Controller, service, repository. Report queries run straight from the controller.

```mermaid
erDiagram
    users ||--o{ incidents : "is assigned"
    assets ||--o{ incidents : "is affected by"
    incidents ||--o{ incident_notes : has
    incidents ||--o{ incident_history : has
    users ||--o{ incident_notes : writes
    users |o--o{ incident_history : makes
```

## Limits
Runs on localhost over plain HTTP. Do not host it publicly.
