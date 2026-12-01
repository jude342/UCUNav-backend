package com.ucunav.backend.service;

import com.ucunav.backend.entity.*;
import com.ucunav.backend.exception.BadRequestException;
import com.ucunav.backend.exception.NotFoundException;
import com.ucunav.backend.repository.*;
import com.ucunav.backend.util.CurrentUserProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class FavoriteService {
    private final FavoriteRepository favorites;
    private final BuildingRepository buildings;
    private final FacilityRepository facilities;
    private final PathwayRepository pathways;

    public FavoriteService(FavoriteRepository favorites, BuildingRepository buildings, FacilityRepository facilities, PathwayRepository pathways) {
        this.favorites = favorites; this.buildings = buildings; this.facilities = facilities; this.pathways = pathways;
    }
    public List<Favorite> getMine() { return favorites.findByUserIdOrderByCreatedAtDesc(CurrentUserProvider.getCurrentUser().getId()); }
    @Transactional
    public Favorite add(FavoriteTargetType type, Long targetId) {
        if (targetId == null || targetId <= 0) throw new BadRequestException("targetId must be positive");
        boolean exists = switch (type) {
            case building -> buildings.existsById(targetId);
            case facility -> facilities.existsById(targetId);
            case pathway -> pathways.existsById(targetId);
        };
        if (!exists) throw new NotFoundException("Favorite target not found");
        Long userId = CurrentUserProvider.getCurrentUser().getId();
        return favorites.findByUserIdAndTargetTypeAndTargetId(userId, type, targetId).orElseGet(() -> {
            Favorite f = new Favorite(); f.setUserId(userId); f.setTargetType(type); f.setTargetId(targetId); return favorites.save(f);
        });
    }
    @Transactional
    public void remove(FavoriteTargetType type, Long targetId) {
        Long userId = CurrentUserProvider.getCurrentUser().getId();
        if (favorites.findByUserIdAndTargetTypeAndTargetId(userId, type, targetId).isEmpty()) throw new NotFoundException("Favorite not found");
        favorites.deleteByUserIdAndTargetTypeAndTargetId(userId, type, targetId);
    }
}
