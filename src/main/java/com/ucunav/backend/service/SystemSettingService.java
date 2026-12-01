package com.ucunav.backend.service;

import com.ucunav.backend.entity.SystemSetting;
import com.ucunav.backend.exception.BadRequestException;
import com.ucunav.backend.repository.SystemSettingRepository;
import com.ucunav.backend.entity.TargetType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class SystemSettingService {

    private final SystemSettingRepository repository;
    private final ActivityLogService activityLogs;

    public SystemSettingService(SystemSettingRepository repository, ActivityLogService activityLogs) {
        this.repository = repository;
        this.activityLogs = activityLogs;
    }

    public List<SystemSetting> getAll() {
        return repository.findAll();
    }

    @Transactional
    public SystemSetting update(String key, String value) {
        if (key == null || key.isBlank() || value == null || value.isBlank()) {
            throw new BadRequestException("Setting key and value are required");
        }
        String normalizedKey = key.trim();
        SystemSetting setting = repository.findById(normalizedKey).orElse(new SystemSetting(normalizedKey, value));
        setting.setSettingValue(value.trim());
        SystemSetting saved = repository.save(setting);
        activityLogs.logCurrent("update_setting", TargetType.setting, null, "Updated setting: " + normalizedKey);
        return saved;
    }
}
