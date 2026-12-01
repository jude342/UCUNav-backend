package com.ucunav.backend.controller;

import com.ucunav.backend.entity.SystemSetting;
import com.ucunav.backend.service.SystemSettingService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
public class SystemSettingController {

    private final SystemSettingService service;

    public SystemSettingController(SystemSettingService service) {
        this.service = service;
    }

    @GetMapping("/api/settings")
    public List<SystemSetting> getAll() {
        return service.getAll();
    }

    @PutMapping("/api/admin/settings/{key}")
    public SystemSetting update(@PathVariable String key, @RequestBody Map<String, String> body) {
        return service.update(key, body.get("value"));
    }
}
