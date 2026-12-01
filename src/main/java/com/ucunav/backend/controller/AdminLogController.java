package com.ucunav.backend.controller;

import com.ucunav.backend.entity.Role;
import com.ucunav.backend.dto.AdminLogsResponse;
import com.ucunav.backend.service.ActivityLogService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin/logs")
public class AdminLogController {

    private final ActivityLogService activityLogService;

    public AdminLogController(ActivityLogService activityLogService) {
        this.activityLogService = activityLogService;
    }

    @GetMapping
    public AdminLogsResponse getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return activityLogService.getPage(page, size, action, role, from, to);
    }
}
