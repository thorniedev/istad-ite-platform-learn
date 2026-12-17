-- liquibase formatted sql
-- changeset istad:008-add-two-factor-to-users

ALTER TABLE users ADD COLUMN IF NOT EXISTS two_factor_enabled BOOLEAN NOT NULL DEFAULT FALSE;