-- CareChoice Migration V4
-- Stores patient appointments with doctors.
-- Appointment dates and times use Europe/Istanbul.

-- Enables exclusion constraints using UUID equality.
CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE appointments (

    appointment_id UUID PRIMARY KEY
        DEFAULT gen_random_uuid(),

    patient_id UUID NOT NULL
        REFERENCES app_users(id)
        ON DELETE RESTRICT,

    doctor_id UUID NOT NULL
        REFERENCES doctor_profiles(doctor_id)
        ON DELETE RESTRICT,

    appointment_date DATE NOT NULL,

    start_time TIME NOT NULL,

    end_time TIME NOT NULL,

    status VARCHAR(20) NOT NULL
        DEFAULT 'PENDING',

    created_at TIMESTAMPTZ NOT NULL
        DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL
        DEFAULT NOW(),

    CONSTRAINT chk_appointment_time
        CHECK (end_time > start_time),

    CONSTRAINT chk_appointment_status
        CHECK (
            status IN (
                'PENDING',
                'CONFIRMED',
                'CANCELLED',
                'COMPLETED'
            )
        )
);

-- Prevent two non-cancelled appointments
-- from overlapping for the same doctor.
ALTER TABLE appointments
ADD CONSTRAINT ex_doctor_appointment_overlap
EXCLUDE USING gist (

    doctor_id WITH =,

    tsrange(
        appointment_date + start_time,
        appointment_date + end_time,
        '[)'
    ) WITH &&

)
WHERE (
    status IN (
        'PENDING',
        'CONFIRMED',
        'COMPLETED'
    )
);

-- Find a patient's appointments quickly.
CREATE INDEX idx_appointments_patient
ON appointments (patient_id, appointment_date);

-- Find a doctor's appointments by date.
CREATE INDEX idx_appointments_doctor
ON appointments (doctor_id, appointment_date);
