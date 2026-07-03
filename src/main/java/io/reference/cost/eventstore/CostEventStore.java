package io.reference.cost.eventstore;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.reference.cost.domain.ApplyCostCommand;
import io.reference.cost.domain.ItemCostChangedEvent;
import io.reference.cost.ops.IdempotencyKeyEntity;
import io.reference.cost.ops.IdempotencyKeyRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class CostEventStore {

    private final CostEventRepository repository;
    private final IdempotencyKeyRepository idempotencyKeyRepository;
    private final ObjectMapper objectMapper;

    public CostEventStore(
            CostEventRepository repository,
            IdempotencyKeyRepository idempotencyKeyRepository,
            ObjectMapper objectMapper) {
        this.repository = repository;
        this.idempotencyKeyRepository = idempotencyKeyRepository;
        this.objectMapper = objectMapper;
    }

    public ItemCostChangedEvent append(ApplyCostCommand command) {
        if (idempotencyKeyRepository.existsById(command.idempotencyKey())) {
            throw new IllegalStateException("duplicate idempotency key: " + command.idempotencyKey());
        }

        int nextVersion = repository.findMaxVersion(command.streamId()).orElse(0) + 1;
        UUID eventId = UUID.randomUUID();
        Instant now = Instant.now();
        ItemCostChangedEvent event = new ItemCostChangedEvent(
                eventId,
                command.streamId(),
                nextVersion,
                command.clubNbr(),
                command.itemNbr(),
                command.unitCost(),
                command.currency(),
                command.effectiveFrom(),
                command.effectiveTo(),
                command.source(),
                command.lineageRef(),
                command.legacySupplierId(),
                now,
                command.idempotencyKey());

        CostEventEntity entity = new CostEventEntity();
        entity.setStreamId(command.streamId());
        entity.setVersion(nextVersion);
        entity.setEventId(eventId);
        entity.setEventType("ItemCostChanged");
        entity.setPayload(writeJson(event));
        entity.setOccurredAt(now);
        entity.setIdempotencyKey(command.idempotencyKey());
        repository.save(entity);
        IdempotencyKeyEntity key = new IdempotencyKeyEntity();
        key.setIdempotencyKey(command.idempotencyKey());
        key.setStreamId(command.streamId());
        idempotencyKeyRepository.save(key);
        return event;
    }

    private String writeJson(ItemCostChangedEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
