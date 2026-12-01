package com.ucunav.backend.dto;

import com.ucunav.backend.entity.FavoriteTargetType;
import jakarta.validation.constraints.NotNull;

public class FavoriteRequest {
    @NotNull private FavoriteTargetType targetType;
    @NotNull private Long targetId;
    public FavoriteTargetType getTargetType() { return targetType; }
    public void setTargetType(FavoriteTargetType targetType) { this.targetType = targetType; }
    public Long getTargetId() { return targetId; }
    public void setTargetId(Long targetId) { this.targetId = targetId; }
}
