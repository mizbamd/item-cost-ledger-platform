package io.reference.cost.temporal;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.reference.cost.cache.CostCacheService;
import io.reference.cost.domain.ApplyCostCommand;
import io.reference.cost.domain.ItemCostChangedEvent;
import io.reference.cost.eventstore.CostEventStore;
import io.reference.cost.kafka.CostEventPublisher;
import io.reference.cost.ops.OutboxEventEntity;
import io.reference.cost.ops.OutboxEventRepository;
import io.reference.cost.projection.CostProjectionService;
import io.reference.cost.readmodel.CostCurrentRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;

@Component
public class CostChangeActivitiesImpl implements CostChangeActivities {

    private static final BigDecimal APPROVAL_THRESHOLD_PCT = new BigDecimal("0.15");

    private final CostEventStore eventStore;
    private final OutboxEventRepository outboxRepository;
    private final CostEventPublisher publisher;
    private final CostProjectionService projectionService;
    private final CostCacheService cacheService;
    private final CostCurrentRepository costCurrentRepository;
    private final ObjectMapper objectMapper;

    public CostChangeActivitiesImpl(
            CostEventStore eventStore,
            OutboxEventRepository outboxRepository,
            CostEventPublisher publisher,
            CostProjectionService projectionService,
            CostCacheService cacheService,
            CostCurrentRepository costCurrentRepository,
            ObjectMapper objectMapper) {
        this.eventStore = eventStore;
        this.outboxRepository = outboxRepository;
        this.publisher = publisher;
        this.projectionService = projectionService;
        this.cacheService = cacheService;
        this.costCurrentRepository = costCurrentRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean requiresApproval(ApplyCostCommand command) {
        return command.unitCost().compareTo(new BigDecimal("10.00")) > 0;
    }

    @Override
    public ItemCostChangedEvent appendEvent(ApplyCostCommand command) {
        return eventStore.append(command);
    }

    @Override
    public void recordOutbox(ItemCostChangedEvent event) {
        try {
            OutboxEventEntity outbox = new OutboxEventEntity();
            outbox.setAggregateId(event.streamId());
            outbox.setEventType("ItemCostChanged");
            outbox.setPayload(objectMapper.writeValueAsString(event));
            outbox.setPublished(false);
            outbox.setCreatedAt(Instant.now());
            outboxRepository.save(outbox);
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }

    @Override
    public void publishCostChanged(ItemCostChangedEvent event) {
        publisher.publish(event);
        projectionService.project(event);
    }

    @Override
    public void waitProjectionCaughtUp(String streamId, int version) {
        long lag = projectionService.projectionLagSeconds();
        if (lag > 30) {
            throw new IllegalStateException("projection lag exceeded SLO: " + lag);
        }
    }

    @Override
    public void invalidateCache(int clubNbr, int itemNbr) {
        cacheService.evict(clubNbr, itemNbr);
    }
}
