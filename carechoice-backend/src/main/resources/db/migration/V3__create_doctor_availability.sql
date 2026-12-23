-- CareChoice Migration V3
-- Stores recurring weekly availability for doctors.
-- Working hours are interpreted in Europe/Istanbul
-- until configurable doctor time zones are added.

CREATE TABLE doctor_availability (

    availability_id UUID PRIMARY KEY
        DEFAULT gen_random_uuid(),

    doctor_id UUID NOT NULL
        REFERENCES doctor_profiles(doctor_id)
        ON DELETE CASCADE,

    -- ISO weekday: Monday = 1, Sunday = 7
    day_of_week SMALLINT NOT NULL
        CHECK (day_of_week BETWEEN 1 AND 7),

    start_time TIME NOT NULL,

    end_time TIME NOT NULL,

    active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    -- End time must be later than start time.
    CONSTRAINT chk_availability_time
        CHECK (end_time > start_time),

    -- Prevent identical availability records.
    CONSTRAINT uq_doctor_availability
        UNIQUE (
            doctor_id,
            day_of_week,
            start_time,
            end_time
        )
);

-- Speed up searches for a doctor's active working hours.
CREATE INDEX idx_doctor_availability_lookup
ON doctor_availability (
    doctor_id,
    day_of_week
)
WHERE active = TRUE;
