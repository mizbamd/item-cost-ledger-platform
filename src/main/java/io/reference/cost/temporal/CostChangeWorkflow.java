package io.reference.cost.temporal;

import io.reference.cost.domain.ApplyCostCommand;
import io.reference.cost.domain.ItemCostChangedEvent;
import io.temporal.workflow.SignalMethod;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

@WorkflowInterface
public interface CostChangeWorkflow {

    @WorkflowMethod
    ItemCostChangedEvent applyCostChange(ApplyCostCommand command);

    @SignalMethod
    void approve();
}
