package com.ucunav.backend.repository;

import com.ucunav.backend.entity.ActivityLog;
import com.ucunav.backend.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    @Query(value = "select a from ActivityLog a where (:action is null or lower(a.action) = lower(:action)) " +
            "and (:role is null or a.roleAtTime = :role) " +
            "and (:fromDate is null or a.createdAt >= :fromDate) " +
            "and (:toExclusive is null or a.createdAt < :toExclusive)",
            countQuery = "select count(a) from ActivityLog a where (:action is null or lower(a.action) = lower(:action)) " +
                    "and (:role is null or a.roleAtTime = :role) " +
                    "and (:fromDate is null or a.createdAt >= :fromDate) " +
                    "and (:toExclusive is null or a.createdAt < :toExclusive)")
    Page<ActivityLog> findFiltered(@Param("action") String action, @Param("role") Role role,
                                   @Param("fromDate") LocalDateTime fromDate,
                                   @Param("toExclusive") LocalDateTime toExclusive, Pageable pageable);

    interface DailyActivity {
        LocalDate getDay();
        Long getLogins();
        Long getSearches();
    }

    @Query(value = "select date(created_at) as day, " +
            "sum(case when action = 'login' then 1 else 0 end) as logins, " +
            "sum(case when action = 'search' then 1 else 0 end) as searches " +
            "from activity_logs where created_at >= :fromDate and created_at < :toDate " +
            "group by date(created_at) order by date(created_at)", nativeQuery = true)
    List<DailyActivity> countDailyActivity(@Param("fromDate") LocalDateTime fromDate, @Param("toDate") LocalDateTime toDate);
}
