package com.ucunav.backend.service;

import com.ucunav.backend.entity.Role;
import com.ucunav.backend.entity.User;
import com.ucunav.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first admin only when the database has no admin account. */
@Component
public class AdminSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public AdminSeeder(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (users.existsByRole(Role.admin)) {
            log.info("Admin account already exists; skipping initial admin seed.");
            return;
        }
        String identifier = setting("ADMIN_IDENTIFIER");
        String fullName = setting("ADMIN_FULL_NAME");
        String email = setting("ADMIN_EMAIL");
        String password = setting("ADMIN_PASSWORD");
        if (missing(identifier) || missing(fullName) || missing(email) || missing(password)) {
            log.warn("No admin account exists and one or more ADMIN_* environment variables are missing; skipping admin seed.");
            return;
        }
        if (users.existsByIdentifier(identifier.trim()) || users.existsByEmail(email.trim())) {
            log.warn("No admin account exists, but ADMIN_IDENTIFIER or ADMIN_EMAIL is already in use; skipping admin seed.");
            return;
        }

        User admin = new User();
        admin.setIdentifier(identifier.trim());
        admin.setFullName(fullName.trim());
        admin.setEmail(email.trim());
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setRole(Role.admin);
        admin.setActive(true);
        users.save(admin);
        log.info("Initial admin account created from environment configuration.");
    }

    private boolean missing(String value) {
        return value == null || value.isBlank();
    }

    private String setting(String name) {
        String value = System.getProperty(name);
        return value == null || value.isBlank() ? System.getenv(name) : value;
    }
}
