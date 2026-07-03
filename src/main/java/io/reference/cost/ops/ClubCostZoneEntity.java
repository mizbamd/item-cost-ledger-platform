package io.reference.cost.ops;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "club_cost_zone_map")
public class ClubCostZoneEntity {

    @Id
    @Column(name = "club_nbr")
    private int clubNbr;

    @Column(name = "cost_zone", nullable = false)
    private String costZone;

    public int getClubNbr() {
        return clubNbr;
    }

    public void setClubNbr(int clubNbr) {
        this.clubNbr = clubNbr;
    }

    public String getCostZone() {
        return costZone;
    }

    public void setCostZone(String costZone) {
        this.costZone = costZone;
    }
}
