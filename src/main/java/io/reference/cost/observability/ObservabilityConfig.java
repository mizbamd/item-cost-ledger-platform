package io.reference.cost.observability;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.reference.cost.projection.CostProjectionService;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

@Configuration
public class ObservabilityConfig {

    private final MeterRegistry meterRegistry;
    private final CostProjectionService projectionService;

    public ObservabilityConfig(MeterRegistry meterRegistry, CostProjectionService projectionService) {
        this.meterRegistry = meterRegistry;
        this.projectionService = projectionService;
    }

    @PostConstruct
    void registerProjectionLagGauge() {
        Gauge.builder("cost.projection.lag.seconds", projectionService, CostProjectionService::projectionLagSeconds)
                .description("Seconds between last committed event and projection checkpoint")
                .register(meterRegistry);
    }
}
