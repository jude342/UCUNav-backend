package com.ucunav.backend.service;

import com.ucunav.backend.entity.Facility;
import com.ucunav.backend.entity.FacilityCategory;
import com.ucunav.backend.exception.NotFoundException;
import com.ucunav.backend.repository.FacilityRepository;
import com.ucunav.backend.entity.TargetType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class FacilityService {

    private final FacilityRepository facilityRepository;
    private final ActivityLogService activityLogs;

    public FacilityService(FacilityRepository facilityRepository, ActivityLogService activityLogs) {
        this.facilityRepository = facilityRepository;
        this.activityLogs = activityLogs;
    }

    public List<Facility> getAll() {
        return facilityRepository.findAll();
    }

    public List<Facility> search(String name, FacilityCategory category) {
        boolean hasName = name != null && !name.isBlank();
        if (hasName && category != null) {
            return facilityRepository.findByNameContainingIgnoreCaseAndCategory(name.trim(), category);
        }
        if (hasName) {
            return facilityRepository.findByNameContainingIgnoreCase(name.trim());
        }
        if (category != null) {
            return facilityRepository.findByCategory(category);
        }
        return getAll();
    }

    public List<Facility> getByBuilding(Long buildingId) {
        return facilityRepository.findByBuildingId(buildingId);
    }

    public Facility getById(Long id) {
        return facilityRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Facility not found: " + id));
    }

    @Transactional
    public Facility create(Facility facility) {
        facility.setId(null); // ignore any id the client sent
        Facility saved = facilityRepository.save(facility);
        activityLogs.logCurrent("create_facility", TargetType.facility, saved.getId(), "Created facility");
        return saved;
    }

    @Transactional
    public Facility update(Long id, Facility updates) {
        Facility existing = getById(id);
        existing.setBuildingId(updates.getBuildingId());
        existing.setName(updates.getName());
        existing.setCategory(updates.getCategory());
        existing.setDescription(updates.getDescription());
        existing.setLocationNote(updates.getLocationNote());
        existing.setAccessible(updates.isAccessible());
        existing.setAccessibilityNotes(updates.getAccessibilityNotes());
        existing.setImageUrl(updates.getImageUrl());
        Facility saved = facilityRepository.save(existing);
        activityLogs.logCurrent("update_facility", TargetType.facility, id, "Updated facility");
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        if (!facilityRepository.existsById(id)) {
            throw new NotFoundException("Facility not found: " + id);
        }
        facilityRepository.deleteById(id);
        activityLogs.logCurrent("delete_facility", TargetType.facility, id, "Deleted facility");
    }
}
