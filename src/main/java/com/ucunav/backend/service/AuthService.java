package com.ucunav.backend.service;

import com.ucunav.backend.dto.AuthResponse;
import com.ucunav.backend.dto.LoginRequest;
import com.ucunav.backend.dto.RegisterRequest;
import com.ucunav.backend.entity.Role;
import com.ucunav.backend.entity.TargetType;
import com.ucunav.backend.entity.User;
import com.ucunav.backend.exception.BadRequestException;
import com.ucunav.backend.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final ActivityLogService activityLogService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            ActivityLogService activityLogService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.activityLogService = activityLogService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByIdentifier(request.getIdentifier())) {
            throw new BadRequestException("That Student ID / Visitor ID is already registered");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("That email is already registered");
        }

        Role role;
        try {
            role = Role.valueOf(request.getAccountType().trim().toLowerCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Account type must be 'student' or 'visitor'");
        }
        if (role == Role.admin) {
            // Admin accounts are never created through public registration —
            // they're seeded directly in the database.
            throw new BadRequestException("Account type must be 'student' or 'visitor'");
        }

        User user = new User();
        user.setFullName(request.getFullName());
        user.setIdentifier(request.getIdentifier());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);

        User savedUser = userRepository.save(user);

        activityLogService.log(savedUser.getId(), savedUser.getRole(), "register", TargetType.none, null, null);

        CustomUserDetails userDetails = new CustomUserDetails(savedUser);
        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(
                token,
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getIdentifier(),
                savedUser.getRole().name()
        );
    }

    public AuthResponse login(LoginRequest request) {
        // This throws BadCredentialsException automatically if the
        // identifier doesn't exist or the password doesn't match —
        // handled centrally in GlobalExceptionHandler.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getIdentifier(), request.getPassword())
        );

        User user = userRepository.findByIdentifier(request.getIdentifier())
                .orElseThrow(() -> new BadRequestException("Invalid Student ID or password"));

        activityLogService.log(user.getId(), user.getRole(), "login", TargetType.none, null, null);

        CustomUserDetails userDetails = new CustomUserDetails(user);
        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(
                token,
                user.getId(),
                user.getFullName(),
                user.getIdentifier(),
                user.getRole().name()
        );
    }
}
