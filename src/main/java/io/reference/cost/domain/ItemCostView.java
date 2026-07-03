package io.reference.cost.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Instant;
import java.util.UUID;

public record ItemCostView(
        int clubNbr,
        int itemNbr,
        BigDecimal unitCost,
        String currency,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        String source,
        String lineageRef,
        String costZone,
        UUID lastEventId,
        Instant updatedAt) {
}
