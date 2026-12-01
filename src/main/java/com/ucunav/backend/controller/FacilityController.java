package com.ucunav.backend.controller;

import com.ucunav.backend.entity.Facility;
import com.ucunav.backend.entity.FacilityCategory;
import com.ucunav.backend.service.FacilityService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class FacilityController {

    private final FacilityService facilityService;

    public FacilityController(FacilityService facilityService) {
        this.facilityService = facilityService;
    }

    @GetMapping("/facilities")
    public List<Facility> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) FacilityCategory category
    ) {
        if ((search != null && !search.isBlank()) || category != null) {
            return facilityService.search(search, category);
        }
        return facilityService.getAll();
    }

    @GetMapping("/facilities/{id}")
    public Facility getById(@PathVariable Long id) {
        return facilityService.getById(id);
    }

    @GetMapping("/buildings/{buildingId}/facilities")
    public List<Facility> getByBuilding(@PathVariable Long buildingId) {
        return facilityService.getByBuilding(buildingId);
    }

    @PostMapping("/admin/facilities")
    public ResponseEntity<Facility> create(@RequestBody Facility facility) {
        return ResponseEntity.ok(facilityService.create(facility));
    }

    @PutMapping("/admin/facilities/{id}")
    public Facility update(@PathVariable Long id, @RequestBody Facility updates) {
        return facilityService.update(id, updates);
    }

    @DeleteMapping("/admin/facilities/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        facilityService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
