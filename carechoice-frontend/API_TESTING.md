# CareChoice frontend testing notes

The frontend is designed for the API endpoints already exercised through PowerShell. The exact frontend payloads appear in `src/lib/api.ts`.

## Known successful backend workflows

- Patient login: HTTP 200.
- Patient appointment booking: HTTP 201, status PENDING.
- Patient cancellation: HTTP 200, status CANCELLED.
- Patient appointment history: HTTP 200, updated status shown.
- Doctor's cancelled time slot: available again.
- Admin login: HTTP 200.
- Admin appointment listing: HTTP 200.
- Admin confirmation: HTTP 200, status CONFIRMED.
- Patient cannot read admin appointments: HTTP 403.

## Areas to verify on the real machine

- The browser-based cookie and CSRF workflow through the Vite proxy.
- The precise response shape for patient `GET /api/auth/me`.
- Doctor registration request and response fields, especially doctorId.
- Doctor availability creation form against backend time validation.
- Doctor listing response and specialization labels.
- Cancellation immediately after an admin confirmation.
- Mobile menu and card layouts at approximately 375, 768, and 1366 CSS pixels.

This frontend does not alter database migrations or security rules. Fix any endpoint mismatches in the single API file first.
