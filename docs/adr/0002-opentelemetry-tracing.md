# ADR 0002: OpenTelemetry tracing across the cost change path

## Status
Accepted

## Context
The cost ledger spans HTTP ingress, Temporal orchestration, Cassandra append, Kafka publish,
projection update, and Redis cache invalidation. Prometheus counters exist but do not show
**one trace ID** crossing async boundaries — a principal-level operability gap.

## Decision
Adopt **Micrometer Tracing → OpenTelemetry OTLP** export:

- Spring Boot auto-instrumentation for HTTP and Kafka (`observation-enabled` on template/listener)
- Manual child spans in `CostWorkflowStarter` and `CostChangeActivitiesImpl` via `TracingSpanSupport`
- Jaeger all-in-one in `docker-compose.yml` (OTLP HTTP `:4318`, UI `:16686`)
- Register `cost.projection.lag.seconds` Prometheus gauge (feeds Grafana + canary SLO)

## Consequences
- **Positive:** End-to-end trace in Jaeger for `POST /api/commands/apply-cost` through projection.
- **Positive:** Kafka consumer spans link to producer via W3C propagation (Spring Kafka observations).
- **Negative:** Temporal workflow replay does not yet use Temporal SDK OTel interceptors — activity spans are the boundary for now.
