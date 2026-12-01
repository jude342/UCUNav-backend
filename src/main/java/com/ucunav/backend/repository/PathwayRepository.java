package com.ucunav.backend.repository;

import com.ucunav.backend.entity.LocationType;
import com.ucunav.backend.entity.Pathway;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PathwayRepository extends JpaRepository<Pathway, Long> {
    Optional<Pathway> findFirstByFromTypeAndFromIdAndToTypeAndToId(
            LocationType fromType, Long fromId, LocationType toType, Long toId
    );
}
