# System Design: item-cost-ledger-platform

## Keystone role
Wires retail repos #1–#4 via Kafka event contracts into one **CQRS + event-sourced** item cost ledger.

## Write path
1. `POST /api/commands/apply-cost` or Kafka `cost.facts` → **Temporal** `CostChangeWorkflow`
2. Optional approval gate (large unit cost)
3. Append `ItemCostChanged` to **Cassandra** `cost_events`
4. **MySQL** transactional outbox row
5. Publish **Kafka** `cost.events`
6. Project to read models; invalidate **Redis**

## Read path
- **REST** hot lookups with Redis read-through
- **GraphQL** `itemCostDashboard` composite query (Resilience4j circuit breaker)

## Observability
- **Prometheus** + **Grafana** dashboards (`cost.projection.lag.seconds`, event rate)
- **Dynatrace** (prod): OpenTelemetry traces from workflow → projection
- **MySQL** `poison_events` quarantine

## Canary
`deploy/k8s/canary/cost-ledger-rollout.yaml` — Argo Rollouts with Prometheus SLO gate on projection lag.

## ADRs
- `docs/adr/0001-temporal-orchestration.md`
- `docs/adr/0002-cassandra-event-store-mysql-ops.md`
- `docs/adr/0003-graphql-read-side-only.md`
