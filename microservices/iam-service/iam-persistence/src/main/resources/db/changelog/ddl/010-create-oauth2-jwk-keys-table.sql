-- liquibase formatted sql
-- changeset istad:010-create-oauth2-jwk-keys-table

CREATE TABLE IF NOT EXISTS oauth2_jwk_keys (
                                               id          VARCHAR(100) PRIMARY KEY,
    public_key  TEXT NOT NULL,
    private_key TEXT NOT NULL,
    algorithm   VARCHAR(20) NOT NULL DEFAULT 'RS256',
    active      BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
    );