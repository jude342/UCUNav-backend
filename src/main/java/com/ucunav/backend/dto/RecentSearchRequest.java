package com.ucunav.backend.dto;

import com.ucunav.backend.entity.RecentSearchTargetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RecentSearchRequest {
    @NotBlank @Size(max = 200) private String queryText;
    private RecentSearchTargetType targetType;
    private Long targetId;
    public String getQueryText() { return queryText; }
    public void setQueryText(String queryText) { this.queryText = queryText; }
    public RecentSearchTargetType getTargetType() { return targetType; }
    public void setTargetType(RecentSearchTargetType targetType) { this.targetType = targetType; }
    public Long getTargetId() { return targetId; }
    public void setTargetId(Long targetId) { this.targetId = targetId; }
}
