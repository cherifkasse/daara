-- V2__add_version_to_daaras.sql
ALTER TABLE daaras
    ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;