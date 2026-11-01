-- V1: Create the training_session table
-- Stores individual training sessions recorded by the athlete.
-- Training load (TRIMP) feeds the acute:chronic workload ratio.

CREATE TABLE training_session (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_date    DATE            NOT NULL,
    sport           VARCHAR(50)     NOT NULL,
    duration_minutes INT            NOT NULL,
    average_heart_rate INT,
    max_heart_rate  INT,
    distance_metres INT,
    training_load   DOUBLE          NOT NULL,
    external_id     VARCHAR(100),
    created_at      TIMESTAMP       NOT NULL,
    updated_at      TIMESTAMP       NOT NULL
);

-- Index on session_date for workload window queries (acute/chronic)
CREATE INDEX idx_training_session_date ON training_session (session_date);

-- Index on external_id for deduplication during wearable sync
CREATE INDEX idx_training_session_external_id ON training_session (external_id);
