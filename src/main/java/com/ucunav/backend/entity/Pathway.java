package com.ucunav.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Maps to the `pathways` table — admin-authored directions between two
 * locations. No automatic route calculation; this is static guidance text.
 */
@Entity
@Table(name = "pathways")
public class Pathway {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_type", nullable = false)
    private LocationType fromType;

    @Column(name = "from_id", nullable = false)
    private Long fromId;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_type", nullable = false)
    private LocationType toType;

    @Column(name = "to_id", nullable = false)
    private Long toId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_accessible")
    private boolean accessible;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PathwayStatus status = PathwayStatus.open;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Pathway() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocationType getFromType() { return fromType; }
    public void setFromType(LocationType fromType) { this.fromType = fromType; }

    public Long getFromId() { return fromId; }
    public void setFromId(Long fromId) { this.fromId = fromId; }

    public LocationType getToType() { return toType; }
    public void setToType(LocationType toType) { this.toType = toType; }

    public Long getToId() { return toId; }
    public void setToId(Long toId) { this.toId = toId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isAccessible() { return accessible; }
    public void setAccessible(boolean accessible) { this.accessible = accessible; }

    public PathwayStatus getStatus() { return status; }
    public void setStatus(PathwayStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
