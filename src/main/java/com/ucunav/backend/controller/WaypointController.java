package com.ucunav.backend.controller;

import com.ucunav.backend.entity.Waypoint;
import com.ucunav.backend.service.WaypointService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class WaypointController {

    private final WaypointService waypointService;

    public WaypointController(WaypointService waypointService) {
        this.waypointService = waypointService;
    }

    @GetMapping("/waypoints")
    public List<Waypoint> getAll() {
        return waypointService.getAll();
    }

    @PostMapping("/admin/waypoints")
    public ResponseEntity<Waypoint> create(@RequestBody Waypoint waypoint) {
        return ResponseEntity.ok(waypointService.create(waypoint));
    }

    @PutMapping("/admin/waypoints/{id}")
    public Waypoint update(@PathVariable Long id, @RequestBody Waypoint updates) {
        return waypointService.update(id, updates);
    }

    @DeleteMapping("/admin/waypoints/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        waypointService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
