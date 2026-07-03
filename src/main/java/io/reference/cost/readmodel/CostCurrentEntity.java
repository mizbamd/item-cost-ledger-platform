package io.reference.cost.readmodel;

import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.cassandra.core.mapping.PrimaryKey;

@Table("cost_current_by_club_item")
public class CostCurrentEntity {

    @PrimaryKey
    private ClubItemKey key;

    @Column("unit_cost")
    private BigDecimal unitCost;

    @Column
    private String currency;

    @Column("effective_from")
    private LocalDate effectiveFrom;

    @Column("effective_to")
    private LocalDate effectiveTo;

    @Column
    private String source;

    @Column("lineage_ref")
    private String lineageRef;

    @Column("last_event_id")
    private UUID lastEventId;

    @Column("updated_at")
    private Instant updatedAt;

    public int getClubNbr() {
        return key.getClubNbr();
    }

    public void setClubNbr(int clubNbr) {
        if (key == null) {
            key = new ClubItemKey();
        }
        key.setClubNbr(clubNbr);
    }

    public int getItemNbr() {
        return key.getItemNbr();
    }

    public void setItemNbr(int itemNbr) {
        if (key == null) {
            key = new ClubItemKey();
        }
        key.setItemNbr(itemNbr);
    }

    public ClubItemKey getKey() {
        return key;
    }

    public void setKey(ClubItemKey key) {
        this.key = key;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }

    public void setEffectiveFrom(LocalDate effectiveFrom) {
        this.effectiveFrom = effectiveFrom;
    }

    public LocalDate getEffectiveTo() {
        return effectiveTo;
    }

    public void setEffectiveTo(LocalDate effectiveTo) {
        this.effectiveTo = effectiveTo;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getLineageRef() {
        return lineageRef;
    }

    public void setLineageRef(String lineageRef) {
        this.lineageRef = lineageRef;
    }

    public UUID getLastEventId() {
        return lastEventId;
    }

    public void setLastEventId(UUID lastEventId) {
        this.lastEventId = lastEventId;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
