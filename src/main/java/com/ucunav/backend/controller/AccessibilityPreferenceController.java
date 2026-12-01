package com.ucunav.backend.controller;

import com.ucunav.backend.entity.AccessibilityPreference;
import com.ucunav.backend.service.AccessibilityPreferenceService;
import com.ucunav.backend.util.CurrentUserProvider;
import org.springframework.web.bind.annotation.*;

/** Always operates on the logged-in user's own preferences — never someone else's. */
@RestController
@RequestMapping("/api/accessibility-preferences")
public class AccessibilityPreferenceController {

    private final AccessibilityPreferenceService service;

    public AccessibilityPreferenceController(AccessibilityPreferenceService service) {
        this.service = service;
    }

    @GetMapping
    public AccessibilityPreference get() {
        Long userId = CurrentUserProvider.getCurrentUser().getId();
        return service.getForUser(userId);
    }

    @PutMapping
    public AccessibilityPreference update(@RequestBody AccessibilityPreference updates) {
        Long userId = CurrentUserProvider.getCurrentUser().getId();
        return service.update(userId, updates);
    }
}
