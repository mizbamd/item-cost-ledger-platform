package io.reference.cost.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ItemCostChangedEvent(
        UUID eventId,
        String streamId,
        int version,
        int clubNbr,
        int itemNbr,
        BigDecimal unitCost,
        String currency,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        String source,
        String lineageRef,
        String legacySupplierId,
        Instant occurredAt,
        String idempotencyKey) {
}
