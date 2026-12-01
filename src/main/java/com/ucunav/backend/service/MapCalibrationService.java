package com.ucunav.backend.service;

import com.ucunav.backend.entity.MapCalibration;
import com.ucunav.backend.exception.NotFoundException;
import com.ucunav.backend.repository.MapCalibrationRepository;
import com.ucunav.backend.entity.TargetType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MapCalibrationService {

    private final MapCalibrationRepository repository;
    private final ActivityLogService activityLogs;

    public MapCalibrationService(MapCalibrationRepository repository, ActivityLogService activityLogs) {
        this.repository = repository;
        this.activityLogs = activityLogs;
    }

    public MapCalibration get() {
        return repository.findById(1)
                .orElseThrow(() -> new NotFoundException(
                        "Map calibration hasn't been set yet — insert the 3 reference points first"));
    }

    /** Upserts the single calibration row (id is always 1). */
    @Transactional
    public MapCalibration save(MapCalibration updates) {
        updates.setId(1);
        MapCalibration saved = repository.save(updates);
        activityLogs.logCurrent("update_calibration", TargetType.map_calibration, 1L, "Updated GPS-to-map calibration");
        return saved;
    }
}
