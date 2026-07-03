package io.reference.cost.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.reference.cost.domain.ApplyCostCommand;
import io.reference.cost.temporal.CostWorkflowStarter;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * ACL adapter: translates supplier / negotiation style facts into cost commands.
 */
@Component
public class SupplierCostFactAdapter {

    private final CostWorkflowStarter workflowStarter;
    private final ObjectMapper objectMapper;

    public SupplierCostFactAdapter(CostWorkflowStarter workflowStarter, ObjectMapper objectMapper) {
        this.workflowStarter = workflowStarter;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = "${cost.kafka.topic.facts:cost.facts}",
            groupId = "${cost.kafka.consumer.facts-group:cost-fact-adapter}",
            autoStartup = "${cost.kafka.facts-listener:false}")
    public void onCostFact(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            ApplyCostCommand command = new ApplyCostCommand(
                    node.get("clubNbr").asInt(),
                    node.get("itemNbr").asInt(),
                    new BigDecimal(node.get("unitCost").asText()),
                    node.path("currency").asText("USD"),
                    LocalDate.parse(node.get("effectiveFrom").asText()),
                    node.hasNonNull("effectiveTo") ? LocalDate.parse(node.get("effectiveTo").asText()) : null,
                    node.path("source").asText("SUPPLIER_FACT"),
                    node.path("lineageRef").asText(""),
                    node.path("legacySupplierId").asText("000000"),
                    node.path("idempotencyKey").asText(UUID.randomUUID().toString()));
            workflowStarter.start(command);
        } catch (Exception exception) {
            throw new IllegalStateException("failed to adapt cost fact", exception);
        }
    }
}
