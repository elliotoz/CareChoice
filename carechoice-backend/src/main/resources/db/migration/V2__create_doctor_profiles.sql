-- CareChoice Migration V2
-- Stores doctor information for appointment scheduling.

CREATE TABLE doctor_profiles (

    -- Doctor account from the existing app_users table.
    doctor_id UUID PRIMARY KEY
        REFERENCES app_users(id)
        ON DELETE CASCADE,

    -- Doctor information displayed to patients.
    full_name VARCHAR(150) NOT NULL,

    specialty VARCHAR(120) NOT NULL,

    -- Default appointment duration in minutes.
    consultation_minutes INTEGER NOT NULL DEFAULT 30
        CHECK (consultation_minutes BETWEEN 5 AND 180),

    -- Controls whether the doctor accepts appointments.
    active BOOLEAN NOT NULL DEFAULT TRUE,

    -- Audit timestamps.
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Helps find available doctors by specialty.
CREATE INDEX idx_doctor_profiles_specialty
ON doctor_profiles (specialty)
WHERE active = TRUE;
