package com.ucunav.backend.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record AdminStatsResponse(
        Map<String, Long> usersByRole,
        long buildings,
        long facilities,
        long waypoints,
        long pathways,
        long announcements,
        long faqs,
        List<DailyActivity> dailyActivity
) {
    public record DailyActivity(LocalDate date, long logins, long searches) {
    }
}
