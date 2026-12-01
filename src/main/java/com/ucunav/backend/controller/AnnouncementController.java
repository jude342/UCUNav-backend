package com.ucunav.backend.controller;

import com.ucunav.backend.entity.Announcement;
import com.ucunav.backend.service.AnnouncementService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class AnnouncementController {
    private final AnnouncementService service;
    public AnnouncementController(AnnouncementService service) { this.service = service; }
    @GetMapping("/api/announcements") public List<Announcement> getAll() { return service.getAll(); }
    @PostMapping("/api/admin/announcements") public ResponseEntity<Announcement> create(@Valid @RequestBody Announcement item) { return ResponseEntity.ok(service.create(item)); }
    @PutMapping("/api/admin/announcements/{id}") public Announcement update(@PathVariable Long id, @Valid @RequestBody Announcement item) { return service.update(id, item); }
    @DeleteMapping("/api/admin/announcements/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
}
