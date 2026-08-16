package com.campus.complaint.dto;

/**
 * Login / register response containing the JWT and basic profile info.
 */
public record AuthResponse(
        String token,
        String type,
        Long id,
        String name,
        String email,
        String role
) {

    public static AuthResponse of(String token, Long id, String name, String email, String role) {
        return new AuthResponse(token, "Bearer", id, name, email, role);
    }
}
