package com.ucunav.backend.controller;

import com.ucunav.backend.entity.MapCalibration;
import com.ucunav.backend.service.MapCalibrationService;
import org.springframework.web.bind.annotation.*;

/** The mobile app fetches this once at startup to run the GPS-to-map transform locally. */
@RestController
public class MapCalibrationController {

    private final MapCalibrationService service;

    public MapCalibrationController(MapCalibrationService service) {
        this.service = service;
    }

    @GetMapping("/api/map-calibration")
    public MapCalibration get() {
        return service.get();
    }

    @PutMapping("/api/admin/map-calibration")
    public MapCalibration update(@RequestBody MapCalibration updates) {
        return service.save(updates);
    }
}
