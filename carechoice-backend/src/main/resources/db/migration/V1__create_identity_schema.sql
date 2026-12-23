-- CareChoice Hospital Decision Support System
-- Migration V1: User accounts and role-based access

-- 1. Define system roles
CREATE TABLE roles (
    id SMALLINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(20) NOT NULL UNIQUE,

    CONSTRAINT chk_role_name
        CHECK (name IN ('PATIENT', 'DOCTOR', 'STAFF', 'ADMIN'))
);

-- 2. Create user accounts
CREATE TABLE app_users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,

    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login_at TIMESTAMPTZ,

    CONSTRAINT chk_user_email
        CHECK (LENGTH(TRIM(email)) > 0)
);

-- Prevent duplicate emails regardless of letter case
CREATE UNIQUE INDEX uq_app_users_email
    ON app_users (LOWER(TRIM(email)));

-- 3. Connect users to their roles
CREATE TABLE user_roles (
    user_id UUID NOT NULL,
    role_id SMALLINT NOT NULL,

    assigned_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (user_id, role_id),

    CONSTRAINT fk_user_roles_user
        FOREIGN KEY (user_id)
        REFERENCES app_users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_user_roles_role
        FOREIGN KEY (role_id)
        REFERENCES roles(id)
        ON DELETE RESTRICT
);

-- Support efficient searches by role
CREATE INDEX idx_user_roles_role_id
    ON user_roles(role_id);

-- 4. Insert the four supported roles
INSERT INTO roles (name) VALUES
    ('PATIENT'),
    ('DOCTOR'),
    ('STAFF'),
    ('ADMIN');
