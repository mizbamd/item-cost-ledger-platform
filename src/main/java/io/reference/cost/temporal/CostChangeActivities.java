package io.reference.cost.temporal;

import io.reference.cost.domain.ApplyCostCommand;
import io.reference.cost.domain.ItemCostChangedEvent;
import io.temporal.activity.ActivityInterface;

@ActivityInterface
public interface CostChangeActivities {

    boolean requiresApproval(ApplyCostCommand command);

    ItemCostChangedEvent appendEvent(ApplyCostCommand command);

    void recordOutbox(ItemCostChangedEvent event);

    void publishCostChanged(ItemCostChangedEvent event);

    void waitProjectionCaughtUp(String streamId, int version);

    void invalidateCache(int clubNbr, int itemNbr);
}
