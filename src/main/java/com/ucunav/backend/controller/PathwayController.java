package com.ucunav.backend.controller;

import com.ucunav.backend.entity.LocationType;
import com.ucunav.backend.entity.Pathway;
import com.ucunav.backend.service.PathwayService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PathwayController {

    private final PathwayService pathwayService;

    public PathwayController(PathwayService pathwayService) {
        this.pathwayService = pathwayService;
    }

    @GetMapping("/pathways")
    public List<Pathway> getAvailableForRouting() {
        return pathwayService.getAvailableForRouting();
    }

    /**
     * The Facility Details "How to Get There" screen calls this with the
     * nearest waypoint (worked out client-side) and the destination.
     * Example: /api/pathways/lookup?fromType=waypoint&fromId=1&toType=building&toId=4
     */
    @GetMapping("/pathways/lookup")
    public Pathway lookup(
            @RequestParam LocationType fromType,
            @RequestParam Long fromId,
            @RequestParam LocationType toType,
            @RequestParam Long toId
    ) {
        return pathwayService.findDirection(fromType, fromId, toType, toId);
    }

    @GetMapping("/admin/pathways")
    public List<Pathway> getAll() {
        return pathwayService.getAll();
    }

    @PostMapping("/admin/pathways")
    public ResponseEntity<Pathway> create(@RequestBody Pathway pathway) {
        return ResponseEntity.ok(pathwayService.create(pathway));
    }

    @PutMapping("/admin/pathways/{id}")
    public Pathway update(@PathVariable Long id, @RequestBody Pathway updates) {
        return pathwayService.update(id, updates);
    }

    @DeleteMapping("/admin/pathways/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        pathwayService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
