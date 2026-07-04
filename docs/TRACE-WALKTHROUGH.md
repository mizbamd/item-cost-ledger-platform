# OpenTelemetry trace walkthrough

## Local run

```bash
docker compose up --build
# Jaeger UI: http://localhost:16686
# Grafana:   http://localhost:3000 (admin/admin)
```

Apply a cost change:

```bash
curl -s -X POST http://localhost:8090/api/commands/apply-cost \
  -H 'Content-Type: application/json' \
  -d '{
    "clubNbr": 4701,
    "itemNbr": 10001,
    "unitCost": 4.55,
    "currency": "USD",
    "effectiveFrom": "2026-07-01",
    "source": "NEGOTIATION",
    "lineageRef": "deal-88421"
  }'
```

## Expected trace shape (Jaeger)

```
POST /api/commands/apply-cost
└─ cost.workflow.start
   └─ cost.workflow.inline (or Temporal workflow when enabled)
      ├─ cost.activity.requiresApproval
      ├─ cost.activity.appendEvent
      ├─ cost.activity.recordOutbox
      ├─ cost.activity.publishCostChanged
      │  └─ kafka cost.events publish (Spring observation)
      ├─ cost.activity.waitProjectionCaughtUp
      └─ cost.activity.invalidateCache

kafka.consume cost.events (async listener)
└─ cost.projection.project
```

## Metrics

| Metric | Source |
|---|---|
| `cost_projection_events_total` | Micrometer counter on projection |
| `cost_projection_lag_seconds` | Gauge from MySQL checkpoint |
| HTTP / Kafka spans | OTLP → Jaeger |

## Configuration

| Env var | Default | Purpose |
|---|---|---|
| `OTEL_TRACING_ENABLED` | `true` | Toggle trace export |
| `OTEL_EXPORTER_HOST` | `localhost` | Jaeger OTLP HTTP host |
