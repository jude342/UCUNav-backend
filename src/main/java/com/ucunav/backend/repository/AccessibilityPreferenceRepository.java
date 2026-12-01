package com.ucunav.backend.repository;

import com.ucunav.backend.entity.AccessibilityPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AccessibilityPreferenceRepository extends JpaRepository<AccessibilityPreference, Long> {
    Optional<AccessibilityPreference> findByUserId(Long userId);
}
