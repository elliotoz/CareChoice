# CareChoice Frontend

A responsive React + TypeScript patient and administrator web interface for the existing CareChoice Spring Boot backend.

## What is included

- Landing page and protected patient / administrator navigation.
- Patient registration and login, administrator login, logout, and cookie-session restoration.
- Patient dashboard, doctor directory, specialty search, doctor detail, working hours, live appointment slots, booking, history, and cancellation.
- Administrator dashboard, appointment list / search / filters, confirmation of pending appointments, doctor registration, and doctor weekly availability creation.
- Phone, tablet, and desktop layouts with a collapsible mobile menu.
- Real API requests to the existing backend. **No mock appointment data.**
- Loading, error, empty, and confirmation states.

## Install beside the existing backend

Extract the supplied ZIP into:

```text
C:\Users\ellio\DevProjects\CareChoice\
├── carechoice-backend\
├── carechoice-frontend\
├── compose.yaml
└── .env
```

Do not overwrite or replace your existing backend, `compose.yaml`, `.env`, or PostgreSQL data.

## Requirements

- Node.js 20.x (or newer compatible version) and npm. Vite 6 supports Node 20, including 20.12.
- Spring Boot running at `http://localhost:8080`.
- PostgreSQL Docker container running through the existing CareChoice compose file.

## Start (PowerShell)

1. Start PostgreSQL using your existing Docker setup if it is not running. Do not use `docker compose down -v`.
2. Run the existing backend normally, with its environment variables loaded.
3. Open a new PowerShell terminal and run:

```powershell
cd C:\Users\ellio\DevProjects\CareChoice\carechoice-frontend
npm install
npm run dev
```

4. Open **http://localhost:5173** in your browser.

For a production build:

```powershell
npm run build
```

The built static files will be in `dist/`.

## API and session setup

- Browser requests use `/api/...` on port **5173**.
- `vite.config.ts` forwards `/api` and `/actuator` to `http://localhost:8080`.
- The application uses your backend's `JSESSIONID` cookie session and GET `/api/auth/csrf` to supply CSRF headers before POST operations.
- Authentication secrets and sessions are **not** saved in localStorage.
- Separate patient and admin backend login endpoints are used.
- React routes never grant permissions. Spring Security continues to enforce the actual permissions.

For a different backend port, copy `.env.example` to `.env`, update `VITE_BACKEND_TARGET`, and restart Vite.

## API routes used

| Role | Method | Backend endpoint |
|---|---|---|
| Public | POST | `/api/auth/register` |
| Public | POST | `/api/auth/login` |
| Public | POST | `/api/auth/admin/login` |
| Public | GET | `/api/auth/csrf` |
| Signed in | POST | `/api/auth/logout` |
| Patient | GET | `/api/auth/me` |
| Patient | GET | `/api/doctors` |
| Patient | GET | `/api/doctors/{doctorId}` |
| Patient | GET | `/api/doctors/{doctorId}/availability` |
| Patient | GET | `/api/doctors/{doctorId}/slots?date=YYYY-MM-DD` |
| Patient | POST | `/api/appointments` |
| Patient | GET | `/api/appointments/my` |
| Patient | POST | `/api/appointments/{appointmentId}/cancel` |
| Admin | GET | `/api/admin/appointments` |
| Admin | POST | `/api/admin/appointments/{appointmentId}/confirm` |
| Admin | POST | `/api/admin/doctors` |
| Admin | POST | `/api/admin/doctors/{doctorId}/availability` |

Payload fields use the previously developed API contracts. Doctor registration and schedule forms should be tested against your latest backend validation rules; if those changed, adjust `src/lib/api.ts` and the corresponding form.

## Roles and backend constraints

- Patients can find doctors, book, view history, and cancel their own future bookings.
- Admins can review/confirm bookings and add doctors/availability.
- There is **no separate doctor login or staff workspace in this version**, because these backend endpoints have not been built.
- The existing backend has no `GET /api/admin/doctors` route. The admin doctors page lists doctor names **derived from appointment records** and newly registered doctors from the current page session; it also accepts an explicit doctor UUID for scheduling. It does **not** claim to display all doctors registered in the database.
- The backend has no appointment-completion or admin-rejection endpoint; these actions are not falsely simulated in the UI.
- Confirmation and cancellation are allowed only for appropriate statuses and future appointments. The backend makes the final decision.
- All appointment times are presented in Europe/Istanbul.

## Quick test checklist

- [ ] Open the home page at 5173 and resize to mobile, tablet, desktop.
- [ ] Register a new patient, then sign in as patient.
- [ ] Browse doctors and open a doctor page.
- [ ] Choose a future workday and book an available time (PENDING).
- [ ] Verify appointment appears in My appointments.
- [ ] Sign out and sign in as administrator.
- [ ] Verify patient appointment is visible; confirm it (CONFIRMED).
- [ ] Sign in as patient; verify the confirmed appointment status.
- [ ] Cancel a future appointment; verify status changes and its time opens again.
- [ ] Sign in as administrator; register a doctor and add a weekday schedule.
- [ ] Verify a patient cannot access admin pages and admin endpoints.

## File organization

```text
carechoice-frontend/
├── public/favicon.svg
├── src/
│   ├── components/           UI components, navigation, appointment cards
│   ├── contexts/             Authentication and toast notifications
│   ├── lib/                  Typed API, data types, formatting helpers
│   ├── pages/
│   │   ├── patient/          Overview, doctors, booking, appointments
│   │   └── admin/            Overview, appointments, doctor management
│   ├── App.tsx               Routes and role-based page guards
│   ├── main.tsx
│   └── styles.css
├── index.html
├── vite.config.ts           Local backend proxy
├── tailwind.config.js
├── package.json
└── README.md
```

## Deployment note

`npm run build` produces the frontend assets only. A real deployment needs HTTPS, a backend host, and a reverse proxy routing `/api` to Spring Boot, with session-cookie and CSRF behavior checked end to end. The localhost setup is intended for the university project and local demo.
