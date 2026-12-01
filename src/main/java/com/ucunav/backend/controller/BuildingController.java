package com.ucunav.backend.controller;

import com.ucunav.backend.entity.Building;
import com.ucunav.backend.service.BuildingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class BuildingController {

    private final BuildingService buildingService;

    public BuildingController(BuildingService buildingService) {
        this.buildingService = buildingService;
    }

    @GetMapping("/buildings")
    public List<Building> getAll(@RequestParam(required = false) String search) {
        if (search != null && !search.isBlank()) {
            return buildingService.search(search);
        }
        return buildingService.getAll();
    }

    @GetMapping("/buildings/{id}")
    public Building getById(@PathVariable Long id) {
        return buildingService.getById(id);
    }

    @PutMapping("/admin/buildings/{id}")
    public Building update(@PathVariable Long id, @RequestBody Building updates) {
        return buildingService.update(id, updates);
    }

    @PostMapping("/admin/buildings")
    public ResponseEntity<Building> create(@RequestBody Building building) {
        return ResponseEntity.status(HttpStatus.CREATED).body(buildingService.create(building));
    }

    @DeleteMapping("/admin/buildings/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        buildingService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
