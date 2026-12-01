package com.ucunav.backend.dto;

/**
 * What the mobile app receives after a successful login or registration —
 * everything it needs to store the session and show the right screens.
 */
public class AuthResponse {

    private String token;
    private Long userId;
    private String fullName;
    private String identifier;
    private String role;

    public AuthResponse(String token, Long userId, String fullName, String identifier, String role) {
        this.token = token;
        this.userId = userId;
        this.fullName = fullName;
        this.identifier = identifier;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getIdentifier() {
        return identifier;
    }

    public String getRole() {
        return role;
    }
}
