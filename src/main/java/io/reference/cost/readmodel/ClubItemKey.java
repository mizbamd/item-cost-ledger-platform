package io.reference.cost.readmodel;

import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyClass;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;

import java.io.Serializable;
import java.util.Objects;

@PrimaryKeyClass
public class ClubItemKey implements Serializable {

    @PrimaryKeyColumn(name = "club_nbr", type = PrimaryKeyType.PARTITIONED)
    private int clubNbr;

    @PrimaryKeyColumn(name = "item_nbr", type = PrimaryKeyType.PARTITIONED)
    private int itemNbr;

    public ClubItemKey() {
    }

    public ClubItemKey(int clubNbr, int itemNbr) {
        this.clubNbr = clubNbr;
        this.itemNbr = itemNbr;
    }

    public int getClubNbr() {
        return clubNbr;
    }

    public void setClubNbr(int clubNbr) {
        this.clubNbr = clubNbr;
    }

    public int getItemNbr() {
        return itemNbr;
    }

    public void setItemNbr(int itemNbr) {
        this.itemNbr = itemNbr;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof ClubItemKey that)) {
            return false;
        }
        return clubNbr == that.clubNbr && itemNbr == that.itemNbr;
    }

    @Override
    public int hashCode() {
        return Objects.hash(clubNbr, itemNbr);
    }
}
