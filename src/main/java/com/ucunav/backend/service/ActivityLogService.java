package com.ucunav.backend.service;

import com.ucunav.backend.entity.ActivityLog;
import com.ucunav.backend.entity.Role;
import com.ucunav.backend.entity.TargetType;
import com.ucunav.backend.entity.User;
import com.ucunav.backend.dto.AdminActivityLogDto;
import com.ucunav.backend.repository.ActivityLogRepository;
import com.ucunav.backend.repository.UserRepository;
import com.ucunav.backend.util.CurrentUserProvider;
import com.ucunav.backend.dto.AdminLogsResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Call log(...) from anywhere you want a discrete action recorded —
 * e.g. after a login, a search, or an admin edit. Never call this in a
 * loop or on every GPS tick; that would recreate the location-history
 * problem the schema's privacy rule is meant to avoid.
 */
@Service
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;
    private final UserRepository userRepository;

    public ActivityLogService(ActivityLogRepository activityLogRepository, UserRepository userRepository) {
        this.activityLogRepository = activityLogRepository;
        this.userRepository = userRepository;
    }

    public void log(Long userId, Role role, String action, TargetType targetType, Long targetId, String details) {
        ActivityLog entry = new ActivityLog();
        entry.setUserId(userId);
        entry.setRoleAtTime(role);
        entry.setAction(action);
        entry.setTargetType(targetType == null ? TargetType.none : targetType);
        entry.setTargetId(targetId);
        entry.setDetails(details);
        activityLogRepository.save(entry);
    }

    public void logCurrent(String action, TargetType targetType, Long targetId, String details) {
        var user = CurrentUserProvider.getCurrentUser();
        log(user.getId(), user.getRole(), action, targetType, targetId, details);
    }

    public AdminLogsResponse getPage(int page, int size, String action, Role role, LocalDate from, LocalDate to) {
        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, Math.min(100, size));
        LocalDateTime fromDate = from == null ? null : from.atStartOfDay();
        LocalDateTime toExclusive = to == null ? null : to.plusDays(1).atStartOfDay();
        Page<ActivityLog> result = activityLogRepository.findFiltered(
                blankToNull(action), role, fromDate, toExclusive,
                PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id"))));
        Set<Long> userIds = result.getContent().stream()
                .map(ActivityLog::getUserId)
                .filter(userId -> userId != null)
                .collect(Collectors.toSet());
        Map<Long, User> usersById = new HashMap<>();
        if (!userIds.isEmpty()) {
            for (User user : userRepository.findAllById(userIds)) {
                usersById.put(user.getId(), user);
            }
        }

        var items = result.getContent().stream()
                .map(log -> {
                    User user = usersById.get(log.getUserId());
                    return new AdminActivityLogDto(
                            log.getId(),
                            user == null ? null : user.getFullName(),
                            user == null ? null : user.getIdentifier(),
                            log.getRoleAtTime(),
                            log.getAction(),
                            log.getTargetType(),
                            log.getTargetId(),
                            log.getDetails(),
                            log.getCreatedAt());
                })
                .toList();
        return new AdminLogsResponse(items, result.getNumber(), result.getTotalPages(), result.getTotalElements());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
