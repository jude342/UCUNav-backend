package com.ucunav.backend.dto;

import com.ucunav.backend.entity.Role;
import com.ucunav.backend.entity.TargetType;
import java.time.LocalDateTime;

public record AdminActivityLogDto(
        Long id,
        String userName,
        String userIdentifier,
        Role roleAtTime,
        String action,
        TargetType targetType,
        Long targetId,
        String details,
        LocalDateTime createdAt
) {
}
