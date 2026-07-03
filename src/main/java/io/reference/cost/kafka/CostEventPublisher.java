package io.reference.cost.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.reference.cost.domain.ItemCostChangedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class CostEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(CostEventPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topic;
    private final boolean enabled;

    public CostEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${cost.kafka.topic.events:cost.events}") String topic,
            @Value("${cost.kafka.enabled:true}") boolean enabled) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topic = topic;
        this.enabled = enabled;
    }

    public void publish(ItemCostChangedEvent event) {
        if (!enabled) {
            log.info("kafka disabled; would publish {}", event.eventId());
            return;
        }
        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topic, event.streamId(), payload);
            log.info("published cost event {} to {}", event.eventId(), topic);
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }
}
