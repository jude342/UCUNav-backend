package com.ucunav.backend.repository;

import com.ucunav.backend.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByUserIdAndTokenHashAndUsedFalse(Long userId, String tokenHash);
    Optional<PasswordResetToken> findFirstByUserIdAndUsedFalseOrderByIdDesc(Long userId);

    @Modifying
    @Query("update PasswordResetToken t set t.used = true where t.userId = :userId and t.used = false")
    int invalidateUnusedForUser(@Param("userId") Long userId);

    @Modifying
    @Query("update PasswordResetToken t set t.attempts = t.attempts + 1, " +
            "t.used = case when t.attempts + 1 >= 5 then true else t.used end " +
            "where t.id = :id and t.used = false and t.attempts < 5")
    int recordFailedAttempt(@Param("id") Long id);
}
