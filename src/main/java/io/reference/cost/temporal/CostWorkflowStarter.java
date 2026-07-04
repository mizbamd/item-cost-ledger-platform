package io.reference.cost.temporal;

import io.micrometer.tracing.Tracer;
import io.reference.cost.domain.ApplyCostCommand;
import io.reference.cost.domain.ItemCostChangedEvent;
import io.reference.cost.observability.TracingSpanSupport;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CostWorkflowStarter {

    private final Optional<WorkflowClient> workflowClient;
    private final CostChangeActivitiesImpl activities;
    private final boolean temporalEnabled;
    private final Tracer tracer;

    public CostWorkflowStarter(
            @Autowired(required = false) WorkflowClient workflowClient,
            CostChangeActivitiesImpl activities,
            @Value("${cost.temporal.enabled:false}") boolean temporalEnabled,
            Tracer tracer) {
        this.workflowClient = Optional.ofNullable(workflowClient);
        this.activities = activities;
        this.temporalEnabled = temporalEnabled;
        this.tracer = tracer;
    }

    public ItemCostChangedEvent start(ApplyCostCommand command) {
        return TracingSpanSupport.run(tracer, "cost.workflow.start", () -> {
            TracingSpanSupport.tag(tracer, "cost.stream_id", command.streamId());
            TracingSpanSupport.tag(tracer, "cost.idempotency_key", command.idempotencyKey().toString());
            if (!temporalEnabled || workflowClient.isEmpty()) {
                return runInline(command);
            }
            CostChangeWorkflow workflow = workflowClient.get().newWorkflowStub(
                    CostChangeWorkflow.class,
                    WorkflowOptions.newBuilder()
                            .setTaskQueue("cost-change-task-queue")
                            .setWorkflowId("cost-" + command.idempotencyKey())
                            .build());
            return workflow.applyCostChange(command);
        });
    }

    private ItemCostChangedEvent runInline(ApplyCostCommand command) {
        return TracingSpanSupport.run(tracer, "cost.workflow.inline", () -> {
            if (activities.requiresApproval(command)) {
                // demo auto-approve
            }
            ItemCostChangedEvent event = activities.appendEvent(command);
            activities.recordOutbox(event);
            activities.publishCostChanged(event);
            activities.waitProjectionCaughtUp(command.streamId(), event.version());
            activities.invalidateCache(command.clubNbr(), command.itemNbr());
            return event;
        });
    }
}
