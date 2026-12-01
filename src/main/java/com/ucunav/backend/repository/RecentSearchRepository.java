package com.ucunav.backend.repository;

import com.ucunav.backend.entity.RecentSearch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecentSearchRepository extends JpaRepository<RecentSearch, Long> {
    List<RecentSearch> findByUserIdOrderByCreatedAtDesc(Long userId);
    void deleteByUserId(Long userId);
}
