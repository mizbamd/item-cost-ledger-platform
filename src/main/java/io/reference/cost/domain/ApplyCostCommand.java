package io.reference.cost.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record ApplyCostCommand(
        int clubNbr,
        int itemNbr,
        BigDecimal unitCost,
        String currency,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        String source,
        String lineageRef,
        String legacySupplierId,
        String idempotencyKey) {

    public String streamId() {
        return clubNbr + ":" + itemNbr;
    }
}
