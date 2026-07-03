package io.reference.cost.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApplyCostCommandTest {

    @Test
    void streamIdCombinesClubAndItem() {
        ApplyCostCommand command = new ApplyCostCommand(
                1234,
                10001,
                new BigDecimal("2.47"),
                "USD",
                LocalDate.parse("2026-06-01"),
                null,
                "NEGOTIATION",
                "corr-NEG-2026-004821",
                "004821",
                "idem-1");
        assertEquals("1234:10001", command.streamId());
    }
}
