-- liquibase formatted sql
-- changeset istad:009-create-system-security-settings-table

CREATE TABLE IF NOT EXISTS system_security_settings (
                                                        id                       INT PRIMARY KEY DEFAULT 1,
                                                        min_password_length      INT NOT NULL DEFAULT 8,
                                                        require_uppercase        BOOLEAN NOT NULL DEFAULT true,
                                                        require_lowercase        BOOLEAN NOT NULL DEFAULT true,
                                                        require_numbers          BOOLEAN NOT NULL DEFAULT true,
                                                        require_special_chars    BOOLEAN NOT NULL DEFAULT true,
                                                        max_failed_attempts      INT NOT NULL DEFAULT 5,
                                                        lockout_duration_minutes INT NOT NULL DEFAULT 15,
                                                        password_expiry_days     INT NOT NULL DEFAULT 90,
                                                        updated_by               VARCHAR(100) DEFAULT 'SYSTEM',
    updated_at               TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
    );

-- Seed initial row id = 1 if not exists
INSERT INTO system_security_settings
(id, min_password_length, require_uppercase, require_lowercase, require_numbers, require_special_chars, max_failed_attempts, lockout_duration_minutes, password_expiry_days, updated_by)
VALUES (1, 8, true, true, true, true, 5, 15, 90, 'SYSTEM')
    ON CONFLICT (id) DO NOTHING;