package com.ucunav.backend.service;

import com.ucunav.backend.dto.RecentSearchRequest;
import com.ucunav.backend.entity.*;
import com.ucunav.backend.exception.BadRequestException;
import com.ucunav.backend.exception.NotFoundException;
import com.ucunav.backend.repository.*;
import com.ucunav.backend.util.CurrentUserProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class RecentSearchService {
    private final RecentSearchRepository searches;
    private final BuildingRepository buildings;
    private final FacilityRepository facilities;
    private final ActivityLogService activityLogs;
    public RecentSearchService(RecentSearchRepository searches, BuildingRepository buildings, FacilityRepository facilities, ActivityLogService activityLogs) {
        this.searches = searches; this.buildings = buildings; this.facilities = facilities; this.activityLogs = activityLogs;
    }
    public List<RecentSearch> getMine() { return searches.findByUserIdOrderByCreatedAtDesc(CurrentUserProvider.getCurrentUser().getId()); }
    public RecentSearch add(RecentSearchRequest request) {
        if ((request.getTargetType() == null) != (request.getTargetId() == null)) throw new BadRequestException("targetType and targetId must be provided together");
        if (request.getTargetId() != null) {
            boolean exists = switch (request.getTargetType()) {
                case building -> buildings.existsById(request.getTargetId());
                case facility -> facilities.existsById(request.getTargetId());
            };
            if (!exists) throw new NotFoundException("Search target not found");
        }
        RecentSearch search = new RecentSearch(); search.setUserId(CurrentUserProvider.getCurrentUser().getId());
        search.setQueryText(request.getQueryText().trim()); search.setTargetType(request.getTargetType()); search.setTargetId(request.getTargetId());
        RecentSearch saved = searches.save(search);
        TargetType target = request.getTargetType() == null ? TargetType.none : TargetType.valueOf(request.getTargetType().name());
        activityLogs.logCurrent("search", target, request.getTargetId(), "Search recorded");
        return saved;
    }
    @Transactional
    public void clearMine() { searches.deleteByUserId(CurrentUserProvider.getCurrentUser().getId()); }
}
