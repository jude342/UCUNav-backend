package com.ucunav.backend.controller;

import com.ucunav.backend.entity.FaqEntry;
import com.ucunav.backend.service.FaqEntryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class FaqEntryController {

    private final FaqEntryService service;

    public FaqEntryController(FaqEntryService service) {
        this.service = service;
    }

    @GetMapping("/api/faq")
    public List<FaqEntry> getAll() {
        return service.getAll();
    }

    @PostMapping("/api/admin/faq")
    public ResponseEntity<FaqEntry> create(@RequestBody FaqEntry entry) {
        return ResponseEntity.ok(service.create(entry));
    }

    @PutMapping("/api/admin/faq/{id}")
    public FaqEntry update(@PathVariable Long id, @RequestBody FaqEntry updates) {
        return service.update(id, updates);
    }

    @DeleteMapping("/api/admin/faq/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
