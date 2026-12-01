package com.ucunav.backend.dto;

import com.ucunav.backend.entity.Role;
import com.ucunav.backend.entity.User;

/** Safe subset for the signed-in profile; never serializes passwordHash. */
public class UserProfileResponse {
    private final Long userId;
    private final String fullName;
    private final String identifier;
    private final String email;
    private final String course;
    private final Role role;

    public UserProfileResponse(User user) {
        this.userId = user.getId();
        this.fullName = user.getFullName();
        this.identifier = user.getIdentifier();
        this.email = user.getEmail();
        this.course = user.getCourse();
        this.role = user.getRole();
    }
    public Long getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getIdentifier() { return identifier; }
    public String getEmail() { return email; }
    public String getCourse() { return course; }
    public Role getRole() { return role; }
}
