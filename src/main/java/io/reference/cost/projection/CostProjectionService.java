package io.reference.cost.projection;

import io.reference.cost.domain.ItemCostChangedEvent;
import io.reference.cost.domain.ItemCostView;
import io.reference.cost.ops.ClubCostZoneRepository;
import io.reference.cost.ops.ProjectionCheckpointEntity;
import io.reference.cost.ops.ProjectionCheckpointRepository;
import io.reference.cost.readmodel.ClubItemKey;
import io.reference.cost.readmodel.CostCurrentEntity;
import io.reference.cost.readmodel.CostCurrentRepository;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
public class CostProjectionService {

    private final CostCurrentRepository costCurrentRepository;
    private final ClubCostZoneRepository clubCostZoneRepository;
    private final ProjectionCheckpointRepository checkpointRepository;
    private final MeterRegistry meterRegistry;

    public CostProjectionService(
            CostCurrentRepository costCurrentRepository,
            ClubCostZoneRepository clubCostZoneRepository,
            ProjectionCheckpointRepository checkpointRepository,
            MeterRegistry meterRegistry) {
        this.costCurrentRepository = costCurrentRepository;
        this.clubCostZoneRepository = clubCostZoneRepository;
        this.checkpointRepository = checkpointRepository;
        this.meterRegistry = meterRegistry;
    }

    public void project(ItemCostChangedEvent event) {
        CostCurrentEntity entity = new CostCurrentEntity();
        entity.setKey(new ClubItemKey(event.clubNbr(), event.itemNbr()));
        entity.setUnitCost(event.unitCost());
        entity.setCurrency(event.currency());
        entity.setEffectiveFrom(event.effectiveFrom());
        entity.setEffectiveTo(event.effectiveTo());
        entity.setSource(event.source());
        entity.setLineageRef(event.lineageRef());
        entity.setLastEventId(event.eventId());
        entity.setUpdatedAt(event.occurredAt());
        costCurrentRepository.save(entity);
        updateCheckpoint(event.version());
        meterRegistry.counter("cost.projection.events").increment();
    }

    public Optional<ItemCostView> findCurrent(int clubNbr, int itemNbr) {
        return costCurrentRepository.findById(new ClubItemKey(clubNbr, itemNbr))
                .map(row -> new ItemCostView(
                        row.getClubNbr(),
                        row.getItemNbr(),
                        row.getUnitCost(),
                        row.getCurrency(),
                        row.getEffectiveFrom(),
                        row.getEffectiveTo(),
                        row.getSource(),
                        row.getLineageRef(),
                        clubCostZoneRepository.findByClubNbr(clubNbr).map(z -> z.getCostZone()).orElse("UNKNOWN"),
                        row.getLastEventId(),
                        row.getUpdatedAt()));
    }

    public long projectionLagSeconds() {
        return checkpointRepository.findById("current-cost-by-club-item")
                .map(ProjectionCheckpointEntity::getLagSeconds)
                .orElse(0L);
    }

    private void updateCheckpoint(int version) {
        ProjectionCheckpointEntity checkpoint = checkpointRepository
                .findById("current-cost-by-club-item")
                .orElseGet(() -> {
                    ProjectionCheckpointEntity created = new ProjectionCheckpointEntity();
                    created.setProjectionName("current-cost-by-club-item");
                    created.setState("LIVE");
                    return created;
                });
        checkpoint.setLastVersion(version);
        checkpoint.setLagSeconds(0);
        checkpoint.setState("LIVE");
        checkpoint.setUpdatedAt(Instant.now());
        checkpointRepository.save(checkpoint);
    }
}
