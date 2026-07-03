package io.reference.cost.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.reference.cost.domain.ItemCostChangedEvent;
import io.reference.cost.ops.PoisonEventEntity;
import io.reference.cost.ops.PoisonEventRepository;
import io.reference.cost.projection.CostProjectionService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CostEventConsumer {

    private final ObjectMapper objectMapper;
    private final CostProjectionService projectionService;
    private final PoisonEventRepository poisonEventRepository;

    public CostEventConsumer(
            ObjectMapper objectMapper,
            CostProjectionService projectionService,
            PoisonEventRepository poisonEventRepository) {
        this.objectMapper = objectMapper;
        this.projectionService = projectionService;
        this.poisonEventRepository = poisonEventRepository;
    }

    @KafkaListener(
            topics = "${cost.kafka.topic.events:cost.events}",
            groupId = "${cost.kafka.consumer.group:cost-projection}",
            autoStartup = "${cost.kafka.listener:false}")
    public void onCostEvent(String payload) {
        try {
            ItemCostChangedEvent event = objectMapper.readValue(payload, ItemCostChangedEvent.class);
            projectionService.project(event);
        } catch (Exception exception) {
            PoisonEventEntity poison = new PoisonEventEntity();
            poison.setTopic("cost.events");
            poison.setPayload(payload);
            poison.setErrorMessage(exception.getMessage());
            poisonEventRepository.save(poison);
        }
    }
}
