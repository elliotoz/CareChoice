# CareChoice — Product specification and technical handoff

**Status date:** 2026-12-16  
**Status:** Active academic full-stack project; backend foundation and identity persistence mappings implemented; application features remain in development.  
**Audience:** Codex and future developer sessions. Read together with `AGENTS.md`, `TODO.md`, actual code, and `README.md`.

## 1. Purpose and academic context

CareChoice is a **hospital appointment scheduling and decision-support system**, built for the university course **Decision Making in Health Services (IE315)**. The goal is a runnable, demonstrable web application that shows how structured decision rules can improve appointment scheduling and allow comparison of **manual, automated, and hybrid** approaches.

The project should provide an academic demonstration grounded in a recognizable hospital workflow: patients request appointments, doctors expose availability, staff coordinate and review booking decisions, and administrators manage the system. The decision-support portion should produce **explainable** recommendations and measurable comparisons, not a black-box medical diagnosis.

This is not a hospital's real clinical system. Do not use real patient records or infer medical diagnosis/treatment capabilities. The earlier Python/SQLite proof of concept is **not** the implementation target: the approved rebuild uses Java/Spring Boot, PostgreSQL, and a Next.js/TypeScript frontend.

### Planned course submission

- A Word `.docx` final report following the instructor's supplied template.
- Required report sections: **Title, Abstract (150–250 words), Introduction, Method, Conclusion, References**.
- A **5–10 minute presentation/demo video**, uploaded to YouTube as **Unlisted**, with the video URL inside the report.
- The application URL in the report if an accessible deployment is available.
- Project should be demonstrable locally even if public deployment is not finished.
- The report must distinguish design proposals from actually demonstrated and measured results.

## 2. Core product goals and scope

### Intended main capabilities — not yet implemented

1. Account registration/login and role-based access control.
2. Patient profiles and patient appointment requests.
3. Doctor profiles, specialties/departments, and time-based availability.
4. Staff-assisted appointment booking, confirmations, rescheduling and cancellation.
5. Administrator management of users/roles and hospital scheduling settings.
6. **Manual scheduling**: authorized staff choose appointments based on available slots.
7. **Automated scheduling**: deterministic system logic evaluates valid slots and recommends or assigns a slot according to approved rules.
8. **Hybrid scheduling** (intended default): system recommends, while authorized staff can inspect, approve, adjust, or override the choice with a reason.
9. Decision-support displays that explain recommendations and compare scheduling modes using consistent test scenarios.
10. Role-aware Next.js pages and a clear appointment calendar/workflow.

### Explicit non-goals for the current academic build

- No medical diagnosis, prescriptions, claims processing, real medical-record ingestion, clinical triage, or production hospital certification.
- No mobile-native app requirement; responsive web pages are the target.
- No integration with real hospital identity systems unless the user explicitly approves it.
- No transfer of modules, names, or assumptions from the user's unrelated projects.

## 3. User roles and intended permission boundaries

| Role | Planned responsibilities | Boundaries to implement |
| --- | --- | --- |
| `PATIENT` | Sign up, manage own profile, request/view/cancel or reschedule own appointments when permitted. | Only their own account and appointment data. |
| `DOCTOR` | View assigned appointments, manage available times, see minimum necessary patient booking details. | No access to unrelated patient records; no blanket admin powers. |
| `STAFF` | Coordinate appointments, use manual/hybrid workflow, assist patients, manage scheduling conflicts. | Only authorized hospital workflow actions; all sensitive actions checked server-side. |
| `ADMIN` | Manage accounts, roles, departments, scheduling rules, and system settings. | Privileged operations require authorization and accountability. |

These are **product requirements**, not implemented access-control rules yet. The seeded roles do not imply an authentication workflow exists.

## 4. Scheduling decision-support design (proposal, not yet finalized)

### Appointment lifecycle to design

Likely states include `REQUESTED`, `CONFIRMED`, `COMPLETED`, and `CANCELLED`, with rescheduling as a tracked change. **Exact statuses/transitions require review** before creating schema, enums or endpoints.

### Inputs and constraints to model

- Requested department/specialty and optionally preferred doctor.
- Doctor working hours, time off, and bookable slots.
- Appointment length, requested date/time window and hospital time zone.
- Available slots and appointment conflicts (never double-book a doctor).
- Patient preference and feasible appointment timing.
- Optional administrative scheduling policy such as waiting-time preference or fair allocation; weights and priorities are **not agreed yet**.

### Three modes

| Mode | Decision maker | Proposed behavior |
| --- | --- | --- |
| Manual | Staff | Staff selects a valid available slot and confirms booking. |
| Automated | Rules engine | Validates constraints, ranks feasible slots, and provides a recommendation or automatic assignment, subject to policy approval. |
| Hybrid | Engine + staff | Shows a recommendation with explanation; staff can approve or override a valid selection and record why. |

For reproducible demonstration, prefer a **deterministic, transparent scheduling algorithm** over an opaque model. Do not label scheduling weights as medically validated. Obtain approval for the exact algorithm and business rules before implementation.

### Comparison metrics (planned candidate metrics)

- Average time between appointment request and scheduled appointment.
- Percentage of requests assigned successfully.
- Conflicting bookings detected/prevented.
- Staff actions required per booking.
- Patient preference match rate and use of available capacity.

Define measurement methods and scenario data before making claims of improvement. Use the **same synthetic requests and available slots** across modes for fair comparisons.

## 5. Approved tech stack

| Layer | Technology | Current state |
| --- | --- | --- |
| Backend language | Java 25 (Temurin 25.0.3 verified) | Working |
| Framework | Spring Boot 4.2.0, Spring Web MVC | Working |
| Build | Maven 3.10.3 | Working |
| ORM/data | Spring Data JPA, Hibernate | Entities and two repositories initialized |
| Database | PostgreSQL 18 (18.7 observed) | Healthy Docker instance |
| Migrations | Flyway with PostgreSQL support | V1 applied and validated |
| Security | Spring Security starter | Temporary default login only |
| Validation/monitoring | Jakarta Validation, Spring Actuator | Dependencies installed; health checked |
| Frontend | Next.js with TypeScript | Planned, not created |
| Local services | Docker Compose | PostgreSQL service implemented |

Design additions (testing dependencies, auth method, CSS/UI framework, API doc library, deployment provider) must be proposed and approved rather than silently assumed.

## 6. Verified local environment and commands

**Workspace root (Windows):** `C:\Users\ellio\DevProjects\CareChoice`  
**Backend:** `carechoice-backend/`  
**Database host:** `localhost:5433` / container port `5432`  
**Backend HTTP:** `http://localhost:8080`  
**Health URL:** `http://localhost:8080/actuator/health`

The repo-root `.env` contains `CARECHOICE_DB_NAME`, `CARECHOICE_DB_USER` and `CARECHOICE_DB_PASSWORD`. Do not echo or commit credentials. `.env` is consumed by Docker Compose, **but Maven/Spring Boot also needs these environment variables loaded in its own PowerShell process**.

Known working commands from the repository root:

```powershell
docker compose up -d
mvn -f .\carechoice-backend\pom.xml -DskipTests compile
mvn -f .\carechoice-backend\pom.xml spring-boot:run
```

For full startup instructions, see `README.md`. Avoid running Spring Boot from a fresh terminal without first loading the three database environment variables. Do not replace credentials with literals in `application.properties`.

## 7. Verified code and data model — as of 2026-12-16

### Repository organization

```text
CareChoice/
├── AGENTS.md                      # Codex rules; being replaced with this handoff
├── PROJECT_CONTEXT.md             # Product specification and verified handoff
├── README.md                      # Setup and high-level status
├── TODO.md                        # Task tracker and precise next step
├── .env                           # Local secrets; NEVER commit or display
├── .gitignore
├── compose.yaml                   # Docker PostgreSQL service
└── carechoice-backend/
    ├── pom.xml
    └── src/main/
        ├── java/com/carechoice/backend/
        │   ├── CarechoiceBackendApplication.java
        │   └── identity/
        │       ├── AppUser.java
        │       ├── Role.java
        │       ├── AppUserRepository.java
        │       └── RoleRepository.java
        └── resources/
            ├── application.properties
            └── db/migration/
                └── V1__create_identity_schema.sql
```

The two repository interfaces and JPA many-to-many link are **verified in terminal logs and prior development steps**. Inspect actual code before reworking anything. Do not create duplicate files if already present.

### Applied database migration V1

`V1__create_identity_schema.sql` defines:

- `roles(id SMALLINT IDENTITY PRIMARY KEY, name VARCHAR(20) UNIQUE)` with allowed values `PATIENT`, `DOCTOR`, `STAFF`, `ADMIN`.
- `app_users(id UUID PRIMARY KEY DEFAULT gen_random_uuid(), email VARCHAR(254), password_hash VARCHAR(255), enabled BOOLEAN, email_verified BOOLEAN, created_at TIMESTAMPTZ, updated_at TIMESTAMPTZ, last_login_at TIMESTAMPTZ)`.
- A unique index on `LOWER(TRIM(email))`.
- `user_roles(user_id UUID, role_id SMALLINT, assigned_at TIMESTAMPTZ)` with composite primary key and foreign keys.
- Inserts the four roles: `PATIENT`, `DOCTOR`, `STAFF`, `ADMIN`.
- Flyway maintains `flyway_schema_history` separately.

**Important migration rule:** V1 is successfully applied. Do not modify it. Introduce `V2__...sql` for new changes after approval.

### Implemented Java classes/interfaces

- `AppUser.java`: JPA `@Entity` for `app_users`, UUID ID, normalized email, password hash, enable/verify flags, timestamps, `@PrePersist/@PreUpdate`, and a many-to-many roles relationship via `user_roles`.
- `Role.java`: `@Entity` for `roles` with `RoleName { PATIENT, DOCTOR, STAFF, ADMIN }`, `Short` ID and string-backed enum mapping.
- `AppUserRepository.java`: `JpaRepository<AppUser, UUID>`, `findByEmailIgnoreCase(String)`, `existsByEmailIgnoreCase(String)`.
- `RoleRepository.java`: `JpaRepository<Role, Short>`, `findByName(Role.RoleName)`, `existsByName(Role.RoleName)`.
- `CarechoiceBackendApplication.java`: Spring Boot application entry point.

### Verifications completed

- JDK/Maven, Docker Desktop and container PostgreSQL were verified.
- `docker compose` PostgreSQL healthy, and `psql` connection worked.
- Flyway V1 was applied successfully and verified to create tables `app_users`, `roles`, `user_roles`, `flyway_schema_history`.
- `psql` returned four `roles` rows matching planned names.
- Maven command compiled **five Java source files** with `BUILD SUCCESS` on 2026-12-16 around 06:18 Istanbul time.
- Spring Boot startup on 2026-12-16 around 06:18 found **two JPA repository interfaces**, Flyway validated V1, Hibernate initialized `EntityManagerFactory`, and Tomcat started on port 8080.
- A previous `/actuator/health` check returned `UP`.

### What has NOT been proved or implemented

- Repository methods have **not yet been exercised in an integration test** against PostgreSQL.
- No user registration API, password encoder, custom login/logout, authentication cookies/tokens, RBAC rules, patient/doctor profiles, appointment APIs, scheduling engine, comparison dashboard, or Next.js frontend.
- No performance/quality results have been measured for the scheduling strategies.
- Spring Security currently emits a **development-generated password**, which is not the final authentication design.

## 8. Known issue and resolution

An initially empty Flyway V1 file was accidentally recorded with checksum `0`. After real SQL was added, Flyway validation failed. The developer inspected the database; it had only `flyway_schema_history` and no application tables. The incorrect V1 history entry was deleted with a narrowly scoped command. Flyway subsequently applied the real V1 SQL successfully. **This is resolved. Do not perform another repair or delete schema history.**

## 9. Planned backend architecture (subject to review)

Prefer an understandable modular package organization inside `com.carechoice.backend`:

- `identity`: users, roles, authentication/authorization, security configuration, registration DTOs.
- `patient`: patient profile and permitted self-service actions.
- `doctor`: doctor profile, specialties and availability.
- `appointment`: requests, bookings, status changes, conflict protection.
- `scheduling`: rules, manual/automated/hybrid strategies and explainable decision results.
- `admin`: authorized administrative workflows.
- `common`: shared error handling, response conventions, validation, time utilities, only when justified.

Keep entities, repositories, services, controllers and DTOs distinct. Do not serialize password hashes or JPA role collections directly through public responses. Enforce authorization in server-side services and controllers. Avoid over-engineering or creating the entire package hierarchy ahead of real tasks.

### Data model to design later (not yet in V1)

`PatientProfile`, `DoctorProfile`, `Department` or `Specialty`, `DoctorAvailability`, `Appointment`, and optional scheduling decision/audit records. Exact schema, status values, relations, constraints, and migrations are **not approved yet**.

### Frontend to design later

Next.js + TypeScript responsive pages for login, registration, patient appointment request/history, doctor schedule, staff booking board, administrator controls, and scheduling comparison screen. Backend validation and authorization take precedence over client-side checks.

## 10. Development and verification standards

- Work on **one scoped task** at a time. Show a plan before edits, get approval, then make only the agreed changes.
- Provide **complete source files** for modifications, not isolated instructions to splice code into a file.
- Preserve behavior. Check Git status and review diffs before committing; ask before commit.
- Tests should include negative paths (missing role, duplicate email, invalid input, access denied, overlapping appointments) when those features exist.
- Maintain database correctness with Flyway; Hibernate `ddl-auto=validate` should remain in effect.
- Protect secrets and patient privacy; synthetic data only.
- Verify the smallest meaningful unit first, then runtime and integration behavior when applicable.
- Keep documentation truthful: **implemented**, **verified**, **planned**, and **proposed** are different statuses.
- The exact next task always lives at the top of `TODO.md`; update it after each user-confirmed completion.

## 11. Exact next task for Codex — stop after the plan

**Repository integration testing** is next, not frontend scaffolding and not immediate authentication implementation.

1. Read `AGENTS.md`, `PROJECT_CONTEXT.md`, `TODO.md`, `README.md`.
2. Inspect the current `pom.xml`, the four identity files, `application.properties`, V1 migration, and any existing tests.
3. Identify the minimum safe way to test `RoleRepository` and `AppUserRepository` against an **isolated PostgreSQL test instance**, such as Testcontainers if it fits the current build. Determine whether dependencies are already available.
4. Propose test cases: four seeded roles readable by name; case-insensitive user email lookup/existence; and repository saving/reading of a synthetic user, with transaction isolation and no pollution of the existing local database.
5. Explain which files would change, how to run one focused verification command, and likely environmental requirements.
6. **Do not write any code or change files until the user explicitly approves the plan.**

## 12. Future milestone sequence

1. Repository integration tests and stable local test strategy.
2. DTOs/input validation and password hashing, followed by safe patient account registration.
3. Authentication, login/logout and explicit RBAC enforcement with tests.
4. Patient/doctor/department and availability schemas plus services.
5. Appointment state machine, conflict-safe bookings, change/cancel flows.
6. Deterministic scheduling rules: manual, automated, and hybrid strategies.
7. Comparison metrics, reproducible sample scenarios and explanatory dashboard APIs.
8. Next.js/TypeScript frontend and role-aware experiences.
9. End-to-end tests, local demo, security review, optional deployment.
10. Final report and 5–10 minute unlisted presentation/demo, with links and accurate study results.

Each milestone needs separate review and approval. Do not assume earlier planned features were already built.

## 13. End-of-session memory protocol

At the end of a verified task, update `TODO.md` with this handoff:

```text
Date/time:
Current milestone:
Last completed task:
Verification command and exact outcome:
Files created/modified:
Decisions made:
Errors/open questions:
Next single task:
```

Update `PROJECT_CONTEXT.md` when a **product or architectural decision** changes; update `README.md` when **setup, structure, or implemented feature status** changes. New Codex sessions should recover context from these files, not from assumptions about hidden chat history.
