package io.reference.cost.api;

import io.reference.cost.cache.CostCacheService;
import io.reference.cost.domain.ApplyCostCommand;
import io.reference.cost.domain.ItemCostChangedEvent;
import io.reference.cost.domain.ItemCostView;
import io.reference.cost.ops.ProjectionCheckpointEntity;
import io.reference.cost.ops.ProjectionCheckpointRepository;
import io.reference.cost.projection.CostProjectionService;
import io.reference.cost.temporal.CostWorkflowStarter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class CostController {

    private final CostWorkflowStarter workflowStarter;
    private final CostProjectionService projectionService;
    private final CostCacheService cacheService;
    private final ProjectionCheckpointRepository checkpointRepository;

    public CostController(
            CostWorkflowStarter workflowStarter,
            CostProjectionService projectionService,
            CostCacheService cacheService,
            ProjectionCheckpointRepository checkpointRepository) {
        this.workflowStarter = workflowStarter;
        this.projectionService = projectionService;
        this.cacheService = cacheService;
        this.checkpointRepository = checkpointRepository;
    }

    @PostMapping("/commands/apply-cost")
    public ItemCostChangedEvent applyCost(@RequestBody ApplyCostRequest request) {
        ApplyCostCommand command = request.toCommand();
        return workflowStarter.start(command);
    }

    @GetMapping("/costs/clubs/{clubNbr}/items/{itemNbr}")
    public ResponseEntity<ItemCostView> currentCost(@PathVariable int clubNbr, @PathVariable int itemNbr) {
        return cacheService.get(clubNbr, itemNbr)
                .or(() -> projectionService.findCurrent(clubNbr, itemNbr).map(view -> {
                    cacheService.put(view);
                    return view;
                }))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/costs/clubs/{clubNbr}/items/{itemNbr}/margin")
    public ResponseEntity<MarginResponse> margin(
            @PathVariable int clubNbr,
            @PathVariable int itemNbr,
            @RequestParam BigDecimal retailPrice) {
        return projectionService.findCurrent(clubNbr, itemNbr)
                .map(view -> {
                    BigDecimal margin = retailPrice.subtract(view.unitCost())
                            .divide(retailPrice, 4, RoundingMode.HALF_UP);
                    return ResponseEntity.ok(new MarginResponse(view.unitCost(), retailPrice, margin));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/admin/projections/status")
    public List<ProjectionCheckpointEntity> projectionStatus() {
        return checkpointRepository.findAll();
    }

    public record ApplyCostRequest(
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

        ApplyCostCommand toCommand() {
            return new ApplyCostCommand(
                    clubNbr,
                    itemNbr,
                    unitCost,
                    currency == null ? "USD" : currency,
                    effectiveFrom,
                    effectiveTo,
                    source == null ? "API" : source,
                    lineageRef == null ? "" : lineageRef,
                    legacySupplierId == null ? "000000" : legacySupplierId,
                    idempotencyKey == null ? UUID.randomUUID().toString() : idempotencyKey);
        }
    }

    public record MarginResponse(BigDecimal unitCost, BigDecimal retailPrice, BigDecimal marginPct) {
    }
}
