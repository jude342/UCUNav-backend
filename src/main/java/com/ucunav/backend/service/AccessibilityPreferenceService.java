package com.ucunav.backend.service;

import com.ucunav.backend.entity.AccessibilityPreference;
import com.ucunav.backend.repository.AccessibilityPreferenceRepository;
import org.springframework.stereotype.Service;

@Service
public class AccessibilityPreferenceService {

    private final AccessibilityPreferenceRepository repository;

    public AccessibilityPreferenceService(AccessibilityPreferenceRepository repository) {
        this.repository = repository;
    }

    /** Returns the user's preferences, creating a default (all-off) row the first time. */
    public AccessibilityPreference getForUser(Long userId) {
        return repository.findByUserId(userId).orElseGet(() -> {
            AccessibilityPreference fresh = new AccessibilityPreference();
            fresh.setUserId(userId);
            return repository.save(fresh);
        });
    }

    public AccessibilityPreference update(Long userId, AccessibilityPreference updates) {
        AccessibilityPreference existing = getForUser(userId);
        existing.setPreferAccessiblePathways(updates.isPreferAccessiblePathways());
        existing.setAvoidStairs(updates.isAvoidStairs());
        existing.setPreferRamps(updates.isPreferRamps());
        existing.setAccessibleEntrances(updates.isAccessibleEntrances());
        return repository.save(existing);
    }
}
