package io.reference.cost.ops;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "projection_checkpoints")
public class ProjectionCheckpointEntity {

    @Id
    @Column(name = "projection_name")
    private String projectionName;

    @Column(name = "last_version", nullable = false)
    private long lastVersion;

    @Column(nullable = false)
    private String state;

    @Column(name = "lag_seconds", nullable = false)
    private long lagSeconds;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public String getProjectionName() {
        return projectionName;
    }

    public void setProjectionName(String projectionName) {
        this.projectionName = projectionName;
    }

    public long getLastVersion() {
        return lastVersion;
    }

    public void setLastVersion(long lastVersion) {
        this.lastVersion = lastVersion;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public long getLagSeconds() {
        return lagSeconds;
    }

    public void setLagSeconds(long lagSeconds) {
        this.lagSeconds = lagSeconds;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
