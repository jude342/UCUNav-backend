package com.ucunav.backend.controller;

import com.ucunav.backend.dto.RecentSearchRequest;
import com.ucunav.backend.entity.RecentSearch;
import com.ucunav.backend.service.RecentSearchService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/recent-searches")
public class RecentSearchController {
    private final RecentSearchService service;
    public RecentSearchController(RecentSearchService service) { this.service = service; }
    @GetMapping public List<RecentSearch> getMine() { return service.getMine(); }
    @PostMapping public ResponseEntity<RecentSearch> add(@Valid @RequestBody RecentSearchRequest request) { return ResponseEntity.ok(service.add(request)); }
    @DeleteMapping public ResponseEntity<Void> clearMine() { service.clearMine(); return ResponseEntity.noContent().build(); }
}
