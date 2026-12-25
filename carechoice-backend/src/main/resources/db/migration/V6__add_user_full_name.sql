-- CareChoice Migration V5
-- Store user full names without removing existing accounts.

ALTER TABLE app_users
ADD COLUMN full_name VARCHAR(120);
