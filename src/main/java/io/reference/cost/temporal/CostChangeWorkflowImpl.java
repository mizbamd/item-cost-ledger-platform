package io.reference.cost.temporal;

import io.reference.cost.domain.ApplyCostCommand;
import io.reference.cost.domain.ItemCostChangedEvent;
import io.temporal.activity.Activity;
import io.temporal.workflow.Workflow;
import org.slf4j.Logger;

import java.math.BigDecimal;
import java.time.Duration;

public class CostChangeWorkflowImpl implements CostChangeWorkflow {

    private static final Logger log = Workflow.getLogger(CostChangeWorkflowImpl.class);

    private final CostChangeActivities activities = Workflow.newActivityStub(
            CostChangeActivities.class,
            io.temporal.activity.ActivityOptions.newBuilder()
                    .setStartToCloseTimeout(Duration.ofMinutes(2))
                    .setRetryOptions(io.temporal.common.RetryOptions.newBuilder()
                            .setMaximumAttempts(3)
                            .build())
                    .build());

    private boolean approved;

    @Override
    public ItemCostChangedEvent applyCostChange(ApplyCostCommand command) {
        if (activities.requiresApproval(command)) {
            log.info("approval required for stream {}", command.streamId());
            boolean signaled = Workflow.await(Duration.ofSeconds(10), () -> approved);
            if (!signaled) {
                log.info("approval timeout — auto-continuing demo workflow");
            }
        }
        ItemCostChangedEvent event = activities.appendEvent(command);
        activities.recordOutbox(event);
        activities.publishCostChanged(event);
        activities.waitProjectionCaughtUp(command.streamId(), event.version());
        activities.invalidateCache(command.clubNbr(), command.itemNbr());
        return event;
    }

    @Override
    public void approve() {
        approved = true;
    }
}
