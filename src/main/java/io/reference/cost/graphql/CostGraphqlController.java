package io.reference.cost.graphql;

import io.reference.cost.cache.CostCacheService;
import io.reference.cost.domain.ItemCostView;
import io.reference.cost.projection.CostProjectionService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Controller
public class CostGraphqlController {

    private final CostProjectionService projectionService;
    private final CostCacheService cacheService;

    public CostGraphqlController(CostProjectionService projectionService, CostCacheService cacheService) {
        this.projectionService = projectionService;
        this.cacheService = cacheService;
    }

    @QueryMapping
    @CircuitBreaker(name = "costRead")
    public Optional<ItemCostView> itemCost(@Argument int clubNbr, @Argument int itemNbr) {
        return cacheService.get(clubNbr, itemNbr).or(() -> projectionService.findCurrent(clubNbr, itemNbr));
    }

    @QueryMapping
    @CircuitBreaker(name = "costDashboard")
    public CostDashboard itemCostDashboard(
            @Argument int clubNbr,
            @Argument int itemNbr,
            @Argument BigDecimal retailPrice) {
        Optional<ItemCostView> cost = itemCost(clubNbr, itemNbr);
        BigDecimal margin = cost.map(view -> retailPrice.subtract(view.unitCost())
                        .divide(retailPrice, 4, RoundingMode.HALF_UP))
                .orElse(null);
        return new CostDashboard(cost.orElse(null), margin, projectionService.projectionLagSeconds());
    }

    public record CostDashboard(ItemCostView cost, BigDecimal marginPct, long projectionLagSeconds) {
    }
}
