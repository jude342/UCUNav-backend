package com.ucunav.backend.repository;

import com.ucunav.backend.entity.User;
import com.ucunav.backend.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByIdentifier(String identifier);

    Optional<User> findByEmail(String email);

    boolean existsByIdentifier(String identifier);

    boolean existsByEmail(String email);

    boolean existsByRole(Role role);

    long countByRole(Role role);
}
