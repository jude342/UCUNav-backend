package com.ucunav.backend.repository;

import com.ucunav.backend.entity.Facility;
import com.ucunav.backend.entity.FacilityCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FacilityRepository extends JpaRepository<Facility, Long> {
    List<Facility> findByNameContainingIgnoreCase(String name);
    List<Facility> findByCategory(FacilityCategory category);
    List<Facility> findByNameContainingIgnoreCaseAndCategory(String name, FacilityCategory category);
    List<Facility> findByBuildingId(Long buildingId);
}
