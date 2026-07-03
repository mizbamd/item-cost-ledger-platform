#!/usr/bin/env bash
set -euo pipefail
BASE="${BASE_URL:-http://localhost:8090}"

echo "== apply negotiated cost for item 10001 club 1234 =="
curl -s -X POST "$BASE/api/commands/apply-cost" -H "Content-Type: application/json" -d '{
  "clubNbr": 1234,
  "itemNbr": 10001,
  "unitCost": 2.35,
  "currency": "USD",
  "effectiveFrom": "2026-06-15",
  "source": "NEGOTIATION",
  "lineageRef": "corr-NEG-2026-004821",
  "legacySupplierId": "004821",
  "idempotencyKey": "demo-negotiation-001"
}'
echo
echo "== REST current cost =="
curl -s "$BASE/api/costs/clubs/1234/items/10001"
echo
echo "== GraphQL dashboard =="
curl -s -X POST "$BASE/graphql" -H "Content-Type: application/json" -d '{
  "query": "{ itemCostDashboard(clubNbr: 1234, itemNbr: 10001, retailPrice: 2.99) { marginPct projectionLagSeconds cost { unitCost costZone } } }"
}' | head -c 500
echo
