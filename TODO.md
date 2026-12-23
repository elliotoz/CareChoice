# CareChoice — Development Tracker

**Last updated:** 2026-12-16  
**Current phase:** Phase 2 (Identity Persistence) — completed and verified.  
**Latest verified result:** On 2026-12-16 at 14:19 (+03:00), all 5 repository integration tests passed against isolated PostgreSQL 18 with Testcontainers. Flyway V1 applied successfully. BUILD SUCCESS.  
**Next task:** Run and verify the complete Maven test suite.  
**After full Maven test verification:** Design input validation and safe user DTOs.

Use `[x]` only for work that has actually been completed and verified. Use `[ ]` for pending work.

## 1. Development environment — verified

- [x] Install and verify Temurin Java 25 (`25.0.3` at verification).
- [x] Install and verify Maven (`3.10.3` at verification).
- [x] Generate Spring Boot 4.2.0 backend with Maven.
- [x] Compile the initial Spring Boot project.
- [x] Confirm Docker Desktop / Docker Engine works.
- [x] Create `compose.yaml` for PostgreSQL 18 on host port `127.0.0.1:5433`.
- [x] Create the root `.env` file with locally generated credentials and add its exclusion to `.gitignore`.
- [x] Start the PostgreSQL container and confirm it is healthy.
- [x] Confirm database connection from `psql`.
- [x] Configure Spring Boot datasource, JPA schema validation, and Flyway.
- [x] Start Spring Boot successfully and check `/actuator/health` returns `UP`.

## 2. Database and Flyway — verified

- [x] Create `src/main/resources/db/migration`.
- [x] Create `V1__create_identity_schema.sql`.
- [x] Fix accidental Flyway V1 checksum mismatch caused by an initially empty migration.
- [x] Apply V1 successfully with Flyway.
- [x] Verify `app_users`, `roles`, `user_roles`, and `flyway_schema_history` exist.
- [x] Verify four seed role records: PATIENT, DOCTOR, STAFF, ADMIN.
- [ ] Add future database changes in **new** migrations (`V2__...sql`, etc.); do not edit applied V1.

## 3. Identity module — in progress

- [x] Create Java package `com.carechoice.backend.identity`.
- [x] Create and write `AppUser.java` with JPA mapping, UUID, account fields and timestamps.
- [x] Compile `AppUser.java` successfully.
- [x] Create and write `Role.java` with `RoleName` enum and JPA mapping.
- [x] Compile `Role.java` successfully.
- [x] Add the `AppUser` ↔ `Role` JPA many-to-many relationship through `user_roles`.
- [x] Restart Spring Boot and verify Hibernate validates the identity entities against PostgreSQL.
- [x] Add `AppUserRepository.java` with case-insensitive email lookup and existence check.
- [x] Add `RoleRepository.java` with name lookup and existence check.
- [x] Compile all five Java source files successfully (**2026-12-16 06:18 +03:00**, BUILD SUCCESS).
- [x] Verify Spring Data JPA finds **2 repository interfaces** on startup; Flyway V1 remains valid, Hibernate initializes and Tomcat starts successfully.
- [x] Add isolated PostgreSQL repository integration tests using Testcontainers.
- [x] Verify Flyway V1 applies successfully to an empty PostgreSQL 18 test database.
- [x] Verify `RoleRepository` retrieves all four seeded roles.
- [x] Verify `findByName()` and `existsByName()`.
- [x] Verify `AppUserRepository` saves and retrieves synthetic users.
- [x] Verify `findByEmailIgnoreCase()` and `existsByEmailIgnoreCase()`.
- [x] Verify email normalization and case-insensitive lookup.
- [x] Verify PostgreSQL rejects duplicate normalized email addresses.
- [x] Verify the `AppUser` ↔ `Role` relationship persists through `user_roles`.
- [x] Verify temporary test container cleanup and development database isolation.
- [x] Execute all 5 repository integration tests with zero failures, errors or skipped tests.

**Phase 2 (Identity Persistence) is complete and verified.** All 5 repository integration tests passed.

- [ ] **NEXT:** Run and verify the complete Maven test suite.
- [ ] After full Maven test verification, design input validation and safe user DTOs.
- [ ] Implement the approved input validation and safe user DTOs. Never expose password hashes.
- [ ] Add password hashing and account registration logic.
- [ ] Replace Spring Security's generated development login with application authentication.
- [ ] Add secure login/logout and backend role-based permissions.
- [ ] Add further identity unit and integration tests for validation, registration and authentication.

## 4. Patient, doctor and hospital data — planned

- [ ] Design patient profile and doctor profile models.
- [ ] Design departments/specialties and appointment locations.
- [ ] Design doctor availability / time slots.
- [ ] Write versioned Flyway migrations.
- [ ] Create matching Java entities, repositories, services and tests.
- [ ] Prepare **synthetic** sample data for demonstrations.

## 5. Appointments and decision support — planned

- [ ] Define appointment statuses and lifecycle (request, confirm, reschedule, cancel).
- [ ] Define scheduling constraints and decision criteria.
- [ ] Implement manual scheduling workflow.
- [ ] Implement automated scheduling and a deterministic recommendation/scoring approach.
- [ ] Implement hybrid scheduling (planned default), allowing staff review/override.
- [ ] Prevent double booking and enforce doctor availability.
- [ ] Implement scenario comparison metrics for the three strategies.
- [ ] Test availability, role permissions, conflicts, and cancellation edge cases.

## 6. Backend API — planned

- [ ] Patient/profile endpoints.
- [ ] Doctor/availability endpoints.
- [ ] Appointment management endpoints.
- [ ] Manual, automated and hybrid scheduling endpoints.
- [ ] Admin/staff management endpoints.
- [ ] DTO validation, error responses, and authorization tests.
- [ ] API documentation / Swagger where supported by the selected versions.

## 7. Next.js frontend — planned

- [ ] Create Next.js + TypeScript web frontend.
- [ ] Build login/registration pages.
- [ ] Build role-aware patient, doctor, staff and admin screens.
- [ ] Build appointment calendar and scheduling workflows.
- [ ] Show decision-support comparisons for manual/automated/hybrid results.
- [ ] Connect frontend to protected backend APIs.
- [ ] Test end-to-end flows with synthetic data.

## 8. Testing, deployment and submission — in progress

- [x] Establish isolated PostgreSQL integration testing with Testcontainers.
- [x] Verify identity repository integration tests (5/5 passed).
- [ ] Run and verify the complete Maven test suite.
- [ ] Expand automated backend test coverage as features are implemented and verify build and test results.
- [ ] Add deployment configuration and environment instructions.
- [ ] Verify security configuration before any public deployment.
- [ ] Validate all roles and scheduling modes with demo scenarios.
- [ ] Prepare the `.docx` final report from the professor's template.
- [ ] Include title, abstract (150–250 words), introduction, method, conclusion and references.
- [ ] Record a 5–10 minute presentation/demo.
- [ ] Upload video to YouTube as Unlisted and place its link in the report.
- [ ] Include deployed application URL if one is available.
- [ ] Final review and course submission.

## Known issues / decisions

- **Resolved (2026-12-16):** Flyway originally registered an empty V1 migration (checksum `0`), causing validation to fail after SQL was added. Database inspection showed no application tables. The single incorrect history row was removed, then full V1 applied successfully. All tables and four roles were verified.
- **Architecture:** Java 25 / Spring Boot 4.2.0 backend; PostgreSQL 18; Next.js/TypeScript frontend planned; Docker Compose for local services.
- **Roles:** PATIENT, DOCTOR, STAFF, ADMIN.
- **Scheduling modes:** Manual, Automated, Hybrid (planned default).
- **Workflow:** One command/task per chat turn. Verify before proceeding. For code creation or changes, provide **complete replacement file contents**, not partial snippets.
- **Repository status:** Five integration tests verified `AppUserRepository` and `RoleRepository` against PostgreSQL 18.
- **Integration testing:** Spring Boot 4.2.0 manages Testcontainers 2.0.5. Flyway applies migrations automatically to the isolated PostgreSQL 18 database.
- **Full Maven test suite:** Pending verification. Only `IdentityRepositoryIntegrationTest` ran during this milestone.
- **Git initialization and GitHub connection:** Postponed by developer — requires separate approval. The project has no initialized Git repository.
- **Authentication:** Application-specific authentication, password hashing, registration and role-based authorization remain unimplemented.
- **Input validation and safe user DTOs:** Design pending after full Maven test verification.
- **Security:** No credentials or personal patient information in version control, logs, or documentation.

## Verified milestone — Repository integration testing

**Date:** 2026-12-16  
**Time:** 14:19:47 (+03:00)  
**Phase:** Backend identity persistence  
**Status:** Completed, verified and approved by the developer.

### Verification environment

- Java 25.0.3
- Maven 3.10.3
- Spring Boot 4.2.0
- Testcontainers 2.0.5
- PostgreSQL 18.7
- Flyway V1
- Isolated temporary database: carechoice_identity_test

### Verification command

```powershell
mvn -f .\carechoice-backend\pom.xml "-Dtest=IdentityRepositoryIntegrationTest" test
```

### Actual verification results

| Metric | Result |
| --- | --- |
| Tests executed | 5 |
| Tests passed | 5 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Test execution time | 9.791 seconds |
| Total Maven execution time | 19.511 seconds |
| Maven result | BUILD SUCCESS |

### Verified functionality

- All four seeded hospital roles were retrieved successfully.
- RoleRepository.findByName() and existsByName() passed.
- Synthetic user creation and retrieval passed.
- AppUserRepository.findByEmailIgnoreCase() and existsByEmailIgnoreCase() passed.
- Email normalization and case-insensitive lookup passed.
- PostgreSQL duplicate email prevention passed through uq_app_users_email.
- User-role assignment and retrieval through user_roles passed.
- Flyway V1 applied successfully inside the temporary database.
- Temporary test containers were removed after execution.
- The existing development database remained unchanged.

### Files changed

- Modified: carechoice-backend/pom.xml
- Created: carechoice-backend/src/test/java/com/carechoice/backend/identity/IdentityRepositoryIntegrationTest.java

### Test dependencies added

- org.testcontainers:testcontainers-junit-jupiter
- org.testcontainers:testcontainers-postgresql

Both dependencies use test scope and Spring Boot-managed versions.

### Remaining work

- Run and verify the complete Maven test suite.
- After full Maven test verification, design input validation and safe user DTOs.
- Implement password hashing and registration after approval.
- Design and implement application authentication and authorization.
- **Git initialization and GitHub connection:** Postponed by developer — requires separate approval.

### Next single development task

Run and verify the complete Maven test suite. Wait for developer approval before starting.

## End-of-session handoff template

Copy and update this short block at the end of each session:

```text
Project: CareChoice
Date:
Current phase:
Last completed step:
Verification/output:
Files modified:
Errors or blockers:
Next exact task:
```

If the chat becomes long, upload or paste `README.md` and `TODO.md` into a new conversation. They provide the current project state, but keep the tracker accurate by checking off tasks only after verifying the results.
