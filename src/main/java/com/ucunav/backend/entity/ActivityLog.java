package com.ucunav.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Maps to `activity_logs` — discrete system actions, never GPS history. */
@Entity
@Table(name = "activity_logs")
public class ActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "role_at_time", nullable = false)
    private Role roleAtTime;

    @Column(nullable = false, length = 100)
    private String action; // e.g. "login", "view_building", "search", "ai_query"

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type")
    private TargetType targetType = TargetType.none;

    @Column(name = "target_id")
    private Long targetId;

    @Column(columnDefinition = "TEXT")
    private String details;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public ActivityLog() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Role getRoleAtTime() { return roleAtTime; }
    public void setRoleAtTime(Role roleAtTime) { this.roleAtTime = roleAtTime; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public TargetType getTargetType() { return targetType; }
    public void setTargetType(TargetType targetType) { this.targetType = targetType; }

    public Long getTargetId() { return targetId; }
    public void setTargetId(Long targetId) { this.targetId = targetId; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
