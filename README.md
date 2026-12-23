# CareChoice

Hospital Appointment Scheduling and Decision Support System

For Codex project guidance, see **[AGENTS.md](AGENTS.md)**. For the detailed feature specification and verified technical handoff, see **[PROJECT_CONTEXT.md](PROJECT_CONTEXT.md)**. The current single next task is tracked in **[TODO.md](TODO.md)**.

## Project overview

CareChoice is a university **Decision Making in Health Services** final project. The goal is a web application that manages hospital appointments and compares three scheduling strategies:

- **Manual:** authorized staff schedule appointments.
- **Automated:** the system proposes or assigns appointments using configurable decision rules.
- **Hybrid (planned default):** the system recommends appointments and staff can review or adjust them.

The project is **in development**. Features described as planned are not yet available.

## Planned users and roles

| Role | Intended responsibilities |
| --- | --- |
| `PATIENT` | Manage personal details and appointment requests |
| `DOCTOR` | View assigned appointments and availability |
| `STAFF` | Help manage patients and bookings |
| `ADMIN` | Manage users, permissions, and system settings |

Roles are currently seeded in the database. Authorization rules and account workflows are **not yet implemented**.

## Technology

| Layer | Technology | Status |
| --- | --- | --- |
| Backend | Java 25, Spring Boot 4.2.0, Maven | Working locally |
| Persistence | Spring Data JPA / Hibernate | 2 entities and 2 repositories initialized at runtime |
| Database | PostgreSQL 18 (last observed server version 18.7) | Running in Docker |
| Schema migrations | Flyway | V1 applied successfully |
| Authentication | Spring Security | Starter development defaults only; custom authentication pending |
| Frontend | Next.js with TypeScript | Planned, not created |
| Containers | Docker Compose | PostgreSQL service running |

## Repository layout

```text
CareChoice/
├── .env                           # Local secrets; never commit
├── .gitignore
├── compose.yaml                   # PostgreSQL container
├── AGENTS.md                      # Codex operating rules
├── PROJECT_CONTEXT.md             # Detailed specification and handoff
├── README.md                      # Project overview / setup
├── TODO.md                        # Verified progress and next tasks
└── carechoice-backend/
    ├── pom.xml
    └── src/main/
        ├── java/com/carechoice/backend/
        │   ├── CarechoiceBackendApplication.java
        │   └── identity/
        │       ├── AppUser.java
        │       └── Role.java
        └── resources/
            ├── application.properties
            └── db/migration/
                └── V1__create_identity_schema.sql
```

The frontend directory will be added when work begins on Next.js.

## Prerequisites

- Java JDK **25**
- Apache Maven (last verified: **3.10.3**)
- Docker Desktop with Compose
- VS Code or a Java-capable IDE

## Local setup

Run commands from the **CareChoice repository root** in PowerShell.

### 1. Create local environment settings

Create `.env` in the repository root (do not commit it):

```dotenv
CARECHOICE_DB_NAME=carechoice
CARECHOICE_DB_USER=carechoice_app
CARECHOICE_DB_PASSWORD=YOUR_DB_PASSWORD_HERE
```

The database is exposed only to the local host on port **5433**. PostgreSQL uses port **5432** inside its container.

### 2. Start the database

```powershell
docker compose up -d
```

### 3. Load environment variables into the current PowerShell session

The Spring Boot datasource reads the three `CARECHOICE_DB_*` variables from its process environment. Running `docker compose` alone does not pass `.env` variables to Maven.

```powershell
Get-Content .\.env | ForEach-Object {
    if ($_ -match '^(CARECHOICE_DB_NAME|CARECHOICE_DB_USER|CARECHOICE_DB_PASSWORD)=(.*)$') {
        Set-Item -Path "Env:$($Matches[1])" -Value $Matches[2]
    }
}
```

Run Spring Boot **in that same terminal**:

```powershell
mvn -f .\carechoice-backend\pom.xml spring-boot:run
```

The local server starts on **http://localhost:8080**. To check readiness in a browser:

`http://localhost:8080/actuator/health`

### 4. Compile the backend

In another terminal:

```powershell
mvn -f .\carechoice-backend\pom.xml -DskipTests compile
```

Compilation does not require the application server to be running.

## Database schema (verified)

Flyway migration `V1__create_identity_schema.sql` created:

- `roles` — role IDs and names, with a constraint limiting names to PATIENT, DOCTOR, STAFF, ADMIN.
- `app_users` — UUID account IDs, email, password hash, account flags and timestamps.
- `user_roles` — many-to-many role assignments using `user_id` and `role_id`.
- `flyway_schema_history` — Flyway's migration records.

The four roles were confirmed in PostgreSQL. Database creation does **not** mean patient accounts, booking screens, or scheduling algorithms exist yet.

**Migration rule:** Once a Flyway migration has been applied, do not edit it. Add a new versioned migration for later schema changes.

## Current implementation status

**Last verified: December 16, 2026 (06:18, Istanbul time).**

- Spring Boot started successfully with PostgreSQL and Flyway V1.
- `/actuator/health` previously returned `UP`.
- `AppUser.java` and `Role.java` map to the existing identity tables.
- `AppUser` has a JPA many-to-many relationship to `Role` through `user_roles`; Hibernate initialized the mapping successfully.
- `AppUserRepository.java` and `RoleRepository.java` exist and compile.
- Most recent Maven compile: **BUILD SUCCESS**, compiling **five Java source files** using Java 25.
- Spring Data JPA reported **2 repository interfaces**; Flyway V1 validated and Hibernate initialized; Tomcat started on port 8080.
- **Not yet verified:** repository query behavior against PostgreSQL. Startup is not an integration test.
- **Not yet implemented:** registration, custom login/authentication, access control, patient/doctor profiles, appointments, scheduling engine, comparison metrics, or frontend.

**Next approved direction:** design one isolated PostgreSQL repository integration test. Ask for approval before creating or changing test code. For exact tasks see **[TODO.md](TODO.md)**.

## Security and data handling

- Keep `.env` and other credentials out of version control.
- Store **password hashes**, never raw passwords.
- Spring Security's generated password is a temporary development default, not the planned login system.
- Use synthetic patient data for development and academic demonstrations; avoid real patient records.
- Enforce permissions in backend services/controllers, not only in the frontend.

## Academic deliverables (planned)

- A final `.docx` report following the course template, including title, 150–250-word abstract, introduction, method, conclusion and references.
- A **5–10 minute** presentation video published on YouTube as **Unlisted**, with the URL in the report.
- An application URL in the report if a deployable app is available.

## Working agreement

Develop **one step at a time**:

1. Complete one task or command.
2. Check the output and resolve errors.
3. Mark the task complete in `TODO.md` only after verification.
4. Update this README when architecture, setup, or features change.

This repository documentation is the durable source of project progress when a chat becomes long. `AGENTS.md` gives Codex the workflow rules; `PROJECT_CONTEXT.md` provides the detailed product/engineering context; `TODO.md` records verified milestones and the next task.
