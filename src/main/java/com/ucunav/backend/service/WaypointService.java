package com.ucunav.backend.service;

import com.ucunav.backend.entity.Waypoint;
import com.ucunav.backend.exception.NotFoundException;
import com.ucunav.backend.repository.WaypointRepository;
import com.ucunav.backend.entity.TargetType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class WaypointService {

    private final WaypointRepository waypointRepository;
    private final ActivityLogService activityLogs;

    public WaypointService(WaypointRepository waypointRepository, ActivityLogService activityLogs) {
        this.waypointRepository = waypointRepository;
        this.activityLogs = activityLogs;
    }

    public List<Waypoint> getAll() {
        return waypointRepository.findAll();
    }

    public Waypoint getById(Long id) {
        return waypointRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Waypoint not found: " + id));
    }

    @Transactional
    public Waypoint create(Waypoint waypoint) {
        waypoint.setId(null);
        Waypoint saved = waypointRepository.save(waypoint);
        activityLogs.logCurrent("create_waypoint", TargetType.waypoint, saved.getId(), "Created waypoint");
        return saved;
    }

    @Transactional
    public Waypoint update(Long id, Waypoint updates) {
        Waypoint existing = getById(id);
        existing.setName(updates.getName());
        existing.setLatitude(updates.getLatitude());
        existing.setLongitude(updates.getLongitude());
        existing.setMapX(updates.getMapX());
        existing.setMapY(updates.getMapY());
        Waypoint saved = waypointRepository.save(existing);
        activityLogs.logCurrent("update_waypoint", TargetType.waypoint, id, "Updated waypoint");
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        if (!waypointRepository.existsById(id)) {
            throw new NotFoundException("Waypoint not found: " + id);
        }
        waypointRepository.deleteById(id);
        activityLogs.logCurrent("delete_waypoint", TargetType.waypoint, id, "Deleted waypoint");
    }
}
