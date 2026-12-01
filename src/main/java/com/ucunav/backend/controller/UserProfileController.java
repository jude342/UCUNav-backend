package com.ucunav.backend.controller;

import com.ucunav.backend.dto.UserProfileResponse;
import com.ucunav.backend.util.CurrentUserProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserProfileController {
    @GetMapping("/api/users/me")
    public UserProfileResponse getCurrentUserProfile() {
        return new UserProfileResponse(CurrentUserProvider.getCurrentUser());
    }
}
