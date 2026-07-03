CREATE DATABASE IF NOT EXISTS cost_ops;
USE cost_ops;

CREATE TABLE IF NOT EXISTS idempotency_keys (
    idempotency_key VARCHAR(128) PRIMARY KEY,
    stream_id VARCHAR(128) NOT NULL
);

CREATE TABLE IF NOT EXISTS poison_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    topic VARCHAR(128) NOT NULL,
    payload TEXT NOT NULL,
    error_message TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS outbox_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    aggregate_id VARCHAR(128) NOT NULL,
    event_type VARCHAR(64) NOT NULL,
    payload JSON NOT NULL,
    published BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at TIMESTAMP NULL,
    INDEX idx_outbox_unpublished (published, created_at)
);

CREATE TABLE IF NOT EXISTS projection_checkpoints (
    projection_name VARCHAR(64) PRIMARY KEY,
    last_version BIGINT NOT NULL DEFAULT 0,
    state VARCHAR(32) NOT NULL DEFAULT 'LIVE',
    lag_seconds BIGINT NOT NULL DEFAULT 0,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS poison_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    topic VARCHAR(128) NOT NULL,
    payload TEXT NOT NULL,
    error_message TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS club_cost_zone_map (
    club_nbr INT PRIMARY KEY,
    cost_zone VARCHAR(64) NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS approval_tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    workflow_id VARCHAR(128) NOT NULL,
    club_nbr INT NOT NULL,
    item_nbr INT NOT NULL,
    proposed_cost DECIMAL(12,4) NOT NULL,
    prior_cost DECIMAL(12,4),
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL
);

INSERT INTO club_cost_zone_map (club_nbr, cost_zone) VALUES
    (1234, 'ZONE-SOUTH-01'),
    (8888, 'ZONE-SOUTH-02'),
    (4821, 'ZONE-EAST-01')
ON DUPLICATE KEY UPDATE cost_zone = VALUES(cost_zone);

INSERT INTO projection_checkpoints (projection_name, last_version, state, lag_seconds) VALUES
    ('current-cost-by-club-item', 0, 'LIVE', 0),
    ('cost-by-zone-item', 0, 'LIVE', 0),
    ('cost-history', 0, 'LIVE', 0)
ON DUPLICATE KEY UPDATE projection_name = projection_name;
