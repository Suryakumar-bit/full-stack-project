package com.campus.complaint.security;

import com.campus.complaint.entity.User;
import com.campus.complaint.exception.ResourceNotFoundException;
import com.campus.complaint.repository.UserRepository;

/**
 * Helpers to resolve the authenticated principal into the entity.
 */
public final class SecurityUtil {

    private SecurityUtil() {
    }

    public static User currentUser(UserPrincipal principal, UserRepository userRepository) {
        return userRepository.findByEmailIgnoreCase(principal.getUsername())
                .orElseThrow(() -> ResourceNotFoundException.of("User", principal.getUsername()));
    }
}
