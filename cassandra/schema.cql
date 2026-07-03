CREATE KEYSPACE IF NOT EXISTS cost_ledger
WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1};

USE cost_ledger;

CREATE TABLE IF NOT EXISTS cost_events (
    stream_id text,
    version int,
    event_id timeuuid,
    event_type text,
    payload text,
    occurred_at timestamp,
    idempotency_key text,
    PRIMARY KEY ((stream_id), version)
) WITH CLUSTERING ORDER BY (version ASC);

CREATE TABLE IF NOT EXISTS cost_current_by_club_item (
    club_nbr int,
    item_nbr int,
    unit_cost decimal,
    currency text,
    effective_from date,
    effective_to date,
    source text,
    lineage_ref text,
    last_event_id timeuuid,
    updated_at timestamp,
    PRIMARY KEY ((club_nbr, item_nbr))
);

CREATE TABLE IF NOT EXISTS cost_by_zone_item (
    cost_zone text,
    item_nbr int,
    unit_cost decimal,
    currency text,
    effective_from date,
    updated_at timestamp,
    PRIMARY KEY ((cost_zone, item_nbr))
);

CREATE TABLE IF NOT EXISTS cost_history_by_club_item (
    club_nbr int,
    item_nbr int,
    effective_from date,
    event_id timeuuid,
    unit_cost decimal,
    currency text,
    source text,
  effective_to date,
    PRIMARY KEY ((club_nbr, item_nbr), effective_from, event_id)
) WITH CLUSTERING ORDER BY (effective_from DESC);
