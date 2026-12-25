# CareChoice

**Healthcare Appointment Scheduling and Decision Support System**

**Repository:** https://github.com/elliotoz/CareChoice  
**Updated:** 25 December 2026

## Overview

CareChoice is a responsive full-stack web application for managing healthcare appointments. Patients can register, find doctors, select available consultation slots, request bookings, and track or cancel their own appointments. Administrators can register doctors, configure weekly availability, review appointment requests, and confirm bookings. Doctors can sign in and review only their assigned appointments.

The project demonstrates a working appointment-management workflow. A broader comparison of manual, automated, and hybrid scheduling strategies is a **future-work objective**, not a completed feature. It does not provide medical diagnosis, treatment advice, or clinical triage. Use synthetic test data for demonstration.

## Completed and verified features

### Patient
- Register, sign in, sign out, and resume a session.
- View and update a personal full name; retain the existing email and account.
- Browse doctors and specialties.
- See working hours and generated bookable time slots.
- Request an appointment for a chosen doctor, date, and time.
- View upcoming bookings and their statuses.
- Cancel eligible appointments.

### Doctor
- Sign in using a doctor account.
- View a responsive doctor dashboard and appointment statistics.
- View only appointments assigned to the signed-in doctor.
- See patient names, emails, consultation dates/times, and statuses.
- Search and filter assigned appointments.

### Administrator
- Sign in through the administrator workflow.
- View appointment counts, pending requests, and records.
- Confirm pending appointments.
- Register doctor accounts and specialties.
- Configure recurring weekly doctor availability.

### Backend and security
- Java 25 and Spring Boot 4.2.0 REST API.
- PostgreSQL 18 persistence with Spring Data JPA / Hibernate.
- Six versioned Flyway migrations.
- Spring Security session authentication, role-based access control, and CSRF protection.
- BCrypt password verification.
- Slot generation based on doctor availability and consultation length.
- Booking conflict checks, including database-level overlap protection.
- Consistent Europe/Istanbul appointment time zone.
- Responsive React/TypeScript user interface built with Vite and Tailwind CSS.

## Public demo accounts

CareChoice supports three working sign-in roles: Patient, Doctor, and Administrator. The separate STAFF role is reserved for future development and does not yet have a login workflow.

**Live app:** https://carechoice-web.onrender.com/#/login

| Select role | Email | Password |
| --- | --- | --- |
| Patient | `demo.patient@carechoice.test` | `CareDemo26!` |
| Doctor | `demo.doctor@carechoice.test` | `CareDemo26!` |
| Administrator | `demo.admin@carechoice.test` | `CareDemo26!` |

The demo accounts use fictional people and sample appointments. The demo doctor is **Dr. Maya Carter (Cardiology)**, with 30-minute consultations, a daily 09:00–17:00 schedule in Europe/Istanbul, and initial pending/confirmed appointments.

**Setup requirement:** These credentials are usable on Render only after the demo-data SQL script has been executed successfully against the hosted Neon database. Local Docker accounts are not shared automatically with Neon.

**Demonstration workflow:** Sign in as Patient → choose Dr. Maya Carter → book a future free slot → sign in as Administrator → confirm the pending appointment → sign in as Doctor → view the assigned appointment.

These accounts are deliberately public for academic evaluation. Do not use them for real patient data. Remove or disable publicly accessible admin credentials after the demo.

## Implemented booking workflow

1. The administrator registers a doctor and sets consultation hours.
2. The patient selects a doctor, date, and currently available slot.
3. The system checks the proposed booking against availability and booking conflicts.
4. A valid request is recorded as **PENDING**.
5. An administrator reviews the request and can mark it **CONFIRMED**.
6. Patients can view their bookings; doctors see their own assigned bookings.

**Important distinction:** This is currently a patient-selected-slot workflow with administrator confirmation. It is **not** a completed automated scheduling optimizer or a full manual/automated/hybrid comparison engine.

## System architecture

| Layer | Technology |
| --- | --- |
| Frontend | React 18, TypeScript, Vite 6, Tailwind CSS |
| Backend | Java 25, Spring Boot 4.2.0, Maven |
| Authentication | Spring Security, server-side HTTP sessions, BCrypt, CSRF |
| Persistence | PostgreSQL 18, Spring Data JPA / Hibernate |
| Schema changes | Flyway (V1–V6) |
| Local database | Docker Compose |
| Deployment configuration | Docker image and Render Blueprint; Neon PostgreSQL |

The production Dockerfile builds the React application and packages its generated static assets inside the Spring Boot application. This allows the frontend and API to share one origin and session cookie. The React application uses hash-based routes when hosted this way (for example, `/#/patient`).

## Testing and verification

On **25 December 2026**:

- **37 backend tests passed:** 0 failures, 0 errors, 0 skipped.
- All **six Flyway migrations** validated and applied in isolated Testcontainers PostgreSQL test databases.
- The React TypeScript check and Vite production build passed.
- Browser demonstrations confirmed patient profile updates, refreshed patient greetings, doctor-specific appointment listings, and updated patient names in the doctor dashboard.

These are local and automated test results. They do **not** demonstrate a measured reduction in wait times, clinical outcomes, or scheduling performance relative to other strategies.

## Local development

Requirements: Java 25, Maven, Node.js 20+, npm, Docker Desktop.

### Database

Create a root-level `.env` file locally; it is excluded from Git:

```dotenv
CARECHOICE_DB_NAME=carechoice
CARECHOICE_DB_USER=carechoice_app
CARECHOICE_DB_PASSWORD=replace_with_a_private_password
```

Start PostgreSQL:

```powershell
docker compose up -d
```

### Backend

Load the three variables from `.env` into the PowerShell process:

```powershell
Get-Content .\.env | ForEach-Object {
    if ($_ -match '^(CARECHOICE_DB_NAME|CARECHOICE_DB_USER|CARECHOICE_DB_PASSWORD)=(.*)$') {
        Set-Item -Path "Env:$($Matches[1])" -Value $Matches[2]
    }
}
```

Start Spring Boot:

```powershell
mvn -f .\carechoice-backend\pom.xml spring-boot:run
```

The API is served at `http://localhost:8080`, and the health endpoint is `/actuator/health`.

### Frontend

In another terminal:

```powershell
npm --prefix .\carechoice-frontend ci
npm --prefix .\carechoice-frontend run dev
```

Open `http://localhost:5173`. Vite proxies `/api` to the local Spring Boot server.

### Tests

```powershell
mvn -f .\carechoice-backend\pom.xml clean test
npm --prefix .\carechoice-frontend run build
```

Backend integration tests require Docker Desktop to be running.

## Cloud deployment

The repository includes `Dockerfile`, `.dockerignore`, and `render.yaml` for a Render Docker service backed by an external PostgreSQL database, such as Neon. The Blueprint defines the following private environment variables:

- `SPRING_DATASOURCE_URL` — PostgreSQL JDBC URL, including SSL settings.
- `SPRING_DATASOURCE_USERNAME` — database username.
- `SPRING_DATASOURCE_PASSWORD` — database password.

**Deployment status:** cloud configuration has been committed and a Render deployment has been started, but a working public URL has **not yet been independently verified**. A fresh hosted database requires valid accounts, doctor profiles, and availability data before a full booking demonstration. Never commit passwords or connection strings.

## Future work (not yet developed)

1. **Manual scheduling mode:** a dedicated staff interface for assigning appointment slots on behalf of patients.
2. **Automated scheduling engine:** configurable, deterministic slot ranking and recommendation rules rather than direct patient selection alone.
3. **Hybrid scheduling mode:** recommendations with staff review, overrides, justification, and audit history.
4. **Strategy evaluation:** reproducible scenarios comparing manual, automated, and hybrid approaches for waiting time, booking success, conflicts, resource use, and preference matching.
5. **Staff portal and permissions:** separate STAFF workflows, distinct from administrator functions.
6. **Rescheduling:** change an existing appointment with conflict-safe slot reassignment.
7. **Complete doctor administration:** searchable doctor directory, profile editing, disabling accounts, and doctor-managed availability.
8. **Notifications:** email or in-app reminders and booking confirmation notices.
9. **Operational improvements:** deployment smoke tests, audit logs, monitoring, backups, and automated deployment tests.
10. **Expanded hospital workflow:** department configuration, scheduling policies, and formal assessment with realistic synthetic workloads.

These items are proposals and should not be presented as implemented or experimentally evaluated.

## Project structure

```text
CareChoice/
├── carechoice-backend/        Spring Boot REST API and tests
├── carechoice-frontend/       React + TypeScript application
├── compose.yaml               Local PostgreSQL
├── Dockerfile                 Full-stack production image
├── render.yaml                Render service Blueprint
├── README.md
├── PROJECT_CONTEXT.md         Earlier planning/handoff notes
├── TODO.md                     Earlier development tracker
└── AGENTS.md                   Development guidance
```

**Documentation status:** `PROJECT_CONTEXT.md` and `TODO.md` contain earlier planning snapshots. For the December 25, 2026 completed-versus-future scope, use this README and the current application source/tests.


## Security and scope

Use demonstration accounts and fictional patient information. The system is an academic prototype and is not validated for clinical use. Do not upload patient records or expose production credentials.
