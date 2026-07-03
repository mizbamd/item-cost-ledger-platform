# ADR 0001: Temporal for cost-change orchestration

## Status
Accepted

## Decision
Use **Temporal** to orchestrate validate → approve → append → publish → project → cache invalidate.

## Rationale
Long-running human approval and projection catch-up need durable workflow state; complements choreography in pricing platform.
