package com.ucunav.backend.util;

import com.ucunav.backend.entity.User;
import com.ucunav.backend.service.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Small helper so controllers/services don't repeat this boilerplate
 * every time they need "who is making this request".
 */
public class CurrentUserProvider {

    private CurrentUserProvider() {
    }

    public static User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails details)) {
            throw new IllegalStateException("No authenticated user in this request");
        }
        return details.getUser();
    }
}
