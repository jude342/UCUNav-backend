package com.ucunav.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Maps to `accessibility_preferences` — one row per user. */
@Entity
@Table(name = "accessibility_preferences")
public class AccessibilityPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "prefer_accessible_pathways")
    private boolean preferAccessiblePathways;

    @Column(name = "avoid_stairs")
    private boolean avoidStairs;

    @Column(name = "prefer_ramps")
    private boolean preferRamps;

    @Column(name = "accessible_entrances")
    private boolean accessibleEntrances;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public AccessibilityPreference() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public boolean isPreferAccessiblePathways() { return preferAccessiblePathways; }
    public void setPreferAccessiblePathways(boolean v) { this.preferAccessiblePathways = v; }

    public boolean isAvoidStairs() { return avoidStairs; }
    public void setAvoidStairs(boolean v) { this.avoidStairs = v; }

    public boolean isPreferRamps() { return preferRamps; }
    public void setPreferRamps(boolean v) { this.preferRamps = v; }

    public boolean isAccessibleEntrances() { return accessibleEntrances; }
    public void setAccessibleEntrances(boolean v) { this.accessibleEntrances = v; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
