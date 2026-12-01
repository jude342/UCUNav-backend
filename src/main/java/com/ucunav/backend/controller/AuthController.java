package com.ucunav.backend.controller;

import com.ucunav.backend.dto.AuthResponse;
import com.ucunav.backend.dto.ForgotPasswordRequest;
import com.ucunav.backend.dto.LoginRequest;
import com.ucunav.backend.dto.RegisterRequest;
import com.ucunav.backend.dto.ResetPasswordRequest;
import com.ucunav.backend.service.AuthService;
import com.ucunav.backend.service.PasswordResetService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Endpoints your Login and Register screens call directly:
 *   POST /api/auth/register
 *   POST /api/auth/login
 *   POST /api/auth/forgot-password
 *   POST /api/auth/reset-password
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final PasswordResetService passwordResetService;

    public AuthController(AuthService authService, PasswordResetService passwordResetService) {
        this.authService = authService;
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        passwordResetService.requestReset(request.getEmail());
        // Same response whether or not the email exists — don't leak which emails are registered
        return ResponseEntity.ok(Map.of("message", "If that email is registered, a reset code has been sent."));
    }

    @PostMapping("/admin/forgot-password")
    public ResponseEntity<Map<String, String>> adminForgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        passwordResetService.requestAdminReset(request.getEmail());
        return ResponseEntity.ok(Map.of("message", "If that email belongs to an admin account, a reset code has been sent."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.resetPassword(request.getEmail(), request.getCode(), request.getNewPassword());
        return ResponseEntity.ok(Map.of("message", "Password updated successfully."));
    }

    @PostMapping("/admin/reset-password")
    public ResponseEntity<Map<String, String>> adminResetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.resetAdminPassword(request.getEmail(), request.getCode(), request.getNewPassword());
        return ResponseEntity.ok(Map.of("message", "Password updated successfully."));
    }
}

