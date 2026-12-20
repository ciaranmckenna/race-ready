-- V2: Record where each session's Training Load came from (ADR 0001).
-- Existing rows were recorded as TRIMP (see V1), so they are backfilled
-- with that value. New rows must supply a source explicitly.

ALTER TABLE training_session
    ADD COLUMN training_load_source VARCHAR(20) DEFAULT 'TRIMP' NOT NULL;

ALTER TABLE training_session
    ALTER COLUMN training_load_source DROP DEFAULT;
