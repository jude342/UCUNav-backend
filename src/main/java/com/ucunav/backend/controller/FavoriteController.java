package com.ucunav.backend.controller;

import com.ucunav.backend.dto.FavoriteRequest;
import com.ucunav.backend.entity.Favorite;
import com.ucunav.backend.entity.FavoriteTargetType;
import com.ucunav.backend.service.FavoriteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    private final FavoriteService service;
    public FavoriteController(FavoriteService service) { this.service = service; }
    @GetMapping public List<Favorite> getMine() { return service.getMine(); }
    @PostMapping public ResponseEntity<Favorite> add(@Valid @RequestBody FavoriteRequest request) { return ResponseEntity.ok(service.add(request.getTargetType(), request.getTargetId())); }
    @DeleteMapping public ResponseEntity<Void> remove(@RequestParam FavoriteTargetType targetType, @RequestParam Long targetId) { service.remove(targetType, targetId); return ResponseEntity.noContent().build(); }
}
