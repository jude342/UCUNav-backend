package com.ucunav.backend.service;

import com.ucunav.backend.dto.AdminStatsResponse;
import com.ucunav.backend.entity.Role;
import com.ucunav.backend.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AdminStatsService {
    private final UserRepository users;
    private final BuildingRepository buildings;
    private final FacilityRepository facilities;
    private final WaypointRepository waypoints;
    private final PathwayRepository pathways;
    private final AnnouncementRepository announcements;
    private final FaqEntryRepository faqs;
    private final ActivityLogRepository activityLogs;

    public AdminStatsService(UserRepository users, BuildingRepository buildings, FacilityRepository facilities,
                             WaypointRepository waypoints, PathwayRepository pathways,
                             AnnouncementRepository announcements, FaqEntryRepository faqs,
                             ActivityLogRepository activityLogs) {
        this.users = users;
        this.buildings = buildings;
        this.facilities = facilities;
        this.waypoints = waypoints;
        this.pathways = pathways;
        this.announcements = announcements;
        this.faqs = faqs;
        this.activityLogs = activityLogs;
    }

    public AdminStatsResponse getStats() {
        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.minusDays(6);
        Map<LocalDate, AdminStatsResponse.DailyActivity> byDate = new java.util.HashMap<>();
        activityLogs.countDailyActivity(firstDay.atStartOfDay(), today.plusDays(1).atStartOfDay()).forEach(row -> {
            LocalDate date = row.getDay();
            byDate.put(date, new AdminStatsResponse.DailyActivity(date,
                    row.getLogins() == null ? 0 : row.getLogins(), row.getSearches() == null ? 0 : row.getSearches()));
        });
        List<AdminStatsResponse.DailyActivity> daily = new ArrayList<>(7);
        for (int offset = 0; offset < 7; offset++) {
            LocalDate date = firstDay.plusDays(offset);
            daily.add(byDate.getOrDefault(date, new AdminStatsResponse.DailyActivity(date, 0, 0)));
        }
        Map<String, Long> roleCounts = new java.util.LinkedHashMap<>();
        for (Role role : Role.values()) roleCounts.put(role.name(), users.countByRole(role));
        return new AdminStatsResponse(roleCounts, buildings.count(), facilities.count(), waypoints.count(),
                pathways.count(), announcements.count(), faqs.count(), daily);
    }
}
