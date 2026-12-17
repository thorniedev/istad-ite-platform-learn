-- liquibase formatted sql
-- changeset istad:011-add-locked-until-to-users

ALTER TABLE users
    ADD COLUMN IF NOT EXISTS locked_until TIMESTAMPTZ;