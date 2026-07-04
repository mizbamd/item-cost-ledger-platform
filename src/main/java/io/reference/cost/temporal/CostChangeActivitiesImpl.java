package io.reference.cost.temporal;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.tracing.Tracer;
import io.reference.cost.cache.CostCacheService;
import io.reference.cost.domain.ApplyCostCommand;
import io.reference.cost.domain.ItemCostChangedEvent;
import io.reference.cost.eventstore.CostEventStore;
import io.reference.cost.kafka.CostEventPublisher;
import io.reference.cost.observability.TracingSpanSupport;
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
    private final Tracer tracer;

    public CostChangeActivitiesImpl(
            CostEventStore eventStore,
            OutboxEventRepository outboxRepository,
            CostEventPublisher publisher,
            CostProjectionService projectionService,
            CostCacheService cacheService,
            CostCurrentRepository costCurrentRepository,
            ObjectMapper objectMapper,
            Tracer tracer) {
        this.eventStore = eventStore;
        this.outboxRepository = outboxRepository;
        this.publisher = publisher;
        this.projectionService = projectionService;
        this.cacheService = cacheService;
        this.costCurrentRepository = costCurrentRepository;
        this.objectMapper = objectMapper;
        this.tracer = tracer;
    }

    @Override
    public boolean requiresApproval(ApplyCostCommand command) {
        return TracingSpanSupport.run(tracer, "cost.activity.requiresApproval", () -> {
            TracingSpanSupport.tag(tracer, "cost.stream_id", command.streamId());
            return command.unitCost().compareTo(new BigDecimal("10.00")) > 0;
        });
    }

    @Override
    public ItemCostChangedEvent appendEvent(ApplyCostCommand command) {
        return TracingSpanSupport.run(tracer, "cost.activity.appendEvent", () -> {
            TracingSpanSupport.tag(tracer, "cost.stream_id", command.streamId());
            return eventStore.append(command);
        });
    }

    @Override
    public void recordOutbox(ItemCostChangedEvent event) {
        TracingSpanSupport.run(tracer, "cost.activity.recordOutbox", () -> {
            TracingSpanSupport.tag(tracer, "cost.event_id", event.eventId().toString());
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
        });
    }

    @Override
    public void publishCostChanged(ItemCostChangedEvent event) {
        TracingSpanSupport.run(tracer, "cost.activity.publishCostChanged", () -> {
            TracingSpanSupport.tag(tracer, "cost.event_id", event.eventId().toString());
            publisher.publish(event);
            projectionService.project(event);
        });
    }

    @Override
    public void waitProjectionCaughtUp(String streamId, int version) {
        TracingSpanSupport.run(tracer, "cost.activity.waitProjectionCaughtUp", () -> {
            TracingSpanSupport.tag(tracer, "cost.stream_id", streamId);
            TracingSpanSupport.tag(tracer, "cost.version", String.valueOf(version));
            long lag = projectionService.projectionLagSeconds();
            if (lag > 30) {
                throw new IllegalStateException("projection lag exceeded SLO: " + lag);
            }
        });
    }

    @Override
    public void invalidateCache(int clubNbr, int itemNbr) {
        TracingSpanSupport.run(tracer, "cost.activity.invalidateCache", () -> {
            TracingSpanSupport.tag(tracer, "cost.club_nbr", String.valueOf(clubNbr));
            TracingSpanSupport.tag(tracer, "cost.item_nbr", String.valueOf(itemNbr));
            cacheService.evict(clubNbr, itemNbr);
        });
    }
}
