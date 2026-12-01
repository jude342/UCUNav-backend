package com.ucunav.backend.service;

import com.ucunav.backend.entity.Building;
import com.ucunav.backend.entity.LocationType;
import com.ucunav.backend.exception.BadRequestException;
import com.ucunav.backend.exception.NotFoundException;
import com.ucunav.backend.repository.BuildingRepository;
import com.ucunav.backend.repository.FacilityRepository;
import com.ucunav.backend.repository.PathwayRepository;
import com.ucunav.backend.entity.TargetType;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BuildingService {

    private final BuildingRepository buildingRepository;
    private final FacilityRepository facilityRepository;
    private final PathwayRepository pathwayRepository;
    private final ActivityLogService activityLogService;

    public BuildingService(
            BuildingRepository buildingRepository,
            FacilityRepository facilityRepository,
            PathwayRepository pathwayRepository,
            ActivityLogService activityLogService
    ) {
        this.buildingRepository = buildingRepository;
        this.facilityRepository = facilityRepository;
        this.pathwayRepository = pathwayRepository;
        this.activityLogService = activityLogService;
    }

    public List<Building> getAll() {
        return buildingRepository.findAll();
    }

    public List<Building> search(String name) {
        return buildingRepository.findByNameContainingIgnoreCase(name);
    }

    public Building getById(Long id) {
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Building not found: " + id));
        activityLogService.logCurrent("view_building", TargetType.building, id, "Viewed building details");
        return building;
    }

    @Transactional
    public Building create(Building building) {
        validate(building);
        building.setId(null);
        building.setName(building.getName().trim());
        Building saved = buildingRepository.save(building);
        activityLogService.logCurrent("create_building", TargetType.building, saved.getId(), "Created building");
        return saved;
    }

    @Transactional
    public Building update(Long id, Building updates) {
        validate(updates);
        Building existing = buildingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Building not found: " + id));
        existing.setName(updates.getName().trim());
        existing.setCategory(updates.getCategory());
        existing.setDescription(updates.getDescription());
        existing.setLatitude(updates.getLatitude());
        existing.setLongitude(updates.getLongitude());
        existing.setMapX(updates.getMapX());
        existing.setMapY(updates.getMapY());
        existing.setAccessible(updates.isAccessible());
        existing.setAccessibilityNotes(updates.getAccessibilityNotes());
        existing.setImageUrl(updates.getImageUrl());
        Building saved = buildingRepository.save(existing);
        activityLogService.logCurrent("edit_building", TargetType.building, id, "Updated building details");
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        Building existing = buildingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Building not found: " + id));

        if (!facilityRepository.findByBuildingId(id).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Move or delete this building's facilities before deleting the building.");
        }
        boolean hasPathways = pathwayRepository.findAll().stream().anyMatch(pathway ->
                (pathway.getFromType() == LocationType.building && id.equals(pathway.getFromId()))
                        || (pathway.getToType() == LocationType.building && id.equals(pathway.getToId())));
        if (hasPathways) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Delete pathways connected to this building before deleting it.");
        }

        buildingRepository.delete(existing);
        activityLogService.logCurrent("delete_building", TargetType.building, id, "Deleted building");
    }

    private void validate(Building building) {
        if (building.getName() == null || building.getName().isBlank()) {
            throw new BadRequestException("Building name is required.");
        }
        if (building.getName().trim().length() > 150) {
            throw new BadRequestException("Building name must be 150 characters or fewer.");
        }
        if ((building.getLatitude() == null) != (building.getLongitude() == null)) {
            throw new BadRequestException("Enter both latitude and longitude, or leave both empty.");
        }
        if (building.getLatitude() != null && (building.getLatitude().doubleValue() < -90 || building.getLatitude().doubleValue() > 90
                || building.getLongitude().doubleValue() < -180 || building.getLongitude().doubleValue() > 180)) {
            throw new BadRequestException("Enter valid latitude and longitude values.");
        }
        if ((building.getMapX() == null) != (building.getMapY() == null)) {
            throw new BadRequestException("Set both map pin coordinates, or leave both empty.");
        }
        if (building.getMapX() != null && (building.getMapX().doubleValue() < 0 || building.getMapX().doubleValue() > 100
                || building.getMapY().doubleValue() < 0 || building.getMapY().doubleValue() > 100)) {
            throw new BadRequestException("Map X and Map Y must be between 0 and 100.");
        }
    }
}
