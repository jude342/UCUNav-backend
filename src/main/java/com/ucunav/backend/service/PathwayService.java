package com.ucunav.backend.service;

import com.ucunav.backend.entity.LocationType;
import com.ucunav.backend.entity.Pathway;
import com.ucunav.backend.entity.PathwayStatus;
import com.ucunav.backend.exception.NotFoundException;
import com.ucunav.backend.repository.PathwayRepository;
import com.ucunav.backend.entity.TargetType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class PathwayService {

    private final PathwayRepository pathwayRepository;
    private final ActivityLogService activityLogs;

    public PathwayService(PathwayRepository pathwayRepository, ActivityLogService activityLogs) {
        this.pathwayRepository = pathwayRepository;
        this.activityLogs = activityLogs;
    }

    public List<Pathway> getAll() {
        return pathwayRepository.findAll();
    }

    public List<Pathway> getAvailableForRouting() {
        return pathwayRepository.findAll().stream()
                .filter(pathway -> pathway.getStatus() != PathwayStatus.closed)
                .toList();
    }

    /**
     * The core routing lookup: the app already worked out (client-side)
     * which waypoint/building the user is nearest to, and sends that plus
     * the destination. This just returns the matching admin-written text.
     */
    public Pathway findDirection(LocationType fromType, Long fromId, LocationType toType, Long toId) {
        Pathway pathway = pathwayRepository
                .findFirstByFromTypeAndFromIdAndToTypeAndToId(fromType, fromId, toType, toId)
                .orElseThrow(() -> new NotFoundException("No route guidance found for that pair"));
        if (pathway.getStatus() == com.ucunav.backend.entity.PathwayStatus.closed) {
            throw new NotFoundException("No route guidance found for that pair");
        }
        return pathway;
    }

    public Pathway getById(Long id) {
        return pathwayRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Pathway not found: " + id));
    }

    @Transactional
    public Pathway create(Pathway pathway) {
        pathway.setId(null);
        Pathway saved = pathwayRepository.save(pathway);
        activityLogs.logCurrent("create_pathway", TargetType.pathway, saved.getId(), "Created pathway");
        return saved;
    }

    @Transactional
    public Pathway update(Long id, Pathway updates) {
        Pathway existing = getById(id);
        existing.setFromType(updates.getFromType());
        existing.setFromId(updates.getFromId());
        existing.setToType(updates.getToType());
        existing.setToId(updates.getToId());
        existing.setDescription(updates.getDescription());
        existing.setAccessible(updates.isAccessible());
        existing.setStatus(updates.getStatus());
        Pathway saved = pathwayRepository.save(existing);
        activityLogs.logCurrent("update_pathway", TargetType.pathway, id, "Updated pathway");
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        if (!pathwayRepository.existsById(id)) {
            throw new NotFoundException("Pathway not found: " + id);
        }
        pathwayRepository.deleteById(id);
        activityLogs.logCurrent("delete_pathway", TargetType.pathway, id, "Deleted pathway");
    }
}
