# Cost Is a Ledger: CQRS + Event Sourcing for Effective-Dated Item Cost

Retail sub-series **keystone** — wires Kafka (#1), Redis (#2), ELK patterns (#3), and planogram item context (#4) into one **effective-dated cost ledger**.

## Problem

Item cost changes are facts, not updates. Negotiations execute, supplier costs shift, zones roll up — downstream pricing needs **current cost**, **historical cost**, and **proof of lineage**.

## Architecture

```
Kafka cost.facts / cost.events
  → Temporal CostChangeWorkflow (orchestration)
  → Cassandra event store (append-only)
  → Projections → Redis read cache
  → REST + GraphQL APIs
MySQL: outbox, checkpoints, poison quarantine
Prometheus + Grafana: projection lag SLOs
Dynatrace: OTel traces (prod narrative)
Argo Rollouts: canary projection workers
```

## Keystone integrations

| Repo | Contract |
|---|---|
| supplier-golden-record-platform | `cost.facts` via ACL adapter |
| supplier-negotiation-observability | `DEAL_EXECUTED` → cost command |
| location-reference-cache | `club_nbr → cost_zone` map |
| microspace-planogram-platform | `item_nbr` linkage in samples |

## Run

```bash
mvn test
docker compose up --build
./scripts/demo.sh
```

Grafana: http://localhost:3000 (admin/admin)  
GraphiQL: http://localhost:8090/graphiql
